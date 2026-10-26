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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * Screen 3: Difficulty Instructions Screen
 * Displays difficulty summary, question count, scoring breakdown, instructions, and Start button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LtoInstructionsScreen(
    difficulty: QuizDifficultyLevel,
    onStartQuiz: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = when (difficulty) {
        QuizDifficultyLevel.EASY -> EmeraldGreen
        QuizDifficultyLevel.MEDIUM -> AmberYellow
        QuizDifficultyLevel.HARD -> TrafficRed
        QuizDifficultyLevel.LEARNING_ONLY -> PoliceBlue
    }

    val breakdownSummary = when (difficulty) {
        QuizDifficultyLevel.EASY -> "12 Road Sign Questions • 8 Basic Driving Questions"
        QuizDifficultyLevel.MEDIUM -> "10 Sign & Pavement Marking Questions • 10 Driving Scenarios"
        QuizDifficultyLevel.HARD -> "8 Sign & Pavement Marking Questions • 12 Advanced Driving Scenarios"
        QuizDifficultyLevel.LEARNING_ONLY -> "30+ Signs Library"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${difficulty.title} Level Instructions", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = onStartQuiz,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = "Start ${difficulty.title} Quiz Now",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = PureWhite
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Difficulty Hero Badge
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.12f)),
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accentColor,
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = when (difficulty) {
                                    QuizDifficultyLevel.EASY -> Icons.Rounded.EmojiEvents
                                    QuizDifficultyLevel.MEDIUM -> Icons.Rounded.Speed
                                    QuizDifficultyLevel.HARD -> Icons.Rounded.Security
                                    else -> Icons.Rounded.Quiz
                                },
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "${difficulty.title.uppercase()} DIFFICULTY",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = accentColor,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = breakdownSummary,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Specs Row (Questions, Max Score, Passing Score)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InstructionStatCard(
                    title = "Questions",
                    value = "20",
                    subtitle = "One by one",
                    modifier = Modifier.weight(1f)
                )
                InstructionStatCard(
                    title = "Max Score",
                    value = "20 pts",
                    subtitle = "1 pt per question",
                    modifier = Modifier.weight(1f)
                )
                InstructionStatCard(
                    title = "Passing Rate",
                    value = "80%",
                    subtitle = "16/20 to pass",
                    modifier = Modifier.weight(1f)
                )
            }

            // Instructions Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Quiz Guidelines",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    GuidelineItem(
                        icon = Icons.Rounded.TouchApp,
                        title = "Touch to Select & Submit",
                        detail = "Tap your chosen answer choice (A, B, C, or D), then press the Submit Answer button."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GuidelineItem(
                        icon = Icons.Rounded.Checklist,
                        title = "Immediate Verified Feedback",
                        detail = "After submitting each answer, review the correct answer and practical safety explanation grounded in Philippine traffic laws."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GuidelineItem(
                        icon = Icons.Rounded.Image,
                        title = "Philippine Road Signage",
                        detail = "Examine the high-resolution sign or pavement marking illustrated directly above each dedicated signage question."
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    GuidelineItem(
                        icon = Icons.Rounded.RateReview,
                        title = "Mistake Review at the End",
                        detail = "Any incorrect answers will be collected in a specialized Review Screen after completing all 20 questions."
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun InstructionStatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun GuidelineItem(
    icon: ImageVector,
    title: String,
    detail: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Surface(
            shape = CircleShape,
            color = PoliceBlue.copy(alpha = 0.12f),
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PoliceBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
