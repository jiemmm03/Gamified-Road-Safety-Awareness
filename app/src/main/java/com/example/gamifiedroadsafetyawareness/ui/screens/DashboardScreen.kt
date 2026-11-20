package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.model.AchievementDefinitions
import com.example.gamifiedroadsafetyawareness.model.BadgeItem
import com.example.gamifiedroadsafetyawareness.model.GamificationConstants
import com.example.gamifiedroadsafetyawareness.model.MockData
import com.example.gamifiedroadsafetyawareness.model.XpManager
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.SkeletonLoader
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * RoadSafe AI — Complete Redesigned & Optimized User Dashboard.
 *
 * Organized into 7 prioritized sections:
 * 1. Welcome and Profile Header
 * 2. Learning Progress Overview
 * 3. Continue Learning
 * 4. Quick Access Features (2x2 Grid)
 * 5. Learning Statistics (Compact)
 * 6. Recent Learning Activity (3 most recent)
 * 7. Achievements Preview (Max 3 badges)
 */
@Composable
fun DashboardScreen(
    userName: String,
    username: String = "",
    xpManager: XpManager? = null,
    onLaunchSimulation: () -> Unit,
    onNavigateToGamification: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    onNavigateToModules: () -> Unit = {},
    onNavigateToKnowledgeLevels: () -> Unit = {},
    onNavigateToQuiz: () -> Unit = {},
    onNavigateToAiCoach: () -> Unit = onNavigateToAnalytics,
    onNavigateToLearningHistory: () -> Unit = {},
    modifier: Modifier = Modifier,
    userProgress: UserProgressEntity? = null,
    hoursUntilStreakExpires: Long = 0
) {
    val userXp = userProgress?.totalXp ?: 0
    val userLevel = userProgress?.currentLevel ?: 1
    val userStreak = userProgress?.currentStreak ?: 0
    val levelProgress = GamificationConstants.getLevelProgress(userXp, userLevel)
    val xpIntoLevel = GamificationConstants.getCurrentLevelXp(userXp, userLevel)
    val xpForNextLevel = GamificationConstants.getXpForNextLevel(userLevel)
    val levelName = GamificationConstants.getLevelName(userLevel)

    val completedModuleIds = remember(userProgress?.completedModuleIds) {
        userProgress?.completedModuleIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    }
    val completedModulesCount = completedModuleIds.size
    val totalModules = MockData.learningModules.size
    val overallModuleProgress = if (totalModules > 0) completedModulesCount.toFloat() / totalModules else 0f

    // ── Asynchronous recent activity & achievements loading ─────────────────
    var recentAttempts by remember { mutableStateOf<List<QuizAttemptEntity>>(emptyList()) }
    var unlockedBadges by remember { mutableStateOf<List<BadgeItem>>(emptyList()) }
    var isLoadingData by remember { mutableStateOf(true) }

    val effectiveUsername = username.ifBlank { userProgress?.userId ?: "" }

    LaunchedEffect(effectiveUsername, xpManager) {
        if (effectiveUsername.isNotBlank() && xpManager != null) {
            try {
                val attempts = xpManager.getAttemptsForUser(effectiveUsername).take(3)
                recentAttempts = attempts

                val unlockedIds = xpManager.getUnlockedAchievementIds(effectiveUsername)
                unlockedBadges = AchievementDefinitions.toBadgeItems(unlockedIds)
                    .filter { it.isUnlocked }
                    .take(3)
            } catch (_: Exception) {
                // Graceful fallback to progress entity
            }
        }
        delay(350)
        isLoadingData = false
    }

    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> stringResource(R.string.dashboard_greeting_morning)
        in 12..17 -> stringResource(R.string.dashboard_greeting_afternoon)
        else -> stringResource(R.string.dashboard_greeting_evening)
    }

    val currentDateStr = remember {
        SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())
    }

    // Determine next incomplete module for "Continue Learning"
    val nextModule = remember(completedModuleIds) {
        MockData.learningModules.firstOrNull { it.id !in completedModuleIds }
            ?: MockData.learningModules.firstOrNull()
    }
    val allModulesFinished = completedModuleIds.size >= totalModules && totalModules > 0

    if (isLoadingData && userProgress == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(Dimens.dashboardHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
        ) {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            SkeletonLoader(height = 64.dp)
            SkeletonLoader(height = 160.dp)
            SkeletonLoader(height = 120.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)) {
                SkeletonLoader(height = 100.dp, modifier = Modifier.weight(1f))
                SkeletonLoader(height = 100.dp, modifier = Modifier.weight(1f))
            }
            SkeletonLoader(height = 80.dp)
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Dimens.dashboardHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── 1. Welcome and Profile Header ───────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RoadSafe AI • Municipality of Dagami, Leyte",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = BadgeGold,
                            letterSpacing = 0.5.sp,
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$greeting $userName!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = currentDateStr,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(Dimens.spacingMedium))

                // Profile initials avatar with PNP Gold badge border
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NavyPrimary)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "View Profile",
                            onClick = onNavigateToGamification
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val initials = userName.split(" ")
                        .filter { it.isNotBlank() }
                        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                        .take(2)
                        .joinToString("")
                        .ifBlank { "U" }

                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = Color.Transparent,
                        border = BorderStroke(2.dp, BadgeGold)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = BadgeGold
                            )
                        }
                    }
                }
            }
        }

        // ── 2. Learning Progress Overview ───────────────────────────────────
        item {
            DashboardCard(
                borderColor = BadgeGold.copy(alpha = 0.35f),
                containerColor = MaterialTheme.colorScheme.surface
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
                        .padding(Dimens.cardPadding)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Level badge & Total XP
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = BadgeGold.copy(alpha = 0.15f),
                                    border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "LEVEL $userLevel • $levelName",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.5.sp,
                                            fontSize = 11.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = BadgeGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "$userXp XP",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimens.spacingMedium))

                        // Animated Level Progress Bar
                        val animatedLevelProgress by animateFloatAsState(
                            targetValue = levelProgress,
                            animationSpec = tween(durationMillis = 800),
                            label = "levelProgress"
                        )

                        LinearProgressIndicator(
                            progress = { animatedLevelProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = BadgeGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(Dimens.spacingSmall))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$xpIntoLevel / $xpForNextLevel XP to Level ${userLevel + 1}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${(levelProgress * 100).toInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(Dimens.spacingMedium))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(Dimens.spacingMedium))

                        // Bottom Metrics: Overall Module Completion & Active Streak
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Completion rate
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "${(overallModuleProgress * 100).toInt()}% Completed",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$completedModulesCount of $totalModules Modules",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            // Streak
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(AmberYellow.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = AmberYellow,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$userStreak Days Streak",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (hoursUntilStreakExpires > 0) "${hoursUntilStreakExpires}h left today" else "Streak Active",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hoursUntilStreakExpires in 1..4) TrafficRed else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── 3. Continue Learning ────────────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (allModulesFinished) "MODULE MASTERY ACHIEVED" else "CONTINUE LEARNING",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard(
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = if (allModulesFinished) EmeraldGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                ) {
                                    Text(
                                        text = if (allModulesFinished) "CURRICULUM COMPLETED" else "RECOMMENDED NEXT STEP",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        ),
                                        color = if (allModulesFinished) EmeraldGreen else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (allModulesFinished) "All Standard Modules Mastered!" else (nextModule?.title ?: "Traffic Rules & Road Safety"),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (allModulesFinished)
                                        "You've completed all required modules. Review lessons or challenge your driving simulation score."
                                    else
                                        (nextModule?.description ?: "Master the fundamental road regulations and defensive driving principles."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(Dimens.spacingMedium))

                        AppButton(
                            text = if (allModulesFinished) "Review Modules" else if (completedModulesCount == 0) "Start Learning" else "Continue Learning",
                            onClick = onNavigateToModules,
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            containerColor = NavyPrimary
                        )
                    }
                }
            }
        }

        // ── 4. Quick Access Features (2-Column Grid) ────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "QUICK ACCESS",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                // Row 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
                ) {
                    QuickAccessCard(
                        title = "Knowledge Levels",
                        subtitle = "Levels 1–60 progression",
                        icon = Icons.Rounded.School,
                        iconTint = BadgeGold,
                        onClick = onNavigateToKnowledgeLevels,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessCard(
                        title = "Training Modules",
                        subtitle = "Traffic rules & education",
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        iconTint = NavyPrimary,
                        onClick = onNavigateToModules,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.cardVerticalSpacing))

                // Row 2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
                ) {
                    QuickAccessCard(
                        title = "Driving Sim",
                        subtitle = "20 decision trials",
                        icon = Icons.Rounded.Psychology,
                        iconTint = EmeraldGreen,
                        onClick = onLaunchSimulation,
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessCard(
                        title = "AI Road Coach",
                        subtitle = "Personalized advice",
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = AmberYellow,
                        onClick = onNavigateToAiCoach,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ── 5. Learning Statistics (Compact) ────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "LEARNING STATISTICS",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Dimens.spacingMedium, horizontal = Dimens.spacingSmall),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatCell(
                            label = "Quizzes",
                            value = "${userProgress?.quizzesCompleted ?: 0}",
                            color = BadgeGold
                        )
                        StatDivider()
                        StatCell(
                            label = "Simulations",
                            value = "${userProgress?.scenariosCompleted ?: 0}",
                            color = EmeraldGreen
                        )
                        StatDivider()
                        StatCell(
                            label = "Correct",
                            value = "${userProgress?.completedQuestionsCount ?: 0}",
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // ── 6. Recent Learning Activity ─────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT ACTIVITY",
                        style = AppTypeScale.eyebrowLabel,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = "View all learning activity",
                            onClick = onNavigateToLearningHistory
                        )
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        if (recentAttempts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = Dimens.spacingLarge),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(Dimens.spacingSmall))
                                    Text(
                                        text = "No recent learning activity yet.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Take a quiz or complete a module to track progress here.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                recentAttempts.forEach { attempt ->
                                    RecentActivityRow(attempt = attempt)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── 7. Achievements Preview ─────────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ACHIEVEMENTS",
                        style = AppTypeScale.eyebrowLabel,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "View Badges",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = "View all achievements",
                            onClick = onNavigateToGamification
                        )
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        if (unlockedBadges.isEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(BadgeGold.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = BadgeGold,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Badges Awaiting Unlock",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Pass your first quiz or simulation to earn your recruit driver badges!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                unlockedBadges.forEach { badge ->
                                    AchievementPreviewChip(
                                        badge = badge,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom padding
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        }
    }
}

// ─── Reusable Helper Components ─────────────────────────────────────────────

@Composable
private fun QuickAccessCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 110.dp)
            .clip(RoundedCornerShape(Dimens.cardCornerRadius))
            .clickable(
                onClickLabel = title,
                role = Role.Button,
                onClick = onClick
            ),
        shape = RoundedCornerShape(Dimens.cardCornerRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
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

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = AppTypeScale.statValue.copy(fontSize = 18.sp),
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    )
}

@Composable
private fun RecentActivityRow(attempt: QuizAttemptEntity) {
    val resultColor = if (attempt.passed) EmeraldGreen else TrafficRed
    val relativeTime = remember(attempt.completedAt) {
        formatRelativeTime(attempt.completedAt)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attempt.quizTitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$relativeTime • ${attempt.timeSpentSeconds}s",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = resultColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, resultColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = if (attempt.passed) "Passed · ${attempt.scorePercent}%" else "Failed · ${attempt.scorePercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = resultColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun AchievementPreviewChip(
    badge: BadgeItem,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = badge.icon,
                fontSize = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = badge.title,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun formatRelativeTime(timestamp: Long): String {
    if (timestamp <= 0) return "Recently"
    val diff = System.currentTimeMillis() - timestamp
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24

    return when {
        days > 1 -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(timestamp))
        days == 1L -> "Yesterday"
        hours > 0 -> "${hours}h ago"
        minutes > 0 -> "${minutes}m ago"
        else -> "Just now"
    }
}

// ─── Dashboard Card ─────────────────────────────────────────────────────────

/**
 * Shared dashboard card container adhering to the design system.
 */
@Composable
internal fun DashboardCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    AppCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        content = content
    )
}
