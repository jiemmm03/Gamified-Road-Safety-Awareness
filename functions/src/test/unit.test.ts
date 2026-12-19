import assert from 'node:assert/strict';
import { test } from 'node:test';
import {
  EMAIL_DOMAIN,
  ageOn,
  computeFlags,
  isRealIsoDate,
  laplacianVariance,
  looksLikeJpeg,
  philippineToday,
  requiredSides,
  sanitizeDeviceChecks,
  usernameFromEmail,
  validateReview,
  type Profile,
} from '../policy';

const profile: Profile = { firstName: 'Juan', middleName: null, lastName: 'Dela Cruz', dateOfBirth: '2005-03-14' };
const goodQuality = { width: 1600, height: 1000, blurVariance: 400, meanBrightness: 130 };

test('usernames come only from app accounts', () => {
  assert.equal(usernameFromEmail(`juan_16@${EMAIL_DOMAIN}`), 'juan_16');
  assert.equal(usernameFromEmail(`JUAN_16@${EMAIL_DOMAIN.toUpperCase()}`), 'juan_16');
  assert.equal(usernameFromEmail('juan@gmail.com'), null);
  assert.equal(usernameFromEmail(`a@${EMAIL_DOMAIN}`), null);
  assert.equal(usernameFromEmail(`bad-name@${EMAIL_DOMAIN}`), null);
  assert.equal(usernameFromEmail(undefined), null);
});

test('a driver\'s license needs both sides; a student ID needs the front', () => {
  assert.deepEqual(requiredSides('DRIVERS_LICENSE'), ['front', 'back']);
  assert.deepEqual(requiredSides('STUDENT_ID'), ['front']);
});

test('dates and ages', () => {
  assert.ok(isRealIsoDate('2000-02-29'));
  assert.ok(!isRealIsoDate('2001-02-29'));
  assert.ok(!isRealIsoDate('2001-13-01'));
  assert.ok(!isRealIsoDate('01/02/2001'));
  assert.equal(ageOn('2008-02-29', '2024-02-28'), 15);
  assert.equal(ageOn('2008-02-29', '2024-02-29'), 16);
  assert.equal(philippineToday(new Date('2026-12-19T17:00:00Z')), '2026-12-20');
});

test('the phone\'s OCR report is sanitized', () => {
  const clean = sanitizeDeviceChecks({
    ocrReadable: true,
    nameMatch: 'MATCH',
    dobFound: '2005-03-14',
    expiryFound: 'not a date',
    idNumberLast4: 'N01-23-456789',
    extra: 'ignored',
  });
  assert.deepEqual(clean, { ocrReadable: true, nameMatch: 'MATCH', dobFound: '2005-03-14', expiryFound: null, idNumberLast4: null });
  assert.equal(sanitizeDeviceChecks(null).nameMatch, 'UNKNOWN');
  assert.equal(sanitizeDeviceChecks({ nameMatch: 'APPROVED' }).nameMatch, 'UNKNOWN');
});

test('a clean license has no flags', () => {
  const flags = computeFlags({
    docType: 'DRIVERS_LICENSE',
    profile,
    device: { ocrReadable: true, nameMatch: 'MATCH', dobFound: '2005-03-14', expiryFound: '2030-01-01', idNumberLast4: '6789' },
    quality: { front: goodQuality, back: goodQuality },
    duplicateOfOtherUser: false,
    sameImageAsEarlierSubmission: false,
    today: '2026-12-19',
  });
  assert.deepEqual(flags, []);
});

test('problems become flags for the reviewer', () => {
  const flags = computeFlags({
    docType: 'DRIVERS_LICENSE',
    profile,
    device: { ocrReadable: false, nameMatch: 'NO_MATCH', dobFound: '2012-01-01', expiryFound: '2025-01-01', idNumberLast4: null },
    quality: { front: { ...goodQuality, blurVariance: 10, meanBrightness: 20 }, back: { ...goodQuality, meanBrightness: 250 } },
    duplicateOfOtherUser: true,
    sameImageAsEarlierSubmission: true,
    today: '2026-12-19',
  });
  for (const f of [
    'BLURRY_FRONT', 'TOO_DARK_FRONT', 'TOO_BRIGHT_BACK', 'TEXT_NOT_READABLE', 'NAME_MISMATCH', 'BIRTH_DATE_MISMATCH',
    'UNDER_16', 'DOCUMENT_EXPIRED', 'SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT', 'SAME_IMAGE_AS_EARLIER_SUBMISSION',
  ]) {
    assert.ok(flags.includes(f), `${f} missing from ${flags.join(',')}`);
  }
});

test('missing OCR values are flagged, not treated as matches', () => {
  const flags = computeFlags({
    docType: 'STUDENT_ID',
    profile: { ...profile, dateOfBirth: null },
    device: { ocrReadable: true, nameMatch: 'UNKNOWN', dobFound: null, expiryFound: null, idNumberLast4: null },
    quality: { front: goodQuality },
    duplicateOfOtherUser: false,
    sameImageAsEarlierSubmission: false,
    today: '2026-12-19',
  });
  assert.ok(flags.includes('PROFILE_HAS_NO_BIRTH_DATE'));
  assert.ok(flags.includes('NO_BACK_IMAGE'));
  assert.ok(!flags.includes('EXPIRY_NOT_FOUND'), 'student IDs often have no expiry');
});

test('review decisions are validated', () => {
  const today = '2026-12-19';
  assert.ok(validateReview({ decision: 'APPROVE' }, today).value);
  assert.match(validateReview({ decision: 'REJECT' }, today).error!, /reason/);
  assert.match(validateReview({ decision: 'REJECT', reason: 'bad' }, today).error!, /reason/);
  assert.equal(validateReview({ decision: 'REJECT', reason: '  Photo is blurry  ' }, today).value!.reason, 'Photo is blurry');
  assert.match(validateReview({ decision: 'REQUEST_RESUBMISSION', reason: '' }, today).error!, /reason/);
  assert.match(validateReview({ decision: 'APPROVE', expiresOn: '2020-01-01' }, today).error!, /expired/);
  assert.match(validateReview({ decision: 'APPROVE', expiresOn: '2030-02-30' }, today).error!, /real date/);
  assert.match(validateReview({ decision: 'DELETE_EVERYTHING' }, today).error!, /Unknown/);
  assert.match(validateReview({ decision: 'APPROVE', note: 'x'.repeat(1001) }, today).error!, /Note/);
});

test('only real JPEG bytes pass', () => {
  assert.ok(looksLikeJpeg(new Uint8Array([0xff, 0xd8, 0xff, 0xe0, 0])));
  assert.ok(!looksLikeJpeg(new Uint8Array([0x89, 0x50, 0x4e, 0x47, 0])));
  assert.ok(!looksLikeJpeg(new Uint8Array([0x25, 0x50, 0x44, 0x46, 0])));
});

test('blur measure: a sharp pattern scores far higher than a flat one', () => {
  const w = 50;
  const h = 50;
  const checker = new Uint8Array(w * h).map((_, i) => (((i % w) + Math.floor(i / w)) % 2 ? 255 : 0));
  const flat = new Uint8Array(w * h).fill(128);
  assert.ok(laplacianVariance(checker, w, h) > 10_000);
  assert.equal(laplacianVariance(flat, w, h), 0);
});
