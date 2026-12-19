// Pure rules for ID verification: no Firebase calls here, so all of it is unit-tested.
// The Android app mirrors the shared constants in auth/FirebaseIdentity.kt and idverification/IdVerificationModels.kt.

/** Firebase Auth accounts are username@this-domain. The address is an identifier only; no mail is sent. */
export const EMAIL_DOMAIN = 'learners.gamifiedroadsafetyawareness.firebaseapp.com';

/** Bump when the consent text changes; the app must send the same version. */
export const CONSENT_VERSION = '2026-12-19';

export const DOC_TYPES = ['DRIVERS_LICENSE', 'STUDENT_ID'] as const;
export type DocType = (typeof DOC_TYPES)[number];
export const SIDES = ['front', 'back'] as const;
export type Side = (typeof SIDES)[number];

export type Status =
  | 'NOT_SUBMITTED'
  | 'PENDING'
  | 'UNDER_REVIEW'
  | 'APPROVED'
  | 'REJECTED'
  | 'RESUBMIT_REQUIRED'
  | 'EXPIRED';

export type Decision = 'APPROVE' | 'REJECT' | 'REQUEST_RESUBMISSION';

export const LIMITS = {
  maxUploadBytes: 5 * 1024 * 1024,
  minUploadBytes: 2 * 1024,
  minWidth: 600,
  minHeight: 380,
  maxPixels: 30_000_000,
  storedMaxEdge: 2000,
  submissionsPerDay: 5,
  reasonMin: 5,
  reasonMax: 500,
  noteMax: 1000,
  /** Laplacian variance below this is flagged as blurry (advisory, never an automatic rejection). */
  blurThreshold: 60,
  darkThreshold: 50,
  brightThreshold: 235,
};

/** Retention (days). Drafted defaults, to be confirmed by the LGU's Data Protection Officer. */
export const RETENTION_DAYS = {
  superseded: 30,
  rejected: 30,
  approved: 90,
};

export const USERNAME_PATTERN = /^[a-z0-9_]{3,30}$/;
const ISO_DATE = /^\d{4}-\d{2}-\d{2}$/;

export function usernameFromEmail(email: string | undefined | null): string | null {
  if (!email) return null;
  const lower = email.toLowerCase();
  const suffix = '@' + EMAIL_DOMAIN;
  if (!lower.endsWith(suffix)) return null;
  const local = lower.slice(0, -suffix.length);
  return USERNAME_PATTERN.test(local) ? local : null;
}

export function requiredSides(docType: DocType): Side[] {
  return docType === 'DRIVERS_LICENSE' ? ['front', 'back'] : ['front'];
}

export function isRealIsoDate(value: unknown): value is string {
  if (typeof value !== 'string' || !ISO_DATE.test(value)) return false;
  const [y, m, d] = value.split('-').map(Number);
  const date = new Date(Date.UTC(y, m - 1, d));
  return date.getUTCFullYear() === y && date.getUTCMonth() === m - 1 && date.getUTCDate() === d && y >= 1900;
}

/** Today's date in the Philippines (UTC+8), as yyyy-MM-dd. */
export function philippineToday(now: Date = new Date()): string {
  return new Date(now.getTime() + 8 * 3600 * 1000).toISOString().slice(0, 10);
}

export function addDays(isoDate: string, days: number): string {
  const [y, m, d] = isoDate.split('-').map(Number);
  return new Date(Date.UTC(y, m - 1, d + days)).toISOString().slice(0, 10);
}

/** Whole years; a 29 February birthday counts from 1 March (same as the app and firestore.rules). */
export function ageOn(dobIso: string, todayIso: string): number {
  const [by, bm, bd] = dobIso.split('-').map(Number);
  const [ty, tm, td] = todayIso.split('-').map(Number);
  const passed = tm > bm || (tm === bm && td >= bd);
  return ty - by - (passed ? 0 : 1);
}

export type NameMatch = 'MATCH' | 'PARTIAL' | 'NO_MATCH' | 'UNKNOWN';

/** What the phone's OCR found. Untrusted: stored as advice for reviewers only. */
export interface DeviceChecks {
  ocrReadable: boolean;
  nameMatch: NameMatch;
  dobFound: string | null;
  expiryFound: string | null;
  idNumberLast4: string | null;
}

