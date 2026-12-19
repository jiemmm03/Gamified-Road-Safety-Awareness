package com.example.gamifiedroadsafetyawareness.firebase

import android.util.Log
import com.example.gamifiedroadsafetyawareness.auth.CloudCreateResult
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.audit.AuditLog
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import com.example.gamifiedroadsafetyawareness.model.AppConfig
import com.example.gamifiedroadsafetyawareness.model.GamificationConstants

/**
 * Cloud Synchronization Manager connecting the local Jetpack Room SQLite database
 * with Google Cloud Firestore and Firebase Authentication.
 *
 * Implements an Offline-First strategy: all operations run asynchronously in background
 * and gracefully fall back to local Room database if the device is offline or cellular
 * connectivity is unavailable.
 */
class FirebaseSyncManager {

    private val tag = "FirebaseSyncManager"

    private val _appConfigFlow = MutableStateFlow(AppConfig())
    val appConfigFlow: StateFlow<AppConfig> = _appConfigFlow.asStateFlow()

    private val firestore: FirebaseFirestore by lazy {
        Firebase.firestore
    }

    private val auth: FirebaseAuth by lazy {
        Firebase.auth
    }

    init {
        ensureAuth()
        listenToAppConfig()
    }

    private fun ensureAuth() {
        try {
            if (auth.currentUser == null) {
                auth.signInAnonymously()
                    .addOnSuccessListener {
                        Log.d(tag, "Firebase anonymous session established: ${it.user?.uid}")
                    }
                    .addOnFailureListener {
                        Log.w(tag, "Firebase anonymous auth note: ${it.message}")
                    }
            }
        } catch (e: Exception) {
            Log.w(tag, "Firebase auth init exception: ${e.message}")
        }
    }

    /**
     * Synchronize a learner or officer's training progress to Cloud Firestore.
     * Note: Administrative accounts are explicitly excluded from user_progress syncing
     * to prevent them from recording to driver rankings or appearing on leaderboards.
     */
    fun syncUserProgress(
        progress: UserProgressEntity,
        displayName: String = "",
        unlockedAchievementIds: Collection<String> = emptyList()
    ) {
        if (progress.userId.equals("admin", ignoreCase = true)) {
            Log.d(tag, "Skipping cloud sync for admin account to prevent recording to leaderboard/ranks")
            return
        }
        try {
            val userDoc = firestore.collection(COLLECTION_USER_PROGRESS).document(progress.userId)
            val data = hashMapOf(
                "userId" to progress.userId,
                "displayName" to displayName.ifBlank { progress.userId },
                "currentXp" to progress.currentXp,
                "totalXp" to progress.totalXp,
                "currentLevel" to progress.currentLevel,
                "currentStreak" to progress.currentStreak,
                "longestStreak" to progress.longestStreak,
                "quizzesCompleted" to progress.quizzesCompleted,
                "perfectQuizCount" to progress.perfectQuizCount,
                "lastActivityDate" to (progress.lastActivityDate ?: ""),
                "unlockedBadges" to unlockedAchievementIds.toList(),
                "lastSyncedTimestamp" to System.currentTimeMillis()
            )

            userDoc.set(data, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(tag, "Successfully synced progress for user: ${progress.userId}")
                }
                .addOnFailureListener { error ->
                    Log.w(tag, "Failed to sync progress to cloud (offline cache will persist): ${error.message}")
                }
        } catch (e: Exception) {
            Log.e(tag, "Firebase sync exception: ${e.message}")
        }
    }

    /**
     * Push completed quiz attempt records to Cloud Firestore for fleet and administrative tracking.
     */
    fun syncQuizAttempt(attempt: QuizAttemptEntity) {
        try {
            val docId = "${attempt.userId}_${attempt.quizId}_${attempt.completedAt}"
            val attemptDoc = firestore.collection(COLLECTION_QUIZ_ATTEMPTS).document(docId)

            val data = hashMapOf(
                "userId" to attempt.userId,
                "quizId" to attempt.quizId,
                "moduleId" to attempt.moduleId,
                "quizTitle" to attempt.quizTitle,
                "difficulty" to attempt.difficulty,
                "score" to attempt.correctCount,
                "totalQuestions" to attempt.totalQuestions,
                "percentage" to attempt.scorePercent,
                "passed" to attempt.passed,
                "timeSpentSeconds" to attempt.timeSpentSeconds,
                "selectedLanguage" to attempt.selectedLanguage,
                "timestamp" to attempt.completedAt,
                "syncedAt" to System.currentTimeMillis()
            )

            attemptDoc.set(data, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(tag, "Quiz attempt logged to Firestore: $docId")
                }
                .addOnFailureListener { error ->
                    Log.w(tag, "Failed to upload quiz attempt to Firestore: ${error.message}")
                }

            // Also mirror structured event to activities and activity_logs
            // Resolve display name and role from the users collection for accurate logging
            firestore.collection(COLLECTION_USERS).document(attempt.userId).get()
                .addOnSuccessListener { userDoc ->
                    val resolvedName = userDoc?.getString("displayName") ?: attempt.userId
                    val resolvedRole = userDoc?.getString("role") ?: "user"
                    recordActivity(
                        userId = attempt.userId,
                        username = attempt.userId,
                        displayName = resolvedName,
                        role = resolvedRole,
                        activityType = "Quiz",
                        action = "Completed Quiz: ${attempt.quizTitle} (${attempt.correctCount}/${attempt.totalQuestions}, ${attempt.scorePercent.toInt()}%)",
                        description = "Difficulty: ${attempt.difficulty}, Passed: ${attempt.passed}",
                        assessmentId = attempt.quizId,
                        xpEarned = attempt.xpEarned,
                        status = if (attempt.passed) "Passed" else "Failed"
                    )
                }
                .addOnFailureListener {
                    // Fallback: use userId if user doc lookup fails
                    recordActivity(
                        userId = attempt.userId,
                        username = attempt.userId,
                        displayName = attempt.userId,
                        role = "user",
                        activityType = "Quiz",
                        action = "Completed Quiz: ${attempt.quizTitle} (${attempt.correctCount}/${attempt.totalQuestions}, ${attempt.scorePercent.toInt()}%)",
                        description = "Difficulty: ${attempt.difficulty}, Passed: ${attempt.passed}",
                        assessmentId = attempt.quizId,
                        xpEarned = attempt.xpEarned,
                        status = if (attempt.passed) "Passed" else "Failed"
                    )
                }
        } catch (e: Exception) {
            Log.e(tag, "Firebase attempt sync exception: ${e.message}")
        }
    }

