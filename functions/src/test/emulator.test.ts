// End-to-end tests against the local Firebase emulators (Auth, Firestore, Storage, Functions).
// Run with:  npm run test:emulator   (never touches the production project)
import assert from 'node:assert/strict';
import { after, before, describe, test } from 'node:test';
import { randomBytes } from 'node:crypto';
import sharp from 'sharp';
import { deleteApp, initializeApp as initClient, type FirebaseApp } from 'firebase/app';
import { connectAuthEmulator, createUserWithEmailAndPassword, getAuth, signInAnonymously } from 'firebase/auth';
import { collection, connectFirestoreEmulator, doc, getDoc, getDocs, getFirestore, setDoc, updateDoc } from 'firebase/firestore';
import { connectFunctionsEmulator, getFunctions, httpsCallable } from 'firebase/functions';
import { connectStorageEmulator, getBytes, getStorage, ref, uploadBytes } from 'firebase/storage';
import { initializeApp as initAdmin } from 'firebase-admin/app';
import { getFirestore as adminFirestore, Timestamp } from 'firebase-admin/firestore';
import { getStorage as adminStorage } from 'firebase-admin/storage';
import { CONSENT_VERSION, EMAIL_DOMAIN } from '../policy';

const PROJECT = 'demo-roadsafe';
const BUCKET = `${PROJECT}.appspot.com`;
const admin = initAdmin({ projectId: PROJECT, storageBucket: BUCKET });
const adb = adminFirestore(admin);
const apps: FirebaseApp[] = [];

interface Client {
  app: FirebaseApp;
  uid: string;
  username: string;
  call: (name: string, data?: unknown) => Promise<any>;
  db: ReturnType<typeof getFirestore>;
  storage: ReturnType<typeof getStorage>;
}

async function client(username: string | null): Promise<Client> {
  const app = initClient({ projectId: PROJECT, apiKey: 'demo-key', storageBucket: BUCKET }, `app-${apps.length}`);
  apps.push(app);
  const auth = getAuth(app);
  connectAuthEmulator(auth, 'http://127.0.0.1:9099', { disableWarnings: true });
  const db = getFirestore(app);
  connectFirestoreEmulator(db, '127.0.0.1', 8080);
  const storage = getStorage(app);
  connectStorageEmulator(storage, '127.0.0.1', 9199);
  const functions = getFunctions(app, 'asia-southeast1');
  connectFunctionsEmulator(functions, '127.0.0.1', 5001);
  const cred = username
    ? await createUserWithEmailAndPassword(auth, `${username}@${EMAIL_DOMAIN}`, 'safeRoad1')
    : await signInAnonymously(auth);
  return {
    app,
    uid: cred.user.uid,
    username: username ?? '',
    db,
    storage,
    call: async (name, data) => (await httpsCallable(functions, name)(data ?? {})).data,
  };
}

async function expectCode(promise: Promise<unknown>, code: string) {
  await assert.rejects(promise, (e: any) => {
    assert.ok(String(e.code).includes(code), `expected ${code}, got ${e.code}: ${e.message}`);
    return true;
  });
}

/** A sharp, ID-card-sized test photo made of random texture. Different seed → different file. */
async function photo(opts: { width?: number; height?: number; blur?: number } = {}) {
  const width = opts.width ?? 1200;
  const height = opts.height ?? 760;
  let img = sharp(randomBytes(width * height * 3), { raw: { width, height, channels: 3 } });
  if (opts.blur) img = img.blur(opts.blur);
  return new Uint8Array(await img.jpeg({ quality: 80 }).toBuffer());
}

let seq = 0;
async function upload(c: Client, files: Record<string, Uint8Array>, contentType = 'image/jpeg') {
  const uploadId = `upload_${Date.now()}_${seq++}`;
  for (const [side, bytes] of Object.entries(files)) {
    await uploadBytes(ref(c.storage, `id_uploads/${c.uid}/${uploadId}/${side}.jpg`), bytes, { contentType });
  }
  return uploadId;
}

function submit(c: Client, uploadId: string, extra: Record<string, unknown> = {}) {
  return c.call('submitIdDocument', {
    docType: 'DRIVERS_LICENSE',
    uploadId,
    sides: ['front', 'back'],
    consentVersion: CONSENT_VERSION,
    deviceChecks: { ocrReadable: true, nameMatch: 'MATCH', dobFound: '2005-03-14', expiryFound: '2030-05-01', idNumberLast4: '6789' },
    ...extra,
  });
}

