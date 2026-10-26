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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * How to Play Screen
 * Clear, beginner-friendly instructions and guidelines for taking the LTO Driving Quiz.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LtoHowToPlayScreen(
    onStartQuiz: (QuizDifficultyLevel) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDifficulty by remember { mutableStateOf(QuizDifficultyLevel.EASY) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "How to Play",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Home"
                        )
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
                Column(modifier = Modifier.padding(16.dp)) {
                    Button(
                        onClick = { onStartQuiz(selectedDifficulty) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    ) {
                        Text(
                            text = "Start Quiz",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = PureWhite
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            // Introduction Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PoliceBlue.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, PoliceBlue.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Quiz Guidelines",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = PoliceBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "This reviewer helps learner drivers master official Philippine road signs, traffic laws (R.A. 4136), and defensive driving.",
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Steps
            HowToStepItem(
                step = "1",
                title = "Choose Difficulty",
                description = "Pick Easy (Signs & basics), Medium (Markings & scenarios), or Hard (Advanced hazards). Each has 20 questions."
            )

            HowToStepItem(
                step = "2",
                title = "Answer Questions",
                description = "Read each question and inspect any road sign shown. Tap your answer choice, then press Submit Answer."
            )

            HowToStepItem(
                step = "3",
                title = "Learn from Feedback",
                description = "Immediately see whether you answered correctly, with clear explanations citing official Philippine traffic rules."
            )

            HowToStepItem(
                step = "4",
                title = "Check Your Score",
                description = "Earn 1 point per correct answer. 16 out of 20 (80%) is a passing score. Review any missed questions to improve."
            )

            // Select Starting Difficulty
            Text(
                text = "Select Difficulty:",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DifficultySelectChip(
                    title = "Easy",
                    isSelected = selectedDifficulty == QuizDifficultyLevel.EASY,
                    accentColor = EmeraldGreen,
                    modifier = Modifier.weight(1f),
                    onSelect = { selectedDifficulty = QuizDifficultyLevel.EASY }
                )
                DifficultySelectChip(
                    title = "Medium",
                    isSelected = selectedDifficulty == QuizDifficultyLevel.MEDIUM,
                    accentColor = AmberYellow,
                    modifier = Modifier.weight(1f),
                    onSelect = { selectedDifficulty = QuizDifficultyLevel.MEDIUM }
                )
                DifficultySelectChip(
                    title = "Hard",
                    isSelected = selectedDifficulty == QuizDifficultyLevel.HARD,
                    accentColor = TrafficRed,
                    modifier = Modifier.weight(1f),
                    onSelect = { selectedDifficulty = QuizDifficultyLevel.HARD }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HowToStepItem(
    step: String,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = NavyPrimary,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = step,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = description,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DifficultySelectChip(
    title: String,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    OutlinedButton(
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isSelected) accentColor.copy(alpha = 0.15f) else Color.Transparent
        ),
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.height(48.dp)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurface
        )
    }
}
