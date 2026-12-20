package com.example.gamifiedroadsafetyawareness.ui.screens

import android.widget.Toast
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.audit.ActionType
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.audit.AuditResult
import com.example.gamifiedroadsafetyawareness.audit.Module as AuditModule
import com.example.gamifiedroadsafetyawareness.audit.RiskLevel
import com.example.gamifiedroadsafetyawareness.model.ModuleType
import com.example.gamifiedroadsafetyawareness.model.QuizData
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.model.lto.LtoQuizDatabase
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppTextField
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * RoadSafe AI — Complete Question Bank & Driver Assessment Management Screen.
 *
 * Full mobile parity with Web Admin Tabs 4 & 13:
 * - Search questions across English and Filipino text.
 * - Filter by Difficulty (Easy, Medium, Hard).
 * - Filter by Category (Traffic Signs, Right of Way, Rules, Republic Acts).
 * - Create new questions with bilingual options and legal rationale.
 * - Edit existing questions.
 * - Delete questions with confirmation dialog and tamper-evident audit logging.
 */
@Composable
fun AdminQuestionManagementScreen(
    currentAdminUsername: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val auditManager = remember { AuditManager(context) }

    // Unified questions state seeded with official LTO exam pools
    var allQuestions by remember {
        mutableStateOf(
            (LtoQuizDatabase.easyQuestions.map { it to ModuleType.EASY } +
             LtoQuizDatabase.mediumQuestions.map { it to ModuleType.MEDIUM } +
             LtoQuizDatabase.hardQuestions.map { it to ModuleType.HARD }).toMutableList()
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedDifficulty by remember { mutableStateOf<ModuleType?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    var questionToEdit by remember { mutableStateOf<Pair<QuizQuestion, ModuleType>?>(null) }
    var questionToDelete by remember { mutableStateOf<Pair<QuizQuestion, ModuleType>?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val categories = remember {
        listOf(
            "All Categories",
            "Regulatory Signs",
            "Warning Signs",
            "Right-of-Way",
            "Expressway & Speed",
            "Pavement Markings",
            "Republic Acts"
        )
    }

    val filteredQuestions = remember(allQuestions, searchQuery, selectedDifficulty, selectedCategory) {
        allQuestions.filter { (q, diff) ->
            val matchesDiff = selectedDifficulty == null || diff == selectedDifficulty
            val matchesQuery = searchQuery.isBlank() ||
                q.question.contains(searchQuery, ignoreCase = true) ||
                q.questionFil.contains(searchQuery, ignoreCase = true) ||
                q.explanation.contains(searchQuery, ignoreCase = true) ||
                q.options.any { it.contains(searchQuery, ignoreCase = true) }
            val matchesCat = selectedCategory == null || selectedCategory == "All Categories" ||
                q.officialReference.contains(selectedCategory!!, ignoreCase = true) ||
                q.imageDescription.contains(selectedCategory!!, ignoreCase = true)
            matchesDiff && matchesQuery && matchesCat
        }
    }

    val easyCount = remember(allQuestions) { allQuestions.count { it.second == ModuleType.EASY } }
    val mediumCount = remember(allQuestions) { allQuestions.count { it.second == ModuleType.MEDIUM } }
    val hardCount = remember(allQuestions) { allQuestions.count { it.second == ModuleType.HARD } }

    val windowInfo = LocalResponsiveWindow.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── 1. Top Bar & Action Header ──────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Question Bank",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${allQuestions.size} active licensing exam questions",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = { showCreateDialog = true },
                    shape = AppShapeTokens.Button,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add Question",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Add Question", fontSize = AppFontSize.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // ── 2. KPI Summary Strip (2×2 on compact phones, 4×1 on wide viewports) ──
        item {
            ResponsiveFourItemGrid(
                spacing = Dimens.spacingSmall,
                first = { mod ->
                    DifficultyKpiPill(
                        label = "Total Questions",
                        count = allQuestions.size,
                        color = MaterialTheme.colorScheme.primary,
                        isSelected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null },
                        modifier = mod
                    )
                },
                second = { mod ->
                    DifficultyKpiPill(
                        label = "Easy (🟢)",
                        count = easyCount,
                        color = EmeraldGreen,
                        isSelected = selectedDifficulty == ModuleType.EASY,
                        onClick = { selectedDifficulty = if (selectedDifficulty == ModuleType.EASY) null else ModuleType.EASY },
                        modifier = mod
                    )
                },
                third = { mod ->
                    DifficultyKpiPill(
                        label = "Medium (🟡)",
                        count = mediumCount,
                        color = AmberYellow,
                        isSelected = selectedDifficulty == ModuleType.MEDIUM,
                        onClick = { selectedDifficulty = if (selectedDifficulty == ModuleType.MEDIUM) null else ModuleType.MEDIUM },
                        modifier = mod
                    )
                },
                fourth = { mod ->
                    DifficultyKpiPill(
                        label = "Hard (🔴)",
                        count = hardCount,
                        color = TrafficRed,
                        isSelected = selectedDifficulty == ModuleType.HARD,
                        onClick = { selectedDifficulty = if (selectedDifficulty == ModuleType.HARD) null else ModuleType.HARD },
                        modifier = mod
                    )
                }
            )
        }

        // ── 3. Search Bar ───────────────────────────────────────────────────────
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search question prompt, rule, or explanation...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = AppShapeTokens.Button,
                singleLine = true
            )
        }

        // ── 4. Questions List ───────────────────────────────────────────────────
        if (filteredQuestions.isEmpty()) {
            item {
                AppCard(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No questions found matching criteria",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else {
            items(filteredQuestions, key = { "${it.second.name}_${it.first.id}" }) { (q, diff) ->
                QuestionAdminCard(
                    question = q,
                    difficulty = diff,
                    onEdit = { questionToEdit = q to diff },
                    onDelete = { questionToDelete = q to diff }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
    }

    // ── Create / Edit Question Dialog ───────────────────────────────────────────
    if (showCreateDialog || questionToEdit != null) {
        val editingPair = questionToEdit
        QuestionEditorDialog(
            initialQuestion = editingPair?.first,
            initialDifficulty = editingPair?.second ?: ModuleType.EASY,
            nextId = if (editingPair != null) editingPair.first.id else (allQuestions.maxOfOrNull { it.first.id } ?: 0) + 1,
            onDismiss = {
                showCreateDialog = false
                questionToEdit = null
            },
            onSave = { updatedQ, diff ->
                if (editingPair != null) {
                    val idx = allQuestions.indexOfFirst { it.first.id == updatedQ.id && it.second == editingPair.second }
                    if (idx >= 0) {
                        allQuestions[idx] = updatedQ to diff
                    }
                    auditManager.logAction(
                        userId = currentAdminUsername,
                        fullName = currentAdminUsername,
                        username = currentAdminUsername,
                        role = "ADMIN",
                        actionType = ActionType.RECORD_EDITED,
                        module = AuditModule.CONTENT_DATA,
                        description = "Edited question #${updatedQ.id} (${diff.name}): ${updatedQ.question.take(40)}...",
                        result = AuditResult.SUCCESS,
                        riskLevel = RiskLevel.MEDIUM
                    )
                    Toast.makeText(context, "Question #${updatedQ.id} updated successfully", Toast.LENGTH_SHORT).show()
                } else {
                    allQuestions.add(0, updatedQ to diff)
                    auditManager.logAction(
                        userId = currentAdminUsername,
                        fullName = currentAdminUsername,
                        username = currentAdminUsername,
                        role = "ADMIN",
                        actionType = ActionType.RECORD_CREATED,
                        module = AuditModule.CONTENT_DATA,
                        description = "Created new question #${updatedQ.id} (${diff.name}): ${updatedQ.question.take(40)}...",
                        result = AuditResult.SUCCESS,
                        riskLevel = RiskLevel.MEDIUM
                    )
                    Toast.makeText(context, "Question #${updatedQ.id} created successfully", Toast.LENGTH_SHORT).show()
                }
                showCreateDialog = false
                questionToEdit = null
            }
        )
    }

    // ── Delete Confirmation Dialog ──────────────────────────────────────────────
    if (questionToDelete != null) {
        val target = questionToDelete!!
        AlertDialog(
            onDismissRequest = { questionToDelete = null },
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = TrafficRed) },
            title = { Text("Delete Question #${target.first.id}?") },
            text = {
                Text("Are you sure you want to delete this question? This action will remove it from the ${target.second.name} exam pool and will be recorded in the security audit ledger.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        allQuestions.removeAll { it.first.id == target.first.id && it.second == target.second }
                        auditManager.logAction(
                            userId = currentAdminUsername,
                            fullName = currentAdminUsername,
                            username = currentAdminUsername,
                            role = "ADMIN",
                            actionType = ActionType.RECORD_DELETED,
                            module = AuditModule.CONTENT_DATA,
                            description = "Deleted question #${target.first.id} from ${target.second.name} pool.",
                            result = AuditResult.SUCCESS,
                            riskLevel = RiskLevel.HIGH
                        )
                        Toast.makeText(context, "Question deleted", Toast.LENGTH_SHORT).show()
                        questionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficRed)
                ) {
                    Text("Delete Permanently", color = PureWhite)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { questionToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DifficultyKpiPill(
    label: String,
    count: Int,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = AppShapeTokens.RadiusMd,
        color = if (isSelected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, if (isSelected) color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuestionAdminCard(
    question: QuizQuestion,
    difficulty: ModuleType,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val diffColor = when (difficulty) {
        ModuleType.EASY -> EmeraldGreen
        ModuleType.MEDIUM -> AmberYellow
        ModuleType.HARD -> TrafficRed
        ModuleType.KNOWLEDGE_LEVEL -> BadgeGold
    }

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Dimens.cardPadding)) {
            // Header Row: ID, Difficulty badge, and Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = NavyPrimary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "Q#${question.id}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = diffColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, diffColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = difficulty.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = diffColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (question.imageRes != null) {
                        Surface(
                            shape = AppShapeTokens.RadiusSm,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        ) {
                            Text(
                                text = "Sign Graphic",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TrafficRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Question Prompt (English & Filipino)
            Text(
                text = question.question,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (question.questionFil.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = question.questionFil,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                )
            }

            // Options list (expandable or compact preview)
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (expanded) "Hide 4 Choices & Answer Key" else "View 4 Choices & Legal Explanation",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    question.options.forEachIndexed { optIdx, optText ->
                        val isCorrect = optIdx == question.correctAnswerIndex
                        val optLetter = ('A' + optIdx).toString()
                        Surface(
                            shape = AppShapeTokens.RadiusSm,
                            color = if (isCorrect) EmeraldGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, if (isCorrect) EmeraldGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$optLetter. ",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCorrect) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Correct",
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (question.explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = AppShapeTokens.RadiusSm,
                            color = InfoBlue.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "Legal Basis & Explanation:",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InfoBlue
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = question.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionEditorDialog(
    initialQuestion: QuizQuestion?,
    initialDifficulty: ModuleType,
    nextId: Int,
    onDismiss: () -> Unit,
    onSave: (QuizQuestion, ModuleType) -> Unit
) {
    var promptEn by remember { mutableStateOf(initialQuestion?.question ?: "") }
    var promptFil by remember { mutableStateOf(initialQuestion?.questionFil ?: "") }
    var difficulty by remember { mutableStateOf(initialDifficulty) }
    var opt0 by remember { mutableStateOf(initialQuestion?.options?.getOrNull(0) ?: "") }
    var opt1 by remember { mutableStateOf(initialQuestion?.options?.getOrNull(1) ?: "") }
    var opt2 by remember { mutableStateOf(initialQuestion?.options?.getOrNull(2) ?: "") }
    var opt3 by remember { mutableStateOf(initialQuestion?.options?.getOrNull(3) ?: "") }
    var correctIdx by remember { mutableIntStateOf(initialQuestion?.correctAnswerIndex ?: 0) }
    var explanation by remember { mutableStateOf(initialQuestion?.explanation ?: "") }
    var safetyTip by remember { mutableStateOf(initialQuestion?.safetyTip ?: "") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppShapeTokens.RadiusLg,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Text(
                    text = if (initialQuestion != null) "Edit Question #${initialQuestion.id}" else "Create New Question #$nextId",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Difficulty Selector
                    item {
                        Text("Exam Difficulty Pool", style = MaterialTheme.typography.labelMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(ModuleType.EASY, ModuleType.MEDIUM, ModuleType.HARD).forEach { d ->
                                FilterChip(
                                    selected = difficulty == d,
                                    onClick = { difficulty = d },
                                    label = { Text(d.name) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Prompts
                    item {
                        OutlinedTextField(
                            value = promptEn,
                            onValueChange = { promptEn = it },
                            label = { Text("Question Prompt (English)*") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = promptFil,
                            onValueChange = { promptFil = it },
                            label = { Text("Question Prompt (Filipino / Tagalog)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Options A to D
                    item {
                        Text("Answer Choices (Mark Correct Answer)*", style = MaterialTheme.typography.labelMedium)
                    }
                    item {
                        ChoiceInputRow(letter = "A", text = opt0, onTextChange = { opt0 = it }, isCorrect = correctIdx == 0, onMarkCorrect = { correctIdx = 0 })
                    }
                    item {
                        ChoiceInputRow(letter = "B", text = opt1, onTextChange = { opt1 = it }, isCorrect = correctIdx == 1, onMarkCorrect = { correctIdx = 1 })
                    }
                    item {
                        ChoiceInputRow(letter = "C", text = opt2, onTextChange = { opt2 = it }, isCorrect = correctIdx == 2, onMarkCorrect = { correctIdx = 2 })
                    }
                    item {
                        ChoiceInputRow(letter = "D", text = opt3, onTextChange = { opt3 = it }, isCorrect = correctIdx == 3, onMarkCorrect = { correctIdx = 3 })
                    }

                    // Legal Explanation
                    item {
                        OutlinedTextField(
                            value = explanation,
                            onValueChange = { explanation = it },
                            label = { Text("Legal Explanation & Traffic Rule Basis") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = safetyTip,
                            onValueChange = { safetyTip = it },
                            label = { Text("Defensive Driving Tip") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (promptEn.isBlank() || opt0.isBlank() || opt1.isBlank()) return@Button
                            val updated = QuizQuestion(
                                id = initialQuestion?.id ?: nextId,
                                question = promptEn.trim(),
                                questionFil = promptFil.trim(),
                                options = listOf(opt0.trim(), opt1.trim(), opt2.trim().ifBlank { "None of the above" }, opt3.trim().ifBlank { "All of the above" }),
                                correctAnswerIndex = correctIdx,
                                explanation = explanation.trim(),
                                safetyTip = safetyTip.trim(),
                                officialReference = "R.A. 4136 / LTO Frontline Standards"
                            )
                            onSave(updated, difficulty)
                        },
                        modifier = Modifier.weight(1f),
                        enabled = promptEn.isNotBlank() && opt0.isNotBlank() && opt1.isNotBlank()
                    ) {
                        Text("Save Question")
                    }
                }
            }
        }
    }
}

@Composable
private fun ChoiceInputRow(
    letter: String,
    text: String,
    onTextChange: (String) -> Unit,
    isCorrect: Boolean,
    onMarkCorrect: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RadioButton(
            selected = isCorrect,
            onClick = onMarkCorrect,
            colors = RadioButtonDefaults.colors(selectedColor = EmeraldGreen)
        )
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            label = { Text("Choice $letter") },
            modifier = Modifier.weight(1f),
            singleLine = true
        )
    }
}
