package com.example.gamifiedroadsafetyawareness.ui.screens

import android.app.Activity
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupStage
import com.example.gamifiedroadsafetyawareness.ui.startup.StartupUiState
import com.example.gamifiedroadsafetyawareness.ui.theme.Inter
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashDeepNavy
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashLightGold
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashPrimaryGold
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashPrimaryNavy
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashSecondaryNavy
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashSoftGray
import com.example.gamifiedroadsafetyawareness.ui.theme.SplashWhite
import kotlinx.coroutines.launch

/**
 * Production-ready RoadSafe AI startup loading screen featuring a navy-and-metallic-gold
 * visual identity, subtle highway perspective graphics, lightweight animations,
 * reduced-motion support, responsive sizing, and live initialization feedback.
 */
@Composable
fun RoadSafeSplashScreen(
    uiState: StartupUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val systemDarkTheme = isSystemInDarkTheme()
    val reduceMotion = remember(context) { isReducedMotionEnabled(context) }

    // Ensure status/navigation bar icons stay bright against the deep navy splash background.
    if (!view.isInEditMode) {
        DisposableEffect(view, systemDarkTheme) {
            val activity = view.context as? Activity
            val controller = activity?.window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = !systemDarkTheme
                controller?.isAppearanceLightNavigationBars = !systemDarkTheme
            }
        }
    }

    // Entry animations: smooth logo fade-in and gentle scale (no bounce)
    val logoAlpha = remember { Animatable(if (reduceMotion) 1f else 0f) }
    val logoScale = remember { Animatable(if (reduceMotion) 1f else 0.90f) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            logoAlpha.snapTo(1f)
            logoScale.snapTo(1f)
        } else {
            launch {
                logoAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                )
            }
            launch {
                logoScale.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing)
                )
            }
        }
    }

    // Subtle continuous ambient glow, background horizon drift, and spinner sweep
    val infiniteTransition = rememberInfiniteTransition(label = "splashAmbient")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.36f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "goldGlowPulse"
    )
    val horizonDrift by infiniteTransition.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "horizonDrift"
    )
    val spinnerAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinnerRotation"
    )

    val effectiveGlowAlpha = if (reduceMotion) 0.26f else glowPulse
    val effectiveHorizonDrift = if (reduceMotion) 0f else horizonDrift
    val effectiveSpinnerAngle = if (reduceMotion) 45f else spinnerAngle

    val currentStage = when (uiState) {
        is StartupUiState.Loading -> uiState.stage
        is StartupUiState.Ready -> StartupStage.PREPARING_DASHBOARD
        is StartupUiState.Error -> StartupStage.INITIALIZING
    }
    val animatedProgress by animateFloatAsState(
        targetValue = currentStage.progress,
        animationSpec = tween(durationMillis = if (reduceMotion) 0 else 360, easing = FastOutSlowInEasing),
        label = "stageProgress"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to SplashDeepNavy,
                        0.38f to SplashPrimaryNavy,
                        0.72f to SplashSecondaryNavy,
                        1.0f to SplashDeepNavy
                    )
                )
            )
    ) {
        val isCompactHeight = maxHeight < 620.dp
        val isLargeScreen = maxWidth >= 600.dp
        val logoBadgeSize: Dp = when {
            isCompactHeight -> 92.dp
            isLargeScreen -> 124.dp
            else -> 110.dp
        }
        val logoIconSize: Dp = when {
            isCompactHeight -> 68.dp
            isLargeScreen -> 92.dp
            else -> 82.dp
        }

        // Layer 1: Atmospheric gold lighting & professional highway perspective visual
        RoadSafeHighwayBackdrop(
            glowAlpha = effectiveGlowAlpha,
            horizonDrift = effectiveHorizonDrift,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 2: Foreground Branding, Loading Indicator, and Bottom Accents
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = if (isCompactHeight) 16.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(if (isCompactHeight) 0.7f else 1.0f))

            // ── B. BRANDING SECTION (Logo + ROADSAFE AI ONLY) ──────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(logoAlpha.value)
                    .scale(logoScale.value)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Radial metallic gold aura behind emblem
                    Canvas(modifier = Modifier.size(logoBadgeSize + 44.dp)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashPrimaryGold.copy(alpha = effectiveGlowAlpha),
                                    SplashLightGold.copy(alpha = effectiveGlowAlpha * 0.35f),
                                    Color.Transparent
                                )
                            )
                        )
                    }

                    // Official RoadSafe AI medallion frame
                    Box(
                        modifier = Modifier
                            .size(logoBadgeSize)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        SplashSecondaryNavy,
                                        SplashPrimaryNavy,
                                        SplashDeepNavy
                                    )
                                )
                            )
                            .border(
                                width = 1.75.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        SplashLightGold,
                                        SplashPrimaryGold,
                                        SplashLightGold.copy(alpha = 0.75f)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_roadsafe_logo),
                            contentDescription = stringResource(R.string.splash_brand_name),
                            modifier = Modifier.size(logoIconSize)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(if (isCompactHeight) 20.dp else 28.dp))

                // Prominent ROADSAFE AI title with subtle gold highlight
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = SplashWhite,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("ROADSAFE ")
                        }
                        withStyle(
                            SpanStyle(
                                color = SplashLightGold,
                                fontWeight = FontWeight.ExtraBold
                            )
                        ) {
                            append("AI")
                        }
                    },
                    fontFamily = Inter,
                    fontSize = if (isCompactHeight) 28.sp else 33.sp,
                    letterSpacing = 3.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Minimal metallic-gold decorative rule beneath wordmark
                Box(
                    modifier = Modifier
                        .width(68.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SplashPrimaryGold,
                                    SplashLightGold,
                                    SplashPrimaryGold,
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.weight(if (isCompactHeight) 0.75f else 1.1f))

            // ── D. LOADING / ERROR SECTION ─────────────────────────────────
            when (uiState) {
                is StartupUiState.Error -> {
                    StartupErrorCard(
                        title = uiState.title,
                        message = uiState.message,
                        onRetry = onRetry,
                        modifier = Modifier.widthIn(max = 360.dp)
                    )
                }

                is StartupUiState.Loading, is StartupUiState.Ready -> {
                    val stageMessage = when (currentStage) {
                        StartupStage.INITIALIZING -> stringResource(R.string.splash_stage_initializing)
                        StartupStage.PREPARING_RESOURCES -> stringResource(R.string.splash_stage_resources)
                        StartupStage.CHECKING_ACCOUNT -> stringResource(R.string.splash_stage_account)
                        StartupStage.PREPARING_DASHBOARD -> stringResource(R.string.splash_stage_dashboard)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        MetallicGoldCircularLoader(
                            progress = animatedProgress,
                            rotationAngle = effectiveSpinnerAngle,
                            modifier = Modifier.size(if (isCompactHeight) 42.dp else 46.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = stringResource(R.string.splash_loading_message),
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = AppFontSize.body,
                            color = SplashSoftGray,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        AnimatedContent(
                            targetState = stageMessage,
                            transitionSpec = {
                                fadeIn(animationSpec = tween(220)) togetherWith
                                    fadeOut(animationSpec = tween(180))
                            },
                            label = "startupStageText"
                        ) { label ->
                            Text(
                                text = label,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Normal,
                                fontSize = AppFontSize.label,
                                color = SplashSoftGray.copy(alpha = 0.72f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 18.dp else 28.dp))

            // ── E. BOTTOM SECTION (Minimal Gold Accents) ──────────────────
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, SplashPrimaryGold.copy(alpha = 0.65f))
                            )
                        )
                )
                Spacer(modifier = Modifier.width(10.dp))
                Canvas(modifier = Modifier.size(7.dp)) {
                    val halfW = size.width / 2f
                    val halfH = size.height / 2f
                    val diamond = Path().apply {
                        moveTo(halfW, 0f)
                        lineTo(size.width, halfH)
                        lineTo(halfW, size.height)
                        lineTo(0f, halfH)
                        close()
                    }
                    drawPath(diamond, color = SplashLightGold.copy(alpha = 0.85f))
                }
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .width(36.dp)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(SplashPrimaryGold.copy(alpha = 0.65f), Color.Transparent)
                            )
                        )
                )
            }
        }
    }
}

