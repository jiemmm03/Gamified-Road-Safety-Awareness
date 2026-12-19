import { initializeApp } from 'firebase-admin/app';
import { FieldValue, Timestamp, getFirestore, type DocumentReference, type Transaction } from 'firebase-admin/firestore';
import { getMessaging } from 'firebase-admin/messaging';
import { getStorage } from 'firebase-admin/storage';
import { logger } from 'firebase-functions';
import { HttpsError, onCall, type CallableRequest } from 'firebase-functions/v2/https';
import { onSchedule } from 'firebase-functions/v2/scheduler';
import { createHash, randomUUID } from 'node:crypto';
import sharp, { type Metadata } from 'sharp';
import {
  CONSENT_VERSION,
  DOC_TYPES,
  LIMITS,
  NOTIFICATION_TEXT,
  RETENTION_DAYS,
  SIDES,
  addDays,
  computeFlags,
  laplacianVariance,
  looksLikeJpeg,
  meanOf,
  philippineToday,
  requiredSides,
  sanitizeDeviceChecks,
  searchName,
  statusForDecision,
  usernameFromEmail,
  validateReview,
  type DocType,
  type Profile,
  type Side,
  type SideQuality,
  type Status,
} from './policy';

initializeApp();
const db = getFirestore();
const REGION = 'asia-southeast1';
const callOpts = { region: REGION, memory: '1GiB' as const, timeoutSeconds: 120 };

const verifications = db.collection('id_verifications');
const audit = db.collection('verification_audit');

// ── Identity helpers ──────────────────────────────────────────────────────────────────────────────

interface Caller {
  uid: string;
  username: string;
}

/** The signed-in learner. Anonymous sessions and accounts outside the app's domain are refused. */
function requireUser(req: CallableRequest): Caller {
  const uid = req.auth?.uid;
  const username = usernameFromEmail(req.auth?.token?.email as string | undefined);
  if (!uid || !username) throw new HttpsError('unauthenticated', 'Log in to your RoadSafe account first.');
  return { uid, username };
}

interface Reviewer extends Caller {
  role: 'admin' | 'super_admin';
}

/** A reviewer is a signed-in account listed in admins/{uid}; that list is changed only with the Admin SDK. */
async function requireReviewer(req: CallableRequest): Promise<Reviewer> {
  const caller = requireUser(req);
  const snap = await db.doc(`admins/${caller.uid}`).get();
  const role = snap.get('role');
  if (!snap.exists || snap.get('active') === false || (role !== 'admin' && role !== 'super_admin')) {
    throw new HttpsError('permission-denied', 'Your account is not allowed to review ID documents.');
  }
  return { ...caller, role };
}

async function loadProfile(username: string): Promise<Profile> {
  const snap = await db.doc(`users/${username}`).get();
  const str = (k: string) => (typeof snap.get(k) === 'string' ? (snap.get(k) as string) : '');
  const display = str('displayName');
  return {
    firstName: str('firstName') || display,
    middleName: str('middleName') || null,
    lastName: str('lastName'),
    dateOfBirth: /^\d{4}-\d{2}-\d{2}$/.test(str('dateOfBirth')) ? str('dateOfBirth') : null,
  };
}

// ── Audit, history and notifications ──────────────────────────────────────────────────────────────

interface AuditEntry {
  action: string;
  actor: { uid: string; username: string; role: string };
  targetUid: string;
  targetUsername?: string;
  submissionId?: string | null;
  fromStatus?: Status | null;
  toStatus?: Status | null;
  reason?: string | null;
  detail?: string | null;
}

/** Audit entries never contain images, full ID numbers or OCR text. Clients cannot write or change them. */
function writeAudit(tx: Transaction | null, entry: AuditEntry) {
  const ref = audit.doc();
  const data = {
    ...entry,
    actorUid: entry.actor.uid,
    submissionId: entry.submissionId ?? null,
    fromStatus: entry.fromStatus ?? null,
    toStatus: entry.toStatus ?? null,
    reason: entry.reason ?? null,
    detail: entry.detail ?? null,
    at: FieldValue.serverTimestamp(),
  };
  return tx ? tx.set(ref, data) : ref.set(data);
}

