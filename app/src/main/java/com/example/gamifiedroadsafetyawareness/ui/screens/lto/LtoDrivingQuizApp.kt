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
    HOME,               // Home Screen with Start Quiz, Road Sign Library, How to Play
    QUIZ,               // Quiz Screen with questions and feedback
    RESULTS,            // Simple Results Screen
    REVIEW_MISTAKES,    // Review Incorrect Answers
    LEARNING_LIBRARY,   // Road Sign Library
    HOW_TO_PLAY         // How to Play guide
}

/**
 * LTO Philippines Driving Quiz Mobile Application
 *
 * Streamlined, mobile-first, beginner-friendly quiz app.
 * Flow: Home -> Choose Difficulty -> Answer Questions -> View Results.
 */
@Composable
fun LtoDrivingQuizApp(
    onExitToMainApp: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scoreManager = remember { LtoScoreManager(context) }

    var currentScreen by rememberSaveable { mutableStateOf(LtoAppScreen.HOME) }
    var selectedDifficulty by rememberSaveable { mutableStateOf(QuizDifficultyLevel.EASY) }
    var selectedLanguage by rememberSaveable { mutableStateOf("en") }

    var lastScore by rememberSaveable { mutableIntStateOf(0) }
    var lastTotal by rememberSaveable { mutableIntStateOf(20) }
    val lastIncorrectAnswers = remember { mutableStateListOf<IncorrectAnswerRecord>() }

    // Back navigation handling
    BackHandler(enabled = currentScreen != LtoAppScreen.HOME) {
        when (currentScreen) {
            LtoAppScreen.QUIZ -> currentScreen = LtoAppScreen.HOME
            LtoAppScreen.RESULTS -> currentScreen = LtoAppScreen.HOME
            LtoAppScreen.REVIEW_MISTAKES -> currentScreen = LtoAppScreen.RESULTS
            LtoAppScreen.LEARNING_LIBRARY -> currentScreen = LtoAppScreen.HOME
            LtoAppScreen.HOW_TO_PLAY -> currentScreen = LtoAppScreen.HOME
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
            // Home Screen
            LtoAppScreen.HOME -> {
                LtoHomeScreen(
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = { selectedLanguage = it },
                    onStartDifficulty = { diff ->
                        selectedDifficulty = diff
                        currentScreen = LtoAppScreen.QUIZ
                    },
                    onOpenLearningLibrary = {
                        currentScreen = LtoAppScreen.LEARNING_LIBRARY
                    },
                    onOpenHowToPlay = {
                        currentScreen = LtoAppScreen.HOW_TO_PLAY
                    }
                )
            }

            // How to Play Screen
            LtoAppScreen.HOW_TO_PLAY -> {
                LtoHowToPlayScreen(
                    onStartQuiz = { diff ->
                        selectedDifficulty = diff
                        currentScreen = LtoAppScreen.QUIZ
                    },
                    onBack = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Quiz Screen (Answer Questions & Immediate Feedback)
            LtoAppScreen.QUIZ -> {
                val questions = remember(selectedDifficulty) {
                    LtoQuizDatabase.getQuestionsForLevel(selectedDifficulty)
                }

                LtoQuizScreen(
                    difficulty = selectedDifficulty,
                    questions = questions,
                    initialLanguage = selectedLanguage,
                    onLanguageChanged = { selectedLanguage = it },
                    onQuizComplete = { score, total, incorrectList ->
                        lastScore = score
                        lastTotal = total
                        lastIncorrectAnswers.clear()
                        lastIncorrectAnswers.addAll(incorrectList)

                        // Save offline score record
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

            // Results Screen
            LtoAppScreen.RESULTS -> {
                LtoResultsScreen(
                    difficulty = selectedDifficulty,
                    score = lastScore,
                    totalQuestions = lastTotal,
                    hasIncorrectAnswers = lastIncorrectAnswers.isNotEmpty(),
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = { selectedLanguage = it },
                    onReviewMistakes = { currentScreen = LtoAppScreen.REVIEW_MISTAKES },
                    onRetake = { currentScreen = LtoAppScreen.QUIZ },
                    onReturnHome = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Review Incorrect Answers
            LtoAppScreen.REVIEW_MISTAKES -> {
                LtoReviewScreen(
                    incorrectAnswers = lastIncorrectAnswers.toList(),
                    selectedLanguage = selectedLanguage,
                    onLanguageChange = { selectedLanguage = it },
                    onBackToResults = { currentScreen = LtoAppScreen.RESULTS },
                    onReturnHome = { currentScreen = LtoAppScreen.HOME }
                )
            }

            // Road Sign Library
            LtoAppScreen.LEARNING_LIBRARY -> {
                LtoLearningLibraryScreen(
                    onBack = { currentScreen = LtoAppScreen.HOME }
                )
            }
        }
    }
}
