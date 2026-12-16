package com.example.gamifiedroadsafetyawareness.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.Dimens
import com.example.gamifiedroadsafetyawareness.ui.theme.LocalResponsiveWindow

/**
 * Minimal top bar used during focused learning activities (Quiz, AI Tutor, Simulation,
 * Module Summary, etc.).
 *
 * Deliberately omits the hamburger menu, streak pill, and AI shortcut so the learner
 * can focus completely on the current task. The only actions are:
 *   - Back button (always visible, functionally identical to the in-screen back controls)
 *   - Screen title (centred, consistent with the full AppTopBar)
 *   - Optional subtitle (e.g. "Question 3 of 10", "RoadSafe AI Assistant")
 */
@Composable
fun FocusTopBar(
    title: String,
    subtitle: String? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp
    ) {
        val windowInfo = LocalResponsiveWindow.current
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = windowInfo.horizontalPadding.coerceAtMost(24.dp), vertical = 10.dp)
        ) {
            // Left: Back Button (44dp accessible touch target)
            Surface(
                onClick = onBackClick,
                shape = AppShapeTokens.TopBarButton,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.CenterStart)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Go back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Centre: Title + Subtitle
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 56.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            // Right: intentionally empty (no streak pill, no AI shortcut)
        }
    }
}