function writeHistory(tx: Transaction, uid: string, event: Record<string, unknown>) {
  tx.set(verifications.doc(uid).collection('history').doc(), { ...event, at: FieldValue.serverTimestamp() });
}

function queueNotification(tx: Transaction, uid: string, type: keyof typeof NOTIFICATION_TEXT, reason?: string | null) {
  const text = NOTIFICATION_TEXT[type];
  tx.set(db.collection(`user_notifications/${uid}/items`).doc(), {
    type,
    title: text.title,
    body: text.body(reason),
    read: false,
    createdAt: FieldValue.serverTimestamp(),
  });
}

/** Push to the learner's phones. Best effort: the in-app notification is already stored. */
async function push(uid: string, type: keyof typeof NOTIFICATION_TEXT, reason?: string | null) {
  try {
    const tokenDoc = await db.doc(`fcm_tokens/${uid}`).get();
    const tokens = (tokenDoc.get('tokens') as string[] | undefined)?.filter((t) => typeof t === 'string') ?? [];
    if (!tokens.length) return;
    const text = NOTIFICATION_TEXT[type];
    const res = await getMessaging().sendEachForMulticast({
      tokens,
      notification: { title: text.title, body: text.body(reason) },
      data: { kind: 'id_verification', type },
      android: { priority: 'high', notification: { channelId: 'id_verification' } },
    });
    const dead = res.responses
      .map((r, i) => (!r.success && /registration-token-not-registered|invalid-argument/.test(r.error?.code ?? '') ? tokens[i] : null))
      .filter((t): t is string => t !== null);
    if (dead.length) await tokenDoc.ref.update({ tokens: FieldValue.arrayRemove(...dead) });
  } catch (e) {
    logger.warn('push failed', { uid, type, error: (e as Error).message });
  }
}

// ── Image checks ──────────────────────────────────────────────────────────────────────────────────

/** Checks an uploaded photo, removes its metadata (EXIF, GPS) and re-encodes it. Throws if it is not a usable JPEG. */
async function inspectAndNormalize(bytes: Buffer): Promise<{ normalized: Buffer; quality: SideQuality; sha256: string }> {
  if (bytes.length > LIMITS.maxUploadBytes) throw new HttpsError('invalid-argument', 'Each photo must be 5 MB or smaller.');
  if (bytes.length < LIMITS.minUploadBytes) throw new HttpsError('invalid-argument', 'A photo is too small to read. Please retake it.');
  if (!looksLikeJpeg(bytes)) throw new HttpsError('invalid-argument', 'Only JPEG photos are accepted.');

  let meta: Metadata;
  try {
    meta = await sharp(bytes, { limitInputPixels: LIMITS.maxPixels }).metadata();
  } catch {
    throw new HttpsError('invalid-argument', 'A photo could not be read. Please retake it.');
  }
  if (meta.format !== 'jpeg' || !meta.width || !meta.height) {
    throw new HttpsError('invalid-argument', 'Only JPEG photos are accepted.');
  }
  const longEdge = Math.max(meta.width, meta.height);
  const shortEdge = Math.min(meta.width, meta.height);
  if (longEdge < LIMITS.minWidth || shortEdge < LIMITS.minHeight) {
    throw new HttpsError('invalid-argument', `Photos must be at least ${LIMITS.minWidth}×${LIMITS.minHeight} pixels. Please retake it closer.`);
  }

  const normalized = await sharp(bytes, { limitInputPixels: LIMITS.maxPixels })
    .rotate()
    .resize({ width: LIMITS.storedMaxEdge, height: LIMITS.storedMaxEdge, fit: 'inside', withoutEnlargement: true })
    .jpeg({ quality: 85 })
    .toBuffer();

  const { data, info } = await sharp(normalized)
    .greyscale()
    .resize({ width: 800, withoutEnlargement: true })
    .raw()
    .toBuffer({ resolveWithObject: true });
  const gray = new Uint8Array(data.buffer, data.byteOffset, data.length);

  return {
    normalized,
    quality: {
      width: meta.width,
      height: meta.height,
      blurVariance: Math.round(laplacianVariance(gray, info.width, info.height)),
      meanBrightness: Math.round(meanOf(gray)),
    },
    sha256: createHash('sha256').update(bytes).digest('hex'),
  };
}

