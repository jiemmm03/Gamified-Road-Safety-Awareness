package com.example.gamifiedroadsafetyawareness.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Centralised shape tokens for the entire RoadSafe AI application.
 *
 * Replaces scattered hardcoded `RoundedCornerShape(…)` values with a single
 * source of truth so every card, button, chip, and dialog uses the same radii.
 */
val AppShapes = Shapes(
    // Chips, small badges, toggle indicators
    extraSmall = RoundedCornerShape(6.dp),
    // Input fields, search bars, small buttons
    small = RoundedCornerShape(10.dp),
    // Cards, dialogs, bottom sheets
    medium = RoundedCornerShape(16.dp),
    // Large cards, modal surfaces
    large = RoundedCornerShape(20.dp),
    // Hero cards, bottom navigation surface
    extraLarge = RoundedCornerShape(24.dp)
)

/**
 * Named shape aliases for semantic usage throughout the codebase.
 * These reference the same underlying shape values for clarity.
 */
object AppShapeTokens {
    // ── Corner radius scale: the only radii screens should use ──
    /** 4 dp: progress bars, tiny tags. */
    val RadiusXs = RoundedCornerShape(4.dp)
    /** 8 dp: badges, small chips, thumbnails. */
    val RadiusSm = RoundedCornerShape(8.dp)
    /** 12 dp: buttons, inputs, inner panels. */
    val RadiusMd = RoundedCornerShape(12.dp)
    /** 16 dp: cards. */
    val RadiusLg = RoundedCornerShape(16.dp)
    /** 20 dp: dialogs, large hero cards. */
    val RadiusXl = RoundedCornerShape(20.dp)

    val Card = RoundedCornerShape(16.dp)
    val CardLarge = RoundedCornerShape(20.dp)
    val Button = RoundedCornerShape(12.dp)
    val ButtonSmall = RoundedCornerShape(12.dp)
    val InputField = RoundedCornerShape(12.dp)
    val Chip = RoundedCornerShape(8.dp)
    val Dialog = RoundedCornerShape(20.dp)
    val TopBarButton = RoundedCornerShape(12.dp)
    val BottomNavSurface = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
    val Badge = RoundedCornerShape(8.dp)
    val ProgressBar = RoundedCornerShape(4.dp)
}