/**
 * Draws a deep-navy atmospheric highway perspective with subtle metallic-gold horizon glow,
 * converging asphalt road edges, and foreshortened dashed lane markings.
 */
@Composable
private fun RoadSafeHighwayBackdrop(
    glowAlpha: Float,
    horizonDrift: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.56f
        val centerX = w * (0.5f + horizonDrift)

        // Subtle horizon ambient gold illumination
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SplashPrimaryGold.copy(alpha = glowAlpha * 0.42f),
                    SplashSecondaryNavy.copy(alpha = 0.25f),
                    Color.Transparent
                ),
                center = Offset(centerX, horizonY),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(centerX, horizonY)
        )

        // Subtle technical blueprint grid arcs above horizon (ultra-low contrast)
        val gridLineColor = SplashSoftGray.copy(alpha = 0.035f)
        for (i in 1..4) {
            val y = horizonY * (i / 5f)
            drawLine(
                color = gridLineColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
        }

        // Converging highway trapezoid (lower half)
        val roadTopHalfW = w * 0.045f
        val roadBottomHalfW = w * 0.44f
        val roadPath = Path().apply {
            moveTo(w * 0.5f - roadTopHalfW, horizonY)
            lineTo(w * 0.5f + roadTopHalfW, horizonY)
            lineTo(w * 0.5f + roadBottomHalfW, h)
            lineTo(w * 0.5f - roadBottomHalfW, h)
            close()
        }
        drawPath(
            path = roadPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    SplashDeepNavy.copy(alpha = 0.15f),
                    Color(0xFF060E1D).copy(alpha = 0.65f),
                    SplashDeepNavy.copy(alpha = 0.92f)
                ),
                startY = horizonY,
                endY = h
            )
        )

        // Left & right reflective road edge lines
        val edgeColorStart = SplashSoftGray.copy(alpha = 0.05f)
        val edgeColorEnd = SplashSoftGray.copy(alpha = 0.24f)
        drawLine(
            brush = Brush.verticalGradient(listOf(edgeColorStart, edgeColorEnd), horizonY, h),
            start = Offset(w * 0.5f - roadTopHalfW, horizonY),
            end = Offset(w * 0.5f - roadBottomHalfW, h),
            strokeWidth = 2.2f
        )
        drawLine(
            brush = Brush.verticalGradient(listOf(edgeColorStart, edgeColorEnd), horizonY, h),
            start = Offset(w * 0.5f + roadTopHalfW, horizonY),
            end = Offset(w * 0.5f + roadBottomHalfW, h),
            strokeWidth = 2.2f
        )

        // Perspective foreshortened gold center lane dashes
        val dashSegments = 6
        for (i in 0 until dashSegments) {
            val tStart = (i.toFloat() / dashSegments).let { it * it }
            val tEnd = ((i + 0.52f) / dashSegments).let { it * it }
            val y1 = horizonY + (h - horizonY) * tStart
            val y2 = horizonY + (h - horizonY) * tEnd
            val strokeW = 1.5f + 4.0f * tStart
            val alpha = 0.10f + 0.34f * tStart
            drawLine(
                color = SplashPrimaryGold.copy(alpha = alpha),
                start = Offset(w * 0.5f, y1),
                end = Offset(w * 0.5f, y2),
                strokeWidth = strokeW,
                cap = StrokeCap.Round
            )
        }

        // Subtle horizon divider glow line
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    SplashPrimaryGold.copy(alpha = 0.22f),
                    SplashLightGold.copy(alpha = 0.30f),
                    SplashPrimaryGold.copy(alpha = 0.22f),
                    Color.Transparent
                )
            ),
            start = Offset(0f, horizonY),
            end = Offset(w, horizonY),
            strokeWidth = 1.2f
        )

        // Subtle vignette fade at bottom for clean readability of loading controls
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    SplashDeepNavy.copy(alpha = 0.55f)
                ),
                startY = h * 0.65f,
                endY = h
            )
        )
    }
}