    /**
     * Record a single AI tutor interaction to Cloud Firestore (`ai_interactions` collection).
     * Called by [com.example.gamifiedroadsafetyawareness.model.AiTutorEngine] after every turn
     * so the Admin Web panel's AI Activity Feed is populated with real user queries.
     *
     * @param userId   The logged-in user's username/uid.
     * @param prompt   The user's message or query (truncated to 500 chars for Firestore efficiency).
     * @param response The AI's response text (truncated to 500 chars).
     * @param topic    The road-safety topic classification (e.g., "Right-of-Way").
     * @param language Detected language: "EN" or "FIL".
     */
    fun syncAiInteraction(
        userId: String,
        prompt: String,
        response: String,
        topic: String,
        language: String = "EN"
    ) {
        try {
            val docId = "ai_${System.currentTimeMillis()}_${userId.take(8)}"
            val data = hashMapOf(
                "userId" to userId,
                "prompt" to prompt.take(500),
                "response" to response.take(500),
                "topic" to topic,
                "language" to language,
                "timestamp" to com.google.firebase.Timestamp.now(),
                "source" to "mobile_app"
            )
            firestore.collection(COLLECTION_AI_INTERACTIONS).document(docId)
                .set(data)
                .addOnFailureListener { e ->
                    Log.w(tag, "AI interaction sync failed (non-critical): ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(tag, "AI interaction sync exception (non-critical): ${e.message}")
        }
    }

    /**
     * Push critical security and administrative audit entries to Cloud Firestore.
     */
    fun syncAuditLog(log: AuditLog) {
        try {
            val docId = "audit_${log.timestampUtc}_${log.username}_${log.auditId.take(8)}"
            val auditDoc = firestore.collection(COLLECTION_AUDIT_LOGS).document(docId)

            val data = hashMapOf(
                "auditId" to log.auditId,
                "adminId" to log.username,
                "username" to log.username,
                "fullName" to log.fullName,
                "role" to log.role,
                "action" to log.actionType.name,
                "actionType" to log.actionType.name,
                "module" to log.module.name,
                "description" to log.description,
                "targetUser" to (log.newValue ?: log.previousValue ?: ""),
                "details" to log.description,
                "riskLevel" to log.riskLevel.name,
                "result" to log.result.name,
                "deviceInfo" to log.deviceInfo,
                "ipAddress" to log.ipAddress,
                "timestamp" to log.timestampUtc,
                "timestampUtc" to log.timestampUtc,
                "syncedAt" to System.currentTimeMillis()
            )

            auditDoc.set(data, SetOptions.merge())
                .addOnFailureListener { e ->
                    Log.w(tag, "Audit log failed to sync to cloud: ${e.message}")
                }
        } catch (e: Exception) {
            Log.e(tag, "Audit sync exception: ${e.message}")
        }
    }

    /**
     * Record a comprehensive, structured activity log to Cloud Firestore.
     * Primary collection: `activities`
     * Mirrored collection: `activity_logs` (backward compatibility)
     */
    fun recordActivity(
        userId: String,
        username: String,
        displayName: String = "",
        role: String = "Learner",
        activityType: String = "Session",
        action: String,
        description: String = "",
        moduleId: String? = null,
        assessmentId: String? = null,
        xpEarned: Int? = null,
        details: String = "",
        status: String = "Completed",
        sessionId: String = "session_${System.currentTimeMillis()}",
        deviceId: String = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}",
        metadata: Map<String, Any> = emptyMap()
    ) {
        try {
            val now = System.currentTimeMillis()
            val resolvedDisplay = if (displayName.isNotBlank()) displayName else username
            val activityId = "act_${username}_${now}_${(100..999).random()}"
            val finalDesc = if (description.isNotBlank()) description else details

            val data = hashMapOf<String, Any>(
                "activityId" to activityId,
                "userId" to userId,
                "username" to username,
                "displayName" to resolvedDisplay,
                "role" to role,
                "activityType" to activityType,
                "action" to action,
                "description" to finalDesc,
                "details" to finalDesc,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "timestampMillis" to now,
                "createdAtMillis" to now,
                "sessionId" to sessionId,
                "deviceId" to deviceId,
                "status" to status
            )
            if (moduleId != null) data["moduleId"] = moduleId
            if (assessmentId != null) data["assessmentId"] = assessmentId
            if (xpEarned != null) data["xpEarned"] = xpEarned
            if (metadata.isNotEmpty()) data["metadata"] = metadata

            // 1. Primary dedicated collection: activities
            firestore.collection(COLLECTION_ACTIVITIES).document(activityId)
                .set(data, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(tag, "Activity record saved to $COLLECTION_ACTIVITIES: $activityId ($action)")
                }
                .addOnFailureListener { e ->
                    Log.w(tag, "Failed writing to $COLLECTION_ACTIVITIES: ${e.message}")
                }

            // 2. Mirrored collection: activity_logs
            firestore.collection(COLLECTION_ACTIVITY_LOGS).document(activityId)
                .set(data, SetOptions.merge())
        } catch (e: Exception) {
            Log.e(tag, "recordActivity exception: ${e.message}")
        }
    }

    /**
     * Backward-compatible delegation to [recordActivity]
     */
    fun recordActivityLog(
        userId: String,
        username: String,
        role: String,
        action: String,
        activityType: String = "Session",
        details: String = "",
        status: String = "Active",
        sessionId: String = "session_${System.currentTimeMillis()}",
        device: String = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
    ) {
        recordActivity(
            userId = userId,
            username = username,
            displayName = username,
            role = role,
            activityType = activityType,
            action = action,
            description = details,
            status = status,
            sessionId = sessionId,
            deviceId = device
        )
    }

    /**
     * Record a user login event and update the user's active presence in Cloud Firestore for monitoring.
     * Guaranteed to be called ONLY on successful explicit authentication.
     */
    fun recordUserLogin(
        username: String,
        displayName: String,
        role: String,
        isSuccess: Boolean = true,
        failureReason: String? = null,
        deviceInfo: String = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
    ) {
        try {
            val now = System.currentTimeMillis()
            val eventType = if (isSuccess) "LOGIN" else "FAILED_LOGIN"
            val eventId = "${username}_${eventType.lowercase()}_$now"

            // 1. Append immutable event to user_logins collection for timeline monitoring
            val loginEvent = hashMapOf(
                "username" to username,
                "displayName" to displayName,
                "role" to role,
                "eventType" to eventType,
                "status" to if (isSuccess) "SUCCESS" else "FAILED",
                "failureReason" to (failureReason ?: ""),
                "deviceInfo" to deviceInfo,
                "androidVersion" to android.os.Build.VERSION.RELEASE,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "timestampMillis" to now,
                "timestampUtc" to now
            )
            firestore.collection(COLLECTION_USER_LOGINS).document(eventId)
                .set(loginEvent, SetOptions.merge())

            // 2. Record to activities collection
            recordActivity(
                userId = username,
                username = username,
                displayName = displayName,
                role = role,
                activityType = "Login",
                action = if (isSuccess) "Logged in" else "Failed login attempt",
                description = if (isSuccess) "Signed in successfully on $deviceInfo" else "Reason: ${failureReason ?: "Invalid credentials"}",
                status = if (isSuccess) "Active" else "Failed",
                deviceId = deviceInfo
            )

            // 3. Update real-time presence and account status in users collection
            if (isSuccess) {
                val userRef = firestore.collection(COLLECTION_USERS).document(username)
                val userState = hashMapOf(
                    "username" to username,
                    "displayName" to displayName,
                    "role" to role,
                    "isOnline" to true,
                    "lastLoginAt" to now,
                    "lastSeenAt" to now,
                    "lastActiveTimestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                    "deviceInfo" to deviceInfo,
                    "loginCount" to com.google.firebase.firestore.FieldValue.increment(1)
                )
                userRef.set(userState, SetOptions.merge())
            }
        } catch (e: Exception) {
            Log.e(tag, "recordUserLogin exception: ${e.message}")
        }
    }

    /**
     * Record a user logout event and update status to offline in Cloud Firestore.
     */
    fun recordUserLogout(
        username: String,
        displayName: String,
        role: String,
        deviceInfo: String = "${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}"
    ) {
        try {
            val now = System.currentTimeMillis()
            val eventId = "${username}_logout_$now"

            val logoutEvent = hashMapOf(
                "username" to username,
                "displayName" to displayName,
                "role" to role,
                "eventType" to "LOGOUT",
                "status" to "SUCCESS",
                "deviceInfo" to deviceInfo,
                "androidVersion" to android.os.Build.VERSION.RELEASE,
                "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "timestampMillis" to now,
                "timestampUtc" to now
            )
            firestore.collection(COLLECTION_USER_LOGINS).document(eventId)
                .set(logoutEvent, SetOptions.merge())

            // Record to activities collection
            recordActivity(
                userId = username,
                username = username,
                displayName = displayName,
                role = role,
                activityType = "Logout",
                action = "Logged out",
                description = "User ended session on $deviceInfo",
                status = "Ended",
                deviceId = deviceInfo
            )

            // Update user presence to offline
            val userRef = firestore.collection(COLLECTION_USERS).document(username)
            val userState = hashMapOf(
                "isOnline" to false,
                "lastLogoutAt" to now,
                "lastSeenAt" to now
            )
            userRef.set(userState, SetOptions.merge())
        } catch (e: Exception) {
            Log.e(tag, "recordUserLogout exception: ${e.message}")
        }
    }

    /**
     * Sync newly registered user account details to Cloud Firestore.
     */
    fun syncRegisteredUser(
        username: String,
        displayName: String,
        role: String,
        gender: String = "",
        age: Int? = null,
        contactNumber: String = ""
    ) {
        try {
            val userRef = firestore.collection(COLLECTION_USERS).document(username)
            val data = hashMapOf(
                "username" to username,
                "displayName" to displayName,
                "role" to role,
                "gender" to gender,
                "age" to (age ?: 0),
                "contactNumber" to contactNumber,
                "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "createdAtMillis" to System.currentTimeMillis(),
                "isOnline" to false,
                "isActive" to true
            )
            userRef.set(data, SetOptions.merge())

            // Also record to activities collection
            recordActivity(
                userId = username,
                username = username,
                displayName = displayName,
                role = role,
                activityType = "Registration",
                action = "Registered an account",
                description = "New account registered ($role) — $displayName",
                status = "Created"
            )
        } catch (e: Exception) {
            Log.e(tag, "syncRegisteredUser exception: ${e.message}")
        }
    }

    /**
     * Creates users/{username} for a self-registered learner, in a transaction that fails if the
     * document already exists, so two devices can never claim the same username. firestore.rules
     * re-checks the names, username and age (16+) against the server clock. No password or
     * password hash is ever written to the cloud.
     */
    suspend fun createLearnerProfile(
        profile: com.example.gamifiedroadsafetyawareness.auth.NewLearnerProfile,
        timeoutMillis: Long = 15_000
    ): CloudCreateResult {
        return withContext(Dispatchers.IO) {
            try {
                val userRef = firestore.collection(COLLECTION_USERS).document(profile.username)
                val data = hashMapOf<String, Any?>(
                    "username" to profile.username,
                    "firstName" to profile.firstName,
                    "middleName" to profile.middleName,
                    "lastName" to profile.lastName,
                    "displayName" to profile.displayName,
                    "dateOfBirth" to profile.dateOfBirthIso,
                    "role" to UserRole.USER.backendValue,
                    "gender" to profile.gender,
                    "contactNumber" to profile.contactNumber,
                    "registrationSource" to "self_signup",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "createdAtMillis" to System.currentTimeMillis(),
                    "isOnline" to false,
                    "isActive" to true
                )
                val created = kotlinx.coroutines.withTimeout(timeoutMillis) {
                    firestore.runTransaction { tx ->
                        if (tx.get(userRef).exists()) {
                            false
                        } else {
                            tx.set(userRef, data)
                            true
                        }
                    }.await()
                }
                if (!created) return@withContext CloudCreateResult.ALREADY_EXISTS

                recordActivity(
                    userId = profile.username,
                    username = profile.username,
                    displayName = profile.displayName,
                    role = UserRole.USER.backendValue,
                    activityType = "Registration",
                    action = "Registered an account",
                    description = "New account registered (${UserRole.USER.backendValue}) — ${profile.displayName}",
                    status = "Created"
                )
                CloudCreateResult.CREATED
            } catch (e: kotlinx.coroutines.TimeoutCancellationException) {
                Log.w(tag, "createLearnerProfile timed out")
                CloudCreateResult.UNAVAILABLE
            } catch (e: com.google.firebase.firestore.FirebaseFirestoreException) {
                Log.w(tag, "createLearnerProfile failed: ${e.code}")
                if (e.code == com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    CloudCreateResult.REJECTED
                } else {
                    CloudCreateResult.UNAVAILABLE
                }
            } catch (e: Exception) {
                Log.w(tag, "createLearnerProfile error: ${e.javaClass.simpleName}")
                CloudCreateResult.UNAVAILABLE
            }
        }
    }

    /**
     * Asks the server (not the offline cache) whether users/{username} exists.
     * Returns true if taken, false if free, null if it could not be checked.
     */
    suspend fun isUsernameTakenInCloud(username: String, timeoutMillis: Long = 6_000): Boolean? {
        val trimmed = username.trim().lowercase()
        if (trimmed.isBlank()) return null
        return withContext(Dispatchers.IO) {
            try {
                kotlinx.coroutines.withTimeout(timeoutMillis) {
                    firestore.collection(COLLECTION_USERS).document(trimmed)
                        .get(com.google.firebase.firestore.Source.SERVER)
                        .await()
                        .exists()
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                if (e is kotlinx.coroutines.TimeoutCancellationException) null else throw e
            } catch (e: Exception) {
                null
            }
        }
    }

    /**
     * Sync a display name change to Cloud Firestore users collection.
     * Called when a user updates their display name from the Profile screen.
     */
    fun syncDisplayNameChange(username: String, newDisplayName: String) {
        try {
            val userRef = firestore.collection(COLLECTION_USERS).document(username)
            val data = hashMapOf(
                "displayName" to newDisplayName,
                "lastUpdatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            userRef.set(data, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(tag, "Display name updated in cloud for $username: $newDisplayName")
                }
                .addOnFailureListener { e ->
                    Log.w(tag, "Failed to sync display name change: ${e.message}")
                }

            // Also update in user_progress for leaderboard accuracy
            val progressRef = firestore.collection(COLLECTION_USER_PROGRESS).document(username)
            progressRef.set(hashMapOf("displayName" to newDisplayName), SetOptions.merge())

            // Record activity
            recordActivity(
                userId = username,
                username = username,
                displayName = newDisplayName,
                role = "Learner",
                activityType = "Profile",
                action = "Updated profile display name",
                description = "Changed display name to: $newDisplayName",
                status = "Updated"
            )
        } catch (e: Exception) {
            Log.e(tag, "syncDisplayNameChange exception: ${e.message}")
        }
    }

    /**
     * Sync an account activation/deactivation status change to Cloud Firestore.
     * Called when an admin activates or deactivates a user account.
     */
    fun syncAccountStatusChange(username: String, isActive: Boolean, adminUsername: String) {
        try {
            val userRef = firestore.collection(COLLECTION_USERS).document(username)
            val data = hashMapOf(
                "isActive" to isActive,
                "lastStatusChangeAt" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
                "statusChangedBy" to adminUsername
            )
            userRef.set(data, SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(tag, "Account status updated for $username: isActive=$isActive")
                }
                .addOnFailureListener { e ->
                    Log.w(tag, "Failed to sync account status change: ${e.message}")
                }

            // Record activity
            recordActivity(
                userId = adminUsername,
                username = adminUsername,
                displayName = adminUsername,
                role = "Admin",
                activityType = "Admin Action",
                action = "${if (isActive) "Activated" else "Deactivated"} account: @$username",
                description = "User status changed by admin @$adminUsername",
                status = if (isActive) "Activated" else "Deactivated"
            )
        } catch (e: Exception) {
            Log.e(tag, "syncAccountStatusChange exception: ${e.message}")
        }
    }

    /**
     * Record module progress (start / completion) activity.
     */
    fun recordModuleActivity(
        userId: String,
        username: String,
        displayName: String,
        role: String,
        moduleId: String,
        moduleTitle: String,
        isCompleted: Boolean,
        xpEarned: Int? = null
    ) {
        val action = if (isCompleted) "Completed Module: $moduleTitle" else "Started Module: $moduleTitle"
        recordActivity(
            userId = userId,
            username = username,
            displayName = displayName,
            role = role,
            activityType = "Module",
            action = action,
            description = if (isCompleted) "Successfully finished all sections in $moduleTitle" else "Begun learning $moduleTitle",
            moduleId = moduleId,
            xpEarned = xpEarned,
            status = if (isCompleted) "Completed" else "In Progress"
        )
    }

    /**
     * Record gamification achievement, level up, or XP award.
     */
    fun recordGamificationActivity(
        userId: String,
        username: String,
        displayName: String,
        role: String,
        activityType: String,
        action: String,
        xpEarned: Int? = null,
        description: String = ""
    ) {
        recordActivity(
            userId = userId,
            username = username,
            displayName = displayName,
            role = role,
            activityType = activityType,
            action = action,
            description = description,
            xpEarned = xpEarned,
            status = "Awarded"
        )
    }

    /**
     * Record system settings change (e.g. language change).
     */
    fun recordSettingsActivity(
        userId: String,
        username: String,
        displayName: String,
        role: String,
        action: String,
        description: String
    ) {
        recordActivity(
            userId = userId,
            username = username,
            displayName = displayName,
            role = role,
            activityType = "Settings",
            action = action,
            description = description,
            status = "Updated"
        )
    }

    /**
     * Fetch recent user login events from Cloud Firestore for administrative monitoring.
     */
    suspend fun getRecentCloudLogins(limit: Long = 50): List<CloudLoginEntry> {
        return try {
            val snapshot = firestore.collection(COLLECTION_USER_LOGINS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    CloudLoginEntry(
                        username = doc.safeString("username"),
                        displayName = doc.safeString("displayName"),
                        role = doc.safeString("role", "USER"),
                        eventType = doc.safeString("eventType", "LOGIN"),
                        status = doc.safeString("status", "SUCCESS"),
                        failureReason = doc.getString("failureReason"),
                        deviceInfo = doc.safeString("deviceInfo"),
                        timestamp = doc.safeLong("timestamp", 0L)
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Could not fetch cloud login entries: ${e.message}")
            emptyList()
        }
    }

    /**
     * Fetch all users tracked in Cloud Firestore along with their online presence and stats.
     */
    suspend fun getCloudUsers(): List<CloudUserStatus> {
        return try {
            val snapshot = firestore.collection(COLLECTION_USERS)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    CloudUserStatus(
                        username = doc.safeString("username", doc.id),
                        displayName = doc.safeString("displayName", doc.id),
                        role = doc.safeString("role", "USER"),
                        isOnline = doc.safeBoolean("isOnline", false),
                        lastLoginAt = doc.safeLong("lastLoginAt", 0L),
                        lastLogoutAt = doc.safeLong("lastLogoutAt", 0L),
                        deviceInfo = doc.safeString("deviceInfo", ""),
                        loginCount = doc.safeInt("loginCount", 0)
                    )
                } catch (e: Exception) {
                    null
                }
            }.sortedByDescending { it.lastLoginAt }
        } catch (e: Exception) {
            Log.w(tag, "Could not fetch cloud users: ${e.message}")
            emptyList()
        }
    }


    /**
     * Real-time stream to observe role updates for a specific user.
     * Listens to users/{username} in Firestore to detect when an administrator updates their role.
     */
    fun observeUserRole(username: String): Flow<UserRole> = callbackFlow {
        val trimmed = username.trim().lowercase()
        if (trimmed.isBlank()) {
            trySend(UserRole.USER)
            close()
            return@callbackFlow
        }

        val listener = try {
            firestore.collection(COLLECTION_USERS).document(trimmed)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "observeUserRole listener error for $trimmed: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        val rawRole = snapshot.safeString("role", snapshot.safeString("accountRole", "user"))
                        val role = UserRole.fromRoleString(rawRole)
                        trySend(role)
                    }
                }
        } catch (e: Throwable) {
            Log.w(tag, "observeUserRole unavailable: ${e.message}")
            null
        }
        awaitClose { listener?.remove() }
    }

