package com.example.gamifiedroadsafetyawareness.ui.components

import android.content.Context
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.model.DrivingDemoMetadata
import com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
import com.example.gamifiedroadsafetyawareness.security.SecureDialogWindowEffect
import com.example.gamifiedroadsafetyawareness.ui.theme.BadgeGold
import com.example.gamifiedroadsafetyawareness.ui.theme.EmeraldGreen
import com.example.gamifiedroadsafetyawareness.ui.theme.PureWhite
import com.example.gamifiedroadsafetyawareness.ui.theme.TrafficRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

private val DemoNavyDark = Color(0xFF0A1628)
private val DemoNavyMid = Color(0xFF10264A)
private val DemoGold = Color(0xFFD4A62E)
private val DemoGoldLight = Color(0xFFFFD56B)

/**
 * Advanced 3D Driving Demonstration Video Player with 3-Stage Progression.
 *
 * Implements:
 * - 3-Stage educational bar (Situation -> Proper 3D Maneuver -> Safety/Legal Explanation)
 * - Clickable stage chips to jump directly to that stage of the maneuver
 * - ExoPlayer hardware-accelerated playback with zero buffering hang
 * - Bilingual subtitles in English and Filipino
 * - Full controls: Play/pause, replay, progress slider, speed (0.5x, 0.75x, 1.0x), audio toggle, fullscreen expand
 */
