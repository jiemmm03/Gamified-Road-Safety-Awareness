package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.ui.theme.ViewportHeightClass
import com.example.gamifiedroadsafetyawareness.ui.theme.ViewportWidthClass
import com.example.gamifiedroadsafetyawareness.ui.theme.computeResponsiveWindowInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Automated verification of the universal responsive layout engine across all 15 target
 * viewport widths (320..1920 dp), portrait & landscape orientations, and accessibility font scales.
 */
class ResponsiveLayoutSystemTest {

    private val targetViewportWidths = listOf(
        320, 360, 375, 390, 412, 430, 480,
        600, 768, 820, 1024, 1280, 1366, 1440, 1920
    )

    @Test
    fun allFifteenViewportWidths_preventVerticalLetterWrappingAndDrawerOverflow() {
        val sampleHeights = listOf(360, 568, 640, 800, 915, 1080, 1366)

        for (width in targetViewportWidths) {
            for (height in sampleHeights) {
                val info = computeResponsiveWindowInfo(widthDp = width, heightDp = height, fontScale = 1.0f)

                // 1. Touch targets must meet mobile accessibility guidelines (>= 44-48dp)
                assertTrue(
                    "Touch target must be >= 44dp at ${width}x${height}",
                    info.minTouchTargetDp >= 44
                )

                // 2. Navigation drawer must always leave >= 44dp dismiss scrim on small phones
                //    and cap cleanly at <= 328dp on tablets/desktop
                assertTrue(
                    "Drawer width (${info.drawerWidthDp}) must leave >= 44dp scrim on ${width}dp screen",
                    info.drawerWidthDp <= width - 44
                )
                assertTrue(
                    "Drawer width (${info.drawerWidthDp}) must be >= 240dp and <= 328dp",
                    info.drawerWidthDp in 240..328
                )

                // 3. 4-stat KPI grids must guarantee >= 120dp per card so labels never wrap vertically letter-by-letter
                val railReserve = if (info.useNavigationRail) 80 else 0
                val contentWidth = (width - railReserve - info.horizontalPaddingDp * 2)
                    .coerceAtMost(info.dashboardMaxWidthDp)
                val cardWidth4 = (contentWidth - info.gridSpacingDp * (info.fourStatColumns - 1)) / info.fourStatColumns
                assertTrue(
                    "4-stat KPI card width ($cardWidth4 dp) is too narrow at ${width}x${height} (cols=${info.fourStatColumns})",
                    cardWidth4 >= 120
                )

                // 4. 3-stat grids must guarantee >= 92dp per card
                val cardWidth3 = (contentWidth - info.gridSpacingDp * (info.threeStatColumns - 1)) / info.threeStatColumns
                assertTrue(
                    "3-stat KPI card width ($cardWidth3 dp) is too narrow at ${width}x${height} (cols=${info.threeStatColumns})",
                    cardWidth3 >= 92
                )

                // 5. Modals must always fit within the viewport with safe margins
                assertTrue(
                    "Modal max width (${info.modalMaxWidthDp}) must not exceed viewport ($width)",
                    info.modalMaxWidthDp <= width
                )
                assertTrue(
                    "Modal max height (${info.modalMaxHeightDp}) must fit inside viewport height ($height)",
                    info.modalMaxHeightDp <= height
                )

                // 6. Simulation 16:9 scene bound must leave vertical room for question & choices in 360dp landscape
                if (height <= 360) {
                    assertTrue(
                        "Simulation scene max height (${info.simulationSceneMaxHeightDp}) too tall for ${height}dp landscape",
                        info.simulationSceneMaxHeightDp <= 188
                    )
                }
            }
        }
    }

    @Test
    fun breakpointClassesAndNavigationMode_adaptCorrectlyAcrossPhonesFoldablesTabletsAndDesktops() {
        val smallPhone = computeResponsiveWindowInfo(widthDp = 320, heightDp = 568)
        assertEquals(ViewportWidthClass.EXTRA_COMPACT, smallPhone.widthClass)
        assertEquals(ViewportHeightClass.MEDIUM, smallPhone.heightClass)
        assertFalse(smallPhone.useNavigationRail)
        assertEquals(2, smallPhone.fourStatColumns)
        assertEquals(1, smallPhone.threeStatColumns)
        assertEquals(12, smallPhone.horizontalPaddingDp)

        val standardPhone = computeResponsiveWindowInfo(widthDp = 390, heightDp = 844)
        assertEquals(ViewportWidthClass.COMPACT, standardPhone.widthClass)
        assertFalse(standardPhone.useNavigationRail)
        assertEquals(2, standardPhone.fourStatColumns)
        assertEquals(3, standardPhone.threeStatColumns)

        val landscapePhone = computeResponsiveWindowInfo(widthDp = 640, heightDp = 360)
        assertEquals(ViewportWidthClass.MEDIUM, landscapePhone.widthClass)
        assertEquals(ViewportHeightClass.COMPACT, landscapePhone.heightClass)
        assertTrue(landscapePhone.isLandscape)
        assertTrue(landscapePhone.isCompactHeight)
        assertTrue(landscapePhone.useNavigationRail)

        val tablet = computeResponsiveWindowInfo(widthDp = 768, heightDp = 1024)
        assertEquals(ViewportWidthClass.MEDIUM, tablet.widthClass)
        assertTrue(tablet.useNavigationRail)
        assertEquals(4, tablet.fourStatColumns)
        assertEquals(3, tablet.threeStatColumns)

        val desktop = computeResponsiveWindowInfo(widthDp = 1920, heightDp = 1080)
        assertEquals(ViewportWidthClass.LARGE_DESKTOP, desktop.widthClass)
        assertEquals(ViewportHeightClass.EXPANDED, desktop.heightClass)
        assertTrue(desktop.useNavigationRail)
        assertEquals(4, desktop.fourStatColumns)
        assertEquals(32, desktop.horizontalPaddingDp)
    }

    @Test
    fun accessibilityFontScaling_collapsesColumnsSafelyToPreventTextClipping() {
        // At 600dp width with NavigationRail (80dp) and 24dp*2 padding, contentWidth = 472dp.
        // Under 1.4x font scale, 4 columns would squeeze text, so fourStatColumns must stay 2!
        val scaledFoldable = computeResponsiveWindowInfo(widthDp = 600, heightDp = 800, fontScale = 1.4f)
        assertEquals(2, scaledFoldable.fourStatColumns)

        // At 360dp width under 1.35x font scale, 3 columns would drop below scaled threshold -> 1 column
        val scaledPhone = computeResponsiveWindowInfo(widthDp = 360, heightDp = 780, fontScale = 1.35f)
        assertEquals(1, scaledPhone.threeStatColumns)
    }
}
