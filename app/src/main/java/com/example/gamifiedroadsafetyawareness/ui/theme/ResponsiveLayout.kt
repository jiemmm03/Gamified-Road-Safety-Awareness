package com.example.gamifiedroadsafetyawareness.ui.theme

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

/**
 * Device-independent viewport width classes spanning small phones (`320.dp`)
 * through standard phones, foldables, tablets, and desktop/DeX displays (`1920.dp`).
 */
enum class ViewportWidthClass {
    /** Small phones (`< 360.dp`, e.g. `320.dp`). */
    EXTRA_COMPACT,

    /** Standard & large smartphones (`360..599.dp`, e.g. `360, 375, 390, 412, 430, 480.dp`). */
    COMPACT,

    /** Unfolded foldables, small tablets, & phone landscape (`600..839.dp`, e.g. `600, 768, 820.dp`). */
    MEDIUM,

    /** Standard & large tablets / compact laptops (`840..1199.dp`, e.g. `1024.dp`). */
    EXPANDED,

    /** Desktop, Chromebook, & Samsung DeX displays (`>= 1200.dp`, e.g. `1280, 1366, 1440, 1920.dp`). */
    LARGE_DESKTOP
}

/**
 * Viewport height classes for safe vertical spacing and landscape / split-screen adaptation.
 */
enum class ViewportHeightClass {
    /** Landscape phones & split-screen windows (`< 480.dp`). */
    COMPACT,

    /** Standard portrait phones (`480..899.dp`). */
    MEDIUM,

    /** Tall phones, tablets, & desktop monitors (`>= 900.dp`). */
    EXPANDED
}

/**
 * Pure, deterministic responsive layout metrics calculated from the live viewport dimensions
 * (`widthDp`, `heightDp`) and accessibility `fontScale`.
 */
@Immutable
data class ResponsiveWindowInfo(
    val widthDp: Int,
    val heightDp: Int,
    val fontScale: Float,
    val widthClass: ViewportWidthClass,
    val heightClass: ViewportHeightClass,
    val isLandscape: Boolean,
    val isExtraCompactWidth: Boolean,
    val isCompactHeight: Boolean,
    val useNavigationRail: Boolean,
    val horizontalPaddingDp: Int,
    val verticalPaddingDp: Int,
    val cardPaddingDp: Int,
    val gridSpacingDp: Int,
    val drawerWidthDp: Int,
    val modalMaxWidthDp: Int,
    val modalMaxHeightDp: Int,
    val dashboardMaxWidthDp: Int,
    val focusedMaxWidthDp: Int,
    val authFormMaxWidthDp: Int,
    val simulationSceneMaxHeightDp: Int,
    val fourStatColumns: Int,
    val threeStatColumns: Int,
    val minTouchTargetDp: Int,
    val typographyScale: Float
) {
    val horizontalPadding: Dp get() = horizontalPaddingDp.dp
    val verticalPadding: Dp get() = verticalPaddingDp.dp
    val cardPadding: Dp get() = cardPaddingDp.dp
    val gridSpacing: Dp get() = gridSpacingDp.dp
    val drawerWidth: Dp get() = drawerWidthDp.dp
    val modalMaxWidth: Dp get() = modalMaxWidthDp.dp
    val modalMaxHeight: Dp get() = modalMaxHeightDp.dp
    val dashboardMaxWidth: Dp get() = dashboardMaxWidthDp.dp
    val focusedMaxWidth: Dp get() = focusedMaxWidthDp.dp
    val authFormMaxWidth: Dp get() = authFormMaxWidthDp.dp
    val simulationSceneMaxHeight: Dp get() = simulationSceneMaxHeightDp.dp
    val minTouchTarget: Dp get() = minTouchTargetDp.dp
}

/**
 * Computes responsive layout metrics using smooth fluid clamping (`clamp`-equivalent math)
 * across all viewport widths (`320` to `1920+`) and portrait/landscape heights.
 */
