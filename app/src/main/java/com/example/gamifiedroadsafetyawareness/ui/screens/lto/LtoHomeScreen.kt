package com.example.gamifiedroadsafetyawareness.ui.screens.lto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * Simplified, Mobile-First Home Screen
 *
 * App title: LTO Philippines Driving Quiz
 * Short description: “Practice Philippine road signs, traffic rules, and safe driving. Answer questions, learn from explanations, and check your score.”
 * Main options:
 * 1. Start Quiz (with Choose Difficulty dialog)
 * 2. Road Sign Library
 * 3. How to Play
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LtoHomeScreen(
    onStartDifficulty: (QuizDifficultyLevel) -> Unit,
    onOpenLearningLibrary: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDifficultySheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(28.dp))

                // Emblem
                Surface(
                    modifier = Modifier.size(88.dp),
                    shape = CircleShape,
                    color = NavyPrimary.copy(alpha = 0.1f),
                    border = BorderStroke(2.dp, NavyPrimary.copy(alpha = 0.2f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lto_shield),
                            contentDescription = "LTO Emblem",
                            modifier = Modifier.size(60.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // App Title (26–30 sp)
                Text(
                    text = "LTO Philippines Driving Quiz",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Short Description (15–16 sp)
                Text(
                    text = "Practice Philippine road signs, traffic rules, and safe driving. Answer questions, learn from explanations, and check your score.",
                    fontSize = 16.sp,
                    lineHeight = 23.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Main Option 1: Start Quiz (56 dp height, 18-20 sp)
                Button(
                    onClick = { showDifficultySheet = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = PureWhite
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Start Quiz",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = PureWhite
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Main Option 2: Road Sign Library
                OutlinedButton(
                    onClick = onOpenLearningLibrary,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, PoliceBlue),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = PoliceBlue
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Road Sign Library",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PoliceBlue
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Main Option 3: How to Play
                OutlinedButton(
                    onClick = onOpenHowToPlay,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "How to Play",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Bottom info tag
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Grounded in R.A. 4136 & DPWH Road Safety Standards",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // Choose Difficulty Dialog / Sheet
    if (showDifficultySheet) {
        AlertDialog(
            onDismissRequest = { showDifficultySheet = false },
            title = {
                Text(
                    text = "Choose Difficulty",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Select a difficulty level to begin your 20-question quiz:",
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Easy Button
                    DifficultyOptionButton(
                        title = "Easy",
                        subtitle = "20 questions • Signs & basic rules",
                        accentColor = EmeraldGreen,
                        icon = Icons.Rounded.CheckCircleOutline,
                        onClick = {
                            showDifficultySheet = false
                            onStartDifficulty(QuizDifficultyLevel.EASY)
                        }
                    )

                    // Medium Button
                    DifficultyOptionButton(
                        title = "Medium",
                        subtitle = "20 questions • Scenarios & markings",
                        accentColor = AmberYellow,
                        icon = Icons.Rounded.Speed,
                        onClick = {
                            showDifficultySheet = false
                            onStartDifficulty(QuizDifficultyLevel.MEDIUM)
                        }
                    )

                    // Hard Button
                    DifficultyOptionButton(
                        title = "Hard",
                        subtitle = "20 questions • Complex hazards & laws",
                        accentColor = TrafficRed,
                        icon = Icons.Rounded.WarningAmber,
                        onClick = {
                            showDifficultySheet = false
                            onStartDifficulty(QuizDifficultyLevel.HARD)
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showDifficultySheet = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }
}

@Composable
private fun DifficultyOptionButton(
    title: String,
    subtitle: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.12f)),
        border = BorderStroke(1.5.dp, accentColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
