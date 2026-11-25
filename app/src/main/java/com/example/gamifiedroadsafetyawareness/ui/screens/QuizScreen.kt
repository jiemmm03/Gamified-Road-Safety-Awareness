package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.DemoTriggerContext
import com.example.gamifiedroadsafetyawareness.model.GamificationConstants
import com.example.gamifiedroadsafetyawareness.model.QuestionAnswerRecord
import com.example.gamifiedroadsafetyawareness.model.QuizData
import com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
import com.example.gamifiedroadsafetyawareness.ui.components.DrivingDemoDialog
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.model.QuizRandomizationEngine
import com.example.gamifiedroadsafetyawareness.model.RoadSafetyTopic
import com.example.gamifiedroadsafetyawareness.model.XpAwardResult
import com.example.gamifiedroadsafetyawareness.model.XpManager
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.AppOutlinedButton
import com.example.gamifiedroadsafetyawareness.ui.components.ConfirmActionDialog
import com.example.gamifiedroadsafetyawareness.ui.components.LanguageSwitchPill
import com.example.gamifiedroadsafetyawareness.ui.theme.AmberYellow
import com.example.gamifiedroadsafetyawareness.ui.theme.BadgeGold
import com.example.gamifiedroadsafetyawareness.ui.theme.EmeraldGreen
import com.example.gamifiedroadsafetyawareness.ui.theme.PureWhite
import com.example.gamifiedroadsafetyawareness.ui.theme.TrafficRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.security.SecureRandom
import kotlin.random.Random

