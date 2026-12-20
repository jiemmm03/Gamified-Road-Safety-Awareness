package com.example.gamifiedroadsafetyawareness.ui.components

import androidx.compose.foundation.BorderStroke
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gamifiedroadsafetyawareness.model.DemoTriggerContext
import com.example.gamifiedroadsafetyawareness.model.DrivingDemoMetadata
import com.example.gamifiedroadsafetyawareness.security.SecureDialogWindowEffect
import com.example.gamifiedroadsafetyawareness.ui.theme.AmberYellow
import com.example.gamifiedroadsafetyawareness.ui.theme.EmeraldGreen
import com.example.gamifiedroadsafetyawareness.ui.theme.PureWhite
import com.example.gamifiedroadsafetyawareness.ui.theme.TrafficRed

/**
 * Educational Demonstration Dialog presented automatically or via button
 * when a learner chooses an incorrect answer on any quiz, assessment, or simulation.
 *
 * Teaches:
 * 1. Why the selected answer was hazardous.
 * 2. Visual 3D Demonstration showing the authentic proper maneuver in motion.
 * 3. Official Philippine Traffic Law citation (R.A. 4136, DPWH, LTO).
 */
@Composable
fun DrivingDemoDialog(
    demo: DrivingDemoMetadata,
    triggerContext: DemoTriggerContext? = null,
    isFilipino: Boolean = false,
    onDismiss: () -> Unit,
    onContinue: (() -> Unit)? = null
) {
    var replayRequest by remember(demo.demoId) { mutableIntStateOf(0) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        SecureDialogWindowEffect(enabled = true)
        Surface(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
                .clip(AppShapeTokens.RadiusXl),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Bar: Title, Badge, and Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreen.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Column {
                            if (triggerContext != null && triggerContext.isIncorrectTrigger) {
                                Text(
                                    text = if (isFilipino) "MALING SAGOT" else "INCORRECT ANSWER",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                                    color = TrafficRed
                                )
                            } else if (triggerContext != null) {
                                Text(
                                    text = if (isFilipino) "TAMANG SAGOT • 3D REVIEW" else "CORRECT ANSWER • 3D REVIEW",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp),
                                    color = EmeraldGreen
                                )
                            }
                            Text(
                                text = if (isFilipino) "Panoorin ang Tamang Pagmamaneho" else "Watch the Correct Driving Demonstration",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isFilipino) demo.titleFil else demo.title,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = AppFontSize.label),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Scrollable Content Body
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Authentic 3D Video Demonstration Player
                    DrivingDemoPlayer(
                        demo = demo,
                        initialLanguageIsFilipino = isFilipino,
                        modifier = Modifier.fillMaxWidth(),
                        replayRequest = replayRequest
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Correct Driving Action: the exact correct answer for this question
                    FeedbackSection(
                        icon = Icons.Rounded.CheckCircle,
                        title = if (isFilipino) "Tamang Kilos sa Pagmamaneho:" else "Correct Driving Action:",
                        body = triggerContext?.correctAnswerText?.takeIf { it.isNotBlank() }
                            ?: if (isFilipino) demo.descriptionFil else demo.description,
                        accent = EmeraldGreen
                    )

                    // Why This Is Correct: the correct option's own explanation
                    triggerContext?.whyCorrectExplanation?.takeIf { it.isNotBlank() }?.let { why ->
                        Spacer(modifier = Modifier.height(10.dp))
                        FeedbackSection(
                            icon = Icons.Rounded.Lightbulb,
                            title = if (isFilipino) "Bakit Ito ang Tama:" else "Why This Is Correct:",
                            body = why,
                            accent = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    // Context Alert (If launched due to incorrect answer)
                    if (triggerContext != null && triggerContext.isIncorrectTrigger && triggerContext.whyIncorrectExplanation.isNotBlank()) {
                        Surface(
                            shape = AppShapeTokens.RadiusMd,
                            color = TrafficRed.copy(alpha = 0.08f),
                            border = BorderStroke(1.2.dp, TrafficRed.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Warning,
                                        contentDescription = null,
                                        tint = TrafficRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isFilipino) "Bakit Delikado ang Iyong Sagot:" else "Why Your Selected Choice is Unsafe:",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TrafficRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = triggerContext.whyIncorrectExplanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Important Safety Reminder
                    demo.recommendedAction.takeIf { it.isNotBlank() }?.let { reminder ->
                        FeedbackSection(
                            icon = Icons.Rounded.Shield,
                            title = if (isFilipino) "Mahalagang Paalala sa Kaligtasan:" else "Important Safety Reminder:",
                            body = reminder,
                            accent = AmberYellow
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Official Statutory Citation Banner
                    val legalCitation = if (isFilipino) demo.legalReferenceFil else demo.legalReference
                    if (legalCitation.isNotBlank()) {
                        Surface(
                            shape = AppShapeTokens.RadiusMd,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Gavel,
                                    contentDescription = "Law",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = if (isFilipino) "BATAS AT PAMANTAYAN SA PILIPINAS" else "PHILIPPINE TRAFFIC LAW MANDATE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = AppFontSize.micro
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = legalCitation,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = AppFontSize.caption
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Bottom Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppOutlinedButton(
                        text = if (isFilipino) "Ulitin ang Video" else "Replay Video",
                        onClick = { replayRequest++ },
                        modifier = Modifier.weight(1f)
                    )
                    AppButton(
                        text = if (isFilipino) "Magpatuloy" else "Continue",
                        onClick = {
                            onContinue?.invoke() ?: onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeedbackSection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    accent: Color
) {
    Surface(
        shape = AppShapeTokens.RadiusMd,
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 18.sp
            )
        }
    }
}
