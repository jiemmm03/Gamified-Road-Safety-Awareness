package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevel
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelDatabase
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelManager
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelStatus
import com.example.gamifiedroadsafetyawareness.model.KnowledgeStage
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * RoadSafe AI — Knowledge Level 1–60 Progressive Mastery Screen.
 * Displays all 60 individually selectable levels across 6 progressive stages.
 * Visualizes completed, available (unlocked), and locked states with real progression logic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeLevelScreen(
    username: String,
    onStartLevel: (levelNumber: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val knowledgeManager = remember { KnowledgeLevelManager.getInstance(context) }

    // Observe real-time level progress from Room SQLite + Firestore
    val levelStatuses by knowledgeManager.observeLevelStatuses(username)
        .collectAsState(initial = emptyList())

    val statusMap = remember(levelStatuses) {
        levelStatuses.associateBy { it.levelNumber }
    }

    var selectedStageFilter by remember { mutableStateOf<KnowledgeStage?>(null) }
    var previewLevelNumber by remember { mutableStateOf<Int?>(null) }
    var showAllQuestionsDialog by remember { mutableStateOf(false) }

    // Aggregate statistics
    val completedCount = remember(levelStatuses) { levelStatuses.count { it.isCompleted } }
    val totalXpEarned = remember(levelStatuses) { levelStatuses.sumOf { it.xpEarned } }
    val averageAccuracy = remember(levelStatuses) {
        val completed = levelStatuses.filter { it.isCompleted }
        if (completed.isNotEmpty()) completed.map { it.accuracyPercent }.average().toFloat() else 0f
    }
    val highestUnlockedLevel = remember(levelStatuses) {
        val lastUnlocked = levelStatuses.filter { it.isUnlocked }.maxOfOrNull { it.levelNumber } ?: 1
        lastUnlocked
    }

    // Filter levels based on selected stage
    val displayedLevels = remember(selectedStageFilter) {
        val range = selectedStageFilter?.levelRange ?: 1..60
        range.map { KnowledgeLevelDatabase.getLevel(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 100.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // ── Section 1: Progress Overview Card (Full Width) ────────────────
            item(span = { GridItemSpan(maxLineSpan) }) {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = NavyPrimary,
                    elevation = 4
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "MASTERY CURRICULUM",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeGold,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "Level Progress: $completedCount / 60",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PureWhite
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = BadgeGold.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, BadgeGold)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.School,
                                        contentDescription = null,
                                        tint = BadgeGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$completedCount / 60 Passed",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = BadgeGold
                                    )
                                }
                            }
                        }

                        // Progress Bar
                        val progressFraction = completedCount / 60f
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = BadgeGold,
                            trackColor = PureWhite.copy(alpha = 0.2f),
                        )

                        // 3 Key Stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            ProgressStatColumn(
                                label = "Curriculum",
                                value = "60 / 60 Open"
                            )
                            ProgressStatColumn(
                                label = "Accuracy",
                                value = if (averageAccuracy > 0) "${averageAccuracy.toInt()}%" else "—"
                            )
                            ProgressStatColumn(
                                label = "Remaining",
                                value = "${60 - completedCount} Lvls"
                            )
                        }

                        // Direct Inspection: Open All 60 Questions Master Bank
                        Surface(
                            onClick = { showAllQuestionsDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = BadgeGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Quiz,
                                    contentDescription = "Open All Questions",
                                    tint = BadgeGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Open & Preview All 60 Questions",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = BadgeGold
                                )
                            }
                        }
                    }
                }
            }

            // ── Section 2: Stage Filter Chips (Full Width) ───────────────────
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Filter by Learning Stage",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = selectedStageFilter == null,
                                onClick = { selectedStageFilter = null },
                                label = { Text("All (1–60)") },
                                leadingIcon = if (selectedStageFilter == null) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null
                            )
                        }
                        items(KnowledgeStage.entries) { stage ->
                            val isSelected = selectedStageFilter == stage
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedStageFilter = stage },
                                label = {
                                    Text("Stage ${stage.stageNumber} (${stage.levelRange.first}–${stage.levelRange.last})")
                                },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null
                            )
                        }
                    }
                }
            }

            // ── Section 3: Stage Header & Info (Full Width) ──────────────────
            item(span = { GridItemSpan(maxLineSpan) }) {
                val currentStage = selectedStageFilter
                if (currentStage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Stage ${currentStage.stageNumber}: ${currentStage.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = currentStage.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ── Section 4: 60-Level Grid Items ───────────────────────────────
            items(displayedLevels, key = { it.levelNumber }) { level ->
                val status = statusMap[level.levelNumber]
                val isCompleted = status?.isCompleted == true
                val isUnlocked = true // All 60 Knowledge Levels open and accessible

                KnowledgeLevelGridCard(
                    level = level,
                    status = status,
                    isCompleted = isCompleted,
                    isUnlocked = isUnlocked,
                    onClick = { previewLevelNumber = level.levelNumber }
                )
            }
        }
    }

    // Level Preview Dialog
    previewLevelNumber?.let { lvlNum ->
        val levelDef = KnowledgeLevelDatabase.getLevel(lvlNum)
        val status = statusMap[lvlNum]
        val isCompleted = status?.isCompleted == true
        val isUnlocked = true // All 60 Knowledge Levels open and accessible

        KnowledgeLevelPreviewDialog(
            level = levelDef,
            status = status,
            isCompleted = isCompleted,
            isUnlocked = isUnlocked,
            onDismiss = { previewLevelNumber = null },
            onStart = {
                previewLevelNumber = null
                onStartLevel(lvlNum)
            }
        )
    }

    if (showAllQuestionsDialog) {
        AllQuestionsInspectionDialog(
            onDismiss = { showAllQuestionsDialog = false },
            onSelectLevel = { lvlNum ->
                showAllQuestionsDialog = false
                previewLevelNumber = lvlNum
            }
        )
    }
}