const uploadPath = (uid: string, uploadId: string, side: Side) => `id_uploads/${uid}/${uploadId}/${side}.jpg`;
const documentPath = (uid: string, submissionId: string, side: Side) => `id_documents/${uid}/${submissionId}/${side}.jpg`;

async function deleteQuietly(path: string) {
  try {
    await getStorage().bucket().file(path).delete({ ignoreNotFound: true });
  } catch (e) {
    logger.warn('delete failed', { path, error: (e as Error).message });
  }
}

// ── submitIdDocument ──────────────────────────────────────────────────────────────────────────────

/**
 * The phone first uploads the photos to id_uploads/{uid}/{uploadId}/ (write-only for the owner, see
 * storage.rules), then calls this. The photos are checked, cleaned and moved to id_documents/, which
 * no client can read.
 */
export const submitIdDocument = onCall(callOpts, async (req) => {
  const user = requireUser(req);
  const body = (req.data ?? {}) as Record<string, unknown>;

  if (body.consentVersion !== CONSENT_VERSION) {
    throw new HttpsError('failed-precondition', 'Please read and accept the current privacy notice first.');
  }
  const docType = body.docType as DocType;
  if (!DOC_TYPES.includes(docType)) throw new HttpsError('invalid-argument', 'Choose a driver\'s license or a student ID.');
  const uploadId = typeof body.uploadId === 'string' && /^[A-Za-z0-9_-]{8,64}$/.test(body.uploadId) ? body.uploadId : null;
  if (!uploadId) throw new HttpsError('invalid-argument', 'Upload reference is missing.');
  const sides = Array.isArray(body.sides) ? (body.sides.filter((s) => SIDES.includes(s as Side)) as Side[]) : [];
  for (const needed of requiredSides(docType)) {
    if (!sides.includes(needed)) throw new HttpsError('invalid-argument', `The ${needed} of the document is required.`);
  }

  const statusRef = verifications.doc(user.uid);
  const current = await statusRef.get();
  if (current.get('status') === 'APPROVED') {
    throw new HttpsError('failed-precondition', 'Your ID is already verified.');
  }

  const since = Timestamp.fromMillis(Date.now() - 24 * 3600 * 1000);
  const recent = await statusRef.collection('submissions').where('createdAt', '>', since).count().get();
  if (recent.data().count >= LIMITS.submissionsPerDay) {
    throw new HttpsError('resource-exhausted', 'Too many submissions today. Please try again tomorrow.');
  }

  const bucket = getStorage().bucket();
  const submissionId = randomUUID();
  const quality: Partial<Record<Side, SideQuality>> = {};
  const hashes: Partial<Record<Side, string>> = {};
  const stored: string[] = [];
  try {
    for (const side of sides) {
      const file = bucket.file(uploadPath(user.uid, uploadId, side));
      const [exists] = await file.exists();
      if (!exists) throw new HttpsError('not-found', `The ${side} photo was not uploaded. Please try again.`);
      const [bytes] = await file.download();
      const result = await inspectAndNormalize(bytes);
      const target = documentPath(user.uid, submissionId, side);
      await bucket.file(target).save(result.normalized, {
        contentType: 'image/jpeg',
        resumable: false,
        metadata: { cacheControl: 'private, no-store', metadata: { owner: user.uid } },
      });
      stored.push(target);
      quality[side] = result.quality;
      hashes[side] = result.sha256;
    }
  } catch (e) {
    await Promise.all(stored.map(deleteQuietly));
    throw e;
  } finally {
    await Promise.all(SIDES.map((s) => deleteQuietly(uploadPath(user.uid, uploadId, s))));
  }

  // Duplicate detection by exact file hash.
  const hashDocs = await Promise.all(Object.values(hashes).map((h) => db.doc(`id_document_hashes/${h}`).get()));
  const otherOwner = hashDocs.some((d) => d.exists && d.get('uid') !== user.uid);
  const earlierOwn = hashDocs.filter((d) => d.exists && d.get('uid') === user.uid);
  const currentSubmissionId = current.get('currentSubmissionId') as string | undefined;
  const currentStatus = (current.get('status') as Status | undefined) ?? 'NOT_SUBMITTED';
  if (
    earlierOwn.length === Object.keys(hashes).length &&
    earlierOwn.every((d) => d.get('submissionId') === currentSubmissionId) &&
    (currentStatus === 'PENDING' || currentStatus === 'UNDER_REVIEW')
  ) {
    await Promise.all(stored.map(deleteQuietly));
    throw new HttpsError('already-exists', 'These photos are already waiting for review.');
  }

  const profile = await loadProfile(user.username);
  const today = philippineToday();
  const device = sanitizeDeviceChecks(body.deviceChecks);
  const flags = computeFlags({
    docType,
    profile,
    device,
    quality,
    duplicateOfOtherUser: otherOwner,
    sameImageAsEarlierSubmission: earlierOwn.length > 0,
    today,
  });

  const submissionRef = statusRef.collection('submissions').doc(submissionId);
  const replacing = currentStatus === 'PENDING' || currentStatus === 'UNDER_REVIEW';

  await db.runTransaction(async (tx) => {
    const fresh = await tx.get(statusRef);
    const version = ((fresh.get('version') as number | undefined) ?? 0) + 1;
    const previousId = fresh.get('currentSubmissionId') as string | undefined;
    const fromStatus = (fresh.get('status') as Status | undefined) ?? 'NOT_SUBMITTED';

    if (previousId && (fromStatus === 'PENDING' || fromStatus === 'UNDER_REVIEW')) {
      tx.update(statusRef.collection('submissions').doc(previousId), {
        status: 'SUPERSEDED',
        supersededBy: submissionId,
        imagesDeleteAfter: Timestamp.fromMillis(Date.now() + RETENTION_DAYS.superseded * 86400_000),
      });
    }

    tx.set(submissionRef, {
      version,
      docType,
      status: 'PENDING',
      sides,
      imagePaths: Object.fromEntries(sides.map((s) => [s, documentPath(user.uid, submissionId, s)])),
      quality,
      deviceChecks: device,
      flags,
      profileSnapshot: profile,
      consentVersion: CONSENT_VERSION,
      createdAt: FieldValue.serverTimestamp(),
      imagesDeleted: false,
    });
    for (const side of sides) {
      const h = hashes[side]!;
      tx.set(db.doc(`id_document_hashes/${h}`), { uid: user.uid, submissionId, side, at: FieldValue.serverTimestamp() }, { merge: true });
    }
    tx.set(
      statusRef,
      {
        uid: user.uid,
        username: user.username,
        displayName: [profile.firstName, profile.middleName, profile.lastName].filter(Boolean).join(' '),
        searchName: searchName(profile, user.username),
        status: 'PENDING',
        docType,
        version,
        currentSubmissionId: submissionId,
        flagCount: flags.length,
        rejectionReason: null,
        expiresOn: null,
        submittedAt: FieldValue.serverTimestamp(),
        updatedAt: FieldValue.serverTimestamp(),
      },
      { merge: true },
    );
    tx.set(db.collection(`id_consents/${user.uid}/records`).doc(), {
      consentVersion: CONSENT_VERSION,
      submissionId,
      at: FieldValue.serverTimestamp(),
    });
    writeHistory(tx, user.uid, { type: replacing ? 'REPLACED' : 'SUBMITTED', submissionId, version, fromStatus, toStatus: 'PENDING', by: user.username });
    writeAudit(tx, {
      action: replacing ? 'DOCUMENT_REPLACED' : 'DOCUMENT_SUBMITTED',
      actor: { uid: user.uid, username: user.username, role: 'user' },
      targetUid: user.uid,
      targetUsername: user.username,
      submissionId,
      fromStatus,
      toStatus: 'PENDING',
      detail: `${docType}, version ${version}, ${flags.length} flag(s)`,
    });
    queueNotification(tx, user.uid, 'SUBMITTED');
  });
  await push(user.uid, 'SUBMITTED');
  return { submissionId, status: 'PENDING', flags };
});

