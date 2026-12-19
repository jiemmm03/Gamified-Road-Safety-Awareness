package com.example.gamifiedroadsafetyawareness.idverification

import android.util.Base64
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.AggregateSource
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.functions.FirebaseFunctionsException
import com.google.firebase.functions.ktx.functions
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.ktx.storage
import com.google.firebase.storage.ktx.storageMetadata
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

/** Thrown with a message that can be shown to the person as-is. */
class VerificationException(message: String) : Exception(message)

/**
 * All ID-verification traffic. Photos go to a write-only upload folder and are then handed to the
 * submitIdDocument Cloud Function; reviewers see photos only through getIdDocumentImage. Records are
 * read live from Firestore; every change to them is made by the Cloud Functions.
 */
class IdVerificationRepository {
    private val db get() = Firebase.firestore
    private val storage get() = Firebase.storage
    private val functions get() = Firebase.functions(IdVerificationPolicy.FUNCTIONS_REGION)

    // ── Learner ───────────────────────────────────────────────────────────────────────────────────

    fun observeRecord(uid: String): Flow<VerificationRecord?> = callbackFlow {
        val reg = db.collection("id_verifications").document(uid).addSnapshotListener { snap, error ->
            if (error != null) { trySend(null); return@addSnapshotListener }
            trySend(snap?.takeIf { it.exists() }?.toRecord())
        }
        awaitClose { reg.remove() }
    }

