package com.example.gamifiedroadsafetyawareness.auth

import java.time.LocalDate

/** Result of trying to create the learner's Firestore profile. */
enum class CloudCreateResult {
    CREATED,
    /** A users/{username} document already exists, created on this or another device. */
    ALREADY_EXISTS,
    /** Firestore security rules refused the write (the server-side checks failed). */
    REJECTED,
    /** No connection, or the server did not answer in time. */
    UNAVAILABLE
}

/** Where accounts live. [AuthManager] provides the real one; tests use a fake. */
interface RegistrationBackend {
    fun localUsernameExists(username: String): Boolean
    /** Creates the Firebase login and the Firestore profile; on failure neither is left behind. */
    suspend fun createCloudProfile(profile: NewLearnerProfile, password: String): CloudCreateResult
    /** Saves the account on this device with a salted PBKDF2 hash; the password itself is never stored. */
    fun storeLocalAccount(profile: NewLearnerProfile, password: String)
    fun login(username: String, password: String): LoginResult
}

/** Timestamps of recent registration attempts on this device. */
interface RegistrationAttemptLog {
    fun attemptsSince(sinceMillis: Long): List<Long>
    fun record(atMillis: Long)
}

sealed class RegistrationOutcome {
    data class Success(val login: LoginResult.Success, val firstName: String) : RegistrationOutcome()
    data class Invalid(val errors: Map<RegistrationField, RegistrationError>) : RegistrationOutcome()
    object UsernameTaken : RegistrationOutcome()
    data class RateLimited(val retryAfterSeconds: Int) : RegistrationOutcome()
    /** The cloud refused the data even though this device accepted it (for example, a wrong clock). */
    object RejectedByServer : RegistrationOutcome()
    object NetworkUnavailable : RegistrationOutcome()
    object Failed : RegistrationOutcome()
}

/**
 * Registers a learner. Every rule is checked again here, whatever the screen already checked.
 *
 * Order: rules → attempt limit → username free on this device → Firestore profile created in a
 * transaction (this reserves the username across devices, and firestore.rules re-checks names and
 * age with the server's clock) → account stored on the device → login.
 * Nothing is stored on the device unless the cloud profile was created.
 */
class RegistrationService(
    private val backend: RegistrationBackend,
    private val attempts: RegistrationAttemptLog,
    private val nowMillis: () -> Long = System::currentTimeMillis,
    private val today: () -> LocalDate = RegistrationRules::todayInPhilippines
) {
    companion object {
        const val MAX_ATTEMPTS = 5
        const val ATTEMPT_WINDOW_MS = 15 * 60 * 1000L
    }

    suspend fun register(input: RegistrationInput): RegistrationOutcome {
        val errors = RegistrationRules.validate(input, today())
        if (errors.isNotEmpty()) return RegistrationOutcome.Invalid(errors)
        val profile = RegistrationRules.toProfile(input, today()) ?: return RegistrationOutcome.Failed

        val now = nowMillis()
        val recent = attempts.attemptsSince(now - ATTEMPT_WINDOW_MS)
        if (recent.size >= MAX_ATTEMPTS) {
            val retryAt = recent.min() + ATTEMPT_WINDOW_MS
            return RegistrationOutcome.RateLimited(((retryAt - now + 999) / 1000).toInt().coerceAtLeast(1))
        }
        attempts.record(now)

        if (backend.localUsernameExists(profile.username)) return RegistrationOutcome.UsernameTaken

        when (backend.createCloudProfile(profile, input.password)) {
            CloudCreateResult.CREATED -> Unit
            CloudCreateResult.ALREADY_EXISTS -> return RegistrationOutcome.UsernameTaken
            CloudCreateResult.REJECTED -> return RegistrationOutcome.RejectedByServer
            CloudCreateResult.UNAVAILABLE -> return RegistrationOutcome.NetworkUnavailable
        }

        backend.storeLocalAccount(profile, input.password)
        return when (val login = backend.login(profile.username, input.password)) {
            is LoginResult.Success -> RegistrationOutcome.Success(login, profile.firstName)
            else -> RegistrationOutcome.Failed
        }
    }
}
