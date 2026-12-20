package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.animation.AnimatedVisibility
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gamifiedroadsafetyawareness.model.ChatScenarios
import com.example.gamifiedroadsafetyawareness.model.DecisionOption
import com.example.gamifiedroadsafetyawareness.model.DrivingDemoMetadata
import com.example.gamifiedroadsafetyawareness.model.SimulationDifficulty
import com.example.gamifiedroadsafetyawareness.model.SimulationScenario
import com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.DrivingDemoDialog
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * RoadSafe AI — Complete Driving Simulation & Hazard Scenario Management.
 *
 * Full mobile parity with Web Admin Tab 5:
 * - Complete catalog of all 20 situational driving scenarios.
 * - Environmental telemetry inspection: Weather conditions, road grip reduction %, speed.
 * - Decision consequence tiers inspection: Perfect (+100 XP), Safe (+75 XP), Moderate Risk, Critical Hazard.
 * - Direct "Test / Launch Simulation" launcher capability for admins.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminSimulationManagementScreen(
    onLaunchSimulation: (scenarioId: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scenarios = remember { ChatScenarios.all }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDifficulty by remember { mutableStateOf<SimulationDifficulty?>(null) }
    var previewDemo by remember { mutableStateOf<DrivingDemoMetadata?>(null) }

    val filteredScenarios = remember(scenarios, searchQuery, selectedDifficulty) {
        scenarios.filter { s ->
            val matchesDiff = selectedDifficulty == null || s.difficulty == selectedDifficulty
            val matchesQuery = searchQuery.isBlank() ||
                s.title.contains(searchQuery, ignoreCase = true) ||
                s.description.contains(searchQuery, ignoreCase = true) ||
                s.weather.contains(searchQuery, ignoreCase = true) ||
                s.topicTag.contains(searchQuery, ignoreCase = true) ||
                s.options.any { it.description.contains(searchQuery, ignoreCase = true) }
            matchesDiff && matchesQuery
        }
    }

    val easyCount = remember(scenarios) { scenarios.count { it.difficulty == SimulationDifficulty.EASY } }
    val mediumCount = remember(scenarios) { scenarios.count { it.difficulty == SimulationDifficulty.MEDIUM } }
    val hardCount = remember(scenarios) { scenarios.count { it.difficulty == SimulationDifficulty.HARD } }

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
                    text = "Hazard Decision Trials",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${scenarios.size} interactive situational driving scenarios with environmental physics",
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
                    ScenarioKpiPill(
                        label = "Total Scenarios",
                        count = scenarios.size,
                        color = MaterialTheme.colorScheme.primary,
                        isSelected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null },
                        modifier = mod
                    )
                },
                second = { mod ->
                    ScenarioKpiPill(
                        label = "Easy (🟢)",
                        count = easyCount,
                        color = EmeraldGreen,
                        isSelected = selectedDifficulty == SimulationDifficulty.EASY,
                        onClick = { selectedDifficulty = if (selectedDifficulty == SimulationDifficulty.EASY) null else SimulationDifficulty.EASY },
                        modifier = mod
                    )
                },
                third = { mod ->
                    ScenarioKpiPill(
                        label = "Medium (🟡)",
                        count = mediumCount,
                        color = AmberYellow,
                        isSelected = selectedDifficulty == SimulationDifficulty.MEDIUM,
                        onClick = { selectedDifficulty = if (selectedDifficulty == SimulationDifficulty.MEDIUM) null else SimulationDifficulty.MEDIUM },
                        modifier = mod
                    )
                },
                fourth = { mod ->
                    ScenarioKpiPill(
                        label = "Hard (🔴)",
                        count = hardCount,
                        color = TrafficRed,
                        isSelected = selectedDifficulty == SimulationDifficulty.HARD,
                        onClick = { selectedDifficulty = if (selectedDifficulty == SimulationDifficulty.HARD) null else SimulationDifficulty.HARD },
                        modifier = mod
                    )
                }
            )
        }

        // ── 3. Search Filter ────────────────────────────────────────────────────
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search situation, weather condition, or hazard...") },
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

        // ── 4. Scenarios List ───────────────────────────────────────────────────
        if (filteredScenarios.isEmpty()) {
            item {
                AppCard(modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Psychology,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No simulation scenarios match the filter",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else {
            items(filteredScenarios, key = { it.id }) { scenario ->
                ScenarioAdminCard(
                    scenario = scenario,
                    onLaunch = { onLaunchSimulation(scenario.id) },
                    onPreviewDemo = { demo -> previewDemo = demo }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
    }

    previewDemo?.let { demo ->
        DrivingDemoDialog(
            demo = demo,
            onDismiss = { previewDemo = null }
        )
    }
}

@Composable
private fun ScenarioKpiPill(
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
private fun ScenarioAdminCard(
    scenario: SimulationScenario,
    onLaunch: () -> Unit,
    onPreviewDemo: (DrivingDemoMetadata) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    val diffColor = when (scenario.difficulty) {
        SimulationDifficulty.EASY -> EmeraldGreen
        SimulationDifficulty.MEDIUM -> AmberYellow
        SimulationDifficulty.HARD -> TrafficRed
    }

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        elevation = 2
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Dimens.cardPadding)) {
            // Top row: ID, Difficulty chip, Weather chip, and Test Button (wraps cleanly on 320dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = diffColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, diffColor.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = scenario.difficulty.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = diffColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))
                    ) {
                        Text(
                            text = scenario.weather,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val previewDemo = remember(scenario.scenarioNumber) {
                        DrivingDemoRepository.getDemoByScenarioNumber(scenario.scenarioNumber)
                    }
                    FilledTonalButton(
                        onClick = { previewDemo?.let(onPreviewDemo) },
                        enabled = previewDemo != null,
                        shape = AppShapeTokens.Button,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = EmeraldGreen.copy(alpha = 0.18f),
                            contentColor = EmeraldGreen
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayCircle,
                            contentDescription = "Preview 3D Demo",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("3D Demo", fontSize = AppFontSize.label, fontWeight = FontWeight.Bold)
                    }

                    FilledTonalButton(
                        onClick = onLaunch,
                        shape = AppShapeTokens.Button,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Test Trial",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Test", fontSize = AppFontSize.label, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = scenario.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Description
            Text(
                text = scenario.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 3D Demonstration Management Strip
            val demo = remember(scenario.scenarioNumber) {
                DrivingDemoRepository.getDemoByScenarioNumber(scenario.scenarioNumber)
            }
            if (demo != null) {
                var isDemoActive by remember(demo) { mutableStateOf(demo.isEnabled) }

                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = if (isDemoActive) EmeraldGreen.copy(alpha = 0.08f) else TrafficRed.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, if (isDemoActive) EmeraldGreen.copy(alpha = 0.3f) else TrafficRed.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isDemoActive) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                contentDescription = null,
                                tint = if (isDemoActive) EmeraldGreen else TrafficRed,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isDemoActive) "3D Demo: Active" else "3D Demo: Disabled",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isDemoActive) EmeraldGreen else TrafficRed
                            )
                            Text(
                                text = "• ${demo.viewCount} views",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Switch(
                            checked = isDemoActive,
                            onCheckedChange = { active ->
                                isDemoActive = active
                                DrivingDemoRepository.toggleDemoEnabled(demo.demoId, active)
                            },
                            modifier = Modifier.scale(0.7f).height(24.dp)
                        )
                    }
                }
            }

            // Environmental Physics Strip
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = TrafficRed.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = TrafficRed, modifier = Modifier.size(14.dp))
                        Text(scenario.roadGripReduction, fontSize = AppFontSize.micro, fontWeight = FontWeight.Medium, color = TrafficRed)
                    }
                }

                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = BadgeGold.copy(alpha = 0.12f),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = BadgeGold, modifier = Modifier.size(14.dp))
                        Text("${scenario.timeLimitSeconds}s Decision Window", fontSize = AppFontSize.micro, fontWeight = FontWeight.Medium, color = BadgeGold)
                    }
                }
            }

            // Options Expand / Collapse
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (expanded) "Hide 4 Decision Options" else "View 4 Decision Options & Rationale",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    scenario.options.forEach { opt ->
                        val isSafe = opt.isCorrect
                        Surface(
                            shape = AppShapeTokens.RadiusSm,
                            color = if (isSafe) EmeraldGreen.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, if (isSafe) EmeraldGreen.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = opt.label,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSafe) EmeraldGreen else MaterialTheme.colorScheme.onSurface
                                    )
                                    Surface(
                                        shape = AppShapeTokens.RadiusXs,
                                        color = if (isSafe) EmeraldGreen.copy(alpha = 0.15f) else TrafficRed.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = opt.riskLevel,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = AppFontSize.micro, fontWeight = FontWeight.Bold),
                                            color = if (isSafe) EmeraldGreen else TrafficRed,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = opt.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = opt.explanation,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
