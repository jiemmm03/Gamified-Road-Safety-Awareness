# ID verification: deployment

Written for the person who owns the Firebase project. Nothing in this folder has been deployed yet.

## What gets deployed

| Part | File | Notes |
|---|---|---|
| Firestore rules | `firestore.rules` | Adds the ID-verification rules. The old collections are still open (`if true`), as before. |
| Firestore indexes | `firestore.indexes.json` | Two indexes for the reviewer queue, plus one field override for the retention job. |
| Storage rules | `storage.rules` | Learners may only upload `id_uploads/{their uid}/…/front.jpg` or `back.jpg`, as JPEG files up to 5 MB. Nobody can read Storage from the app. |
| Cloud Functions | `functions/` | Node 22, region `asia-southeast1`. |

### Callable functions (the API)

| Function | Who may call it | What it does |
|---|---|---|
| `submitIdDocument` | A learner signed in with their username | Checks each uploaded photo again (size, JPEG, dimensions, blur, brightness, duplicates). Strips EXIF data, moves the photos to private storage, creates the submission, records consent, history, audit and a notification. Limit: 5 submissions per 24 hours. |
| `getIdDocumentImage` | A reviewer | Returns one photo. Every view is written to the audit trail. On the first view, Pending becomes Under review. |
| `reviewIdDocument` | A reviewer (not their own ID) | Approve, reject or request resubmission. A reason is required for reject and resubmit. The learner is notified. |
| `addReviewNote` | A reviewer | Internal note on a submission. |
| `deleteIdDocuments` | The learner (own photos), or a super admin | Deletes the photos. The decision record stays. |
| `dailyVerificationMaintenance` | Scheduler, 02:00 Asia/Manila | Marks expired IDs, sends 30-day expiry warnings, deletes photos past retention. |

### New collections

There is no migration, and nothing that exists today is changed or deleted. The new collections are:

- `admins/{uid}`
- `id_verifications/{uid}`, with the subcollections `submissions`, `submissions/*/notes` and `history`
- `verification_audit`
- `id_document_hashes`
- `id_consents/{uid}/records`
- `user_notifications/{uid}/items`
- `fcm_tokens/{uid}`

The `users/{username}` records are only read.

## Steps

1. **Blaze plan.** Upgrade the project to Blaze, which Cloud Functions and the scheduler need. In Google Cloud Billing, set a **budget alert**; ₱500 a month is a reasonable start.
2. **Email/Password sign-in.** In Authentication → Sign-in method, enable Email/Password. Leave Anonymous enabled, because the existing sync still uses it.
3. **Storage bucket.** In Storage, create the default bucket in `asia-southeast1`.
4. **Select the project.** Run `firebase use --add` and pick the project. This creates `.firebaserc`.
5. **Install and test the functions:**
   ```
   cd functions
   npm ci
   npm run build
   npm run test:unit
   npm run test:emulator
   ```
6. **Deploy the rules and indexes:**
   ```
   firebase deploy --only firestore:rules,firestore:indexes,storage
   ```
   If the CLI asks whether to delete indexes that are not in `firestore.indexes.json`, answer **No**.
7. **Deploy the functions:** `firebase deploy --only functions`
8. **Install the new app build** on the reviewers' phones and the learners' phones.
9. **Grant reviewers.** Each admin or super admin does the following:
   1. Logs out and logs back in on the new app, which creates their Firebase login.
   2. Opens Management → ID Verification. The screen says "Not authorized" and shows a reviewer ID.
   3. Sends that reviewer ID to the project owner.

   The owner then runs:
   ```
   gcloud auth application-default login
   node tools/admin-setup/grant-reviewer.mjs grant --project <id> --uid <reviewer-id> --username <username> --role admin
   ```
   Use `--role super_admin` for the super admin. Use `list` to see reviewers and `revoke --uid …` to remove one.

## Things to know

- **Existing learners** get a Firebase login the next time they log in. Anyone still logged in from before the update must log out and back in before they can submit an ID. The app tells them so.
- **Passwords reset by an admin** in the app do not reach Firebase. Such a learner cannot link until a super admin deletes their Firebase login in the console; the next login then creates a fresh one.
- **Deleted photos** may stay in Google Cloud Storage's soft-delete area for up to 7 days. To avoid this, turn soft delete off for the bucket.
- **App Check** is not enforced yet. It is a good follow-up: enable Play Integrity, then add `enforceAppCheck: true` to the callables.
- **Reviewers** cannot approve their own ID.
- **OCR results** come from the learner's phone and are only hints for the reviewer. The app never approves anything automatically.
- **Language:** the new screens are in English only. A Filipino translation is still to do.
- **Legal review:** have the privacy notice (`PRIVACY_NOTICE.md`) and the retention periods (`RETENTION_POLICY.md`) checked by the LGU's Data Protection Officer before going live.
