package com.example.gamifiedroadsafetyawareness.ui.theme

import androidx.compose.ui.graphics.Color

// ══════════════════════════════════════════════════════════════════════════
// 🇵🇭 PHILIPPINE TRAFFIC & DRIVER SAFETY COMMAND IDENTITY PALETTE
// ══════════════════════════════════════════════════════════════════════════

// ── Primary Authority Navy ──
val TacticalNavy = Color(0xFF0A1E36)        // Institutional dark navy — command presence & authority
val CommandNavy = Color(0xFF0E2344)         // Deep precinct command navy — cards & top app bars
val NavyPrimary = Color(0xFF102A43)         // Primary identity anchor (slightly lifted for contrast)
val GraphiteInk = Color(0xFF0C1424)         // High-contrast deep slate text base

// ── Secondary Safety Blue ──
val PatrolBlue = Color(0xFF1B3D78)          // Safety patrol blue — secondary & interactive highlights
val PoliceBlue = PatrolBlue                 // Royal safety blue
val PoliceLightBlue = Color(0xFF2563EB)     // Bright safety accent for indicators & links
val GuardianIndigo = NavyPrimary
val WarmCoral = PoliceBlue

// ── Official Brass Badge Gold & Rank Metals ──
val BadgeGold = Color(0xFFD4A72C)           // Official brass safety badge gold
val GoldMetallic = Color(0xFFE5B83B)        // Highlight shimmer & star emblems
val BrassBronze = Color(0xFF9A7B2C)         // Subdued official brass borders
val SoftGold = Color(0xFFF2D77A)            // Soft gold for light emphasis

// ── Traffic Enforcement Semantic Colors ──
val SirenRed = Color(0xFFDC3545)            // Emergency siren / violation / critical restricted action
val TrafficRed = SirenRed
val HazardAmber = Color(0xFFF59E0B)         // Road hazard / caution / advisory notification
val AmberYellow = HazardAmber
val ClearRoadGreen = Color(0xFF16803C)      // Cleared inspection / passing / authorized road permit
val EmeraldGreen = ClearRoadGreen
val InfoBlue = PoliceLightBlue              // Official notice / informative bulletin

val SemanticSuccess = ClearRoadGreen
val SemanticWarning = HazardAmber
val SemanticError = SirenRed
val SemanticInfo = PoliceLightBlue

// ── Police Console Neutral Surfaces ──
val PureWhite = Color(0xFFFFFFFF)           // Clean police badge white
val CoolSteelGray = Color(0xFFF7F9FC)       // Light background surface (slightly warmer)
val LightGray = CoolSteelGray
val SlateGray = Color(0xFF64748B)           // Muted secondary telemetry text
val SteelBorder = Color(0xFFCBD5E1)         // Official hairline card border
val PrimaryText = Color(0xFF172B4D)         // Primary text for light theme
val SecondaryText = Color(0xFF64748B)       // Secondary descriptive text

// ── Semantic Category Accents ──
val AdminPurple = Color(0xFF5B4E8C)         // Internal affairs / audit trail badge
val NeutralGray = Color(0xFF6B7280)

// ── Defined Container Tints (Light Theme) ──
val NavyContainerLight = Color(0xFFE8EDF4)  // Navy-tinted container
val GoldContainerLight = Color(0xFFFBF3DD)  // Gold-tinted container
val GreenContainerLight = Color(0xFFE6F4EA) // Success container
val RedContainerLight = Color(0xFFFDE8EA)   // Error container
val BlueContainerLight = Color(0xFFE8F0FE)  // Info container

// ── Tactical Night Patrol (Dark Theme) ──
val DarkBackground = Color(0xFF08101E)      // Night patrol dark navy base
val DarkSurface = Color(0xFF0F1C33)         // Elevated night command console surface
val DarkSurfaceElevated = Color(0xFF162747) // Tactical card container surface
val DarkOutline = Color(0xFF253B66)         // Visible night patrol hairline divider
val DarkOnBackground = Color(0xFFF1F5F9)    // Night vision high-clarity text
val DarkOnSurfaceVariant = Color(0xFF94A3B8)// Muted secondary telemetry

// Pre-mixed solid container tints for dark mode
val IndigoContainerDark = Color(0xFF152A4E)
val CoralContainerDark = Color(0xFF1B3864)
val EmeraldContainerDark = Color(0xFF0A3324)
val AmberContainerDark = Color(0xFF452F08)
val TrafficRedContainerDark = Color(0xFF481212)
val GoldContainerDark = Color(0xFF453609)

// ── RoadSafe AI Premium Splash Identity Palette ──
val SplashPrimaryNavy = Color(0xFF101D35)
val SplashDeepNavy = Color(0xFF071326)
val SplashSecondaryNavy = Color(0xFF142B50)
val SplashPrimaryGold = Color(0xFFD4AF37)
val SplashLightGold = Color(0xFFF5D77B)
val SplashWhite = Color(0xFFFFFFFF)
val SplashSoftGray = Color(0xFFD9DEE8)