    fun observeNotifications(uid: String): Flow<List<UserNotification>> = callbackFlow {
        val reg = db.collection("user_notifications").document(uid).collection("items")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                trySend(snap?.documents?.map {
                    UserNotification(
                        id = it.id,
                        type = it.getString("type") ?: "",
                        title = it.getString("title") ?: "",
                        body = it.getString("body") ?: "",
                        read = it.getBoolean("read") == true,
                        createdAtMillis = it.millis("createdAt")
                    )
                } ?: emptyList())
            }
        awaitClose { reg.remove() }
    }

    suspend fun markRead(uid: String, ids: List<String>) {
        for (id in ids) {
            runCatching {
                db.collection("user_notifications").document(uid).collection("items").document(id).update("read", true).await()
            }
        }
    }

    fun observeHistory(uid: String): Flow<List<HistoryEvent>> = callbackFlow {
        val reg = db.collection("id_verifications").document(uid).collection("history")
            .orderBy("at", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                trySend(snap?.documents?.map {
                    HistoryEvent(
                        type = it.getString("type") ?: "",
                        fromStatus = it.getString("fromStatus"),
                        toStatus = it.getString("toStatus"),
                        reason = it.getString("reason"),
                        by = it.getString("by"),
                        atMillis = it.millis("at")
                    )
                } ?: emptyList())
            }
        awaitClose { reg.remove() }
    }

    /**
     * Uploads the photos, then asks the server to check and file them.
     * [onProgress] goes from 0 to 1 over the upload; the server step follows.
     */
    suspend fun submit(
        uid: String,
        docType: IdDocType,
        front: ByteArray,
        back: ByteArray?,
        checks: DeviceChecks,
        onProgress: (Float) -> Unit
    ): List<String> {
        val uploadId = UUID.randomUUID().toString().replace("-", "")
        val files = listOfNotNull(DocSide.FRONT to front, back?.let { DocSide.BACK to it })
        val total = files.sumOf { it.second.size }.toFloat()
        var done = 0L
        try {
            for ((side, bytes) in files) {
                val ref = storage.reference.child("id_uploads/$uid/$uploadId/${side.wire}.jpg")
                val base = done
                ref.putBytes(bytes, storageMetadata { contentType = "image/jpeg" })
                    .addOnProgressListener { onProgress(((base + it.bytesTransferred) / total).coerceIn(0f, 1f)) }
                    .await()
                done += bytes.size
            }
        } catch (e: StorageException) {
            throw VerificationException(
                if (e.errorCode == StorageException.ERROR_NOT_AUTHORIZED) "Upload refused. Please log out, log in again and retry."
                else "Upload failed. Check your internet connection and try again."
            )
        } catch (e: Exception) {
            throw VerificationException("Upload failed. Check your internet connection and try again.")
        }
        onProgress(1f)

        val result = call(
            "submitIdDocument",
            mapOf(
                "docType" to docType.name,
                "uploadId" to uploadId,
                "sides" to files.map { it.first.wire },
                "consentVersion" to IdVerificationPolicy.CONSENT_VERSION,
                "deviceChecks" to checks.toMap()
            )
        )
        @Suppress("UNCHECKED_CAST")
        return (result as? Map<String, Any?>)?.get("flags") as? List<String> ?: emptyList()
    }

    suspend fun deleteMyDocuments() {
        call("deleteIdDocuments", emptyMap<String, Any>())
    }

    // ── Reviewer ──────────────────────────────────────────────────────────────────────────────────

    /** The signed-in account's reviewer role, or null if it is not on the reviewer list. */
    suspend fun reviewerRole(uid: String): ReviewerRole? = try {
        val snap = db.collection("admins").document(uid).get().await()
        if (!snap.exists() || snap.getBoolean("active") == false) null
        else when (snap.getString("role")) {
            "super_admin" -> ReviewerRole.SUPER_ADMIN
            "admin" -> ReviewerRole.ADMIN
            else -> null
        }
    } catch (e: Exception) {
        null
    }

    fun observeQueue(status: VerificationStatus): Flow<List<VerificationRecord>?> = callbackFlow {
        val reg = db.collection("id_verifications")
            .whereEqualTo("status", status.name)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .limit(200)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(null); return@addSnapshotListener }
                trySend(snap?.documents?.map { it.toRecord() } ?: emptyList())
            }
        awaitClose { reg.remove() }
    }

    suspend fun countByStatus(): Map<VerificationStatus, Long> {
        val result = mutableMapOf<VerificationStatus, Long>()
        for (status in VerificationStatus.entries.filter { it != VerificationStatus.NOT_SUBMITTED }) {
            result[status] = runCatching {
                db.collection("id_verifications").whereEqualTo("status", status.name).count().get(AggregateSource.SERVER).await().count
            }.getOrDefault(0L)
        }
        return result
    }

    fun observeSubmission(uid: String, submissionId: String): Flow<SubmissionDetail?> = callbackFlow {
        val reg = db.collection("id_verifications").document(uid).collection("submissions").document(submissionId)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(null); return@addSnapshotListener }
                trySend(snap?.takeIf { it.exists() }?.toSubmission())
            }
        awaitClose { reg.remove() }
    }

    fun observeNotes(uid: String, submissionId: String): Flow<List<ReviewNote>> = callbackFlow {
        val reg = db.collection("id_verifications").document(uid).collection("submissions").document(submissionId)
            .collection("notes").orderBy("at", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, error ->
                if (error != null) { trySend(emptyList()); return@addSnapshotListener }
                trySend(snap?.documents?.map { ReviewNote(it.getString("text") ?: "", it.getString("by") ?: "", it.millis("at")) } ?: emptyList())
            }
        awaitClose { reg.remove() }
    }

    /** One photo as JPEG bytes. The server records every call in the audit trail. */
    suspend fun fetchImage(uid: String, submissionId: String, side: DocSide): ByteArray {
        val result = call("getIdDocumentImage", mapOf("uid" to uid, "submissionId" to submissionId, "side" to side.wire))
        val base64 = (result as? Map<*, *>)?.get("base64") as? String ?: throw VerificationException("The photo could not be loaded.")
        return Base64.decode(base64, Base64.DEFAULT)
    }

    suspend fun review(uid: String, submissionId: String, decision: String, reason: String?, note: String?, expiresOn: String?) {
        call(
            "reviewIdDocument",
            mapOf(
                "uid" to uid,
                "submissionId" to submissionId,
                "decision" to decision,
                "reason" to reason,
                "note" to note,
                "expiresOn" to expiresOn
            )
        )
    }

    suspend fun addNote(uid: String, submissionId: String, note: String) {
        call("addReviewNote", mapOf("uid" to uid, "submissionId" to submissionId, "note" to note))
    }

    // ── Helpers ───────────────────────────────────────────────────────────────────────────────────

    private suspend fun call(name: String, data: Map<String, Any?>): Any? = try {
        functions.getHttpsCallable(name).call(data).await().getData()
    } catch (e: FirebaseFunctionsException) {
        throw VerificationException(
            when (e.code) {
                FirebaseFunctionsException.Code.UNAVAILABLE, FirebaseFunctionsException.Code.DEADLINE_EXCEEDED ->
                    "The server could not be reached. Check your internet connection and try again."
                FirebaseFunctionsException.Code.INTERNAL, FirebaseFunctionsException.Code.UNKNOWN ->
                    "Something went wrong on the server. Please try again later."
                // The server's own messages for these codes are written for people.
                else -> e.message ?: "The request was refused."
            }
        )
    } catch (e: FirebaseNetworkException) {
        throw VerificationException("The server could not be reached. Check your internet connection and try again.")
    }

    private fun DocumentSnapshot.millis(field: String): Long? = (get(field) as? Timestamp)?.toDate()?.time

    private fun DocumentSnapshot.toRecord() = VerificationRecord(
        uid = id,
        username = getString("username") ?: "",
        displayName = getString("displayName") ?: getString("username") ?: "",
        searchName = getString("searchName") ?: "",
        status = VerificationStatus.from(getString("status")),
        docType = IdDocType.from(getString("docType")),
        version = getLong("version")?.toInt() ?: 0,
        currentSubmissionId = getString("currentSubmissionId"),
        flagCount = getLong("flagCount")?.toInt() ?: 0,
        rejectionReason = getString("rejectionReason"),
        expiresOn = getString("expiresOn"),
        updatedAtMillis = millis("updatedAt")
    )

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toSubmission(): SubmissionDetail {
        val device = get("deviceChecks") as? Map<String, Any?> ?: emptyMap()
        val profile = get("profileSnapshot") as? Map<String, Any?> ?: emptyMap()
        val quality = get("quality") as? Map<String, Map<String, Any?>> ?: emptyMap()
        val decision = get("decision") as? Map<String, Any?>
        return SubmissionDetail(
            id = id,
            version = getLong("version")?.toInt() ?: 0,
            docType = IdDocType.from(getString("docType")),
            status = getString("status") ?: "",
            sides = (get("sides") as? List<String> ?: emptyList()).mapNotNull { s -> DocSide.entries.firstOrNull { it.wire == s } },
            flags = get("flags") as? List<String> ?: emptyList(),
            quality = quality.mapNotNull { (k, v) ->
                val side = DocSide.entries.firstOrNull { it.wire == k } ?: return@mapNotNull null
                side to SideQualityInfo(
                    (v["width"] as? Number)?.toInt() ?: 0,
                    (v["height"] as? Number)?.toInt() ?: 0,
                    (v["blurVariance"] as? Number)?.toInt() ?: 0,
                    (v["meanBrightness"] as? Number)?.toInt() ?: 0
                )
            }.toMap(),
            deviceChecks = DeviceChecks(
                ocrReadable = device["ocrReadable"] == true,
                nameMatch = NameMatch.entries.firstOrNull { it.name == device["nameMatch"] } ?: NameMatch.UNKNOWN,
                dobFound = device["dobFound"] as? String,
                expiryFound = device["expiryFound"] as? String,
                idNumberLast4 = device["idNumberLast4"] as? String
            ),
            profile = ProfileSnapshot(
                firstName = profile["firstName"] as? String ?: "",
                middleName = profile["middleName"] as? String,
                lastName = profile["lastName"] as? String ?: "",
                dateOfBirth = profile["dateOfBirth"] as? String
            ),
            createdAtMillis = millis("createdAt"),
            decision = decision?.let {
                ReviewDecision(
                    decision = it["decision"] as? String ?: "",
                    reason = it["reason"] as? String,
                    expiresOn = it["expiresOn"] as? String,
                    reviewerUsername = it["reviewerUsername"] as? String ?: "",
                    decidedAtMillis = (it["decidedAt"] as? Timestamp)?.toDate()?.time
                )
            },
            imagesDeleted = getBoolean("imagesDeleted") == true
        )
    }
}
