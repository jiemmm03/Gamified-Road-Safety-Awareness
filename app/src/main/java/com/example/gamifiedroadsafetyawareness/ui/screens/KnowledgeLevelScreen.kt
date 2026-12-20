package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.animation.AnimatedVisibility
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelDatabase
import com.example.gamifiedroadsafetyawareness.model.ModuleType
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * RoadSafe AI — Comprehensive Road Safety Assessment & Question Bank.
 *
 * Direct question & multiple-choice experience matching the standard criteria
 * (Easy Quiz, Medium Quiz, Hard Quiz, and Simulation):
 * - Complete 60-question licensing assessment with 4 multiple choices each.
 * - Categorized by standard difficulty (Easy, Medium, Hard).
 * - Instant search across questions, choices, topics, and legal references.
 * - Take the full 60-question assessment or practice individual questions.
 * - Bilingual English and Filipino support with official LTO citations.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KnowledgeLevelScreen(
    username: String,
    onStartLevel: (levelNumber: Int) -> Unit,
    onStartComprehensive: () -> Unit = { onStartLevel(-1) },
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allQuestions = remember { KnowledgeLevelDatabase.all60Questions }

    // Filter by Difficulty matching other criteria (All, Easy, Medium, Hard)
    var selectedDifficultyFilter by remember { mutableStateOf<ModuleType?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showFilipinoGlobal by remember { mutableStateOf(false) }

    // Associate questions with their difficulty tier
    val questionsWithTier = remember(allQuestions) {
        allQuestions.mapIndexed { index, question ->
            val tier = when {
                index < 20 -> ModuleType.EASY
                index < 40 -> ModuleType.MEDIUM
                else -> ModuleType.HARD
            }
            val questionNumber = index + 1
            Triple(questionNumber, tier, question)
        }
    }

    // Filter questions based on difficulty and search query
    val filteredQuestions = remember(questionsWithTier, selectedDifficultyFilter, searchQuery) {
        questionsWithTier.filter { (number, tier, question) ->
            val matchesFilter = selectedDifficultyFilter == null || tier == selectedDifficultyFilter
            val matchesSearch = searchQuery.isBlank() ||
                question.question.contains(searchQuery, ignoreCase = true) ||
                question.questionFil.contains(searchQuery, ignoreCase = true) ||
                question.options.any { it.contains(searchQuery, ignoreCase = true) } ||
                question.optionsFil.any { it.contains(searchQuery, ignoreCase = true) } ||
                question.explanation.contains(searchQuery, ignoreCase = true) ||
                question.officialReference.contains(searchQuery, ignoreCase = true) ||
                question.safetyTip.contains(searchQuery, ignoreCase = true) ||
                "question $number".contains(searchQuery, ignoreCase = true)

            matchesFilter && matchesSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Comprehensive Assessment",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "60 Questions & Multiple Choices",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    // Bilingual toggle button
                    Surface(
                        onClick = { showFilipinoGlobal = !showFilipinoGlobal },
                        shape = AppShapeTokens.RadiusSm,
                        color = if (showFilipinoGlobal) BadgeGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, if (showFilipinoGlobal) BadgeGold else Color.Transparent),
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = "Language",
                                tint = if (showFilipinoGlobal) BadgeGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (showFilipinoGlobal) "Filipino" else "English",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (showFilipinoGlobal) BadgeGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        val windowInfo = LocalResponsiveWindow.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = windowInfo.horizontalPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // ── Hero Action Card: 60-Question Assessment ────────────────────
            item {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = NavyPrimary,
                    elevation = 4
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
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
                                    text = "OFFICIAL QUESTION BANK",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    letterSpacing = 0.8.sp
                                )
                            }

                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = PureWhite.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "60 Questions • 4 Choices",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "60-Item Comprehensive Assessment",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = PureWhite
                        )

                        Text(
                            text = "Complete set of verified Philippine road safety and LTO licensing questions with multiple choices. Test your mastery across all fundamentals, traffic laws, and defensive driving.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.85f),
                            lineHeight = 20.sp
                        )

                        // 3 Key Stats
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Total Items",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "60 Questions",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                            Column {
                                Text(
                                    text = "Format",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "4 Choices Each",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeGold
                                )
                            }
                            Column {
                                Text(
                                    text = "Standard",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Official LTO",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                        }

                        // Primary Action Button
                        Button(
                            onClick = onStartComprehensive,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = Dimens.buttonHeight),
                            colors = ButtonDefaults.buttonColors(containerColor = BadgeGold),
                            shape = AppShapeTokens.RadiusMd
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = NavyPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "START 60-QUESTION QUIZ",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary,
                                maxLines = 1,
                                softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // ── Difficulty Filter Chips (Matching Other Criteria) ───────────
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Filter by Difficulty",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = selectedDifficultyFilter == null,
                            onClick = { selectedDifficultyFilter = null },
                            label = { Text("All (60)") },
                            leadingIcon = if (selectedDifficultyFilter == null) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                        FilterChip(
                            selected = selectedDifficultyFilter == ModuleType.EASY,
                            onClick = { selectedDifficultyFilter = ModuleType.EASY },
                            label = { Text("🟢 Easy (20)") }
                        )
                        FilterChip(
                            selected = selectedDifficultyFilter == ModuleType.MEDIUM,
                            onClick = { selectedDifficultyFilter = ModuleType.MEDIUM },
                            label = { Text("🟡 Medium (20)") }
                        )
                        FilterChip(
                            selected = selectedDifficultyFilter == ModuleType.HARD,
                            onClick = { selectedDifficultyFilter = ModuleType.HARD },
                            label = { Text("🔴 Hard (20)") }
                        )
                    }
                }
            }

            // ── Search Field ────────────────────────────────────────────────
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search question, choice, sign, or law...", fontSize = AppFontSize.bodySmall) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Search", modifier = Modifier.size(18.dp))
                    },
                        trailingIcon = if (searchQuery.isNotBlank()) {
                            {
                                IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(40.dp)) {
                                    Icon(Icons.Rounded.Clear, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                                }
                            }
                        } else null,
                    singleLine = true,
                    shape = AppShapeTokens.RadiusMd,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ── Results Summary ─────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Questions & Choices (${filteredQuestions.size} shown)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tap question to practice",
                        style = MaterialTheme.typography.labelSmall,
                        color = BadgeGold
                    )
                }
            }

            // ── Direct Questions and Choices List ───────────────────────────
            items(filteredQuestions, key = { it.third.id }) { (questionNumber, tier, question) ->
                QuestionChoiceCard(
                    questionNumber = questionNumber,
                    tier = tier,
                    question = question,
                    showFilipino = showFilipinoGlobal,
                    onPracticeQuestion = { onStartLevel(questionNumber) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

/**
 * Clean card displaying a single question with its 4 multiple choices.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionChoiceCard(
    questionNumber: Int,
    tier: ModuleType,
    question: QuizQuestion,
    showFilipino: Boolean,
    onPracticeQuestion: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val tierLabel = when (tier) {
        ModuleType.EASY -> "🟢 Easy"
        ModuleType.MEDIUM -> "🟡 Medium"
        ModuleType.HARD -> "🔴 Hard"
        else -> "Question"
    }

    val tierColor = when (tier) {
        ModuleType.EASY -> EmeraldGreen
        ModuleType.MEDIUM -> AmberYellow
        ModuleType.HARD -> TrafficRed
        else -> MaterialTheme.colorScheme.primary
    }

    val displayQuestion = if (showFilipino && question.questionFil.isNotBlank()) question.questionFil else question.question
    val displayOptions = if (showFilipino && question.optionsFil.isNotEmpty()) question.optionsFil else question.options

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        elevation = 2
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Question number + Tier badge + Topic tag (wraps cleanly on 320dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = NavyPrimary.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "Question $questionNumber",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = tierColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, tierColor.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = tierLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = tierColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }

                val topicLabel = when (tier) {
                    ModuleType.EASY -> "Road Basics & Signs"
                    ModuleType.MEDIUM -> "Traffic Rules & Markings"
                    ModuleType.HARD -> "Defensive Driving & Hazards"
                    else -> "Road Safety"
                }

                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                ) {
                    Text(
                        text = topicLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Question Text
            Text(
                text = displayQuestion,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 22.sp
            )

            // Multiple Choices List (Options A, B, C, D)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Choices:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                val optionLabels = listOf("A", "B", "C", "D")
                displayOptions.forEachIndexed { optIndex, optText ->
                    val isCorrect = optIndex == question.correctAnswerIndex
                    val optionLabel = optionLabels.getOrElse(optIndex) { "${optIndex + 1}" }

                    Surface(
                        shape = AppShapeTokens.RadiusMd,
                        color = if (isCorrect) EmeraldGreen.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            if (isCorrect) EmeraldGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = optionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = AppFontSize.caption
                                )
                            }

                            Text(
                                text = optText,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                color = if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                lineHeight = 18.sp
                            )

                            if (isCorrect) {
                                Surface(
                                    shape = AppShapeTokens.RadiusSm,
                                    color = EmeraldGreen.copy(alpha = 0.2f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Correct",
                                            tint = EmeraldGreen,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Correct",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EmeraldGreen,
                                            fontSize = AppFontSize.micro
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Legal Reference & Explanation (Collapsible)
            Surface(
                onClick = { expanded = !expanded },
                shape = AppShapeTokens.RadiusSm,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = NavyPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = question.officialReference.ifBlank { "LTO Highway Safety Standard" },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Toggle Explanation",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Legal Basis & Explanation:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Bottom Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onPracticeQuestion,
                    shape = AppShapeTokens.RadiusMd,
                    border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Practice Question",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }
        }
    }
}
