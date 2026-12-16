package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.audit.ActionType
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.audit.AuditResult
import com.example.gamifiedroadsafetyawareness.audit.Module as AuditModule
import com.example.gamifiedroadsafetyawareness.audit.RiskLevel
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.model.AppConfig
import com.example.gamifiedroadsafetyawareness.model.GamificationConstants
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.launch

/**
 * RoadSafe AI — Mobile App Configuration & System Policy Control Center.
 *
 * Full mobile parity with Web Admin Tab 12:
 * 1. Live System Status & Cloud Sync Card
 * 2. Examination & Assessment Standards (passing scores, timers, attempts, smart randomizations)
 * 3. Gamification & XP Economy (XP rewards, streaks, level curves)
 * 4. Language Control (EN/FIL session availability & defaults)
 * 5. Maintenance Mode & App Announcements
 * 6. Modules & Linear Progression Enforcement
 * 7. User Sessions, Security & Notifications
 * 8. Sticky Action Buttons (Save System Preferences & Reset to Defaults)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSystemSettingsScreen(
    currentAdminUsername: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val syncManager = remember { FirebaseSyncManager.getInstance() }
    val auditManager = remember { AuditManager(context) }

    val liveConfig by syncManager.appConfigFlow.collectAsStateWithLifecycle()

    // Local mutable state initialized from live config
    var quizPassScore by remember(liveConfig) { mutableIntStateOf(liveConfig.quizPassingScore) }
    var assessmentPassScore by remember(liveConfig) { mutableIntStateOf(liveConfig.assessmentPassingScore) }
    var simulationPassScore by remember(liveConfig) { mutableIntStateOf(liveConfig.simulationPassingScore) }
    var baseQuizXp by remember(liveConfig) { mutableIntStateOf(liveConfig.baseQuizXp) }
    var attemptLimit by remember(liveConfig) { mutableIntStateOf(liveConfig.quizAttemptLimit) }
    var timerSeconds by remember(liveConfig) { mutableIntStateOf(liveConfig.quizTimerSeconds) }
    var randomizeQuestions by remember(liveConfig) { mutableStateOf(liveConfig.randomizeQuestions) }
    var randomizeChoices by remember(liveConfig) { mutableStateOf(liveConfig.randomizeChoices) }
    var showCorrectAnswers by remember(liveConfig) { mutableStateOf(liveConfig.showCorrectAnswers) }
    var allowQuizRetake by remember(liveConfig) { mutableStateOf(liveConfig.allowQuizRetake) }

    var xpPerModule by remember(liveConfig) { mutableIntStateOf(liveConfig.xpPerCompletedModule) }
    var xpPerAnswer by remember(liveConfig) { mutableIntStateOf(liveConfig.xpPerCorrectAnswer) }
    var streakMultiplier by remember(liveConfig) { mutableFloatStateOf(liveConfig.dailyStreakMultiplier) }
    var xpPerLevel by remember(liveConfig) { mutableIntStateOf(liveConfig.xpPerLevel) }
    var maxLevel by remember(liveConfig) { mutableIntStateOf(liveConfig.maxLevel) }

    var langEnglish by remember(liveConfig) { mutableStateOf(liveConfig.langEnglishEnabled) }
    var langFilipino by remember(liveConfig) { mutableStateOf(liveConfig.langFilipinoEnabled) }
    var defaultLang by remember(liveConfig) { mutableStateOf(liveConfig.defaultQuizLanguage) }

    var maintenanceMode by remember(liveConfig) { mutableStateOf(liveConfig.maintenanceMode) }
    var maintenanceMsg by remember(liveConfig) { mutableStateOf(liveConfig.maintenanceMessage) }
    var announcementEnabled by remember(liveConfig) { mutableStateOf(liveConfig.announcementEnabled) }
    var announcementText by remember(liveConfig) { mutableStateOf(liveConfig.announcementMessage) }
    var enableAnimations by remember(liveConfig) { mutableStateOf(liveConfig.enableAnimations) }

    var requireModuleBeforeQuiz by remember(liveConfig) { mutableStateOf(liveConfig.requireModuleBeforeQuiz) }
    var strictLinearProgression by remember(liveConfig) { mutableStateOf(liveConfig.strictLinearProgression) }

    var allowMultipleDevices by remember(liveConfig) { mutableStateOf(liveConfig.allowMultipleDevices) }
    var enableNotifications by remember(liveConfig) { mutableStateOf(liveConfig.enableNotifications) }

    var isSaving by remember { mutableStateOf(false) }
    var showResetDefaultsConfirm by remember { mutableStateOf(false) }

    val windowInfo = LocalResponsiveWindow.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── 1. Top Header ───────────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "System Control Center",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Central policy engine controlling mobile app behavior, exams & educational standards",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── 2. Live System Status Card ──────────────────────────────────────────
        item {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = 2
            ) {
                Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NavyPrimary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.CloudSync, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("Live Cloud Sync Engine", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Text("system_settings/app_config", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (maintenanceMode) TrafficRed.copy(alpha = 0.15f) else EmeraldGreen.copy(alpha = 0.15f),
                            border = BorderStroke(1.dp, if (maintenanceMode) TrafficRed else EmeraldGreen)
                        ) {
                            Text(
                                text = if (maintenanceMode) "MAINTENANCE" else "ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (maintenanceMode) TrafficRed else EmeraldGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("APK Version: v1.2.0 (Mobile Native)", style = MaterialTheme.typography.bodySmall)
                        Text("Policy Sync: Real-Time", style = MaterialTheme.typography.bodySmall, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ── 3. Examination Standards & Randomization ────────────────────────────
        item {
            SettingsCategoryHeader(title = "EXAMINATION & ASSESSMENT STANDARDS", icon = Icons.Rounded.Quiz)
        }

        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Quiz Pass Score
                    NumberConfigRow(
                        label = "Quiz Passing Score (%)",
                        description = "Minimum score percentage required to pass a quiz",
                        value = quizPassScore,
                        onValueChange = { quizPassScore = it.coerceIn(50, 100) }
                    )

                    // Assessment Pass Score
                    NumberConfigRow(
                        label = "Driver Assessment Passing Score (%)",
                        description = "Official pass mark for licensing assessments",
                        value = assessmentPassScore,
                        onValueChange = { assessmentPassScore = it.coerceIn(50, 100) }
                    )

                    // Simulation Pass Score
                    NumberConfigRow(
                        label = "Simulation Passing Score (%)",
                        description = "Required defensive decision score in hazard trials",
                        value = simulationPassScore,
                        onValueChange = { simulationPassScore = it.coerceIn(50, 100) }
                    )

                    // Per-Question Timer Seconds
                    NumberConfigRow(
                        label = "Per-Question Countdown Timer (seconds)",
                        description = "Time limit per question (0 = Untimed, recommended: 20s)",
                        value = timerSeconds,
                        onValueChange = { timerSeconds = it.coerceIn(0, 120) }
                    )

                    // Attempt Limit
                    NumberConfigRow(
                        label = "Quiz Attempt Limit",
                        description = "Maximum attempts allowed per driver (0 = Unlimited)",
                        value = attemptLimit,
                        onValueChange = { attemptLimit = it.coerceIn(0, 10) }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Smart Randomization Toggles
                    SwitchConfigRow(
                        label = "Smart Question Randomization",
                        description = "Randomize question order dynamically using Fisher-Yates shuffle",
                        checked = randomizeQuestions,
                        onCheckedChange = { randomizeQuestions = it }
                    )

                    SwitchConfigRow(
                        label = "Smart Choice / Option Shuffling",
                        description = "Randomize choices A, B, C, D per question while preserving answer key",
                        checked = randomizeChoices,
                        onCheckedChange = { randomizeChoices = it }
                    )

                    SwitchConfigRow(
                        label = "Show Correct Answers on Review",
                        description = "Allow drivers to review correct answers and legal explanations",
                        checked = showCorrectAnswers,
                        onCheckedChange = { showCorrectAnswers = it }
                    )

                    SwitchConfigRow(
                        label = "Allow Quiz Retakes",
                        description = "Permit learners to retake quizzes to improve their score and safety rating",
                        checked = allowQuizRetake,
                        onCheckedChange = { allowQuizRetake = it }
                    )
                }
            }
        }

        // ── 5. Session Bilingual Language Control ───────────────────────────────
        item {
            SettingsCategoryHeader(title = "SESSION BILINGUAL LANGUAGE CONTROL", icon = Icons.Rounded.Translate)
        }

        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SwitchConfigRow(
                        label = "Enable English Quizzes [ 🇬🇧 English ]",
                        description = "Make English language exams available in session language selector",
                        checked = langEnglish,
                        onCheckedChange = { langEnglish = it }
                    )

                    SwitchConfigRow(
                        label = "Enable Filipino Quizzes [ 🇵🇭 Filipino ]",
                        description = "Make Tagalog/Filipino exams available in session language selector",
                        checked = langFilipino,
                        onCheckedChange = { langFilipino = it }
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)) {
                            Text("Default Pre-Selected Language", style = MaterialTheme.typography.titleSmall)
                            Text("Initial selection when entering an assessment session", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = defaultLang == "en",
                                onClick = { defaultLang = "en" },
                                label = { Text("English") }
                            )
                            FilterChip(
                                selected = defaultLang == "fil",
                                onClick = { defaultLang = "fil" },
                                label = { Text("Filipino") }
                            )
                        }
                    }
                }
            }
        }

        // ── 6. Maintenance Mode & App Announcements ─────────────────────────────
        item {
            SettingsCategoryHeader(title = "MAINTENANCE & MUNICIPAL ANNOUNCEMENTS", icon = Icons.Rounded.Campaign)
        }

        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SwitchConfigRow(
                        label = "System Maintenance Mode",
                        description = "Locks mobile app exam and module access with custom announcement",
                        checked = maintenanceMode,
                        onCheckedChange = { maintenanceMode = it }
                    )

                    if (maintenanceMode) {
                        OutlinedTextField(
                            value = maintenanceMsg,
                            onValueChange = { maintenanceMsg = it },
                            label = { Text("Maintenance Announcement Message") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    SwitchConfigRow(
                        label = "Pinned Dashboard Announcement",
                        description = "Displays broadcast banner at the top of driver mobile dashboard",
                        checked = announcementEnabled,
                        onCheckedChange = { announcementEnabled = it }
                    )

                    if (announcementEnabled) {
                        OutlinedTextField(
                            value = announcementText,
                            onValueChange = { announcementText = it },
                            label = { Text("Broadcast Message to Drivers") },
                            placeholder = { Text("e.g., LTO Driver Orientation scheduled at Dagami Civic Center...") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }

                    SwitchConfigRow(
                        label = "Mobile In-App Animations",
                        description = "Smooth transition effects and level-up particle celebrations",
                        checked = enableAnimations,
                        onCheckedChange = { enableAnimations = it }
                    )
                }
            }
        }

        // ── 7. Modules & Progression Rules ──────────────────────────────────────
        item {
            SettingsCategoryHeader(title = "MODULES & PROGRESSION RULES", icon = Icons.Rounded.School)
        }

        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SwitchConfigRow(
                        label = "Require Reading Before Taking Quiz",
                        description = "Enforces opening and reviewing module content before unlocking exam",
                        checked = requireModuleBeforeQuiz,
                        onCheckedChange = { requireModuleBeforeQuiz = it }
                    )

                    SwitchConfigRow(
                        label = "Strict Linear Progression",
                        description = "Drivers must complete Module N before unlocking Module N+1",
                        checked = strictLinearProgression,
                        onCheckedChange = { strictLinearProgression = it }
                    )
                }
            }
        }

        // ── 8. User Sessions & Notifications ────────────────────────────────────
        item {
            SettingsCategoryHeader(title = "SESSIONS & NOTIFICATIONS", icon = Icons.Rounded.Security)
        }

        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SwitchConfigRow(
                        label = "Allow Multi-Device Login",
                        description = "Permit drivers to access the same account across multiple Android devices",
                        checked = allowMultipleDevices,
                        onCheckedChange = { allowMultipleDevices = it }
                    )

                    SwitchConfigRow(
                        label = "Master Push Notifications",
                        description = "Enable municipal driving reminders, streak alerts, and announcements",
                        checked = enableNotifications,
                        onCheckedChange = { enableNotifications = it }
                    )
                }
            }
        }

        // ── 8b. Centralized Date & Time / Demo Adjustment ───────────────────────
        item {
            val dateTimeState by com.example.gamifiedroadsafetyawareness.model.DateTimeService.state.collectAsState()
            var demoDateInput by remember { mutableStateOf("2026-12-04") }
            var demoTimeInput by remember { mutableStateOf("22:33") }
            var dateTimeError by remember { mutableStateOf<String?>(null) }

            Text(
                text = "Centralized Date & Time",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Timezone: ${dateTimeState.timezoneId} • Mode: ${if (dateTimeState.demoEnabled) "DEMO" else "LIVE"}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (dateTimeState.demoEnabled) AmberYellow else EmeraldGreen
                    )
                    Text(
                        text = "Display Now: ${com.example.gamifiedroadsafetyawareness.model.DateTimeService.formatDisplayDateTime(com.example.gamifiedroadsafetyawareness.model.DateTimeService.actualNowMillis(), dateTimeState)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = demoDateInput,
                            onValueChange = { demoDateInput = it; dateTimeError = null },
                            label = { Text("Demo Date (YYYY-MM-DD)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = demoTimeInput,
                            onValueChange = { demoTimeInput = it; dateTimeError = null },
                            label = { Text("Time (HH:MM)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (dateTimeError != null) {
                        Text(
                            text = dateTimeError!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                try {
                                    val parsedDate = java.time.LocalDate.parse(demoDateInput.trim())
                                    val parsedTime = java.time.LocalTime.parse(demoTimeInput.trim())
                                    val previousDesc = if (dateTimeState.demoEnabled) {
                                        com.example.gamifiedroadsafetyawareness.model.DateTimeService.formatDisplayDateTime(
                                            com.example.gamifiedroadsafetyawareness.model.DateTimeService.actualNowMillis(),
                                            dateTimeState
                                        )
                                    } else {
                                        "LIVE (${dateTimeState.timezoneId})"
                                    }
                                    val updated = com.example.gamifiedroadsafetyawareness.model.DateTimeService.setDemoDateTime(
                                        parsedDate,
                                        parsedTime,
                                        currentAdminUsername
                                    )
                                    syncManager.saveDateTimeConfig(updated)
                                    auditManager.logAction(
                                        userId = currentAdminUsername,
                                        fullName = currentAdminUsername,
                                        username = currentAdminUsername,
                                        role = "ADMIN",
                                        actionType = ActionType.SYSTEM_SETTINGS_MODIFIED,
                                        module = AuditModule.SYSTEM,
                                        description = "Updated demo date/time from '$previousDesc' to '$demoDateInput $demoTimeInput (${updated.timezoneId})'",
                                        result = AuditResult.SUCCESS,
                                        riskLevel = RiskLevel.MEDIUM
                                    )
                                    Toast.makeText(context, "Demo date & time applied system-wide", Toast.LENGTH_SHORT).show()
                                } catch (_: Exception) {
                                    dateTimeError = "Use YYYY-MM-DD and HH:MM (24h) format"
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Apply Demo Time", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                val previousDesc = if (dateTimeState.demoEnabled) {
                                    com.example.gamifiedroadsafetyawareness.model.DateTimeService.formatDisplayDateTime(
                                        com.example.gamifiedroadsafetyawareness.model.DateTimeService.actualNowMillis(),
                                        dateTimeState
                                    )
                                } else {
                                    "LIVE"
                                }
                                val updated = com.example.gamifiedroadsafetyawareness.model.DateTimeService.resetToActualTime(
                                    currentAdminUsername
                                )
                                syncManager.saveDateTimeConfig(updated)
                                auditManager.logAction(
                                    userId = currentAdminUsername,
                                    fullName = currentAdminUsername,
                                    username = currentAdminUsername,
                                    role = "ADMIN",
                                    actionType = ActionType.SYSTEM_SETTINGS_MODIFIED,
                                    module = AuditModule.SYSTEM,
                                    description = "Restored actual system time from '$previousDesc'",
                                    result = AuditResult.SUCCESS,
                                    riskLevel = RiskLevel.MEDIUM
                                )
                                Toast.makeText(context, "Restored actual system time", Toast.LENGTH_SHORT).show()
                            },
                            enabled = dateTimeState.demoEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Restore Actual", maxLines = 1)
                        }
                    }
                }
            }
        }

        // ── 9. Sticky Actions ───────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { showResetDefaultsConfirm = true },
                    modifier = Modifier.weight(1f),
                    shape = AppShapeTokens.Button,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TrafficRed)
                ) {
                    Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Defaults")
                }

                Button(
                    onClick = {
                        isSaving = true
                        val newConfig = liveConfig.copy(
                            quizPassingScore = quizPassScore,
                            assessmentPassingScore = assessmentPassScore,
                            simulationPassingScore = simulationPassScore,
                            baseQuizXp = baseQuizXp,
                            quizAttemptLimit = attemptLimit,
                            quizTimerSeconds = timerSeconds,
                            randomizeQuestions = randomizeQuestions,
                            randomizeChoices = randomizeChoices,
                            showCorrectAnswers = showCorrectAnswers,
                            allowQuizRetake = allowQuizRetake,

                            xpPerCompletedModule = xpPerModule,
                            xpPerCorrectAnswer = xpPerAnswer,
                            dailyStreakMultiplier = streakMultiplier,
                            xpPerLevel = xpPerLevel,
                            maxLevel = maxLevel,

                            langEnglishEnabled = langEnglish,
                            langFilipinoEnabled = langFilipino,
                            defaultQuizLanguage = defaultLang,

                            maintenanceMode = maintenanceMode,
                            maintenanceMessage = maintenanceMsg,
                            announcementEnabled = announcementEnabled,
                            announcementMessage = announcementText,
                            enableAnimations = enableAnimations,

                            requireModuleBeforeQuiz = requireModuleBeforeQuiz,
                            strictLinearProgression = strictLinearProgression,

                            allowMultipleDevices = allowMultipleDevices,
                            enableNotifications = enableNotifications,
                            lastUpdatedTimestamp = System.currentTimeMillis(),
                            lastUpdatedBy = currentAdminUsername
                        )

                        scope.launch {
                            val ok = syncManager.saveAppConfig(newConfig, currentAdminUsername)
                            isSaving = false
                            if (ok) {
                                auditManager.logAction(
                                    userId = currentAdminUsername,
                                    fullName = currentAdminUsername,
                                    username = currentAdminUsername,
                                    role = "ADMIN",
                                    actionType = ActionType.SYSTEM_SETTINGS_MODIFIED,
                                    module = AuditModule.SYSTEM,
                                    description = "Updated system configuration policies in app_config.",
                                    result = AuditResult.SUCCESS,
                                    riskLevel = RiskLevel.MEDIUM
                                )
                                Toast.makeText(context, "System configuration saved & broadcasted successfully", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "Failed to persist configuration to cloud", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = AppShapeTokens.Button,
                    enabled = !isSaving
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = PureWhite, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Policies")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
    }

    // ── Reset Defaults Confirmation Dialog ──────────────────────────────────────
    if (showResetDefaultsConfirm) {
        AlertDialog(
            onDismissRequest = { showResetDefaultsConfirm = false },
            icon = { Icon(Icons.Rounded.Restore, contentDescription = null, tint = TrafficRed) },
            title = { Text("Reset to Baseline Defaults?") },
            text = {
                Text("This will reset all examination thresholds, passing scores, gamification economy rates, and maintenance flags to the municipal standard defaults.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val def = AppConfig()
                        quizPassScore = def.quizPassingScore
                        assessmentPassScore = def.assessmentPassingScore
                        simulationPassScore = def.simulationPassingScore
                        baseQuizXp = def.baseQuizXp
                        timerSeconds = def.quizTimerSeconds
                        attemptLimit = def.quizAttemptLimit
                        randomizeQuestions = def.randomizeQuestions
                        randomizeChoices = def.randomizeChoices
                        showCorrectAnswers = def.showCorrectAnswers
                        allowQuizRetake = def.allowQuizRetake

                        xpPerModule = def.xpPerCompletedModule
                        xpPerAnswer = def.xpPerCorrectAnswer
                        streakMultiplier = def.dailyStreakMultiplier
                        xpPerLevel = def.xpPerLevel
                        maxLevel = def.maxLevel

                        langEnglish = def.langEnglishEnabled
                        langFilipino = def.langFilipinoEnabled
                        defaultLang = def.defaultQuizLanguage

                        maintenanceMode = def.maintenanceMode
                        maintenanceMsg = def.maintenanceMessage
                        announcementEnabled = def.announcementEnabled
                        announcementText = def.announcementMessage

                        requireModuleBeforeQuiz = def.requireModuleBeforeQuiz
                        strictLinearProgression = def.strictLinearProgression

                        showResetDefaultsConfirm = false
                        Toast.makeText(context, "Defaults loaded. Tap 'Save Policies' to broadcast.", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficRed)
                ) {
                    Text("Reset Defaults", color = PureWhite)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetDefaultsConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsCategoryHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SwitchConfigRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = EmeraldGreen)
        )
    }
}

@Composable
private fun NumberConfigRow(
    label: String,
    description: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        OutlinedTextField(
            value = value.toString(),
            onValueChange = {
                it.toIntOrNull()?.let { num -> onValueChange(num) }
            },
            modifier = Modifier.width(90.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(8.dp)
        )
    }
}
