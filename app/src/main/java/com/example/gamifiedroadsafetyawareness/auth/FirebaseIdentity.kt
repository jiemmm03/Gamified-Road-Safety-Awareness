package com.example.gamifiedroadsafetyawareness.auth

import android.util.Log
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * Gives each app account a real Firebase Authentication identity (username@[EMAIL_DOMAIN], same
 * password), so the server can tell who is calling. Before this, every phone used an anonymous
 * session. ID verification requires this identity; the rest of the app works with or without it.
 *
 * Existing accounts are linked the next time the person logs in with their password.
 */
object FirebaseIdentity {
    /** Must match EMAIL_DOMAIN in functions/src/policy.ts and storage.rules. No mail is ever sent here. */
    const val EMAIL_DOMAIN = "learners.gamifiedroadsafetyawareness.firebaseapp.com"

    private const val TAG = "FirebaseIdentity"
    private val auth get() = Firebase.auth
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile private var pendingSignOut: Job? = null

    enum class CreateResult { CREATED, ALREADY_EXISTS, UNAVAILABLE, NOT_CONFIGURED }

    fun emailFor(username: String): String = "${username.trim().lowercase()}@$EMAIL_DOMAIN"

    fun usernameOf(email: String?): String? {
        val lower = email?.lowercase() ?: return null
        val suffix = "@$EMAIL_DOMAIN"
        if (!lower.endsWith(suffix)) return null
        return lower.removeSuffix(suffix).takeIf { Regex("^[a-z0-9_]{3,30}$").matches(it) }
    }

    /** The app username of the signed-in Firebase account, or null if signed out or anonymous. */
    fun signedInUsername(): String? = auth.currentUser?.takeIf { !it.isAnonymous }?.email?.let(::usernameOf)

    fun currentUid(): String? = auth.currentUser?.takeIf { !it.isAnonymous }?.uid

    /** Creates the Firebase account for a brand-new registration and signs in to it. */
    suspend fun createAccount(username: String, password: String): CreateResult {
        pendingSignOut?.join()
        return try {
            auth.createUserWithEmailAndPassword(emailFor(username), password).await()
            registerPushToken()
            CreateResult.CREATED
        } catch (e: FirebaseAuthUserCollisionException) {
            CreateResult.ALREADY_EXISTS
        } catch (e: FirebaseNetworkException) {
            CreateResult.UNAVAILABLE
        } catch (e: Exception) {
            // For example, email/password sign-in not yet enabled in the Firebase console.
            Log.w(TAG, "createAccount not completed: ${(e as? FirebaseAuthException)?.errorCode ?: e.javaClass.simpleName}")
            CreateResult.NOT_CONFIGURED
        }
    }

    /** Removes the Firebase account just created, when the rest of the registration failed. */
    suspend fun deleteCurrentAccount() {
        try {
            auth.currentUser?.takeIf { !it.isAnonymous }?.delete()?.await()
        } catch (e: Exception) {
            Log.w(TAG, "deleteCurrentAccount failed: ${e.javaClass.simpleName}")
        }
    }

    /** After a successful app login: sign in to the Firebase account, creating it on first use. */
    fun linkInBackground(username: String, password: String) {
        scope.launch { link(username, password) }
    }

    suspend fun link(username: String, password: String): Boolean {
        pendingSignOut?.join()
        val user = username.trim().lowercase()
        if (signedInUsername() == user) {
            registerPushToken()
            return true
        }
        return try {
            auth.signInWithEmailAndPassword(emailFor(user), password).await()
            registerPushToken()
            true
        } catch (signInError: Exception) {
            when (createAccount(user, password)) {
                CreateResult.CREATED -> true
                else -> {
                    // ALREADY_EXISTS here means the Firebase password differs (for example, an admin
                    // reset it on another phone). ID verification will ask the person to sign in again.
                    Log.w(TAG, "link not completed for this account")
                    false
                }
            }
        }
    }

    /** Keeps the Firebase password in step after a password change in the app. */
    fun updatePasswordInBackground(username: String, currentPassword: String, newPassword: String) {
        scope.launch {
            try {
                val user = auth.currentUser?.takeIf { usernameOf(it.email) == username.trim().lowercase() } ?: return@launch
                user.reauthenticate(EmailAuthProvider.getCredential(emailFor(username), currentPassword)).await()
                user.updatePassword(newPassword).await()
            } catch (e: Exception) {
                Log.w(TAG, "password not updated in Firebase: ${e.javaClass.simpleName}")
            }
        }
    }

    /** On logout: stop this phone receiving the person's notifications, then sign out. */
    fun signOutInBackground() {
        pendingSignOut = scope.launch {
            unregisterPushToken()
            auth.signOut()
        }
    }

    suspend fun registerPushToken() {
        val uid = currentUid() ?: return
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            Firebase.firestore.collection("fcm_tokens").document(uid)
                .set(mapOf("tokens" to FieldValue.arrayUnion(token), "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.w(TAG, "push token not registered: ${e.javaClass.simpleName}")
        }
    }

    private suspend fun unregisterPushToken() {
        val uid = currentUid() ?: return
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            Firebase.firestore.collection("fcm_tokens").document(uid)
                .set(mapOf("tokens" to FieldValue.arrayRemove(token), "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge())
                .await()
        } catch (e: Exception) {
            Log.w(TAG, "push token not removed: ${e.javaClass.simpleName}")
        }
    }
}