fun computeResponsiveWindowInfo(
    widthDp: Int,
    heightDp: Int,
    fontScale: Float = 1.0f
): ResponsiveWindowInfo {
    val safeWidth = widthDp.coerceAtLeast(280)
    val safeHeight = heightDp.coerceAtLeast(320)
    val safeFontScale = fontScale.coerceIn(0.85f, 2.0f)

    val widthClass = when {
        safeWidth < 360 -> ViewportWidthClass.EXTRA_COMPACT
        safeWidth < 600 -> ViewportWidthClass.COMPACT
        safeWidth < 840 -> ViewportWidthClass.MEDIUM
        safeWidth < 1200 -> ViewportWidthClass.EXPANDED
        else -> ViewportWidthClass.LARGE_DESKTOP
    }

    val heightClass = when {
        safeHeight < 480 -> ViewportHeightClass.COMPACT
        safeHeight < 900 -> ViewportHeightClass.MEDIUM
        else -> ViewportHeightClass.EXPANDED
    }

    val isLandscape = safeWidth > safeHeight
    val isExtraCompactWidth = widthClass == ViewportWidthClass.EXTRA_COMPACT
    val isCompactHeight = heightClass == ViewportHeightClass.COMPACT

    // Switch bottom NavigationBar to side NavigationRail on viewports >= 600dp
    // (tablets, unfolded foldables, landscape phones >= 600dp, desktop windows).
    val useNavigationRail = safeWidth >= 600

    // Fluid horizontal padding: 12dp on 320dp -> 16dp on 360-389dp -> 20dp on 390-599dp -> 24dp on 600-839dp -> 32dp on >= 840dp
    val horizontalPaddingDp = when {
        safeWidth < 360 -> 12
        safeWidth < 390 -> 16
        safeWidth < 600 -> 20
        safeWidth < 840 -> 24
        else -> 32
    }

    val verticalPaddingDp = when {
        isCompactHeight -> 10
        safeWidth < 360 -> 12
        safeWidth >= 840 -> 20
        else -> 16
    }

    val cardPaddingDp = when {
        safeWidth < 360 -> 14
        safeWidth < 400 -> 16
        else -> 20
    }

    val gridSpacingDp = when {
        safeWidth < 360 -> 8
        safeWidth < 600 -> 12
        else -> 16
    }

    // Drawer leaves at least 44dp dismiss scrim on 320dp phones while capping at 328dp on tablets/desktop.
    val drawerWidthDp = min(328, max(240, (safeWidth * 0.85f).toInt().coerceAtMost(safeWidth - 44)))

    val modalMaxWidthDp = when {
        safeWidth < 600 -> (safeWidth - 24).coerceAtLeast(260)
        safeWidth < 840 -> 520
        else -> 580
    }
    val modalMaxHeightDp = (safeHeight * 0.88f).toInt().coerceAtLeast(260)

    val dashboardMaxWidthDp = 1160
    val focusedMaxWidthDp = 880
    val authFormMaxWidthDp = 460

    // Simulation 16:9 POV visual bound: compact in 360dp landscape so choices remain accessible,
    // crisp and spacious on standard phones and tablets without artificial cropping.
    val simulationSceneMaxHeightDp = when {
        isCompactHeight -> (safeHeight * 0.44f).toInt().coerceIn(136, 188)
        safeWidth < 360 -> 184
        safeWidth < 600 -> 236
        safeWidth < 960 -> 320
        else -> 380
    }

    // Effective content width inside padding (and NavigationRail ~80dp when active)
    val availableContentWidth = (safeWidth - (if (useNavigationRail) 80 else 0) - horizontalPaddingDp * 2)
        .coerceAtMost(dashboardMaxWidthDp)
        .coerceAtLeast(240)

    // Ensure every KPI / metric card has >= 120dp width (scaled for accessibility fontScale)
    // so headers never crush into vertical letter-by-letter wrapping!
    val minFourStatCardWidth = (120f * safeFontScale.coerceAtMost(1.25f)).toInt()
    val fourStatColumns = if ((availableContentWidth - gridSpacingDp * 3) / 4 >= minFourStatCardWidth) {
        4
    } else {
        2
    }

    val minThreeStatCardWidth = (96f * safeFontScale.coerceAtMost(1.25f)).toInt()
    val threeStatColumns = if ((availableContentWidth - gridSpacingDp * 2) / 3 >= minThreeStatCardWidth) {
        3
    } else {
        1
    }

    val typographyScale = when {
        safeWidth < 340 -> 0.93f
        safeWidth >= 1024 -> 1.04f
        else -> 1.0f
    }

    return ResponsiveWindowInfo(
        widthDp = safeWidth,
        heightDp = safeHeight,
        fontScale = safeFontScale,
        widthClass = widthClass,
        heightClass = heightClass,
        isLandscape = isLandscape,
        isExtraCompactWidth = isExtraCompactWidth,
        isCompactHeight = isCompactHeight,
        useNavigationRail = useNavigationRail,
        horizontalPaddingDp = horizontalPaddingDp,
        verticalPaddingDp = verticalPaddingDp,
        cardPaddingDp = cardPaddingDp,
        gridSpacingDp = gridSpacingDp,
        drawerWidthDp = drawerWidthDp,
        modalMaxWidthDp = modalMaxWidthDp,
        modalMaxHeightDp = modalMaxHeightDp,
        dashboardMaxWidthDp = dashboardMaxWidthDp,
        focusedMaxWidthDp = focusedMaxWidthDp,
        authFormMaxWidthDp = authFormMaxWidthDp,
        simulationSceneMaxHeightDp = simulationSceneMaxHeightDp,
        fourStatColumns = fourStatColumns,
        threeStatColumns = threeStatColumns,
        minTouchTargetDp = 48,
        typographyScale = typographyScale
    )
}