@OptIn(UnstableApi::class)
@Composable
fun DrivingDemoPlayer(
    demo: DrivingDemoMetadata,
    initialLanguageIsFilipino: Boolean = false,
    modifier: Modifier = Modifier,
    onDemoCompleted: (() -> Unit)? = null,
    /** Increment to restart the demonstration from the beginning (e.g. a "Replay Video" button). */
    replayRequest: Int = 0
) {
    val context = LocalContext.current

    var isFilipino by remember { mutableStateOf(initialLanguageIsFilipino) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(demo.durationMs) }
    var isVideoReady by remember { mutableStateOf(false) }
    var videoError by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var resolvedUri by remember { mutableStateOf<Uri?>(null) }
    var retryCounter by remember { mutableIntStateOf(0) }
    // Release gate: this video is not approved (or fails its hash check), so it is never shown.
    var videoUnavailable by remember { mutableStateOf(false) }

    // Resolve local cached video file
    LaunchedEffect(demo) {
        DrivingDemoRepository.recordDemoView(demo.demoId)
    }
    // A retry re-extracts this scenario's own bundled video, in case the cached copy is damaged.
    LaunchedEffect(demo, retryCounter) {
        resolvedUri = null // the player is keyed on the URI; clearing forces a fresh player on retry
        val uri = DrivingDemoRepository.resolvePlayableVideoUri(context, demo, forceRefresh = retryCounter > 0)
        videoUnavailable = uri == null
        if (uri == null) videoError = true
        resolvedUri = uri
    }

    // Initialize ExoPlayer
    val exoPlayer = remember(resolvedUri) {
        val uri = resolvedUri ?: return@remember null
        try {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(uri))
                repeatMode = Player.REPEAT_MODE_ALL
                prepare()
                playWhenReady = true
            }
        } catch (e: Exception) {
            videoError = true
            null
        }
    }

    PausePlayerWhenBackgrounded(exoPlayer)

    LaunchedEffect(replayRequest, exoPlayer) {
        val player = exoPlayer ?: return@LaunchedEffect
        if (replayRequest > 0) {
            player.seekTo(0L)
            player.play()
        }
    }

    // Attach lifecycle and first-frame listener
    DisposableEffect(exoPlayer) {
        val player = exoPlayer ?: return@DisposableEffect onDispose {}

        // Immediate check if player is already ready
        if (player.playbackState == Player.STATE_READY) {
            isVideoReady = true
            val dur = player.duration
            if (dur > 0) totalDurationMs = dur
        }

        val listener = object : Player.Listener {
            override fun onRenderedFirstFrame() {
                // Instantly remove buffering poster the microsecond first frame renders
                isVideoReady = true
                videoError = false
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_READY -> {
                        isVideoReady = true
                        videoError = false
                        val dur = player.duration
                        if (dur > 0) totalDurationMs = dur
                    }
                    Player.STATE_ENDED -> {
                        isPlaying = false
                        DrivingDemoRepository.recordDemoCompletion(demo.demoId)
                        onDemoCompleted?.invoke()
                    }
                    else -> Unit
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                videoError = true
                isVideoReady = false
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                if (playing) {
                    isVideoReady = true
                    videoError = false
                }
            }
        }
        player.addListener(listener)

        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // Safety watchdog: ensure loading poster fades out smoothly once player is ready or playing
    LaunchedEffect(exoPlayer) {
        if (exoPlayer != null) {
            delay(600)
            if (exoPlayer.playbackState == Player.STATE_READY || exoPlayer.isPlaying) {
                isVideoReady = true
                videoError = false
            }
        }
    }

    // Progress polling loop
    LaunchedEffect(exoPlayer, isVideoReady) {
        while (isActive) {
            if (exoPlayer != null && isVideoReady) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                val dur = exoPlayer.duration
                if (dur > 0) totalDurationMs = dur
            }
            delay(100)
        }
    }

    // Update speed and volume
    LaunchedEffect(isMuted, playbackSpeed, exoPlayer) {
        exoPlayer?.let { player ->
            player.volume = if (isMuted) 0f else 1f
            player.playbackParameters = PlaybackParameters(playbackSpeed)
        }
    }

    // Autohide controls after 3 seconds
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(3500)
            showControls = false
        }
    }

    // Calculate active stage (Stage 1: 0-3.5s, Stage 2: 3.5-8.5s, Stage 3: 8.5-12s)
    val activeStageIndex = remember(currentPositionMs, demo.stages) {
        val stage = demo.stages.firstOrNull { currentPositionMs in it.startMs..it.endMs }
        stage?.stageNumber ?: if (currentPositionMs < 3500L) 1 else if (currentPositionMs < 8500L) 2 else 3
    }

    val activeCaption = remember(currentPositionMs, isFilipino, demo.stages) {
        val stage = demo.stages.firstOrNull { currentPositionMs in it.startMs..it.endMs }
            ?: demo.stages.getOrElse((activeStageIndex - 1).coerceIn(0, demo.stages.size - 1)) { demo.stages.first() }
        // A step without a Filipino caption yet shows the English one rather than an empty bar.
        if (isFilipino && stage.captionFil.isNotBlank()) stage.captionFil else stage.captionEn
    }

    val playerContent: @Composable (isFull: Boolean) -> Unit = { isFull ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFull) Modifier.fillMaxHeight() else Modifier.aspectRatio(16f / 9f))
                .clip(RoundedCornerShape(if (isFull) 0.dp else 16.dp))
                .background(DemoNavyDark)
                .border(
                    width = 1.5.dp,
                    color = EmeraldGreen.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(if (isFull) 0.dp else 16.dp)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    showControls = !showControls
                }
        ) {
            // LAYER 1: ExoPlayer Hardware TextureView Surface (single active surface prevents black screen)
            if (exoPlayer != null && !videoError && (isFull == isFullscreen)) {
                key(resolvedUri, isFull) {
                    AndroidView(
                        factory = { ctx ->
                            (LayoutInflater.from(ctx).inflate(R.layout.view_exo_texture_player, null) as PlayerView).apply {
                                player = exoPlayer
                                useController = false
                                setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                                layoutParams = FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            }
                        },
                        update = { playerView ->
                            if (playerView.player != exoPlayer) {
                                playerView.player = exoPlayer
                            }
                        },
                        onRelease = { playerView ->
                            if (playerView.player == exoPlayer) {
                                playerView.player = null
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // LAYER 1.5: Standby / Loading Poster (Fades out when video is ready)
            AnimatedVisibility(
                visible = !isVideoReady || videoError,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                val posterBitmap = remember(demo.scenarioNumber) {
                    ScenarioAssetLoader.loadScenarioImage(context, demo.scenarioNumber)
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (posterBitmap != null) {
                        Image(
                            bitmap = posterBitmap,
                            contentDescription = "Scenario 3D Render",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.4f))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Brush.verticalGradient(listOf(DemoNavyMid, DemoNavyDark)))
                        )
                    }

                    if (!videoError) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = DemoGold,
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "3D INSTRUCTIONAL DEMONSTRATION",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isFilipino) demo.titleFil else demo.title,
                                style = MaterialTheme.typography.bodySmall.copy(color = DemoGoldLight)
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VideocamOff,
                                contentDescription = null,
                                tint = TrafficRed,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (videoUnavailable) {
                                    if (isFilipino) "Hindi pa available ang video na ito" else "This demonstration video is not available yet"
                                } else {
                                    if (isFilipino) "Hindi ma-play ang video" else "The video could not be played"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            if (!videoUnavailable) {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    videoError = false
                                    isVideoReady = false
                                    resolvedUri = null // releases the failed player now
                                    retryCounter++
                                },
                                border = BorderStroke(1.dp, DemoGold)
                            ) {
                                Text(
                                    text = if (isFilipino) "Subukan Muli" else "Try Again",
                                    color = DemoGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            }
                        }
                    }
                }
            }

            // LAYER 2: TOP HUD (Title, Stage Badge, Fullscreen & SFX toggles)
            AnimatedVisibility(
                visible = showControls,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Badge: Proper Maneuver
                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = EmeraldGreen.copy(alpha = 0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = if (isFilipino) "Tamang Kilos • Yugto $activeStageIndex/${demo.stages.size}" else "Proper Action • Stage $activeStageIndex/${demo.stages.size}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = AppFontSize.micro
                                ),
                                color = PureWhite
                            )
                        }
                    }

                    // Action Controls: Speed, Mute, Language, Fullscreen
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Language Toggle
                        Surface(
                            shape = AppShapeTokens.RadiusXs,
                            color = Color.Black.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable { isFilipino = !isFilipino }
                        ) {
                            Text(
                                text = if (isFilipino) "FIL" else "EN",
                                color = DemoGoldLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = AppFontSize.caption,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        // Playback Speed Toggle
                        Surface(
                            shape = AppShapeTokens.RadiusXs,
                            color = Color.Black.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.3f)),
                            modifier = Modifier.clickable {
                                playbackSpeed = when (playbackSpeed) {
                                    1.0f -> 0.75f
                                    0.75f -> 0.5f
                                    else -> 1.0f
                                }
                            }
                        ) {
                            Text(
                                text = "${playbackSpeed}x",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = AppFontSize.caption,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        // Mute / Unmute
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Toggle Audio",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Fullscreen Toggle
                        IconButton(
                            onClick = { isFullscreen = !isFullscreen },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isFull) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = "Fullscreen",
                                tint = PureWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // LAYER 3: BOTTOM CONTROLS (Subtitles sit below 16:9 viewport when !isFull so windshield/wheel stay unobstructed)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                if (isFull) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = activeCaption,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = AppFontSize.label,
                                color = PureWhite
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Interactive Controls Strip
                AnimatedVisibility(
                    visible = showControls,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        // Slider Scrubber
                        Slider(
                            value = currentPositionMs.toFloat(),
                            onValueChange = { targetMs ->
                                currentPositionMs = targetMs.toLong()
                                exoPlayer?.seekTo(targetMs.toLong())
                            },
                            valueRange = 0f..totalDurationMs.toFloat().coerceAtLeast(1000f),
                            colors = SliderDefaults.colors(
                                thumbColor = DemoGold,
                                activeTrackColor = DemoGold,
                                inactiveTrackColor = PureWhite.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                        )

                        // Transport Row: Play/Pause, Replay, Time Display
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 2.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Play / Pause Button
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(DemoGold.copy(alpha = 0.9f))
                                        .clickable {
                                            if (isPlaying) {
                                                exoPlayer?.pause()
                                            } else {
                                                exoPlayer?.play()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = DemoNavyDark,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Replay Button
                                IconButton(
                                    onClick = {
                                        exoPlayer?.seekTo(0L)
                                        exoPlayer?.play()
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = "Replay Demonstration",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Time Position Indicator
                                val curSec = (currentPositionMs / 1000).toInt()
                                val totSec = (totalDurationMs / 1000).toInt()
                                Text(
                                    text = String.format(java.util.Locale.US, "%02d:%02d / %02d:%02d", curSec / 60, curSec % 60, totSec / 60, totSec % 60),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = AppFontSize.caption,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                )
                            }

                            // Statutory citation chip
                            Text(
                                text = demo.legalReference.take(28) + if (demo.legalReference.length > 28) "..." else "",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = AppFontSize.micro,
                                    color = DemoGoldLight.copy(alpha = 0.85f),
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    Column(modifier = modifier) {
        // Embed Player View (100% unobstructed 16:9 viewport)
        playerContent(false)

        Spacer(modifier = Modifier.height(6.dp))

        // Synchronized Educational Caption Bar Below Viewport
        Surface(
            shape = AppShapeTokens.RadiusMd,
            color = DemoNavyDark,
            border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = activeCaption,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = AppFontSize.label,
                    color = PureWhite,
                    lineHeight = 15.5.sp
                ),
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 3-STAGE PROGRESSION SELECTOR
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            demo.stages.forEach { stage ->
                val isActive = stage.stageNumber == activeStageIndex
                Surface(
                    shape = AppShapeTokens.RadiusSm,
                    color = if (isActive) EmeraldGreen.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = if (isActive) EmeraldGreen else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(AppShapeTokens.RadiusSm)
                        .clickable {
                            exoPlayer?.seekTo(stage.startMs)
                            exoPlayer?.play()
                        }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (isFilipino) "Yugto ${stage.stageNumber}" else "Stage ${stage.stageNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = AppFontSize.micro
                            ),
                            color = if (isActive) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isFilipino) stage.titleFil else stage.titleEn,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = AppFontSize.micro,
                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isActive) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    // Fullscreen Dialog Expanded View
    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                SecureDialogWindowEffect(enabled = true)
                playerContent(true)

                IconButton(
                    onClick = { isFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(44.dp)
                        .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit Fullscreen",
                        tint = PureWhite
                    )
                }
            }
        }
    }
}
