package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.model.LanguageManager
import com.example.gamifiedroadsafetyawareness.ui.components.AppCard
import com.example.gamifiedroadsafetyawareness.ui.components.ConfirmActionDialog
import com.example.gamifiedroadsafetyawareness.ui.theme.AppTypeScale
import com.example.gamifiedroadsafetyawareness.ui.theme.LocalResponsiveWindow
import com.example.gamifiedroadsafetyawareness.ui.theme.TrafficRed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    isAdmin: Boolean = false,
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToAccountSecurity: () -> Unit,
    onNavigateToUserManagement: () -> Unit = {},
    onNavigateToSystemSettings: () -> Unit = {},
    onNavigateToSecurity: () -> Unit = {},
    onNavigateToAuditTrail: () -> Unit = {},
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }
    var showHelpDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
    var darkModeEnabled by rememberSaveable { mutableStateOf(false) }

    val windowInfo = LocalResponsiveWindow.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(8.dp))
        }

        item { SectionLabel(if (isAdmin) "Admin Account" else stringResource(R.string.settings_section_account)) }
        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(
                        icon = Icons.Rounded.Person,
                        label = if (isAdmin) "Admin Profile" else "Profile",
                        onClick = onNavigateToProfile
                    )
                    SettingsRow(
                        icon = Icons.Rounded.Security,
                        label = "Change Password",
                        onClick = onNavigateToAccountSecurity
                    )
                    if (isAdmin) {
                        SettingsRow(
                            icon = Icons.Rounded.Person,
                            label = "User Management",
                            onClick = onNavigateToUserManagement
                        )
                    }
                }
            }
        }

        item { SectionLabel(stringResource(R.string.settings_section_preferences)) }
        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    SettingsToggleRow(
                        icon = Icons.Rounded.Notifications,
                        label = stringResource(R.string.settings_notifications),
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it }
                    )
                    if (!isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.settings_language),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = currentLanguage == LanguageManager.ENGLISH,
                                    onClick = { onLanguageChange(LanguageManager.ENGLISH) }
                                )
                                Text(
                                    text = stringResource(R.string.settings_language_english),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.clickable { onLanguageChange(LanguageManager.ENGLISH) }
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(
                                    selected = currentLanguage == LanguageManager.TAGALOG,
                                    onClick = { onLanguageChange(LanguageManager.TAGALOG) }
                                )
                                Text(
                                    text = stringResource(R.string.settings_language_tagalog),
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.clickable { onLanguageChange(LanguageManager.TAGALOG) }
                                )
                            }
                        }
                        SettingsToggleRow(
                            icon = Icons.Rounded.DarkMode,
                            label = stringResource(R.string.settings_dark_mode),
                            checked = darkModeEnabled,
                            onCheckedChange = { darkModeEnabled = it }
                        )
                    } else {
                        SettingsRow(
                            icon = Icons.Rounded.Security,
                            label = "System Preferences",
                            onClick = onNavigateToSystemSettings
                        )
                        SettingsRow(
                            icon = Icons.Rounded.Security,
                            label = "Security",
                            onClick = onNavigateToSecurity
                        )
                        SettingsRow(
                            icon = Icons.Rounded.PrivacyTip,
                            label = "Audit Trail",
                            onClick = onNavigateToAuditTrail
                        )
                    }
                }
            }
        }

        item { SectionLabel(stringResource(R.string.settings_section_support)) }
        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(
                        icon = Icons.Rounded.PrivacyTip,
                        label = "Help & Support",
                        onClick = { showHelpDialog = true }
                    )
                    if (!isAdmin) {
                        SettingsRow(
                            icon = Icons.Rounded.PrivacyTip,
                            label = "Privacy Policy",
                            onClick = { showPrivacyDialog = true }
                        )
                    }
                    SettingsRow(
                        icon = Icons.Rounded.Person,
                        label = if (isAdmin) "About System" else "About App",
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }

        item { SectionLabel(stringResource(R.string.settings_section_account_actions)) }
        item {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column {
                    SettingsRow(
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        label = "Sign Out",
                        onClick = { showLogoutConfirm = true },
                        tint = TrafficRed
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showLogoutConfirm) {
        ConfirmActionDialog(
            title = stringResource(R.string.settings_log_out_confirm_title),
            message = stringResource(R.string.settings_log_out_confirm_message),
            confirmLabel = stringResource(R.string.settings_log_out),
            destructive = false,
            onConfirm = {
                showLogoutConfirm = false
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }

    if (showHelpDialog) {
        ConfirmActionDialog(
            title = "Help & Support",
            message = stringResource(R.string.settings_help_body),
            confirmLabel = "Close",
            destructive = false,
            onConfirm = { showHelpDialog = false },
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showPrivacyDialog) {
        ConfirmActionDialog(
            title = "Privacy Policy",
            message = stringResource(R.string.settings_privacy_body),
            confirmLabel = "Close",
            destructive = false,
            onConfirm = { showPrivacyDialog = false },
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showAboutDialog) {
        ConfirmActionDialog(
            title = if (isAdmin) "About System" else "About App",
            message = stringResource(R.string.settings_about_body),
            confirmLabel = "Close",
            destructive = false,
            onConfirm = { showAboutDialog = false },
            onDismiss = { showAboutDialog = false }
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = AppTypeScale.eyebrowLabel,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (tint == TrafficRed) TrafficRed else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
