package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.auth.CloudCreateResult
import com.example.gamifiedroadsafetyawareness.auth.LoginResult
import com.example.gamifiedroadsafetyawareness.auth.NewLearnerProfile
import com.example.gamifiedroadsafetyawareness.auth.PasswordStrength
import com.example.gamifiedroadsafetyawareness.auth.RegistrationAttemptLog
import com.example.gamifiedroadsafetyawareness.auth.RegistrationBackend
import com.example.gamifiedroadsafetyawareness.auth.RegistrationError
import com.example.gamifiedroadsafetyawareness.auth.RegistrationField
import com.example.gamifiedroadsafetyawareness.auth.RegistrationInput
import com.example.gamifiedroadsafetyawareness.auth.RegistrationOutcome
import com.example.gamifiedroadsafetyawareness.auth.RegistrationRules
import com.example.gamifiedroadsafetyawareness.auth.RegistrationService
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RegistrationTest {

    private val today = LocalDate.of(2026, 12, 19)

    private fun input(
        first: String = "Juan",
        middle: String = "",
        last: String = "Dela Cruz",
        dob: LocalDate? = today.minusYears(20),
        username: String = "juan_dc",
        password: String = "safeRoad1",
        confirm: String = password,
        gender: String? = null,
        contact: String = ""
    ) = RegistrationInput(first, middle, last, dob, username, password, confirm, gender, contact)

    /** In-memory stand-in for the device store and Firestore. */
    private class FakeBackend(var cloudResult: CloudCreateResult = CloudCreateResult.CREATED) : RegistrationBackend {
        val local = mutableMapOf<String, Pair<NewLearnerProfile, String>>()
        val cloud = mutableSetOf<String>()
        var cloudCalls = 0

        override fun localUsernameExists(username: String) = username in local

        override suspend fun createCloudProfile(profile: NewLearnerProfile, password: String): CloudCreateResult {
            cloudCalls++
            if (cloudResult != CloudCreateResult.CREATED) return cloudResult
            if (!cloud.add(profile.username)) return CloudCreateResult.ALREADY_EXISTS
            return CloudCreateResult.CREATED
        }

        override fun storeLocalAccount(profile: NewLearnerProfile, password: String) {
            local[profile.username] = profile to password
        }

        override fun login(username: String, password: String): LoginResult {
            val stored = local[username] ?: return LoginResult.InvalidCredentials
            return if (stored.second == password) {
                LoginResult.Success(UserRole.USER, stored.first.displayName, emptySet())
            } else {
                LoginResult.InvalidCredentials
            }
        }
    }

    private class FakeAttempts : RegistrationAttemptLog {
        val times = mutableListOf<Long>()
        override fun attemptsSince(sinceMillis: Long) = times.filter { it >= sinceMillis }
        override fun record(atMillis: Long) { times += atMillis }
    }

    private fun service(backend: FakeBackend, attempts: FakeAttempts = FakeAttempts(), now: () -> Long = { 1_000_000L }) =
        RegistrationService(backend, attempts, nowMillis = now, today = { today })

    // ── Scenarios 1 and 2: 16-year-olds and older learners register ────────────────────────────

    @Test
    fun `1 - a learner who turns 16 today registers`() = runBlocking {
        val backend = FakeBackend()
        val outcome = service(backend).register(input(dob = today.minusYears(16)))
        assertTrue(outcome is RegistrationOutcome.Success)
        assertEquals("2010-12-19", backend.local.getValue("juan_dc").first.dateOfBirthIso)
    }

    @Test
    fun `2 - learners older than 16 register`() = runBlocking {
        for ((i, years) in listOf(17, 25, 60, 120).withIndex()) {
            val outcome = service(FakeBackend()).register(input(username = "user_$i", dob = today.minusYears(years.toLong())))
            assertTrue("age $years", outcome is RegistrationOutcome.Success)
        }
    }

    // ── Scenarios 3 and 4: under 16 and future dates are rejected ──────────────────────────────

    @Test
    fun `3 - a learner one day short of 16 is rejected and nothing is saved`() = runBlocking {
        val backend = FakeBackend()
        val outcome = service(backend).register(input(dob = today.minusYears(16).plusDays(1)))
        assertEquals(
            RegistrationError.DOB_TOO_YOUNG,
            (outcome as RegistrationOutcome.Invalid).errors[RegistrationField.DATE_OF_BIRTH]
        )
        assertEquals(0, backend.cloudCalls)
        assertTrue(backend.local.isEmpty())
    }

    @Test
    fun `4 - a future date of birth is rejected`() {
        assertEquals(RegistrationError.DOB_IN_FUTURE, RegistrationRules.validateDateOfBirth(today.plusDays(1), today))
        assertEquals(RegistrationError.REQUIRED, RegistrationRules.validateDateOfBirth(null, today))
        assertEquals(RegistrationError.DOB_NOT_PLAUSIBLE, RegistrationRules.validateDateOfBirth(today.minusYears(121), today))
    }

    @Test
    fun `age is worked out from the date of birth, 29 February counting from 1 March`() {
        val leap = LocalDate.of(2008, 2, 29)
        assertEquals(15, RegistrationRules.ageOn(leap, LocalDate.of(2024, 2, 28)))
        assertEquals(16, RegistrationRules.ageOn(leap, LocalDate.of(2024, 2, 29)))
        assertEquals(16, RegistrationRules.ageOn(leap, LocalDate.of(2025, 2, 28)))
        assertEquals(17, RegistrationRules.ageOn(leap, LocalDate.of(2025, 3, 1)))
        assertEquals(15, RegistrationRules.ageOn(LocalDate.of(2010, 12, 20), today))
        assertEquals(16, RegistrationRules.ageOn(LocalDate.of(2010, 12, 19), today))
    }

    // ── Scenarios 5 and 6: names ───────────────────────────────────────────────────────────────

    @Test
    fun `5 - the middle name is optional and stored as null when blank`() = runBlocking {
        val backend = FakeBackend()
        service(backend).register(input(middle = "   "))
        assertNull(backend.local.getValue("juan_dc").first.middleName)

        val withMiddle = FakeBackend()
        service(withMiddle).register(input(middle = "  Ma.   Luisa "))
        val profile = withMiddle.local.getValue("juan_dc").first
        assertEquals("Ma. Luisa", profile.middleName)
        assertEquals("Juan Ma. Luisa Dela Cruz", profile.displayName)
    }

    @Test
    fun `6 - missing first or last name is reported on that field`() = runBlocking {
        val outcome = service(FakeBackend()).register(input(first = " ", last = ""))
        val errors = (outcome as RegistrationOutcome.Invalid).errors
        assertEquals(RegistrationError.REQUIRED, errors[RegistrationField.FIRST_NAME])
        assertEquals(RegistrationError.REQUIRED, errors[RegistrationField.LAST_NAME])
        assertFalse(errors.containsKey(RegistrationField.MIDDLE_NAME))
    }

    @Test
    fun `names are cleaned and reject numbers and symbols`() {
        assertEquals("Juan Dela Cruz", RegistrationRules.normalizeName("  Juan   Dela\tCruz "))
        assertEquals("Niño", RegistrationRules.normalizeName("Niño")) // decomposed ñ becomes one letter
        for (ok in listOf("Juan", "Ma. Cristina", "O'Neil", "Santos-Reyes", "Jr.", "Ñañez", "Niño")) {
            assertNull(ok, RegistrationRules.validateName(ok, required = true))
        }
        for (bad in listOf("Juan2", "J@n", "<script>", "-Juan", "Juan-", "'", ".")) {
            assertEquals(bad, RegistrationError.NAME_INVALID_CHARACTERS, RegistrationRules.validateName(bad, required = true))
        }
        assertEquals(RegistrationError.NAME_TOO_LONG, RegistrationRules.validateName("A".repeat(51), required = true))
        assertNull(RegistrationRules.validateName("", required = false))
    }

    // ── Scenarios 7 and 8: duplicates and password confirmation ───────────────────────────────

    @Test
    fun `7 - a username taken on this device is rejected`() = runBlocking {
        val backend = FakeBackend()
        val svc = service(backend)
        assertTrue(svc.register(input()) is RegistrationOutcome.Success)
        assertEquals(RegistrationOutcome.UsernameTaken, svc.register(input(username = "  JUAN_DC ")))
    }

    @Test
    fun `7 - a username taken on another device is rejected and nothing is saved here`() = runBlocking {
        val backend = FakeBackend(cloudResult = CloudCreateResult.ALREADY_EXISTS)
        assertEquals(RegistrationOutcome.UsernameTaken, service(backend).register(input()))
        assertTrue(backend.local.isEmpty())
    }

    @Test
    fun `8 - a mismatched confirmation is rejected`() = runBlocking {
        val outcome = service(FakeBackend()).register(input(password = "safeRoad1", confirm = "safeRoad2"))
        assertEquals(
            RegistrationError.PASSWORDS_DO_NOT_MATCH,
            (outcome as RegistrationOutcome.Invalid).errors[RegistrationField.CONFIRM_PASSWORD]
        )
    }

    @Test
    fun `password rules and strength guidance`() {
        assertEquals(RegistrationError.PASSWORD_TOO_SHORT, RegistrationRules.validatePassword("abc1234"))
        assertEquals(RegistrationError.PASSWORD_NEEDS_NUMBER, RegistrationRules.validatePassword("abcdefgh"))
        assertEquals(RegistrationError.PASSWORD_NEEDS_LETTER, RegistrationRules.validatePassword("12345678"))
        assertEquals(RegistrationError.PASSWORD_TOO_LONG, RegistrationRules.validatePassword("a1".repeat(65)))
        assertNull(RegistrationRules.validatePassword("abcdefg1"))
        assertEquals(PasswordStrength.WEAK, RegistrationRules.passwordStrength("abc"))
        assertEquals(PasswordStrength.FAIR, RegistrationRules.passwordStrength("abcdefg1"))
        assertEquals(PasswordStrength.STRONG, RegistrationRules.passwordStrength("Road-Safety-2026"))
    }

    @Test
    fun `usernames are lower-cased and limited to letters, numbers and underscores`() {
        assertEquals("juan_dc", RegistrationRules.normalizeUsername("  Juan_DC "))
        assertEquals(RegistrationError.USERNAME_TOO_SHORT, RegistrationRules.validateUsername("ab"))
        assertEquals(RegistrationError.USERNAME_TOO_LONG, RegistrationRules.validateUsername("a".repeat(31)))
        assertEquals(RegistrationError.USERNAME_INVALID_CHARACTERS, RegistrationRules.validateUsername("juan-dc"))
        assertEquals(RegistrationError.USERNAME_INVALID_CHARACTERS, RegistrationRules.validateUsername("juan dc"))
    }

    // ── Scenario 9 (the app's side): a tampered request never reaches storage ─────────────────

    @Test
    fun `9 - tampered input is rejected by the service even if the screen was bypassed`() = runBlocking {
        val backend = FakeBackend()
        val outcome = service(backend).register(
            input(first = "Robert'); DROP TABLE users;--", dob = today.minusYears(10), gender = "ADMIN", contact = "123")
        )
        val errors = (outcome as RegistrationOutcome.Invalid).errors
        assertEquals(RegistrationError.NAME_INVALID_CHARACTERS, errors[RegistrationField.FIRST_NAME])
        assertEquals(RegistrationError.DOB_TOO_YOUNG, errors[RegistrationField.DATE_OF_BIRTH])
        assertEquals(RegistrationError.GENDER_INVALID, errors[RegistrationField.GENDER])
        assertEquals(RegistrationError.CONTACT_INVALID, errors[RegistrationField.CONTACT_NUMBER])
        assertEquals(0, backend.cloudCalls)
        assertTrue(backend.local.isEmpty())
    }

    @Test
    fun `9 - when the cloud refuses the data, nothing is saved on the device`() = runBlocking {
        val backend = FakeBackend(cloudResult = CloudCreateResult.REJECTED)
        assertEquals(RegistrationOutcome.RejectedByServer, service(backend).register(input()))
        assertTrue(backend.local.isEmpty())
    }

    @Test
    fun `offline registration is refused rather than risk a duplicate username`() = runBlocking {
        val backend = FakeBackend(cloudResult = CloudCreateResult.UNAVAILABLE)
        assertEquals(RegistrationOutcome.NetworkUnavailable, service(backend).register(input()))
        assertTrue(backend.local.isEmpty())
    }

    @Test
    fun `registration attempts are limited to 5 per 15 minutes`() = runBlocking {
        var now = 10_000_000L
        val attempts = FakeAttempts()
        val backend = FakeBackend(cloudResult = CloudCreateResult.UNAVAILABLE)
        val svc = service(backend, attempts) { now }
        repeat(RegistrationService.MAX_ATTEMPTS) { svc.register(input()) }
        val limited = svc.register(input())
        assertTrue(limited is RegistrationOutcome.RateLimited)
        assertEquals(15 * 60, (limited as RegistrationOutcome.RateLimited).retryAfterSeconds)
        assertEquals(RegistrationService.MAX_ATTEMPTS, backend.cloudCalls)

        now += RegistrationService.ATTEMPT_WINDOW_MS + 1
        backend.cloudResult = CloudCreateResult.CREATED
        assertTrue(svc.register(input()) is RegistrationOutcome.Success)
    }

    // ── Scenario 10: login after registration ─────────────────────────────────────────────────

    @Test
    fun `10 - the new learner is logged in and can log in again with the same password`() = runBlocking {
        val backend = FakeBackend()
        val outcome = service(backend).register(input(username = "Maria_16", first = "Maria", password = "Bikes4ever"))
        assertTrue(outcome is RegistrationOutcome.Success)
        assertEquals("Maria", (outcome as RegistrationOutcome.Success).firstName)
        assertTrue(backend.login("maria_16", "Bikes4ever") is LoginResult.Success)
        assertEquals(LoginResult.InvalidCredentials, backend.login("maria_16", "wrong-pass1"))
    }

    @Test
    fun `gender is optional, but only known values are stored`() = runBlocking {
        val backend = FakeBackend()
        service(backend).register(input(gender = null))
        assertEquals("", backend.local.getValue("juan_dc").first.gender)
        val female = FakeBackend()
        service(female).register(input(gender = "FEMALE"))
        assertEquals("FEMALE", female.local.getValue("juan_dc").first.gender)
    }
}
