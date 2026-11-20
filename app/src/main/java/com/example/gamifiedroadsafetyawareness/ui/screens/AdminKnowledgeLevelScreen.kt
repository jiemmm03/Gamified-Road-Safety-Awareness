package com.example.gamifiedroadsafetyawareness.ui.screens

import android.widget.Toast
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gamifiedroadsafetyawareness.audit.ActionType
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.audit.AuditResult
import com.example.gamifiedroadsafetyawareness.audit.Module as AuditModule
import com.example.gamifiedroadsafetyawareness.audit.RiskLevel
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelDatabase
import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelManager
import com.example.gamifiedroadsafetyawareness.model.KnowledgeStage
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.model.db.KnowledgeLevelQuestionEntity
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppTextField
import com.example.gamifiedroadsafetyawareness.ui.components.ConfirmActionDialog
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.launch

/**
 * RoadSafe AI — Admin & Super Admin Knowledge Level Management Screen.
 * Allows administrators and super administrators to:
 * - Inspect, manage, and configure all 60 Knowledge Levels.
 * - View question sets for Levels 1–60.
 * - Add custom questions, edit existing questions, and delete questions.
 * - Preview questions in bilingual English and Tagalog with correct answer keys.
 * - Reset individual learner progression or execute municipal-wide progression resets.
 * - Full audit trail integration for security governance.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminKnowledgeLevelScreen(
    currentAdminUsername: String,
    currentUserRole: UserRole = UserRole.ADMIN,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val knowledgeManager = remember { KnowledgeLevelManager.getInstance(context) }
    val auditManager = remember { AuditManager(context) }
    val coroutineScope = rememberCoroutineScope()

    var selectedStage by remember { mutableStateOf<KnowledgeStage?>(null) }
    var selectedLevelNumber by remember { mutableIntStateOf(1) }
    var searchQuery by remember { mutableStateOf("") }

    // Dialog states
    var showAddQuestionDialog by remember { mutableStateOf(false) }
    var questionToEdit by remember { mutableStateOf<QuizQuestion?>(null) }
    var questionToDelete by remember { mutableStateOf<QuizQuestion?>(null) }
    var showResetUserDialog by remember { mutableStateOf(false) }
    var showMunicipalResetDialog by remember { mutableStateOf(false) }
    var resetTargetUsername by remember { mutableStateOf("") }

    // Custom questions loaded for the selected level
    var customQuestions by remember { mutableStateOf<List<KnowledgeLevelQuestionEntity>>(emptyList()) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedLevelNumber, reloadTrigger) {
        customQuestions = knowledgeManager.getCustomQuestionsForLevel(selectedLevelNumber)
    }

    val currentLevelDef = remember(selectedLevelNumber) {
        KnowledgeLevelDatabase.getLevel(selectedLevelNumber)
    }

    val staticQuestions = remember(selectedLevelNumber) {
        currentLevelDef.questions
    }

    // Merge static and custom questions for the selected level
    val allQuestionsForLevel = remember(staticQuestions, customQuestions, searchQuery) {
        val mappedCustom = customQuestions.map { entity ->
            val opts = entity.answerOptions.split("|||").filter { it.isNotBlank() }
            val optsFil = if (entity.answerOptionsFil.isNotBlank()) entity.answerOptionsFil.split("|||").filter { it.isNotBlank() } else emptyList()
            QuizQuestion(
                id = entity.questionId.hashCode(),
                question = entity.questionText,
                options = if (opts.isNotEmpty()) opts else listOf("Option A", "Option B", "Option C", "Option D"),
                correctAnswerIndex = entity.correctAnswerIndex,
                questionFil = entity.questionFil,
                optionsFil = optsFil,
                explanation = entity.explanation,
                explanationFil = entity.explanationFil,
                officialReference = entity.officialReference
            )
        }
        val combined = (staticQuestions + mappedCustom).distinctBy { it.id }
        if (searchQuery.isBlank()) {
            combined
        } else {
            combined.filter {
                it.question.contains(searchQuery, ignoreCase = true) ||
                it.questionFil.contains(searchQuery, ignoreCase = true) ||
                it.officialReference.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // ── Governance Controls Header Card ──────────────────────────────
            item {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GOVERNANCE CONTROLS",
                                style = AppTypeScale.eyebrowLabel,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Progression overrides & curriculum maintenance",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IconButton(
                                onClick = { showResetUserDialog = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = "Reset Learner",
                                    tint = AmberYellow
                                )
                            }
                            if (currentUserRole == UserRole.SUPER_ADMIN) {
                                IconButton(
                                    onClick = { showMunicipalResetDialog = true },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteSweep,
                                        contentDescription = "Municipal Reset",
                                        tint = TrafficRed
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── Stage Selector Filter ────────────────────────────────────────
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. Filter by Stage",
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
                                selected = selectedStage == null,
                                onClick = { selectedStage = null },
                                label = { Text("All Stages") }
                            )
                        }
                        items(KnowledgeStage.entries) { stage ->
                            FilterChip(
                                selected = selectedStage == stage,
                                onClick = {
                                    selectedStage = stage
                                    selectedLevelNumber = stage.levelRange.first
                                },
                                label = { Text("Stage ${stage.stageNumber}: ${stage.title}") }
                            )
                        }
                    }
                }
            }

            // ── Level Selector Dropdown / Chips (Levels 1 to 60) ─────────────
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "2. Select Level (1–60)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    val selectableRange = selectedStage?.levelRange ?: 1..60
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(selectableRange.toList()) { lvl ->
                            val isSelected = lvl == selectedLevelNumber
                            Surface(
                                onClick = { selectedLevelNumber = lvl },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(1.dp, if (isSelected) BadgeGold else Color.Transparent)
                            ) {
                                Text(
                                    text = "Lvl $lvl",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // ── Level Summary Overview Card ──────────────────────────────────
            item {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surface,
                    elevation = 2
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = NavyPrimary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "LEVEL $selectedLevelNumber • STAGE ${currentLevelDef.stage.stageNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = BadgeGold.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = "Passing: ${currentLevelDef.passingScorePercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = BadgeGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = currentLevelDef.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Filipino: ${currentLevelDef.titleFil}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))

                        Text(
                            text = "Objective: ${currentLevelDef.learningObjective}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Layunin: ${currentLevelDef.learningObjectiveFil}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Complexity: ${currentLevelDef.complexity}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Passing Mark: ${currentLevelDef.passingScorePercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${allQuestionsForLevel.size} Questions Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // ── Search & Filter ──────────────────────────────────────────────
            item {
                AppTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search Level $selectedLevelNumber Questions",
                    placeholder = "Search by question, translation, or statute...",
                    leadingIcon = Icons.Rounded.Search,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ── Questions Section Header ──────────────────────────────────────
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Questions for Level $selectedLevelNumber (${allQuestionsForLevel.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Strict Retrieval Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Question Items List ──────────────────────────────────────────
            if (allQuestionsForLevel.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No questions match your filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(allQuestionsForLevel, key = { it.id }) { question ->
                    val isCustom = customQuestions.any { it.questionId.hashCode() == question.id }
                    AdminQuestionItemCard(
                        question = question,
                        isCustom = isCustom,
                        onEdit = { questionToEdit = question },
                        onDelete = { questionToDelete = question }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(72.dp)) }
        }

        FloatingActionButton(
            onClick = { showAddQuestionDialog = true },
            containerColor = NavyPrimary,
            contentColor = PureWhite,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(imageVector = Icons.Rounded.Add, contentDescription = "Add Question")
        }
    }

    // ── Add Custom Question Dialog ───────────────────────────────────────────
    if (showAddQuestionDialog) {
        AddKnowledgeQuestionDialog(
            levelNumber = selectedLevelNumber,
            onDismiss = { showAddQuestionDialog = false },
            onSave = { entity ->
                coroutineScope.launch {
                    val success = knowledgeManager.saveCustomQuestion(entity)
                    if (success) {
                        Toast.makeText(context, "Question added to Level $selectedLevelNumber", Toast.LENGTH_SHORT).show()
                        auditManager.logAction(
                            userId = currentAdminUsername,
                            fullName = currentAdminUsername,
                            username = currentAdminUsername,
                            role = currentUserRole.name,
                            actionType = ActionType.RECORD_CREATED,
                            module = AuditModule.CONTENT_DATA,
                            description = "Admin added question '${entity.questionId}' to Knowledge Level $selectedLevelNumber",
                            result = AuditResult.SUCCESS,
                            riskLevel = RiskLevel.MEDIUM
                        )
                        reloadTrigger++
                        showAddQuestionDialog = false
                    } else {
                        Toast.makeText(context, "Failed to save question", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    // ── Delete Confirmation Dialog ───────────────────────────────────────────
    questionToDelete?.let { q ->
        ConfirmActionDialog(
            title = "Delete Question?",
            message = "Are you sure you want to delete this question from Level $selectedLevelNumber? This action will be audited.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = {
                val toDelete = q
                questionToDelete = null
                coroutineScope.launch {
                    val matchingCustom = customQuestions.find { it.questionId.hashCode() == toDelete.id }
                    if (matchingCustom != null) {
                        knowledgeManager.deleteCustomQuestion(matchingCustom.questionId)
                    }
                    auditManager.logAction(
                        userId = currentAdminUsername,
                        fullName = currentAdminUsername,
                        username = currentAdminUsername,
                        role = currentUserRole.name,
                        actionType = ActionType.RECORD_DELETED,
                        module = AuditModule.CONTENT_DATA,
                        description = "Admin removed question ID ${toDelete.id} from Knowledge Level $selectedLevelNumber",
                        result = AuditResult.SUCCESS,
                        riskLevel = RiskLevel.MEDIUM
                    )
                    Toast.makeText(context, "Question deleted", Toast.LENGTH_SHORT).show()
                    reloadTrigger++
                }
            },
            onDismiss = { questionToDelete = null }
        )
    }

    // ── Reset User Progression Dialog ────────────────────────────────────────
    if (showResetUserDialog) {
        Dialog(onDismissRequest = { showResetUserDialog = false }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Reset Learner Progression",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Reset all 60 Knowledge Levels for a specific learner to Level 1. Historical attempt logs will be preserved.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    AppTextField(
                        value = resetTargetUsername,
                        onValueChange = { resetTargetUsername = it },
                        label = "Learner Username",
                        placeholder = "e.g. driver_john",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppOutlinedButton(
                            text = "Cancel",
                            onClick = { showResetUserDialog = false },
                            modifier = Modifier.weight(1f)
                        )
                        AppButton(
                            text = "Reset Progress",
                            enabled = resetTargetUsername.isNotBlank(),
                            onClick = {
                                val target = resetTargetUsername.trim()
                                showResetUserDialog = false
                                coroutineScope.launch {
                                    val success = knowledgeManager.resetUserProgression(currentAdminUsername, target)
                                    if (success) {
                                        Toast.makeText(context, "Reset Knowledge Levels for @$target", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Failed to reset progression", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // ── Municipal Reset Dialog (Super Admin) ─────────────────────────────────
    if (showMunicipalResetDialog) {
        ConfirmActionDialog(
            title = "⚠️ MUNICIPAL-WIDE PROGRESSION RESET",
            message = "CRITICAL ACTION: This will reset all 60 Knowledge Level completions across the entire Municipality of Dagami. Historical quiz attempts remain in the audit log. Are you sure you wish to execute this wipe?",
            confirmLabel = "EXECUTE MUNICIPAL RESET",
            destructive = true,
            onConfirm = {
                showMunicipalResetDialog = false
                coroutineScope.launch {
                    val success = knowledgeManager.resetMunicipalProgression(currentAdminUsername)
                    if (success) {
                        Toast.makeText(context, "Municipal reset executed", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Municipal reset failed", Toast.LENGTH_LONG).show()
                    }
                }
            },
            onDismiss = { showMunicipalResetDialog = false }
        )
    }
}

@Composable
private fun AdminQuestionItemCard(
    question: QuizQuestion,
    isCustom: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        elevation = 2
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isCustom) BadgeGold.copy(alpha = 0.2f) else NavyPrimary.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = if (isCustom) "CUSTOM QUESTION" else "OFFICIAL SEED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isCustom) BadgeGold else NavyPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row {
                    IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete",
                            tint = TrafficRed,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Text(
                text = question.question,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (question.questionFil.isNotBlank()) {
                Text(
                    text = "🇵🇭 ${question.questionFil}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

            // Options list with correct marked in green
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                question.options.forEachIndexed { index, option ->
                    val isCorrect = index == question.correctAnswerIndex
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCorrect) EmeraldGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (question.explanation.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Rationale: ${question.explanation}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (question.officialReference.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Legal Basis: ${question.officialReference}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog to add a custom question to a specific Knowledge Level.
 */
