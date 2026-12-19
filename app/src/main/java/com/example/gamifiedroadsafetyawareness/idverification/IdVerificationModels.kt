package com.example.gamifiedroadsafetyawareness.idverification

/** Values shared with the Cloud Functions (functions/src/policy.ts). Keep them in step. */
object IdVerificationPolicy {
    /** Version of the privacy notice the learner accepts. Must equal CONSENT_VERSION on the server. */
    const val CONSENT_VERSION = "2026-12-19"
    const val FUNCTIONS_REGION = "asia-southeast1"
    const val MAX_UPLOAD_BYTES = 5 * 1024 * 1024
    const val MIN_LONG_EDGE = 600
    const val MIN_SHORT_EDGE = 380
    const val BLUR_WARNING = 60.0
    const val BLUR_BLOCK = 15.0
    const val DARK = 50.0
    const val BRIGHT = 235.0
    const val RETENTION_DAYS_SUPERSEDED = 30
    const val RETENTION_DAYS_REJECTED = 30
    const val RETENTION_DAYS_APPROVED = 90
}

enum class VerificationStatus(val label: String) {
    NOT_SUBMITTED("Not submitted"),
    PENDING("Pending review"),
    UNDER_REVIEW("Under review"),
    APPROVED("Verified"),
    REJECTED("Rejected"),
    RESUBMIT_REQUIRED("Resubmission needed"),
    EXPIRED("Expired");

    /** Whether the learner may send a (new) document in this state. */
    val canSubmit: Boolean get() = this != APPROVED

    companion object {
        fun from(value: String?): VerificationStatus = entries.firstOrNull { it.name == value } ?: NOT_SUBMITTED
    }
}

enum class IdDocType(val label: String, val needsBack: Boolean) {
    DRIVERS_LICENSE("Driver's License", needsBack = true),
    STUDENT_ID("Student ID", needsBack = false);

    companion object {
        fun from(value: String?): IdDocType? = entries.firstOrNull { it.name == value }
    }
}

enum class DocSide(val wire: String, val label: String) { FRONT("front", "Front"), BACK("back", "Back") }

enum class NameMatch { MATCH, PARTIAL, NO_MATCH, UNKNOWN }

/** What the phone read from the ID. Sent to the server as advice for the reviewer, never as proof. */
data class DeviceChecks(
    val ocrReadable: Boolean,
    val nameMatch: NameMatch,
    val dobFound: String?,
    val expiryFound: String?,
    val idNumberLast4: String?
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "ocrReadable" to ocrReadable,
        "nameMatch" to nameMatch.name,
        "dobFound" to dobFound,
        "expiryFound" to expiryFound,
        "idNumberLast4" to idNumberLast4
    )

    companion object {
        val NONE = DeviceChecks(false, NameMatch.UNKNOWN, null, null, null)

        /** Combines the readings of both sides: the first value found wins; names use the better match. */
        fun combine(a: DeviceChecks, b: DeviceChecks?): DeviceChecks {
            if (b == null) return a
            val rank = listOf(NameMatch.MATCH, NameMatch.PARTIAL, NameMatch.NO_MATCH, NameMatch.UNKNOWN)
            return DeviceChecks(
                ocrReadable = a.ocrReadable || b.ocrReadable,
                nameMatch = listOf(a.nameMatch, b.nameMatch).minByOrNull { rank.indexOf(it) } ?: NameMatch.UNKNOWN,
                dobFound = a.dobFound ?: b.dobFound,
                expiryFound = a.expiryFound ?: b.expiryFound,
                idNumberLast4 = a.idNumberLast4 ?: b.idNumberLast4
            )
        }
    }
}

data class VerificationRecord(
    val uid: String,
    val username: String,
    val displayName: String,
    val searchName: String,
    val status: VerificationStatus,
    val docType: IdDocType?,
    val version: Int,
    val currentSubmissionId: String?,
    val flagCount: Int,
    val rejectionReason: String?,
    val expiresOn: String?,
    val updatedAtMillis: Long?
)

data class ProfileSnapshot(val firstName: String, val middleName: String?, val lastName: String, val dateOfBirth: String?) {
    val fullName: String get() = listOfNotNull(firstName, middleName, lastName).filter { it.isNotBlank() }.joinToString(" ")
}

data class SideQualityInfo(val width: Int, val height: Int, val blurVariance: Int, val meanBrightness: Int)

data class ReviewDecision(
    val decision: String,
    val reason: String?,
    val expiresOn: String?,
    val reviewerUsername: String,
    val decidedAtMillis: Long?
)

data class SubmissionDetail(
    val id: String,
    val version: Int,
    val docType: IdDocType?,
    val status: String,
    val sides: List<DocSide>,
    val flags: List<String>,
    val quality: Map<DocSide, SideQualityInfo>,
    val deviceChecks: DeviceChecks,
    val profile: ProfileSnapshot,
    val createdAtMillis: Long?,
    val decision: ReviewDecision?,
    val imagesDeleted: Boolean
)

data class HistoryEvent(
    val type: String,
    val fromStatus: String?,
    val toStatus: String?,
    val reason: String?,
    val by: String?,
    val atMillis: Long?
)

data class ReviewNote(val text: String, val by: String, val atMillis: Long?)

data class UserNotification(
    val id: String,
    val type: String,
    val title: String,
    val body: String,
    val read: Boolean,
    val createdAtMillis: Long?
)

enum class ReviewerRole { ADMIN, SUPER_ADMIN }

/** Plain-language labels for the server's flags. Red ones deserve a closer look. */
object FlagLabels {
    private val suspicious = setOf(
        "SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT", "NAME_MISMATCH", "BIRTH_DATE_MISMATCH", "UNDER_16", "DOCUMENT_EXPIRED"
    )

    fun isSuspicious(flag: String) = flag in suspicious

    fun label(flag: String): String = when (flag) {
        "BLURRY_FRONT" -> "Front photo looks blurry"
        "BLURRY_BACK" -> "Back photo looks blurry"
        "TOO_DARK_FRONT" -> "Front photo is dark"
        "TOO_DARK_BACK" -> "Back photo is dark"
        "TOO_BRIGHT_FRONT" -> "Front photo is overexposed"
        "TOO_BRIGHT_BACK" -> "Back photo is overexposed"
        "NO_BACK_IMAGE" -> "No back photo (optional for student IDs)"
        "TEXT_NOT_READABLE" -> "The phone could not read the text"
        "NAME_MISMATCH" -> "Name on ID does not match the profile"
        "NAME_PARTIAL_MATCH" -> "Name only partly matches the profile"
        "PROFILE_HAS_NO_BIRTH_DATE" -> "Profile has no date of birth to compare"
        "BIRTH_DATE_MISMATCH" -> "Date of birth on ID differs from the profile"
        "BIRTH_DATE_NOT_FOUND" -> "Date of birth not found on the ID"
        "UNDER_16" -> "Date of birth means the person is under 16"
        "EXPIRY_NOT_FOUND" -> "Expiry date not found"
        "DOCUMENT_EXPIRED" -> "Document appears to be expired"
        "SAME_IMAGE_USED_BY_ANOTHER_ACCOUNT" -> "Same photo was sent by another account"
        "SAME_IMAGE_AS_EARLIER_SUBMISSION" -> "Same photo as an earlier submission"
        else -> flag.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
    }
}
