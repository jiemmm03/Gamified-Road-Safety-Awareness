# ID verification: retention (DRAFT)

The DPO should confirm these periods. To change them, edit `RETENTION_DAYS` in `functions/src/policy.ts` and the matching constants in `IdVerificationModels.kt`, which set the text the learner sees.

| What | Kept for | How it is removed |
|---|---|---|
| ID photos, approved | 90 days after approval | The daily job at 02:00 Asia/Manila |
| ID photos, rejected or resubmission requested | 30 days after the decision | The daily job |
| ID photos, replaced by a newer submission | 30 days | The daily job |
| ID photos, learner asks to delete | Immediately | "Delete my ID photos" button (`deleteIdDocuments`) |
| Uploads in `id_uploads/` | Until the server processes them; they are deleted at once | `submitIdDocument` |
| Status, decision, reason, history | As long as the account exists | Not removed automatically |
| Audit trail (`verification_audit`) | As long as the account exists | Nobody can edit or delete it from the app |
| Consent records | As long as the account exists | Not removed automatically |
| Photo fingerprints (SHA-256, used to spot reuse) | As long as the account exists | Not removed automatically. They cannot be turned back into a photo. |

The audit trail never contains photos, full ID numbers or OCR text.

Google Cloud Storage soft delete can keep a deleted object for up to 7 days. Turn soft delete off on the bucket if that is not acceptable.
