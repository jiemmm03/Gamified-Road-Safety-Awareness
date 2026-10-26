package com.example.gamifiedroadsafetyawareness.ui.screens.lto

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.QuizQuestion
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * Review Answers Screen
 *
 * Detailed review of incorrect answers with readable typography (18-20sp questions,
 * 16-18sp explanations) and clear action buttons.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LtoReviewScreen(
    incorrectAnswers: List<IncorrectAnswerRecord>,
    selectedLanguage: String = "en",
    onLanguageChange: (String) -> Unit = {},
    onBackToResults: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentLanguage by remember { mutableStateOf(selectedLanguage) }
    val isFilipino = currentLanguage == "tl" || currentLanguage == "fil"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isFilipino) "Balikan (${incorrectAnswers.size})" else "Review (${incorrectAnswers.size})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        // Translator Chip
                        Surface(
                            onClick = {
                                val next = if (isFilipino) "en" else "tl"
                                currentLanguage = next
                                onLanguageChange(next)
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
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackToResults,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackToResults,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (isFilipino) "Bumalik sa Resulta" else "Back to Results",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Button(
                        onClick = onReturnHome,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Text(
                            text = if (isFilipino) "Bumalik sa Simula" else "Back to Home",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (incorrectAnswers.isEmpty()) {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isFilipino) "Perpektong Iskor! Walang pagkakamali." else "Perfect Score! No mistakes to review.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 18.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                itemsIndexed(incorrectAnswers) { index, item ->
                    ReviewQuestionCard(
                        number = index + 1,
                        item = item,
                        isFilipino = isFilipino
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewQuestionCard(
    number: Int,
    item: IncorrectAnswerRecord,
    isFilipino: Boolean = false
) {
    val q = item.question
    val letters = listOf("A", "B", "C", "D")

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header: Question Number
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = TrafficRed.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = if (isFilipino) "Tanong #$number" else "Question #$number",
                        color = TrafficRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Road Sign Graphic (if applicable)
            if (q.imageRes != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = q.imageRes),
                        contentDescription = if (isFilipino && q.imageDescriptionFil.isNotBlank()) q.imageDescriptionFil else q.imageDescription,
                        modifier = Modifier
                            .size(120.dp)
                            .padding(4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Question Text (18–20 sp Bold)
            val questionText = if (isFilipino && q.questionFil.isNotBlank()) q.questionFil else q.question
            Text(
                text = questionText,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 26.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // User's Selected Answer (Red, 16–17 sp)
            val userLetter = item.userSelectedLetter.ifBlank { letters.getOrElse(item.userSelectedIndex) { "" } }
            val userText = item.userSelectedText.ifBlank {
                if (isFilipino) {
                    q.optionsFil.getOrElse(item.userSelectedIndex) { q.options.getOrElse(item.userSelectedIndex) { "Wala" } }
                } else {
                    q.options.getOrElse(item.userSelectedIndex) { "None" }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = TrafficRed.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, TrafficRed.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = TrafficRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isFilipino) "Ang Iyong Sagot: Opsyon $userLetter" else "Your Answer: Option $userLetter",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TrafficRed
                        )
                        Text(
                            text = userText,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Correct Answer (Green, 16–17 sp)
            val correctLetter = item.correctLetter.ifBlank { letters.getOrElse(item.correctIndex) { "" } }
            val correctText = item.correctText.ifBlank {
                if (isFilipino) {
                    q.optionsFil.getOrElse(item.correctIndex) { q.options.getOrElse(item.correctIndex) { "" } }
                } else {
                    q.options.getOrElse(item.correctIndex) { "" }
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = EmeraldGreen.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isFilipino) "Tamang Sagot: Opsyon $correctLetter" else "Correct Answer: Option $correctLetter",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldGreen
                        )
                        Text(
                            text = correctText,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explanation (16–18 sp)
            val explanationText = if (isFilipino && q.explanationFil.isNotBlank()) q.explanationFil else q.explanation
            Text(
                text = explanationText,
                fontSize = 16.sp,
                lineHeight = 23.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (q.officialReference.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isFilipino) "Batayan: ${q.officialReference}" else "Reference: ${q.officialReference}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