async function seedProfile(username: string) {
  await adb.doc(`users/${username}`).set({
    username,
    firstName: 'Juan',
    middleName: null,
    lastName: 'Dela Cruz',
    displayName: 'Juan Dela Cruz',
    dateOfBirth: '2005-03-14',
    role: 'user',
  });
}

async function auditActions(uid: string) {
  const snap = await adb.collection('verification_audit').where('targetUid', '==', uid).get();
  return snap.docs.map((d) => d.data());
}

async function notificationTypes(uid: string) {
  const snap = await adb.collection(`user_notifications/${uid}/items`).get();
  return snap.docs.map((d) => d.get('type') as string);
}

let learner: Client;
let other: Client;
let reviewer: Client;
let frontA: Uint8Array;
let backA: Uint8Array;

before(async () => {
  learner = await client('juan_learner');
  other = await client('maria_learner');
  reviewer = await client('officer_one');
  await seedProfile('juan_learner');
  await seedProfile('maria_learner');
  await adb.doc(`admins/${reviewer.uid}`).set({ role: 'admin', username: 'officer_one' });
  frontA = await photo();
  backA = await photo();
});

after(async () => {
  await Promise.all(apps.map((a) => deleteApp(a)));
});

describe('1. upload and submit', () => {
  test('a learner submits both sides of a license', async () => {
    const id = await upload(learner, { front: frontA, back: backA });
    const res = await submit(learner, id);
    assert.equal(res.status, 'PENDING');
    assert.deepEqual(res.flags, []);

    const status = await getDoc(doc(learner.db, `id_verifications/${learner.uid}`));
    assert.equal(status.get('status'), 'PENDING');
    assert.equal(status.get('version'), 1);
    assert.equal(status.get('displayName'), 'Juan Dela Cruz');

    const sub = await adb.doc(`id_verifications/${learner.uid}/submissions/${res.submissionId}`).get();
    assert.equal(sub.get('deviceChecks').idNumberLast4, '6789');
    assert.equal(JSON.stringify(sub.data()).includes('N01'), false, 'no full ID number stored');
    const [frontExists] = await adminStorage(admin).bucket().file(sub.get('imagePaths').front).exists();
    assert.ok(frontExists, 'cleaned photo stored privately');
    const [uploadLeft] = await adminStorage(admin).bucket().file(`id_uploads/${learner.uid}/${id}/front.jpg`).exists();
    assert.equal(uploadLeft, false, 'upload copy removed');
  });

  test('the stored photo has its metadata removed', async () => {
    const status = await adb.doc(`id_verifications/${learner.uid}`).get();
    const sub = await adb.doc(`id_verifications/${learner.uid}/submissions/${status.get('currentSubmissionId')}`).get();
    const [bytes] = await adminStorage(admin).bucket().file(sub.get('imagePaths').front).download();
    const meta = await sharp(bytes).metadata();
    assert.equal(meta.exif, undefined);
    assert.equal(meta.format, 'jpeg');
  });

  test('submission is recorded in the audit trail, history and notifications', async () => {
    assert.ok((await auditActions(learner.uid)).some((a) => a.action === 'DOCUMENT_SUBMITTED' && a.at));
    const history = await getDocs(collection(learner.db, `id_verifications/${learner.uid}/history`));
    assert.equal(history.docs[0].get('type'), 'SUBMITTED');
    assert.deepEqual(await notificationTypes(learner.uid), ['SUBMITTED']);
  });

  test('the same photos cannot be sent twice while waiting', async () => {
    const id = await upload(learner, { front: frontA, back: backA });
    await expectCode(submit(learner, id), 'already-exists');
  });

  test('the privacy notice must be accepted', async () => {
    const id = await upload(other, { front: await photo(), back: await photo() });
    await expectCode(submit(other, id, { consentVersion: 'old' }), 'failed-precondition');
  });

  test('a license without its back is refused', async () => {
    const id = await upload(other, { front: await photo() });
    await expectCode(submit(other, id, { sides: ['front'] }), 'invalid-argument');
  });
});