// ── getIdDocumentImage ────────────────────────────────────────────────────────────────────────────

/** Returns one photo to a reviewer (never a public URL) and records the access. Opening a pending ID marks it Under Review. */
export const getIdDocumentImage = onCall(callOpts, async (req) => {
  const reviewer = await requireReviewer(req);
  const { uid, submissionId, side } = (req.data ?? {}) as Record<string, string>;
  if (typeof uid !== 'string' || typeof submissionId !== 'string' || !SIDES.includes(side as Side)) {
    throw new HttpsError('invalid-argument', 'Missing document reference.');
  }
  const statusRef = verifications.doc(uid);
  const subRef = statusRef.collection('submissions').doc(submissionId);
  const sub = await subRef.get();
  const path = (sub.get('imagePaths') as Record<string, string> | undefined)?.[side];
  if (!sub.exists || !path || sub.get('imagesDeleted') === true) throw new HttpsError('not-found', 'This photo is no longer available.');

  const [bytes] = await getStorage().bucket().file(path).download();

  let startedReview = false;
  await db.runTransaction(async (tx) => {
    startedReview = false;
    const status = await tx.get(statusRef);
    const fromStatus = status.get('status') as Status;
    writeAudit(tx, {
      action: 'DOCUMENT_ACCESSED',
      actor: reviewer,
      targetUid: uid,
      targetUsername: status.get('username'),
      submissionId,
      detail: `${side} photo viewed`,
    });
    if (fromStatus === 'PENDING' && status.get('currentSubmissionId') === submissionId) {
      tx.update(statusRef, { status: 'UNDER_REVIEW', reviewStartedBy: reviewer.username, updatedAt: FieldValue.serverTimestamp() });
      tx.update(subRef, { status: 'UNDER_REVIEW' });
      writeHistory(tx, uid, { type: 'STATUS_CHANGED', submissionId, fromStatus, toStatus: 'UNDER_REVIEW', by: reviewer.username });
      writeAudit(tx, {
        action: 'STATUS_CHANGED',
        actor: reviewer,
        targetUid: uid,
        targetUsername: status.get('username'),
        submissionId,
        fromStatus,
        toStatus: 'UNDER_REVIEW',
      });
      queueNotification(tx, uid, 'UNDER_REVIEW');
      startedReview = true;
    }
  });
  if (startedReview) await push(uid, 'UNDER_REVIEW');
  return { contentType: 'image/jpeg', base64: bytes.toString('base64') };
});

