package com.example.gamifiedroadsafetyawareness.auth

import java.text.Normalizer
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** What the learner typed on the registration form, before any cleaning. */
data class RegistrationInput(
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val dateOfBirth: LocalDate?,
    val username: String,
    val password: String,
    val confirmPassword: String,
    val gender: String? = null,
    val contactNumber: String = ""
)

/** A registration that passed every rule, with names and username already cleaned. */
data class NewLearnerProfile(
    val username: String,
    val firstName: String,
    val middleName: String?,
    val lastName: String,
    val dateOfBirth: LocalDate,
    val gender: String,
    val contactNumber: String
) {
    val displayName: String
        get() = listOfNotNull(firstName, middleName, lastName).joinToString(" ")

    /** ISO date (yyyy-MM-dd), the format stored locally and in Firestore. */
    val dateOfBirthIso: String
        get() = dateOfBirth.format(DateTimeFormatter.ISO_LOCAL_DATE)
}

enum class RegistrationField {
    FIRST_NAME, MIDDLE_NAME, LAST_NAME, DATE_OF_BIRTH, USERNAME, PASSWORD, CONFIRM_PASSWORD, GENDER, CONTACT_NUMBER
}

enum class RegistrationError {
    REQUIRED,
    NAME_INVALID_CHARACTERS,
    NAME_TOO_LONG,
    DOB_IN_FUTURE,
    DOB_TOO_YOUNG,
    DOB_NOT_PLAUSIBLE,
    USERNAME_TOO_SHORT,
    USERNAME_TOO_LONG,
    USERNAME_INVALID_CHARACTERS,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    PASSWORD_NEEDS_LETTER,
    PASSWORD_NEEDS_NUMBER,
    PASSWORDS_DO_NOT_MATCH,
    GENDER_INVALID,
    CONTACT_INVALID
}

enum class PasswordStrength { WEAK, FAIR, STRONG }

/**
 * Every registration rule in one place. The sign-up screen uses these for instant feedback and
 * [RegistrationService] runs them again before anything is saved, so a modified client cannot skip
 * them. firestore.rules repeats the name, username and age checks for writes that reach the cloud.
 */
object RegistrationRules {
    const val MIN_AGE = 16
    const val MAX_AGE = 120
    const val NAME_MAX_LENGTH = 50
    const val USERNAME_MIN_LENGTH = 3
    const val USERNAME_MAX_LENGTH = 30
    const val PASSWORD_MIN_LENGTH = AuthManager.MIN_PASSWORD_LENGTH
    const val PASSWORD_MAX_LENGTH = 128

    /** The app serves Dagami, Leyte; "today" is the Philippine date, as in firestore.rules. */
    val PHILIPPINE_ZONE: ZoneId = ZoneId.of("Asia/Manila")

    val ALLOWED_GENDERS = setOf("MALE", "FEMALE")

    // Starts with a letter, ends with a letter or a period; inside: letters, spaces, . ' -
    // Covers "Ma. Cristina", "Dela Cruz", "O'Neil", "Santos-Reyes", "Jr.", "Ñañez".
    private val NAME_PATTERN = Regex("^\\p{L}(?:[\\p{L} .'\\-]*[\\p{L}.])?$")
    private val USERNAME_PATTERN = Regex("^[a-z0-9_]+$")
    private val PH_MOBILE_PATTERN = Regex("^(\\+63|0)9\\d{9}$")
    private val WHITESPACE = Regex("\\s+")

    fun todayInPhilippines(): LocalDate = LocalDate.now(PHILIPPINE_ZONE)

    /** Trims, collapses inner runs of spaces to one, and uses the composed form of accented letters. */
    fun normalizeName(raw: String): String =
        Normalizer.normalize(raw, Normalizer.Form.NFC).trim().replace(WHITESPACE, " ")

    fun normalizeUsername(raw: String): String = raw.trim().lowercase()

    fun normalizeContact(raw: String): String = raw.replace(Regex("[\\s-]"), "")

    /** Whole years between [dateOfBirth] and [today]. A 29 February birthday counts from 1 March. */
    fun ageOn(dateOfBirth: LocalDate, today: LocalDate): Int {
        val birthdayPassed = today.monthValue > dateOfBirth.monthValue ||
            (today.monthValue == dateOfBirth.monthValue && today.dayOfMonth >= dateOfBirth.dayOfMonth)
        return today.year - dateOfBirth.year - if (birthdayPassed) 0 else 1
    }

    fun validateName(raw: String, required: Boolean): RegistrationError? {
        val name = normalizeName(raw)
        return when {
            name.isEmpty() -> if (required) RegistrationError.REQUIRED else null
            name.length > NAME_MAX_LENGTH -> RegistrationError.NAME_TOO_LONG
            !NAME_PATTERN.matches(name) -> RegistrationError.NAME_INVALID_CHARACTERS
            else -> null
        }
    }