/** Keeps only well-formed values from the phone's OCR report; anything else becomes "unknown". */
export function sanitizeDeviceChecks(raw: unknown): DeviceChecks {
  const r = (raw && typeof raw === 'object' ? raw : {}) as Record<string, unknown>;
  const nameMatch = ['MATCH', 'PARTIAL', 'NO_MATCH'].includes(r.nameMatch as string)
    ? (r.nameMatch as NameMatch)
    : 'UNKNOWN';
  const last4 = typeof r.idNumberLast4 === 'string' && /^[A-Z0-9]{4}$/.test(r.idNumberLast4) ? r.idNumberLast4 : null;
  return {
    ocrReadable: r.ocrReadable === true,
    nameMatch,
    dobFound: isRealIsoDate(r.dobFound) ? r.dobFound : null,
    expiryFound: isRealIsoDate(r.expiryFound) ? r.expiryFound : null,
    idNumberLast4: last4,
  };
}

export interface SideQuality {
  width: number;
  height: number;
  blurVariance: number;
  meanBrightness: number;
}

export interface Profile {
  firstName: string;
  middleName: string | null;
  lastName: string;
  dateOfBirth: string | null;
}

/**
 * Flags for the reviewer. None of them approves or rejects anything by itself.
 */
export function computeFlags(input: {
  docType: DocType;
  profile: Profile;
  device: DeviceChecks;
  quality: Partial<Record<Side, SideQuality>>;
  duplicateOfOtherUser: boolean;
  sameImageAsEarlierSubmission: boolean;
  today: string;
}): string[] {
  const flags: string[] = [];
  const { device, profile, quality, today } = input;

  for (const side of SIDES) {
    const q = quality[side];
    if (!q) continue;
    if (q.blurVariance < LIMITS.blurThreshold) flags.push(`BLURRY_${side.toUpperCase()}`);
    if (q.meanBrightness < LIMITS.darkThreshold) flags.push(`TOO_DARK_${side.toUpperCase()}`);
    if (q.meanBrightness > LIMITS.brightThreshold) flags.push(`TOO_BRIGHT_${side.toUpperCase()}`);
  }
  if (input.docType === 'STUDENT_ID' && !quality.back) flags.push('NO_BACK_IMAGE');

  if (!device.ocrReadable) flags.push('TEXT_NOT_READABLE');
  if (device.nameMatch === 'NO_MATCH') flags.push('NAME_MISMATCH');
  if (device.nameMatch === 'PARTIAL') flags.push('NAME_PARTIAL_MATCH');

  if (!profile.dateOfBirth) {
    flags.push('PROFILE_HAS_NO_BIRTH_DATE');
  } else if (device.dobFound) {
    if (device.dobFound !== profile.dateOfBirth) flags.push('BIRTH_DATE_MISMATCH');
  } else {
    flags.push('BIRTH_DATE_NOT_FOUND');
  }
  const dobForAge = device.dobFound ?? profile.dateOfBirth;
  if (dobForAge && ageOn(dobForAge, today) < 16) flags.push('UNDER_16');

  if (input.docType === 'DRIVERS_LICENSE') {
    if (!device.expiryFound) flags.push('EXPIRY_NOT_FOUND');
    else if (device.expiryFound < today) flags.push('DOCUMENT_EXPIRED');
  } else if (device.expiryFound && device.expiryFound < today) {
    flags.push('DOCUMENT_EXPIRED');
  }

  if (input.duplicateOfOtherUser) flags.push('SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT');
  if (input.sameImageAsEarlierSubmission) flags.push('SAME_IMAGE_AS_EARLIER_SUBMISSION');
  return flags;
}

/** Flags that deserve a closer look; shown in red to reviewers. */
export const SUSPICIOUS_FLAGS = new Set([
  'SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT',
  'NAME_MISMATCH',
  'BIRTH_DATE_MISMATCH',
  'UNDER_16',
  'DOCUMENT_EXPIRED',
]);

export interface ReviewInput {
  decision: Decision;
  reason: string | null;
  note: string | null;
  expiresOn: string | null;
}