// ── reviewIdDocument ──────────────────────────────────────────────────────────────────────────────

export const reviewIdDocument = onCall(callOpts, async (req) => {
  const reviewer = await requireReviewer(req);
  const body = (req.data ?? {}) as Record<string, unknown>;
  const uid = body.uid;
  const submissionId = body.submissionId;
  if (typeof uid !== 'string' || typeof submissionId !== 'string') throw new HttpsError('invalid-argument', 'Missing document reference.');
  if (uid === reviewer.uid) throw new HttpsError('permission-denied', 'You cannot review your own ID.');
  const checked = validateReview(body, philippineToday());
  if (!checked.value) throw new HttpsError('invalid-argument', checked.error ?? 'Invalid decision.');
  const review = checked.value;
  const toStatus = statusForDecision(review.decision);

  const statusRef = verifications.doc(uid);
  const subRef = statusRef.collection('submissions').doc(submissionId);
  await db.runTransaction(async (tx) => {
    const [status, sub] = await Promise.all([tx.get(statusRef), tx.get(subRef)]);
    if (!status.exists || !sub.exists) throw new HttpsError('not-found', 'Submission not found.');
    const fromStatus = status.get('status') as Status;
    if (status.get('currentSubmissionId') !== submissionId) {
      throw new HttpsError('failed-precondition', 'The learner has sent a newer document. Open the latest one.');
    }
    if (fromStatus !== 'PENDING' && fromStatus !== 'UNDER_REVIEW') {
      throw new HttpsError('failed-precondition', `This document was already decided (${fromStatus}).`);
    }
    const retention = toStatus === 'APPROVED' ? RETENTION_DAYS.approved : RETENTION_DAYS.rejected;
    const decision = {
      decision: review.decision,
      reason: review.reason,
      expiresOn: review.expiresOn,
      reviewerUid: reviewer.uid,
      reviewerUsername: reviewer.username,
      reviewerRole: reviewer.role,
      decidedAt: FieldValue.serverTimestamp(),
    };
    tx.update(subRef, {
      status: toStatus,
      decision,
      imagesDeleteAfter: Timestamp.fromMillis(Date.now() + retention * 86400_000),
    });
    if (review.note) {
      tx.set(subRef.collection('notes').doc(), { text: review.note, by: reviewer.username, at: FieldValue.serverTimestamp() });
    }
    tx.update(statusRef, {
      status: toStatus,
      rejectionReason: toStatus === 'APPROVED' ? null : review.reason,
      expiresOn: toStatus === 'APPROVED' ? review.expiresOn : null,
      expiryWarned: false,
      decidedBy: reviewer.username,
      decidedAt: FieldValue.serverTimestamp(),
      updatedAt: FieldValue.serverTimestamp(),
    });
    writeHistory(tx, uid, { type: 'DECISION', submissionId, fromStatus, toStatus, reason: review.reason, by: reviewer.username });
    writeAudit(tx, {
      action: 'VERIFICATION_DECISION',
      actor: reviewer,
      targetUid: uid,
      targetUsername: status.get('username'),
      submissionId,
      fromStatus,
      toStatus,
      reason: review.reason,
      detail: review.expiresOn ? `expires ${review.expiresOn}` : null,
    });
    queueNotification(tx, uid, toStatus as keyof typeof NOTIFICATION_TEXT, review.reason);
  });
  await push(uid, toStatus as keyof typeof NOTIFICATION_TEXT, review.reason);
  return { status: toStatus };
});