@Composable
fun QuizScreen(
    quizId: String,
    username: String = "",
    xpManager: XpManager? = null,
    onNavigateBack: () -> Unit,
    onQuizFinished: (score: Int, total: Int, result: XpAwardResult) -> Unit = { _, _, _ -> },
    onReviewAnswers: (attemptId: Long) -> Unit = {},
    onViewLearningHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val quiz = remember(quizId) {
        if (quizId == "comprehensive_quiz" || quizId == "knowledge_level_all" || quizId == "mod_comprehensive_quiz") {
            com.example.gamifiedroadsafetyawareness.model.Quiz(
                id = quizId,
                title = "Comprehensive Road Safety Assessment",
                moduleType = com.example.gamifiedroadsafetyawareness.model.ModuleType.KNOWLEDGE_LEVEL,
                questions = com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelDatabase.all60Questions
            )
        } else if (quizId.startsWith("knowledge_level_")) {
            val lvlNum = quizId.removePrefix("knowledge_level_").toIntOrNull() ?: 1
            val lvlDef = com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelDatabase.getLevel(lvlNum)
            com.example.gamifiedroadsafetyawareness.model.Quiz(
                id = quizId,
                title = "Question $lvlNum: ${lvlDef.title}",
                moduleType = com.example.gamifiedroadsafetyawareness.model.ModuleType.KNOWLEDGE_LEVEL,
                questions = lvlDef.questions
            )
        } else {
            when (quizId) {
                "mod_easy_quiz", "quiz_easy" -> QuizData.quiz_easy
                "mod_medium_quiz", "quiz_medium" -> QuizData.quiz_medium
                "mod_hard_quiz", "quiz_hard" -> QuizData.quiz_hard
                else -> QuizData.quiz_easy
            }
        }
    }

    val appConfig by com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager.getInstance().appConfigFlow.collectAsState()

    // Language selection state (exclusive to Quiz/Assessment session)
    var sessionLanguage by remember { mutableStateOf<String?>(appConfig.defaultQuizLanguage ?: "en") }
    var isSessionStarted by rememberSaveable(quizId) { mutableStateOf(true) }
    var sessionSeed by rememberSaveable(quizId) { mutableLongStateOf(kotlin.random.Random.nextLong().let { if (it == 0L) 1L else it }) }
    var attemptRandomizeQuestions by rememberSaveable(quizId) { mutableStateOf(true) }
    var attemptRandomizeChoices by rememberSaveable(quizId) { mutableStateOf(true) }

    LaunchedEffect(quizId) {
        sessionSeed = kotlin.random.Random.nextLong().let { if (it == 0L) 1L else it }
    }

    val eligibleQuestions = remember(quizId) { quiz.questions }
    val shouldRandomizeQuestions = true
    val shouldRandomizeChoices = true
    val isComprehensive = quizId == "comprehensive_quiz" || quizId == "knowledge_level_all" || quizId == "mod_comprehensive_quiz"
    val randomizedAttempt = remember(quizId, sessionSeed, shouldRandomizeQuestions, shouldRandomizeChoices) {
        val requiredCount = if (isComprehensive) minOf(60, eligibleQuestions.size) else minOf(20, eligibleQuestions.size)
        QuizRandomizationEngine.generateAttempt(
            questions = eligibleQuestions,
            requiredCount = requiredCount,
            questionId = QuizQuestion::id,
            answerIds = QuizQuestion::answerIds,
            correctAnswerId = { question -> question.answerIds.getOrNull(question.correctAnswerIndex) ?: "" },
            randomizeQuestions = shouldRandomizeQuestions,
            randomizeAnswers = shouldRandomizeChoices,
            random = Random(sessionSeed)
        )
    }
    val questionsById = remember(eligibleQuestions) { eligibleQuestions.associateBy { it.id } }
    val activeQuestions = remember(randomizedAttempt, questionsById) {
        randomizedAttempt.mapNotNull { questionsById[it.questionId] }
    }
    val questionChoicePermutations = remember(randomizedAttempt) {
        randomizedAttempt.associate { randomized ->
            val question = questionsById[randomized.questionId]
            randomized.questionId to randomized.answerOrder.mapNotNull { answerId ->
                question?.answerIds?.indexOf(answerId)?.takeIf { it >= 0 }
            }
        }
    }

    var currentQuestionIndex by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }
    var showDemoDialog by remember { mutableStateOf(false) }
    var activeDemoContext by remember { mutableStateOf<DemoTriggerContext?>(null) }

    // Per-question tracking for selection, submission, and deduplicated scoring
    val userSelectedAnswers = remember { mutableStateMapOf<Int, String>() }
    val submittedQuestions = remember { mutableStateMapOf<Int, Boolean>() }
    val scoredQuestions = remember { mutableStateSetOf<Int>() }

    var timeLeftSeconds by remember { mutableStateOf(if (appConfig.quizTimerSeconds > 0) appConfig.quizTimerSeconds else 20) }

    var comboStreak by remember { mutableIntStateOf(0) }
    var bestComboStreak by remember { mutableIntStateOf(0) }
    var comboXpEarned by remember { mutableIntStateOf(0) }
    var currentMultiplier by remember { mutableFloatStateOf(1.0f) }
    var rewardKey by remember { mutableIntStateOf(0) }
    var rewardText by remember { mutableStateOf("") }
    var hadAnyTimeout by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    var startingProgress by remember { mutableStateOf<UserProgressEntity?>(null) }
    var awardResult by remember { mutableStateOf<XpAwardResult?>(null) }
    var awardedAttempt by remember { mutableStateOf<QuizAttemptEntity?>(null) }
    var highestScorePercentEver by remember { mutableStateOf(0) }
    var userAttemptCount by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()

    val answerLog = remember { mutableStateListOf<QuestionAnswerRecord>() }
    var startedAtMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    val isFilipino = sessionLanguage == "fil" || sessionLanguage == "tl"

    val hasProgress = isSessionStarted && !isFinished && (currentQuestionIndex > 0 || submittedQuestions.isNotEmpty() || userSelectedAnswers.isNotEmpty())
    var showExitConfirm by remember { mutableStateOf(false) }
    fun requestExit() {
        if (hasProgress) showExitConfirm = true else onNavigateBack()
    }

    BackHandler { requestExit() }

    LaunchedEffect(username, xpManager) {
        if (username.isNotBlank() && xpManager != null) {
            startingProgress = xpManager.getProgress(username)
            userAttemptCount = xpManager.getAttemptsForUserByModule(username, quiz.id).size
        }
    }

    LaunchedEffect(isFinished) {
        if (isFinished && xpManager != null && username.isNotBlank()) {
            val scorePercent = if (activeQuestions.isNotEmpty()) (score * 100) / activeQuestions.size else 0
            val meetsMinScoreForXp = scorePercent >= appConfig.minScoreForXp

            val result = if (meetsMinScoreForXp) {
                xpManager.awardQuizCompletion(
                    username = username,
                    correctAnswers = score,
                    totalQuestions = activeQuestions.size,
                    comboXpEarned = comboXpEarned,
                    bestComboStreak = bestComboStreak,
                    timeChallengeCompleted = !hadAnyTimeout,
                    quizId = quizId,
                    quizTitle = quiz.title
                )
            } else {
                XpAwardResult(
                    baseXp = 0,
                    totalAwarded = 0,
                    totalXp = startingProgress?.totalXp ?: 0,
                    previousLevel = startingProgress?.currentLevel ?: 1,
                    newLevel = startingProgress?.currentLevel ?: 1,
                    currentDailyStreak = startingProgress?.currentStreak ?: 0
                )
            }
            awardResult = result
            awardedAttempt = xpManager.recordQuizAttempt(
                username = username,
                quizId = quiz.id,
                moduleId = quizId,
                quizTitle = quiz.title,
                difficulty = quiz.moduleType,
                answers = answerLog.toList(),
                timeSpentSeconds = ((System.currentTimeMillis() - startedAtMillis) / 1000).toInt(),
                startedAt = startedAtMillis,
                bestComboStreak = bestComboStreak,
                timeChallengeCompleted = !hadAnyTimeout,
                awardResult = result,
                selectedLanguage = sessionLanguage ?: "en"
            )
            highestScorePercentEver = xpManager.getHighestScorePercent(username, quiz.id)
            if (quizId.startsWith("knowledge_level_") && quizId != "knowledge_level_all") {
                val lvlNum = quizId.removePrefix("knowledge_level_").toIntOrNull() ?: 1
                com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelManager.getInstance(context)
                    .recordAttempt(username, lvlNum, score, activeQuestions.size, result.totalAwarded)
            }
            onQuizFinished(score, activeQuestions.size, result)
        }
    }

    LaunchedEffect(currentQuestionIndex, isFinished, isSessionStarted, appConfig.quizTimerSeconds) {
        if (isFinished || !isSessionStarted) return@LaunchedEffect
        val timedOutQuestion = activeQuestions.getOrNull(currentQuestionIndex) ?: return@LaunchedEffect
        if (submittedQuestions[timedOutQuestion.id] == true) return@LaunchedEffect

        val questionTimer = appConfig.quizTimerSeconds
        timeLeftSeconds = if (questionTimer > 0) questionTimer else 999

        if (questionTimer > 0) {
            while (timeLeftSeconds > 0 && submittedQuestions[timedOutQuestion.id] != true) {
                delay(1000L)
                if (submittedQuestions[timedOutQuestion.id] != true) {
                    timeLeftSeconds--
                }
            }
        }
        if (submittedQuestions[timedOutQuestion.id] != true && !isFinished && questionTimer > 0) {
            submittedQuestions[timedOutQuestion.id] = true
            hadAnyTimeout = true
            comboStreak = 0
            currentMultiplier = 1.0f
            if (timedOutQuestion.id !in scoredQuestions) {
                scoredQuestions.add(timedOutQuestion.id)
                val timedOutTopic = RoadSafetyTopic.classify(timedOutQuestion.question, timedOutQuestion.options)
                val currentQuestionText = if (isFilipino && timedOutQuestion.questionFil.isNotBlank()) timedOutQuestion.questionFil else timedOutQuestion.question
                val currentOptions = if (isFilipino && timedOutQuestion.optionsFil.isNotEmpty()) timedOutQuestion.optionsFil else timedOutQuestion.options
                val explanationText = if (isFilipino && timedOutQuestion.explanationFil.isNotBlank()) timedOutQuestion.explanationFil else if (timedOutQuestion.explanation.isNotBlank()) timedOutQuestion.explanation else timedOutTopic.explanation
                val safetyTipText = if (isFilipino && timedOutQuestion.safetyTipFil.isNotBlank()) timedOutQuestion.safetyTipFil else if (timedOutQuestion.safetyTip.isNotBlank()) timedOutQuestion.safetyTip else timedOutTopic.safetyTip

                answerLog.add(
                    QuestionAnswerRecord(
                        questionId = timedOutQuestion.id,
                        questionNumber = currentQuestionIndex + 1,
                        questionText = currentQuestionText,
                        selectedOptionIndex = -1,
                        correctOptionIndex = timedOutQuestion.correctAnswerIndex,
                        selectedAnswerText = if (isFilipino) "Walang Sagot" else "Unanswered",
                        correctAnswerText = currentOptions.getOrElse(timedOutQuestion.correctAnswerIndex) { "" },
                        isCorrect = false,
                        pointsEarned = 0,
                        xpEarned = 0,
                        explanation = explanationText,
                        safetyTip = safetyTipText,
                        difficulty = quiz.moduleType.name,
                        topic = timedOutTopic.name,
                        answeredAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }

    val timerProgress by animateFloatAsState(
        targetValue = timeLeftSeconds / 20f,
        animationSpec = tween(durationMillis = 300),
        label = "timer"
    )

    val timerColor by animateColorAsState(
        targetValue = when {
            timeLeftSeconds > 10 -> EmeraldGreen
            timeLeftSeconds > 5 -> AmberYellow
            else -> TrafficRed
        },
        animationSpec = tween(durationMillis = 300),
        label = "timerColor"
    )

    val isRetakeBlocked = (!appConfig.allowQuizRetake && userAttemptCount >= 1) || (appConfig.quizAttemptLimit in 1..userAttemptCount)
    if (isRetakeBlocked) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Attempt Limit",
                        tint = AmberYellow,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (isFilipino) "Naabot na ang Limitasyon sa Pagsusulit" else "Quiz Attempt Limit Reached",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (!appConfig.allowQuizRetake) {
                            if (isFilipino) "Hindi pinapayagan ng administrator ang pag-ulit sa pagsusulit na ito."
                            else "Quiz retakes are currently disabled by the system administrator."
                        } else {
                            if (isFilipino) "Naabot mo na ang pinakamataas na limitasyon (${appConfig.quizAttemptLimit}) para sa pagsusulit na ito."
                            else "You have reached the maximum allowed attempts (${appConfig.quizAttemptLimit}) for this assessment."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isFilipino) "Bumalik sa mga Modyul" else "Back to Modules")
                    }
                }
            }
        }
    } else if (isFinished) {
        val result = awardResult
        val attempt = awardedAttempt
        if (result == null || attempt == null) {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            ModuleSummaryScreen(
                attempt = attempt,
                awardResult = result,
                highestScorePercentEver = highestScorePercentEver,
                onReviewAnswers = { onReviewAnswers(attempt.id) },
                onViewLearningHistory = onViewLearningHistory,
                onDone = { requestExit() },
                modifier = modifier
            )
        }
    } else {
        val question = activeQuestions[currentQuestionIndex]
        val selectedOptionId = userSelectedAnswers[question.id] ?: ""
        val isAnswered = submittedQuestions[question.id] == true
        val choiceLabels = listOf("A", "B", "C", "D", "E", "F")
        val currentQuestionText = if (isFilipino && question.questionFil.isNotBlank()) question.questionFil else question.question
        val currentOptionsList = if (isFilipino && question.optionsFil.isNotEmpty()) question.optionsFil else question.options

        val permutation = questionChoicePermutations[question.id] ?: question.options.indices.toList()
        val displayedOptions = permutation.map { originalIndex ->
            originalIndex to currentOptionsList.getOrElse(originalIndex) { "" }
        }
        val correctAnswerId = question.answerIds.getOrNull(question.correctAnswerIndex).orEmpty()

        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                // ── Header Bar ───────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = quiz.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = if (isFilipino) "Tanong ${currentQuestionIndex + 1} ng ${activeQuestions.size}" else "Question ${currentQuestionIndex + 1} of ${activeQuestions.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // In-Quiz Language Switcher Pill (Matching User Design)
                    LanguageSwitchPill(
                        isFilipino = isFilipino,
                        onToggleLanguage = {
                            sessionLanguage = if (isFilipino) "en" else "fil"
                        },
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // ── Linear Progress Bar ──────────────────────────────────────
                LinearProgressIndicator(
                    progress = { (currentQuestionIndex + 1).toFloat() / activeQuestions.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )

                Spacer(modifier = Modifier.height(12.dp))

                // ── Timer Card ───────────────────────────────────────────────
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.HourglassEmpty,
                                contentDescription = "Timer",
                                tint = timerColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isFilipino) "Natitirang Oras" else "Time Remaining",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = if (appConfig.quizTimerSeconds > 0) "${timeLeftSeconds}s" else if (isFilipino) "Walang Oras" else "Untimed",
                            style = MaterialTheme.typography.titleMedium,
                            color = timerColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = { timerProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = timerColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Question Card with Verified Road Sign Image ─────────────
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = 4
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Official Road-Sign Image Display
                        if (question.imageRes != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = question.imageRes),
                                        contentDescription = if (isFilipino && question.imageDescriptionFil.isNotBlank()) {
                                            question.imageDescriptionFil
                                        } else {
                                            question.imageDescription.ifBlank { "Road safety sign" }
                                        },
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .fillMaxHeight(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        Text(
                            text = currentQuestionText,
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 21.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 29.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── Answer Choices ───────────────────────────────────────────
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    displayedOptions.forEachIndexed { displayIndex, (originalIndex, optionText) ->
                        val answerId = question.answerIds.getOrElse(originalIndex) { "" }
                        val isSelected = selectedOptionId == answerId
                        val isCorrect = answerId == correctAnswerId
                        val state = when {
                            isAnswered && isCorrect && (appConfig.showCorrectAnswers || isSelected) -> QuizOptionState.CORRECT
                            isAnswered && isSelected && !isCorrect -> QuizOptionState.INCORRECT
                            !isAnswered && isSelected -> QuizOptionState.SELECTED
                            else -> QuizOptionState.NEUTRAL
                        }

                        QuizOptionRow(
                            label = choiceLabels.getOrElse(displayIndex) { "${displayIndex + 1}" },
                            text = optionText,
                            state = state,
                            enabled = !isAnswered,
                            onClick = {
                                if (!isAnswered) {
                                    userSelectedAnswers[question.id] = answerId
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                            }
                        )
                    }
                }

                // ── Check Answer Action (before submission) ───────────────────
                if (!isAnswered) {
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = {
                            if (selectedOptionId.isNotBlank() && !isAnswered) {
                                submittedQuestions[question.id] = true
                                val isCorrect = selectedOptionId == correctAnswerId
                                if (question.id !in scoredQuestions) {
                                    scoredQuestions.add(question.id)
                                    val topic = RoadSafetyTopic.classify(question.question, question.options)
                                    val explanationText = if (isFilipino && question.explanationFil.isNotBlank()) question.explanationFil else if (question.explanation.isNotBlank()) question.explanation else topic.explanation
                                    val safetyTipText = if (isFilipino && question.safetyTipFil.isNotBlank()) question.safetyTipFil else if (question.safetyTip.isNotBlank()) question.safetyTip else topic.safetyTip
                                    val selectedAnswerText = currentOptionsList.getOrElse(question.answerIds.indexOf(selectedOptionId)) { "" }
                                    val correctAnswerText = currentOptionsList.getOrElse(question.correctAnswerIndex) { "" }

                                    var questionXp = 0
                                    if (isCorrect) {
                                        score++
                                        comboStreak++
                                        bestComboStreak = maxOf(bestComboStreak, comboStreak)
                                        val milestoneBonus = GamificationConstants.STREAK_BONUS_TABLE[comboStreak] ?: 0
                                        currentMultiplier = GamificationConstants.multiplierForStreak(comboStreak)
                                        questionXp = ((GamificationConstants.QuizXp.CORRECT_ANSWER + milestoneBonus) * currentMultiplier).toInt()
                                        comboXpEarned += questionXp
                                        rewardText = when {
                                            milestoneBonus > 0 -> if (isFilipino) "🔥 $comboStreak Sunod-sunod na Tama! +$questionXp XP" else "🔥 $comboStreak Answer Streak! +$questionXp XP"
                                            currentMultiplier > 1f -> if (isFilipino) "✅ Tama! +$questionXp XP (${currentMultiplier}×)" else "✅ Correct! +$questionXp XP (${currentMultiplier}×)"
                                            else -> if (isFilipino) "✅ Tama! +$questionXp XP" else "✅ Correct! +$questionXp XP"
                                        }
                                        rewardKey++
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    } else {
                                        comboStreak = 0
                                        currentMultiplier = 1.0f
                                        rewardText = if (isFilipino) "❌ Naputol ang streak!" else "❌ Streak broken!"
                                        rewardKey++
                                        if (username.isNotBlank() && xpManager != null) {
                                            coroutineScope.launch {
                                                xpManager.recordMissedTopic(username, topic.name)
                                            }
                                        }
                                    }
                                    answerLog.add(
                                        QuestionAnswerRecord(
                                            questionId = question.id,
                                            questionNumber = currentQuestionIndex + 1,
                                            questionText = currentQuestionText,
                                            selectedOptionIndex = question.answerIds.indexOf(selectedOptionId),
                                            correctOptionIndex = question.correctAnswerIndex,
                                            selectedAnswerText = selectedAnswerText,
                                            correctAnswerText = correctAnswerText,
                                            isCorrect = isCorrect,
                                            pointsEarned = if (isCorrect) GamificationConstants.QuizXp.CORRECT_ANSWER else 0,
                                            xpEarned = questionXp,
                                            explanation = explanationText,
                                            safetyTip = safetyTipText,
                                            difficulty = quiz.moduleType.name,
                                            topic = topic.name,
                                            answeredAt = System.currentTimeMillis()
                                        )
                                    )
                                }
                            }
                        },
                        enabled = selectedOptionId.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isFilipino) "Suriin ang Sagot" else "Check Answer",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // ── Clear Answer Feedback Box ────────────────────────────────
                if (isAnswered) {
                    Spacer(modifier = Modifier.height(16.dp))
                    val isUserCorrect = selectedOptionId == correctAnswerId
                    val topic = RoadSafetyTopic.classify(question.question, question.options)
                    val explanationText = if (isFilipino && question.explanationFil.isNotBlank()) question.explanationFil else if (question.explanation.isNotBlank()) question.explanation else topic.explanation
                    val safetyTipText = if (isFilipino && question.safetyTipFil.isNotBlank()) question.safetyTipFil else if (question.safetyTip.isNotBlank()) question.safetyTip else topic.safetyTip
                    val correctText = currentOptionsList.getOrElse(question.correctAnswerIndex) { "" }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isUserCorrect) EmeraldGreen.copy(alpha = 0.1f) else TrafficRed.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, if (isUserCorrect) EmeraldGreen.copy(alpha = 0.4f) else TrafficRed.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isUserCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = null,
                                        tint = if (isUserCorrect) EmeraldGreen else TrafficRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = if (isUserCorrect) {
                                            if (isFilipino) "Tamang Sagot!" else "Correct Answer!"
                                        } else if (selectedOptionId.isBlank()) {
                                            if (isFilipino) "Ubos na ang Oras!" else "Time's Up!"
                                        } else {
                                            if (isFilipino) "Maling Sagot" else "Incorrect"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isUserCorrect) EmeraldGreen else TrafficRed
                                    )
                                }
                            }

                            if (!isUserCorrect) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = if (isFilipino) "Tamang Sagot: $correctText" else "Correct Answer: $correctText",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGreen,
                                    lineHeight = 22.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isFilipino) "Paliwanag: $explanationText" else "Why: $explanationText",
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 23.sp
                            )

                            if (safetyTipText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isFilipino) "💡 Ligtas na Payo: " else "💡 Safe Tip: ",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberYellow
                                    )
                                    Text(
                                        text = safetyTipText,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 20.sp
                                    )
                                }
                            }

                            if (question.officialReference.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isFilipino) "Sanggunian: ${question.officialReference}" else "Reference: ${question.officialReference}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                                )
                            }

                            // ── AUTOMATIC DEMONSTRATION BUTTON ON INCORRECT ANSWER ────────────────
                            if (!isUserCorrect) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = {
                                        val demoMeta = DrivingDemoRepository.getDemoForQuestion(question.id, question.question)
                                        activeDemoContext = DemoTriggerContext(
                                            sourceQuizOrScenario = "Road Sign & Driving Quiz",
                                            questionId = question.id.toString(),
                                            questionTitle = currentQuestionText,
                                            selectedAnswerText = if (selectedOptionId.isNotBlank()) {
                                                val origIdx = question.answerIds.indexOf(selectedOptionId)
                                                currentOptionsList.getOrElse(origIdx) { "Selected Answer" }
                                            } else {
                                                if (isFilipino) "Walang Sagot (Ubos na ang Oras)" else "Unanswered (Timed Out)"
                                            },
                                            correctAnswerText = correctText,
                                            whyIncorrectExplanation = explanationText,
                                            whyCorrectExplanation = if (safetyTipText.isNotBlank()) safetyTipText else explanationText,
                                            legalReference = question.officialReference,
                                            isFilipino = isFilipino,
                                            demoMetadata = demoMeta
                                        )
                                        showDemoDialog = true
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldGreen,
                                        contentColor = PureWhite
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircle,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isFilipino) "PANOORIN ANG 3D DEMONSTRASYON" else "WATCH CORRECT DRIVING DEMONSTRATION",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // ── Previous / Next / Finish Action Navigation ───────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (currentQuestionIndex > 0) {
                                currentQuestionIndex--
                            }
                        },
                        enabled = currentQuestionIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFilipino) "Nakaraan" else "Previous",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val isNextEnabled = isAnswered
                    val isLastQuestion = currentQuestionIndex >= activeQuestions.lastIndex
                    Button(
                        onClick = {
                            if (isNextEnabled) {
                                if (!isLastQuestion) {
                                    currentQuestionIndex++
                                } else {
                                    isFinished = true
                                }
                            }
                        },
                        enabled = isNextEnabled,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(54.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (!isLastQuestion) {
                                if (isFilipino) "Susunod" else "Next"
                            } else {
                                if (isFilipino) "Tapusin" else "Finish Quiz"
                            },
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (!isLastQuestion) {
                                Icons.AutoMirrored.Rounded.ArrowForward
                            } else {
                                Icons.Rounded.CheckCircle
                            },
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AppOutlinedButton(
                    text = if (isFilipino) "Umalis sa Pagsusulit" else "Quit Quiz",
                    onClick = { requestExit() },
                    borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

        }
    }

    if (showExitConfirm) {
        ConfirmActionDialog(
            title = if (isFilipino) "Umalis sa Pagsusulit?" else "Leave Quiz?",
            message = if (isFilipino) "Sigurado ka bang nais mong bumalik? Maaaring mawala ang iyong kasalukuyang progreso." else "Are you sure you want to go back? Your current progress may not be saved.",
            confirmLabel = if (isFilipino) "Umalis" else "Leave",
            destructive = true,
            onConfirm = {
                showExitConfirm = false
                onNavigateBack()
            },
            onDismiss = { showExitConfirm = false }
        )
    }

    if (showDemoDialog && activeDemoContext != null) {
        DrivingDemoDialog(
            demo = activeDemoContext!!.demoMetadata,
            triggerContext = activeDemoContext,
            isFilipino = isFilipino,
            onDismiss = { showDemoDialog = false },
            onContinue = {
                showDemoDialog = false
                if (currentQuestionIndex < activeQuestions.size - 1) {
                    currentQuestionIndex++
                }
            }
        )
    }
}

