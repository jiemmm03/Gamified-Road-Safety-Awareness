package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.auth.AuthManager
import com.example.gamifiedroadsafetyawareness.auth.Permission
import com.example.gamifiedroadsafetyawareness.model.UserAccount
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.model.AppConfig
import com.example.gamifiedroadsafetyawareness.model.MockData
import com.example.gamifiedroadsafetyawareness.model.XpManager
import com.example.gamifiedroadsafetyawareness.model.AdminDashboardMetricCalculator
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppEyebrowLabel
import com.example.gamifiedroadsafetyawareness.ui.components.PoliceBadgeInsignia
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RoadSafe AI — Complete Redesigned & Optimized Admin & Super Admin Monitoring Dashboard.
 *
 * Both ADMIN and SUPER_ADMIN have the same dashboard features and management capabilities.
 *
 * Organized into 7 prioritized sections:
 * 1. Admin Welcome Header
 * 2. Essential Dashboard Statistics (4 Primary KPI Cards)
 * 3. Recent User Activity (Real-time feed)
 * 4. Learner Performance Overview (With 7d/30d/All filters)
 * 5. Users Needing Attention (Actionable criteria)
 * 6. Quick Management Actions (4 Primary Shortcuts)
 * 7. System Health and Synchronization
 */
@Composable
fun AdminDashboardScreen(
    adminName: String = "Admin",
    authManager: AuthManager,
    xpManager: XpManager? = null,
    auditManager: AuditManager? = null,
    onLogout: () -> Unit,
    onNavigateToAudit: () -> Unit = {},
    onViewReports: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToCloudMonitor: () -> Unit = {},
    onManageUsers: () -> Unit = {},
    onManageModules: () -> Unit = {},
    onReviewAnswers: () -> Unit = {},
    onManageQuestions: () -> Unit = {},
    onManageKnowledgeLevels: () -> Unit = {},
    onManageSimulations: () -> Unit = {},
    onViewAiActivity: () -> Unit = {},
    onSystemSettings: () -> Unit = {},
    onNavigateToManagement: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // ── 1. Real account records ─────────────────────────────────────────────
    var dashboardRefreshTrigger by remember { mutableIntStateOf(0) }
    val localAccounts = remember(dashboardRefreshTrigger) { authManager.getAllAccounts() }
    var cloudAccounts by remember { mutableStateOf<List<UserAccount>>(emptyList()) }
    val allAccounts = remember(localAccounts, cloudAccounts) {
        val localSet = localAccounts.map { it.username.trim().lowercase() }.toSet()
        val extra = cloudAccounts.filter { it.username.trim().lowercase() !in localSet }
        localAccounts + extra
    }
    val learnerAccounts = remember(allAccounts) {
        allAccounts.filter { it.role.equals("USER", ignoreCase = true) }
    }
    val totalRegisteredLearners = learnerAccounts.size
    val learnerUsernames = remember(learnerAccounts) {
        learnerAccounts.map { it.username.trim().lowercase() }.toSet()
    }
    val accountsMap = remember(allAccounts) {
        allAccounts.associateBy { it.username.trim().lowercase() }
    }

    // ── 2. Real progress and attempt records ────────────────────────────────
    var allProgress by remember { mutableStateOf<List<UserProgressEntity>>(emptyList()) }
    var allQuizAttempts by remember { mutableStateOf<List<QuizAttemptEntity>>(emptyList()) }
    var isLoadingMetrics by remember { mutableStateOf(true) }
    var metricsLoadError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(xpManager, dashboardRefreshTrigger) {
        isLoadingMetrics = true
        metricsLoadError = null
        if (xpManager != null) {
            try {
                allProgress = xpManager.getAllUsersProgress()
                val localAttempts = xpManager.getAllQuizAttempts()
                val cloudAttempts = try {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val sync = com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager.getInstance()
                        cloudAccounts = sync.getCloudUsers().map { cu ->
                            UserAccount(
                                username = cu.username,
                                passwordHash = "",
                                role = com.example.gamifiedroadsafetyawareness.auth.UserRole.fromRoleString(cu.role).backendValue,
                                displayName = cu.displayName.ifBlank { cu.username },
                                permissions = emptySet(),
                                createdAt = cu.lastLoginAt,
                                isActive = true
                            )
                        }
                        sync.getCloudQuizAttempts(limit = 50).map { q ->
                            val pct = if (q.totalQuestions > 0) (q.score * 100) / q.totalQuestions else 0
                            QuizAttemptEntity(
                                userId = q.userId,
                                moduleId = "",
                                quizId = q.quizId,
                                quizTitle = q.quizId,
                                difficulty = "",
                                attemptNumber = 1,
                                totalQuestions = q.totalQuestions,
                                correctCount = q.score,
                                incorrectCount = (q.totalQuestions - q.score).coerceAtLeast(0),
                                unansweredCount = 0,
                                scorePercent = pct,
                                passed = q.passed,
                                xpEarned = 0,
                                bestComboStreak = 0,
                                leveledUp = false,
                                levelAfter = 1,
                                timeSpentSeconds = 0,
                                timeChallengeCompleted = false,
                                startedAt = q.timestamp,
                                completedAt = q.timestamp
                            )
                        }
                    }
                } catch (_: Exception) {
                    emptyList()
                }
                val localKeys = localAttempts.map { "${it.userId}_${it.quizId}_${it.completedAt}" }.toSet()
                val extraAttempts = cloudAttempts.filter { "${it.userId}_${it.quizId}_${it.completedAt}" !in localKeys }
                allQuizAttempts = (localAttempts + extraAttempts).sortedByDescending { it.completedAt }
            } catch (_: Exception) {
                allProgress = emptyList()
                allQuizAttempts = emptyList()
                metricsLoadError = "Dashboard data could not be loaded."
            }
        }
        isLoadingMetrics = false
    }

    // ── 3. Live Firebase AppConfig ──────────────────────────────────────────
    val syncManager = remember { FirebaseSyncManager.getInstance() }
    val appConfig by syncManager.appConfigFlow.collectAsStateWithLifecycle()
    val isFirebaseAuthConnected = remember {
        runCatching { FirebaseAuth.getInstance().currentUser != null }.getOrDefault(false)
    }

    // ── 4. KPI Calculations (Exact formulas from prompt) ────────────────────
    val sevenDaysAgo = remember { System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000) }
    val thirtyDaysAgo = remember { System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000) }

    val eligibleModuleIds = remember {
        MockData.learningModules.filter { it.hasQuiz }.map { it.id }.toSet()
    }
    val dashboardMetrics = remember(allAccounts, allProgress, allQuizAttempts, eligibleModuleIds) {
        AdminDashboardMetricCalculator.calculate(
            accounts = allAccounts,
            progress = allProgress,
            attempts = allQuizAttempts,
            eligibleModuleIds = eligibleModuleIds
        )
    }
    val activeLearners7d = dashboardMetrics.activeLearners7d
    val learnersCompletedAll = dashboardMetrics.completedModuleAssignments
    val learningCompletionRate = dashboardMetrics.moduleCompletionPercent
    val totalAttemptsCount = dashboardMetrics.validGradedAttempts
    val passedAttemptsCount = dashboardMetrics.passedAttempts
    val overallPassRate = dashboardMetrics.quizPassRatePercent

    // ── 5. Time Filter for Learner Performance Overview ─────────────────────
    var selectedTimeFilter by remember { mutableIntStateOf(0) } // 0: 7 Days, 1: 30 Days, 2: All Time
    val filteredAttempts = remember(selectedTimeFilter, allQuizAttempts, learnerUsernames) {
        val validLearnerAttempts = allQuizAttempts
            .filter { it.userId.trim().lowercase() in learnerUsernames }
            .filter { it.completedAt > 0L && it.totalQuestions > 0 && it.scorePercent in 0..100 && it.attemptNumber > 0 }
        when (selectedTimeFilter) {
            0 -> validLearnerAttempts.filter { it.completedAt >= sevenDaysAgo }
            1 -> validLearnerAttempts.filter { it.completedAt >= thirtyDaysAgo }
            else -> validLearnerAttempts
        }
    }
    val filteredAttemptsCount = filteredAttempts.size
    val filteredPassedCount = filteredAttempts.count { it.passed }
    val filteredFailedCount = filteredAttemptsCount - filteredPassedCount
    val filteredAvgScore = if (filteredAttemptsCount > 0) {
        (filteredAttempts.map { it.scorePercent }.average()).toInt()
    } else 0

    // ── 6. Users Needing Attention (Measurable criteria) ────────────────────
    data class LearnerAttentionItem(
        val username: String,
        val displayName: String,
        val reason: String,
        val failedCount: Int
    )

    val learnersNeedingAttention = remember(allQuizAttempts, allProgress, learnerAccounts) {
        val attentionList = mutableListOf<LearnerAttentionItem>()

        // Check 1: Learners with >= 2 failed attempts
        val failsByUser = allQuizAttempts.filter { !it.passed }
            .groupBy { it.userId.trim().lowercase() }

        failsByUser.forEach { (userId, fails) ->
            if (fails.size >= 2) {
                val account = accountsMap[userId]
                val dName = account?.displayName ?: userId
                attentionList.add(
                    LearnerAttentionItem(
                        username = userId,
                        displayName = dName,
                        reason = "${fails.size} failed quiz attempts (Avg: ${(fails.map { it.scorePercent }.average()).toInt()}%)",
                        failedCount = fails.size
                    )
                )
            }
        }

        // Check 2: Learners with 0 completed modules registered > 3 days ago
        val threeDaysAgo = System.currentTimeMillis() - (3L * 24 * 60 * 60 * 1000)
        val progressMap = allProgress.associateBy { it.userId.trim().lowercase() }
        learnerAccounts.forEach { account ->
            val uId = account.username.trim().lowercase()
            if (attentionList.none { it.username == uId }) {
                val prog = progressMap[uId]
                val completedCount = prog?.completedModuleIds?.split(",")?.filter { it.isNotBlank() }?.size ?: 0
                val createdTime = account.createdAt
                if (createdTime > 0 && createdTime <= threeDaysAgo && completedCount == 0) {
                    attentionList.add(
                        LearnerAttentionItem(
                            username = uId,
                            displayName = account.displayName,
                            reason = "0 modules completed since registration",
                            failedCount = 0
                        )
                    )
                }
            }
        }

        attentionList.take(5)
    }

    val currentDateStr = remember {
        com.example.gamifiedroadsafetyawareness.model.DateTimeService.formatDisplayDate(
            com.example.gamifiedroadsafetyawareness.model.DateTimeService.actualNowMillis()
        )
    }

    val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
    val greetingPrefix = remember(currentHour) {
        when (currentHour) {
            in 0..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val windowInfo = LocalResponsiveWindow.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── 1. Admin Welcome Header ─────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = AppShapeTokens.RadiusLg,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.4f)),
                shadowElevation = 3.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    NavyPrimary.copy(alpha = 0.05f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AppEyebrowLabel(
                                text = "ROADSAFE AI • MUNICIPALITY OF DAGAMI, LEYTE",
                                color = BadgeGold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$greetingPrefix, $adminName",
                                color = MaterialTheme.colorScheme.onSurface,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = AppFontSize.headline
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentDateStr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = EmeraldGreen.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(EmeraldGreen)
                                    )
                                    Text(
                                        text = if (isFirebaseAuthConnected) "SYSTEM OPERATIONAL • LIVE SYNC ACTIVE" else "SYSTEM OPERATIONAL • LOCAL DATABASE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = AppFontSize.micro
                                        ),
                                        color = EmeraldGreen
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { dashboardRefreshTrigger++ },
                                enabled = !isLoadingMetrics
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh dashboard",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            PoliceBadgeInsignia(
                                size = 52.dp,
                                badgeColor = BadgeGold,
                                baseColor = NavyPrimary
                            )
                        }
                    }
                }
            }
        }

        // ── 2. Essential Dashboard Statistics (4 Primary KPI Cards) ─────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ESSENTIAL METRICS",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                if (metricsLoadError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapeTokens.RadiusMd,
                        color = TrafficRed.copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, TrafficRed.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = metricsLoadError ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = TrafficRed,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { dashboardRefreshTrigger++ }) {
                                Text("Retry")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(Dimens.cardVerticalSpacing))
                }

                // Responsive 4-KPI grid: 2×2 on compact phones, 4×1 on expanded viewports
                ResponsiveFourItemGrid(
                    spacing = windowInfo.gridSpacing,
                    first = { mod ->
                        KpiCard(
                            title = "Total Registered",
                            value = totalRegisteredLearners.toString(),
                            subtitle = "Citizen learner accounts",
                            icon = Icons.Rounded.People,
                            iconTint = NavyPrimary,
                            modifier = mod
                        )
                    },
                    second = { mod ->
                        KpiCard(
                            title = "Active Users",
                            value = activeLearners7d.toString(),
                            subtitle = "Active in past 7 days",
                            icon = Icons.AutoMirrored.Rounded.TrendingUp,
                            iconTint = EmeraldGreen,
                            modifier = mod
                        )
                    },
                    third = { mod ->
                        KpiCard(
                            title = "Module Completion",
                            value = if (isLoadingMetrics) "—" else learningCompletionRate?.let { "$it%" } ?: "—",
                            subtitle = if (dashboardMetrics.eligibleModuleAssignments == 0) "No modules assigned yet" else "$learnersCompletedAll of ${dashboardMetrics.eligibleModuleAssignments} assignments completed",
                            icon = Icons.Rounded.School,
                            iconTint = BadgeGold,
                            modifier = mod
                        )
                    },
                    fourth = { mod ->
                        KpiCard(
                            title = "Quiz Pass Rate",
                            value = if (isLoadingMetrics) "—" else overallPassRate?.let { "$it%" } ?: "—",
                            subtitle = if (totalAttemptsCount == 0) "No graded attempts yet" else "$passedAttemptsCount of $totalAttemptsCount attempts",
                            icon = Icons.Rounded.Quiz,
                            iconTint = AmberYellow,
                            modifier = mod
                        )
                    }
                )
            }
        }

        // ── 3. Recent User Activity (Real-time feed) ────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT USER ACTIVITY",
                        style = AppTypeScale.eyebrowLabel,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Review Answers",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.clickable(
                                role = Role.Button,
                                onClickLabel = "View Quiz Review",
                                onClick = onReviewAnswers
                            ).padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                        Text(
                            text = "View All Activity",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.clickable(
                                role = Role.Button,
                                onClickLabel = "View All Activity",
                                onClick = onNavigateToAudit
                            ).padding(vertical = 12.dp, horizontal = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        val recentAttemptsList = remember(allQuizAttempts, learnerUsernames) {
                            allQuizAttempts
                                .filter { it.userId.trim().lowercase() in learnerUsernames }
                                .filter { it.completedAt > 0L && it.totalQuestions > 0 && it.scorePercent in 0..100 && it.attemptNumber > 0 }
                                .take(6)
                        }

                        if (recentAttemptsList.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Dimens.spacingLarge),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = "No user activity recorded yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                recentAttemptsList.forEach { attempt ->
                                    val userAccount = accountsMap[attempt.userId.trim().lowercase()]
                                    val userName = userAccount?.displayName?.ifBlank { null } ?: attempt.userId
                                    val activityTitle = when {
                                        attempt.quizTitle.contains("Simulation", ignoreCase = true) || attempt.quizTitle.contains("Hazard", ignoreCase = true) ->
                                            if (attempt.passed) "Passed Driving Simulation" else "Driving Simulation (Needs Practice)"
                                        attempt.quizTitle.contains("Road Sign", ignoreCase = true) ->
                                            if (attempt.passed) "Passed Road Sign Recognition Assessment" else "Failed Road Sign Recognition Assessment"
                                        attempt.passed -> "Passed ${attempt.quizTitle}"
                                        else -> "Failed ${attempt.quizTitle}"
                                    }

                                    AdminActivityRow(
                                        userName = userName,
                                        userId = attempt.userId,
                                        activityTitle = activityTitle,
                                        quizTitle = attempt.quizTitle,
                                        scorePercent = attempt.scorePercent,
                                        correctCount = attempt.correctCount,
                                        totalQuestions = attempt.totalQuestions,
                                        passed = attempt.passed,
                                        durationSeconds = attempt.timeSpentSeconds,
                                        timestamp = attempt.completedAt
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimens.spacingSmall))
                        Text(
                            text = "⚡ Real-time activity synchronized from Room SQLite and Firestore",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // ── 4. Learner Performance Overview ─────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LEARNER PERFORMANCE",
                        style = AppTypeScale.eyebrowLabel,
                        color = MaterialTheme.colorScheme.primary
                    )

                    // Time filter chips (7 Days, 30 Days, All Time)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("7D", "30D", "All").forEachIndexed { index, label ->
                            val isSelected = selectedTimeFilter == index
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BadgeGold else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.clickable { selectedTimeFilter = index }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = AppFontSize.micro
                                    ),
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = filteredAttemptsCount.toString(),
                                    style = AppTypeScale.statValue.copy(fontSize = AppFontSize.titleLarge),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Attempts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$filteredAvgScore%",
                                    style = AppTypeScale.statValue.copy(fontSize = AppFontSize.titleLarge),
                                    color = if (filteredAvgScore >= 75) EmeraldGreen else AmberYellow
                                )
                                Text(
                                    text = "Avg Score",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(30.dp)
                                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$filteredPassedCount / $filteredFailedCount",
                                    style = AppTypeScale.statValue.copy(fontSize = AppFontSize.titleLarge),
                                    color = BadgeGold
                                )
                                Text(
                                    text = "Pass / Fail",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimens.spacingMedium))

                        // Visual Pass / Fail Bar
                        if (filteredAttemptsCount > 0) {
                            val passRatio = filteredPassedCount.toFloat() / filteredAttemptsCount
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Pass: ${(passRatio * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldGreen
                                    )
                                    Text(
                                        text = "Fail: ${((1f - passRatio) * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TrafficRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(AppShapeTokens.RadiusXs)
                                ) {
                                    if (passRatio > 0f) {
                                        Box(
                                            modifier = Modifier
                                                .weight(passRatio)
                                                .fillMaxHeight()
                                                .background(EmeraldGreen)
                                        )
                                    }
                                    if (passRatio < 1f) {
                                        Box(
                                            modifier = Modifier
                                                .weight(1f - passRatio)
                                                .fillMaxHeight()
                                                .background(TrafficRed)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── 5. Users Needing Attention ──────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "USERS NEEDING ATTENTION",
                    style = AppTypeScale.eyebrowLabel,
                    color = TrafficRed
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard(borderColor = TrafficRed.copy(alpha = 0.25f)) {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        if (learnersNeedingAttention.isEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldGreen.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "All Learners Performing Within Safety Standards",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "No repeated quiz failures or inactive registered learners detected.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                learnersNeedingAttention.forEach { item ->
                                    Surface(
                                        shape = AppShapeTokens.RadiusSm,
                                        color = TrafficRed.copy(alpha = 0.06f),
                                        border = BorderStroke(1.dp, TrafficRed.copy(alpha = 0.2f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${item.displayName} (@${item.username})",
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = item.reason,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TrafficRed,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            TextButton(
                                                onClick = onManageUsers,
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "Inspect",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── 6. Quick Management Actions ─────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ADMINISTRATIVE GOVERNANCE",
                        style = AppTypeScale.eyebrowLabel,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Management Center",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = "Open Full Management Center",
                            onClick = onNavigateToManagement
                        )
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                // Core Governance Pillars (adaptive 1 / 2 / 4 columns)
                AdminHubCardGrid(
                    cards = listOf(
                        AdminHubCardSpec(
                            title = "User Governance",
                            description = "$totalRegisteredLearners citizen accounts & clearances",
                            icon = Icons.Rounded.ManageAccounts,
                            iconTint = NavyPrimary,
                            onClick = onManageUsers
                        ),
                        AdminHubCardSpec(
                            title = "Knowledge Levels",
                            description = "60-level progressive curriculum",
                            icon = Icons.Rounded.School,
                            iconTint = BadgeGold,
                            onClick = onManageKnowledgeLevels
                        ),
                        AdminHubCardSpec(
                            title = "Hazard Trials",
                            description = "43 situational driving scenarios & physics",
                            icon = Icons.Rounded.Psychology,
                            iconTint = EmeraldGreen,
                            onClick = onManageSimulations
                        ),
                        AdminHubCardSpec(
                            title = "System Policies",
                            description = "Passing standards, timers & security",
                            icon = Icons.Rounded.Tune,
                            iconTint = MaterialTheme.colorScheme.primary,
                            onClick = onSystemSettings
                        )
                    )
                )

                Spacer(modifier = Modifier.height(Dimens.spacingMedium))

                AppButton(
                    text = "Open Complete Management Center",
                    onClick = onNavigateToManagement,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = NavyPrimary
                )
            }
        }

        // ── 7. System Health and Synchronization ────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "SYSTEM HEALTH & SYNCHRONIZATION",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        ResponsiveFourItemGrid(
                            spacing = 8.dp,
                            first = { mod ->
                                SystemHealthPill(
                                    label = "Firebase Status",
                                    status = if (isFirebaseAuthConnected) "Online & Authed" else "Local Offline",
                                    isHealthy = isFirebaseAuthConnected,
                                    icon = Icons.Rounded.CloudSync,
                                    modifier = mod
                                )
                            },
                            second = { mod ->
                                SystemHealthPill(
                                    label = "Maintenance Mode",
                                    status = if (appConfig.maintenanceMode) "MAINTENANCE" else "Normal Operation",
                                    isHealthy = !appConfig.maintenanceMode,
                                    icon = Icons.Rounded.Security,
                                    modifier = mod
                                )
                            },
                            third = { mod ->
                                SystemHealthPill(
                                    label = "Sync Frequency",
                                    status = if (appConfig.autoSyncProgress) "Auto (${appConfig.syncFrequency})" else "Manual Only",
                                    isHealthy = appConfig.autoSyncProgress,
                                    icon = Icons.Rounded.Sync,
                                    modifier = mod
                                )
                            },
                            fourth = { mod ->
                                SystemHealthPill(
                                    label = "Config Version",
                                    status = appConfig.contentVersion,
                                    isHealthy = true,
                                    icon = Icons.Rounded.Storage,
                                    modifier = mod
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Cloud Monitor Navigation Card
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = AppShapeTokens.RadiusMd,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            onClick = onNavigateToCloudMonitor
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudSync,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "Firebase Cloud Monitor",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Live telemetry, active device presence & sync logs",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Spacer
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        }
    }
}

// ─── Component Helpers ──────────────────────────────────────────────────────

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 105.dp)
            .clip(RoundedCornerShape(Dimens.cardCornerRadius)),
        shape = RoundedCornerShape(Dimens.cardCornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = AppFontSize.display
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AdminActivityRow(
    userName: String,
    userId: String,
    activityTitle: String,
    quizTitle: String,
    scorePercent: Int,
    correctCount: Int,
    totalQuestions: Int,
    passed: Boolean,
    durationSeconds: Int,
    timestamp: Long
) {
    val resultColor = if (passed) EmeraldGreen else TrafficRed
    val formattedDateTime = remember(timestamp) {
        if (timestamp <= 0) "Recently"
        else com.example.gamifiedroadsafetyawareness.model.DateTimeService.formatDisplayDateTime(timestamp)
    }
    val userInitial = remember(userName) {
        userName.firstOrNull()?.uppercaseChar()?.toString() ?: "U"
    }

    Surface(
        shape = AppShapeTokens.RadiusMd,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: User Avatar, Name, Username & Result Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NavyPrimary.copy(alpha = 0.1f))
                            .border(1.dp, NavyPrimary.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitial,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                    }

                    Column {
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = AppFontSize.body
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "@$userId",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = resultColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, resultColor.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (passed) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = resultColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (passed) "PASSED" else "FAILED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = AppFontSize.micro,
                                letterSpacing = 0.4.sp
                            ),
                            color = resultColor
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))

            // Middle: Activity Title (Full width, wraps cleanly, no truncation!)
            Text(
                text = activityTitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = AppFontSize.bodySmall
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            // Bottom Row: Score, Duration & Exact Local Timestamp
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Score: $correctCount/$totalQuestions ($scorePercent%) • ${durationSeconds}s",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = AppFontSize.caption
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = formattedDateTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
internal fun AdminManagementCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DashboardCard(
        modifier = modifier
            .defaultMinSize(minHeight = 110.dp)
            .clickable(
                onClickLabel = title,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = AppFontSize.caption),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SystemHealthPill(
    label: String,
    status: String,
    isHealthy: Boolean,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    val statusColor = if (isHealthy) EmeraldGreen else AmberYellow

    Surface(
        shape = AppShapeTokens.RadiusMd,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = AppFontSize.caption),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = AppFontSize.micro),
                    color = statusColor
                )
            }
        }
    }
}

// ─── Data Model & Hub Grid (shared with AdminManagementScreen) ──────────────

data class AdminHubCardSpec(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val iconTint: Color,
    val onClick: () -> Unit
)

@Composable
fun AdminHubCardGrid(cards: List<AdminHubCardSpec>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cols = when {
            maxWidth >= 840.dp -> 3
            maxWidth >= 460.dp -> 2
            else -> 1
        }
        ResponsiveAdaptiveGrid(
            items = cards,
            columns = cols,
            horizontalSpacing = Dimens.cardVerticalSpacing,
            verticalSpacing = Dimens.cardVerticalSpacing
        ) { spec, itemModifier ->
            AdminManagementCard(
                title = spec.title,
                description = spec.description,
                icon = spec.icon,
                iconTint = spec.iconTint,
                onClick = spec.onClick,
                modifier = itemModifier
            )
        }
    }
}

// ─── Legacy Dialog (kept for binary compatibility) ──────────────────────────

@Composable
fun ManagePermissionsDialog(
    user: UserAccount,
    onDismiss: () -> Unit,
    onSave: (Set<Permission>) -> Unit
) {
    var editedPermissions by remember { mutableStateOf(user.permissions) }

    Dialog(onDismissRequest = onDismiss) {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.spacingMedium),
            elevation = 8
        ) {
            Column(
                modifier = Modifier
                    .padding(Dimens.cardPadding)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Manage Permissions",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "For @${user.username}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(Dimens.spacingMedium))

                Column(
                    modifier = Modifier
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Permission.values().forEach { permission ->
                        val hasPerm = editedPermissions.contains(permission)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dimens.spacingSmall)
                                .clickable {
                                    editedPermissions = if (hasPerm) {
                                        editedPermissions - permission
                                    } else {
                                        editedPermissions + permission
                                    }
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = permission.name.replace("_", " "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = hasPerm,
                                onCheckedChange = { isChecked ->
                                    editedPermissions = if (isChecked) {
                                        editedPermissions + permission
                                    } else {
                                        editedPermissions - permission
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EmeraldGreen,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = TrafficRed.copy(alpha = 0.5f)
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(Dimens.spacingLarge))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                    Button(
                        onClick = { onSave(editedPermissions) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            text = "Save Changes",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