@Composable
private fun AddKnowledgeQuestionDialog(
    levelNumber: Int,
    onDismiss: () -> Unit,
    onSave: (KnowledgeLevelQuestionEntity) -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    var questionFil by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctIndex by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var explanationFil by remember { mutableStateOf("") }
    var officialReference by remember { mutableStateOf("R.A. 4136 / LTO Standards") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Add Question to Level $levelNumber",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    AppTextField(
                        value = questionText,
                        onValueChange = { questionText = it },
                        label = "Question (English)*",
                        placeholder = "Enter question in English...",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AppTextField(
                        value = questionFil,
                        onValueChange = { questionFil = it },
                        label = "Question (Filipino / Tagalog)",
                        placeholder = "Ilagay ang tanong sa Filipino...",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AppTextField(
                        value = optionA,
                        onValueChange = { optionA = it },
                        label = "Option A*",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AppTextField(
                        value = optionB,
                        onValueChange = { optionB = it },
                        label = "Option B*",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AppTextField(
                        value = optionC,
                        onValueChange = { optionC = it },
                        label = "Option C*",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AppTextField(
                        value = optionD,
                        onValueChange = { optionD = it },
                        label = "Option D*",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text(
                        text = "Correct Answer Choice",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("A" to 0, "B" to 1, "C" to 2, "D" to 3).forEach { (label, idx) ->
                            val isSelected = correctIndex == idx
                            Surface(
                                onClick = { correctIndex = idx },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) EmeraldGreen else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                item {
                    AppTextField(
                        value = explanation,
                        onValueChange = { explanation = it },
                        label = "Answer Rationale / Explanation",
                        placeholder = "Why is this the correct answer?",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AppTextField(
                        value = officialReference,
                        onValueChange = { officialReference = it },
                        label = "Official Legal Reference",
                        placeholder = "e.g. R.A. 4136 Sec. 35",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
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
                            text = "Save Question",
                            enabled = questionText.isNotBlank() && optionA.isNotBlank() && optionB.isNotBlank() && optionC.isNotBlank() && optionD.isNotBlank(),
                            onClick = {
                                val entity = KnowledgeLevelQuestionEntity(
                                    questionId = "custom_lvl${levelNumber}_${System.currentTimeMillis()}",
                                    levelNumber = levelNumber,
                                    questionText = questionText.trim(),
                                    questionFil = questionFil.trim(),
                                    answerOptions = listOf(optionA, optionB, optionC, optionD).joinToString("|||") { it.trim() },
                                    answerOptionsFil = "",
                                    correctAnswer = listOf(optionA, optionB, optionC, optionD).getOrElse(correctIndex) { "" }.trim(),
                                    correctAnswerIndex = correctIndex,
                                    explanation = explanation.trim(),
                                    explanationFil = explanationFil.trim(),
                                    officialReference = officialReference.trim()
                                )
                                onSave(entity)
                            },
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }
        }
    }
}
