package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.animation.AnimatedVisibility
import com.example.gamifiedroadsafetyawareness.ui.components.WrapRow
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Female
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Male
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.auth.AuthManager
import com.example.gamifiedroadsafetyawareness.auth.LoginResult
import com.example.gamifiedroadsafetyawareness.auth.PasswordStrength
import com.example.gamifiedroadsafetyawareness.auth.Permission
import com.example.gamifiedroadsafetyawareness.auth.RegistrationError
import com.example.gamifiedroadsafetyawareness.auth.RegistrationField
import com.example.gamifiedroadsafetyawareness.auth.RegistrationInput
import com.example.gamifiedroadsafetyawareness.auth.RegistrationOutcome
import com.example.gamifiedroadsafetyawareness.auth.RegistrationRules
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppTextField
import com.example.gamifiedroadsafetyawareness.ui.components.CelebrationBurst
import com.example.gamifiedroadsafetyawareness.ui.components.ScreenScaffold
import com.example.gamifiedroadsafetyawareness.ui.theme.AppTypeScale
import com.example.gamifiedroadsafetyawareness.ui.theme.BadgeGold
import com.example.gamifiedroadsafetyawareness.ui.theme.Dimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private enum class UsernameStatus { IDLE, CHECKING, AVAILABLE, TAKEN, UNVERIFIED }

// The Material date picker works in UTC midnight milliseconds.
private fun LocalDate.toPickerMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun pickerMillisToDate(millis: Long): LocalDate = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()

