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
import com.example.gamifiedroadsafetyawareness.model.ModuleType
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
 * RoadSafe AI — Admin Question Bank & Assessment Management Screen.
 *
 * Direct questions & multiple-choice management matching the other criteria:
 * - Search, filter, inspect, and manage the official 60 questions and choices.
 * - Filter by standard difficulty (Easy, Medium, Hard).
 * - Full visibility of choices A, B, C, D, correct answer keys, and legal rationale.
 * - Add custom questions, edit existing questions, or remove obsolete items.
 * - Citizen progression resets and municipal-wide management with audit logging.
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

    var selectedDifficulty by remember { mutableStateOf<ModuleType?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    // Dialog states
    var showAddQuestionDialog by remember { mutableStateOf(false) }
    var questionToDelete by remember { mutableStateOf<Pair<Int, QuizQuestion>?>(null) }
    var showResetUserDialog by remember { mutableStateOf(false) }
    var showMunicipalResetDialog by remember { mutableStateOf(false) }
    var resetTargetUsername by remember { mutableStateOf("") }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    val base60Questions = remember { KnowledgeLevelDatabase.all60Questions }

    // Custom questions loaded from local Room DB
    var customQuestionsMap by remember { mutableStateOf<Map<Int, List<KnowledgeLevelQuestionEntity>>>(emptyMap()) }

    LaunchedEffect(reloadTrigger) {
        val map = mutableMapOf<Int, List<KnowledgeLevelQuestionEntity>>()
        for (i in 1..60) {
            val list = knowledgeManager.getCustomQuestionsForLevel(i)
            if (list.isNotEmpty()) map[i] = list
        }
        customQuestionsMap = map
    }

    // Build the complete list of questions with their question number and difficulty tier
    val allQuestionsWithMeta = remember(base60Questions, customQuestionsMap, searchQuery, selectedDifficulty) {
        val list = mutableListOf<Triple<Int, ModuleType, QuizQuestion>>()

        base60Questions.forEachIndexed { index, question ->
            val questionNumber = index + 1
            val tier = when {
                index < 20 -> ModuleType.EASY
                index < 40 -> ModuleType.MEDIUM
                else -> ModuleType.HARD
            }
            list.add(Triple(questionNumber, tier, question))

            // Add any custom questions associated with this number
            customQuestionsMap[questionNumber]?.forEach { entity ->
                val opts = entity.answerOptions.split("|||").filter { it.isNotBlank() }
                val optsFil = if (entity.answerOptionsFil.isNotBlank()) entity.answerOptionsFil.split("|||").filter { it.isNotBlank() } else emptyList()
                val customQ = QuizQuestion(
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
                list.add(Triple(questionNumber, tier, customQ))
            }
        }

        list.filter { (num, tier, q) ->
            val matchesTier = selectedDifficulty == null || tier == selectedDifficulty
            val matchesSearch = searchQuery.isBlank() ||
                q.question.contains(searchQuery, ignoreCase = true) ||
                q.questionFil.contains(searchQuery, ignoreCase = true) ||
                q.options.any { it.contains(searchQuery, ignoreCase = true) } ||
                q.explanation.contains(searchQuery, ignoreCase = true) ||
                q.officialReference.contains(searchQuery, ignoreCase = true) ||
                "question $num".contains(searchQuery, ignoreCase = true)

            matchesTier && matchesSearch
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
                            .padding(14.dp),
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
                                text = "Progression management & assessment maintenance",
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

            // ── Question Bank Overview Card ─────────────────────────────────
            item {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = NavyPrimary,
                    elevation = 4
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "QUESTION BANK MANAGEMENT",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BadgeGold,
                                letterSpacing = 0.8.sp
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PureWhite.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = "60 Items Seeded",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "Official Assessment Questions & Choices",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )

                        Text(
                            text = "Full inventory of 60 official questions with 4 choices each. Manage question text, answer keys, explanations, and statutory references.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PureWhite.copy(alpha = 0.85f),
                            lineHeight = 18.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Easy: 20 Items",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "Medium: 20 Items",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "Hard: 20 Items",
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.8f)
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
                            selected = selectedDifficulty == null,
                            onClick = { selectedDifficulty = null },
                            label = { Text("All (60)") },
                            leadingIcon = if (selectedDifficulty == null) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                        FilterChip(
                            selected = selectedDifficulty == ModuleType.EASY,
                            onClick = { selectedDifficulty = ModuleType.EASY },
                            label = { Text("🟢 Easy (20)") }
                        )
                        FilterChip(
                            selected = selectedDifficulty == ModuleType.MEDIUM,
                            onClick = { selectedDifficulty = ModuleType.MEDIUM },
                            label = { Text("🟡 Medium (20)") }
                        )
                        FilterChip(
                            selected = selectedDifficulty == ModuleType.HARD,
                            onClick = { selectedDifficulty = ModuleType.HARD },
                            label = { Text("🔴 Hard (20)") }
                        )
                    }
                }
            }

            // ── Search & Filter ──────────────────────────────────────────────
            item {
                AppTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = "Search Question Bank",
                    placeholder = "Search by question, choice, law, or rationale...",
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
                        text = "Questions & Choices (${allQuestionsWithMeta.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Official Answer Keys",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // ── Question Items List ──────────────────────────────────────────
            if (allQuestionsWithMeta.isEmpty()) {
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
                items(allQuestionsWithMeta, key = { "${it.first}_${it.third.id}" }) { (questionNumber, tier, question) ->
                    val isCustom = customQuestionsMap[questionNumber]?.any { it.questionId.hashCode() == question.id } == true
                    AdminQuestionItemCard(
                        questionNumber = questionNumber,
                        tier = tier,
                        question = question,
                        isCustom = isCustom,
                        onDelete = { questionToDelete = questionNumber to question }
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
            defaultTier = selectedDifficulty ?: ModuleType.EASY,
            onDismiss = { showAddQuestionDialog = false },
            onSave = { entity ->
                coroutineScope.launch {
                    val success = knowledgeManager.saveCustomQuestion(entity)
                    if (success) {
                        Toast.makeText(context, "Question added successfully", Toast.LENGTH_SHORT).show()
                        auditManager.logAction(
                            userId = currentAdminUsername,
                            fullName = currentAdminUsername,
                            username = currentAdminUsername,
                            role = currentUserRole.name,
                            actionType = ActionType.RECORD_CREATED,
                            module = AuditModule.CONTENT_DATA,
                            description = "Admin added custom question '${entity.questionId}' to Question Bank",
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
    questionToDelete?.let { (num, q) ->
        ConfirmActionDialog(
            title = "Delete Question?",
            message = "Are you sure you want to delete Question #$num? This action will be audited.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = {
                val toDelete = q
                questionToDelete = null
                coroutineScope.launch {
                    val matchingCustom = customQuestionsMap[num]?.find { it.questionId.hashCode() == toDelete.id }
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
                        description = "Admin removed question ID ${toDelete.id} from Question Bank",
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
                        text = "Reset Learner Assessment",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Reset the comprehensive assessment progress for a specific learner. Historical attempt logs will be preserved.",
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
                                        Toast.makeText(context, "Reset assessment progress for @$target", Toast.LENGTH_SHORT).show()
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
            message = "CRITICAL ACTION: This will reset all assessment completions across the entire Municipality of Dagami. Historical quiz attempts remain in the audit log. Are you sure you wish to execute this wipe?",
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
    questionNumber: Int,
    tier: ModuleType,
    question: QuizQuestion,
    isCustom: Boolean,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = NavyPrimary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "Question #$questionNumber",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = tierColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = tierLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = tierColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (isCustom) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = BadgeGold.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "CUSTOM",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = BadgeGold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                if (isCustom) {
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
            val optionLabels = listOf("A", "B", "C", "D")
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                question.options.forEachIndexed { index, option ->
                    val isCorrect = index == question.correctAnswerIndex
                    val label = optionLabels.getOrElse(index) { "${index + 1}" }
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
                            text = "$label) $option",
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
 * Dialog to add a custom question to the Question Bank.
 */
@Composable
private fun AddKnowledgeQuestionDialog(
    defaultTier: ModuleType,
    onDismiss: () -> Unit,
    onSave: (KnowledgeLevelQuestionEntity) -> Unit
) {
    var selectedTier by remember { mutableStateOf(defaultTier) }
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
                        text = "Add Question to Question Bank",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Text(
                        text = "Select Difficulty Tier",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            ModuleType.EASY to "🟢 Easy",
                            ModuleType.MEDIUM to "🟡 Medium",
                            ModuleType.HARD to "🔴 Hard"
                        ).forEach { (tier, label) ->
                            FilterChip(
                                selected = selectedTier == tier,
                                onClick = { selectedTier = tier },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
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
                                val targetLevel = when (selectedTier) {
                                    ModuleType.EASY -> 1
                                    ModuleType.MEDIUM -> 21
                                    ModuleType.HARD -> 41
                                    else -> 1
                                }
                                val entity = KnowledgeLevelQuestionEntity(
                                    questionId = "custom_q_${System.currentTimeMillis()}",
                                    levelNumber = targetLevel,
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