    fun validateDateOfBirth(dateOfBirth: LocalDate?, today: LocalDate): RegistrationError? = when {
        dateOfBirth == null -> RegistrationError.REQUIRED
        dateOfBirth.isAfter(today) -> RegistrationError.DOB_IN_FUTURE
        ageOn(dateOfBirth, today) < MIN_AGE -> RegistrationError.DOB_TOO_YOUNG
        ageOn(dateOfBirth, today) > MAX_AGE -> RegistrationError.DOB_NOT_PLAUSIBLE
        else -> null
    }

    fun validateUsername(raw: String): RegistrationError? {
        val username = normalizeUsername(raw)
        return when {
            username.isEmpty() -> RegistrationError.REQUIRED
            username.length < USERNAME_MIN_LENGTH -> RegistrationError.USERNAME_TOO_SHORT
            username.length > USERNAME_MAX_LENGTH -> RegistrationError.USERNAME_TOO_LONG
            !USERNAME_PATTERN.matches(username) -> RegistrationError.USERNAME_INVALID_CHARACTERS
            else -> null
        }
    }

    fun validatePassword(password: String): RegistrationError? = when {
        password.isEmpty() -> RegistrationError.REQUIRED
        password.length < PASSWORD_MIN_LENGTH -> RegistrationError.PASSWORD_TOO_SHORT
        password.length > PASSWORD_MAX_LENGTH -> RegistrationError.PASSWORD_TOO_LONG
        !password.any { it.isLetter() } -> RegistrationError.PASSWORD_NEEDS_LETTER
        !password.any { it.isDigit() } -> RegistrationError.PASSWORD_NEEDS_NUMBER
        else -> null
    }

    fun validateConfirmPassword(password: String, confirm: String): RegistrationError? = when {
        confirm.isEmpty() -> RegistrationError.REQUIRED
        confirm != password -> RegistrationError.PASSWORDS_DO_NOT_MATCH
        else -> null
    }

    fun validateGender(gender: String?): RegistrationError? =
        if (gender.isNullOrBlank() || gender in ALLOWED_GENDERS) null else RegistrationError.GENDER_INVALID

    fun validateContact(raw: String): RegistrationError? {
        val cleaned = normalizeContact(raw)
        return if (cleaned.isEmpty() || PH_MOBILE_PATTERN.matches(cleaned)) null else RegistrationError.CONTACT_INVALID
    }

    /** Guidance only: anything that passes [validatePassword] is accepted. */
    fun passwordStrength(password: String): PasswordStrength {
        if (validatePassword(password) != null) return PasswordStrength.WEAK
        var score = 0
        if (password.length >= 12) score++
        if (password.any { it.isUpperCase() } && password.any { it.isLowerCase() }) score++
        if (password.any { !it.isLetterOrDigit() }) score++
        return if (score >= 2) PasswordStrength.STRONG else PasswordStrength.FAIR
    }

    /** Runs every rule. Returns the problems found, keyed by field; empty means valid. */
    fun validate(input: RegistrationInput, today: LocalDate): Map<RegistrationField, RegistrationError> {
        val errors = linkedMapOf<RegistrationField, RegistrationError>()
        validateName(input.firstName, required = true)?.let { errors[RegistrationField.FIRST_NAME] = it }
        validateName(input.middleName, required = false)?.let { errors[RegistrationField.MIDDLE_NAME] = it }
        validateName(input.lastName, required = true)?.let { errors[RegistrationField.LAST_NAME] = it }
        validateDateOfBirth(input.dateOfBirth, today)?.let { errors[RegistrationField.DATE_OF_BIRTH] = it }
        validateUsername(input.username)?.let { errors[RegistrationField.USERNAME] = it }
        validatePassword(input.password)?.let { errors[RegistrationField.PASSWORD] = it }
        validateConfirmPassword(input.password, input.confirmPassword)?.let { errors[RegistrationField.CONFIRM_PASSWORD] = it }
        validateGender(input.gender)?.let { errors[RegistrationField.GENDER] = it }
        validateContact(input.contactNumber)?.let { errors[RegistrationField.CONTACT_NUMBER] = it }
        return errors
    }

    /** The cleaned profile, or null when [validate] reports any problem. */
    fun toProfile(input: RegistrationInput, today: LocalDate): NewLearnerProfile? {
        if (validate(input, today).isNotEmpty()) return null
        return NewLearnerProfile(
            username = normalizeUsername(input.username),
            firstName = normalizeName(input.firstName),
            middleName = normalizeName(input.middleName).ifEmpty { null },
            lastName = normalizeName(input.lastName),
            dateOfBirth = input.dateOfBirth!!,
            gender = input.gender?.takeIf { it in ALLOWED_GENDERS } ?: "",
            contactNumber = normalizeContact(input.contactNumber)
        )
    }
}
