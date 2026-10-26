package com.example.gamifiedroadsafetyawareness.ui.screens.lto

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * Record for tracking missed questions for the Review screen.
 */
data class IncorrectAnswerRecord(
    val question: QuizQuestion,
    val userSelectedIndex: Int,
    val correctIndex: Int,
    val userSelectedText: String = "",
    val correctText: String = "",
    val userSelectedLetter: String = "",
    val correctLetter: String = ""
)

data class LtoShuffledChoice(
    val originalIndex: Int,
    val textEn: String,
    val textFil: String
)

data class LtoShuffledQuestion(
    val question: QuizQuestion,
    val shuffledChoices: List<LtoShuffledChoice>,
    val correctShuffledIndex: Int
)

/**
 * Mobile-First Quiz Screen
 *
 * Implements:
 * - Readable fonts: 20-24sp question, 18-20sp choices, 18-20sp buttons, 16-18sp explanations
 * - Minimum 48x48dp touch targets (choices >= 56dp)
 * - Clear action buttons: "Submit Answer", "Next Question", "View Results"
 * - High-contrast feedback cards (Correct / Incorrect with law citations)
 * - Shuffled questions & choices on every quiz attempt
 * - Clean English-only / Tagalog-only translator support
 * - Confirmation on exit
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LtoQuizScreen(
    difficulty: QuizDifficultyLevel,
    questions: List<QuizQuestion>,
    initialLanguage: String = "en",
    onLanguageChanged: (String) -> Unit = {},
    onQuizComplete: (score: Int, total: Int, incorrectList: List<IncorrectAnswerRecord>) -> Unit,
    onExitQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalQuestions = questions.size
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedOptionIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var isAnswerSubmitted by rememberSaveable { mutableStateOf(false) }
    var runningScore by rememberSaveable { mutableIntStateOf(0) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }

    var currentLanguage by rememberSaveable { mutableStateOf(initialLanguage) }
    val isFilipino = currentLanguage == "tl" || currentLanguage == "fil"

    var sessionSeed by rememberSaveable(difficulty) {
        mutableLongStateOf(kotlin.random.Random.nextLong().let { if (it == 0L) 1L else it })
    }

    val shuffledQuestions: List<LtoShuffledQuestion> = remember(questions, sessionSeed) {
        val rand = kotlin.random.Random(sessionSeed)
        questions.shuffled(rand).map { q ->
            val choiceIndices = q.options.indices.toList().shuffled(rand)
            val choices = choiceIndices.map { origIdx ->
                LtoShuffledChoice(
                    originalIndex = origIdx,
                    textEn = q.options.getOrElse(origIdx) { "" },
                    textFil = if (q.optionsFil.isNotEmpty()) q.optionsFil.getOrElse(origIdx) { q.options.getOrElse(origIdx) { "" } } else q.options.getOrElse(origIdx) { "" }
                )
            }
            val correctShuffledIdx = choices.indexOfFirst { it.originalIndex == q.correctAnswerIndex }
            LtoShuffledQuestion(
                question = q,
                shuffledChoices = choices,
                correctShuffledIndex = if (correctShuffledIdx >= 0) correctShuffledIdx else 0
            )
        }
    }

    val incorrectAnswers = remember { mutableStateListOf<IncorrectAnswerRecord>() }

    val currentItem = shuffledQuestions.getOrElse(currentIndex) { shuffledQuestions.first() }
    val currentQuestion = currentItem.question
    val progress = (currentIndex.toFloat() + 1f) / totalQuestions.toFloat()

    // Back handling: Confirm before discarding quiz progress
    BackHandler {
        showExitConfirmDialog = true
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            title = {
                Text(
                    text = if (isFilipino) "Umalis sa Pagsusulit?" else "Leave Quiz?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            },
            text = {
                Text(
                    text = if (isFilipino) {
                        "Mawawala ang iyong progreso sa ${difficulty.title} pagsusulit kapag bumalik ka sa simula."
                    } else {
                        "Your progress in this ${difficulty.title} quiz will be discarded if you return to the home screen."
                    },
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        onExitQuiz()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (isFilipino) "Umalis" else "Leave Quiz",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = PureWhite
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmDialog = false }) {
                    Text(
                        text = if (isFilipino) "Magpatuloy" else "Continue Quiz",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        )
    }

    val difficultyColor = when (difficulty) {
        QuizDifficultyLevel.EASY -> EmeraldGreen
        QuizDifficultyLevel.MEDIUM -> AmberYellow
        QuizDifficultyLevel.HARD -> TrafficRed
        QuizDifficultyLevel.LEARNING_ONLY -> PoliceBlue
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = difficultyColor.copy(alpha = 0.15f)
                        ) {
                            Text(
                                text = if (isFilipino) "${difficulty.title.uppercase()} PAGSUSULIT" else "${difficulty.title.uppercase()} QUIZ",
                                color = difficultyColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        // In-Quiz Translator / Language Toggle Chip
                        Surface(
                            onClick = {
                                val next = if (isFilipino) "en" else "tl"
                                currentLanguage = next
                                onLanguageChanged(next)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = "Translate",
                                    modifier = Modifier.size(15.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (isFilipino) "🇵🇭 Tagalog" else "🇺🇸 English",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = if (isFilipino) "Tanong ${currentIndex + 1}/$totalQuestions" else "Q ${currentIndex + 1}/$totalQuestions",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = { showExitConfirmDialog = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit Quiz")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    if (!isAnswerSubmitted) {
                        // Submit Answer Button (18-20sp, min 56dp height)
                        Button(
                            onClick = {
                                val selected = selectedOptionIndex ?: return@Button
                                isAnswerSubmitted = true
                                val isCorrect = selected == currentItem.correctShuffledIndex
                                if (isCorrect) {
                                    runningScore += 1
                                } else {
                                    val letters = listOf("A", "B", "C", "D")
                                    val userChoice = currentItem.shuffledChoices.getOrNull(selected)
                                    val correctChoice = currentItem.shuffledChoices.getOrNull(currentItem.correctShuffledIndex)
                                    incorrectAnswers.add(
                                        IncorrectAnswerRecord(
                                            question = currentItem.question,
                                            userSelectedIndex = userChoice?.originalIndex ?: selected,
                                            correctIndex = currentItem.question.correctAnswerIndex,
                                            userSelectedText = if (isFilipino) userChoice?.textFil.orEmpty() else userChoice?.textEn.orEmpty(),
                                            correctText = if (isFilipino) correctChoice?.textFil.orEmpty() else correctChoice?.textEn.orEmpty(),
                                            userSelectedLetter = letters.getOrElse(selected) { "" },
                                            correctLetter = letters.getOrElse(currentItem.correctShuffledIndex) { "" }
                                        )
                                    )
                                }
                            },
                            enabled = selectedOptionIndex != null,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NavyPrimary,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                text = if (isFilipino) "Ipasa ang Sagot" else "Submit Answer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (selectedOptionIndex != null) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        // Next Question / View Results Button (18-20sp, min 56dp height)
                        val isLast = currentIndex == totalQuestions - 1
                        Button(
                            onClick = {
                                if (isLast) {
                                    onQuizComplete(runningScore, totalQuestions, incorrectAnswers.toList())
                                } else {
                                    currentIndex += 1
                                    selectedOptionIndex = null
                                    isAnswerSubmitted = false
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        ) {
                            Text(
                                text = if (isLast) {
                                    if (isFilipino) "Tingnan ang Resulta" else "View Results"
                                } else {
                                    if (isFilipino) "Susunod na Tanong" else "Next Question"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 18.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Linear Progress Bar
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = difficultyColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            // High-Resolution Road Sign Graphic (if present)
            if (currentQuestion.imageRes != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = currentQuestion.imageRes),
                            contentDescription = if (isFilipino && currentQuestion.imageDescriptionFil.isNotBlank()) {
                                currentQuestion.imageDescriptionFil
                            } else {
                                currentQuestion.imageDescription
                            },
                            modifier = Modifier
                                .size(140.dp)
                                .padding(4.dp)
                        )
                    }
                }
            }

            // Question Text Card (20–24 sp Bold)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    val questionText = if (isFilipino && currentQuestion.questionFil.isNotBlank()) {
                        currentQuestion.questionFil
                    } else {
                        currentQuestion.question
                    }
                    Text(
                        text = questionText,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 29.sp
                    )
                }
            }

            // Answer Choices (18–20 sp, min 56dp height touch target)
            val letters = listOf("A", "B", "C", "D")
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                currentItem.shuffledChoices.forEachIndexed { index, choice ->
                    val letter = letters.getOrElse(index) { "${index + 1}" }
                    val isSelected = selectedOptionIndex == index
                    val isCorrect = index == currentItem.correctShuffledIndex
                    val optionText = if (isFilipino && choice.textFil.isNotBlank()) choice.textFil else choice.textEn

                    QuizOptionCard(
                        letter = letter,
                        optionText = optionText,
                        isSelected = isSelected,
                        isCorrect = isCorrect,
                        isAnswerSubmitted = isAnswerSubmitted,
                        onClick = {
                            if (!isAnswerSubmitted) {
                                selectedOptionIndex = index
                            }
                        }
                    )
                }
            }

            // Answer Feedback Card (after submit)
            if (isAnswerSubmitted) {
                val selected = selectedOptionIndex ?: 0
                val isCorrect = selected == currentItem.correctShuffledIndex
                val correctLetter = letters.getOrElse(currentItem.correctShuffledIndex) { "" }
                val correctChoice = currentItem.shuffledChoices.getOrNull(currentItem.correctShuffledIndex)
                val correctText = if (isFilipino) {
                    correctChoice?.textFil?.ifBlank { correctChoice.textEn }.orEmpty()
                } else {
                    correctChoice?.textEn.orEmpty()
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) EmeraldGreen.copy(alpha = 0.12f) else TrafficRed.copy(alpha = 0.1f)
                    ),
                    border = BorderStroke(1.5.dp, if (isCorrect) EmeraldGreen else TrafficRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) EmeraldGreen else TrafficRed,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = if (isCorrect) {
                                    if (isFilipino) "Tamang Sagot!" else "Correct"
                                } else {
                                    if (isFilipino) "Maling Sagot" else "Incorrect"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = if (isCorrect) EmeraldGreen else TrafficRed
                            )
                        }

                        if (!isCorrect) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isFilipino) {
                                    "Tamang Sagot: Opsyon $correctLetter — $correctText"
                                } else {
                                    "Correct Answer: Option $correctLetter — $correctText"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = EmeraldGreen,
                                lineHeight = 23.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Explanation (16–18 sp)
                        val explanationText = if (isFilipino && currentQuestion.explanationFil.isNotBlank()) {
                            currentQuestion.explanationFil
                        } else {
                            currentQuestion.explanation
                        }
                        Text(
                            text = explanationText,
                            fontSize = 16.sp,
                            lineHeight = 23.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (currentQuestion.officialReference.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isFilipino) "Legal na Batayan: ${currentQuestion.officialReference}" else "Legal Reference: ${currentQuestion.officialReference}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun QuizOptionCard(
    letter: String,
    optionText: String,
    isSelected: Boolean,
    isCorrect: Boolean,
    isAnswerSubmitted: Boolean,
    onClick: () -> Unit
) {
    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isAnswerSubmitted && isCorrect -> EmeraldGreen
            isAnswerSubmitted && isSelected && !isCorrect -> TrafficRed
            isSelected -> NavyPrimary
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
        },
        label = "cardBorderColor"
    )

    val containerBgColor by animateColorAsState(
        targetValue = when {
            isAnswerSubmitted && isCorrect -> EmeraldGreen.copy(alpha = 0.12f)
            isAnswerSubmitted && isSelected && !isCorrect -> TrafficRed.copy(alpha = 0.12f)
            isSelected -> NavyPrimary.copy(alpha = 0.08f)
            else -> MaterialTheme.colorScheme.surface
        },
        label = "containerBgColor"
    )

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerBgColor),
        border = BorderStroke(if (isSelected || (isAnswerSubmitted && isCorrect)) 2.dp else 1.dp, cardBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isAnswerSubmitted, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Option Letter Circle (36dp, 16sp Bold)
            Surface(
                shape = CircleShape,
                color = when {
                    isAnswerSubmitted && isCorrect -> EmeraldGreen
                    isAnswerSubmitted && isSelected && !isCorrect -> TrafficRed
                    isSelected -> NavyPrimary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = letter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isSelected || (isAnswerSubmitted && isCorrect)) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Choice Text (18–20 sp)
            Text(
                text = optionText,
                fontSize = 18.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp,
                modifier = Modifier.weight(1f)
            )

            // Feedback Icon if submitted
            if (isAnswerSubmitted) {
                Spacer(modifier = Modifier.width(8.dp))
                if (isCorrect) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Correct",
                        tint = EmeraldGreen,
                        modifier = Modifier.size(24.dp)
                    )
                } else if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = "Incorrect",
                        tint = TrafficRed,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