/** The on-screen text for a registration problem on [field]. */
@Composable
private fun errorText(field: RegistrationField, error: RegistrationError?): String? = when (error) {
    null -> null
    RegistrationError.REQUIRED -> when (field) {
        RegistrationField.FIRST_NAME -> stringResource(R.string.signup_error_first_name_required)
        RegistrationField.LAST_NAME -> stringResource(R.string.signup_error_last_name_required)
        RegistrationField.DATE_OF_BIRTH -> stringResource(R.string.signup_error_dob_required)
        RegistrationField.USERNAME -> stringResource(R.string.signup_error_username_required)
        RegistrationField.PASSWORD -> stringResource(R.string.signup_error_password_required)
        RegistrationField.CONFIRM_PASSWORD -> stringResource(R.string.signup_error_confirm_password_required)
        else -> stringResource(R.string.signup_error_required)
    }
    RegistrationError.NAME_INVALID_CHARACTERS -> stringResource(R.string.signup_error_name_invalid)
    RegistrationError.NAME_TOO_LONG -> stringResource(R.string.signup_error_name_too_long, RegistrationRules.NAME_MAX_LENGTH)
    RegistrationError.DOB_IN_FUTURE -> stringResource(R.string.signup_error_dob_future)
    RegistrationError.DOB_TOO_YOUNG -> stringResource(R.string.signup_error_dob_too_young)
    RegistrationError.DOB_NOT_PLAUSIBLE -> stringResource(R.string.signup_error_dob_not_plausible)
    RegistrationError.USERNAME_TOO_SHORT -> stringResource(R.string.signup_error_username_min_length)
    RegistrationError.USERNAME_TOO_LONG -> stringResource(R.string.signup_error_username_too_long, RegistrationRules.USERNAME_MAX_LENGTH)
    RegistrationError.USERNAME_INVALID_CHARACTERS -> stringResource(R.string.signup_error_username_invalid_chars)
    RegistrationError.PASSWORD_TOO_SHORT -> stringResource(R.string.signup_error_password_min_length, RegistrationRules.PASSWORD_MIN_LENGTH)
    RegistrationError.PASSWORD_TOO_LONG -> stringResource(R.string.signup_error_password_too_long, RegistrationRules.PASSWORD_MAX_LENGTH)
    RegistrationError.PASSWORD_NEEDS_LETTER -> stringResource(R.string.signup_error_password_needs_letter)
    RegistrationError.PASSWORD_NEEDS_NUMBER -> stringResource(R.string.signup_error_password_needs_number)
    RegistrationError.PASSWORDS_DO_NOT_MATCH -> stringResource(R.string.signup_error_passwords_dont_match)
    RegistrationError.GENDER_INVALID -> stringResource(R.string.signup_error_gender_invalid)
    RegistrationError.CONTACT_INVALID -> stringResource(R.string.signup_error_invalid_ph_mobile)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(
    onSignUpSuccess: (UserRole, String, Set<Permission>) -> Unit,
    onNavigateToLogin: () -> Unit,
    authManager: AuthManager,
    modifier: Modifier = Modifier
) {
    var firstName by rememberSaveable { mutableStateOf("") }
    var middleName by rememberSaveable { mutableStateOf("") }
    var lastName by rememberSaveable { mutableStateOf("") }
    var dateOfBirthIso by rememberSaveable { mutableStateOf<String?>(null) }
    val dateOfBirth = dateOfBirthIso?.let { LocalDate.parse(it) }
    var gender by rememberSaveable { mutableStateOf<String?>(null) }
    var contactNumber by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // A field shows its error once the learner has edited it, or after a submit attempt.
    var touched by remember { mutableStateOf(emptySet<RegistrationField>()) }
    var serverFieldErrors by remember { mutableStateOf(emptyMap<RegistrationField, RegistrationError>()) }
    var usernameStatus by remember { mutableStateOf(UsernameStatus.IDLE) }
    var isSubmitting by remember { mutableStateOf(false) }
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var registered by remember { mutableStateOf<Pair<LoginResult.Success, String>?>(null) }

    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val fadeAnim = remember { Animatable(0f) }
    val shakeAnim = remember { Animatable(0f) }
    val today = RegistrationRules.todayInPhilippines()

    fun currentInput() = RegistrationInput(
        firstName = firstName,
        middleName = middleName,
        lastName = lastName,
        dateOfBirth = dateOfBirth,
        username = username,
        password = password,
        confirmPassword = confirmPassword,
        gender = gender,
        contactNumber = contactNumber
    )

    val liveErrors = RegistrationRules.validate(currentInput(), today)
    fun shownError(field: RegistrationField): RegistrationError? =
        if (field in touched) liveErrors[field] ?: serverFieldErrors[field] else null

    val textFixFields = stringResource(R.string.signup_error_fix_fields)
    val textUsernameTaken = stringResource(R.string.signup_error_username_taken_generic)
    val textNetwork = stringResource(R.string.signup_error_network)
    val textServerRejected = stringResource(R.string.signup_error_server_rejected)
    val textFailed = stringResource(R.string.signup_error_registration_failed)
    val textRateLimitedTemplate = stringResource(R.string.signup_error_rate_limited)

    LaunchedEffect(Unit) {
        fadeAnim.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    // Check the username while the learner types (debounced). The final check happens on submit.
    LaunchedEffect(username) {
        serverFieldErrors = serverFieldErrors - RegistrationField.USERNAME
        if (RegistrationRules.validateUsername(username) != null) {
            usernameStatus = UsernameStatus.IDLE
            return@LaunchedEffect
        }
        usernameStatus = UsernameStatus.CHECKING
        delay(600)
        usernameStatus = when (authManager.isUsernameTaken(username)) {
            true -> UsernameStatus.TAKEN
            false -> UsernameStatus.AVAILABLE
            null -> UsernameStatus.UNVERIFIED
        }
    }

    // Show the success message, then continue to the dashboard on its own.
    LaunchedEffect(registered) {
        val done = registered ?: return@LaunchedEffect
        delay(2500)
        onSignUpSuccess(done.first.role, done.first.displayName, done.first.permissions)
    }

    fun triggerShake() {
        scope.launch {
            for (x in listOf(12f, -12f, 8f, -8f, 4f, 0f)) shakeAnim.animateTo(x, tween(50))
        }
    }

    fun submit() {
        if (isSubmitting || registered != null) return
        focusManager.clearFocus()
        bannerMessage = null
        touched = RegistrationField.entries.toSet()
        if (liveErrors.isNotEmpty()) {
            bannerMessage = textFixFields
            triggerShake()
            return
        }
        if (usernameStatus == UsernameStatus.TAKEN) {
            bannerMessage = textUsernameTaken
            triggerShake()
            return
        }
        isSubmitting = true
        scope.launch {
            val outcome = authManager.registerLearner(currentInput())
            isSubmitting = false
            when (outcome) {
                is RegistrationOutcome.Success -> registered = outcome.login to outcome.firstName
                is RegistrationOutcome.Invalid -> {
                    serverFieldErrors = outcome.errors
                    bannerMessage = textFixFields
                }
                RegistrationOutcome.UsernameTaken -> {
                    usernameStatus = UsernameStatus.TAKEN
                    bannerMessage = textUsernameTaken
                }
                is RegistrationOutcome.RateLimited ->
                    bannerMessage = textRateLimitedTemplate.format((outcome.retryAfterSeconds + 59) / 60)
                RegistrationOutcome.RejectedByServer -> bannerMessage = textServerRejected
                RegistrationOutcome.NetworkUnavailable -> bannerMessage = textNetwork
                RegistrationOutcome.Failed -> bannerMessage = textFailed
            }
            if (outcome !is RegistrationOutcome.Success) triggerShake()
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateOfBirth?.toPickerMillis(),
            initialDisplayedMonthMillis = (dateOfBirth ?: today.minusYears(RegistrationRules.MIN_AGE.toLong())).toPickerMillis(),
            yearRange = (today.year - RegistrationRules.MAX_AGE)..today.year,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = !pickerMillisToDate(utcTimeMillis).isAfter(today)
                override fun isSelectableYear(year: Int) = year <= today.year
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let {
                            dateOfBirthIso = pickerMillisToDate(it).toString()
                            touched = touched + RegistrationField.DATE_OF_BIRTH
                        }
                        showDatePicker = false
                    },
                    enabled = pickerState.selectedDateMillis != null
                ) { Text(stringResource(android.R.string.ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(android.R.string.cancel)) }
            }
        ) {
            DatePicker(
                state = pickerState,
                title = {
                    Text(
                        text = stringResource(R.string.signup_date_of_birth),
                        modifier = Modifier.padding(start = 24.dp, end = 12.dp, top = 16.dp)
                    )
                }
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.background_dagami),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF060B14).copy(alpha = 0.78f),
                            Color(0xFF002266).copy(alpha = 0.65f),
                            Color(0xFF060B14).copy(alpha = 0.88f)
                        )
                    )
                )
        )

        ScreenScaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            scrollable = true,
            backgroundColor = Color.Transparent
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "Municipality of Dagami, Leyte Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .shadow(8.dp, CircleShape, spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    .clip(CircleShape)
                    .background(Color.White)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "REPUBLIC OF THE PHILIPPINES",
                    style = AppTypeScale.eyebrowLabel.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
                    color = BadgeGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.signup_title),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() }
                )
                Text(
                    text = stringResource(R.string.signup_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            AppCard(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .alpha(fadeAnim.value)
                    .graphicsLayer { translationX = shakeAnim.value },
                borderColor = BadgeGold.copy(alpha = 0.35f),
                elevation = 6
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "NEW DRIVER REGISTRATION",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.signup_description),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                    )

                    val done = registered
                    if (done != null) {
                        SuccessPanel(
                            firstName = done.second,
                            onContinue = { onSignUpSuccess(done.first.role, done.first.displayName, done.first.permissions) }
                        )
                        return@Column
                    }

                    AnimatedVisibility(visible = bannerMessage != null) {
                        Text(
                            text = bannerMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .clip(AppShapeTokens.RadiusMd)
                                .background(MaterialTheme.colorScheme.errorContainer)
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f), AppShapeTokens.RadiusMd)
                                .padding(10.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }

                    // ── Personal information ──────────────────────────────────────────────
                    SectionLabel(stringResource(R.string.signup_section_personal))

                    val nameKeyboard = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        autoCorrectEnabled = false,
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                    AppTextField(
                        value = firstName,
                        onValueChange = { firstName = it.take(RegistrationRules.NAME_MAX_LENGTH + 10); touched = touched + RegistrationField.FIRST_NAME },
                        label = stringResource(R.string.signup_first_name),
                        leadingIcon = Icons.Rounded.Badge,
                        keyboardOptions = nameKeyboard,
                        isError = shownError(RegistrationField.FIRST_NAME) != null,
                        supportingText = errorText(RegistrationField.FIRST_NAME, shownError(RegistrationField.FIRST_NAME))
                    )
                    FieldGap()
                    AppTextField(
                        value = middleName,
                        onValueChange = { middleName = it.take(RegistrationRules.NAME_MAX_LENGTH + 10); touched = touched + RegistrationField.MIDDLE_NAME },
                        label = stringResource(R.string.signup_middle_name),
                        leadingIcon = Icons.Rounded.Badge,
                        keyboardOptions = nameKeyboard,
                        isError = shownError(RegistrationField.MIDDLE_NAME) != null,
                        supportingText = errorText(RegistrationField.MIDDLE_NAME, shownError(RegistrationField.MIDDLE_NAME))
                    )
                    FieldGap()
                    AppTextField(
                        value = lastName,
                        onValueChange = { lastName = it.take(RegistrationRules.NAME_MAX_LENGTH + 10); touched = touched + RegistrationField.LAST_NAME },
                        label = stringResource(R.string.signup_last_name),
                        leadingIcon = Icons.Rounded.Badge,
                        keyboardOptions = nameKeyboard,
                        isError = shownError(RegistrationField.LAST_NAME) != null,
                        supportingText = errorText(RegistrationField.LAST_NAME, shownError(RegistrationField.LAST_NAME))
                    )
                    FieldGap()

                    // Read-only field: tapping it (or the calendar button) opens the date picker.
                    val dobInteraction = remember { MutableInteractionSource() }
                    LaunchedEffect(dobInteraction) {
                        dobInteraction.interactions.collect { if (it is PressInteraction.Release) showDatePicker = true }
                    }
                    val dobError = shownError(RegistrationField.DATE_OF_BIRTH)
                    val ageHint = dateOfBirth?.takeIf { dobError == null }?.let {
                        stringResource(R.string.signup_age_display, RegistrationRules.ageOn(it, today))
                    }
                    AppTextField(
                        value = dateOfBirth?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG)) ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = stringResource(R.string.signup_date_of_birth),
                        placeholder = stringResource(R.string.signup_dob_placeholder),
                        leadingIcon = Icons.Rounded.CalendarMonth,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = stringResource(R.string.signup_dob_choose),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        },
                        interactionSource = dobInteraction,
                        isError = dobError != null,
                        supportingText = errorText(RegistrationField.DATE_OF_BIRTH, dobError) ?: ageHint
                    )
                    FieldGap()

                    Text(
                        text = stringResource(R.string.signup_gender_optional),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().selectableGroup(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tapping the selected option again clears it: gender is optional.
                        GenderOption(
                            label = stringResource(R.string.signup_gender_male),
                            icon = Icons.Rounded.Male,
                            selected = gender == "MALE",
                            onClick = { gender = if (gender == "MALE") null else "MALE" },
                            modifier = Modifier.weight(1f)
                        )
                        GenderOption(
                            label = stringResource(R.string.signup_gender_female),
                            icon = Icons.Rounded.Female,
                            selected = gender == "FEMALE",
                            onClick = { gender = if (gender == "FEMALE") null else "FEMALE" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    FieldGap()

                    AppTextField(
                        value = contactNumber,
                        onValueChange = { input ->
                            contactNumber = input.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }.take(16)
                            touched = touched + RegistrationField.CONTACT_NUMBER
                        },
                        label = stringResource(R.string.signup_contact_number),
                        leadingIcon = Icons.Rounded.Smartphone,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                        isError = shownError(RegistrationField.CONTACT_NUMBER) != null,
                        supportingText = errorText(RegistrationField.CONTACT_NUMBER, shownError(RegistrationField.CONTACT_NUMBER))
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // ── Account details ───────────────────────────────────────────────────
                    SectionLabel(stringResource(R.string.signup_section_account))

                    val usernameError = shownError(RegistrationField.USERNAME)
                    val usernameTaken = usernameStatus == UsernameStatus.TAKEN
                    AppTextField(
                        value = username,
                        onValueChange = { input ->
                            username = input.filterNot { it.isWhitespace() }.take(RegistrationRules.USERNAME_MAX_LENGTH + 5)
                            touched = touched + RegistrationField.USERNAME
                        },
                        label = stringResource(R.string.common_username),
                        leadingIcon = Icons.Rounded.Person,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None,
                            autoCorrectEnabled = false,
                            keyboardType = KeyboardType.Ascii,
                            imeAction = ImeAction.Next
                        ),
                        isError = usernameError != null || usernameTaken,
                        supportingText = errorText(RegistrationField.USERNAME, usernameError) ?: when (usernameStatus) {
                            UsernameStatus.CHECKING -> stringResource(R.string.signup_username_checking)
                            UsernameStatus.AVAILABLE -> stringResource(R.string.signup_username_available)
                            UsernameStatus.TAKEN -> stringResource(R.string.signup_error_username_taken_generic)
                            UsernameStatus.UNVERIFIED -> stringResource(R.string.signup_username_unverified)
                            UsernameStatus.IDLE -> stringResource(R.string.signup_username_hint)
                        },
                        trailingIcon = when (usernameStatus) {
                            UsernameStatus.CHECKING -> {
                                { CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp) }
                            }
                            UsernameStatus.AVAILABLE -> {
                                {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = stringResource(R.string.signup_username_available),
                                        tint = Color(0xFF2E7D32)
                                    )
                                }
                            }
                            else -> null
                        }
                    )
                    FieldGap()

                    val passwordError = shownError(RegistrationField.PASSWORD)
                    AppTextField(
                        value = password,
                        onValueChange = { password = it.take(RegistrationRules.PASSWORD_MAX_LENGTH + 1); touched = touched + RegistrationField.PASSWORD },
                        label = stringResource(R.string.common_password),
                        leadingIcon = Icons.Rounded.Key,
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = stringResource(R.string.common_toggle_password_visibility),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = ImeAction.Next),
                        isError = passwordError != null,
                        supportingText = errorText(RegistrationField.PASSWORD, passwordError)
                    )
                    PasswordGuidance(password)
                    FieldGap()

                    val confirmError = shownError(RegistrationField.CONFIRM_PASSWORD)
                    AppTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it.take(RegistrationRules.PASSWORD_MAX_LENGTH + 1); touched = touched + RegistrationField.CONFIRM_PASSWORD },
                        label = stringResource(R.string.signup_confirm_password),
                        leadingIcon = Icons.Rounded.VerifiedUser,
                        trailingIcon = {
                            IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                Icon(
                                    imageVector = if (confirmPasswordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = stringResource(R.string.common_toggle_password_visibility),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        isError = confirmError != null,
                        supportingText = errorText(RegistrationField.CONFIRM_PASSWORD, confirmError)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (isSubmitting) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .clip(RoundedCornerShape(Dimens.cornerRadiusMedium))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                                .semantics { liveRegion = LiveRegionMode.Polite },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.signup_creating),
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    } else {
                        AppButton(
                            text = stringResource(R.string.login_create_account),
                            onClick = { submit() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(4.dp))

                    WrapRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalSpacing = 0.dp,
                        verticalSpacing = 0.dp,
                        center = true
                    ) {
                        Text(
                            text = stringResource(R.string.signup_already_have_account),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = onNavigateToLogin, enabled = !isSubmitting) {
                            Text(
                                text = stringResource(R.string.login_log_in),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FieldGap() = Spacer(modifier = Modifier.height(6.dp))

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 4.dp, bottom = 6.dp)
            .semantics { heading() }
    )
}

/** Strength bar and the three requirements, each ticked as it is met. */
@Composable
private fun PasswordGuidance(password: String) {
    val strength = RegistrationRules.passwordStrength(password)
    val (fraction, color, label) = when {
        password.isEmpty() -> Triple(0f, MaterialTheme.colorScheme.outline, null)
        strength == PasswordStrength.STRONG -> Triple(1f, Color(0xFF2E7D32), stringResource(R.string.signup_password_strength_strong))
        strength == PasswordStrength.FAIR -> Triple(0.66f, Color(0xFFF9A825), stringResource(R.string.signup_password_strength_fair))
        else -> Triple(0.33f, MaterialTheme.colorScheme.error, stringResource(R.string.signup_password_strength_weak))
    }
    Column(modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp)) {
        if (label != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinearProgressIndicator(
                    progress = { fraction },
                    color = color,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                    modifier = Modifier.weight(1f).height(5.dp).clip(AppShapeTokens.RadiusXs)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        WrapRow(horizontalSpacing = 12.dp, verticalSpacing = 4.dp) {
            Requirement(stringResource(R.string.signup_req_length, RegistrationRules.PASSWORD_MIN_LENGTH), password.length >= RegistrationRules.PASSWORD_MIN_LENGTH)
            Requirement(stringResource(R.string.signup_req_letter), password.any { it.isLetter() })
            Requirement(stringResource(R.string.signup_req_number), password.any { it.isDigit() })
        }
    }
}

@Composable
private fun Requirement(text: String, met: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) Color(0xFF2E7D32) else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (met) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SuccessPanel(firstName: String, onContinue: () -> Unit) {
    Box {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(AppShapeTokens.RadiusLg)
                .background(MaterialTheme.colorScheme.tertiaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f), AppShapeTokens.RadiusLg)
                .padding(16.dp)
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.signup_account_created),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.tertiary
            )
            Text(
                text = stringResource(R.string.signup_success_message, firstName),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            AppButton(
                text = stringResource(R.string.signup_continue),
                onClick = onContinue,
                containerColor = MaterialTheme.colorScheme.tertiary
            )
        }
        CelebrationBurst(trigger = true, modifier = Modifier.matchParentSize())
    }
}

@Composable
private fun GenderOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val contentColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(Dimens.cornerRadiusMedium))
            .background(bgColor)
            .border(if (selected) 2.dp else 1.dp, borderColor, RoundedCornerShape(Dimens.cornerRadiusMedium))
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = if (selected) stringResource(R.string.signup_gender_selected) else null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(16.dp)
        )
    }
}