val LocalResponsiveWindow = staticCompositionLocalOf {
    computeResponsiveWindowInfo(widthDp = 412, heightDp = 915, fontScale = 1.0f)
}

@Composable
fun ProvideResponsiveWindow(content: @Composable () -> Unit) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    val windowInfo = remember(
        configuration.screenWidthDp,
        configuration.screenHeightDp,
        density.fontScale
    ) {
        computeResponsiveWindowInfo(
            widthDp = configuration.screenWidthDp,
            heightDp = configuration.screenHeightDp,
            fontScale = density.fontScale
        )
    }
    CompositionLocalProvider(LocalResponsiveWindow provides windowInfo) {
        content()
    }
}

/**
 * Fluid container that fills mobile viewports (`100%`) and centers content cleanly
 * up to [maxWidth] on foldables, tablets, and desktop displays (`600..1920.dp`).
 */
@Composable
fun ResponsiveContentContainer(
    modifier: Modifier = Modifier,
    maxWidth: Dp = LocalResponsiveWindow.current.dashboardMaxWidth,
    contentAlignment: Alignment = Alignment.TopCenter,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = contentAlignment
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth)
                .fillMaxSize(),
            content = content
        )
    }
}

/**
 * Adaptive N-column grid safe for use inside `LazyColumn` items or scrollable `Column`s.
 * Automatically distributes items across rows of [columns] using equal weights so cards
 * never crush into vertical letter-by-letter text wrapping on `320.dp` phones.
 */
@Composable
fun <T> ResponsiveAdaptiveGrid(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = LocalResponsiveWindow.current.gridSpacing,
    verticalSpacing: Dp = LocalResponsiveWindow.current.gridSpacing,
    itemContent: @Composable (item: T, itemModifier: Modifier) -> Unit
) {
    if (items.isEmpty()) return
    val safeCols = columns.coerceAtLeast(1)
    val rows = remember(items, safeCols) { items.chunked(safeCols) }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        rows.forEach { rowItems ->
            if (safeCols == 1) {
                itemContent(rowItems.first(), Modifier.fillMaxWidth())
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
                ) {
                    rowItems.forEach { item ->
                        itemContent(item, Modifier.weight(1f))
                    }
                    repeat(safeCols - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * Responsive 4-item KPI / summary strip: renders `2×2` on compact phones (`< 520.dp` content width)
 * and `4×1` on medium/expanded tablets and landscape screens (`>= 520.dp`).
 */
@Composable
fun ResponsiveFourItemGrid(
    modifier: Modifier = Modifier,
    spacing: Dp = LocalResponsiveWindow.current.gridSpacing,
    first: @Composable (Modifier) -> Unit,
    second: @Composable (Modifier) -> Unit,
    third: @Composable (Modifier) -> Unit,
    fourth: @Composable (Modifier) -> Unit
) {
    val cols = LocalResponsiveWindow.current.fourStatColumns
    if (cols >= 4) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacing)
        ) {
            first(Modifier.weight(1f))
            second(Modifier.weight(1f))
            third(Modifier.weight(1f))
            fourth(Modifier.weight(1f))
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                first(Modifier.weight(1f))
                second(Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing)
            ) {
                third(Modifier.weight(1f))
                fourth(Modifier.weight(1f))
            }
        }
    }
}

/**
 * Scrollable, keyboard-aware (`imePadding`) modal card container for `Dialog`s across
 * portrait phones, `320.dp` small screens, `360.dp`-tall landscape viewports, and tablets.
 */
@Composable
fun ResponsiveModalSurface(
    modifier: Modifier = Modifier,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    footer: (@Composable RowScope.() -> Unit)? = null,
    scrollableBody: @Composable ColumnScope.() -> Unit
) {
    val windowInfo = LocalResponsiveWindow.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp,
        modifier = modifier
            .widthIn(max = windowInfo.modalMaxWidth)
            .fillMaxWidth()
            .heightIn(max = windowInfo.modalMaxHeight)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(windowInfo.cardPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            header?.invoke(this)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = scrollableBody
            )
            if (footer != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = footer
                )
            }
        }
    }
}

/**
 * Horizontally scrollable wrapper for wide tabular records or multi-chip strips when wrapping
 * is undesirable.
 */
@Composable
fun ResponsiveHorizontalScrollRow(
    modifier: Modifier = Modifier,
    spacing: Dp = 8.dp,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}