@Composable
private fun ProgressStatColumn(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite.copy(alpha = 0.75f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = PureWhite
        )
    }
}

/**
 * Individual level card in the 60-level grid.
 */
@Composable
private fun KnowledgeLevelGridCard(
    level: KnowledgeLevel,
    status: KnowledgeLevelStatus?,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        isCompleted -> EmeraldGreen
        isUnlocked -> BadgeGold
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    }

    val containerColor = when {
        isCompleted -> EmeraldGreen.copy(alpha = 0.08f)
        isUnlocked -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (isUnlocked || isCompleted) 1.5.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
            .fillMaxWidth()
            .height(115.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top row: Level tag + Status indicator icon
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LVL",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 10.sp
                    )

                    when {
                        isCompleted -> {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Completed",
                                tint = EmeraldGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        isUnlocked -> {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Ready",
                                tint = BadgeGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Locked",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Middle: Big Level Number
                Text(
                    text = "${level.levelNumber}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isUnlocked || isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center
                )

                // Bottom: Score or Status Badge
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = when {
                        isCompleted -> EmeraldGreen.copy(alpha = 0.15f)
                        isUnlocked -> BadgeGold.copy(alpha = 0.15f)
                        else -> Color.Transparent
                    }
                ) {
                    Text(
                        text = when {
                            isCompleted -> "${status?.bestScore ?: 0}/${status?.totalQuestions ?: level.questions.size}"
                            isUnlocked -> "READY"
                            else -> "LOCKED"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = when {
                            isCompleted -> EmeraldGreen
                            isUnlocked -> BadgeGold
                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        },
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Preview dialog before launching a Knowledge Level trial.
 */
@Composable
private fun KnowledgeLevelPreviewDialog(
    level: KnowledgeLevel,
    status: KnowledgeLevelStatus?,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    onDismiss: () -> Unit,
    onStart: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header: Stage Tag & Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NavyPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "STAGE ${level.stage.stageNumber} • LEVEL ${level.levelNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Level Title
                Column {
                    Text(
                        text = level.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = level.titleFil,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Learning Objective
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "LEARNING OBJECTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Text(
                        text = level.learningObjective,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 20.sp
                    )
                    Text(
                        text = "Layunin: ${level.learningObjectiveFil}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 18.sp
                    )
                }

                // Meta Specs Grid (Questions, Passing Score, XP Reward)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MetaSpecBadge(
                        title = "Questions",
                        value = "${level.questions.size} Items",
                        modifier = Modifier.weight(1f)
                    )
                    MetaSpecBadge(
                        title = "Pass Mark",
                        value = "${level.passingScorePercent}%",
                        modifier = Modifier.weight(1f)
                    )
                    MetaSpecBadge(
                        title = "Stage",
                        value = "Stage ${level.stage}",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Historical Progress (if attempted)
                if (status != null && status.attemptsCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Your Record",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Best: ${status.bestScore} / ${status.totalQuestions} • ${status.attemptsCount} attempts",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isCompleted) EmeraldGreen else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (isCompleted) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = EmeraldGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "PASSED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreen,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Open & Preview All Questions
                var showQuestionsList by remember { mutableStateOf(true) }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showQuestionsList = !showQuestionsList },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Quiz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (showQuestionsList) "Hide Questions (${level.questions.size})" else "Open & Preview All Questions (${level.questions.size})",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            imageVector = if (showQuestionsList) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (showQuestionsList) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 260.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        level.questions.forEachIndexed { index, q ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "Q${index + 1}: ${q.question}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (q.questionFil.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = q.questionFil,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    q.options.forEachIndexed { optIdx, opt ->
                                        val isCorrect = optIdx == q.correctAnswerIndex
                                        val letter = ('A' + optIdx).toString()
                                        Text(
                                            text = "$letter) $opt ${if (isCorrect) "✓ (Correct)" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    if (q.explanation.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Explanation: ${q.explanation}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppOutlinedButton(
                        text = "Cancel",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        text = if (isCompleted) "Retake Level" else "Start Level",
                        onClick = onStart,
                        enabled = isUnlocked,
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaSpecBadge(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/**
 * Inspection modal for the full 60-question curriculum.
 * Displays all questions across Easy, Medium, and Hard modules.
 */
@Composable
private fun AllQuestionsInspectionDialog(
    onDismiss: () -> Unit,
    onSelectLevel: (Int) -> Unit
) {
    val allQuestions = remember { KnowledgeLevelDatabase.all60Questions }
    var selectedFilter by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredQuestions = remember(selectedFilter, searchQuery) {
        allQuestions.mapIndexed { index, q ->
            val levelNumber = index + 1
            Triple(levelNumber, KnowledgeLevelDatabase.getLevel(levelNumber), q)
        }.filter { (lvl, levelDef, q) ->
            val matchesFilter = when (selectedFilter) {
                1 -> lvl in 1..20
                2 -> lvl in 21..40
                3 -> lvl in 41..60
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                q.question.contains(searchQuery, ignoreCase = true) ||
                q.questionFil.contains(searchQuery, ignoreCase = true) ||
                levelDef.title.contains(searchQuery, ignoreCase = true) ||
                q.explanation.contains(searchQuery, ignoreCase = true) ||
                q.officialReference.contains(searchQuery, ignoreCase = true)

            matchesFilter && matchesSearch
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Official 60-Item Master Bank",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Easy, Medium & Hard Modules (${filteredQuestions.size} shown)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Filter Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("All (60)", "Easy (1-20)", "Medium (21-40)", "Hard (41-60)").forEachIndexed { index, label ->
                        FilterChip(
                            selected = selectedFilter == index,
                            onClick = { selectedFilter = index },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search question, sign, or rule...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = if (searchQuery.isNotBlank()) {
                        {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // List of Questions
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredQuestions) { (lvl, levelDef, q) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = NavyPrimary.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = "LEVEL $lvl • ${q.officialReference.ifBlank { "R.A. 4136 / LTO" }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }

                                    TextButton(
                                        onClick = { onSelectLevel(lvl) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Open Level", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = levelDef.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = q.question,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 20.sp
                                )
                                if (q.questionFil.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = q.questionFil,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (q.imageRes != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(110.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Image(
                                                painter = painterResource(id = q.imageRes),
                                                contentDescription = q.imageDescription.ifBlank { "Road sign" },
                                                modifier = Modifier.padding(6.dp).fillMaxHeight(),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    q.options.forEachIndexed { optIdx, optText ->
                                        val isCorrect = optIdx == q.correctAnswerIndex
                                        val optLetter = ('A' + optIdx).toString()
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isCorrect) EmeraldGreen.copy(alpha = 0.12f) else Color.Transparent,
                                            border = if (isCorrect) BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.5f)) else null,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "$optLetter. $optText",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (isCorrect) {
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Correct",
                                                        tint = EmeraldGreen,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (q.explanation.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Why: ${q.explanation}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.primary,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Close button
                AppOutlinedButton(
                    text = "Close Master Bank",
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