// ── addReviewNote ─────────────────────────────────────────────────────────────────────────────────

export const addReviewNote = onCall(callOpts, async (req) => {
  const reviewer = await requireReviewer(req);
  const { uid, submissionId, note } = (req.data ?? {}) as Record<string, unknown>;
  const text = typeof note === 'string' ? note.trim() : '';
  if (typeof uid !== 'string' || typeof submissionId !== 'string') throw new HttpsError('invalid-argument', 'Missing document reference.');
  if (!text || text.length > LIMITS.noteMax) throw new HttpsError('invalid-argument', `Notes must be 1 to ${LIMITS.noteMax} characters.`);
  const subRef = verifications.doc(uid).collection('submissions').doc(submissionId);
  if (!(await subRef.get()).exists) throw new HttpsError('not-found', 'Submission not found.');
  await db.runTransaction(async (tx) => {
    tx.set(subRef.collection('notes').doc(), { text, by: reviewer.username, at: FieldValue.serverTimestamp() });
    writeAudit(tx, { action: 'NOTE_ADDED', actor: reviewer, targetUid: uid, submissionId });
  });
  return { ok: true };
});

// ── deleteIdDocuments ─────────────────────────────────────────────────────────────────────────────

/** Deletes every stored photo of a learner. The learner can do this for themselves; a super admin for anyone. */
export const deleteIdDocuments = onCall(callOpts, async (req) => {
  const caller = requireUser(req);
  const target = typeof req.data?.uid === 'string' && req.data.uid !== caller.uid ? (req.data.uid as string) : caller.uid;
  let actor: { uid: string; username: string; role: string } = { ...caller, role: 'user' };
  if (target !== caller.uid) {
    const reviewer = await requireReviewer(req);
    if (reviewer.role !== 'super_admin') throw new HttpsError('permission-denied', 'Only a super admin can delete another person\'s documents.');
    actor = reviewer;
  }
  const statusRef = verifications.doc(target);
  const subs = await statusRef.collection('submissions').get();
  for (const sub of subs.docs) {
    const paths = Object.values((sub.get('imagePaths') as Record<string, string> | undefined) ?? {});
    await Promise.all(paths.map(deleteQuietly));
  }
  const hashes = await db.collection('id_document_hashes').where('uid', '==', target).get();

  await db.runTransaction(async (tx) => {
    const status = await tx.get(statusRef);
    const fromStatus = (status.get('status') as Status | undefined) ?? 'NOT_SUBMITTED';
    for (const sub of subs.docs) tx.update(sub.ref, { imagesDeleted: true, imagePaths: {}, imagesDeletedAt: FieldValue.serverTimestamp() });
    for (const h of hashes.docs) tx.delete(h.ref);
    if (status.exists) {
      tx.update(statusRef, { status: 'NOT_SUBMITTED', currentSubmissionId: null, expiresOn: null, updatedAt: FieldValue.serverTimestamp() });
    }
    writeHistory(tx, target, { type: 'DOCUMENTS_DELETED', fromStatus, toStatus: 'NOT_SUBMITTED', by: actor.username });
    writeAudit(tx, {
      action: 'DOCUMENTS_DELETED',
      actor,
      targetUid: target,
      targetUsername: status.get('username'),
      fromStatus,
      toStatus: 'NOT_SUBMITTED',
      detail: `${subs.size} submission(s)`,
    });
    queueNotification(tx, target, 'DELETED');
  });
  return { status: 'NOT_SUBMITTED' };
});

