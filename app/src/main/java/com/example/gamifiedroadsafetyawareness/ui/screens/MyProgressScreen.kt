package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.MockData
import com.example.gamifiedroadsafetyawareness.model.XpManager
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import com.example.gamifiedroadsafetyawareness.ui.components.AnimatedProgressRing
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * RoadSafe AI — Educational Learning Progress & Assessment Records.
 * Municipality of Dagami, Leyte.
 *
 * Professional academic tracking interface replacing gaming mechanics:
 * 1. Curriculum Completion Progress
 * 2. Knowledge Levels (1–60) Progression
 * 3. Assessment & Exam Analytics
 * 4. Driving Simulation Decision Performance
 * 5. Academic Records & Answer Review Access
 */
@Composable
fun MyProgressScreen(
    username: String,
    xpManager: XpManager? = null,
    onNavigateToXpHistory: () -> Unit = {},
    onNavigateToLearningHistory: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var progress by remember { mutableStateOf<UserProgressEntity?>(null) }
    var attempts by remember { mutableStateOf<List<QuizAttemptEntity>>(emptyList()) }

    LaunchedEffect(username, xpManager) {
        val manager = xpManager ?: return@LaunchedEffect
        if (username.isNotBlank()) {
            progress = manager.getProgress(username)
            attempts = manager.getAttemptsForUser(username)
        }
    }

    val completedModules = progress?.completedModuleIds?.split(",")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
    val totalModules = MockData.learningModules.size
    val moduleCompletionPercent = if (totalModules > 0) (completedModules.size.toFloat() / totalModules * 100).toInt() else 0

    val quizzesTaken = attempts.size
    val quizzesPassed = attempts.count { it.passed }
    val passRatePercent = if (quizzesTaken > 0) (quizzesPassed.toFloat() / quizzesTaken * 100).toInt() else 0
    val averageScorePercent = if (quizzesTaken > 0) (attempts.sumOf { it.scorePercent } / quizzesTaken) else 0
    val perfectQuizzes = attempts.count { it.scorePercent == 100 }

    val scenariosCompleted = progress?.scenariosCompleted ?: 0
    val totalQuestionsAnswered = progress?.completedQuestionsCount ?: 0

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Column {
                Text(
                    text = "RoadSafe AI • Municipality of Dagami, Leyte",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = BadgeGold,
                        letterSpacing = 0.5.sp
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Learning Progress & Academic Records",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Official record of curriculum completion, assessment results, and driver decision accuracy.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // ── 1. Overall Curriculum Mastery Card ──────────────────────────────
        item {
            AppCard(modifier = Modifier.fillMaxWidth(), elevation = 4) {
                Box(
                    modifier = Modifier.background(
                        Brush.linearGradient(
                            colors = listOf(
                                NavyPrimary.copy(alpha = 0.06f),
                                Color.Transparent
                            )
                        )
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AnimatedProgressRing(
                            progress = moduleCompletionPercent / 100f,
                            size = 100.dp,
                            strokeWidth = 8.dp,
                            ringColor = BadgeGold
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$moduleCompletionPercent%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Mastery",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "${completedModules.size} of $totalModules Modules Completed",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = if (moduleCompletionPercent >= 100)
                                "All curriculum modules completed. Official certification requirements satisfied."
                            else
                                "${totalModules - completedModules.size} standard training modules remaining to complete certification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        LinearProgressIndicator(
                            progress = { (moduleCompletionPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = BadgeGold,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // ── 2. Knowledge Levels (1–60) Progression Summary ─────────────────
        item {
            Text(
                text = "KNOWLEDGE LEVEL (1–60) STAGES",
                style = AppTypeScale.eyebrowLabel,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    StageProgressRow(stage = "Stage 1: Levels 1–10", title = "Basic Road Safety Knowledge", color = EmeraldGreen)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    StageProgressRow(stage = "Stage 2: Levels 11–20", title = "Philippine Road Signs & Signals", color = InfoBlue)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    StageProgressRow(stage = "Stage 3: Levels 21–30", title = "Traffic Laws & Road Regulations", color = BadgeGold)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    StageProgressRow(stage = "Stage 4: Levels 31–40", title = "Applied Driving & Defensive Driving", color = AmberYellow)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    StageProgressRow(stage = "Stage 5: Levels 41–50", title = "Hazard Recognition & Risk Assessment", color = MaterialTheme.colorScheme.secondary)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    StageProgressRow(stage = "Stage 6: Levels 51–60", title = "Advanced Critical Thinking & Decision-Making", color = NavyPrimary)
                }
            }
        }

        // ── 3. Assessment & Exam Analytics ──────────────────────────────────
        item {
            Text(
                text = "ASSESSMENT PERFORMANCE ANALYTICS",
                style = AppTypeScale.eyebrowLabel,
                color = MaterialTheme.colorScheme.primary
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProgressMetricCard("Total Quizzes", "$quizzesTaken Taken", Icons.Rounded.Quiz, MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                ProgressMetricCard("Pass Rate", "$passRatePercent%", Icons.Rounded.CheckCircle, EmeraldGreen, Modifier.weight(1f))
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProgressMetricCard("Average Score", "$averageScorePercent%", Icons.Rounded.Analytics, BadgeGold, Modifier.weight(1f))
                ProgressMetricCard("Perfect Scores", "$perfectQuizzes", Icons.Rounded.Star, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            }
        }

        // ── 4. Driving Simulation Decision Performance ──────────────────────
        item {
            Text(
                text = "DRIVING SIMULATION PERFORMANCE",
                style = AppTypeScale.eyebrowLabel,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hazard Decision Trials",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$scenariosCompleted of 20 scenarios resolved",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = EmeraldGreen.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (scenariosCompleted >= 20) "Trial Completed" else "In Progress",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = EmeraldGreen,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { (scenariosCompleted / 20f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = EmeraldGreen,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Scenarios evaluate defensive driving, yielding to emergency vehicles, braking on wet asphalt, pedestrian right-of-way, and night navigation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ── 5. Action Buttons ───────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(8.dp))
            AppButton(
                text = "View Full Learning History & Answers",
                onClick = onNavigateToLearningHistory,
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            AppOutlinedButton(
                text = "Back to Home",
                onClick = onBackClick,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun StageProgressRow(
    stage: String,
    title: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stage,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = color)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = color.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun ProgressMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
