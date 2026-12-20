package com.example.gamifiedroadsafetyawareness.ui.components

import androidx.compose.foundation.background
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material3.Surface
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.ui.theme.AppTypeScale

/** Right-aligned bubble for the user's own messages. */
@Composable
fun UserMessageBubble(text: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        AppCard(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(0.84f),
            containerColor = MaterialTheme.colorScheme.primary,
            elevation = 2
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = AppFontSize.bodyLarge,
                    lineHeight = 22.sp
                ),
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}

/**
 * Left-aligned bubble for RoadSafe AI's messages.
 *
 * When [isStructured] is true, renders the full Answer / Explanation / Safety Tip layout
 * with color-coded section dividers. Otherwise renders a plain text bubble.
 *
 * @param text          Main response text (always rendered).
 * @param answerLabel   Optional "Result: ✅ Correct!" label shown at the top.
 * @param explanation   Optional explanation body shown under a divider.
 * @param safetyTip     Optional safety tip shown at the bottom with a shield icon.
 * @param topicTag      Optional topic name shown as a small chip.
 * @param isStructured  Whether to use the structured section layout.
 * @param reference     Optional legal/official reference (e.g. "R.A. 4136 Sec. 42").
 */
@Composable
fun AiMessageBubble(
    text: String,
    answerLabel: String = "",
    explanation: String = "",
    safetyTip: String = "",
    topicTag: String = "",
    isStructured: Boolean = false,
    reference: String = "",
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
        AppCard(modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth(0.92f), elevation = 2) {
            Column(modifier = Modifier.padding(14.dp)) {

                // ── AI header row ────────────────────────────────────────────────
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "RoadSafe AI",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ROADSAFE AI",
                            style = AppTypeScale.eyebrowLabel,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (topicTag.isNotBlank()) {
                        Surface(
                            shape = AppShapeTokens.RadiusSm,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                        ) {
                            Text(
                                text = topicTag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (isStructured) {
                    // ── Structured Answer/Explanation/Tip layout ─────────────────

                    // Answer label (e.g. "✅ Correct!" or topic name)
                    if (answerLabel.isNotBlank()) {
                        Text(
                            text = answerLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontSize = AppFontSize.title),
                            fontWeight = FontWeight.Bold,
                            color = when {
                                answerLabel.contains("✅") || answerLabel.contains("Tama") ->
                                    MaterialTheme.colorScheme.tertiary
                                answerLabel.contains("❌") || answerLabel.contains("Mali") ->
                                    MaterialTheme.colorScheme.error
                                answerLabel.contains("🟡") ->
                                    MaterialTheme.colorScheme.secondary
                                else ->
                                    MaterialTheme.colorScheme.primary
                            }
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                    }

                    // Main text
                    if (text.isNotBlank()) {
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = AppFontSize.bodyLarge,
                                lineHeight = 22.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Explanation section
                    if (explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.width(16.dp).padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "EXPLANATION",
                                    style = AppTypeScale.eyebrowLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = explanation,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = AppFontSize.bodyLarge,
                                        lineHeight = 22.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    // Safety tip section
                    if (safetyTip.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AppShapeTokens.RadiusSm)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.width(16.dp).padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "SAFETY TIP",
                                    style = AppTypeScale.eyebrowLabel,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = safetyTip,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = AppFontSize.bodyLarge,
                                        lineHeight = 21.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Reference citation
                    if (reference.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.width(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Legal Reference: $reference",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.label),
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    // ── Plain text bubble ────────────────────────────────────────
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = AppFontSize.bodyLarge,
                            lineHeight = 22.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

/** A question's answer choices, rendered as full-width styled selectable cards. */
@Composable
fun AnswerOptionsColumn(
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { index, option ->
            OutlinedButton(
                onClick = { onSelect(index) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                shape = AppShapeTokens.RadiusMd,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                )
            ) {
                Text(
                    text = option,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = AppFontSize.bodyLarge,
                        lineHeight = 21.sp
                    ),
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}

/** Discoverable-capabilities row of suggestion chips below the chat input. */
@Composable
fun QuickReplyChipRow(
    chips: List<String>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (chips.isEmpty()) return
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(chips) { chip ->
            AssistChip(
                onClick = { onSelect(chip) },
                label = { Text(chip) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    labelColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}