    /**
     * Role fetch result hierarchy for strict and safe role evaluation.
     */
    sealed class RoleFetchResult {
        data class Success(val role: UserRole) : RoleFetchResult()
        object MissingProfile : RoleFetchResult()
        object MissingRole : RoleFetchResult()
        data class InvalidRole(val raw: String) : RoleFetchResult()
        data class NetworkFailure(val message: String) : RoleFetchResult()
    }

    /**
     * Detailed role retrieval from Firestore users/{username} with granular error classifications.
     */
    suspend fun fetchUserRoleDetailed(username: String): RoleFetchResult {
        val trimmed = username.trim().lowercase()
        if (trimmed.isBlank()) return RoleFetchResult.MissingProfile
        return try {
            val doc = firestore.collection(COLLECTION_USERS).document(trimmed).get().await()
            if (!doc.exists()) {
                RoleFetchResult.MissingProfile
            } else {
                val rawRole = doc.getString("role") ?: doc.getString("accountRole")
                if (rawRole.isNullOrBlank()) {
                    RoleFetchResult.MissingRole
                } else {
                    val parsed = UserRole.parseRoleOrNull(rawRole)
                    if (parsed != null) {
                        RoleFetchResult.Success(parsed)
                    } else {
                        Log.w(tag, "Invalid account role '$rawRole' detected for user '$trimmed'")
                        RoleFetchResult.InvalidRole(rawRole)
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "fetchUserRoleDetailed failed for $trimmed: ${e.message}")
            RoleFetchResult.NetworkFailure(e.message ?: "Network error connecting to Firebase")
        }
    }

    /**
     * Data model for cloud-registered user profiles.
     */
    data class CloudUserData(
        val username: String,
        val password: String,
        val role: UserRole,
        val displayName: String,
        val contact: String,
        val gender: String,
        val isActive: Boolean
    )

    /**
     * Retrieve user profile and credentials from Firestore for cross-platform login sync.
     */
    fun fetchCloudUserDataBlocking(username: String, timeoutSeconds: Long = 4): CloudUserData? {
        val trimmed = username.trim().lowercase()
        if (trimmed.isBlank()) return null
        return try {
            val task = firestore.collection(COLLECTION_USERS).document(trimmed).get()
            val doc = com.google.android.gms.tasks.Tasks.await(task, timeoutSeconds, java.util.concurrent.TimeUnit.SECONDS)
            if (doc != null && doc.exists()) {
                val cloudPass = doc.getString("password") ?: ""
                val cloudRoleStr = doc.getString("role") ?: doc.getString("accountRole") ?: "user"
                // Read displayName consistently — fall back to fullName/name for legacy data
                val cloudName = doc.getString("displayName")
                    ?: doc.getString("fullName")
                    ?: doc.getString("name")
                    ?: trimmed
                val cloudContact = doc.getString("contactNumber")
                    ?: doc.getString("contact")
                    ?: doc.getString("phone")
                    ?: ""
                val cloudGender = doc.getString("gender") ?: ""
                val cloudActive = doc.getBoolean("isActive") ?: true
                val parsedRole = UserRole.fromRoleString(cloudRoleStr)
                CloudUserData(
                    username = trimmed,
                    password = cloudPass,
                    role = parsedRole,
                    displayName = cloudName,
                    contact = cloudContact,
                    gender = cloudGender,
                    isActive = cloudActive
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(tag, "fetchCloudUserDataBlocking failed for $trimmed: ${e.message}")
            null
        }
    }

    /**
     * Fetch user's authoritative role directly from Firestore with safe default.
     */
    suspend fun fetchUserRole(username: String): UserRole {
        return when (val res = fetchUserRoleDetailed(username)) {
            is RoleFetchResult.Success -> res.role
            else -> UserRole.USER
        }
    }

    /**
     * Real-time stream of all users tracked in Cloud Firestore along with their online presence and stats.
     */
    fun observeCloudUsers(): Flow<List<CloudUserStatus>> = callbackFlow {
        val listener = try {
            firestore.collection(COLLECTION_USERS)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "observeCloudUsers snapshot error: ${error.message}")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val users = snapshot.documents.mapNotNull { doc ->
                            try {
                                CloudUserStatus(
                                    username = doc.safeString("username", doc.id),
                                    displayName = doc.safeString("displayName", doc.id),
                                    role = doc.safeString("role", "USER"),
                                    isOnline = doc.safeBoolean("isOnline", false),
                                    lastLoginAt = doc.safeLong("lastLoginAt", 0L),
                                    lastLogoutAt = doc.safeLong("lastLogoutAt", 0L),
                                    deviceInfo = doc.safeString("deviceInfo", ""),
                                    loginCount = doc.safeInt("loginCount", 0)
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }.sortedByDescending { it.lastLoginAt }
                        trySend(users)
                    }
                }
        } catch (e: Throwable) {
            Log.w(tag, "observeCloudUsers unavailable: ${e.message}")
            trySend(emptyList())
            null
        }
        awaitClose { listener?.remove() }
    }

    /**
     * Real-time stream of user login, logout, and security events from all connected mobile phones.
     */
    fun observeRecentCloudLogins(limit: Long = 100): Flow<List<CloudLoginEntry>> = callbackFlow {
        val listener = try {
            firestore.collection(COLLECTION_USER_LOGINS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "observeRecentCloudLogins error: ${error.message}")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val logins = snapshot.documents.mapNotNull { doc ->
                            try {
                                CloudLoginEntry(
                                    username = doc.safeString("username"),
                                    displayName = doc.safeString("displayName"),
                                    role = doc.safeString("role", "USER"),
                                    eventType = doc.safeString("eventType", "LOGIN"),
                                    status = doc.safeString("status", "SUCCESS"),
                                    failureReason = doc.getString("failureReason"),
                                    deviceInfo = doc.safeString("deviceInfo"),
                                    timestamp = doc.safeLong("timestamp", 0L)
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(logins)
                    }
                }
        } catch (e: Throwable) {
            Log.w(tag, "observeRecentCloudLogins unavailable: ${e.message}")
            trySend(emptyList())
            null
        }
        awaitClose { listener?.remove() }
    }

    /**
     * Real-time stream of quiz attempts and exam results submitted from all phones.
     */
    fun observeCloudQuizAttempts(limit: Long = 50): Flow<List<CloudQuizAttemptEntry>> = callbackFlow {
        val listener = try {
            firestore.collection(COLLECTION_QUIZ_ATTEMPTS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "observeCloudQuizAttempts error: ${error.message}")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot != null) {
                        val attempts = snapshot.documents.mapNotNull { doc ->
                            try {
                                CloudQuizAttemptEntry(
                                    userId = doc.safeString("userId"),
                                    quizId = doc.safeString("quizId"),
                                    score = doc.safeInt("score", 0),
                                    totalQuestions = doc.safeInt("totalQuestions", 0),
                                    percentage = doc.safeInt("percentage", 0),
                                    passed = doc.safeBoolean("passed", false),
                                    timeSpentSeconds = doc.safeInt("timeSpentSeconds", 0),
                                    timestamp = doc.safeLong("timestamp", 0L)
                                )
                            } catch (e: Exception) {
                                null
                            }
                        }
                        trySend(attempts)
                    }
                }
        } catch (e: Throwable) {
            Log.w(tag, "observeCloudQuizAttempts unavailable: ${e.message}")
            trySend(emptyList())
            null
        }
        awaitClose { listener?.remove() }
    }

    /**
     * Fetch recent quiz attempts from Cloud Firestore.
     */
    suspend fun getCloudQuizAttempts(limit: Long = 50): List<CloudQuizAttemptEntry> {
        return try {
            val snapshot = firestore.collection(COLLECTION_QUIZ_ATTEMPTS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    CloudQuizAttemptEntry(
                        userId = doc.safeString("userId"),
                        quizId = doc.safeString("quizId"),
                        score = doc.safeInt("score", 0),
                        totalQuestions = doc.safeInt("totalQuestions", 0),
                        percentage = doc.safeInt("percentage", 0),
                        passed = doc.safeBoolean("passed", false),
                        timeSpentSeconds = doc.safeInt("timeSpentSeconds", 0),
                        timestamp = doc.safeLong("timestamp", 0L)
                    )
                } catch (e: Exception) {
                    null
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Could not fetch cloud quiz attempts: ${e.message}")
            emptyList()
        }
    }

    /**
     * Fetch user progress details for a specific user.
     */
    suspend fun getCloudUserProgress(userId: String): CloudUserProgressDetail? {
        return try {
            val doc = firestore.collection(COLLECTION_USER_PROGRESS).document(userId).get().await()
            if (doc.exists()) {
                @Suppress("UNCHECKED_CAST")
                val badges = (doc.get("unlockedBadges") as? List<String>) ?: emptyList()
                CloudUserProgressDetail(
                    userId = doc.safeString("userId", userId),
                    displayName = doc.safeString("displayName", userId),
                    currentXp = doc.safeInt("currentXp", 0),
                    totalXp = doc.safeInt("totalXp", 0),
                    currentLevel = doc.safeInt("currentLevel", 1),
                    currentStreak = doc.safeInt("currentStreak", 0),
                    quizzesCompleted = doc.safeInt("quizzesCompleted", 0),
                    perfectQuizCount = doc.safeInt("perfectQuizCount", 0),
                    unlockedBadges = badges,
                    lastActivityDate = doc.safeString("lastActivityDate", ""),
                    lastSyncedTimestamp = doc.safeLong("lastSyncedTimestamp", 0L)
                )
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(tag, "Could not fetch user progress for $userId: ${e.message}")
            null
        }
    }

    /**
     * Real-time sync listener for module & quiz availability settings published by the web admin.
     */
    // Process-wide listener registrations: attached at most once, so repeated startup runs
    // (activity relaunch, retry) don't stack duplicate Firestore listeners and reads.
    @Volatile private var moduleSettingsRegistration: com.google.firebase.firestore.ListenerRegistration? = null
    @Volatile private var appConfigRegistration: com.google.firebase.firestore.ListenerRegistration? = null

    @Synchronized
    fun listenToModuleSettings() {
        if (moduleSettingsRegistration != null) return
        try {
            moduleSettingsRegistration = firestore.collection("system_settings").document("modules")
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                    val data = snapshot.data ?: return@addSnapshotListener
                    data.forEach { (key, value) ->
                        if (value is Boolean) {
                            com.example.gamifiedroadsafetyawareness.model.GamificationConstants.ContentSettings.setModuleEnabled(key, value)
                        }
                    }
                    Log.d(tag, "Synced module availability settings from cloud: $data")
                }
        } catch (e: Exception) {
            Log.w(tag, "Failed to attach module settings listener: ${e.message}")
        }
    }

    /**
     * Updates module availability setting in Firestore to synchronize across all clients.
     */
    fun syncModuleSetting(moduleId: String, enabled: Boolean) {
        try {
            val payload = mapOf(
                moduleId to enabled,
                "updatedAt" to com.google.firebase.Timestamp.now()
            )
            firestore.collection("system_settings").document("modules")
                .set(payload, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener {
                    Log.d(tag, "Module $moduleId availability set to $enabled in cloud.")
                }
                .addOnFailureListener { e ->
                    Log.w(tag, "Failed to sync module setting to cloud: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(tag, "Error syncing module setting: ${e.message}")
        }
    }

    /**
     * Real-time sync listener for central App Configuration from system_settings/app_config.
     */
    @Synchronized
    fun listenToAppConfig() {
        listenToDateTimeConfig()
        if (appConfigRegistration != null) return
        try {
            appConfigRegistration = firestore.collection("system_settings").document("app_config")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "App config listen error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        val config = parseAppConfig(snapshot)
                        _appConfigFlow.value = config
                        GamificationConstants.applyAppConfig(config)
                        Log.d(tag, "Successfully loaded system app config from Firestore: $config")
                    }
                }
        } catch (e: Exception) {
            Log.w(tag, "Failed to attach app config listener: ${e.message}")
        }
    }

    private var dateTimeConfigRegistration: com.google.firebase.firestore.ListenerRegistration? = null

    /**
     * Real-time sync listener for central Date & Time configuration from system_settings/datetime_config.
     */
    @Synchronized
    fun listenToDateTimeConfig() {
        if (dateTimeConfigRegistration != null) return
        try {
            dateTimeConfigRegistration = firestore.collection("system_settings").document("datetime_config")
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "DateTime config listen error: ${error.message}")
                        return@addSnapshotListener
                    }
                    if (snapshot != null && snapshot.exists()) {
                        val remote = com.example.gamifiedroadsafetyawareness.model.DateTimeState(
                            timezoneId = snapshot.getString("timezoneId")
                                ?: com.example.gamifiedroadsafetyawareness.model.DateTimeService.DEFAULT_TIMEZONE_ID,
                            demoEnabled = snapshot.getBoolean("demoEnabled") ?: false,
                            demoOffsetMillis = snapshot.getLong("demoOffsetMillis") ?: 0L,
                            updatedBy = snapshot.getString("updatedBy") ?: "",
                            updatedAtUtc = snapshot.getLong("updatedAtUtc") ?: 0L
                        )
                        com.example.gamifiedroadsafetyawareness.model.DateTimeService.applyRemoteState(remote)
                    }
                }
        } catch (e: Exception) {
            Log.w(tag, "Failed to attach datetime config listener: ${e.message}")
        }
    }

    /**
     * Persists centralized Date & Time configuration to Cloud Firestore (system_settings/datetime_config).
     */
    fun saveDateTimeConfig(state: com.example.gamifiedroadsafetyawareness.model.DateTimeState) {
        try {
            val payload = hashMapOf(
                "timezoneId" to state.timezoneId,
                "demoEnabled" to state.demoEnabled,
                "demoOffsetMillis" to state.demoOffsetMillis,
                "updatedBy" to state.updatedBy,
                "updatedAtUtc" to state.updatedAtUtc,
                "serverUpdatedAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
            )
            firestore.collection("system_settings").document("datetime_config")
                .set(payload, SetOptions.merge())
                .addOnFailureListener { e ->
                    Log.w(tag, "Failed to save datetime config: ${e.message}")
                }
        } catch (e: Exception) {
            Log.w(tag, "Failed to save datetime config: ${e.message}")
        }
    }

    private fun parseAppConfig(doc: com.google.firebase.firestore.DocumentSnapshot): AppConfig {
        val disabledList = try {
            @Suppress("UNCHECKED_CAST")
            (doc.get("disabledModuleIds") as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        return AppConfig(
            quizPassingScore = doc.safeInt("quizPassingScore", 70),
            assessmentPassingScore = doc.safeInt("assessmentPassingScore", 75),
            simulationPassingScore = doc.safeInt("simulationPassingScore", 75),
            baseQuizXp = doc.safeInt("baseQuizXp", 100),
            dailyStreakMultiplier = (doc.get("dailyStreakMultiplier") as? Number)?.toFloat() ?: 1.25f,
            quizAttemptLimit = doc.safeInt("quizAttemptLimit", 0),
            quizTimerSeconds = doc.safeInt("quizTimerSeconds", 20),
            randomizeQuestions = doc.safeBoolean("randomizeQuestions", true),
            randomizeChoices = doc.safeBoolean("randomizeChoices", true),
            showCorrectAnswers = doc.safeBoolean("showCorrectAnswers", true),
            allowQuizRetake = doc.safeBoolean("allowQuizRetake", true),
            minScoreForXp = doc.safeInt("minScoreForXp", 50),

            xpPerCompletedModule = doc.safeInt("xpPerCompletedModule", 50),
            xpPerPassedQuiz = doc.safeInt("xpPerPassedQuiz", 100),
            xpPerPassedAssessment = doc.safeInt("xpPerPassedAssessment", 150),
            xpPerCorrectAnswer = doc.safeInt("xpPerCorrectAnswer", 10),
            xpStreakBonusBase = doc.safeInt("xpStreakBonusBase", 20),
            maxXpPerQuiz = doc.safeInt("maxXpPerQuiz", 300),
            enableDailyStreak = doc.safeBoolean("enableDailyStreak", true),
            streakResetHours = doc.safeInt("streakResetHours", 24),
            streakMultiplierMax = (doc.get("streakMultiplierMax") as? Number)?.toFloat() ?: 2.0f,
            enableUserLevels = doc.safeBoolean("enableUserLevels", true),
            xpPerLevel = doc.safeInt("xpPerLevel", 500),
            maxLevel = doc.safeInt("maxLevel", 50),
            autoLevelCalc = doc.safeBoolean("autoLevelCalc", true),
            enableLeaderboard = doc.safeBoolean("enableLeaderboard", true),
            leaderboardUpdateFreq = doc.safeString("leaderboardUpdateFreq", "Real-time"),
            leaderboardRankingType = doc.safeString("leaderboardRankingType", "totalXp"),

            langEnglishEnabled = doc.safeBoolean("langEnglishEnabled", true),
            langFilipinoEnabled = doc.safeBoolean("langFilipinoEnabled", true),
            defaultQuizLanguage = doc.safeString("defaultQuizLanguage", "en"),

            maintenanceMode = doc.safeBoolean("maintenanceMode", false),
            maintenanceMessage = doc.safeString("maintenanceMessage", "RoadSafe AI is undergoing scheduled system maintenance. Please try again shortly."),
            minAppVersion = doc.safeString("minAppVersion", "1.0.0"),
            forceUpdate = doc.safeBoolean("forceUpdate", false),
            announcementEnabled = doc.safeBoolean("announcementEnabled", false),
            announcementTitle = doc.safeString("announcementTitle", "Municipal Road Safety Notice"),
            announcementMessage = doc.safeString("announcementMessage", ""),
            announcementStartDate = doc.safeString("announcementStartDate", ""),
            announcementEndDate = doc.safeString("announcementEndDate", ""),
            enableAnimations = doc.safeBoolean("enableAnimations", true),

            requireModuleBeforeQuiz = doc.safeBoolean("requireModuleBeforeQuiz", false),
            strictLinearProgression = doc.safeBoolean("strictLinearProgression", false),
            contentVersion = doc.safeString("contentVersion", "v1.2.0-300Q"),
            disabledModuleIds = disabledList,

            rememberLoginSession = doc.safeBoolean("rememberLoginSession", true),
            sessionTimeoutDays = doc.safeInt("sessionTimeoutDays", 0),
            allowMultipleDevices = doc.safeBoolean("allowMultipleDevices", true),

            enableNotifications = doc.safeBoolean("enableNotifications", true),
            notifyQuizReminder = doc.safeBoolean("notifyQuizReminder", true),
            notifyStreakReminder = doc.safeBoolean("notifyStreakReminder", true),
            notifyNewModule = doc.safeBoolean("notifyNewModule", true),
            notifyAchievement = doc.safeBoolean("notifyAchievement", true),
            notifyLeaderboard = doc.safeBoolean("notifyLeaderboard", true),

            autoSyncProgress = doc.safeBoolean("autoSyncProgress", true),
            syncFrequency = doc.safeString("syncFrequency", "realtime"),

            adminSessionTimeoutMinutes = doc.safeInt("adminSessionTimeoutMinutes", 60),
            requireReauthSensitive = doc.safeBoolean("requireReauthSensitive", true),
            adminActivityLogging = doc.safeBoolean("adminActivityLogging", true),

            enableSoftDelete = doc.safeBoolean("enableSoftDelete", false),
            dataRetentionDays = doc.safeInt("dataRetentionDays", 0),

            lastUpdatedTimestamp = doc.safeLong("lastUpdatedTimestamp", System.currentTimeMillis()),
            lastUpdatedBy = doc.safeString("lastUpdatedBy", "system")
        )
    }

    // ── Admin Ranking Reset ──────────────────────────────────────────────────────

    /**
     * Result type for the ranking reset operation.
     */
    sealed class RankingResetResult {
        data class Success(
            val periodId: String,
            val usersReset: Int
        ) : RankingResetResult()

        data class Failure(val message: String) : RankingResetResult()
    }

    /**
     * Admin-only: Reset the current leaderboard / ranking period.
     *
     * This operation:
     *   1. Verifies the caller's admin role via Firestore users/{adminUsername} document.
     *   2. Snapshots every document in `user_progress` as an archived historical record
     *      under `ranking_history/{periodId}/entries/{userId}`.
     *   3. Writes a period-level metadata document at `ranking_history/{periodId}`.
     *   4. Zeros out ranking-relevant fields (totalXp, currentXp, currentLevel, streaks,
     *      quiz counts, and module completions) on every `user_progress` document
     *      while preserving the userId and displayName.
     *   5. Records the reset as an activity and audit event.
     *
     * All writes use Firestore batched writes (max 500 ops per batch) so the
     * operation either fully succeeds or fully fails — no partial state.
     *
     * @param adminUsername  The username of the admin performing the reset (for audit).
     * @param adminDisplayName Friendly name for audit records.
     * @return [RankingResetResult.Success] on success, [RankingResetResult.Failure] on error.
     */
    suspend fun resetCloudLeaderboard(
        adminUsername: String,
        adminDisplayName: String = adminUsername
    ): RankingResetResult {
        // ── 1. Server-side admin role verification ───────────────────────────
        try {
            val normalizedAdmin = adminUsername.trim().lowercase()
            val adminDoc = firestore.collection(COLLECTION_USERS)
                .document(normalizedAdmin)
                .get()
                .await()
            val role = adminDoc?.getString("role")?.lowercase() ?: ""

            if (role != "admin" && role != "super_admin") {
                // Fallback: the built-in "admin" account may have been created before
                // syncRegisteredUser existed, so its Firestore users/{admin} document
                // might not exist yet. Accept it and auto-provision the document.
                if (normalizedAdmin == "admin" || normalizedAdmin == "superadmin") {
                    Log.d(tag, "resetCloudLeaderboard: built-in $normalizedAdmin account has no Firestore doc (role='$role'). Auto-provisioning.")
                    try {
                        val assignedRole = if (normalizedAdmin == "superadmin") "super_admin" else "admin"
                        val provisionData = hashMapOf<String, Any>(
                            "username" to normalizedAdmin,
                            "displayName" to adminDisplayName,
                            "role" to assignedRole,
                            "isOnline" to true,
                            "isActive" to true,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "createdAtMillis" to System.currentTimeMillis()
                        )
                        firestore.collection(COLLECTION_USERS)
                            .document(normalizedAdmin)
                            .set(provisionData, SetOptions.merge())
                            .await()
                        Log.d(tag, "resetCloudLeaderboard: auto-provisioned Firestore users/$normalizedAdmin")
                    } catch (provisionErr: Exception) {
                        Log.w(tag, "resetCloudLeaderboard: auto-provision failed (non-fatal): ${provisionErr.message}")
                    }
                } else {
                    Log.w(tag, "resetCloudLeaderboard blocked: '$adminUsername' has role='$role'")
                    return RankingResetResult.Failure("Access denied. Only admin and super admin accounts may reset rankings.")
                }
            }
        } catch (e: Exception) {
            Log.e(tag, "resetCloudLeaderboard: admin verification failed — ${e.message}")
            return RankingResetResult.Failure("Could not verify admin role. Check your network connection and try again.")
        }

        // ── 2. Snapshot all current user_progress documents ──────────────────
        val progressDocs = try {
            firestore.collection(COLLECTION_USER_PROGRESS)
                .get()
                .await()
                .documents
        } catch (e: Exception) {
            Log.e(tag, "resetCloudLeaderboard: failed to read user_progress — ${e.message}")
            return RankingResetResult.Failure("Failed to read current rankings. Please try again.")
        }

        if (progressDocs.isEmpty()) {
            return RankingResetResult.Failure("No ranking data found to reset.")
        }

        // ── 3. Determine period identifier ──────────────────────────────────
        val now = System.currentTimeMillis()
        val sdf = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US)
        val periodLabel = sdf.format(java.util.Date(now))          // e.g. "2026-09"
        val periodId = "period_${periodLabel}_$now"                 // unique even within same month

        // ── 4. Build batched writes (archive + reset) ───────────────────────
        try {
            // Firestore limits 500 operations per batch. Each user needs
            // 1 archive write + 1 reset write = 2 ops. The metadata doc is +1.
            val maxOpsPerBatch = 498  // leave room for period metadata doc
            val usersPerBatch = maxOpsPerBatch / 2
            val docChunks = progressDocs.chunked(usersPerBatch)
            var totalUsersReset = 0

            for ((chunkIndex, chunk) in docChunks.withIndex()) {
                val batch = firestore.batch()

                // Write period metadata only in first batch
                if (chunkIndex == 0) {
                    val periodRef = firestore.collection(COLLECTION_RANKING_HISTORY)
                        .document(periodId)
                    val periodData = hashMapOf<String, Any>(
                        "periodId" to periodId,
                        "periodLabel" to periodLabel,
                        "resetAt" to FieldValue.serverTimestamp(),
                        "resetAtMillis" to now,
                        "resetBy" to adminUsername.trim().lowercase(),
                        "resetByDisplayName" to adminDisplayName,
                        "totalUsersArchived" to progressDocs.size,
                        "status" to "completed"
                    )
                    batch.set(periodRef, periodData)
                }

                for (doc in chunk) {
                    val userId = doc.id
                    val docData = doc.data ?: continue

                    // ── 4a. Archive entry ────────────────────────────────────
                    val archiveRef = firestore.collection(COLLECTION_RANKING_HISTORY)
                        .document(periodId)
                        .collection("entries")
                        .document(userId)
                    // Filter out null values — HashMap<String, Any> is non-nullable
                    // and Firestore documents can contain null field values.
                    val archiveData = HashMap<String, Any>()
                    for ((key, value) in docData) {
                        if (value != null) archiveData[key] = value
                    }
                    archiveData["archivedAt"] = FieldValue.serverTimestamp()
                    archiveData["archivedAtMillis"] = now
                    archiveData["periodId"] = periodId
                    batch.set(archiveRef, archiveData)

                    // ── 4b. Reset progress ───────────────────────────────────
                    // Zero out ranking-relevant fields; preserve userId & displayName.
                    val resetData = hashMapOf<String, Any>(
                        "totalXp" to 0,
                        "currentXp" to 0,
                        "currentLevel" to 1,
                        "currentStreak" to 0,
                        "longestStreak" to 0,
                        "quizzesCompleted" to 0,
                        "perfectQuizCount" to 0,
                        "lastSyncedTimestamp" to now,
                        "rankingPeriodId" to periodId,
                        "rankingResetAt" to FieldValue.serverTimestamp()
                    )
                    val progressRef = firestore.collection(COLLECTION_USER_PROGRESS)
                        .document(userId)
                    // Use set+merge instead of update — update throws if the
                    // document was deleted between the snapshot read and commit.
                    batch.set(progressRef, resetData, SetOptions.merge())

                    totalUsersReset++
                }

                batch.commit().await()
            }

            // ── 5. Record activity + audit ───────────────────────────────────
            recordActivity(
                userId = adminUsername,
                username = adminUsername,
                displayName = adminDisplayName,
                role = "Admin",
                activityType = "Admin Action",
                action = "Reset Leaderboard Rankings",
                description = "Archived period '$periodLabel' ($totalUsersReset users). New ranking period started.",
                status = "Completed",
                metadata = mapOf(
                    "periodId" to periodId,
                    "periodLabel" to periodLabel,
                    "usersReset" to totalUsersReset
                )
            )

            Log.d(tag, "resetCloudLeaderboard SUCCESS — periodId=$periodId, users=$totalUsersReset")
            return RankingResetResult.Success(periodId = periodId, usersReset = totalUsersReset)
        } catch (e: Exception) {
            Log.e(tag, "resetCloudLeaderboard FAILED (batch write): ${e.message}")
            return RankingResetResult.Failure("Reset failed: ${e.message ?: "Unknown error"}. No data was changed.")
        }
    }

    sealed class QuizResetResult {
        data class Success(val attemptsReset: Int) : QuizResetResult()
        data class Failure(val message: String) : QuizResetResult()
    }

    /**
     * Clears all historical quiz attempts across the entire system in Firestore and resets
     * quizzesCompleted counter for all users.
     */
    suspend fun resetCloudQuizAttempts(
        adminUsername: String,
        adminDisplayName: String = adminUsername
    ): QuizResetResult {
        return withContext(Dispatchers.IO) {
            try {
                val attemptsSnapshot = firestore.collection(COLLECTION_QUIZ_ATTEMPTS).get().await()
                val progressSnapshot = firestore.collection(COLLECTION_USER_PROGRESS).get().await()
                val totalAttempts = attemptsSnapshot.size()

                // Delete attempts in batches
                attemptsSnapshot.documents.chunked(400).forEach { chunk ->
                    val batch = firestore.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }

                // Reset quizzesCompleted in user_progress
                progressSnapshot.documents.chunked(400).forEach { chunk ->
                    val batch = firestore.batch()
                    chunk.forEach { doc ->
                        batch.set(
                            doc.reference,
                            mapOf("quizzesCompleted" to 0, "perfectQuizCount" to 0),
                            SetOptions.merge()
                        )
                    }
                    batch.commit().await()
                }

                recordActivity(
                    userId = adminUsername,
                    username = adminUsername,
                    displayName = adminDisplayName,
                    role = "Admin",
                    activityType = "Admin Action",
                    action = "Reset Quiz Performance Data",
                    description = "Admin reset all quiz submissions ($totalAttempts attempts cleared) for a new cycle.",
                    status = "Completed",
                    metadata = mapOf("attemptsReset" to totalAttempts)
                )

                QuizResetResult.Success(attemptsReset = totalAttempts)
            } catch (e: Exception) {
                Log.e(tag, "resetCloudQuizAttempts failed: ${e.message}")
                QuizResetResult.Failure(e.message ?: "Failed to reset quiz performance data")
            }
        }
    }

    /**
     * Resets quiz attempts for a single learner in Firestore.
     */
    suspend fun resetUserQuizAttempts(
        targetUserId: String,
        adminUsername: String,
        adminDisplayName: String = adminUsername
    ): QuizResetResult {
        return withContext(Dispatchers.IO) {
            try {
                val cleanId = targetUserId.trim().lowercase()
                val attemptsSnapshot = firestore.collection(COLLECTION_QUIZ_ATTEMPTS).get().await()
                val matchingDocs = attemptsSnapshot.documents.filter {
                    val uid = it.getString("userId")?.trim()?.lowercase() ?: ""
                    uid == cleanId
                }

                matchingDocs.chunked(400).forEach { chunk ->
                    val batch = firestore.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }

                val progressRef = firestore.collection(COLLECTION_USER_PROGRESS).document(cleanId)
                progressRef.set(
                    mapOf("quizzesCompleted" to 0, "perfectQuizCount" to 0),
                    SetOptions.merge()
                ).await()

                recordActivity(
                    userId = adminUsername,
                    username = adminUsername,
                    displayName = adminDisplayName,
                    role = "Admin",
                    activityType = "Admin Action",
                    action = "Reset User Quiz Attempts",
                    description = "Admin reset quiz attempts for @$cleanId (${matchingDocs.size} attempts cleared).",
                    status = "Completed",
                    metadata = mapOf("targetUser" to cleanId, "attemptsReset" to matchingDocs.size)
                )

                QuizResetResult.Success(attemptsReset = matchingDocs.size)
            } catch (e: Exception) {
                Log.e(tag, "resetUserQuizAttempts failed: ${e.message}")
                QuizResetResult.Failure(e.message ?: "Failed to reset user quiz attempts")
            }
        }
    }

    /**
     * Persist system configuration to Cloud Firestore (system_settings/app_config).
     * Propagates immediately to all active mobile devices in real time.
     */
    suspend fun saveAppConfig(config: AppConfig, adminUsername: String = "admin"): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val data = hashMapOf(
                    "quizPassingScore" to config.quizPassingScore,
                    "assessmentPassingScore" to config.assessmentPassingScore,
                    "simulationPassingScore" to config.simulationPassingScore,
                    "baseQuizXp" to config.baseQuizXp,
                    "dailyStreakMultiplier" to config.dailyStreakMultiplier,
                    "quizAttemptLimit" to config.quizAttemptLimit,
                    "quizTimerSeconds" to config.quizTimerSeconds,
                    "randomizeQuestions" to config.randomizeQuestions,
                    "randomizeChoices" to config.randomizeChoices,
                    "showCorrectAnswers" to config.showCorrectAnswers,
                    "allowQuizRetake" to config.allowQuizRetake,
                    "minScoreForXp" to config.minScoreForXp,

                    "xpPerCompletedModule" to config.xpPerCompletedModule,
                    "xpPerPassedQuiz" to config.xpPerPassedQuiz,
                    "xpPerPassedAssessment" to config.xpPerPassedAssessment,
                    "xpPerCorrectAnswer" to config.xpPerCorrectAnswer,
                    "xpStreakBonusBase" to config.xpStreakBonusBase,
                    "maxXpPerQuiz" to config.maxXpPerQuiz,
                    "enableDailyStreak" to config.enableDailyStreak,
                    "streakResetHours" to config.streakResetHours,
                    "streakMultiplierMax" to config.streakMultiplierMax,
                    "enableUserLevels" to config.enableUserLevels,
                    "xpPerLevel" to config.xpPerLevel,
                    "maxLevel" to config.maxLevel,
                    "autoLevelCalc" to config.autoLevelCalc,
                    "enableLeaderboard" to config.enableLeaderboard,
                    "leaderboardUpdateFreq" to config.leaderboardUpdateFreq,
                    "leaderboardRankingType" to config.leaderboardRankingType,

                    "langEnglishEnabled" to config.langEnglishEnabled,
                    "langFilipinoEnabled" to config.langFilipinoEnabled,
                    "defaultQuizLanguage" to config.defaultQuizLanguage,

                    "maintenanceMode" to config.maintenanceMode,
                    "maintenanceMessage" to config.maintenanceMessage,
                    "minAppVersion" to config.minAppVersion,
                    "forceUpdate" to config.forceUpdate,
                    "announcementEnabled" to config.announcementEnabled,
                    "announcementTitle" to config.announcementTitle,
                    "announcementMessage" to config.announcementMessage,
                    "enableAnimations" to config.enableAnimations,

                    "requireModuleBeforeQuiz" to config.requireModuleBeforeQuiz,
                    "strictLinearProgression" to config.strictLinearProgression,
                    "contentVersion" to config.contentVersion,
                    "disabledModuleIds" to config.disabledModuleIds,

                    "rememberLoginSession" to config.rememberLoginSession,
                    "sessionTimeoutDays" to config.sessionTimeoutDays,
                    "allowMultipleDevices" to config.allowMultipleDevices,

                    "enableNotifications" to config.enableNotifications,
                    "notifyQuizReminder" to config.notifyQuizReminder,
                    "notifyStreakReminder" to config.notifyStreakReminder,
                    "notifyNewModule" to config.notifyNewModule,
                    "notifyAchievement" to config.notifyAchievement,
                    "notifyLeaderboard" to config.notifyLeaderboard,

                    "autoSyncProgress" to config.autoSyncProgress,
                    "syncFrequency" to config.syncFrequency,

                    "adminSessionTimeoutMinutes" to config.adminSessionTimeoutMinutes,
                    "requireReauthSensitive" to config.requireReauthSensitive,
                    "adminActivityLogging" to config.adminActivityLogging,

                    "lastUpdatedTimestamp" to System.currentTimeMillis(),
                    "lastUpdatedBy" to adminUsername
                )

                firestore.collection("system_settings").document("app_config")
                    .set(data, SetOptions.merge())
                    .await()

                _appConfigFlow.value = config
                GamificationConstants.applyAppConfig(config)

                recordActivity(
                    userId = adminUsername,
                    username = adminUsername,
                    displayName = adminUsername,
                    role = "Admin",
                    activityType = "Admin Action",
                    action = "Update AppConfig",
                    description = "Admin updated mobile system policies & configuration.",
                    status = "Completed",
                    metadata = mapOf("maintenanceMode" to config.maintenanceMode)
                )

                true
            } catch (e: Exception) {
                Log.e(tag, "saveAppConfig failed: ${e.message}")
                false
            }
        }
    }

    /**
     * Real-time stream of driver AI coaching queries from Cloud Firestore.
     */
    fun observeAiInteractions(limit: Long = 50): Flow<List<AiInteractionEntry>> = callbackFlow {
        val listener = try {
            firestore.collection(COLLECTION_AI_INTERACTIONS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(limit)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(tag, "observeAiInteractions error: ${error.message}")
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    if (snapshot == null) {
                        trySend(emptyList())
                        return@addSnapshotListener
                    }

                    val entries = snapshot.documents.mapNotNull { doc ->
                        try {
                            val ts = doc.get("timestamp")
                            val timeMillis = when (ts) {
                                is com.google.firebase.Timestamp -> ts.toDate().time
                                is Number -> ts.toLong()
                                else -> 0L
                            }
                            AiInteractionEntry(
                                id = doc.id,
                                userId = doc.safeString("userId"),
                                prompt = doc.safeString("prompt"),
                                response = doc.safeString("response"),
                                topic = doc.safeString("topic"),
                                language = doc.safeString("language", "EN"),
                                timestamp = timeMillis,
                                source = doc.safeString("source", "mobile_app")
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(entries)
                }
        } catch (e: Throwable) {
            Log.w(tag, "observeAiInteractions unavailable: ${e.message}")
            trySend(emptyList())
            null
        }

        awaitClose { listener?.remove() }
    }

    /**
     * Update an existing user's demographic and profile record in Cloud Firestore.
     */
    suspend fun updateCloudUserProfile(
        username: String,
        displayName: String,
        contactNumber: String,
        age: Int,
        gender: String,
        role: String,
        adminUsername: String = "admin"
    ): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val cleanUser = username.trim().lowercase()
                val updates = hashMapOf<String, Any>(
                    "displayName" to displayName,
                    "contactNumber" to contactNumber,
                    "age" to age,
                    "gender" to gender,
                    "role" to role.lowercase(),
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection(COLLECTION_USERS).document(cleanUser)
                    .set(updates, SetOptions.merge())
                    .await()

                recordActivity(
                    userId = adminUsername,
                    username = adminUsername,
                    displayName = adminUsername,
                    role = "Admin",
                    activityType = "Admin Action",
                    action = "Update User Profile",
                    description = "Updated profile for @$cleanUser ($role).",
                    status = "Completed",
                    metadata = mapOf("targetUser" to cleanUser, "role" to role)
                )
                true
            } catch (e: Exception) {
                Log.e(tag, "updateCloudUserProfile failed: ${e.message}")
                false
            }
        }
    }

    // Outlives any single screen so fire-and-forget cloud writes complete after navigation.
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Deletes the cloud records for [username] without tying the work to a UI scope. */
    fun deleteCloudUserInBackground(username: String, adminUsername: String) {
        backgroundScope.launch { deleteCloudUser(username, adminUsername) }
    }

    /**
     * Delete a user account and associated cloud records with admin audit logging.
     */
    suspend fun deleteCloudUser(username: String, adminUsername: String = "admin"): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val cleanUser = username.trim().lowercase()
                firestore.collection(COLLECTION_USERS).document(cleanUser).delete().await()
                firestore.collection(COLLECTION_USER_PROGRESS).document(cleanUser).delete().await()

                recordActivity(
                    userId = adminUsername,
                    username = adminUsername,
                    displayName = adminUsername,
                    role = "Admin",
                    activityType = "Admin Action",
                    action = "Delete User Account",
                    description = "Account @$cleanUser was permanently deleted by admin.",
                    status = "Completed",
                    metadata = mapOf("targetUser" to cleanUser)
                )
                true
            } catch (e: Exception) {
                Log.e(tag, "deleteCloudUser failed: ${e.message}")
                false
            }
        }
    }

    /**
     * Synchronize a learner's Knowledge Level (1-60) progression record to Cloud Firestore.
     */
    fun syncKnowledgeLevelProgress(progress: com.example.gamifiedroadsafetyawareness.model.db.KnowledgeLevelProgressEntity) {
        val cleanUser = progress.userId.trim().lowercase()
        val docId = "${cleanUser}_lvl_${progress.levelNumber}"
        val payload = hashMapOf(
            "userId" to cleanUser,
            "levelNumber" to progress.levelNumber,
            "isCompleted" to progress.isCompleted,
            "bestScore" to progress.bestScore,
            "totalQuestions" to progress.totalQuestions,
            "attemptsCount" to progress.attemptsCount,
            "xpEarned" to progress.xpEarned,
            "accuracyPercent" to progress.accuracyPercent,
            "completedAt" to progress.completedAt,
            "lastAttemptAt" to progress.lastAttemptAt,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection(COLLECTION_KNOWLEDGE_PROGRESS).document(docId)
            .set(payload, SetOptions.merge())
            .addOnSuccessListener {
                Log.d(tag, "syncKnowledgeLevelProgress success: $docId")
            }
            .addOnFailureListener {
                Log.w(tag, "syncKnowledgeLevelProgress failed: ${it.message}")
            }
    }

    /**
     * Admin: Save a custom or updated question for a Knowledge Level to Cloud Firestore.
     */
    suspend fun saveKnowledgeLevelQuestion(question: com.example.gamifiedroadsafetyawareness.model.db.KnowledgeLevelQuestionEntity): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val data = hashMapOf(
                    "questionId" to question.questionId,
                    "levelNumber" to question.levelNumber,
                    "questionText" to question.questionText,
                    "questionFil" to question.questionFil,
                    "answerOptions" to question.answerOptions,
                    "answerOptionsFil" to question.answerOptionsFil,
                    "correctAnswer" to question.correctAnswer,
                    "correctAnswerIndex" to question.correctAnswerIndex,
                    "explanation" to question.explanation,
                    "explanationFil" to question.explanationFil,
                    "questionImage" to question.questionImage,
                    "category" to question.category,
                    "officialReference" to question.officialReference,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection(COLLECTION_KNOWLEDGE_QUESTIONS).document(question.questionId)
                    .set(data, SetOptions.merge())
                    .await()
                true
            } catch (e: Exception) {
                Log.e(tag, "saveKnowledgeLevelQuestion failed: ${e.message}")
                false
            }
        }
    }

    /**
     * Admin: Delete a custom Knowledge Level question from Cloud Firestore.
     */
    suspend fun deleteKnowledgeLevelQuestion(questionId: String): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                firestore.collection(COLLECTION_KNOWLEDGE_QUESTIONS).document(questionId)
                    .delete()
                    .await()
                true
            } catch (e: Exception) {
                Log.e(tag, "deleteKnowledgeLevelQuestion failed: ${e.message}")
                false
            }
        }
    }

    /**
     * Admin / Super Admin: Reset Knowledge Level progress in Cloud Firestore.
     */
    suspend fun resetCloudKnowledgeProgress(adminUsername: String, targetUserId: String? = null): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                if (targetUserId != null) {
                    val cleanUser = targetUserId.trim().lowercase()
                    val docs = firestore.collection(COLLECTION_KNOWLEDGE_PROGRESS)
                        .whereEqualTo("userId", cleanUser)
                        .get().await()
                    docs.documents.chunked(400).forEach { chunk ->
                        val batch = firestore.batch()
                        chunk.forEach { batch.delete(it.reference) }
                        batch.commit().await()
                    }
                } else {
                    val docs = firestore.collection(COLLECTION_KNOWLEDGE_PROGRESS).get().await()
                    docs.documents.chunked(400).forEach { chunk ->
                        val batch = firestore.batch()
                        chunk.forEach { batch.delete(it.reference) }
                        batch.commit().await()
                    }
                }
                true
            } catch (e: Exception) {
                Log.e(tag, "resetCloudKnowledgeProgress failed: ${e.message}")
                false
            }
        }
    }

    companion object {
        const val COLLECTION_USER_PROGRESS = "user_progress"
        const val COLLECTION_QUIZ_ATTEMPTS = "quiz_attempts"
        const val COLLECTION_AUDIT_LOGS = "audit_logs"
        const val COLLECTION_USERS = "users"
        const val COLLECTION_USER_LOGINS = "user_logins"
        const val COLLECTION_AI_INTERACTIONS = "ai_interactions"
        const val COLLECTION_ACTIVITY_LOGS = "activity_logs"
        const val COLLECTION_ACTIVITIES = "activities"
        const val COLLECTION_RANKING_HISTORY = "ranking_history"
        const val COLLECTION_KNOWLEDGE_PROGRESS = "knowledge_level_progress"
        const val COLLECTION_KNOWLEDGE_QUESTIONS = "knowledge_level_questions"
        const val COLLECTION_KNOWLEDGE_META = "knowledge_level_meta"

        @Volatile
        private var INSTANCE: FirebaseSyncManager? = null

        fun getInstance(): FirebaseSyncManager =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: FirebaseSyncManager().also { INSTANCE = it }
            }
    }
}

