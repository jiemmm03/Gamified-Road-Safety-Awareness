package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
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
import com.example.gamifiedroadsafetyawareness.model.MockData
import com.example.gamifiedroadsafetyawareness.model.XpManager
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.components.SkeletonLoader
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * RoadSafe AI — Professional Road Safety Education Dashboard.
 * Municipality of Dagami, Leyte.
 *
 * Implements the 9 structured educational sections:
 * 1. Welcome Message & Municipal Header
 * 2. Learning Progress Summary
 * 3. Module Completion Statistics
 * 4. Continue Learning Section
 * 5. Available Assessments (Knowledge Levels 1–60, Easy, Medium, Hard)
 * 6. Driving Simulation Access
 * 7. Road Sign Learning Section
 * 8. AI RoadSafe Coach
 * 9. Recent Learning Activities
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
    val completedModuleIds = remember(userProgress?.completedModuleIds) {
        userProgress?.completedModuleIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    }
    val completedModulesCount = completedModuleIds.size
    val totalModules = MockData.learningModules.size
    val overallModuleProgress = if (totalModules > 0) completedModulesCount.toFloat() / totalModules else 0f

    val passedQuizzesCount = userProgress?.quizzesCompleted ?: 0
    val scenariosCompleted = userProgress?.scenariosCompleted ?: 0
    val totalQuestionsMastered = userProgress?.completedQuestionsCount ?: 0

    var recentAttempts by remember { mutableStateOf<List<QuizAttemptEntity>>(emptyList()) }
    var isLoadingData by remember { mutableStateOf(true) }

    val effectiveUsername = username.ifBlank { userProgress?.userId ?: "" }

    LaunchedEffect(effectiveUsername, xpManager) {
        if (effectiveUsername.isNotBlank() && xpManager != null) {
            try {
                recentAttempts = xpManager.getAttemptsForUser(effectiveUsername).take(4)
            } catch (_: Exception) {
                // Graceful fallback
            }
        }
        delay(250)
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

    val nextModule = remember(completedModuleIds) {
        MockData.learningModules.firstOrNull { it.id !in completedModuleIds }
            ?: MockData.learningModules.firstOrNull()
    }
    val allModulesFinished = completedModuleIds.size >= totalModules && totalModules > 0

    val windowInfo = LocalResponsiveWindow.current
    if (isLoadingData && userProgress == null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(windowInfo.horizontalPadding),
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
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── 1. Welcome Message & Municipal Header ───────────────────────────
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
                            fontSize = AppFontSize.caption
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$greeting $userName!",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = AppFontSize.display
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

                // Profile initials avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NavyPrimary)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "View Learning Progress",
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

        // ── 2. Learning Progress Summary ────────────────────────────────────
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "LEARNING CURRICULUM PROGRESS",
                                    style = AppTypeScale.eyebrowLabel,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${(overallModuleProgress * 100).toInt()}% Curriculum Mastered",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = if (allModulesFinished) EmeraldGreen.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, if (allModulesFinished) EmeraldGreen.copy(alpha = 0.3f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                            ) {
                                Text(
                                    text = if (allModulesFinished) "Certified" else "$completedModulesCount of $totalModules Modules",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (allModulesFinished) EmeraldGreen else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val animatedProgress by animateFloatAsState(
                            targetValue = overallModuleProgress,
                            animationSpec = tween(durationMillis = 800),
                            label = "moduleProgress"
                        )

                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(AppShapeTokens.RadiusXs),
                            color = BadgeGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$completedModulesCount completed · ${totalModules - completedModulesCount} remaining",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Text(
                                text = "$passedQuizzesCount Quizzes Passed",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // ── 3. Module Completion Statistics ─────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "CURRICULUM TELEMETRY & ACADEMIC RECORDS",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    if (windowInfo.fourStatColumns >= 4) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = Dimens.spacingMedium, horizontal = Dimens.spacingSmall),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatCell(
                                label = "Modules Done",
                                value = "$completedModulesCount / $totalModules",
                                color = MaterialTheme.colorScheme.primary
                            )
                            StatDivider()
                            StatCell(
                                label = "Passed Exams",
                                value = "$passedQuizzesCount",
                                color = EmeraldGreen
                            )
                            StatDivider()
                            StatCell(
                                label = "Simulations",
                                value = "$scenariosCompleted",
                                color = BadgeGold
                            )
                            StatDivider()
                            StatCell(
                                label = "Items Correct",
                                value = "$totalQuestionsMastered",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(windowInfo.cardPadding),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    StatCell(
                                        label = "Modules Done",
                                        value = "$completedModulesCount / $totalModules",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                StatDivider()
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    StatCell(
                                        label = "Passed Exams",
                                        value = "$passedQuizzesCount",
                                        color = EmeraldGreen
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    StatCell(
                                        label = "Simulations",
                                        value = "$scenariosCompleted",
                                        color = BadgeGold
                                    )
                                }
                                StatDivider()
                                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    StatCell(
                                        label = "Items Correct",
                                        value = "$totalQuestionsMastered",
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── 4. Continue Learning Section ────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = if (allModulesFinished) "CURRICULUM STATUS" else "CONTINUE LEARNING",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard(
                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Surface(
                            shape = AppShapeTokens.RadiusXs,
                            color = if (allModulesFinished) EmeraldGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = if (allModulesFinished) "ALL MODULES MASTERED" else "NEXT INSTRUCTIONAL MODULE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = AppFontSize.micro
                                ),
                                color = if (allModulesFinished) EmeraldGreen else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (allModulesFinished) "Complete Standard Curriculum Finished!" else (nextModule?.title ?: "Traffic Rules & Road Safety"),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (allModulesFinished)
                                "You have successfully finished all curriculum modules. Revisit lessons anytime or challenge your driving hazard decision trials."
                            else
                                (nextModule?.description ?: "Study fundamental road regulations, right-of-way rules, and defensive driving principles."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        AppButton(
                            text = if (allModulesFinished) "Review Curriculum Modules" else if (completedModulesCount == 0) "Begin Learning" else "Continue Module",
                            onClick = onNavigateToModules,
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            containerColor = NavyPrimary
                        )
                    }
                }
            }
        }

        // ── 5. Available Assessments (Knowledge Levels 1–60, Easy, Medium, Hard)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ACADEMIC ASSESSMENTS & KNOWLEDGE EVALUATION",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                // Hero Comprehensive Knowledge Assessment Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Dimens.cardCornerRadius))
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Open Comprehensive Road Safety Assessment",
                            onClick = onNavigateToKnowledgeLevels
                        ),
                    shape = RoundedCornerShape(Dimens.cardCornerRadius),
                    color = NavyPrimary,
                    border = BorderStroke(1.5.dp, BadgeGold)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = BadgeGold.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, BadgeGold)
                            ) {
                                Text(
                                    text = "OFFICIAL COMPREHENSIVE ASSESSMENT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                                    color = BadgeGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "60 Questions & Choices",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Comprehensive Road Safety Assessment",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PureWhite
                        )
                        Text(
                            text = "60 official questions with multiple choices across traffic signs, right-of-way, Philippine traffic laws, and defensive driving.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Questions & Choices Bank",
                                style = MaterialTheme.typography.labelSmall,
                                color = BadgeGold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Standard Classifications (Easy, Medium, Hard)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssessmentLevelPill(
                        title = "Easy",
                        subtitle = "Basics · 10 Qs",
                        color = EmeraldGreen,
                        onClick = onNavigateToQuiz,
                        modifier = Modifier.weight(1f)
                    )
                    AssessmentLevelPill(
                        title = "Medium",
                        subtitle = "Rules · 10 Qs",
                        color = AmberYellow,
                        onClick = onNavigateToQuiz,
                        modifier = Modifier.weight(1f)
                    )
                    AssessmentLevelPill(
                        title = "Hard",
                        subtitle = "Laws · 10 Qs",
                        color = TrafficRed,
                        onClick = onNavigateToQuiz,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // ── 6. Driving Simulation Access ────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "DRIVER DECISION TRAINING",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard(
                    borderColor = EmeraldGreen.copy(alpha = 0.4f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = EmeraldGreen.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "HAZARD RECOGNITION TRIAL",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = EmeraldGreen,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(
                                text = "20 Situational Scenarios",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Visual Driving Simulation",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Realistic driver point-of-view simulations covering Philippine intersections, pedestrian crossings, night driving, heavy rain, blind spots, and emergency yielding.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        AppButton(
                            text = "Launch Driving Simulation",
                            onClick = onLaunchSimulation,
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Rounded.Psychology,
                            containerColor = EmeraldGreen
                        )
                    }
                }
            }
        }

        // ── 7. Road Sign Learning Section ───────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "ROAD SIGNS & PAVEMENT MARKINGS",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DPWH & LTO Standard Signs",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = Icons.Rounded.Traffic,
                                contentDescription = null,
                                tint = BadgeGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Master regulatory mandatory prohibitions, hazardous warning signs, informative guides, and expressway markings in accordance with Philippine standards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Category Chips (2×2 on compact phones, 4×1 on medium/expanded viewports)
                        ResponsiveFourItemGrid(
                            spacing = 8.dp,
                            first = { mod ->
                                SignCategoryChip("🛑 Regulatory", MaterialTheme.colorScheme.error.copy(alpha = 0.1f), MaterialTheme.colorScheme.error, mod)
                            },
                            second = { mod ->
                                SignCategoryChip("⚠️ Warning", AmberYellow.copy(alpha = 0.15f), AmberYellow, mod)
                            },
                            third = { mod ->
                                SignCategoryChip("ℹ️ Guide", InfoBlue.copy(alpha = 0.15f), InfoBlue, mod)
                            },
                            fourth = { mod ->
                                SignCategoryChip("🛣️ Highway", EmeraldGreen.copy(alpha = 0.15f), EmeraldGreen, mod)
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        AppOutlinedButton(
                            text = "Study Road Signs Catalog",
                            onClick = onNavigateToModules,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // ── 8. AI RoadSafe Coach ────────────────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "PERSONALIZED AI SAFETY ASSISTANT",
                    style = AppTypeScale.eyebrowLabel,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(Dimens.titleToDescriptionSpacing))

                DashboardCard(
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "AI RoadSafe Coach",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Instant legal clarity on Republic Acts, right-of-way, and safe driver habits.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AppButton(
                            text = "Consult AI Safety Coach",
                            onClick = onNavigateToAiCoach,
                            modifier = Modifier.fillMaxWidth(),
                            icon = Icons.Rounded.SmartToy,
                            containerColor = NavyPrimary
                        )
                    }
                }
            }
        }

        // ── 9. Recent Learning Activities ───────────────────────────────────
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RECENT LEARNING SESSIONS",
                        style = AppTypeScale.eyebrowLabel,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Full History",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.clickable(
                            role = Role.Button,
                            onClickLabel = "View learning history",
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
                                        text = "Complete a curriculum quiz or hazard simulation to track results here.",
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

        // Bottom padding
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingLarge))
        }
    }
}

// ─── Reusable Helper Components ─────────────────────────────────────────────

@Composable
private fun AssessmentLevelPill(
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(AppShapeTokens.RadiusSm)
            .clickable(
                role = Role.Button,
                onClickLabel = "Start $title Assessment",
                onClick = onClick
            ),
        shape = AppShapeTokens.RadiusSm,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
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

@Composable
private fun SignCategoryChip(
    label: String,
    containerColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = AppShapeTokens.RadiusSm,
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.caption, fontWeight = FontWeight.Bold),
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp)
        )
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
            style = AppTypeScale.statValue.copy(fontSize = AppFontSize.titleLarge),
            color = color
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
        shape = AppShapeTokens.RadiusSm,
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
                    text = "$relativeTime • ${attempt.timeSpentSeconds}s duration",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = AppShapeTokens.RadiusSm,
                color = resultColor.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, resultColor.copy(alpha = 0.35f))
            ) {
                Text(
                    text = if (attempt.passed) "Passed · ${attempt.scorePercent}%" else "Failed · ${attempt.scorePercent}%",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = AppFontSize.micro
                    ),
                    color = resultColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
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
