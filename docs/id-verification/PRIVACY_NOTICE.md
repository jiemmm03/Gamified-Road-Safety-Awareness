# ID verification privacy notice (DRAFT)

**Status:** draft for the Municipality of Dagami's Data Protection Officer to review under the Data Privacy Act of 2012 (R.A. 10173) and its IRR. Not legal advice.
**Consent version:** `2026-12-19`. If you change the text, change `CONSENT_VERSION` in both `functions/src/policy.ts` and `IdVerificationModels.kt` so learners are asked again.

The app shows this text before any ID is collected. The learner must tick "I have read this notice and I agree to submit my ID for verification." Each acceptance is recorded in `id_consents/{uid}/records`, with the version and the time.

## What we collect
- Photos of the front and back of your driver's license or student ID.
- Details your phone reads from those photos:
  - whether your name matches
  - your date of birth
  - the expiry date
  - the last 4 characters of the ID number

The full ID number is not stored.

## Why
Only to confirm that you are the person registered for road safety training with the Municipality of Dagami.

## Who can see it
Only authorized municipal reviewers can see your ID. Every time a reviewer opens it, the view is recorded. Your photos are never public and are not shared with other users.

## How long we keep it
- Photos are deleted 90 days after approval, 30 days after rejection, and 30 days after you replace them.
- The record of the decision is kept with your account.

## Your rights
You may access, correct or delete your data, or withdraw this consent at any time. To do so, use "Delete my ID photos" on the ID Verification screen, or contact the Municipality of Dagami's Data Protection Officer.

Submitting an ID is optional.

## Points for the DPO to decide
- The DPO's contact details, to add to the notice.
- Whether the retention periods are right (see `RETENTION_POLICY.md`).
- Whether learners aged 16–17 need a parent's or guardian's consent.
- Whether a Filipino or Waray version of the notice is required.
