package com.example.gamifiedroadsafetyawareness.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.gamifiedroadsafetyawareness.audit.ActionType
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.audit.AuditResult
import com.example.gamifiedroadsafetyawareness.audit.Module as AuditModule
import com.example.gamifiedroadsafetyawareness.audit.RiskLevel
import com.example.gamifiedroadsafetyawareness.model.GamificationConstants
import com.example.gamifiedroadsafetyawareness.model.LearningModule
import com.example.gamifiedroadsafetyawareness.model.MockData
import com.example.gamifiedroadsafetyawareness.model.ModuleType
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * RoadSafe AI — Complete Learning Module & Curriculum Management Screen.
 *
 * Full mobile parity with Web Admin Tab 3:
 * - View road safety educational curriculum.
 * - Real-time enable/disable switches synced to Firestore.
 * - Create new topic modules.
 * - Edit existing module metadata and XP rewards.
 * - Delete modules with confirmation dialog and audit logging.
 */
@Composable
fun AdminModuleManagementScreen(
    currentAdminUsername: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val auditManager = remember { AuditManager(context) }
    var refreshTrigger by remember { mutableIntStateOf(0) }

    var modulesList by remember {
        mutableStateOf(MockData.learningModules.sortedBy { it.moduleType.ordinal }.toMutableList())
    }

    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var moduleToEdit by remember { mutableStateOf<LearningModule?>(null) }
    var moduleToDelete by remember { mutableStateOf<LearningModule?>(null) }

    val filteredModules = remember(modulesList, searchQuery, refreshTrigger) {
        modulesList.filter { m ->
            searchQuery.isBlank() ||
                m.title.contains(searchQuery, ignoreCase = true) ||
                m.description.contains(searchQuery, ignoreCase = true)
        }
    }

    val totalCount = modulesList.size
    val enabledCount = remember(modulesList, refreshTrigger) {
        modulesList.count { GamificationConstants.ContentSettings.isModuleEnabled(it.id) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = Dimens.dashboardHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── 1. Top Header & Action ──────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Module Curriculum",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$enabledCount of $totalCount modules active for drivers",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalButton(
                    onClick = { showCreateDialog = true },
                    shape = AppShapeTokens.Button,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = PureWhite
                    )
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Module", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // ── 2. Search Bar ───────────────────────────────────────────────────────
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search modules by title or description...") },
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

        // ── 3. Module List ──────────────────────────────────────────────────────
        items(filteredModules, key = { it.id }) { module ->
            key(refreshTrigger) {
                ModuleManagementCard(
                    module = module,
                    onToggle = { enabled ->
                        GamificationConstants.ContentSettings.setModuleEnabled(module.id, enabled)
                        com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager.getInstance()
                            .syncModuleSetting(module.id, enabled)
                        auditManager.logAction(
                            userId = currentAdminUsername,
                            fullName = currentAdminUsername,
                            username = currentAdminUsername,
                            role = "ADMIN",
                            actionType = ActionType.RECORD_EDITED,
                            module = AuditModule.CONTENT_DATA,
                            description = "${if (enabled) "Enabled" else "Disabled"} module: ${module.title}",
                            previousValue = (!enabled).toString(),
                            newValue = enabled.toString(),
                            result = AuditResult.SUCCESS,
                            riskLevel = RiskLevel.MEDIUM
                        )
                        refreshTrigger++
                    },
                    onEdit = { moduleToEdit = module },
                    onDelete = { moduleToDelete = module }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
    }

    // ── Create Module Dialog ────────────────────────────────────────────────────
    if (showCreateDialog) {
        var modTitle by remember { mutableStateOf("") }
        var modDesc by remember { mutableStateOf("") }
        var modXp by remember { mutableStateOf("100") }
        var modType by remember { mutableStateOf(ModuleType.EASY) }

        Dialog(onDismissRequest = { showCreateDialog = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Create Learning Module", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))

                    OutlinedTextField(value = modTitle, onValueChange = { modTitle = it }, label = { Text("Module Title*") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = modDesc, onValueChange = { modDesc = it }, label = { Text("Description*") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(value = modXp, onValueChange = { modXp = it }, label = { Text("XP Reward") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(ModuleType.EASY, ModuleType.MEDIUM, ModuleType.HARD).forEach { t ->
                            FilterChip(selected = modType == t, onClick = { modType = t }, label = { Text(t.label) }, modifier = Modifier.weight(1f))
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { showCreateDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (modTitle.isBlank()) return@Button
                                val newId = "mod_${System.currentTimeMillis()}"
                                val newMod = LearningModule(
                                    id = newId,
                                    title = modTitle.trim(),
                                    description = modDesc.trim(),
                                    progressPercentage = 0f,
                                    status = "Up Next",
                                    moduleType = modType,
                                    xpReward = modXp.toIntOrNull() ?: 100
                                )
                                modulesList.add(newMod)
                                GamificationConstants.ContentSettings.setModuleEnabled(newId, true)
                                auditManager.logAction(
                                    userId = currentAdminUsername,
                                    fullName = currentAdminUsername,
                                    username = currentAdminUsername,
                                    role = "ADMIN",
                                    actionType = ActionType.RECORD_CREATED,
                                    module = AuditModule.CONTENT_DATA,
                                    description = "Admin created new learning module: $modTitle",
                                    result = AuditResult.SUCCESS,
                                    riskLevel = RiskLevel.MEDIUM
                                )
                                Toast.makeText(context, "Module created successfully", Toast.LENGTH_SHORT).show()
                                refreshTrigger++
                                showCreateDialog = false
                            },
                            modifier = Modifier.weight(1f),
                            enabled = modTitle.isNotBlank()
                        ) {
                            Text("Create Module")
                        }
                    }
                }
            }
        }
    }

    // ── Edit Module Dialog ──────────────────────────────────────────────────────
    if (moduleToEdit != null) {
        val target = moduleToEdit!!
        var editTitle by remember { mutableStateOf(target.title) }
        var editDesc by remember { mutableStateOf(target.description) }
        var editXp by remember { mutableStateOf(target.xpReward.toString()) }

        Dialog(onDismissRequest = { moduleToEdit = null }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Edit Module: ${target.title}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))

                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it }, label = { Text("Module Title*") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = editDesc, onValueChange = { editDesc = it }, label = { Text("Description*") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    OutlinedTextField(value = editXp, onValueChange = { editXp = it }, label = { Text("XP Reward") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { moduleToEdit = null }, modifier = Modifier.weight(1f)) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val idx = modulesList.indexOfFirst { it.id == target.id }
                                if (idx >= 0) {
                                    modulesList[idx] = target.copy(
                                        title = editTitle.trim(),
                                        description = editDesc.trim(),
                                        xpReward = editXp.toIntOrNull() ?: target.xpReward
                                    )
                                }
                                auditManager.logAction(
                                    userId = currentAdminUsername,
                                    fullName = currentAdminUsername,
                                    username = currentAdminUsername,
                                    role = "ADMIN",
                                    actionType = ActionType.RECORD_EDITED,
                                    module = AuditModule.CONTENT_DATA,
                                    description = "Edited module: $editTitle",
                                    result = AuditResult.SUCCESS,
                                    riskLevel = RiskLevel.LOW
                                )
                                Toast.makeText(context, "Module updated", Toast.LENGTH_SHORT).show()
                                refreshTrigger++
                                moduleToEdit = null
                            },
                            modifier = Modifier.weight(1f),
                            enabled = editTitle.isNotBlank()
                        ) {
                            Text("Save Changes")
                        }
                    }
                }
            }
        }
    }

    // ── Delete Module Dialog ────────────────────────────────────────────────────
    if (moduleToDelete != null) {
        val target = moduleToDelete!!
        AlertDialog(
            onDismissRequest = { moduleToDelete = null },
            icon = { Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = TrafficRed) },
            title = { Text("Delete Module?") },
            text = { Text("Are you sure you want to remove '${target.title}' from the curriculum? This action is recorded in the audit trail.") },
            confirmButton = {
                Button(
                    onClick = {
                        modulesList.removeAll { it.id == target.id }
                        auditManager.logAction(
                            userId = currentAdminUsername,
                            fullName = currentAdminUsername,
                            username = currentAdminUsername,
                            role = "ADMIN",
                            actionType = ActionType.RECORD_DELETED,
                            module = AuditModule.CONTENT_DATA,
                            description = "Deleted curriculum module: ${target.title}",
                            result = AuditResult.SUCCESS,
                            riskLevel = RiskLevel.HIGH
                        )
                        Toast.makeText(context, "Module deleted", Toast.LENGTH_SHORT).show()
                        refreshTrigger++
                        moduleToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficRed)
                ) {
                    Text("Delete", color = PureWhite)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { moduleToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ModuleManagementCard(
    module: LearningModule,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var enabled by remember(module.id) {
        mutableStateOf(GamificationConstants.ContentSettings.isModuleEnabled(module.id))
    }
    val xpReward = remember(module.id, module.xpReward) {
        GamificationConstants.ModuleXp.getModuleXp(module.id).takeIf { it > 0 } ?: module.xpReward
    }

    AppCard(modifier = Modifier.fillMaxWidth(), elevation = 2) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = module.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        enabled = it
                        onToggle(it)
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = module.moduleType.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+$xpReward XP".uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (!enabled) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(TrafficRed.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "LOCKED",
                                style = MaterialTheme.typography.labelSmall,
                                color = TrafficRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = TrafficRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