describe('2. invalid and oversized files', () => {
  test('files over 5 MB are refused by storage', async () => {
    const big = new Uint8Array(5 * 1024 * 1024 + 10);
    big.set([0xff, 0xd8, 0xff]);
    await expectCode(upload(other, { front: big }), 'unauthorized');
  });

  test('non-JPEG content types are refused by storage', async () => {
    await expectCode(upload(other, { front: await photo() }, 'image/png'), 'unauthorized');
    await expectCode(upload(other, { front: await photo() }, 'application/pdf'), 'unauthorized');
  });

  test('a PNG disguised as a JPEG is refused by the server', async () => {
    const png = new Uint8Array(await sharp(randomBytes(900 * 600 * 3), { raw: { width: 900, height: 600, channels: 3 } }).png().toBuffer());
    const id = await upload(other, { front: png, back: await photo() });
    await expectCode(submit(other, id), 'invalid-argument');
  });

  test('a corrupted JPEG is refused', async () => {
    const junk = new Uint8Array(60_000);
    junk.set([0xff, 0xd8, 0xff, 0xe0]);
    const id = await upload(other, { front: junk, back: await photo() });
    await expectCode(submit(other, id), 'invalid-argument');
  });

  test('a photo that is too small is refused', async () => {
    const id = await upload(other, { front: await photo({ width: 500, height: 300 }), back: await photo() });
    await expectCode(submit(other, id), 'invalid-argument');
  });

  test('a blurry photo is accepted but flagged for the reviewer', async () => {
    const third = await client('pedro_learner');
    await seedProfile('pedro_learner');
    const id = await upload(third, { front: await photo({ blur: 12 }), back: await photo() });
    const res = await submit(third, id);
    assert.ok(res.flags.includes('BLURRY_FRONT'), res.flags.join(','));
  });

  test('nobody can upload into another learner\'s folder', async () => {
    const bytes = await photo();
    await expectCode(uploadBytes(ref(other.storage, `id_uploads/${learner.uid}/upload_x12345678/front.jpg`), bytes, { contentType: 'image/jpeg' }), 'unauthorized');
  });

  test('anonymous sessions cannot upload or submit', async () => {
    const anon = await client(null);
    await expectCode(uploadBytes(ref(anon.storage, `id_uploads/${anon.uid}/upload_x12345678/front.jpg`), await photo(), { contentType: 'image/jpeg' }), 'unauthorized');
    await expectCode(anon.call('submitIdDocument', { docType: 'STUDENT_ID', uploadId: 'upload_x12345678', sides: ['front'], consentVersion: CONSENT_VERSION }), 'unauthenticated');
  });

  test('uploads and stored photos cannot be read back by any app user', async () => {
    const status = await adb.doc(`id_verifications/${learner.uid}`).get();
    const sub = await adb.doc(`id_verifications/${learner.uid}/submissions/${status.get('currentSubmissionId')}`).get();
    await expectCode(getBytes(ref(learner.storage, sub.get('imagePaths').front)), 'unauthorized');
    await expectCode(getBytes(ref(reviewer.storage, sub.get('imagePaths').front)), 'unauthorized');
  });
});

describe('3. permissions and database security', () => {
  test('another learner cannot read someone else\'s verification', async () => {
    await expectCode(getDoc(doc(other.db, `id_verifications/${learner.uid}`)), 'permission-denied');
    await expectCode(getDocs(collection(other.db, `id_verifications/${learner.uid}/submissions`)), 'permission-denied');
  });

  test('learners cannot change their own verification status', async () => {
    await expectCode(updateDoc(doc(learner.db, `id_verifications/${learner.uid}`), { status: 'APPROVED' }), 'permission-denied');
    await expectCode(setDoc(doc(learner.db, `id_verifications/${learner.uid}/history/x`), { type: 'DECISION' }), 'permission-denied');
  });

  test('learners cannot read or write the audit trail', async () => {
    await expectCode(getDocs(collection(learner.db, 'verification_audit')), 'permission-denied');
    await expectCode(setDoc(doc(learner.db, 'verification_audit/fake'), { action: 'VERIFICATION_DECISION' }), 'permission-denied');
  });

  test('learners cannot make themselves reviewers', async () => {
    await expectCode(setDoc(doc(learner.db, `admins/${learner.uid}`), { role: 'super_admin' }), 'permission-denied');
  });

  test('learners can only mark their own notifications as read', async () => {
    const items = await getDocs(collection(learner.db, `user_notifications/${learner.uid}/items`));
    const first = items.docs[0].ref;
    await updateDoc(first, { read: true });
    await expectCode(updateDoc(first, { body: 'Your ID was approved' }), 'permission-denied');
    await expectCode(getDocs(collection(other.db, `user_notifications/${learner.uid}/items`)), 'permission-denied');
  });

  test('push tokens can be saved only for yourself', async () => {
    await setDoc(doc(learner.db, `fcm_tokens/${learner.uid}`), { tokens: ['token-a'] });
    await expectCode(setDoc(doc(other.db, `fcm_tokens/${learner.uid}`), { tokens: ['evil'] }), 'permission-denied');
  });

  test('learners cannot view photos or decide', async () => {
    const status = await adb.doc(`id_verifications/${learner.uid}`).get();
    const ref = { uid: learner.uid, submissionId: status.get('currentSubmissionId') };
    await expectCode(other.call('getIdDocumentImage', { ...ref, side: 'front' }), 'permission-denied');
    await expectCode(learner.call('reviewIdDocument', { ...ref, decision: 'APPROVE' }), 'permission-denied');
  });

  test('a deactivated reviewer is refused', async () => {
    const former = await client('former_officer');
    await adb.doc(`admins/${former.uid}`).set({ role: 'admin', active: false });
    const status = await adb.doc(`id_verifications/${learner.uid}`).get();
    await expectCode(former.call('getIdDocumentImage', { uid: learner.uid, submissionId: status.get('currentSubmissionId'), side: 'front' }), 'permission-denied');
  });

  test('reviewers can list pending verifications', async () => {
    const snap = await getDocs(collection(reviewer.db, 'id_verifications'));
    assert.ok(snap.size >= 1);
  });
});