/**
 * Dual-layer metallic-gold circular loading indicator combining real progress state
 * with a smooth rotational sweep arc.
 */
@Composable
private fun MetallicGoldCircularLoader(
    progress: Float,
    rotationAngle: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.085f
        val inset = strokeWidth / 2f
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(inset, inset)

        // Subtle background ring track
        drawArc(
            color = SplashPrimaryGold.copy(alpha = 0.18f),
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth)
        )

        // Real initialization progress backdrop arc
        val clampedProgress = progress.coerceIn(0.15f, 1.0f)
        drawArc(
            color = SplashPrimaryGold.copy(alpha = 0.35f),
            startAngle = -90f,
            sweepAngle = 360f * clampedProgress,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Smooth metallic gold sweep highlight
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    SplashPrimaryGold,
                    SplashLightGold,
                    SplashPrimaryGold
                )
            ),
            startAngle = rotationAngle,
            sweepAngle = 115f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
private fun StartupErrorCard(
    title: String,
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AppShapeTokens.RadiusLg,
        color = SplashPrimaryNavy.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, SplashPrimaryGold.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = SplashLightGold,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = SplashWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = SplashSoftGray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SplashPrimaryGold,
                    contentColor = SplashDeepNavy
                ),
                shape = AppShapeTokens.RadiusMd,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.splash_retry),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun isReducedMotionEnabled(context: Context): Boolean {
    return try {
        val scale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        )
        scale == 0f
    } catch (_: Exception) {
        false
    }
}
