package com.example.gamifiedroadsafetyawareness.ui.screens.lto

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import com.example.gamifiedroadsafetyawareness.ui.theme.*

data class IncorrectAnswerRecord(
    val question: QuizQuestion,
    val userSelectedIndex: Int,
    val correctIndex: Int
)

/**
 * Screen 4: Quiz Screen & Screen 5: Answer Feedback
 * Mobile-first quiz interface with large road sign images, 4 answer choices (A, B, C, D),
 * immediate feedback, progress tracking, and score calculation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LtoQuizScreen(
    difficulty: QuizDifficultyLevel,
    questions: List<QuizQuestion>,
    onQuizComplete: (score: Int, total: Int, incorrectAnswers: List<IncorrectAnswerRecord>) -> Unit,
    onExitQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOptionIndex by remember { mutableStateOf<Int?>(null) }
    var isAnswerSubmitted by remember { mutableStateOf(false) }
    var runningScore by remember { mutableIntStateOf(0) }

    val incorrectAnswers = remember { mutableStateListOf<IncorrectAnswerRecord>() }
    val totalQuestions = questions.size

    val currentQuestion = questions.getOrNull(currentIndex) ?: return
    val progress = ((currentIndex + 1).toFloat() / totalQuestions.toFloat())
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "progress")

    var showExitConfirmDialog by remember { mutableStateOf(false) }

    BackHandler {
        showExitConfirmDialog = true
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            title = { Text("Exit Quiz?") },
            text = { Text("Are you sure you want to exit? Your progress in this attempt will be lost.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirmDialog = false
                        onExitQuiz()
                    }
                ) {
                    Text("Exit", color = TrafficRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmDialog = false }) {
                    Text("Continue Quiz")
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
                                text = difficulty.title.uppercase(),
                                color = difficultyColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Text(
                            text = "Score: $runningScore",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { showExitConfirmDialog = true }) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit")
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
                        // Submit Answer Button
                        Button(
                            onClick = {
                                val selected = selectedOptionIndex ?: return@Button
                                isAnswerSubmitted = true
                                val isCorrect = selected == currentQuestion.correctAnswerIndex
                                if (isCorrect) {
                                    runningScore += 1
                                } else {
                                    incorrectAnswers.add(
                                        IncorrectAnswerRecord(
                                            question = currentQuestion,
                                            userSelectedIndex = selected,
                                            correctIndex = currentQuestion.correctAnswerIndex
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
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (selectedOptionIndex != null) "Submit Answer" else "Select an Answer",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = if (selectedOptionIndex != null) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        // Next Question / View Results Button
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
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (isLast) "Finish Quiz & View Results" else "Next Question",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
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
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Question Counter & Progress Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentIndex + 1} of $totalQuestions",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = PoliceBlue,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            // Road Sign Graphic Card (If question has imageRes)
            if (currentQuestion.imageRes != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = currentQuestion.imageRes),
                            contentDescription = currentQuestion.imageDescription.ifBlank { "Road Sign Illustration" },
                            modifier = Modifier
                                .size(125.dp)
                                .padding(4.dp)
                        )

                        if (currentQuestion.imageDescription.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = currentQuestion.imageDescription,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Question Text Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = currentQuestion.question,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 22.sp
                    )

                    if (currentQuestion.questionFil.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = currentQuestion.questionFil,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // Answer Choices (A, B, C, D)
            val letters = listOf("A", "B", "C", "D")
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                currentQuestion.options.forEachIndexed { index, optionText ->
                    val letter = letters.getOrElse(index) { "${index + 1}" }
                    val isSelected = selectedOptionIndex == index
                    val isCorrect = index == currentQuestion.correctAnswerIndex

                    val cardBorderColor by animateColorAsState(
                        targetValue = when {
                            isAnswerSubmitted && isCorrect -> EmeraldGreen
                            isAnswerSubmitted && isSelected && !isCorrect -> TrafficRed
                            isSelected -> PoliceBlue
                            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        },
                        label = "cardBorderColor"
                    )

                    val containerBgColor by animateColorAsState(
                        targetValue = when {
                            isAnswerSubmitted && isCorrect -> EmeraldGreen.copy(alpha = 0.12f)
                            isAnswerSubmitted && isSelected && !isCorrect -> TrafficRed.copy(alpha = 0.12f)
                            isSelected -> PoliceBlue.copy(alpha = 0.08f)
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
                            .clickable(enabled = !isAnswerSubmitted) {
                                selectedOptionIndex = index
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Option Letter Badge (A, B, C, D)
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isAnswerSubmitted && isCorrect -> EmeraldGreen
                                    isAnswerSubmitted && isSelected && !isCorrect -> TrafficRed
                                    isSelected -> PoliceBlue
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = letter,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (isSelected || (isAnswerSubmitted && isCorrect)) PureWhite else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Choice Text
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = optionText,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 19.sp
                                )

                                val filOption = currentQuestion.optionsFil.getOrNull(index)
                                if (!filOption.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = filOption,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 15.sp
                                    )
                                }
                            }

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
            }

            // Screen 5: Answer Feedback Card (Visible only after submission)
            AnimatedVisibility(
                visible = isAnswerSubmitted,
                enter = fadeIn(tween(300))
            ) {
                val isCorrect = selectedOptionIndex == currentQuestion.correctAnswerIndex
                val correctLetter = letters.getOrElse(currentQuestion.correctAnswerIndex) { "" }
                val correctText = currentQuestion.options.getOrElse(currentQuestion.correctAnswerIndex) { "" }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) EmeraldGreen.copy(alpha = 0.12f) else TrafficRed.copy(alpha = 0.1f)
                    ),
                    border = BorderStroke(1.5.dp, if (isCorrect) EmeraldGreen else TrafficRed),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                contentDescription = null,
                                tint = if (isCorrect) EmeraldGreen else TrafficRed,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCorrect) "Correct! +1 point" else "Incorrect",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (isCorrect) EmeraldGreen else TrafficRed
                            )
                        }

                        if (!isCorrect) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Correct Answer: Option $correctLetter — $correctText",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = EmeraldGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = currentQuestion.explanation,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (currentQuestion.officialReference.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Reference: ${currentQuestion.officialReference}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (currentQuestion.safetyTip.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = PureWhite.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = AmberYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = currentQuestion.safetyTip,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = GraphiteInk
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
