package com.example.gamifiedroadsafetyawareness.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Centralized spacing, sizing, and elevation tokens for the RoadSafe AI
 * design system.  All values follow a strict **4 dp** base grid.
 */
object Dimens {
    // ── 4dp Grid Spacing Scale ──────────────────────────────────────────────
    val spacingTiny = 4.dp       // Hairline gaps, icon-to-text micro spacing
    val spacingXSmall = 6.dp     // Title-to-description gaps
    val spacingSmall = 8.dp      // Tight element grouping
    val spacingMedSmall = 12.dp  // Form field spacing, inter-card spacing
    val spacingMedium = 16.dp    // Standard card padding, inter-section gaps
    val spacingMedLarge = 20.dp  // Screen horizontal padding, card internal
    val spacingLarge = 24.dp     // Section spacing
    val spacingExtraLarge = 32.dp // Major section breaks

    // ── Screen-Level Layout ────────────────────────────────────────────────
    val screenHorizontalPadding = 20.dp
    val screenVerticalPadding = 16.dp

    // ── Corner Radii ───────────────────────────────────────────────────────
    val cornerRadiusSmall = 8.dp
    val cornerRadiusMedium = 12.dp
    val cornerRadiusLarge = 16.dp
    val cornerRadiusXLarge = 20.dp

    // ── Dashboard / Card System ────────────────────────────────────────────
    val cardCornerRadius = 16.dp
    val cardPadding = 20.dp
    val dashboardHorizontalPadding = 20.dp
    val cardVerticalSpacing = 16.dp
    val iconContainerSize = 48.dp
    val iconToTitleSpacing = 16.dp
    val titleToDescriptionSpacing = 6.dp

    // ── Component Sizes ────────────────────────────────────────────────────
    val buttonHeight = 48.dp
    val buttonHeightSmall = 40.dp
    val inputFieldHeight = 54.dp
    val topBarButtonSize = 40.dp
    val bottomNavIconSize = 24.dp
    val avatarSizeSmall = 40.dp
    val avatarSizeMedium = 64.dp
    val avatarSizeLarge = 88.dp

    // ── Elevations ─────────────────────────────────────────────────────────
    val elevationNone = 0.dp
    val elevationLow = 2.dp
    val elevationMedium = 4.dp
    val elevationHigh = 8.dp
}
