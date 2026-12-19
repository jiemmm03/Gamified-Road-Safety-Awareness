package com.example.gamifiedroadsafetyawareness.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import com.example.gamifiedroadsafetyawareness.ui.theme.*

/**
 * Dedicated management command center screen for administrative control functions.
 * Houses User Management, Module Management, Question Bank, Simulations,
 * Gamification, Answer Review, AI Activity, and System Configuration.
 */
@Composable
fun AdminManagementScreen(
    onManageUsers: () -> Unit,
    onManageModules: () -> Unit,
    onManageQuestions: () -> Unit = {},
    onManageKnowledgeLevels: () -> Unit = {},
    onManageSimulations: () -> Unit = {},
    onReviewAnswers: () -> Unit = {},
    onViewAiActivity: () -> Unit = {},
    onSystemSettings: () -> Unit = {},
    onVerifyIds: () -> Unit = {},
    onSuperAdminSecurity: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val windowInfo = LocalResponsiveWindow.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = windowInfo.horizontalPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.cardVerticalSpacing)
    ) {
        // ── Header ──────────────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingLarge))
            Text(
                text = "Command & Management",
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(Dimens.spacingTiny))
            Text(
                text = "Full administrative governance: accounts, curriculum, exams, trials, and policy configuration.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // ── Management Cards Grid ───────────────────────────────────────────
        item {
            val managementCards = mutableListOf(
                AdminHubCardSpec(
                    title = "User Management",
                    description = "Search, review, register, edit, and manage user accounts.",
                    icon = Icons.Rounded.ManageAccounts,
                    iconTint = MaterialTheme.colorScheme.primary,
                    onClick = onManageUsers
                ),
                AdminHubCardSpec(
                    title = "Module Curriculum",
                    description = "Manage road safety modules, lessons, and visibility.",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    onClick = onManageModules
                ),
                AdminHubCardSpec(
                    title = "Question Bank",
                    description = "Create, edit, randomize, and manage 60+ licensing questions.",
                    icon = Icons.Rounded.Quiz,
                    iconTint = AmberYellow,
                    onClick = onManageQuestions
                ),
                AdminHubCardSpec(
                    title = "Knowledge Levels (1–60)",
                    description = "Author 60 progressive levels, assign questions, and manage progression resets.",
                    icon = Icons.Rounded.School,
                    iconTint = BadgeGold,
                    onClick = onManageKnowledgeLevels
                ),
                AdminHubCardSpec(
                    title = "Hazard Decision Trials",
                    description = "Review 20 situational scenarios, friction loss, and test decisions.",
                    icon = Icons.Rounded.Psychology,
                    iconTint = EmeraldGreen,
                    onClick = onManageSimulations
                ),
                AdminHubCardSpec(
                    title = "Answer Review",
                    description = "Inspect individual submitted attempts and question answers.",
                    icon = Icons.Rounded.RateReview,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    onClick = onReviewAnswers
                ),
                AdminHubCardSpec(
                    title = "ID Verification",
                    description = "Review learner ID photos on this phone, then approve, reject, or ask for a new photo.",
                    icon = Icons.Rounded.VerifiedUser,
                    iconTint = Color(0xFF2E7D32),
                    onClick = onVerifyIds
                ),
                AdminHubCardSpec(
                    title = "AI Activity Feed",
                    description = "Live stream of driver AI coaching queries and topic telemetry.",
                    icon = Icons.Rounded.SmartToy,
                    iconTint = InfoBlue,
                    onClick = onViewAiActivity
                ),
                AdminHubCardSpec(
                    title = "System Control Center",
                    description = "Configure passing thresholds, timers, languages, and maintenance.",
                    icon = Icons.Rounded.Tune,
                    iconTint = NavyPrimary,
                    onClick = onSystemSettings
                )
            )

            if (onSuperAdminSecurity != null) {
                managementCards.add(
                    AdminHubCardSpec(
                        title = "Super Admin Security & Governance",
                        description = "Executive role promotion, account resets, and municipal security controls.",
                        icon = Icons.Rounded.Security,
                        iconTint = Color(0xFF9333EA),
                        onClick = onSuperAdminSecurity
                    )
                )
            }

            AdminHubCardGrid(cards = managementCards)
        }

        // ── Bottom safe-area spacer ─────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(Dimens.spacingMedium))
        }
    }
}