// ── Daily maintenance: expiry and retention ───────────────────────────────────────────────────────

export async function runMaintenance(now: Date = new Date()) {
  const today = philippineToday(now);
  const system = { uid: 'system', username: 'system', role: 'system' };
  const soon = addDays(today, 30);
  let expired = 0;
  let warned = 0;
  let purged = 0;

  const approved = await verifications.where('status', '==', 'APPROVED').where('expiresOn', '<=', soon).get();
  for (const doc of approved.docs) {
    const expiresOn = doc.get('expiresOn') as string | null;
    if (!expiresOn) continue;
    if (expiresOn < today) {
      await db.runTransaction(async (tx) => {
        tx.update(doc.ref, { status: 'EXPIRED', updatedAt: FieldValue.serverTimestamp() });
        writeHistory(tx, doc.id, { type: 'STATUS_CHANGED', fromStatus: 'APPROVED', toStatus: 'EXPIRED', by: 'system' });
        writeAudit(tx, { action: 'STATUS_CHANGED', actor: system, targetUid: doc.id, targetUsername: doc.get('username'), fromStatus: 'APPROVED', toStatus: 'EXPIRED', detail: `expired ${expiresOn}` });
        queueNotification(tx, doc.id, 'EXPIRED');
      });
      await push(doc.id, 'EXPIRED');
      expired++;
    } else if (doc.get('expiryWarned') !== true) {
      await db.runTransaction(async (tx) => {
        tx.update(doc.ref, { expiryWarned: true });
        queueNotification(tx, doc.id, 'EXPIRING_SOON');
      });
      await push(doc.id, 'EXPIRING_SOON');
      warned++;
    }
  }

  const due = await db
    .collectionGroup('submissions')
    .where('imagesDeleteAfter', '<=', Timestamp.fromDate(now))
    .limit(200)
    .get();
  for (const sub of due.docs) {
    if (sub.get('imagesDeleted') === true) continue;
    const paths = Object.values((sub.get('imagePaths') as Record<string, string> | undefined) ?? {});
    await Promise.all(paths.map(deleteQuietly));
    await sub.ref.update({ imagesDeleted: true, imagePaths: {}, imagesDeletedAt: FieldValue.serverTimestamp() });
    const uid = (sub.ref.parent.parent as DocumentReference).id;
    await writeAudit(null, { action: 'RETENTION_PURGE', actor: system, targetUid: uid, submissionId: sub.id, detail: 'photos deleted under the retention policy' });
    purged++;
  }
  return { expired, warned, purged };
}

export const dailyVerificationMaintenance = onSchedule(
  { schedule: 'every day 02:00', timeZone: 'Asia/Manila', region: REGION },
  async () => {
    const result = await runMaintenance();
    logger.info('verification maintenance', result);
  },
);

/** Emulator-only hook so the tests can run the daily job on demand. Never exported in production. */
if (process.env.FUNCTIONS_EMULATOR === 'true') {
  (exports as Record<string, unknown>).runMaintenanceForTests = onCall({ region: REGION }, async (req) => {
    const now = typeof req.data?.now === 'string' ? new Date(req.data.now) : new Date();
    return runMaintenance(now);
  });
}
