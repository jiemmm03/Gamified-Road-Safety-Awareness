package com.example.gamifiedroadsafetyawareness.ui.screens.lto

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.gamifiedroadsafetyawareness.model.lto.LtoQuizDatabase
import com.example.gamifiedroadsafetyawareness.model.lto.LtoScoreManager
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel

enum class LtoAppScreen {
    SPLASH,             // Screen 1: Splash Screen
    HOME,               // Screen 2: Home Screen
    INSTRUCTIONS,       // Screen 3: Difficulty Instructions
    QUIZ,               // Screen 4 & 5: Quiz Taking & Feedback
    RESULTS,            // Screen 6: Results Screen
    REVIEW_MISTAKES,    // Screen 7: Review Incorrect Answers
    LEARNING_LIBRARY    // Screen 8: Road Sign Learning Library
}

/**
 * Master Mobile Application: LTO Philippines Driving Quiz
 *
 * Implements the 8 complete screens, strict 30-sign unique database without repetition,
 * offline persistence, and seamless touch navigation.
 */
@Composable
fun LtoDrivingQuizApp(
    onExitToMainApp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scoreManager = remember { LtoScoreManager(context) }

    var currentScreen by rememberSaveable { mutableStateOf(LtoAppScreen.SPLASH) }
    var selectedDifficulty by rememberSaveable { mutableStateOf(QuizDifficultyLevel.EASY) }

    var lastScore by rememberSaveable { mutableIntStateOf(0) }
    var lastTotal by rememberSaveable { mutableIntStateOf(20) }
    val lastIncorrectAnswers = remember { mutableStateListOf<IncorrectAnswerRecord>() }

    // Back handling
    BackHandler(enabled = currentScreen != LtoAppScreen.HOME && currentScreen != LtoAppScreen.SPLASH) {
        when (currentScreen) {
            LtoAppScreen.INSTRUCTIONS -> currentScreen = LtoAppScreen.HOME
            LtoAppScreen.QUIZ -> currentScreen = LtoAppScreen.INSTRUCTIONS
            LtoAppScreen.RESULTS -> currentScreen = LtoAppScreen.HOME
            LtoAppScreen.REVIEW_MISTAKES -> currentScreen = LtoAppScreen.RESULTS
            LtoAppScreen.LEARNING_LIBRARY -> currentScreen = LtoAppScreen.HOME
            else -> {}
        }
    }

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "ltoScreenTransition",
        modifier = modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            // Screen 1: Splash Screen
            LtoAppScreen.SPLASH -> {
                LtoSplashScreen(
                    onContinue = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Screen 2: Home Screen
            LtoAppScreen.HOME -> {
                LtoHomeScreen(
                    scoreManager = scoreManager,
                    onSelectDifficulty = { diff ->
                        selectedDifficulty = diff
                        currentScreen = LtoAppScreen.INSTRUCTIONS
                    },
                    onOpenLearningLibrary = {
                        currentScreen = LtoAppScreen.LEARNING_LIBRARY
                    }
                )
            }

            // Screen 3: Difficulty Instructions
            LtoAppScreen.INSTRUCTIONS -> {
                LtoInstructionsScreen(
                    difficulty = selectedDifficulty,
                    onStartQuiz = { currentScreen = LtoAppScreen.QUIZ },
                    onBack = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Screen 4 & 5: Quiz Screen & Answer Feedback
            LtoAppScreen.QUIZ -> {
                val questions = remember(selectedDifficulty) {
                    LtoQuizDatabase.getQuestionsForLevel(selectedDifficulty)
                }

                LtoQuizScreen(
                    difficulty = selectedDifficulty,
                    questions = questions,
                    onQuizComplete = { score, total, incorrectList ->
                        lastScore = score
                        lastTotal = total
                        lastIncorrectAnswers.clear()
                        lastIncorrectAnswers.addAll(incorrectList)

                        // Save offline score
                        scoreManager.saveQuizAttempt(
                            difficulty = selectedDifficulty,
                            score = score,
                            totalQuestions = total,
                            correctCount = score,
                            incorrectCount = total - score
                        )

                        currentScreen = LtoAppScreen.RESULTS
                    },
                    onExitQuiz = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Screen 6: Results Screen
            LtoAppScreen.RESULTS -> {
                LtoResultsScreen(
                    difficulty = selectedDifficulty,
                    score = lastScore,
                    totalQuestions = lastTotal,
                    hasIncorrectAnswers = lastIncorrectAnswers.isNotEmpty(),
                    onReviewMistakes = { currentScreen = LtoAppScreen.REVIEW_MISTAKES },
                    onRetake = { currentScreen = LtoAppScreen.QUIZ },
                    onReturnHome = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Screen 7: Review Incorrect Answers
            LtoAppScreen.REVIEW_MISTAKES -> {
                LtoReviewScreen(
                    incorrectAnswers = lastIncorrectAnswers.toList(),
                    onBackToResults = { currentScreen = LtoAppScreen.RESULTS },
                    onReturnHome = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Screen 8: Road Sign Learning Library
            LtoAppScreen.LEARNING_LIBRARY -> {
                LtoLearningLibraryScreen(
                    onBack = { currentScreen = LtoAppScreen.HOME }
                )
            }
        }
    }
}
