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
    selectedLanguage: String = "en",
    onLanguageChange: (String) -> Unit = {},
    onStartDifficulty: (QuizDifficultyLevel) -> Unit,
    onOpenKnowledgeLevel: (() -> Unit)? = null,
    onOpenLearningLibrary: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDifficultySheet by remember { mutableStateOf(false) }
    val isFilipino = selectedLanguage == "tl" || selectedLanguage == "fil"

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
                Spacer(modifier = Modifier.height(24.dp))

                // Emblem
                Surface(
                    modifier = Modifier.size(84.dp),
                    shape = CircleShape,
                    color = NavyPrimary.copy(alpha = 0.1f),
                    border = BorderStroke(2.dp, NavyPrimary.copy(alpha = 0.2f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_lto_shield),
                            contentDescription = "LTO Emblem",
                            modifier = Modifier.size(56.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // App Title (26–30 sp)
                Text(
                    text = if (isFilipino) "LTO Pilipinas Driving Quiz" else "LTO Philippines Driving Quiz",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Language Selection Toggle (English Only vs Tagalog Only)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            onClick = { onLanguageChange("en") },
                            shape = RoundedCornerShape(10.dp),
                            color = if (!isFilipino) NavyPrimary else Color.Transparent
                        ) {
                            Text(
                                text = "🇺🇸 English Only",
                                fontSize = 13.sp,
                                fontWeight = if (!isFilipino) FontWeight.Bold else FontWeight.Medium,
                                color = if (!isFilipino) PureWhite else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }

                        Surface(
                            onClick = { onLanguageChange("tl") },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isFilipino) NavyPrimary else Color.Transparent
                        ) {
                            Text(
                                text = "🇵🇭 Tagalog Lamang",
                                fontSize = 13.sp,
                                fontWeight = if (isFilipino) FontWeight.Bold else FontWeight.Medium,
                                color = if (isFilipino) PureWhite else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Short Description (15–16 sp)
                Text(
                    text = if (isFilipino) {
                        "Magsanay sa mga Philippine road signs, batas trapiko, at ligtas na pagmamaneho. Sagutin ang mga tanong at alamin ang iyong marka."
                    } else {
                        "Practice Philippine road signs, traffic rules, and safe driving. Answer questions, learn from explanations, and check your score."
                    },
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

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
                        text = if (isFilipino) "Simulan ang Pagsusulit" else "Start Quiz",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        color = PureWhite
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                        text = if (isFilipino) "Aklatan ng mga Road Sign" else "Road Sign Library",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = PoliceBlue
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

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
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isFilipino) "Paano Maglaro" else "How to Play",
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
                    text = if (isFilipino) "Pumili ng Antas" else "Choose Difficulty",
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
                        text = if (isFilipino) {
                            "Pumili ng antas ng kahirapan upang simulan ang 20-tanong na pagsusulit:"
                        } else {
                            "Select a difficulty level to begin your 20-question quiz:"
                        },
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Easy Button
                    DifficultyOptionButton(
                        title = if (isFilipino) "Madali" else "Easy",
                        subtitle = if (isFilipino) "20 tanong • Karatula at batayang patakaran" else "20 questions • Signs & basic rules",
                        accentColor = EmeraldGreen,
                        icon = Icons.Rounded.CheckCircleOutline,
                        onClick = {
                            showDifficultySheet = false
                            onStartDifficulty(QuizDifficultyLevel.EASY)
                        }
                    )

                    // Medium Button
                    DifficultyOptionButton(
                        title = if (isFilipino) "Katamtaman" else "Medium",
                        subtitle = if (isFilipino) "20 tanong • Sitwasyon at marka sa kalsada" else "20 questions • Scenarios & markings",
                        accentColor = AmberYellow,
                        icon = Icons.Rounded.Speed,
                        onClick = {
                            showDifficultySheet = false
                            onStartDifficulty(QuizDifficultyLevel.MEDIUM)
                        }
                    )

                    // Hard Button
                    DifficultyOptionButton(
                        title = if (isFilipino) "Mahirap" else "Hard",
                        subtitle = if (isFilipino) "20 tanong • Masalimuot na sitwasyon at batas" else "20 questions • Complex hazards & laws",
                        accentColor = TrafficRed,
                        icon = Icons.Rounded.WarningAmber,
                        onClick = {
                            showDifficultySheet = false
                            onStartDifficulty(QuizDifficultyLevel.HARD)
                        }
                    )

                    // Knowledge Level 1–60 Button (Fourth Independent Classification)
                    DifficultyOptionButton(
                        title = if (isFilipino) "Antas ng Kaalaman (1–60)" else "Knowledge Level (1–60)",
                        subtitle = if (isFilipino) "60 antas • Batayan hanggang dalubhasang pagpapasya" else "60 levels • Basics to critical driver mastery",
                        accentColor = BadgeGold,
                        icon = Icons.Rounded.School,
                        onClick = {
                            showDifficultySheet = false
                            onOpenKnowledgeLevel?.invoke()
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
                    Text(
                        text = if (isFilipino) "Kanselahin" else "Cancel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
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