private enum class QuizOptionState { NEUTRAL, SELECTED, CORRECT, INCORRECT }

@Composable
private fun QuizOptionRow(
    label: String,
    text: String,
    state: QuizOptionState,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (state) {
        QuizOptionState.SELECTED -> MaterialTheme.colorScheme.primary
        QuizOptionState.CORRECT -> EmeraldGreen
        QuizOptionState.INCORRECT -> TrafficRed
        QuizOptionState.NEUTRAL -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val bgColor = when (state) {
        QuizOptionState.NEUTRAL -> MaterialTheme.colorScheme.surface
        else -> accentColor.copy(alpha = 0.08f)
    }
    val borderColor = when (state) {
        QuizOptionState.NEUTRAL -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        else -> accentColor
    }
    val shape = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(bgColor, shape)
            .border(if (state == QuizOptionState.SELECTED) 2.dp else 1.2.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accentColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 16.sp,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 18.sp),
                fontWeight = if (state == QuizOptionState.SELECTED) FontWeight.Bold else FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )
        }
        when (state) {
            QuizOptionState.CORRECT -> {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Correct answer",
                    tint = EmeraldGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
            QuizOptionState.INCORRECT -> {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.Cancel,
                    contentDescription = "Your answer, incorrect",
                    tint = TrafficRed,
                    modifier = Modifier.size(22.dp)
                )
            }
            else -> Unit
        }
    }
}
