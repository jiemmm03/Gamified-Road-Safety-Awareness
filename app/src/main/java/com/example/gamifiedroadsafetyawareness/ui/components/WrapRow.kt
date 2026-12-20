package com.example.gamifiedroadsafetyawareness.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Lays children out left to right and moves to a new line when the next one does not fit, so
 * chips, badges and short buttons never get cut off on small phones or with large fonts.
 *
 * Used instead of Compose's FlowRow, which this project removed after it crashed (commit 9c537ad).
 * A child wider than the whole row is given the full row width, so its own text can wrap.
 */
@Composable
fun WrapRow(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 8.dp,
    verticalSpacing: Dp = 8.dp,
    /** Centre each line horizontally and each child vertically within its line. */
    center: Boolean = false,
    content: @Composable () -> Unit
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val maxWidth = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE
        val hGap = horizontalSpacing.roundToPx()
        val vGap = verticalSpacing.roundToPx()
        val childConstraints = Constraints(maxWidth = maxWidth)
        val placeables = measurables.map { it.measure(childConstraints) }

        // Split into lines first, then place, so lines can be centred.
        val lines = mutableListOf<MutableList<Int>>()
        var x = 0
        placeables.forEachIndexed { i, p ->
            if (lines.isEmpty() || (x > 0 && x + p.width > maxWidth)) {
                lines += mutableListOf<Int>()
                x = 0
            }
            lines.last() += i
            x += p.width + hGap
        }
        val lineWidths = lines.map { line -> line.sumOf { placeables[it].width } + hGap * (line.size - 1) }
        val lineHeights = lines.map { line -> line.maxOf { placeables[it].height } }
        val widest = lineWidths.maxOrNull() ?: 0
        val totalHeight = lineHeights.sum() + vGap * (lines.size - 1).coerceAtLeast(0)
        val width = if (constraints.hasBoundedWidth) {
            (if (center) constraints.maxWidth else widest).coerceIn(constraints.minWidth, constraints.maxWidth)
        } else widest
        val height = totalHeight.coerceIn(constraints.minHeight, if (constraints.hasBoundedHeight) constraints.maxHeight else Int.MAX_VALUE)
        layout(width, height) {
            var y = 0
            lines.forEachIndexed { li, line ->
                var cx = if (center) ((width - lineWidths[li]) / 2).coerceAtLeast(0) else 0
                line.forEach { i ->
                    val p = placeables[i]
                    val cy = if (center) y + (lineHeights[li] - p.height) / 2 else y
                    p.placeRelative(cx, cy)
                    cx += p.width + hGap
                }
                y += lineHeights[li] + vGap
            }
        }
    }
}