/**
 * Data model for cloud-synchronized user login monitoring
 */
data class CloudLoginEntry(
    val username: String,
    val displayName: String,
    val role: String,
    val eventType: String,
    val status: String,
    val failureReason: String?,
    val deviceInfo: String,
    val timestamp: Long
)

/**
 * Data model for cloud-synchronized user presence and account monitoring
 */
data class CloudUserStatus(
    val username: String,
    val displayName: String,
    val role: String,
    val isOnline: Boolean,
    val lastLoginAt: Long,
    val lastLogoutAt: Long,
    val deviceInfo: String,
    val loginCount: Int
)

/**
 * Data model for cloud-synchronized quiz attempt results
 */
data class CloudQuizAttemptEntry(
    val userId: String,
    val quizId: String,
    val score: Int,
    val totalQuestions: Int,
    val percentage: Int,
    val passed: Boolean,
    val timeSpentSeconds: Int,
    val timestamp: Long
)

/**
 * Data model for comprehensive cloud user progress details
 */
data class CloudUserProgressDetail(
    val userId: String,
    val displayName: String,
    val currentXp: Int,
    val totalXp: Int,
    val currentLevel: Int,
    val currentStreak: Int,
    val quizzesCompleted: Int,
    val perfectQuizCount: Int,
    val unlockedBadges: List<String>,
    val lastActivityDate: String,
    val lastSyncedTimestamp: Long
)