describe('4. review workflow, notifications and audit', () => {
  let submissionId: string;

  test('opening the photo returns it to the reviewer, logs it, and marks the ID Under Review', async () => {
    submissionId = (await adb.doc(`id_verifications/${learner.uid}`).get()).get('currentSubmissionId');
    const img = await reviewer.call('getIdDocumentImage', { uid: learner.uid, submissionId, side: 'front' });
    assert.equal(img.contentType, 'image/jpeg');
    assert.equal(Buffer.from(img.base64, 'base64').subarray(0, 3).toString('hex'), 'ffd8ff');
    assert.equal((await adb.doc(`id_verifications/${learner.uid}`).get()).get('status'), 'UNDER_REVIEW');
    const actions = (await auditActions(learner.uid)).map((a) => a.action);
    assert.ok(actions.includes('DOCUMENT_ACCESSED'));
    assert.ok(actions.includes('STATUS_CHANGED'));
    assert.ok((await notificationTypes(learner.uid)).includes('UNDER_REVIEW'));
  });

  test('rejecting requires a reason', async () => {
    await expectCode(reviewer.call('reviewIdDocument', { uid: learner.uid, submissionId, decision: 'REJECT' }), 'invalid-argument');
  });

  test('a reviewer cannot review their own ID', async () => {
    await expectCode(reviewer.call('reviewIdDocument', { uid: reviewer.uid, submissionId, decision: 'APPROVE' }), 'permission-denied');
  });

  test('rejection is stored with its reason, reviewer and server time', async () => {
    const res = await reviewer.call('reviewIdDocument', {
      uid: learner.uid, submissionId, decision: 'REJECT', reason: 'The back photo is cut off.', note: 'Asked for a clearer photo.',
    });
    assert.equal(res.status, 'REJECTED');
    const status = await getDoc(doc(learner.db, `id_verifications/${learner.uid}`));
    assert.equal(status.get('rejectionReason'), 'The back photo is cut off.');
    const decision = (await auditActions(learner.uid)).find((a) => a.action === 'VERIFICATION_DECISION')!;
    assert.equal(decision.actor.username, 'officer_one');
    assert.equal(decision.reason, 'The back photo is cut off.');
    assert.ok(decision.at instanceof Timestamp, 'server timestamp');
    assert.ok((await notificationTypes(learner.uid)).includes('REJECTED'));
    const notes = await getDocs(collection(reviewer.db, `id_verifications/${learner.uid}/submissions/${submissionId}/notes`));
    assert.equal(notes.docs[0].get('text'), 'Asked for a clearer photo.');
  });

  test('a decided document cannot be decided again', async () => {
    await expectCode(reviewer.call('reviewIdDocument', { uid: learner.uid, submissionId, decision: 'APPROVE' }), 'failed-precondition');
  });

  test('the learner resubmits; reusing the old photo is flagged; approval with expiry works', async () => {
    const id = await upload(learner, { front: frontA, back: await photo() });
    const res = await submit(learner, id);
    assert.ok(res.flags.includes('SAME_IMAGE_AS_EARLIER_SUBMISSION'));
    const status = await adb.doc(`id_verifications/${learner.uid}`).get();
    assert.equal(status.get('version'), 2);
    const approved = await reviewer.call('reviewIdDocument', { uid: learner.uid, submissionId: res.submissionId, decision: 'APPROVE', expiresOn: '2030-05-01' });
    assert.equal(approved.status, 'APPROVED');
    assert.ok((await notificationTypes(learner.uid)).includes('APPROVED'));
  });

  test('an approved learner cannot submit again', async () => {
    const id = await upload(learner, { front: await photo(), back: await photo() });
    await expectCode(submit(learner, id), 'failed-precondition');
  });

  test('the same photo used by another account is flagged as suspicious', async () => {
    const id = await upload(other, { front: frontA, back: await photo() });
    const res = await submit(other, id);
    assert.ok(res.flags.includes('SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT'));
  });

  test('replacing a pending document supersedes the old one and is audited', async () => {
    const before = (await adb.doc(`id_verifications/${other.uid}`).get()).get('currentSubmissionId');
    const id = await upload(other, { front: await photo(), back: await photo() });
    await submit(other, id);
    const old = await adb.doc(`id_verifications/${other.uid}/submissions/${before}`).get();
    assert.equal(old.get('status'), 'SUPERSEDED');
    assert.ok((await auditActions(other.uid)).some((a) => a.action === 'DOCUMENT_REPLACED'));
  });

  test('name and birth-date mismatches reported by the phone are flagged', async () => {
    const id = await upload(other, { front: await photo(), back: await photo() });
    const res = await submit(other, id, {
      deviceChecks: { ocrReadable: true, nameMatch: 'NO_MATCH', dobFound: '1999-01-01', expiryFound: '2030-01-01' },
    });
    assert.ok(res.flags.includes('NAME_MISMATCH'));
    assert.ok(res.flags.includes('BIRTH_DATE_MISMATCH'));
  });

  test('requesting resubmission notifies the learner', async () => {
    const submissionId = (await adb.doc(`id_verifications/${other.uid}`).get()).get('currentSubmissionId');
    await reviewer.call('reviewIdDocument', { uid: other.uid, submissionId, decision: 'REQUEST_RESUBMISSION', reason: 'Name does not match your profile.' });
    assert.ok((await notificationTypes(other.uid)).includes('RESUBMIT_REQUIRED'));
  });
});

