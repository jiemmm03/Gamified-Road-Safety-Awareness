package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.foundation.BorderStroke
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gamifiedroadsafetyawareness.firebase.AiInteractionEntry
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.flow.catch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RoadSafe AI — Real-Time AI Traffic Tutor Query Feed & Telemetry.
 *
 * Full mobile parity with Web Admin Tab 7:
 * - Live real-time feed streaming driver inquiries from `ai_interactions` Firestore collection.
 * - Language badges (EN vs FIL).
 * - Topic classification & keyword tagging.
 * - Deep-dive Inspector dialog for viewing full AI coaching dialogue and legal basis.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminAiActivityScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val syncManager = remember { FirebaseSyncManager.getInstance() }
    var interactions by remember { mutableStateOf<List<AiInteractionEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf<String?>(null) } // null = All, "EN", "FIL"
    var selectedEntryForInspect by remember { mutableStateOf<AiInteractionEntry?>(null) }

    // Real-time Firestore stream observer
    LaunchedEffect(Unit) {
        syncManager.observeAiInteractions(limit = 100)
            .catch {
                isLoading = false
            }
            .collect { list ->
                interactions = list
                isLoading = false
            }
    }

    val filteredList = remember(interactions, searchQuery, selectedLanguage) {
        interactions.filter { entry ->
            val matchesLang = selectedLanguage == null || entry.language.equals(selectedLanguage, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                entry.userId.contains(searchQuery, ignoreCase = true) ||
                entry.prompt.contains(searchQuery, ignoreCase = true) ||
                entry.topic.contains(searchQuery, ignoreCase = true) ||
                entry.response.contains(searchQuery, ignoreCase = true)
            matchesLang && matchesQuery
        }
    }

    val totalQueries = interactions.size
    val enCount = remember(interactions) { interactions.count { it.language.equals("EN", ignoreCase = true) } }
    val filCount = remember(interactions) { interactions.count { it.language.equals("FIL", ignoreCase = true) } }
    val uniqueUsers = remember(interactions) { interactions.map { it.userId }.distinct().size }

    val windowInfo = LocalResponsiveWindow.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── 1. Top Header ───────────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "AI Activity Feed",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Real-time telemetry of driver inquiries and RoadSafe AI coaching",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── 2. KPI Summary Strip (2×2 on compact phones, 4×1 on wide viewports) ──
        item {
            ResponsiveFourItemGrid(
                spacing = Dimens.spacingSmall,
                first = { mod ->
                    AiKpiPill(
                        label = "Total Queries",
                        count = totalQueries,
                        color = MaterialTheme.colorScheme.primary,
                        isSelected = selectedLanguage == null,
                        onClick = { selectedLanguage = null },
                        modifier = mod
                    )
                },
                second = { mod ->
                    AiKpiPill(
                        label = "English 🇬🇧",
                        count = enCount,
                        color = InfoBlue,
                        isSelected = selectedLanguage == "EN",
                        onClick = { selectedLanguage = if (selectedLanguage == "EN") null else "EN" },
                        modifier = mod
                    )
                },
                third = { mod ->
                    AiKpiPill(
                        label = "Filipino 🇵🇭",
                        count = filCount,
                        color = BadgeGold,
                        isSelected = selectedLanguage == "FIL",
                        onClick = { selectedLanguage = if (selectedLanguage == "FIL") null else "FIL" },
                        modifier = mod
                    )
                },
                fourth = { mod ->
                    AiKpiPill(
                        label = "Active Inquirers",
                        count = uniqueUsers,
                        color = EmeraldGreen,
                        isSelected = false,
                        onClick = {},
                        modifier = mod
                    )
                }
            )
        }

        // ── 3. Search Bar ───────────────────────────────────────────────────────
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by user, topic, or question keywords...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                        }
                    }
                },
                shape = AppShapeTokens.Button,
                singleLine = true
            )
        }

        // ── 4. Query Activity List ──────────────────────────────────────────────
        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else if (filteredList.isEmpty()) {
            item {
                AppCard(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No AI interactions found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Queries asked to RoadSafe AI Coach will appear here in real time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredList, key = { it.id.ifBlank { "${it.userId}_${it.timestamp}" } }) { entry ->
                AiInteractionCard(
                    entry = entry,
                    onClick = { selectedEntryForInspect = entry }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
    }

    // ── Detail Inspector Modal ──────────────────────────────────────────────────
    if (selectedEntryForInspect != null) {
        val entry = selectedEntryForInspect!!
        Dialog(onDismissRequest = { selectedEntryForInspect = null }) {
            Surface(
                shape = AppShapeTokens.RadiusLg,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("AI Interaction Record", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                Text("@${entry.userId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }

                        IconButton(onClick = { selectedEntryForInspect = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close")
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text("Driver Question Prompt", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(entry.prompt, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                            }
                        }

                        item {
                            Text("RoadSafe AI Coach Response", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = NavyPrimary.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, NavyPrimary.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(entry.response, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                            }
                        }

                        item {
                            Text("Interaction Metadata", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                shape = AppShapeTokens.RadiusSm,
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Topic: ${entry.topic}", style = MaterialTheme.typography.bodySmall)
                                    Text("Language: ${if (entry.language.equals("FIL", ignoreCase = true)) "Filipino (Tagalog)" else "English"}", style = MaterialTheme.typography.bodySmall)
                                    Text("Client Source: ${entry.source}", style = MaterialTheme.typography.bodySmall)
                                    Text("Timestamp: ${if (entry.timestamp > 0) SimpleDateFormat("yyyy-MM-dd HH:mm:ss (PST)", Locale.getDefault()).format(Date(entry.timestamp)) else "Real-time"}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { selectedEntryForInspect = null },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapeTokens.Button
                    ) {
                        Text("Close Inspector")
                    }
                }
            }
        }
    }
}

@Composable
private fun AiKpiPill(
    label: String,
    count: Int,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = AppShapeTokens.RadiusMd,
        color = if (isSelected) color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, if (isSelected) color else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiInteractionCard(
    entry: AiInteractionEntry,
    onClick: () -> Unit
) {
    val isFil = entry.language.equals("FIL", ignoreCase = true)
    val timeFormatted = remember(entry.timestamp) {
        if (entry.timestamp <= 0) "Just now"
        else {
            val diff = System.currentTimeMillis() - entry.timestamp
            val mins = diff / (1000 * 60)
            when {
                mins < 1 -> "Just now"
                mins < 60 -> "${mins}m ago"
                mins < 1440 -> "${mins / 60}h ago"
                else -> SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(entry.timestamp))
            }
        }
    }

    AppCard(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        elevation = 2
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Dimens.cardPadding)) {
            // Header Row: User handle, Language badge, Topic pill, Time (wraps cleanly on 320dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "@${entry.userId}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        shape = AppShapeTokens.RadiusXs,
                        color = if (isFil) BadgeGold.copy(alpha = 0.15f) else InfoBlue.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, if (isFil) BadgeGold.copy(alpha = 0.35f) else InfoBlue.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = if (isFil) "🇵🇭 FIL" else "🇬🇧 EN",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro, fontWeight = FontWeight.Bold),
                            color = if (isFil) BadgeGold else InfoBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    if (entry.topic.isNotBlank()) {
                        Surface(
                            shape = AppShapeTokens.RadiusXs,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(start = 2.dp)
                        ) {
                            Text(
                                text = entry.topic,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Text(
                    text = timeFormatted,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // User Prompt
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Q:", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                Text(
                    text = entry.prompt,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // AI Response Preview
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("A:", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = EmeraldGreen)
                Text(
                    text = entry.response,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Tap to inspect full dialogue →",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro, fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