/** Validates a reviewer's decision. Returns an error message, or null when valid. */
export function validateReview(raw: Record<string, unknown>, today: string): { value?: ReviewInput; error?: string } {
  const decision = raw.decision;
  if (decision !== 'APPROVE' && decision !== 'REJECT' && decision !== 'REQUEST_RESUBMISSION') {
    return { error: 'Unknown decision.' };
  }
  const reason = typeof raw.reason === 'string' ? raw.reason.trim() : '';
  const note = typeof raw.note === 'string' ? raw.note.trim() : '';
  if (decision !== 'APPROVE' && reason.length < LIMITS.reasonMin) {
    return { error: `A reason of at least ${LIMITS.reasonMin} characters is required.` };
  }
  if (reason.length > LIMITS.reasonMax) return { error: `Reason must be ${LIMITS.reasonMax} characters or fewer.` };
  if (note.length > LIMITS.noteMax) return { error: `Note must be ${LIMITS.noteMax} characters or fewer.` };
  let expiresOn: string | null = null;
  if (raw.expiresOn !== undefined && raw.expiresOn !== null && raw.expiresOn !== '') {
    if (!isRealIsoDate(raw.expiresOn)) return { error: 'Expiry date must be a real date (yyyy-MM-dd).' };
    if (decision === 'APPROVE' && raw.expiresOn < today) return { error: 'Cannot approve a document that has already expired.' };
    expiresOn = raw.expiresOn;
  }
  return { value: { decision, reason: reason || null, note: note || null, expiresOn } };
}

export function statusForDecision(decision: Decision): Status {
  return decision === 'APPROVE' ? 'APPROVED' : decision === 'REJECT' ? 'REJECTED' : 'RESUBMIT_REQUIRED';
}

/** JPEG files start with FF D8 FF. Anything else is refused, whatever its name or declared type. */
export function looksLikeJpeg(bytes: Uint8Array): boolean {
  return bytes.length > 3 && bytes[0] === 0xff && bytes[1] === 0xd8 && bytes[2] === 0xff;
}

/** Variance of the 4-neighbour Laplacian over an 8-bit greyscale image; low means blurry. Same as the app. */
export function laplacianVariance(gray: Uint8Array, width: number, height: number): number {
  if (width < 3 || height < 3) return 0;
  let sum = 0;
  let sumSq = 0;
  let n = 0;
  for (let y = 1; y < height - 1; y++) {
    const row = y * width;
    for (let x = 1; x < width - 1; x++) {
      const i = row + x;
      const lap = gray[i - width] + gray[i + width] + gray[i - 1] + gray[i + 1] - 4 * gray[i];
      sum += lap;
      sumSq += lap * lap;
      n++;
    }
  }
  const mean = sum / n;
  return sumSq / n - mean * mean;
}

export function meanOf(gray: Uint8Array): number {
  let s = 0;
  for (let i = 0; i < gray.length; i++) s += gray[i];
  return gray.length ? s / gray.length : 0;
}

/** Lower-case "first middle last" for reviewer search. */
export function searchName(profile: Profile, username: string): string {
  return [profile.firstName, profile.middleName, profile.lastName, username]
    .filter(Boolean)
    .join(' ')
    .toLowerCase();
}

export const NOTIFICATION_TEXT: Record<string, { title: string; body: (reason?: string | null) => string }> = {
  SUBMITTED: { title: 'ID submitted', body: () => 'We received your ID. A reviewer will check it soon.' },
  UNDER_REVIEW: { title: 'ID under review', body: () => 'A reviewer is now checking your ID.' },
  APPROVED: { title: 'ID approved', body: () => 'Your ID has been verified.' },
  REJECTED: {
    title: 'ID not approved',
    body: (reason) => `Your ID was not approved. Reason: ${reason ?? 'not given'}`,
  },
  RESUBMIT_REQUIRED: {
    title: 'Please submit your ID again',
    body: (reason) => `A reviewer asked you to submit your ID again. Reason: ${reason ?? 'not given'}`,
  },
  EXPIRING_SOON: { title: 'ID expiring soon', body: () => 'Your verified ID expires within 30 days. Please submit your renewed ID.' },
  EXPIRED: { title: 'ID expired', body: () => 'Your verified ID has expired. Please submit a valid ID.' },
  DELETED: { title: 'ID documents deleted', body: () => 'Your ID photos were deleted.' },
};