describe('5. limits, expiry, retention and deletion', () => {
  test('more than 5 submissions in a day are refused', async () => {
    const busy = await client('busy_learner');
    await seedProfile('busy_learner');
    for (let i = 0; i < 5; i++) {
      const id = await upload(busy, { front: await photo({ width: 800, height: 500 }), back: await photo({ width: 800, height: 500 }) });
      await submit(busy, id);
    }
    const id = await upload(busy, { front: await photo({ width: 800, height: 500 }), back: await photo({ width: 800, height: 500 }) });
    await expectCode(submit(busy, id), 'resource-exhausted');
  });

  test('the daily job expires approved IDs and notifies the learner', async () => {
    await adb.doc(`id_verifications/${learner.uid}`).update({ expiresOn: '2026-01-01' });
    const result = await reviewer.call('runMaintenanceForTests', {});
    assert.ok(result.expired >= 1);
    assert.equal((await adb.doc(`id_verifications/${learner.uid}`).get()).get('status'), 'EXPIRED');
    assert.ok((await notificationTypes(learner.uid)).includes('EXPIRED'));
  });

  test('the daily job deletes photos whose retention period has ended', async () => {
    const subs = await adb.collection(`id_verifications/${learner.uid}/submissions`).get();
    const target = subs.docs.find((d) => d.get('status') === 'REJECTED')!;
    const path = target.get('imagePaths').front as string;
    await target.ref.update({ imagesDeleteAfter: Timestamp.fromMillis(Date.now() - 1000) });
    await reviewer.call('runMaintenanceForTests', {});
    const [exists] = await adminStorage(admin).bucket().file(path).exists();
    assert.equal(exists, false);
    assert.equal((await target.ref.get()).get('imagesDeleted'), true);
    assert.ok((await auditActions(learner.uid)).some((a) => a.action === 'RETENTION_PURGE'));
  });

  test('only a super admin may delete someone else\'s documents', async () => {
    await expectCode(reviewer.call('deleteIdDocuments', { uid: other.uid }), 'permission-denied');
  });

  test('a learner can delete all of their ID photos', async () => {
    const subs = await adb.collection(`id_verifications/${other.uid}/submissions`).get();
    const paths = subs.docs.flatMap((d) => Object.values(d.get('imagePaths') ?? {})) as string[];
    assert.ok(paths.length > 0);
    const res = await other.call('deleteIdDocuments', {});
    assert.equal(res.status, 'NOT_SUBMITTED');
    for (const p of paths) {
      const [exists] = await adminStorage(admin).bucket().file(p).exists();
      assert.equal(exists, false, p);
    }
    assert.ok((await auditActions(other.uid)).some((a) => a.action === 'DOCUMENTS_DELETED'));
    const hashes = await adb.collection('id_document_hashes').where('uid', '==', other.uid).get();
    assert.equal(hashes.size, 0);
  });
});
