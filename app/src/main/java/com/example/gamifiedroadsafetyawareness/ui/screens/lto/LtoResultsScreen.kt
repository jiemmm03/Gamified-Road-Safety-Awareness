package com.example.gamifiedroadsafetyawareness.ui.screens.lto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * Results Screen
 *
 * Implements Section 10: Simple scoring:
 * - Quiz Complete!
 * - Score: 16/20
 * - Percentage: 80%
 * - Correct answers: 16
 * - Incorrect answers: 4
 * Main actions:
 * - Review Answers
 * - Try Again
 * - Back to Home
 */
@Composable
fun LtoResultsScreen(
    difficulty: QuizDifficultyLevel,
    score: Int,
    totalQuestions: Int = 20,
    hasIncorrectAnswers: Boolean,
    selectedLanguage: String = "en",
    onLanguageChange: (String) -> Unit = {},
    onReviewMistakes: () -> Unit,
    onRetake: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentLanguage by remember { mutableStateOf(selectedLanguage) }
    val isFilipino = currentLanguage == "tl" || currentLanguage == "fil"

    val percentage = ((score.toDouble() / totalQuestions.toDouble()) * 100).toInt()
    val isPassed = percentage >= 80
    val incorrectCount = totalQuestions - score

    val resultColor = if (isPassed) EmeraldGreen else AmberYellow

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Dimens.screenHorizontalPadding)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedium)
    ) {
        Spacer(modifier = Modifier.height(Dimens.spacingMedium))

        // Top bar row with Translator chip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    val next = if (isFilipino) "en" else "tl"
                    currentLanguage = next
                    onLanguageChange(next)
                },
                shape = AppShapeTokens.Chip,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = Dimens.spacingSmall, vertical = Dimens.spacingTiny),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spacingTiny)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = "Translate",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isFilipino) "🇵🇭 Tagalog" else "🇺🇸 English",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Main Title
        Text(
            text = if (isFilipino) "Tapos na ang Pagsusulit!" else "Quiz Complete!",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = if (isFilipino) "${difficulty.title} Antas" else "${difficulty.title} Difficulty",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(Dimens.spacingTiny))

        // Hero Score Card
        Card(
            shape = AppShapeTokens.CardLarge,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, resultColor.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevationLow),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.cardPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = resultColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPassed) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
                            contentDescription = null,
                            tint = resultColor,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Score: 16/20
                Text(
                    text = if (isFilipino) "Iskor: $score/$totalQuestions" else "Score: $score/$totalQuestions",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Percentage: 80%
                Text(
                    text = if (isFilipino) "Porsyento: $percentage%" else "Percentage: $percentage%",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = resultColor
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isPassed) {
                        if (isFilipino) "Naabot ang passing score (80% o pataas)." else "Passing score achieved (80% or above)."
                    } else {
                        if (isFilipino) "Ang minimum passing score ay 16/20 (80%)." else "Minimum passing score is 16/20 (80%)."
                    },
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Correct / Incorrect Summary Card
        Card(
            shape = AppShapeTokens.Card,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Dimens.cardPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedSmall)
            ) {
                // Correct answers: X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                        Text(
                            text = if (isFilipino) "Mga tamang sagot:" else "Correct answers:",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldGreen
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                // Incorrect answers: Y
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Cancel,
                            contentDescription = null,
                            tint = TrafficRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                        Text(
                            text = if (isFilipino) "Mga maling sagot:" else "Incorrect answers:",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "$incorrectCount",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TrafficRed
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spacingTiny))

        // Main Actions
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimens.spacingMedSmall)
        ) {
            if (hasIncorrectAnswers) {
                Button(
                    onClick = onReviewMistakes,
                    shape = AppShapeTokens.Button,
                    colors = ButtonDefaults.buttonColors(containerColor = PoliceBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.buttonHeight)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RateReview,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                    Text(
                        text = if (isFilipino) "Balikan ang mga Sagot" else "Review Answers",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureWhite
                    )
                }
            }

            OutlinedButton(
                onClick = onRetake,
                shape = AppShapeTokens.Button,
                border = BorderStroke(1.5.dp, NavyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.buttonHeight)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = NavyPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                Text(
                    text = if (isFilipino) "Subukan Muli" else "Try Again",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyPrimary
                )
            }

            TextButton(
                onClick = onReturnHome,
                shape = AppShapeTokens.Button,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.buttonHeight)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(Dimens.spacingSmall))
                Text(
                    text = if (isFilipino) "Bumalik sa Simula" else "Back to Home",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(Dimens.spacingLarge))
    }
}