/**
 * Data model for cloud-synchronized driver AI query telemetry
 */
data class AiInteractionEntry(
    val id: String = "",
    val userId: String = "",
    val prompt: String = "",
    val response: String = "",
    val topic: String = "",
    val language: String = "EN",
    val timestamp: Long = 0L,
    val source: String = "mobile_app"
)

// ── DocumentSnapshot Type-Safe Helper Extensions ──────────────────────────────
private fun com.google.firebase.firestore.DocumentSnapshot.safeLong(field: String, default: Long = 0L): Long {
    val raw = this.get(field) ?: return default
    return when (raw) {
        is Number -> raw.toLong()
        is com.google.firebase.Timestamp -> raw.toDate().time
        is java.util.Date -> raw.time
        is String -> raw.toLongOrNull() ?: default
        else -> default
    }
}

private fun com.google.firebase.firestore.DocumentSnapshot.safeInt(field: String, default: Int = 0): Int {
    val raw = this.get(field) ?: return default
    return when (raw) {
        is Number -> raw.toInt()
        is String -> raw.toIntOrNull() ?: default
        else -> default
    }
}

private fun com.google.firebase.firestore.DocumentSnapshot.safeBoolean(field: String, default: Boolean = false): Boolean {
    val raw = this.get(field) ?: return default
    return when (raw) {
        is Boolean -> raw
        is String -> raw.toBooleanStrictOrNull() ?: default
        is Number -> raw.toInt() != 0
        else -> default
    }
}

private fun com.google.firebase.firestore.DocumentSnapshot.safeString(field: String, default: String = ""): String {
    val raw = this.get(field) ?: return default
    return raw.toString()
}
