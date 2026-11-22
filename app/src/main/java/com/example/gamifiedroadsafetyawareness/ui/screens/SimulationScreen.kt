package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.*
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.components.ConfirmActionDialog
import com.example.gamifiedroadsafetyawareness.ui.components.LanguageSwitchPill
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.security.SecureRandom
import java.util.Locale
import kotlin.random.Random

@Composable
fun SimulationScreen(
    username: String = "",
    xpManager: XpManager? = null,
    onBackClick: () -> Unit,
    onSubmitDecision: ((DecisionOption) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val appConfig by com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager.getInstance().appConfigFlow.collectAsState()
    var sessionSeed by rememberSaveable { mutableLongStateOf(kotlin.random.Random.nextLong().let { if (it == 0L) 1L else it }) }
    var attemptRandomizeQuestions by rememberSaveable { mutableStateOf(true) }
    var attemptRandomizeChoices by rememberSaveable { mutableStateOf(true) }
    var isSessionStarted by rememberSaveable { mutableStateOf(true) }

    val shouldRandomizeQuestions = true
    val shouldRandomizeChoices = true
    val randomizedAttempt = remember(sessionSeed, shouldRandomizeQuestions, shouldRandomizeChoices) {
        QuizRandomizationEngine.generateAttempt(
            questions = ChatScenarios.all,
            questionId = SimulationScenario::id,
            answerIds = { scenario -> scenario.options.map { it.id } },
            correctAnswerId = { scenario -> scenario.options.single { it.isCorrect }.id },
            randomizeQuestions = shouldRandomizeQuestions,
            randomizeAnswers = shouldRandomizeChoices,
            random = Random(sessionSeed)
        )
    }
    val scenariosById = remember { ChatScenarios.all.associateBy { it.id } }
    val scenarios = remember(randomizedAttempt, scenariosById) {
        randomizedAttempt.mapNotNull { scenariosById[it.questionId] }
    }
    val totalScenarios = scenarios.size
    val scenarioOptionOrders = remember(randomizedAttempt) {
        randomizedAttempt.associate { it.questionId to it.answerOrder }
    }

    // Language selection state (exclusive to Assessment/Simulation session)
    var sessionLanguage by remember { mutableStateOf<String?>(appConfig.defaultQuizLanguage ?: "en") }
    var currentScenarioIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<DecisionOption?>(null) }
    var isDecisionSubmitted by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var isSimulationFinished by remember { mutableStateOf(false) }

    // Gamification state across all 20 scenarios
    var correctCount by remember { mutableIntStateOf(0) }
    var totalXpEarned by remember { mutableIntStateOf(0) }
    val incorrectScenarios = remember { mutableStateListOf<SimulationScenario>() }
    val simulationAnswerRecords = remember { mutableStateListOf<QuestionAnswerRecord>() }
    val simulationStartedAt = remember { System.currentTimeMillis() }
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val isFilipino = sessionLanguage == "fil" || sessionLanguage == "tl"
    val rawScenario = scenarios.getOrElse(currentScenarioIndex) { scenarios.first() }
    val currentScenario = remember(currentScenarioIndex, isFilipino, rawScenario) {
        SimulationLocalization.getLocalizedScenario(rawScenario, isFilipino)
    }
    val answerOrder = scenarioOptionOrders[currentScenario.id] ?: currentScenario.options.map { it.id }
    val displayedScenarioOptions = remember(currentScenario, answerOrder) {
        answerOrder.mapNotNull { answerId -> currentScenario.options.firstOrNull { it.id == answerId } }
    }

    fun requestExit() {
        if (isSessionStarted && !isSimulationFinished && (currentScenarioIndex > 0 || isDecisionSubmitted || selectedOption != null)) {
            showExitConfirm = true
        } else {
            onBackClick()
        }
    }

    BackHandler { requestExit() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isSimulationFinished) {
            // SIMULATION COMPLETE SCREEN
            SimulationCompleteView(
                score = correctCount,
                total = totalScenarios,
                incorrectScenarios = incorrectScenarios,
                isFilipino = isFilipino,
                onRetake = {
                    attemptRandomizeQuestions = appConfig.randomizeQuestions
                    attemptRandomizeChoices = appConfig.randomizeChoices
                    sessionSeed = SecureRandom().nextLong()
                    currentScenarioIndex = 0
                    selectedOption = null
                    isDecisionSubmitted = false
                    isSimulationFinished = false
                    correctCount = 0
                    totalXpEarned = 0
                    incorrectScenarios.clear()
                    simulationAnswerRecords.clear()
                },
                onReturnHome = onBackClick
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // Header Bar: Language Switcher Pill + Progress, Score & XP
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LanguageSwitchPill(
                        isFilipino = isFilipino,
                        onToggleLanguage = {
                            sessionLanguage = if (isFilipino) "en" else "fil"
                        }
                    )

                    SimulationHeader(
                        currentIndex = currentScenarioIndex + 1,
                        total = totalScenarios,
                        score = correctCount,
                        difficulty = currentScenario.difficulty
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Progress Indicator
                LinearProgressIndicator(
                    progress = { (currentScenarioIndex + 1).toFloat() / totalScenarios.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = when (currentScenario.difficulty) {
                        SimulationDifficulty.EASY -> EmeraldGreen
                        SimulationDifficulty.MEDIUM -> AmberYellow
                        SimulationDifficulty.HARD -> TrafficRed
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Scenario Title & Environmental Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        com.example.gamifiedroadsafetyawareness.ui.components.AppEyebrowLabel(
                            text = "DRIVER SAFETY • SCENARIO SIMULATION",
                            color = BadgeGold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Scenario ${String.format("%02d", currentScenario.scenarioNumber)} of $totalScenarios",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = currentScenario.title.substringAfter("— ").ifBlank { currentScenario.title },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    DifficultyPill(difficulty = currentScenario.difficulty)
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 2. LARGE VISUAL SIMULATION IMAGE (Realistic Educational Driver POV Scene)
                VisualSimulationScene(
                    scenarioNumber = currentScenario.scenarioNumber,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                        .shadow(4.dp, RoundedCornerShape(18.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 3. SITUATION CARD (Short description of what the driver sees)
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = "Situation",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isFilipino) "SITWASYON" else "SITUATION",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = currentScenario.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 20.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 4. DECISION QUESTION
                Text(
                    text = currentScenario.prompt.ifBlank { if (isFilipino) "Ano ang iyong gagawin?" else "What would you do?" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 5. 4 CHOICES (A, B, C, D)
                displayedScenarioOptions.forEachIndexed { index, option ->
                    val optionLetter = when (index) {
                        0 -> "A"
                        1 -> "B"
                        2 -> "C"
                        else -> "D"
                    }
                    val isSelected = selectedOption?.id == option.id

                    DecisionChoiceCard(
                        letter = optionLetter,
                        option = option,
                        isSelected = isSelected,
                        isSubmitted = isDecisionSubmitted,
                        onClick = {
                            if (!isDecisionSubmitted) {
                                selectedOption = option
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 6. ACTION BUTTON / AI FEEDBACK CARD
                if (!isDecisionSubmitted) {
                    AppButton(
                        text = if (isFilipino) "Ipasa ang Desisyon" else "Submit Decision",
                        onClick = {
                            val option = selectedOption ?: return@AppButton
                            isDecisionSubmitted = true
                            val correctIndex = currentScenario.options.indexOfFirst { it.isCorrect }
                            val selectedIndex = currentScenario.options.indexOfFirst { it.id == option.id }
                            val correctOpt = currentScenario.options.getOrNull(correctIndex)

                            simulationAnswerRecords.add(
                                QuestionAnswerRecord(
                                    questionId = currentScenario.scenarioNumber,
                                    questionNumber = currentScenario.scenarioNumber,
                                    questionText = "${currentScenario.title}: ${currentScenario.description}",
                                    selectedOptionIndex = selectedIndex,
                                    correctOptionIndex = correctIndex,
                                    selectedAnswerText = option.description,
                                    correctAnswerText = correctOpt?.description ?: "",
                                    isCorrect = option.isCorrect,
                                    pointsEarned = if (option.isCorrect) 100 else 0,
                                    xpEarned = if (option.isCorrect) currentScenario.xpReward else 0,
                                    explanation = "${option.explanation}${if (currentScenario.safetyPrinciple.isNotBlank()) " | Safety Principle: ${currentScenario.safetyPrinciple}" else ""}",
                                    safetyTip = currentScenario.recommendedAction,
                                    difficulty = currentScenario.difficulty.label,
                                    topic = currentScenario.topicTag
                                )
                            )

                            if (option.isCorrect) {
                                correctCount++
                                totalXpEarned += currentScenario.xpReward
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else {
                                incorrectScenarios.add(currentScenario)
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onSubmitDecision?.invoke(option)
                        },
                        enabled = selectedOption != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    // 7. AI FEEDBACK CARD (Post-Submission)
                    val chosen = selectedOption
                    if (chosen != null) {
                        AiFeedbackSection(
                            isCorrect = chosen.isCorrect,
                            scenario = currentScenario,
                            chosenOption = chosen,
                            isFilipino = isFilipino,
                            onNext = {
                                if (currentScenarioIndex < totalScenarios - 1) {
                                    currentScenarioIndex++
                                    selectedOption = null
                                    isDecisionSubmitted = false
                                } else {
                                    // Finished all 20 scenarios!
                                    isSimulationFinished = true
                                    // Persist attempt record for Admin & Super Admin Monitoring
                                    if (username.isNotBlank() && xpManager != null) {
                                        coroutineScope.launch {
                                            val awardResult = xpManager.awardQuizCompletion(
                                                username = username,
                                                correctAnswers = correctCount,
                                                totalQuestions = totalScenarios,
                                                comboXpEarned = totalXpEarned,
                                                bestComboStreak = correctCount,
                                                timeChallengeCompleted = true,
                                                quizId = "simulation_20_scenarios",
                                                quizTitle = "20-Scenario Visual Driving Simulation"
                                            )
                                            xpManager.recordQuizAttempt(
                                                username = username,
                                                quizId = "simulation_20_scenarios",
                                                moduleId = "mod_simulation_20",
                                                quizTitle = "20-Scenario Visual Driving Simulation",
                                                difficulty = ModuleType.HARD,
                                                answers = simulationAnswerRecords.toList(),
                                                timeSpentSeconds = ((System.currentTimeMillis() - simulationStartedAt) / 1000).toInt(),
                                                startedAt = simulationStartedAt,
                                                bestComboStreak = correctCount,
                                                timeChallengeCompleted = true,
                                                awardResult = awardResult,
                                                selectedLanguage = sessionLanguage ?: "en"
                                            )
                                        }
                                    }
                                }
                            },
                            isLastScenario = currentScenarioIndex == totalScenarios - 1
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showExitConfirm) {
        ConfirmActionDialog(
            title = "Leave Simulation?",
            message = "You are on Scenario ${currentScenarioIndex + 1} of $totalScenarios. Exiting now will discard your current progress in this session.",
            confirmLabel = "Leave",
            destructive = true,
            onConfirm = {
                showExitConfirm = false
                onBackClick()
            },
            onDismiss = { showExitConfirm = false }
        )
    }
}

@Composable
private fun SimulationHeader(
    currentIndex: Int,
    total: Int,
    score: Int,
    difficulty: SimulationDifficulty
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Score Tag
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Score",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$score / ${currentIndex - 1}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun DifficultyPill(difficulty: SimulationDifficulty) {
    val (color, label) = when (difficulty) {
        SimulationDifficulty.EASY -> EmeraldGreen to "Easy"
        SimulationDifficulty.MEDIUM -> AmberYellow to "Medium"
        SimulationDifficulty.HARD -> TrafficRed to "Hard"
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
private fun DecisionChoiceCard(
    letter: String,
    option: DecisionOption,
    isSelected: Boolean,
    isSubmitted: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isSubmitted && option.isCorrect -> EmeraldGreen
        isSubmitted && isSelected && !option.isCorrect -> TrafficRed
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    }

    val backgroundColor = when {
        isSubmitted && option.isCorrect -> EmeraldGreen.copy(alpha = 0.12f)
        isSubmitted && isSelected && !option.isCorrect -> TrafficRed.copy(alpha = 0.12f)
        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        border = BorderStroke(if (isSelected || isSubmitted) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Letter Indicator (A, B, C, D)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isSubmitted && option.isCorrect -> EmeraldGreen
                            isSubmitted && isSelected && !option.isCorrect -> TrafficRed
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected || (isSubmitted && option.isCorrect)) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

@Composable
private fun AiFeedbackSection(
    isCorrect: Boolean,
    scenario: SimulationScenario,
    chosenOption: DecisionOption,
    isFilipino: Boolean = false,
    onNext: () -> Unit,
    isLastScenario: Boolean
) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (isCorrect) EmeraldGreen.copy(alpha = 0.08f) else TrafficRed.copy(alpha = 0.08f),
        borderColor = if (isCorrect) EmeraldGreen.copy(alpha = 0.6f) else TrafficRed.copy(alpha = 0.6f)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header status
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                    contentDescription = "Result",
                    tint = if (isCorrect) EmeraldGreen else TrafficRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isCorrect) {
                        if (isFilipino) "✓ Tamang Desisyon" else "✓ Correct Decision"
                    } else {
                        if (isFilipino) "⚠ Suriin ang Iyong Desisyon" else "⚠ Review Your Decision"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCorrect) EmeraldGreen else TrafficRed
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Why?
            Text(
                text = if (isFilipino) "Bakit?" else "Why?",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = chosenOption.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 20.sp
            )

            // When the user clicked WRONG: launch the Proper Way Visual Demonstration
            if (!isCorrect) {
                Spacer(modifier = Modifier.height(14.dp))
                val correctOption = remember(scenario) {
                    scenario.options.firstOrNull { it.isCorrect } ?: scenario.options.first()
                }
                ProperManeuverDemoCard(
                    scenario = scenario,
                    chosenOption = chosenOption,
                    correctOption = correctOption,
                    isFilipino = isFilipino
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Hazard Identified
            if (scenario.hazardIdentified.isNotBlank()) {
                Text(
                    text = if (isFilipino) "Natukoy na Panganib:" else "Hazard Identified:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = scenario.hazardIdentified,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Safety Principle
            if (scenario.safetyPrinciple.isNotBlank()) {
                Text(
                    text = if (isFilipino) "Prinsipyo sa Kaligtasan:" else "Safety Principle:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = scenario.safetyPrinciple,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Recommended Action
            if (scenario.recommendedAction.isNotBlank()) {
                Text(
                    text = if (isFilipino) "Rekomendadong Aksyon:" else "Recommended Action:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = scenario.recommendedAction,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Next button
            AppButton(
                text = if (isLastScenario) {
                    if (isFilipino) "Tingnan ang Resulta ng Simulation 🎉" else "View Simulation Results 🎉"
                } else {
                    if (isFilipino) "Susunod na Senaryo →" else "Next Scenario →"
                },
                onClick = onNext,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// ────────────────────────────────────────────────────────────────────────────
// PROPER WAY DEMO PLAYER & ANIMATED VISUAL DEMONSTRATION (3RD-PERSON CHASE CAM)
// ────────────────────────────────────────────────────────────────────────────

private data class StepExplanation(
    val title: String,
    val description: String,
    val color: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private fun getScenarioHazardLabel(scenarioNumber: Int, isFilipino: Boolean): String {
    return when (scenarioNumber) {
        1 -> if (isFilipino) "TAWIRAN NG MGA TAO (CROSSWALK)" else "PEDESTRIAN CROSSING"
        2 -> if (isFilipino) "PULANG ILAW SA INTERSECTION" else "RED TRAFFIC SIGNAL"
        3 -> if (isFilipino) "MOTORSIKLO SA KALIWANG BLIND SPOT" else "MOTORCYCLE IN BLIND SPOT"
        4 -> if (isFilipino) "BIGLANG NAGPRENO ANG KOTSE SA HARAP" else "LEAD VEHICLE BRAKING SUDDENLY"
        5 -> if (isFilipino) "MALAKAS NA ULAN AT DULAS NG KALSADA" else "HEAVY RAIN & WET ROAD"
        6 -> if (isFilipino) "BARIKADA AT MGA CONE SA KALSADA" else "ROAD CONES & OBSTRUCTION"
        7 -> if (isFilipino) "PARATING NA AMBULANSYA (BIGYANG-DAAN)" else "APPROACHING AMBULANCE (YIELD)"
        8 -> if (isFilipino) "DOBLE DILAW NA LINYA (BAWAL LUMUSOT)" else "DOUBLE YELLOW LINE (NO OVERTAKING)"
        9 -> if (isFilipino) "SCHOOL ZONE (MGA BATA SA BANGKETA)" else "SCHOOL ZONE (CHILDREN NEAR ROAD)"
        10 -> if (isFilipino) "MGA MOTORSIKLO SA PALIGID (MANATILI SA LINYA)" else "MOTORCYCLE TRAFFIC (STAY IN LANE)"
        11 -> if (isFilipino) "INTERSECTION NA WALANG ILAW (MAGBIGAY-DAAN)" else "UNCONTROLLED INTERSECTION CONFLICT"
        12 -> if (isFilipino) "GABING PAGMAMANEHO (LOW BEAM HEADLIGHTS)" else "NIGHT DRIVING (USE LOW BEAMS)"
        13 -> if (isFilipino) "BAWAL MAG-CELLPHONE (R.A. 10913)" else "NO PHONE DISTRACTION (R.A. 10913)"
        14 -> if (isFilipino) "PAGOD AT ANTOK (HUMINTO SA REST AREA)" else "DRIVER FATIGUE (PULL OVER TO REST)"
        15 -> if (isFilipino) "OPISYAL NA STOP SIGN (FULL STOP)" else "OFFICIAL STOP SIGN (FULL STOP)"
        16 -> if (isFilipino) "MADULAS NA KALSADA (MAINGAT NA PAGMANEHO)" else "SLIPPERY ROAD (COUNTER-STEER)"
        17 -> if (isFilipino) "MAPUSOK NA DRIVER (DE-ESCALATE & YIELD)" else "AGGRESSIVE TAILGATER (DE-ESCALATE)"
        18 -> if (isFilipino) "TAONG LUMABAS SA HARAP NG JEEPNEY" else "PEDESTRIAN IN JEEPNEY BLIND SPOT"
        19 -> if (isFilipino) "PUMUTOK NA GULONG (MANATILING DERETSO)" else "TIRE BLOWOUT (STEER STRAIGHT)"
        20 -> if (isFilipino) "MARAMING PANGANIB (ULAN, TAO, JEEPNEY)" else "COMPOUND MULTI-HAZARD (YIELD FIRST)"
        else -> if (isFilipino) "PANGANIB SA KALSADA" else "ROAD HAZARD AHEAD"
    }
}

@Composable
private fun PhaseNavTab(
    stepNumber: String,
    label: String,
    isActive: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isActive) activeColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            1.5.dp,
            if (isActive) activeColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                color = if (isActive) activeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProperManeuverDemoCard(
    scenario: SimulationScenario,
    chosenOption: DecisionOption,
    correctOption: DecisionOption,
    isFilipino: Boolean,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var isPlaying by remember { mutableStateOf(true) }
    val playbackProgress = remember { Animatable(0f) }

    LaunchedEffect(scenario.id, isPlaying) {
        if (isPlaying) {
            while (isPlaying) {
                playbackProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 4500, easing = LinearEasing)
                )
                delay(1200)
                if (isPlaying) {
                    playbackProgress.snapTo(0f)
                }
            }
        }
    }

    val t = playbackProgress.value
    val currentSpeed = when {
        t < 0.35f -> 40
        t < 0.75f -> (40f * (1f - (t - 0.35f) / 0.40f)).toInt().coerceIn(0, 40)
        else -> 0
    }
    val isBraking = t >= 0.35f
    val safeGapMeters = when {
        t < 0.35f -> 12f - (t * 10f)
        t < 0.75f -> (8.5f - ((t - 0.35f) / 0.40f) * 3.5f).coerceAtLeast(5.0f)
        else -> 5.0f
    }
    val hazardLabel = getScenarioHazardLabel(scenario.scenarioNumber, isFilipino)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, EmeraldGreen.copy(alpha = 0.5f)),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Header Row: Badge & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = if (isFilipino) "3RD-PERSON VIDEO: ANG TAMANG PARAAN" else "PROPER WAY: 3RD-PERSON VIDEO DEMO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            ),
                            color = EmeraldGreen
                        )
                        Text(
                            text = if (isFilipino) "Panoorin ang tamang kilos mula sa labas ng sasakyan" else "Watch the defensive maneuver from behind your car",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = EmeraldGreen.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = if (t >= 0.75f) (if (isFilipino) "LIGTAS NA HUMINTO" else "SAFE RESOLUTION") else if (isBraking) (if (isFilipino) "NAGPAPAHINAY" else "DECELERATING") else (if (isFilipino) "CRUISING (40 KM/H)" else "CRUISING (40 KM/H)"),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = EmeraldGreen,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Interactive Phase Selector Tabs (Jump directly to any phase)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PhaseNavTab(
                    stepNumber = "1",
                    label = if (isFilipino) "1. Panganib" else "1. Spot Hazard",
                    isActive = t < 0.35f,
                    activeColor = AmberYellow,
                    onClick = {
                        coroutineScope.launch {
                            isPlaying = false
                            playbackProgress.snapTo(0.15f)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                PhaseNavTab(
                    stepNumber = "2",
                    label = if (isFilipino) "2. Magpreno" else "2. Apply Brakes",
                    isActive = t in 0.35f..<0.75f,
                    activeColor = TrafficRed,
                    onClick = {
                        coroutineScope.launch {
                            isPlaying = false
                            playbackProgress.snapTo(0.55f)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                PhaseNavTab(
                    stepNumber = "3",
                    label = if (isFilipino) "3. Ligtas na Hinto" else "3. Safe Stop (5m)",
                    isActive = t >= 0.75f,
                    activeColor = EmeraldGreen,
                    onClick = {
                        coroutineScope.launch {
                            isPlaying = false
                            playbackProgress.snapTo(0.90f)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Animated Video Canvas Player Box (Third-Person Chase Cam)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                    .background(Color(0xFF1E272E))
            ) {
                // Canvas Drawing (Third-Person Perspective with all 20 scenario hazards)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawAnimatedProperWayScene(
                        scenarioNumber = scenario.scenarioNumber,
                        t = t,
                        width = size.width,
                        height = size.height,
                        isBraking = isBraking
                    )
                }

                // Overlay: Top-Left 3rd-Person Chase Cam Tag
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, BadgeGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopStart)
                ) {
                    Text(
                        text = "🎥 3RD-PERSON CHASE CAM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = BadgeGold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                // Overlay: Top-Right Speedometer Tag
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    modifier = Modifier
                        .padding(8.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = null,
                            tint = if (currentSpeed > 20) AmberYellow else EmeraldGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "$currentSpeed KM/H",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = PureWhite
                        )
                    }
                }

                // Overlay: Top-Center Hazard Callout Banner (Clear Label of Obstacle Ahead)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Black.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, AmberYellow),
                    modifier = Modifier
                        .padding(top = 36.dp, start = 8.dp, end = 8.dp)
                        .align(Alignment.TopCenter)
                ) {
                    Text(
                        text = "⚠️ $hazardLabel",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = AmberYellow,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Overlay: Floating Callout Directly Above Our Vehicle
                val carStatusText = when {
                    t >= 0.75f -> if (isFilipino) "🚗 IKAW • NAKAHINTO (0 KM/H)" else "🚗 YOUR CAR • STOPPED (0 KM/H)"
                    isBraking -> if (isFilipino) "🚗 IKAW • NAGPAPAHINAY (PRENO NAKAILAW)" else "🚗 YOUR CAR • BRAKING (BRAKE LIGHTS ON)"
                    else -> if (isFilipino) "🚗 IKAW • NAKASULONG (40 KM/H)" else "🚗 YOUR CAR • CRUISING (40 KM/H)"
                }
                val carStatusColor = when {
                    t >= 0.75f -> EmeraldGreen
                    isBraking -> TrafficRed
                    else -> PureWhite
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.80f),
                    border = BorderStroke(1.dp, carStatusColor),
                    modifier = Modifier
                        .padding(bottom = 44.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    Text(
                        text = carStatusText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = carStatusColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Overlay: Bottom Controls & Scrubber Bar
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    color = Color.Black.copy(alpha = 0.90f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause Demo" else "Play Demo",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    isPlaying = true
                                    playbackProgress.snapTo(0f)
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Restart Demo",
                                tint = PureWhite.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        LinearProgressIndicator(
                            progress = { t },
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(2.5.dp)),
                            color = EmeraldGreen,
                            trackColor = PureWhite.copy(alpha = 0.25f)
                        )

                        Text(
                            text = String.format(Locale.US, "%.1fs / 4.5s", t * 4.5f),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dynamic Step-by-Step Educational Explanation Banner (Prominent & Clear)
            val stepExplanation = when {
                t < 0.35f -> {
                    val title = if (isFilipino) "HAKBANG 1: MAAGANG PAGTUKOY SA PANGANIB" else "STEP 1: EARLY HAZARD DETECTION (CRUISING)"
                    val desc = if (isFilipino) "Tukuyin ang panganib sa unahan habang nasa normal na takbo (40 km/h). Ang maingat na driver ay nagmamasid 30-50 metro bago maabot ang sitwasyon." else "Identify the hazard ahead while cruising at 40 km/h. A defensive driver scans 30-50 meters ahead to recognize obstacles early."
                    StepExplanation(title, desc, AmberYellow, Icons.Rounded.Warning)
                }
                t < 0.75f -> {
                    val title = if (isFilipino) "HAKBANG 2: MAINGAT NA PAGPRENO (NAKAILAW ANG PRENO)" else "STEP 2: CONTROLLED BRAKING (BRAKE LIGHTS ON)"
                    val desc = if (isFilipino) "Bitawan ang silinyador at dahan-dahang ilapat ang preno. Mapapansing umiilaw ang pulang brake lights sa likod upang babalaan ang mga kasunod na sasakyan." else "Release accelerator and apply smooth, progressive brake pressure. Notice your bright red brake lights turn on, warning vehicles behind you."
                    StepExplanation(title, desc, TrafficRed, Icons.Rounded.StopCircle)
                }
                else -> {
                    val title = if (isFilipino) "HAKBANG 3: LIGTAS NA NAKAHINTO (5.0m NA AGWAT)" else "STEP 3: FULL SAFE STOP (5.0m BUFFER YIELDED)"
                    val desc = if (isFilipino) "Ligtas na huminto ang sasakyan bago ang panganib na may hindi bababa sa 5 metrong ligtas na agwat. Walang banggaan at ligtas ang lahat!" else "Your car safely comes to a full stop before the obstacle with a 5.0-meter safety buffer. No collision occurred and the path is safe!"
                    StepExplanation(title, desc, EmeraldGreen, Icons.Rounded.CheckCircle)
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = stepExplanation.color.copy(alpha = 0.09f),
                border = BorderStroke(1.5.dp, stepExplanation.color.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = stepExplanation.icon,
                            contentDescription = null,
                            tint = stepExplanation.color,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stepExplanation.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = stepExplanation.color
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stepExplanation.description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Comparison Review: "What Went Wrong" vs "The Proper Way"
            // Card A: What Went Wrong (Your Decision)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = TrafficRed.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, TrafficRed.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        tint = TrafficRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (isFilipino) "Ang Iyong Piniling Desisyon (Mali):" else "What Went Wrong (Your Choice):",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = TrafficRed
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = chosenOption.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (chosenOption.explanation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "⚠️ ${chosenOption.explanation}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Card B: The Proper Way (Correct Action)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EmeraldGreen.copy(alpha = 0.08f),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (isFilipino) "Ang Tamang Paraan (Ayon sa Batas Trapiko):" else "The Proper Defensive Maneuver (Correct Action):",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            color = EmeraldGreen
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = correctOption.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (scenario.recommendedAction.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "💡 ${scenario.recommendedAction}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 10.5.sp,
                                    lineHeight = 14.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawAnimatedProperWayScene(
    scenarioNumber: Int,
    t: Float,
    width: Float,
    height: Float,
    isBraking: Boolean
) {
    val horizonY = height * 0.32f

    // 1. Third-Person Sky & Ground Base
    val skyColor = when (scenarioNumber) {
        5, 16, 20 -> Color(0xFF37474F) // Overcast / Rain Storm
        12, 14 -> Color(0xFF0F172A)    // Night / Late Night
        else -> Color(0xFF87CEEB)      // Daylight
    }
    val roadColor = when (scenarioNumber) {
        5, 16, 20 -> Color(0xFF1E272E) // Wet Asphalt
        12, 14 -> Color(0xFF17202A)    // Night Road
        else -> Color(0xFF2C3138)      // Dry Asphalt
    }

    // Sky
    drawRect(color = skyColor, size = Size(width, horizonY))

    // Distant mountain / tree line silhouette on horizon
    val treePath = Path().apply {
        moveTo(0f, horizonY)
        for (i in 0..12) {
            val tx = width * (i / 12f)
            val ty = horizonY - if (i % 2 == 0) 14f else 8f
            lineTo(tx, ty)
        }
        lineTo(width, horizonY)
        close()
    }
    drawPath(treePath, color = if (scenarioNumber == 12 || scenarioNumber == 14) Color(0xFF0A0F1D) else Color(0xFF2E7D32).copy(alpha = 0.5f))

    // Grass / Ground
    drawRect(
        color = if (scenarioNumber == 12 || scenarioNumber == 14) Color(0xFF0D1B2A) else Color(0xFF4A7043),
        topLeft = Offset(0f, horizonY),
        size = Size(width, height - horizonY)
    )

    // Road (Perspective trapezoid converging to horizon)
    val roadTopLeftX = width * 0.36f
    val roadTopRightX = width * 0.64f
    val roadBottomLeftX = -width * 0.08f
    val roadBottomRightX = width * 1.08f

    val roadPath = Path().apply {
        moveTo(roadTopLeftX, horizonY)
        lineTo(roadTopRightX, horizonY)
        lineTo(roadBottomRightX, height)
        lineTo(roadBottomLeftX, height)
        close()
    }
    drawPath(roadPath, color = roadColor)

    // Curbs & Shoulder solid lines
    drawLine(color = Color(0xFFCFD8DC), start = Offset(roadTopLeftX, horizonY), end = Offset(roadBottomLeftX, height), strokeWidth = 5f)
    drawLine(color = Color(0xFFCFD8DC), start = Offset(roadTopRightX, horizonY), end = Offset(roadBottomRightX, height), strokeWidth = 5f)
    drawLine(color = PureWhite, start = Offset(roadTopLeftX + 6f, horizonY), end = Offset(width * 0.06f, height), strokeWidth = 2.5f)
    drawLine(color = PureWhite, start = Offset(roadTopRightX - 6f, horizonY), end = Offset(width * 0.94f, height), strokeWidth = 2.5f)

    // Center divider markings (Broken or Double Yellow for Scenario 8)
    if (scenarioNumber == 8) {
        // Solid Double Yellow Line (Strictly No Overtaking)
        drawLine(color = Color(0xFFF1C40F), start = Offset(width * 0.49f, horizonY), end = Offset(width * 0.48f, height), strokeWidth = 3f)
        drawLine(color = Color(0xFFF1C40F), start = Offset(width * 0.51f, horizonY), end = Offset(width * 0.52f, height), strokeWidth = 3f)
    } else {
        // Center broken yellow line (scrolling when moving t < 0.75f)
        if (t < 0.75f) {
            val scrollOffset = (t * 7f) % 1f
            for (i in 0 until 5) {
                val raw = (i.toFloat() + scrollOffset) / 5f
                if (raw in 0.05f..0.98f) {
                    val y1 = horizonY + (height - horizonY) * raw
                    val y2 = horizonY + (height - horizonY) * (raw + 0.12f).coerceAtMost(0.98f)
                    val lw = 3f * (1f + raw * 2.2f)
                    drawLine(
                        color = Color(0xFFF1C40F),
                        start = Offset(width * 0.50f, y1),
                        end = Offset(width * 0.50f, y2),
                        strokeWidth = lw
                    )
                }
            }
        } else {
            // Stationary dashed line when stopped
            for (i in 0 until 5) {
                val raw = i.toFloat() / 5f
                val y1 = horizonY + (height - horizonY) * raw
                val y2 = horizonY + (height - horizonY) * (raw + 0.12f).coerceAtMost(0.98f)
                val lw = 3f * (1f + raw * 2.2f)
                drawLine(
                    color = Color(0xFFF1C40F),
                    start = Offset(width * 0.50f, y1),
                    end = Offset(width * 0.50f, y2),
                    strokeWidth = lw
                )
            }
        }
    }

    // 2. Scenario-Specific Animated Hazard Ahead on the Road (Mid-Ground)
    val hazardY = height * 0.48f
    when (scenarioNumber) {
        1 -> {
            // 01 — Pedestrian Crosswalk & Pedestrian Crossing Ahead
            val stripeY = hazardY
            val stripeHeight = height * 0.08f
            for (i in 0..7) {
                val startX = width * (0.24f + i * 0.07f)
                drawRect(color = PureWhite, topLeft = Offset(startX, stripeY), size = Size(width * 0.045f, stripeHeight))
            }
            drawRect(color = PureWhite, topLeft = Offset(width * 0.22f, stripeY + stripeHeight + 2f), size = Size(width * 0.56f, 6f))
            val pedProgress = (t * 1.25f).coerceIn(0f, 1f)
            val pedX = width * (0.80f - pedProgress * 0.45f)
            val pedY = stripeY + stripeHeight * 0.35f
            drawCircle(color = Color(0xFF1E272E), radius = 7f, center = Offset(pedX, pedY - 20f))
            drawRoundRect(color = Color(0xFFD32F2F), topLeft = Offset(pedX - 5f, pedY - 13f), size = Size(10f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
            drawRect(color = Color(0xFF757575), topLeft = Offset(width * 0.82f, horizonY + 8f), size = Size(3f, 38f))
            drawCircle(color = Color(0xFFFFD54F), radius = 10f, center = Offset(width * 0.82f + 1.5f, horizonY + 8f))
        }

        2 -> {
            // 02 — Traffic Light Ahead (Amber to Red)
            val poleX = width * 0.68f
            drawRect(color = Color(0xFF424242), topLeft = Offset(poleX, horizonY - 25f), size = Size(5f, 65f))
            drawRect(color = Color(0xFF424242), topLeft = Offset(width * 0.46f, horizonY - 28f), size = Size(width * 0.24f, 5f))
            val boxX = width * 0.49f
            val boxY = horizonY - 48f
            drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(boxX, boxY), size = Size(28f, 56f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
            val isRedLight = t >= 0.30f
            if (isRedLight) {
                drawCircle(color = Color(0x66FF1744), radius = 12f, center = Offset(boxX + 14f, boxY + 13f))
                drawCircle(color = TrafficRed, radius = 7f, center = Offset(boxX + 14f, boxY + 13f))
                drawCircle(color = Color(0xFFFFCDD2), radius = 4f, center = Offset(boxX + 14f, boxY + 13f))
                drawCircle(color = Color(0xFF4A3B0B), radius = 5.5f, center = Offset(boxX + 14f, boxY + 28f))
                drawCircle(color = Color(0xFF0B3B18), radius = 5.5f, center = Offset(boxX + 14f, boxY + 43f))
            } else {
                drawCircle(color = Color(0xFF4A1010), radius = 5.5f, center = Offset(boxX + 14f, boxY + 13f))
                drawCircle(color = Color(0x66FFB300), radius = 12f, center = Offset(boxX + 14f, boxY + 28f))
                drawCircle(color = Color(0xFFFFB300), radius = 7f, center = Offset(boxX + 14f, boxY + 28f))
                drawCircle(color = Color(0xFFFFF9C4), radius = 4f, center = Offset(boxX + 14f, boxY + 28f))
                drawCircle(color = Color(0xFF0B3B18), radius = 5.5f, center = Offset(boxX + 14f, boxY + 43f))
            }
            drawRect(color = PureWhite, topLeft = Offset(width * 0.24f, hazardY + 12f), size = Size(width * 0.52f, 7f))
        }

        3 -> {
            // 03 — Motorcycle in Left Blind Spot Overtaking
            val mcX = width * 0.30f
            val mcY = hazardY + (height * 0.16f * (t * 1.1f).coerceIn(0f, 1f))
            drawCircle(color = Color(0xFF1E272E), radius = 8f, center = Offset(mcX, mcY - 14f))
            drawRoundRect(color = Color(0xFFD32F2F), topLeft = Offset(mcX - 8f, mcY - 6f), size = Size(16f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
            drawCircle(color = Color(0xFFFFF59D), radius = 6f, center = Offset(mcX, mcY + 14f))
            drawLine(color = EmeraldGreen, start = Offset(width * 0.40f, hazardY), end = Offset(width * 0.40f, height * 0.70f), strokeWidth = 3f)
        }

        4 -> {
            // 04 — Sudden Braking Lead Car Ahead
            val leadW = width * 0.28f
            val leadH = height * 0.18f
            val leadX = (width - leadW) / 2f
            val leadY = hazardY - 10f
            drawOval(color = Color(0x66000000), topLeft = Offset(leadX + 4f, leadY + leadH - 4f), size = Size(leadW - 8f, 10f))
            drawRoundRect(color = Color(0xFFC0392B), topLeft = Offset(leadX, leadY + leadH * 0.25f), size = Size(leadW, leadH * 0.70f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
            drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(leadX + leadW * 0.12f, leadY), size = Size(leadW * 0.76f, leadH * 0.40f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
            drawCircle(color = Color(0x66FF1744), radius = 10f, center = Offset(leadX + 8f, leadY + leadH * 0.55f))
            drawCircle(color = TrafficRed, radius = 6f, center = Offset(leadX + 8f, leadY + leadH * 0.55f))
            drawCircle(color = Color(0x66FF1744), radius = 10f, center = Offset(leadX + leadW - 8f, leadY + leadH * 0.55f))
            drawCircle(color = TrafficRed, radius = 6f, center = Offset(leadX + leadW - 8f, leadY + leadH * 0.55f))
        }

        5 -> {
            // 05 — Heavy Rain & Low Visibility
            val rainShift = (t * 22f) % 1f
            for (i in 0..24) {
                val rx = width * ((i * 0.05f + rainShift * 0.05f) % 1f)
                val ry = height * ((i * 0.08f + rainShift) % 1f)
                drawLine(color = Color(0xFF81D4FA).copy(alpha = 0.65f), start = Offset(rx, ry), end = Offset(rx - 7f, ry + 18f), strokeWidth = 1.8f)
            }
            drawOval(color = Color(0x33B0BEC5), topLeft = Offset(width * 0.30f, hazardY), size = Size(width * 0.40f, 16f))
        }

        6 -> {
            // 06 — Road Obstruction Ahead (Traffic Warning Cones)
            val coneY = hazardY + 6f
            for (i in 0..2) {
                val cx = width * (0.42f + i * 0.07f)
                val conePath = Path().apply {
                    moveTo(cx, coneY - 18f)
                    lineTo(cx + 8f, coneY)
                    lineTo(cx - 8f, coneY)
                    close()
                }
                drawPath(conePath, color = Color(0xFFFF6D00))
                drawRect(color = PureWhite, topLeft = Offset(cx - 4f, coneY - 10f), size = Size(8f, 3.5f))
            }
        }

        7 -> {
            // 07 — Approaching Ambulance (Yield to Shoulder)
            val isBeaconRed = (t * 8f).toInt() % 2 == 0
            val ambX = width * 0.26f
            val ambY = hazardY - 14f
            val ambW = width * 0.24f
            val ambH = height * 0.20f
            drawRoundRect(color = PureWhite, topLeft = Offset(ambX, ambY), size = Size(ambW, ambH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
            drawRect(color = TrafficRed, topLeft = Offset(ambX + ambW / 2f - 2f, ambY + ambH * 0.35f), size = Size(4f, 14f))
            drawRect(color = TrafficRed, topLeft = Offset(ambX + ambW / 2f - 7f, ambY + ambH * 0.35f + 5f), size = Size(14f, 4f))
            drawCircle(color = if (isBeaconRed) TrafficRed else Color(0xFF2980B9), radius = 12f, center = Offset(ambX + ambW * 0.35f, ambY - 4f))
            drawCircle(color = if (!isBeaconRed) TrafficRed else Color(0xFF2980B9), radius = 12f, center = Offset(ambX + ambW * 0.65f, ambY - 4f))
        }

        8 -> {
            // 08 — Unsafe Overtaking on Curve (Slow Tricycle in Lane, Oncoming Truck Ahead)
            val triX = width * 0.56f
            val triY = hazardY + 4f
            drawRoundRect(color = Color(0xFFE67E22), topLeft = Offset(triX - 12f, triY - 14f), size = Size(24f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawCircle(color = Color(0xFF111111), radius = 6f, center = Offset(triX - 10f, triY + 6f))
            drawCircle(color = Color(0xFF111111), radius = 6f, center = Offset(triX + 10f, triY + 6f))
            // Oncoming truck in opposite lane
            val truckX = width * 0.34f
            val truckY = horizonY + 8f
            drawRoundRect(color = Color(0xFF2980B9), topLeft = Offset(truckX, truckY), size = Size(26f, 28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
            drawCircle(color = Color(0xFFFFF9C4), radius = 4f, center = Offset(truckX + 5f, truckY + 22f))
            drawCircle(color = Color(0xFFFFF9C4), radius = 4f, center = Offset(truckX + 21f, truckY + 22f))
        }

        9 -> {
            // 09 — School Zone (Yellow Diamond Sign & Children on Sidewalk)
            val poleX = width * 0.80f
            drawRect(color = Color(0xFF757575), topLeft = Offset(poleX, horizonY - 15f), size = Size(3.5f, 50f))
            val signCenter = Offset(poleX + 1.75f, horizonY - 15f)
            drawCircle(color = Color(0xFFF1C40F), radius = 14f, center = signCenter)
            // School children on right sidewalk
            val child1X = width * 0.74f
            val childY = hazardY + 8f
            drawCircle(color = Color(0xFF1E272E), radius = 5f, center = Offset(child1X, childY - 16f))
            drawRoundRect(color = Color(0xFF2980B9), topLeft = Offset(child1X - 4f, childY - 11f), size = Size(8f, 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
            val child2X = width * 0.77f
            drawCircle(color = Color(0xFF1E272E), radius = 4.5f, center = Offset(child2X, childY - 14f))
            drawRoundRect(color = Color(0xFFE91E63), topLeft = Offset(child2X - 3.5f, childY - 9.5f), size = Size(7f, 14f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
        }

        10 -> {
            // 10 — Motorcycle Traffic Lane-Filtering (Realistic Bikes & Riders)
            val mc1X = width * 0.26f
            val mc1Y = hazardY + (height * 0.12f * (t * 0.9f).coerceIn(0f, 1f))
            // Left Bike
            drawOval(color = Color(0xFF111111), topLeft = Offset(mc1X - 5f, mc1Y + 10f), size = Size(10f, 22f))
            drawRoundRect(color = Color(0xFFC0392B), topLeft = Offset(mc1X - 10f, mc1Y - 2f), size = Size(20f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawLine(color = Color(0xFF111111), start = Offset(mc1X - 16f, mc1Y + 2f), end = Offset(mc1X + 16f, mc1Y + 2f), strokeWidth = 3f)
            drawCircle(color = Color(0x66FFF59D), radius = 14f, center = Offset(mc1X, mc1Y + 6f))
            drawCircle(color = Color(0xFFFFF9C4), radius = 6f, center = Offset(mc1X, mc1Y + 6f))
            drawCircle(color = Color(0xFF2C3E50), radius = 9f, center = Offset(mc1X, mc1Y - 18f))
            drawRoundRect(color = Color(0xFF111111), topLeft = Offset(mc1X - 7f, mc1Y - 20f), size = Size(14f, 5f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))

            // Right Bike
            val mc2X = width * 0.74f
            val mc2Y = hazardY + 8f + (height * 0.10f * (t * 0.8f).coerceIn(0f, 1f))
            drawOval(color = Color(0xFF111111), topLeft = Offset(mc2X - 5f, mc2Y + 10f), size = Size(10f, 22f))
            drawRoundRect(color = Color(0xFF1976D2), topLeft = Offset(mc2X - 10f, mc2Y - 2f), size = Size(20f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawLine(color = Color(0xFF111111), start = Offset(mc2X - 16f, mc2Y + 2f), end = Offset(mc2X + 16f, mc2Y + 2f), strokeWidth = 3f)
            drawCircle(color = Color(0x66FFF59D), radius = 14f, center = Offset(mc2X, mc2Y + 6f))
            drawCircle(color = Color(0xFFFFF9C4), radius = 6f, center = Offset(mc2X, mc2Y + 6f))
            drawCircle(color = Color(0xFFF1C40F), radius = 9f, center = Offset(mc2X, mc2Y - 18f))
            drawRoundRect(color = Color(0xFF111111), topLeft = Offset(mc2X - 7f, mc2Y - 20f), size = Size(14f, 5f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f, 1.5f))
        }

        11 -> {
            // 11 — Uncontrolled Intersection Conflict (Cross Vehicle Entering from Right)
            drawRect(color = Color(0xFF2C3138), topLeft = Offset(0f, hazardY - 6f), size = Size(width, 28f))
            val crossCarProgress = (t * 1.1f).coerceIn(0f, 1f)
            val crossCarX = width * (0.88f - crossCarProgress * 0.42f)
            val crossCarY = hazardY - 2f
            drawRoundRect(color = Color(0xFF7F8C8D), topLeft = Offset(crossCarX, crossCarY), size = Size(36f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawRect(color = PureWhite, topLeft = Offset(width * 0.22f, hazardY + 24f), size = Size(width * 0.56f, 6f))
        }

        12 -> {
            // 12 — Night Driving (Low-Beam Headlight Illumination & Edge Fog Line)
            val beamPath = Path().apply {
                moveTo(width * 0.36f, height * 0.72f)
                lineTo(width * 0.24f, hazardY + 12f)
                lineTo(width * 0.76f, hazardY + 12f)
                lineTo(width * 0.64f, height * 0.72f)
                close()
            }
            drawPath(beamPath, color = Color(0x33FFF59D))
            val onX = width * 0.35f
            val onY = horizonY + 6f
            drawCircle(color = Color(0xFFFFFDE7), radius = 8f, center = Offset(onX, onY))
            drawCircle(color = Color(0xFFFFFDE7), radius = 8f, center = Offset(onX + 16f, onY))
        }

        13 -> {
            // 13 — Distracted Driving / Mobile Phone Ringing (Phone Prohibited Symbol)
            val poleX = width * 0.78f
            drawRect(color = Color(0xFF757575), topLeft = Offset(poleX, horizonY - 10f), size = Size(3.5f, 45f))
            val signCenter = Offset(poleX + 1.75f, horizonY - 10f)
            drawCircle(color = PureWhite, radius = 14f, center = signCenter)
            drawCircle(color = TrafficRed, radius = 14f, center = signCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
            drawLine(color = TrafficRed, start = Offset(signCenter.x - 10f, signCenter.y - 10f), end = Offset(signCenter.x + 10f, signCenter.y + 10f), strokeWidth = 2.5f)
        }

        14 -> {
            // 14 — Fatigued Driving / Rest Area (Blue Rest Stop Sign on Right)
            val poleX = width * 0.78f
            drawRect(color = Color(0xFF757575), topLeft = Offset(poleX, horizonY - 15f), size = Size(3.5f, 50f))
            drawRoundRect(color = Color(0xFF1976D2), topLeft = Offset(poleX - 10f, horizonY - 35f), size = Size(26f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
            drawRect(color = PureWhite, topLeft = Offset(poleX - 4f, horizonY - 26f), size = Size(14f, 5f))
        }

        15 -> {
            // 15 — Regulatory STOP Sign
            val poleX = width * 0.76f
            drawRect(color = Color(0xFF757575), topLeft = Offset(poleX, horizonY - 10f), size = Size(3.5f, 45f))
            val signRadius = 14f
            val signCenter = Offset(poleX + 1.75f, horizonY - 10f)
            drawCircle(color = TrafficRed, radius = signRadius, center = signCenter)
            drawCircle(color = PureWhite, radius = signRadius - 1.5f, center = signCenter, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f))
            drawRect(color = PureWhite, topLeft = Offset(width * 0.22f, hazardY + 10f), size = Size(width * 0.56f, 7f))
        }

        16 -> {
            // 16 — Slippery Road (Warning Diamond Sign & Counter-Steer)
            val poleX = width * 0.78f
            drawRect(color = Color(0xFF757575), topLeft = Offset(poleX, horizonY - 10f), size = Size(3.5f, 45f))
            drawCircle(color = Color(0xFFF1C40F), radius = 13f, center = Offset(poleX + 1.75f, horizonY - 10f))
            drawOval(color = Color(0x44B0BEC5), topLeft = Offset(width * 0.32f, hazardY), size = Size(width * 0.36f, 16f))
        }

        17 -> {
            // 17 — Aggressive Driver Tailgating (SUV in Rear Mirror / Adjacent Lane Pass)
            val passProgress = (t * 1.3f).coerceIn(0f, 1f)
            val suvX = width * 0.28f
            val suvY = height * (0.85f - passProgress * 0.55f)
            drawRoundRect(color = Color(0xFF111111), topLeft = Offset(suvX - 12f, suvY - 16f), size = Size(24f, 32f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            drawCircle(color = Color(0xFFFFFDE7), radius = 5f, center = Offset(suvX - 8f, suvY - 14f))
            drawCircle(color = Color(0xFFFFFDE7), radius = 5f, center = Offset(suvX + 8f, suvY - 14f))
        }

        18 -> {
            // 18 — Sudden Pedestrian from Behind Passenger Jeepney
            val jeepX = width * 0.68f
            val jeepY = hazardY - 14f
            drawRoundRect(color = Color(0xFFE67E22), topLeft = Offset(jeepX, jeepY), size = Size(width * 0.24f, height * 0.22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
            drawRect(color = PureWhite, topLeft = Offset(jeepX + 4f, jeepY + 6f), size = Size(width * 0.22f, 10f))
            val pedX = jeepX - 8f - ((t * 2f).coerceAtMost(1f) * 16f)
            val pedY = hazardY + 6f
            drawCircle(color = Color(0xFF1E272E), radius = 6f, center = Offset(pedX, pedY - 16f))
            drawRoundRect(color = Color(0xFFE74C3C), topLeft = Offset(pedX - 4f, pedY - 10f), size = Size(8f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
        }

        19 -> {
            // 19 — Tire Blowout / Vehicle Problem (Coasting to Shoulder with Hazards)
            val debrisX = width * 0.44f
            val debrisY = hazardY + 12f
            drawOval(color = Color(0xFF111111), topLeft = Offset(debrisX, debrisY), size = Size(14f, 6f))
            drawOval(color = Color(0xFF111111), topLeft = Offset(debrisX + 16f, debrisY + 4f), size = Size(10f, 5f))
        }

        20 -> {
            // 20 — Complex Multi-Hazard (Rain + Tricycle + Jeepney + Umbrella Pedestrian)
            val rainShift = (t * 22f) % 1f
            for (i in 0..16) {
                val rx = width * ((i * 0.07f + rainShift * 0.05f) % 1f)
                val ry = height * ((i * 0.10f + rainShift) % 1f)
                drawLine(color = Color(0xFF81D4FA).copy(alpha = 0.60f), start = Offset(rx, ry), end = Offset(rx - 6f, ry + 16f), strokeWidth = 1.5f)
            }
            // Jeepney on right curb
            val jX = width * 0.72f
            val jY = hazardY - 10f
            drawRoundRect(color = Color(0xFFE67E22), topLeft = Offset(jX, jY), size = Size(width * 0.20f, height * 0.18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
            // Pedestrian with umbrella crossing
            val pedX = width * 0.46f
            val pedY = hazardY + 8f
            drawArc(color = Color(0xFF9C27B0), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(pedX - 10f, pedY - 24f), size = Size(20f, 12f))
            drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(pedX - 3f, pedY - 12f), size = Size(6f, 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
        }

        else -> {
            // Fallback Hazard
            drawRect(color = PureWhite, topLeft = Offset(width * 0.25f, hazardY + 10f), size = Size(width * 0.50f, 6f))
            drawCircle(color = AmberYellow, radius = 9f, center = Offset(width * 0.50f, hazardY))
        }
    }

    // 3. Projected Green Safe Buffer Zone on Asphalt (Ahead of our car)
    if (isBraking) {
        val bufferTopY = hazardY + 16f
        val bufferBottomY = height * 0.64f
        val bufferPath = Path().apply {
            moveTo(width * 0.30f, bufferTopY)
            lineTo(width * 0.70f, bufferTopY)
            lineTo(width * 0.82f, bufferBottomY)
            lineTo(width * 0.18f, bufferBottomY)
            close()
        }
        drawPath(bufferPath, color = EmeraldGreen.copy(alpha = 0.22f))
        drawPath(bufferPath, color = EmeraldGreen.copy(alpha = 0.80f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f))
        drawLine(color = EmeraldGreen, start = Offset(width * 0.28f, bufferTopY), end = Offset(width * 0.72f, bufferTopY), strokeWidth = 3.5f)
    }

    // 4. Third-Person Learner Vehicle (Seen From Behind / Elevated Chase Cam)
    val lateralShift = if (scenarioNumber == 7 || scenarioNumber == 14 || scenarioNumber == 17 || scenarioNumber == 19) (t * 0.18f).coerceAtMost(0.18f) else 0f
    val carCenterX = width * (0.50f + lateralShift)
    val carCenterY = if (t >= 0.75f) height * 0.74f else height * (0.76f - (t * 0.02f))

    val carW = width * 0.34f
    val carH = height * 0.22f
    val carLeft = carCenterX - carW / 2f
    val carTop = carCenterY - carH / 2f

    // A. Ground Shadow
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(carLeft + 6f, carTop + carH * 0.86f),
        size = Size(carW - 12f, 16f)
    )

    // B. Rear Rubber Tires
    val tireW = carW * 0.16f
    val tireH = carH * 0.40f
    drawRoundRect(
        color = Color(0xFF111111),
        topLeft = Offset(carLeft + 6f, carTop + carH * 0.58f),
        size = Size(tireW, tireH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = Color(0xFF111111),
        topLeft = Offset(carLeft + carW - 6f - tireW, carTop + carH * 0.58f),
        size = Size(tireW, tireH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )

    // C. Aerodynamic Side Mirrors
    drawRoundRect(
        color = Color(0xFF1C3761),
        topLeft = Offset(carLeft - 8f, carTop + carH * 0.28f),
        size = Size(9f, 13f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = Color(0xFF1C3761),
        topLeft = Offset(carLeft + carW - 1f, carTop + carH * 0.28f),
        size = Size(9f, 13f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
    )

    // D. Main Bumper & Lower Body (Metallic Navy Blue Sedan)
    drawRoundRect(
        color = Color(0xFF1C3761),
        topLeft = Offset(carLeft, carTop + carH * 0.32f),
        size = Size(carW, carH * 0.62f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
    )

    // Dark Bumper Lip & Diffuser
    drawRoundRect(
        color = Color(0xFF17243A),
        topLeft = Offset(carLeft + 8f, carTop + carH * 0.70f),
        size = Size(carW - 16f, carH * 0.24f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
    )

    // Twin Exhaust Tips
    drawCircle(color = Color(0xFFB0BEC5), radius = 3.5f, center = Offset(carLeft + 18f, carTop + carH * 0.85f))
    drawCircle(color = Color(0xFFB0BEC5), radius = 3.5f, center = Offset(carLeft + carW - 18f, carTop + carH * 0.85f))

    // Philippine License Plate (Centered on Bumper)
    val plateW = carW * 0.34f
    val plateH = carH * 0.18f
    val plateLeft = carCenterX - plateW / 2f
    val plateTop = carTop + carH * 0.68f
    drawRoundRect(
        color = PureWhite,
        topLeft = Offset(plateLeft, plateTop),
        size = Size(plateW, plateH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = EmeraldGreen,
        topLeft = Offset(plateLeft, plateTop),
        size = Size(plateW, plateH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
    )
    drawRect(
        color = EmeraldGreen,
        topLeft = Offset(plateLeft + plateW * 0.25f, plateTop + plateH * 0.40f),
        size = Size(plateW * 0.50f, 3.5f)
    )

    // E. Upper Cabin & Rear Windshield
    val cabinW = carW * 0.76f
    val cabinH = carH * 0.42f
    val cabinLeft = carCenterX - cabinW / 2f
    drawRoundRect(
        color = Color(0xFF10264A),
        topLeft = Offset(cabinLeft, carTop),
        size = Size(cabinW, cabinH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
    )

    // Dark Tinted Rear Glass
    val glassW = cabinW * 0.82f
    val glassH = cabinH * 0.68f
    val glassLeft = carCenterX - glassW / 2f
    val glassTop = carTop + cabinH * 0.16f
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(glassLeft, glassTop),
        size = Size(glassW, glassH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
    )
    // Defogger grid lines
    drawLine(color = Color(0x55FF9800), start = Offset(glassLeft + 4f, glassTop + glassH * 0.35f), end = Offset(glassLeft + glassW - 4f, glassTop + glassH * 0.35f), strokeWidth = 1f)
    drawLine(color = Color(0x55FF9800), start = Offset(glassLeft + 4f, glassTop + glassH * 0.65f), end = Offset(glassLeft + glassW - 4f, glassTop + glassH * 0.65f), strokeWidth = 1f)

    // F. DYNAMIC ACTIVE BRAKE TAILLIGHTS
    val tlW = carW * 0.22f
    val tlH = carH * 0.20f
    val tlLeft = carLeft + 5f
    val tlRight = carLeft + carW - 5f - tlW
    val tlTop = carTop + carH * 0.38f
    val chmslW = carW * 0.24f
    val chmslH = 4.5f
    val chmslLeft = carCenterX - chmslW / 2f
    val chmslTop = glassTop + 2f

    val isBlinking = (scenarioNumber == 7 || scenarioNumber == 14 || scenarioNumber == 17 || scenarioNumber == 19) && ((t * 6f).toInt() % 2 == 0)

    if (isBraking) {
        // Glowing Brake Light Halos (Radial illumination)
        drawCircle(color = Color(0x55FF1744), radius = 24f, center = Offset(tlLeft + tlW / 2f, tlTop + tlH / 2f))
        drawCircle(color = Color(0x55FF1744), radius = 24f, center = Offset(tlRight + tlW / 2f, tlTop + tlH / 2f))
        drawOval(color = Color(0x66FF1744), topLeft = Offset(chmslLeft - 8f, chmslTop - 6f), size = Size(chmslW + 16f, 16f))

        // Neon Red Taillights
        drawRoundRect(color = TrafficRed, topLeft = Offset(tlLeft, tlTop), size = Size(tlW, tlH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
        drawRoundRect(color = TrafficRed, topLeft = Offset(tlRight, tlTop), size = Size(tlW, tlH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
        drawRoundRect(color = TrafficRed, topLeft = Offset(chmslLeft, chmslTop), size = Size(chmslW, chmslH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))

        // White-hot center filament
        drawRoundRect(color = Color(0xFFFFCDD2), topLeft = Offset(tlLeft + 3f, tlTop + 3f), size = Size(tlW - 6f, tlH - 6f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
        drawRoundRect(color = Color(0xFFFFCDD2), topLeft = Offset(tlRight + 3f, tlTop + 3f), size = Size(tlW - 6f, tlH - 6f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
    } else {
        // Cruising: Subtle Ruby Red Parking Lights
        drawRoundRect(color = Color(0xFF8B0000), topLeft = Offset(tlLeft, tlTop), size = Size(tlW, tlH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
        drawRoundRect(color = Color(0xFF8B0000), topLeft = Offset(tlRight, tlTop), size = Size(tlW, tlH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
        drawRoundRect(color = Color(0xFF8B0000), topLeft = Offset(chmslLeft, chmslTop), size = Size(chmslW, chmslH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
    }

    // Hazard / Turn Blinkers (Amber)
    if (isBlinking) {
        drawCircle(color = Color(0xFFFFAB00), radius = 8f, center = Offset(tlRight + tlW - 3f, tlTop + tlH / 2f))
        if (scenarioNumber == 19) {
            drawCircle(color = Color(0xFFFFAB00), radius = 8f, center = Offset(tlLeft + 3f, tlTop + tlH / 2f))
        }
    }
}

@Composable
private fun SimulationCompleteView(
    score: Int,
    total: Int,
    incorrectScenarios: List<SimulationScenario>,
    isFilipino: Boolean = false,
    onRetake: () -> Unit,
    onReturnHome: () -> Unit
) {
    val accuracyPercent = if (total > 0) ((score.toFloat() / total.toFloat()) * 100).toInt() else 0

    val (performanceLevel, performanceColor, performanceIcon) = when {
        accuracyPercent >= 90 -> Triple(if (isFilipino) "Napakahusay" else "Excellent", EmeraldGreen, "🏆")
        accuracyPercent >= 75 -> Triple(if (isFilipino) "Mahusay" else "Good", BadgeGold, "🌟")
        accuracyPercent >= 50 -> Triple(if (isFilipino) "Kailangan Pang Pagbutihin" else "Needs Improvement", AmberYellow, "⚠️")
        else -> Triple(if (isFilipino) "Kailangan ng Pagsasanay" else "Needs More Practice", TrafficRed, "🔄")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Badge Icon
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(performanceColor.copy(alpha = 0.15f))
                .border(2.dp, performanceColor.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = performanceIcon, fontSize = 38.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = if (isFilipino) "TAPOS NA ANG SIMULATION" else "SIMULATION COMPLETE",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = if (isFilipino) "Pagsusuri sa Pagmamaneho at Kaligtasan sa Kalsada" else "AI Road Safety & Driver Decision Assessment",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Summary Score Card
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$score / $total",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = performanceColor
                )
                Text(
                    text = if (isFilipino) "$accuracyPercent% Kawastuhan · Antas: $performanceLevel" else "$accuracyPercent% Accuracy · Level: $performanceLevel",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = performanceColor
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    MetricItem(label = if (isFilipino) "Tama" else "Correct", value = "$score", color = EmeraldGreen)
                    MetricItem(label = if (isFilipino) "Mali" else "Incorrect", value = "${total - score}", color = TrafficRed)
                    MetricItem(label = if (isFilipino) "Kabuuan" else "Total Scenarios", value = "$total", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // AI Recommendations based on failed scenarios
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Coach",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isFilipino) "MGA REKOMENDASYON NG AI COACH" else "AI COACH RECOMMENDATIONS",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (incorrectScenarios.isEmpty()) {
                    Text(
                        text = if (isFilipino) {
                            "Napakahusay na pagganap! Naipamalas mo ang kahusayan sa mga batas trapiko ng Pilipinas, pag-iwas sa panganib, at ligtas na pagmamaneho sa lahat ng 20 senaryo."
                        } else {
                            "Outstanding performance! You demonstrated mastery of Philippine road safety laws, hazard anticipation, and defensive decision-making in all 20 scenarios."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    val topics = incorrectScenarios.map { it.topicTag }.filter { it.isNotBlank() }.distinct()
                    Text(
                        text = if (isFilipino) {
                            "Batay sa iyong mga desisyon, inirerekomenda ang karagdagang pag-aaral sa mga sumusunod na paksa:"
                        } else {
                            "Based on your decision patterns, you may need additional review in the following areas:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    topics.forEach { topic ->
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(text = "• ", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(text = topic, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        AppButton(
            text = if (isFilipino) "Ulitin ang Simulation" else "Retake Simulation",
            onClick = onRetake,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))

        AppOutlinedButton(
            text = if (isFilipino) "Bumalik sa Dashboard" else "Return to Dashboard",
            onClick = onReturnHome,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun MetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * VisualSimulationScene draws realistic, educational driver-perspective road scene illustrations
 * for each of the 20 Philippine road scenarios using custom Jetpack Compose Canvas graphics.
 */
@Composable
fun VisualSimulationScene(
    scenarioNumber: Int,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            when (scenarioNumber) {
                1 -> drawPedestrianCrossingScene(width, height)
                2 -> drawChangingTrafficLightScene(width, height)
                3 -> drawMotorcycleBlindSpotScene(width, height)
                4 -> drawSuddenBrakingScene(width, height)
                5 -> drawHeavyRainScene(width, height)
                6 -> drawRoadObstructionScene(width, height)
                7 -> drawEmergencyVehicleScene(width, height)
                8 -> drawUnsafeOvertakingScene(width, height)
                9 -> drawSchoolZoneScene(width, height)
                10 -> drawMotorcycleTrafficScene(width, height)
                11 -> drawIntersectionConflictScene(width, height)
                12 -> drawNightDrivingScene(width, height)
                13 -> drawDistractedDrivingScene(width, height)
                14 -> drawFatiguedDrivingScene(width, height)
                15 -> drawTrafficSignScene(width, height)
                16 -> drawSlipperyRoadScene(width, height)
                17 -> drawAggressiveDriverScene(width, height)
                18 -> drawSuddenPedestrianHazardScene(width, height)
                19 -> drawVehicleTireProblemScene(width, height)
                else -> drawComplexMultiHazardScene(width, height)
            }
        }

        // Educational Overlay Badge: Perspective & Context
        Surface(
            shape = RoundedCornerShape(bottomEnd = 10.dp),
            color = Color.Black.copy(alpha = 0.75f),
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Visibility,
                    contentDescription = null,
                    tint = BadgeGold,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "REALISTIC DRIVER VIEW • SCENARIO ${String.format(Locale.US, "%02d", scenarioNumber)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = PureWhite
                )
            }
        }
    }
}

// -------------------------------------------------------------
// REALISTIC SCENE DRAWING FUNCTIONS (High-Fidelity Driver POV)
// -------------------------------------------------------------

private fun DrawScope.drawCommonRoadBase(
    width: Float,
    height: Float,
    skyGradient: List<Color> = listOf(Color(0xFF1E88E5), Color(0xFF90CAF9)),
    groundColor: Color = Color(0xFF2E7D32),
    roadColorTop: Color = Color(0xFF37474F),
    roadColorBottom: Color = Color(0xFF21272E),
    drawDashboard: Boolean = true
) {
    val horizonY = height * 0.40f

    // 1. Realistic Sky with Atmospheric Gradient
    drawRect(
        brush = Brush.verticalGradient(skyGradient, startY = 0f, endY = horizonY),
        size = Size(width, horizonY)
    )

    // Distant mountain layers on horizon
    val mountainPath1 = Path().apply {
        moveTo(0f, horizonY)
        lineTo(width * 0.15f, horizonY - 24f)
        lineTo(width * 0.35f, horizonY - 14f)
        lineTo(width * 0.55f, horizonY - 28f)
        lineTo(width * 0.75f, horizonY - 16f)
        lineTo(width, horizonY - 22f)
        lineTo(width, horizonY)
        close()
    }
    drawPath(mountainPath1, color = Color(0xFF1B5E20).copy(alpha = 0.35f))

    val mountainPath2 = Path().apply {
        moveTo(0f, horizonY)
        lineTo(width * 0.22f, horizonY - 16f)
        lineTo(width * 0.45f, horizonY - 8f)
        lineTo(width * 0.68f, horizonY - 18f)
        lineTo(width * 0.88f, horizonY - 10f)
        lineTo(width, horizonY - 14f)
        lineTo(width, horizonY)
        close()
    }
    drawPath(mountainPath2, color = Color(0xFF2E7D32).copy(alpha = 0.55f))

    // Distant utility poles & power lines along horizon
    for (i in 0..4) {
        val px = width * (0.06f + i * 0.22f)
        drawLine(color = Color(0xFF455A64), start = Offset(px, horizonY - 32f), end = Offset(px, horizonY), strokeWidth = 2f)
        drawLine(color = Color(0xFF455A64), start = Offset(px - 7f, horizonY - 26f), end = Offset(px + 7f, horizonY - 26f), strokeWidth = 2f)
        if (i < 4) {
            val nextPx = width * (0.06f + (i + 1) * 0.22f)
            drawLine(color = Color(0x66455A64), start = Offset(px, horizonY - 26f), end = Offset(nextPx, horizonY - 26f), strokeWidth = 1f)
        }
    }

    // 2. Roadside Ground / Sidewalks
    drawRect(
        color = groundColor,
        topLeft = Offset(0f, horizonY),
        size = Size(width, height - horizonY)
    )

    // Sidewalks on left and right with concrete bevel
    val swLeft = Path().apply {
        moveTo(width * 0.28f, horizonY)
        lineTo(width * 0.36f, horizonY)
        lineTo(-width * 0.10f, height)
        lineTo(-width * 0.28f, height)
        close()
    }
    drawPath(swLeft, color = Color(0xFF78909C))

    val swRight = Path().apply {
        moveTo(width * 0.64f, horizonY)
        lineTo(width * 0.72f, horizonY)
        lineTo(width * 1.28f, height)
        lineTo(width * 1.10f, height)
        close()
    }
    drawPath(swRight, color = Color(0xFF78909C))

    // 3. Multi-Lane Asphalt Road with Perspective Gradient
    val roadLeftTop = width * 0.36f
    val roadRightTop = width * 0.64f
    val roadLeftBottom = -width * 0.10f
    val roadRightBottom = width * 1.10f

    val roadPath = Path().apply {
        moveTo(roadLeftTop, horizonY)
        lineTo(roadRightTop, horizonY)
        lineTo(roadRightBottom, height)
        lineTo(roadLeftBottom, height)
        close()
    }
    drawPath(
        roadPath,
        brush = Brush.verticalGradient(listOf(roadColorTop, roadColorBottom), startY = horizonY, endY = height)
    )

    // Alternating Curbs (Red and White safety curb markers)
    drawLine(color = Color(0xFFD32F2F), start = Offset(roadLeftTop, horizonY), end = Offset(roadLeftBottom, height), strokeWidth = 4f)
    drawLine(color = PureWhite, start = Offset(roadLeftTop + 4f, horizonY), end = Offset(roadLeftBottom + 12f, height), strokeWidth = 2.5f)
    drawLine(color = Color(0xFFD32F2F), start = Offset(roadRightTop, horizonY), end = Offset(roadRightBottom, height), strokeWidth = 4f)
    drawLine(color = PureWhite, start = Offset(roadRightTop - 4f, horizonY), end = Offset(roadRightBottom - 12f, height), strokeWidth = 2.5f)

    // Broken yellow center divider line
    val strokeWidth = 3.5f
    val steps = 6
    for (i in 0 until steps) {
        val t1 = (i.toFloat() + 0.15f) / steps.toFloat()
        val t2 = (i.toFloat() + 0.75f) / steps.toFloat()
        val y1 = horizonY + (height - horizonY) * t1
        val y2 = horizonY + (height - horizonY) * t2
        val x1 = width * 0.50f
        val x2 = width * 0.50f
        drawLine(
            color = Color(0xFFF1C40F),
            start = Offset(x1, y1),
            end = Offset(x2, y2),
            strokeWidth = strokeWidth * (1f + t1 * 2.8f)
        )
    }

    // 4. Sleek Modern Vehicle Cockpit Dashboard & Cowl in Foreground
    if (drawDashboard) {
        val dashY = height * 0.88f
        val dashPath = Path().apply {
            moveTo(0f, height)
            lineTo(0f, dashY + 12f)
            cubicTo(width * 0.25f, dashY - 6f, width * 0.75f, dashY - 6f, width, dashY + 12f)
            lineTo(width, height)
            close()
        }
        drawPath(
            dashPath,
            brush = Brush.verticalGradient(listOf(Color(0xFF263238), Color(0xFF101720)), startY = dashY - 6f, endY = height)
        )
        // Dashboard cowl highlight line
        drawPath(
            dashPath,
            color = Color(0xFF455A64),
            style = Stroke(width = 2f)
        )
        // Center defroster vents
        drawLine(color = Color(0xFF1E272E), start = Offset(width * 0.38f, dashY + 10f), end = Offset(width * 0.62f, dashY + 10f), strokeWidth = 2.5f)
        // Steering wheel top curve arc centered in driver's view
        drawArc(
            color = Color(0xFF101720),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(width * 0.16f, dashY - 14f),
            size = Size(width * 0.34f, width * 0.34f),
            style = Stroke(width = 10f)
        )
        drawArc(
            color = Color(0xFF37474F),
            startAngle = 195f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(width * 0.16f, dashY - 14f),
            size = Size(width * 0.34f, width * 0.34f),
            style = Stroke(width = 2f)
        )
    }
}

// 01 — Pedestrian Crossing (Realistic Zebra Crosswalk, Pedestrian, and Crossing Sign)
private fun DrawScope.drawPedestrianCrossingScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // Zebra crosswalk stripes in true perspective
    val stripeY = height * 0.62f
    val stripeHeight = height * 0.12f
    for (i in 0..6) {
        val tLeft = (0.22f + i * 0.08f)
        val tRight = tLeft + 0.05f
        val x1 = width * (tLeft * 0.8f + 0.10f)
        val x2 = width * (tRight * 0.8f + 0.10f)
        val x3 = width * (tRight * 1.15f - 0.08f)
        val x4 = width * (tLeft * 1.15f - 0.08f)

        val stripePath = Path().apply {
            moveTo(x1, stripeY)
            lineTo(x2, stripeY)
            lineTo(x3, stripeY + stripeHeight)
            lineTo(x4, stripeY + stripeHeight)
            close()
        }
        drawPath(stripePath, color = PureWhite)
    }

    // Solid White Stop Line ahead of crosswalk
    drawRect(color = PureWhite, topLeft = Offset(width * 0.16f, stripeY + stripeHeight + 6f), size = Size(width * 0.68f, 7f))

    // Realistic Pedestrian crossing from right
    val pedX = width * 0.72f
    val pedY = stripeY + stripeHeight * 0.35f

    // Shadow
    drawOval(color = Color(0x66000000), topLeft = Offset(pedX - 12f, pedY + 22f), size = Size(24f, 8f))
    // Legs walking
    drawLine(color = Color(0xFF1E272E), start = Offset(pedX - 3f, pedY + 5f), end = Offset(pedX - 8f, pedY + 24f), strokeWidth = 3.5f)
    drawLine(color = Color(0xFF1E272E), start = Offset(pedX + 3f, pedY + 5f), end = Offset(pedX + 6f, pedY + 22f), strokeWidth = 3.5f)
    // Torso (Maroon Polo)
    drawRoundRect(color = Color(0xFFC0392B), topLeft = Offset(pedX - 7f, pedY - 14f), size = Size(14f, 20f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
    // Arms in walking motion
    drawLine(color = Color(0xFFC0392B), start = Offset(pedX - 5f, pedY - 10f), end = Offset(pedX - 12f, pedY + 4f), strokeWidth = 3f)
    drawLine(color = Color(0xFFC0392B), start = Offset(pedX + 5f, pedY - 10f), end = Offset(pedX + 11f, pedY + 2f), strokeWidth = 3f)
    // Head with dark hair
    drawCircle(color = Color(0xFFD7CCC8), radius = 6.5f, center = Offset(pedX, pedY - 21f))
    drawArc(color = Color(0xFF2C3E50), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(pedX - 7f, pedY - 28f), size = Size(14f, 12f))

    // DPWH Pedestrian Crossing Roadside Sign
    val signPoleX = width * 0.86f
    drawRect(color = Color(0xFF78909C), topLeft = Offset(signPoleX, horizonY - 10f), size = Size(4f, 55f))
    val signDiamond = Path().apply {
        moveTo(signPoleX + 2f, horizonY - 32f)
        lineTo(signPoleX + 18f, horizonY - 16f)
        lineTo(signPoleX + 2f, horizonY)
        lineTo(signPoleX - 14f, horizonY - 16f)
        close()
    }
    drawPath(signDiamond, color = Color(0xFFF1C40F))
    drawPath(signDiamond, color = Color(0xFF111111), style = Stroke(width = 1.5f))
}

// 02 — Changing Traffic Light (Overhead Cantilever Gantry with Glowing Amber Light)
private fun DrawScope.drawChangingTrafficLightScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // Heavy Gantry Cantilever Frame
    val poleX = width * 0.70f
    drawRect(color = Color(0xFF37474F), topLeft = Offset(poleX, horizonY - 60f), size = Size(8f, 95f))
    drawRect(color = Color(0xFF37474F), topLeft = Offset(width * 0.36f, horizonY - 66f), size = Size(width * 0.36f, 8f))
    drawLine(color = Color(0xFF546E7A), start = Offset(poleX, horizonY - 40f), end = Offset(width * 0.55f, horizonY - 66f), strokeWidth = 3f)

    // Traffic Signal Box with Sun Visors
    val boxX = width * 0.45f
    val boxY = horizonY - 92f
    val boxW = 34f
    val boxH = 74f
    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(boxX, boxY), size = Size(boxW, boxH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawRoundRect(color = Color(0xFF37474F), topLeft = Offset(boxX, boxY), size = Size(boxW, boxH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f), style = Stroke(width = 1.5f))

    // Red Aspect (Off)
    drawArc(color = Color(0xFF263238), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(boxX + 7f, boxY + 7f), size = Size(20f, 10f), style = Stroke(width = 2.5f))
    drawCircle(color = Color(0xFF4A1010), radius = 7.5f, center = Offset(boxX + 17f, boxY + 18f))

    // Amber Aspect (GLOWING WARM YELLOW WITH BLOOM)
    drawArc(color = Color(0xFF263238), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(boxX + 7f, boxY + 28f), size = Size(20f, 10f), style = Stroke(width = 2.5f))
    drawCircle(color = Color(0x44FFB300), radius = 22f, center = Offset(boxX + 17f, boxY + 39f))
    drawCircle(color = Color(0x88FFB300), radius = 13f, center = Offset(boxX + 17f, boxY + 39f))
    drawCircle(color = Color(0xFFFFB300), radius = 8f, center = Offset(boxX + 17f, boxY + 39f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 4f, center = Offset(boxX + 17f, boxY + 39f))

    // Green Aspect (Off)
    drawArc(color = Color(0xFF263238), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(boxX + 7f, boxY + 49f), size = Size(20f, 10f), style = Stroke(width = 2.5f))
    drawCircle(color = Color(0xFF0B3B18), radius = 7.5f, center = Offset(boxX + 17f, boxY + 60f))

    // Stop Line on Road
    drawRect(color = PureWhite, topLeft = Offset(width * 0.18f, height * 0.72f), size = Size(width * 0.64f, 8f))
}

// 03 — Motorcycle Blind Spot (Realistic Car Door & Left Wing Side Mirror with Reflected Rider)
private fun DrawScope.drawMotorcycleBlindSpotScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)

    // Left A-Pillar and Door Window Frame
    val aPillar = Path().apply {
        moveTo(0f, 0f)
        lineTo(width * 0.12f, 0f)
        lineTo(width * 0.22f, height * 0.70f)
        lineTo(0f, height * 0.70f)
        close()
    }
    drawPath(aPillar, color = Color(0xFF10264A))

    // Left Wing Mirror Housing
    val mirW = width * 0.38f
    val mirH = height * 0.52f
    val mirX = width * 0.05f
    val mirY = height * 0.28f

    // Mirror Mounting Arm from Door
    drawRoundRect(color = Color(0xFF1C3761), topLeft = Offset(0f, mirY + mirH * 0.40f), size = Size(mirX + 12f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))

    // Mirror Casing Outer Shell
    drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(mirX - 8f, mirY - 8f), size = Size(mirW + 16f, mirH + 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(20f, 20f))
    drawRoundRect(color = Color(0xFF10264A), topLeft = Offset(mirX - 6f, mirY - 6f), size = Size(mirW + 12f, mirH + 12f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))

    // Reflective Mirror Glass (Sky & Road Reflection)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF81D4FA), Color(0xFF37474F)), startY = mirY, endY = mirY + mirH),
        topLeft = Offset(mirX, mirY),
        size = Size(mirW, mirH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
    )

    // Reflected Road Horizon in Mirror
    val mirHorizon = mirY + mirH * 0.45f
    drawLine(color = Color(0xFFCFD8DC), start = Offset(mirX, mirHorizon), end = Offset(mirX + mirW, mirHorizon), strokeWidth = 2f)

    // Approaching Motorcycle reflected inside mirror glass
    val mcX = mirX + mirW * 0.52f
    val mcY = mirY + mirH * 0.55f

    // Headlight glowing in mirror
    drawCircle(color = Color(0x66FFF59D), radius = 24f, center = Offset(mcX, mcY + 12f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 12f, center = Offset(mcX, mcY + 12f))
    drawCircle(color = PureWhite, radius = 6f, center = Offset(mcX, mcY + 12f))

    // Red Motorcycle Fairing & Handlebars
    drawRoundRect(color = Color(0xFFC0392B), topLeft = Offset(mcX - 16f, mcY - 6f), size = Size(32f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
    drawLine(color = Color(0xFF111111), start = Offset(mcX - 22f, mcY - 8f), end = Offset(mcX + 22f, mcY - 8f), strokeWidth = 3f)

    // Rider Helmet with dark visor
    drawCircle(color = Color(0xFF2C3E50), radius = 13f, center = Offset(mcX, mcY - 24f))
    drawRoundRect(color = Color(0xFF111111), topLeft = Offset(mcX - 9f, mcY - 26f), size = Size(18f, 8f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))

    // Blinking Turn Signal Arrow on Driver Dashboard
    drawRoundRect(color = Color(0xFF00E676), topLeft = Offset(width * 0.44f, height * 0.85f), size = Size(28f, 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
}

// 04 — Sudden Braking (Leading Red Sedan with Glowing Neon Brake Lights & Skid Marks)
private fun DrawScope.drawSuddenBrakingScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)

    val carW = width * 0.40f
    val carH = height * 0.30f
    val carX = (width - carW) / 2f
    val carY = height * 0.42f

    // Dual Black Skid Marks behind lead vehicle's tires
    drawLine(color = Color(0xAA111111), start = Offset(carX + 16f, height * 0.76f), end = Offset(carX + 16f, carY + carH * 0.80f), strokeWidth = 8f)
    drawLine(color = Color(0xAA111111), start = Offset(carX + carW - 16f, height * 0.76f), end = Offset(carX + carW - 16f, carY + carH * 0.80f), strokeWidth = 8f)

    // Ground Shadow
    drawOval(color = Color(0x77000000), topLeft = Offset(carX + 8f, carY + carH * 0.82f), size = Size(carW - 16f, 18f))

    // Rear Bumper & Main Body (Metallic Crimson Red Sedan)
    drawRoundRect(color = Color(0xFFC0392B), topLeft = Offset(carX, carY + carH * 0.30f), size = Size(carW, carH * 0.65f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f))
    // Lower Bumper Diffuser
    drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(carX + 10f, carY + carH * 0.72f), size = Size(carW - 20f, carH * 0.22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))

    // Dagami Philippine License Plate
    drawRoundRect(color = PureWhite, topLeft = Offset(carX + carW * 0.32f, carY + carH * 0.70f), size = Size(carW * 0.36f, carH * 0.18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))

    // Rear Windshield with Defogger Lines
    val glassW = carW * 0.76f
    val glassH = carH * 0.42f
    val glassX = carX + (carW - glassW) / 2f
    val glassY = carY + carH * 0.05f
    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(glassX, glassY), size = Size(glassW, glassH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
    drawLine(color = Color(0x55FF9800), start = Offset(glassX + 6f, glassY + glassH * 0.40f), end = Offset(glassX + glassW - 6f, glassY + glassH * 0.40f), strokeWidth = 1f)
    drawLine(color = Color(0x55FF9800), start = Offset(glassX + 6f, glassY + glassH * 0.70f), end = Offset(glassX + glassW - 6f, glassY + glassH * 0.70f), strokeWidth = 1f)

    // INTENSE NEON RED BRAKE LIGHTS (High-Mount + Dual Taillights with Radial Flares)
    val tlW = carW * 0.22f
    val tlH = carH * 0.18f
    val tlY = carY + carH * 0.38f

    // Center High Mount Stop Lamp (CHMSL)
    drawRoundRect(color = TrafficRed, topLeft = Offset(carX + carW * 0.36f, glassY + 2f), size = Size(carW * 0.28f, 6f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
    drawOval(color = Color(0x66FF1744), topLeft = Offset(carX + carW * 0.32f, glassY - 4f), size = Size(carW * 0.36f, 18f))

    // Left Taillight
    drawCircle(color = Color(0x55FF1744), radius = 28f, center = Offset(carX + 6f + tlW / 2f, tlY + tlH / 2f))
    drawRoundRect(color = TrafficRed, topLeft = Offset(carX + 6f, tlY), size = Size(tlW, tlH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawRoundRect(color = Color(0xFFFFCDD2), topLeft = Offset(carX + 9f, tlY + 3f), size = Size(tlW - 6f, tlH - 6f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))

    // Right Taillight
    drawCircle(color = Color(0x55FF1744), radius = 28f, center = Offset(carX + carW - 6f - tlW / 2f, tlY + tlH / 2f))
    drawRoundRect(color = TrafficRed, topLeft = Offset(carX + carW - 6f - tlW, tlY), size = Size(tlW, tlH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawRoundRect(color = Color(0xFFFFCDD2), topLeft = Offset(carX + carW - tlW - 3f, tlY + 3f), size = Size(tlW - 6f, tlH - 6f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
}

// 05 — Heavy Rain (Stormy Skies, Water Sheen, Raindrops, and Windshield Wipers)
private fun DrawScope.drawHeavyRainScene(width: Float, height: Float) {
    drawCommonRoadBase(
        width, height,
        skyGradient = listOf(Color(0xFF263238), Color(0xFF37474F)),
        groundColor = Color(0xFF1B3022),
        roadColorTop = Color(0xFF1E272E),
        roadColorBottom = Color(0xFF12171B)
    )

    // Wet Asphalt Reflection Sheen
    drawOval(
        brush = Brush.radialGradient(listOf(Color(0x5590A4AE), Color(0x0090A4AE)), center = Offset(width * 0.50f, height * 0.65f), radius = width * 0.35f),
        topLeft = Offset(width * 0.20f, height * 0.52f),
        size = Size(width * 0.60f, height * 0.25f)
    )

    // Diagonal Falling Rain Streaks
    for (i in 0..45) {
        val rx = (i * 31) % width.toInt()
        val ry = (i * 41) % height.toInt()
        drawLine(
            color = Color(0x66B0BEC5),
            start = Offset(rx.toFloat(), ry.toFloat()),
            end = Offset(rx.toFloat() - 14f, ry.toFloat() + 26f),
            strokeWidth = 1.8f
        )
    }

    // Windshield Wiper Swept Arc with Cleared Window Zone
    drawArc(
        color = Color(0x22FFFFFF),
        startAngle = 190f,
        sweepAngle = 110f,
        useCenter = true,
        topLeft = Offset(width * 0.05f, height * 0.22f),
        size = Size(width * 0.90f, height * 0.90f)
    )
    // Wiper Blade Arm
    drawLine(color = Color(0xFF111111), start = Offset(width * 0.20f, height * 0.88f), end = Offset(width * 0.65f, height * 0.38f), strokeWidth = 4.5f)
}

// 06 — Road Obstruction (High-Vis Orange Construction Drums, Cones & Stalled Truck)
private fun DrawScope.drawRoadObstructionScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // Stalled Blue Delivery Truck partially blocking right lane
    val truckX = width * 0.55f
    val truckY = height * 0.42f
    val truckW = width * 0.32f
    val truckH = height * 0.34f
    drawRoundRect(color = Color(0xFF1E88E5), topLeft = Offset(truckX, truckY), size = Size(truckW, truckH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
    drawRect(color = Color(0xFF1565C0), topLeft = Offset(truckX + 4f, truckY + 6f), size = Size(truckW - 8f, truckH * 0.40f))
    // Hazard flashers on stalled truck
    drawCircle(color = Color(0xFFFFB300), radius = 7f, center = Offset(truckX + 8f, truckY + truckH * 0.65f))
    drawCircle(color = Color(0xFFFFB300), radius = 7f, center = Offset(truckX + truckW - 8f, truckY + truckH * 0.65f))

    // High-Visibility Orange & White Traffic Cones
    val coneY = height * 0.68f
    for (i in 0..2) {
        val cx = width * (0.42f + i * 0.07f)
        val conePath = Path().apply {
            moveTo(cx, coneY - 24f)
            lineTo(cx + 12f, coneY)
            lineTo(cx - 12f, coneY)
            close()
        }
        drawPath(conePath, color = Color(0xFFFF6D00))
        drawRect(color = PureWhite, topLeft = Offset(cx - 6f, coneY - 14f), size = Size(12f, 5f))
    }

    // Oncoming car in clear left lane
    val onX = width * 0.24f
    val onY = height * 0.45f
    drawRoundRect(color = Color(0xFF90A4AE), topLeft = Offset(onX, onY), size = Size(width * 0.20f, height * 0.16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 5f, center = Offset(onX + 6f, onY + height * 0.10f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 5f, center = Offset(onX + width * 0.20f - 6f, onY + height * 0.10f))
}

// 07 — Emergency Vehicle (Center Rearview Mirror with High-Intensity Strobes & Ambulance)
private fun DrawScope.drawEmergencyVehicleScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)

    // Interior Panoramic Rearview Mirror at Top Center
    val mirW = width * 0.68f
    val mirH = height * 0.44f
    val mirX = (width - mirW) / 2f
    val mirY = 16f

    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(mirX - 8f, mirY - 8f), size = Size(mirW + 16f, mirH + 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF81D4FA), Color(0xFF37474F)), startY = mirY, endY = mirY + mirH),
        topLeft = Offset(mirX, mirY),
        size = Size(mirW, mirH),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
    )

    // Approaching Ambulance inside mirror
    val ambX = mirX + mirW * 0.28f
    val ambY = mirY + mirH * 0.26f
    val ambW = mirW * 0.44f
    val ambH = mirH * 0.62f
    drawRoundRect(color = PureWhite, topLeft = Offset(ambX, ambY), size = Size(ambW, ambH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))

    // Red Cross on Ambulance Grille
    drawRect(color = TrafficRed, topLeft = Offset(ambX + ambW / 2f - 3f, ambY + ambH * 0.40f), size = Size(6f, 18f))
    drawRect(color = TrafficRed, topLeft = Offset(ambX + ambW / 2f - 9f, ambY + ambH * 0.40f + 6f), size = Size(18f, 6f))

    // Alternating Red & Blue Strobe Lightbars
    drawCircle(color = Color(0xFFFF1744), radius = 18f, center = Offset(ambX + ambW * 0.25f, ambY - 6f))
    drawCircle(color = PureWhite, radius = 8f, center = Offset(ambX + ambW * 0.25f, ambY - 6f))
    drawCircle(color = Color(0xFF2979FF), radius = 18f, center = Offset(ambX + ambW * 0.75f, ambY - 6f))
    drawCircle(color = PureWhite, radius = 8f, center = Offset(ambX + ambW * 0.75f, ambY - 6f))
}

// 08 — Unsafe Overtaking (Double Solid Yellow Line, Mountain Curve, Tricycle & Oncoming Truck)
private fun DrawScope.drawUnsafeOvertakingScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height, groundColor = Color(0xFF1B5E20))
    val horizonY = height * 0.40f

    // Double Solid Yellow Lines (Strictly Prohibiting Overtaking)
    drawLine(color = Color(0xFFF1C40F), start = Offset(width * 0.49f, horizonY), end = Offset(width * 0.47f, height * 0.88f), strokeWidth = 5f)
    drawLine(color = Color(0xFFF1C40F), start = Offset(width * 0.52f, horizonY), end = Offset(width * 0.53f, height * 0.88f), strokeWidth = 5f)

    // Slow-moving Philippine Agricultural Tricycle ahead in right lane
    val triX = width * 0.56f
    val triY = height * 0.50f
    val triW = width * 0.26f
    val triH = height * 0.24f
    drawRoundRect(color = Color(0xFF2E7D32), topLeft = Offset(triX, triY), size = Size(triW, triH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawRect(color = Color(0xFFFFD54F), topLeft = Offset(triX, triY), size = Size(triW, 8f))
    drawCircle(color = Color(0xFF111111), radius = 12f, center = Offset(triX + triW * 0.85f, triY + triH))

    // Oncoming Large Blue Cargo Truck around blind curve
    val truckX = width * 0.32f
    val truckY = horizonY + 8f
    drawRoundRect(color = Color(0xFF1565C0), topLeft = Offset(truckX, truckY), size = Size(36f, 38f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 5f, center = Offset(truckX + 6f, truckY + 28f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 5f, center = Offset(truckX + 30f, truckY + 28f))

    // DPWH Sharp Curve Warning Sign on roadside post
    val signPoleX = width * 0.86f
    drawRect(color = Color(0xFF78909C), topLeft = Offset(signPoleX, horizonY - 10f), size = Size(4f, 50f))
    val diamond = Path().apply {
        moveTo(signPoleX + 2f, horizonY - 32f)
        lineTo(signPoleX + 18f, horizonY - 16f)
        lineTo(signPoleX + 2f, horizonY)
        lineTo(signPoleX - 14f, horizonY - 16f)
        close()
    }
    drawPath(diamond, color = Color(0xFFF1C40F))
}

// 09 — School Zone (DPWH Pentagon Sign, 20 km/h Speed Limit, School Gate & Children)
private fun DrawScope.drawSchoolZoneScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // School Zone Pentagon Warning Sign on right sidewalk
    val signX = width * 0.82f
    val signY = horizonY - 15f
    drawRect(color = Color(0xFF78909C), topLeft = Offset(signX + 14f, signY), size = Size(4f, 65f))
    val pentagon = Path().apply {
        moveTo(signX + 16f, signY - 36f)
        lineTo(signX + 36f, signY - 18f)
        lineTo(signX + 36f, signY + 12f)
        lineTo(signX - 4f, signY + 12f)
        lineTo(signX - 4f, signY - 18f)
        close()
    }
    drawPath(pentagon, color = Color(0xFFFFD600))
    drawPath(pentagon, color = Color(0xFF111111), style = Stroke(width = 1.5f))

    // Speed Limit 20 Circular Sign
    drawCircle(color = Color(0xFFD50000), radius = 17f, center = Offset(width * 0.16f, horizonY + 12f))
    drawCircle(color = PureWhite, radius = 13f, center = Offset(width * 0.16f, horizonY + 12f))

    // Elementary school perimeter fence on right sidewalk
    drawLine(color = Color(0xFF90A4AE), start = Offset(width * 0.72f, horizonY + 10f), end = Offset(width * 0.98f, height * 0.75f), strokeWidth = 3f)

    // Two school children walking on right sidewalk
    val child1X = width * 0.74f
    val childY = height * 0.62f
    drawCircle(color = Color(0xFFD7CCC8), radius = 6f, center = Offset(child1X, childY - 18f))
    drawRoundRect(color = Color(0xFF1976D2), topLeft = Offset(child1X - 5f, childY - 12f), size = Size(10f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
    drawRect(color = Color(0xFFFFB300), topLeft = Offset(child1X + 4f, childY - 10f), size = Size(5f, 10f)) // Yellow backpack

    val child2X = width * 0.78f
    drawCircle(color = Color(0xFFD7CCC8), radius = 5.5f, center = Offset(child2X, childY - 16f))
    drawRoundRect(color = Color(0xFFE91E63), topLeft = Offset(child2X - 4.5f, childY - 10.5f), size = Size(9f, 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
}

// 10 — Motorcycle Traffic (Urban Avenue with Detailed Motorcycles Filtering Left & Right)
private fun DrawScope.drawMotorcycleTrafficScene(width: Float, height: Float) {
    // Urban base with city skyline in distance
    drawCommonRoadBase(width, height, skyGradient = listOf(Color(0xFF1976D2), Color(0xFFBBDEFB)))
    val horizonY = height * 0.40f

    // Distant City Skyline Buildings
    for (i in 0..6) {
        val bx = width * (0.08f + i * 0.14f)
        val bh = 25f + (i * 17) % 35
        drawRect(color = Color(0xFF455A64), topLeft = Offset(bx, horizonY - bh), size = Size(width * 0.10f, bh))
    }

    // Distant Traffic: White delivery van in center lane
    val vanX = width * 0.44f
    val vanY = horizonY + 12f
    drawRoundRect(color = PureWhite, topLeft = Offset(vanX, vanY), size = Size(32f, 26f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))

    // LEFT MOTORCYCLE: Red Sport Bike Filtering Close in Left Lane
    val mc1X = width * 0.28f
    val mc1Y = height * 0.60f

    // Front Rubber Tire & Spoked Rim
    drawOval(color = Color(0xFF111111), topLeft = Offset(mc1X - 6f, mc1Y + 16f), size = Size(12f, 28f))
    drawOval(color = Color(0xFFB0BEC5), topLeft = Offset(mc1X - 3f, mc1Y + 20f), size = Size(6f, 20f))

    // Telescopic Front Shocks & Handlebars
    drawLine(color = Color(0xFFB0BEC5), start = Offset(mc1X - 8f, mc1Y + 8f), end = Offset(mc1X - 4f, mc1Y + 22f), strokeWidth = 3f)
    drawLine(color = Color(0xFFB0BEC5), start = Offset(mc1X + 8f, mc1Y + 8f), end = Offset(mc1X + 4f, mc1Y + 22f), strokeWidth = 3f)
    drawLine(color = Color(0xFF111111), start = Offset(mc1X - 22f, mc1Y + 4f), end = Offset(mc1X + 22f, mc1Y + 4f), strokeWidth = 4f)

    // Red Motorcycle Fairing
    drawRoundRect(color = Color(0xFFC0392B), topLeft = Offset(mc1X - 14f, mc1Y - 4f), size = Size(28f, 24f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))

    // Bright Headlight with Radial Glow
    drawCircle(color = Color(0x66FFF59D), radius = 22f, center = Offset(mc1X, mc1Y + 8f))
    drawCircle(color = Color(0xFFFFF9C4), radius = 10f, center = Offset(mc1X, mc1Y + 8f))
    drawCircle(color = PureWhite, radius = 5f, center = Offset(mc1X, mc1Y + 8f))

    // Rider in Black Riding Jacket & Helmet
    drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(mc1X - 12f, mc1Y - 20f), size = Size(24f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    drawCircle(color = Color(0xFF10264A), radius = 12f, center = Offset(mc1X, mc1Y - 32f))
    drawRoundRect(color = Color(0xFF111111), topLeft = Offset(mc1X - 9f, mc1Y - 35f), size = Size(18f, 7f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f)) // Visor

    // RIGHT MOTORCYCLE: Blue Commuter Scooter Filtering Close in Right Lane
    val mc2X = width * 0.72f
    val mc2Y = height * 0.58f

    // Front Tire
    drawOval(color = Color(0xFF111111), topLeft = Offset(mc2X - 6f, mc2Y + 14f), size = Size(12f, 26f))
    // Blue Fairing & Handlebars
    drawRoundRect(color = Color(0xFF1976D2), topLeft = Offset(mc2X - 12f, mc2Y - 2f), size = Size(24f, 20f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(5f, 5f))
    drawLine(color = Color(0xFF111111), start = Offset(mc2X - 18f, mc2Y + 2f), end = Offset(mc2X + 18f, mc2Y + 2f), strokeWidth = 3.5f)
    // Headlight
    drawCircle(color = Color(0x66FFF59D), radius = 18f, center = Offset(mc2X, mc2Y + 6f))
    drawCircle(color = PureWhite, radius = 8f, center = Offset(mc2X, mc2Y + 6f))
    // Rider with High-Vis Yellow Helmet
    drawRoundRect(color = Color(0xFF37474F), topLeft = Offset(mc2X - 10f, mc2Y - 18f), size = Size(20f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    drawCircle(color = Color(0xFFF1C40F), radius = 11f, center = Offset(mc2X, mc2Y - 30f))
    drawRoundRect(color = Color(0xFF111111), topLeft = Offset(mc2X - 8f, mc2Y - 33f), size = Size(16f, 6.5f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f, 2f))
}

// 11 — Intersection Conflict (Uncontrolled 4-Way Junction with Aggressive Cross Vehicle)
private fun DrawScope.drawIntersectionConflictScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // Cross-Street Asphalt Corridor
    drawRect(color = Color(0xFF2C3138), topLeft = Offset(0f, height * 0.48f), size = Size(width, height * 0.22f))
    drawLine(color = Color(0xFFCFD8DC), start = Offset(0f, height * 0.48f), end = Offset(width, height * 0.48f), strokeWidth = 3f)
    drawLine(color = Color(0xFFCFD8DC), start = Offset(0f, height * 0.70f), end = Offset(width, height * 0.70f), strokeWidth = 3f)

    // Stop Line on our lane
    drawRect(color = PureWhite, topLeft = Offset(width * 0.16f, height * 0.72f), size = Size(width * 0.68f, 8f))

    // Aggressive Silver Crossover SUV cutting across from right without yielding
    val suvX = width * 0.38f
    val suvY = height * 0.52f
    val suvW = width * 0.42f
    val suvH = height * 0.16f

    drawOval(color = Color(0x66000000), topLeft = Offset(suvX + 4f, suvY + suvH * 0.85f), size = Size(suvW - 8f, 12f))
    drawRoundRect(color = Color(0xFF78909C), topLeft = Offset(suvX, suvY), size = Size(suvW, suvH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))
    // Side Windows
    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(suvX + 6f, suvY + 3f), size = Size(suvW * 0.65f, suvH * 0.45f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    // Front Headlights shining left
    drawCircle(color = Color(0xFFFFF9C4), radius = 6f, center = Offset(suvX + 4f, suvY + suvH * 0.60f))
}

// 12 — Night Driving (Twin Headlight Beams, Blinding Oncoming Glare, and Unlit Shoulder Pedestrian)
private fun DrawScope.drawNightDrivingScene(width: Float, height: Float) {
    // Pitch Black Night Sky with subtle stars
    drawRect(color = Color(0xFF0A0F1D), size = Size(width, height))
    val horizonY = height * 0.40f

    // Stars
    for (i in 0..20) {
        val sx = (i * 47) % width.toInt()
        val sy = (i * 29) % (horizonY * 0.9f).toInt()
        drawCircle(color = PureWhite, radius = 1.2f, center = Offset(sx.toFloat(), sy.toFloat()))
    }

    // Twin Headlight Projection Beams on Asphalt (Warm Yellow Light Cone)
    val beamPath = Path().apply {
        moveTo(width * 0.38f, height * 0.88f)
        lineTo(width * 0.30f, horizonY + 10f)
        lineTo(width * 0.70f, horizonY + 10f)
        lineTo(width * 0.62f, height * 0.88f)
        close()
    }
    drawPath(beamPath, brush = Brush.verticalGradient(listOf(Color(0x22FFF59D), Color(0x66FFF59D)), startY = horizonY, endY = height))

    // High-visibility illuminated White Fog Line on Right Shoulder
    drawLine(color = PureWhite, start = Offset(width * 0.64f, horizonY), end = Offset(width * 1.10f, height), strokeWidth = 5f)

    // Blinding Oncoming Vehicle High Beams in opposing lane
    val onX = width * 0.36f
    val onY = horizonY + 12f
    drawCircle(color = Color(0x44FFFFFF), radius = 35f, center = Offset(onX, onY))
    drawCircle(color = Color(0x88FFF59D), radius = 20f, center = Offset(onX, onY))
    drawCircle(color = PureWhite, radius = 9f, center = Offset(onX, onY))
    drawCircle(color = Color(0x44FFFFFF), radius = 35f, center = Offset(onX + 22f, onY))
    drawCircle(color = Color(0x88FFF59D), radius = 20f, center = Offset(onX + 22f, onY))
    drawCircle(color = PureWhite, radius = 9f, center = Offset(onX + 22f, onY))

    // Unlit Pedestrian Silhouette along dark right shoulder
    val pedX = width * 0.82f
    val pedY = height * 0.66f
    drawCircle(color = Color(0xCC101720), radius = 7f, center = Offset(pedX, pedY - 18f))
    drawRoundRect(color = Color(0xCC101720), topLeft = Offset(pedX - 5f, pedY - 11f), size = Size(10f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
}

// 13 — Distracted Driving (Car Cockpit with Smartphone Mount Ringing Alert)
private fun DrawScope.drawDistractedDrivingScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)

    // Prominent Smartphone mounted on Dashboard Holder
    val phoneW = width * 0.30f
    val phoneH = height * 0.44f
    val phoneX = width * 0.60f
    val phoneY = height * 0.44f

    // Phone Mount Bracket
    drawLine(color = Color(0xFF1E272E), start = Offset(phoneX + phoneW / 2f, phoneY + phoneH), end = Offset(phoneX + phoneW / 2f, height * 0.90f), strokeWidth = 8f)

    // Phone Bezel & Screen
    drawRoundRect(color = Color(0xFF111111), topLeft = Offset(phoneX, phoneY), size = Size(phoneW, phoneH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(phoneX + 4f, phoneY + 4f), size = Size(phoneW - 8f, phoneH - 8f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))

    // Glowing Green Incoming Message Banner on Screen
    drawRoundRect(color = Color(0xFF00C853), topLeft = Offset(phoneX + 8f, phoneY + 16f), size = Size(phoneW - 16f, 28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawCircle(color = PureWhite, radius = 5f, center = Offset(phoneX + 18f, phoneY + 30f))
    // Vibration Waves
    drawArc(color = Color(0xFFFFB300), startAngle = 135f, sweepAngle = 90f, useCenter = false, topLeft = Offset(phoneX - 8f, phoneY + 12f), size = Size(12f, 32f), style = Stroke(width = 2.5f))
    drawArc(color = Color(0xFFFFB300), startAngle = -45f, sweepAngle = 90f, useCenter = false, topLeft = Offset(phoneX + phoneW - 4f, phoneY + 12f), size = Size(12f, 32f), style = Stroke(width = 2.5f))
}

// 14 — Fatigued Driving (Drooping Eyelid Vignette, Rumble Strip, and Rest Area Exit Sign)
private fun DrawScope.drawFatiguedDrivingScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height, skyGradient = listOf(Color(0xFF0A0F1D), Color(0xFF1E272E)))
    val horizonY = height * 0.40f

    // Drowsy Eyelid Shading Vignette Top and Bottom (Simulating Heavy Drooping Eyes)
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xEE000000), Color(0x00000000)), startY = 0f, endY = height * 0.32f),
        size = Size(width, height * 0.32f)
    )
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0x00000000), Color(0xEE000000)), startY = height * 0.68f, endY = height),
        topLeft = Offset(0f, height * 0.68f),
        size = Size(width, height * 0.32f)
    )

    // Ribbed Concrete Rumble Strip on Right Shoulder
    for (i in 0..7) {
        val ry = height * (0.50f + i * 0.05f)
        val rx = width * (0.64f + i * 0.04f)
        drawRect(color = Color(0xFFCFD8DC), topLeft = Offset(rx, ry), size = Size(18f, 5f))
    }

    // Highway Blue Rest Area Service Sign ahead on right
    val signX = width * 0.74f
    val signY = horizonY - 20f
    drawRect(color = Color(0xFF78909C), topLeft = Offset(signX + 18f, signY), size = Size(4f, 55f))
    drawRoundRect(color = Color(0xFF1565C0), topLeft = Offset(signX - 4f, signY - 28f), size = Size(44f, 32f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    drawCircle(color = PureWhite, radius = 6f, center = Offset(signX + 18f, signY - 12f))
}

// 15 — Traffic Sign Recognition (Red Octagonal STOP Sign & Regulatory Prohibition)
private fun DrawScope.drawTrafficSignScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // Official Red Octagonal STOP Sign on Galvanized Pole
    val stopPoleX = width * 0.78f
    drawRect(color = Color(0xFF78909C), topLeft = Offset(stopPoleX, horizonY - 20f), size = Size(4f, 75f))
    val signRadius = 22f
    val signCenter = Offset(stopPoleX + 2f, horizonY - 20f)
    drawCircle(color = TrafficRed, radius = signRadius, center = signCenter)
    drawCircle(color = PureWhite, radius = signRadius - 2f, center = signCenter, style = Stroke(width = 2f))

    // Overhead Red Traffic Signal on Gantry
    val boxX = width * 0.46f
    val boxY = horizonY - 75f
    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(boxX, boxY), size = Size(32f, 66f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f))
    drawCircle(color = Color(0x66FF1744), radius = 16f, center = Offset(boxX + 16f, boxY + 16f))
    drawCircle(color = TrafficRed, radius = 9f, center = Offset(boxX + 16f, boxY + 16f))
    drawCircle(color = Color(0xFFFFCDD2), radius = 4f, center = Offset(boxX + 16f, boxY + 16f))

    // Solid White Stop Limit Bar on Asphalt
    drawRect(color = PureWhite, topLeft = Offset(width * 0.16f, height * 0.70f), size = Size(width * 0.68f, 9f))
}

// 16 — Slippery Road (Warning Diamond Sign, Oily Sheen & Counter-Steer)
private fun DrawScope.drawSlipperyRoadScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height, groundColor = Color(0xFF2E7D32), roadColorTop = Color(0xFF263238), roadColorBottom = Color(0xFF1E272E))
    val horizonY = height * 0.40f

    // Wet Oily Asphalt Sheen (Rainbow Reflections)
    drawOval(color = Color(0x55B0BEC5), topLeft = Offset(width * 0.28f, height * 0.58f), size = Size(width * 0.45f, 24f))

    // Sinuous Skid Mark Curves on pavement
    val skidPath = Path().apply {
        moveTo(width * 0.42f, height * 0.74f)
        quadraticTo(width * 0.34f, height * 0.64f, width * 0.46f, height * 0.52f)
    }
    drawPath(skidPath, color = Color(0x88111111), style = Stroke(width = 6f))

    // Yellow DPWH Diamond Slippery Road Warning Sign
    val signPoleX = width * 0.84f
    drawRect(color = Color(0xFF78909C), topLeft = Offset(signPoleX, horizonY - 10f), size = Size(4f, 55f))
    val diamond = Path().apply {
        moveTo(signPoleX + 2f, horizonY - 34f)
        lineTo(signPoleX + 19f, horizonY - 17f)
        lineTo(signPoleX + 2f, horizonY)
        lineTo(signPoleX - 15f, horizonY - 17f)
        close()
    }
    drawPath(diamond, color = Color(0xFFFFD600))
    drawPath(diamond, color = Color(0xFF111111), style = Stroke(width = 1.5f))
}

// 17 — Aggressive Driver (Panoramic Rearview Mirror Dominated by Tailgating Black Pickup)
private fun DrawScope.drawAggressiveDriverScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)

    val mirW = width * 0.74f
    val mirH = height * 0.48f
    val mirX = (width - mirW) / 2f
    val mirY = 14f

    drawRoundRect(color = Color(0xFF101720), topLeft = Offset(mirX - 8f, mirY - 8f), size = Size(mirW + 16f, mirH + 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
    drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(mirX, mirY), size = Size(mirW, mirH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))

    // Aggressive Black Heavy-Duty Pickup Grille dominating entire mirror
    drawRoundRect(color = Color(0xFF111111), topLeft = Offset(mirX + 8f, mirY + 10f), size = Size(mirW - 16f, mirH - 16f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
    // Massive Chrome Grille Slats
    for (i in 0..3) {
        val gy = mirY + mirH * 0.42f + i * 8f
        drawLine(color = Color(0xFFCFD8DC), start = Offset(mirX + 24f, gy), end = Offset(mirX + mirW - 24f, gy), strokeWidth = 3f)
    }

    // Blinding High-Beam Halos flashing into mirror
    drawCircle(color = Color(0x66FFF59D), radius = 28f, center = Offset(mirX + mirW * 0.20f, mirY + mirH * 0.52f))
    drawCircle(color = PureWhite, radius = 14f, center = Offset(mirX + mirW * 0.20f, mirY + mirH * 0.52f))
    drawCircle(color = Color(0x66FFF59D), radius = 28f, center = Offset(mirX + mirW * 0.80f, mirY + mirH * 0.52f))
    drawCircle(color = PureWhite, radius = 14f, center = Offset(mirX + mirW * 0.80f, mirY + mirH * 0.52f))
}

// 18 — Sudden Pedestrian Hazard (Iconic Philippine Jeepney & Pedestrian Stepping Out)
private fun DrawScope.drawSuddenPedestrianHazardScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)
    val horizonY = height * 0.40f

    // Authentic Philippine Passenger Jeepney Stopped at Right Curb
    val jX = width * 0.54f
    val jY = height * 0.42f
    val jW = width * 0.38f
    val jH = height * 0.36f

    // Stainless Steel / Bright Orange Body
    drawRoundRect(color = Color(0xFFE67E22), topLeft = Offset(jX, jY), size = Size(jW, jH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))
    // Jeepney Traditional Chrome Visor & Roof Rail
    drawRect(color = Color(0xFFFFD54F), topLeft = Offset(jX, jY), size = Size(jW, 14f))
    drawRect(color = Color(0xFFCFD8DC), topLeft = Offset(jX + 4f, jY + 14f), size = Size(jW - 8f, 10f)) // Route signage
    // Chrome horse hood ornament
    drawCircle(color = Color(0xFFCFD8DC), radius = 3.5f, center = Offset(jX + 10f, jY + 8f))

    // Pedestrian stepping directly out from front of jeepney into our travel lane
    val pedX = jX - 10f
    val pedY = height * 0.64f

    drawOval(color = Color(0x66000000), topLeft = Offset(pedX - 10f, pedY + 24f), size = Size(20f, 7f))
    // Legs stepping forward
    drawLine(color = Color(0xFF1E272E), start = Offset(pedX - 2f, pedY + 6f), end = Offset(pedX - 7f, pedY + 24f), strokeWidth = 3.5f)
    drawLine(color = Color(0xFF1E272E), start = Offset(pedX + 2f, pedY + 6f), end = Offset(pedX + 5f, pedY + 22f), strokeWidth = 3.5f)
    // Blue shirt
    drawRoundRect(color = Color(0xFF1976D2), topLeft = Offset(pedX - 6f, pedY - 12f), size = Size(12f, 18f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
    // Head with baseball cap
    drawCircle(color = Color(0xFFD7CCC8), radius = 6f, center = Offset(pedX, pedY - 19f))
    drawRect(color = Color(0xFFD32F2F), topLeft = Offset(pedX - 8f, pedY - 24f), size = Size(14f, 6f))
}

// 19 — Vehicle Flat Tire / Blowout (Digital Dashboard Alert & Debris)
private fun DrawScope.drawVehicleTireProblemScene(width: Float, height: Float) {
    drawCommonRoadBase(width, height)

    // Shredded Tire Rubber Fragments on Asphalt
    drawOval(color = Color(0xFF111111), topLeft = Offset(width * 0.40f, height * 0.68f), size = Size(18f, 8f))
    drawOval(color = Color(0xFF111111), topLeft = Offset(width * 0.46f, height * 0.64f), size = Size(14f, 6f))

    // Digital Instrument Cluster Display in Dashboard
    val dashW = width * 0.60f
    val dashH = height * 0.36f
    val dashX = (width - dashW) / 2f
    val dashY = height * 0.62f

    drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(dashX, dashY), size = Size(dashW, dashH), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
    drawRoundRect(color = Color(0xFF0F172A), topLeft = Offset(dashX + 4f, dashY + 4f), size = Size(dashW - 8f, dashH - 8f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))

    // Glowing Orange Tire Warning Icon (!)
    drawCircle(color = Color(0xFFFF6D00), radius = 18f, center = Offset(dashX + dashW / 2f, dashY + dashH * 0.42f))
    drawCircle(color = PureWhite, radius = 4f, center = Offset(dashX + dashW / 2f, dashY + dashH * 0.42f))
}

// 20 — Complex Multi-Hazard Road Scenario (Heavy Rain, Dusk, Jeepney, Tricycle, Umbrella Pedestrian)
private fun DrawScope.drawComplexMultiHazardScene(width: Float, height: Float) {
    // Dusk Sunset Rain Storm
    drawCommonRoadBase(
        width, height,
        skyGradient = listOf(Color(0xFFE65100), Color(0xFF37474F)),
        groundColor = Color(0xFF1B3022),
        roadColorTop = Color(0xFF1E272E),
        roadColorBottom = Color(0xFF12171B)
    )

    // Rain Streaks
    for (i in 0..30) {
        val rx = (i * 37) % width.toInt()
        val ry = (i * 43) % height.toInt()
        drawLine(color = Color(0x66B0BEC5), start = Offset(rx.toFloat(), ry.toFloat()), end = Offset(rx.toFloat() - 12f, ry.toFloat() + 22f), strokeWidth = 1.5f)
    }

    // Stopped Jeepney on right curb unloading passengers
    val jX = width * 0.60f
    val jY = height * 0.46f
    drawRoundRect(color = Color(0xFFE91E63), topLeft = Offset(jX, jY), size = Size(width * 0.34f, height * 0.28f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f))

    // Tricycle in middle distance
    val triX = width * 0.36f
    val triY = height * 0.48f
    drawRoundRect(color = Color(0xFF2E7D32), topLeft = Offset(triX, triY), size = Size(28f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))

    // Pedestrian with open purple umbrella crossing ahead in center
    val pedX = width * 0.46f
    val pedY = height * 0.68f
    // Purple Umbrella dome
    drawArc(color = Color(0xFF9C27B0), startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = Offset(pedX - 18f, pedY - 32f), size = Size(36f, 22f))
    // Person
    drawRoundRect(color = Color(0xFF1E272E), topLeft = Offset(pedX - 5f, pedY - 12f), size = Size(10f, 22f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f))
}
