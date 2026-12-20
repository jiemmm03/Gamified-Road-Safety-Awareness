package com.example.gamifiedroadsafetyawareness.ui.screens

import android.widget.Toast
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.gamifiedroadsafetyawareness.auth.AuthManager
import com.example.gamifiedroadsafetyawareness.auth.UserRole
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.model.UserAccount
import com.example.gamifiedroadsafetyawareness.ui.components.AppButton
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.PoliceBadgeInsignia
import com.example.gamifiedroadsafetyawareness.ui.theme.*
import kotlinx.coroutines.launch

/**
 * RoadSafe AI — Super Admin Security & System Governance Control Center.
 *
 * Dedicated to SUPER_ADMIN role (Chief of Police / Municipal Super Administrator):
 * - Role Management: Promote/Demote between USER, ADMIN, and SUPER_ADMIN.
 * - Create new Administrator accounts directly with elevated credentials.
 * - Emergency System-Wide Operations: Global Leaderboard Reset & Global Quiz Reset.
 * - High-security confirmation dialogs and tamper-evident audit logging.
 */
@Composable
fun SuperAdminSecurityScreen(
    currentSuperAdminUsername: String,
    authManager: AuthManager,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val syncManager = remember { FirebaseSyncManager.getInstance() }
    val auditManager = remember { AuditManager(context) }

    var refreshTrigger by remember { mutableIntStateOf(0) }
    val allAccounts = remember(refreshTrigger) { authManager.getAllAccounts() }

    var userPendingRoleChange by remember { mutableStateOf<UserAccount?>(null) }
    var showCreateAdminDialog by remember { mutableStateOf(false) }
    var showResetLeaderboardConfirm by remember { mutableStateOf(false) }
    var showResetQuizConfirm by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    val adminCount = remember(allAccounts) { allAccounts.count { it.role.equals("ADMIN", ignoreCase = true) || it.role.equals("SUPER_ADMIN", ignoreCase = true) } }
    val userCount = remember(allAccounts) { allAccounts.count { it.role.equals("USER", ignoreCase = true) } }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PoliceBadgeInsignia(size = 36.dp)
                    Column {
                        Text(
                            text = "Super Admin Security",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Dagami MPS Executive Authority & Access Governance",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ── 2. Executive Authority Card ─────────────────────────────────────────
        item {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                elevation = 2
            ) {
                Column(modifier = Modifier.padding(Dimens.cardPadding)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(BadgeGold.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = BadgeGold, modifier = Modifier.size(24.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Executive Authority: @$currentSuperAdminUsername", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text("Unrestricted system oversight and credential control", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Active Admins: $adminCount", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Text("Registered Drivers: $userCount", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // ── 3. Administrative Role Hierarchy ────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "ADMINISTRATOR ROSTER & ROLES",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                    color = MaterialTheme.colorScheme.primary
                )

                FilledTonalButton(
                    onClick = { showCreateAdminDialog = true },
                    shape = AppShapeTokens.Button,
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Admin", fontSize = AppFontSize.label, fontWeight = FontWeight.Bold)
                }
            }
        }

        // List admins first, then all users
        items(allAccounts.sortedByDescending { it.role == "SUPER_ADMIN" || it.role == "ADMIN" }, key = { it.username }) { account ->
            val isSuperAdmin = account.role.equals("SUPER_ADMIN", ignoreCase = true)
            val isAdmin = account.role.equals("ADMIN", ignoreCase = true)

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSuperAdmin) Color(0xFF6B21A8).copy(alpha = 0.2f)
                                    else if (isAdmin) BadgeGold.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSuperAdmin) Icons.Rounded.VerifiedUser else if (isAdmin) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Person,
                                contentDescription = null,
                                tint = if (isSuperAdmin) Color(0xFF9333EA) else if (isAdmin) BadgeGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = account.displayName.ifBlank { "@${account.username}" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "@${account.username} • ${account.role.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Role Change Button (cannot modify own role)
                    if (!account.username.equals(currentSuperAdminUsername, ignoreCase = true)) {
                        OutlinedButton(
                            onClick = { userPendingRoleChange = account },
                            shape = AppShapeTokens.RadiusSm,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Change Role", fontSize = AppFontSize.caption, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Surface(
                            shape = AppShapeTokens.RadiusSm,
                            color = Color(0xFF6B21A8).copy(alpha = 0.15f)
                        ) {
                            Text("YOU", fontSize = AppFontSize.micro, fontWeight = FontWeight.Bold, color = Color(0xFF9333EA), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
            }
        }

        // ── 4. Emergency System Controls ────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "CRITICAL SYSTEM ACTIONS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                color = TrafficRed
            )
        }

        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(Dimens.cardPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Global Reset Operations",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "These operations permanently modify municipal data across both the local Room database and Cloud Firestore. Every operation is committed to the immutable audit ledger.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Reset Leaderboard
                    OutlinedButton(
                        onClick = { showResetLeaderboardConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapeTokens.Button,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TrafficRed)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Archive & Reset Municipal Leaderboard")
                    }

                    // Reset Quiz Performance
                    OutlinedButton(
                        onClick = { showResetQuizConfirm = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppShapeTokens.Button,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TrafficRed)
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reset System Quiz Performance Records")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(Dimens.spacingLarge)) }
    }

    // ── Change Role Dialog ──────────────────────────────────────────────────────
    if (userPendingRoleChange != null) {
        val target = userPendingRoleChange!!
        var selectedRole by remember { mutableStateOf(target.role.uppercase()) }

        AlertDialog(
            onDismissRequest = { userPendingRoleChange = null },
            icon = { Icon(Icons.Rounded.ManageAccounts, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Assign Role for @${target.username}") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Select the access level to grant to this account:")
                    listOf("USER" to "Regular Driver / Learner", "ADMIN" to "Traffic Officer (Full Administrative Access)", "SUPER_ADMIN" to "Executive Super Administrator").forEach { (r, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedRole = r }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selectedRole == r, onClick = { selectedRole = r })
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(r, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(desc, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mappedRole = when (selectedRole) {
                            "SUPER_ADMIN" -> UserRole.SUPER_ADMIN
                            "ADMIN" -> UserRole.ADMIN
                            else -> UserRole.USER
                        }
                        authManager.updateCachedRole(target.username, mappedRole)
                        authManager.updateUserProfile(
                            username = target.username,
                            displayName = target.displayName,
                            contactNumber = target.contactNumber,
                            age = target.age,
                            gender = target.gender,
                            role = mappedRole
                        )
                        auditManager.logAction(
                            userId = currentSuperAdminUsername,
                            fullName = currentSuperAdminUsername,
                            username = currentSuperAdminUsername,
                            role = "SUPER_ADMIN",
                            actionType = ActionType.ROLE_CHANGED,
                            module = AuditModule.USER_MANAGEMENT,
                            description = "Super Admin changed role of @${target.username} to $selectedRole",
                            previousValue = target.role,
                            newValue = selectedRole,
                            result = AuditResult.SUCCESS,
                            riskLevel = RiskLevel.HIGH
                        )
                        Toast.makeText(context, "Role updated to $selectedRole for @${target.username}", Toast.LENGTH_SHORT).show()
                        refreshTrigger++
                        userPendingRoleChange = null
                    }
                ) {
                    Text("Confirm Role Change")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { userPendingRoleChange = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ── Create Admin Dialog ─────────────────────────────────────────────────────
    if (showCreateAdminDialog) {
        var adminUser by remember { mutableStateOf("") }
        var adminPass by remember { mutableStateOf("") }
        var adminName by remember { mutableStateOf("") }
        var adminContact by remember { mutableStateOf("") }
        var adminIsSuper by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showCreateAdminDialog = false }) {
            ResponsiveModalSurface(
                header = {
                    Text("Provision Administrator", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    Text("Create a new officer account with administrative command authority.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                footer = {
                    OutlinedButton(onClick = { showCreateAdminDialog = false }, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (adminUser.isBlank() || adminPass.isBlank() || adminName.isBlank()) return@Button
                            val role = if (adminIsSuper) UserRole.SUPER_ADMIN else UserRole.ADMIN
                            val ok = authManager.registerAccount(
                                username = adminUser.trim().lowercase(),
                                password = adminPass,
                                role = role,
                                displayName = adminName.trim(),
                                contactNumber = adminContact.trim()
                            )
                            if (ok) {
                                auditManager.logAction(
                                    userId = currentSuperAdminUsername,
                                    fullName = currentSuperAdminUsername,
                                    username = currentSuperAdminUsername,
                                    role = "SUPER_ADMIN",
                                    actionType = ActionType.USER_CREATED,
                                    module = AuditModule.USER_MANAGEMENT,
                                    description = "Super Admin provisioned new ${role.backendValue}: @${adminUser.trim()}",
                                    result = AuditResult.SUCCESS,
                                    riskLevel = RiskLevel.HIGH
                                )
                                Toast.makeText(context, "Administrator @${adminUser.trim()} provisioned successfully", Toast.LENGTH_SHORT).show()
                                refreshTrigger++
                                showCreateAdminDialog = false
                            } else {
                                Toast.makeText(context, "Username already exists or registration failed", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = adminUser.isNotBlank() && adminPass.isNotBlank() && adminName.isNotBlank()
                    ) {
                        Text("Create Officer")
                    }
                }
            ) {
                OutlinedTextField(value = adminUser, onValueChange = { adminUser = it }, label = { Text("Username*") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = adminName, onValueChange = { adminName = it }, label = { Text("Officer Full Name*") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = adminContact, onValueChange = { adminContact = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = adminPass, onValueChange = { adminPass = it }, label = { Text("Temporary Password*") }, modifier = Modifier.fillMaxWidth(), singleLine = true)

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = adminIsSuper, onCheckedChange = { adminIsSuper = it })
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Grant Super Administrator Authority", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    // ── Global Leaderboard Reset Dialog ─────────────────────────────────────────
    if (showResetLeaderboardConfirm) {
        AlertDialog(
            onDismissRequest = { showResetLeaderboardConfirm = false },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = TrafficRed) },
            title = { Text("Archive & Reset Leaderboard?") },
            text = {
                Text("This will archive current rankings to the Cloud Firestore 'ranking_history' collection, reset all active driver levels and streaks to baseline, and record a critical audit event.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        isProcessing = true
                        scope.launch {
                            val res = syncManager.resetCloudLeaderboard(adminUsername = currentSuperAdminUsername)
                            isProcessing = false
                            showResetLeaderboardConfirm = false
                            when (res) {
                                is FirebaseSyncManager.RankingResetResult.Success -> {
                                    Toast.makeText(context, "Leaderboard reset complete: ${res.usersReset} drivers archived", Toast.LENGTH_LONG).show()
                                }
                                is FirebaseSyncManager.RankingResetResult.Failure -> {
                                    Toast.makeText(context, "Leaderboard reset failed: ${res.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficRed)
                ) {
                    Text("Confirm Reset", color = PureWhite)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetLeaderboardConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ── Global Quiz Reset Dialog ────────────────────────────────────────────────
    if (showResetQuizConfirm) {
        AlertDialog(
            onDismissRequest = { showResetQuizConfirm = false },
            icon = { Icon(Icons.Rounded.Warning, contentDescription = null, tint = TrafficRed) },
            title = { Text("Reset Quiz Performance Records?") },
            text = {
                Text("This will purge all past quiz attempt history and reset quizzes completed counters across the municipality. User profiles and accounts will NOT be deleted.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        isProcessing = true
                        scope.launch {
                            val res = syncManager.resetCloudQuizAttempts(adminUsername = currentSuperAdminUsername)
                            isProcessing = false
                            showResetQuizConfirm = false
                            when (res) {
                                is FirebaseSyncManager.QuizResetResult.Success -> {
                                    Toast.makeText(context, "Quiz records reset complete: ${res.attemptsReset} attempts purged", Toast.LENGTH_LONG).show()
                                }
                                is FirebaseSyncManager.QuizResetResult.Failure -> {
                                    Toast.makeText(context, "Quiz reset failed: ${res.message}", Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = TrafficRed)
                ) {
                    Text("Confirm Reset", color = PureWhite)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showResetQuizConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
