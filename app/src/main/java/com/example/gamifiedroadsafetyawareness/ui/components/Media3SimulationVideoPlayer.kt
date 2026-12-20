package com.example.gamifiedroadsafetyawareness.ui.components

import android.content.Context
import com.example.gamifiedroadsafetyawareness.ui.theme.AppShapeTokens
import com.example.gamifiedroadsafetyawareness.ui.theme.AppFontSize
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.gamifiedroadsafetyawareness.R
import com.example.gamifiedroadsafetyawareness.model.SimulationAssetRegistry
import com.example.gamifiedroadsafetyawareness.security.SecureDialogWindowEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale

// RoadSafe AI Navy & Gold Palette
private val RoadSafeNavyDark = Color(0xFF0A1628)
private val RoadSafeNavyMid = Color(0xFF10264A)
private val RoadSafeGold = Color(0xFFD4A62E)
private val RoadSafeGoldLight = Color(0xFFFFD56B)
private val RoadSafeGreen = Color(0xFF2E7D32)
private val RoadSafeRed = Color(0xFFC62828)
private val PureWhite = Color(0xFFFFFFFF)

/**
 * Helper to dynamically load a photorealistic scenario image from assets/scenarios/
 * Uses robust in-memory byte decoding to bypass Android AssetInputStream seek constraints.
 */
object ScenarioAssetLoader {
    private val memoryCache = mutableMapOf<String, ImageBitmap>()

    fun loadScenarioImage(context: Context, scenarioNumber: Int): ImageBitmap? {
        val cacheKey = String.format(Locale.US, "scenario_%02d", scenarioNumber)
        synchronized(memoryCache) {
            memoryCache[cacheKey]?.let { return it }
        }

        val candidatePaths = listOf(SimulationAssetRegistry.posterAssetPath(scenarioNumber))

        for (path in candidatePaths) {
            try {
                val bytes = context.assets.open(path).use { it.readBytes() }
                if (bytes.isNotEmpty()) {
                    val opts = BitmapFactory.Options().apply {
                        inPreferredConfig = Bitmap.Config.ARGB_8888
                    }
                    var bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                    if (bitmap == null) {
                        // In case of memory pressure, decode at half resolution
                        val fallbackOpts = BitmapFactory.Options().apply {
                            inSampleSize = 2
                            inPreferredConfig = Bitmap.Config.RGB_565
                        }
                        bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, fallbackOpts)
                    }
                    if (bitmap != null) {
                        val imageBitmap = bitmap.asImageBitmap()
                        synchronized(memoryCache) {
                            if (memoryCache.size >= 8) {
                                memoryCache.clear() // Prevent memory exhaustion
                            }
                            memoryCache[cacheKey] = imageBitmap
                        }
                        return imageBitmap
                    }
                }
            } catch (_: Throwable) {
                // Try next candidate
            }
        }
        return null
    }
}

/**
 * Pauses [player] while the host Activity is stopped (app in background / screen off) and resumes
 * it on return if it was playing. Prevents video decoding from draining battery off-screen.
 */
@Composable
internal fun PausePlayerWhenBackgrounded(player: Player?) {
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(player, lifecycleOwner) {
        if (player == null) return@DisposableEffect onDispose {}
        var resumeOnStart = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    resumeOnStart = player.playWhenReady
                    player.pause()
                }
                Lifecycle.Event.ON_START -> if (resumeOnStart) {
                    resumeOnStart = false
                    player.play()
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
}

/**
 * Modern Media3 ExoPlayer Composable with RoadSafe AI Navy & Gold styling.
 *
 * Implements hardware-accelerated 3D instructional demonstration video playback with:
 * - 16:9 cinematic aspect ratio with rounded corners and subtle shadow.
 * - Auto-fallback to custom composable canvas if video file is missing or buffering.
 * - Custom player controls: Play/Pause, Replay, Scrubber Bar, Audio/Mute SFX, Speed selector.
 * - Fullscreen expanded dialog mode with landscape support.
 * - Synchronized bilingual (English/Filipino) step captions with 4-phase storyboard.
 */
@OptIn(UnstableApi::class)
@Composable
fun Media3SimulationVideoPlayer(
    scenarioNumber: Int,
    isProperManeuver: Boolean,
    isFilipino: Boolean,
    modifier: Modifier = Modifier,
    fallbackContent: (@Composable () -> Unit)? = null,
    /** When true the player stays paused (e.g. while a full-screen demonstration dialog covers it). */
    playbackSuspended: Boolean = false
) {
    val context = LocalContext.current
    val metadata = remember(scenarioNumber) { SimulationAssetRegistry.getMetadata(scenarioNumber) }
    // Bird's-eye instructional animation (not recorded footage): captions come from its own steps.
    val diagram = remember(scenarioNumber) {
        com.example.gamifiedroadsafetyawareness.model.DiagramDemonstrations.all[scenarioNumber]
    }

    var isFullscreen by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var totalDurationMs by remember { mutableLongStateOf(14000L) }
    var videoError by remember { mutableStateOf(false) }
    var retryCounter by remember { mutableIntStateOf(0) }
    var isVideoReady by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var resolvedUri by remember { mutableStateOf<Uri?>(null) }
    // Release gate: this video is not approved (or fails its hash check), so it is never shown.
    var videoUnavailable by remember { mutableStateOf(false) }

    LaunchedEffect(scenarioNumber, isProperManeuver, retryCounter) {
        isVideoReady = false
        videoError = false
        // Clear first: the re-resolved URI is usually equal to the old one, and the player below is
        // keyed on it, so without this a retry would keep the player that failed.
        resolvedUri = null
        val demo = com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository.getDemoByScenarioNumber(scenarioNumber)
        val uri = demo?.let {
            com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository.resolvePlayableVideoUri(context, it, isProperManeuver, forceRefresh = retryCounter > 0)
        }
        videoUnavailable = uri == null
        videoError = uri == null
        resolvedUri = uri
    }

    // Prepare ExoPlayer instance if video asset is present
    val exoPlayer = remember(scenarioNumber, resolvedUri) {
        val uri = resolvedUri ?: return@remember null
        try {
            ExoPlayer.Builder(context).build().apply {
                val mediaItem = MediaItem.fromUri(uri)
                setMediaItem(mediaItem)
                repeatMode = Player.REPEAT_MODE_ALL
                prepare()
                playWhenReady = true
            }
        } catch (_: Exception) {
            null
        }
    }

    PausePlayerWhenBackgrounded(exoPlayer)

    LaunchedEffect(playbackSuspended, exoPlayer) {
        if (playbackSuspended) exoPlayer?.pause()
    }

    // Attach ExoPlayer listener and progress polling
    DisposableEffect(exoPlayer) {
        if (exoPlayer != null) {
            if (exoPlayer.playbackState == Player.STATE_READY) {
                isVideoReady = true
                videoError = false
                val dur = exoPlayer.duration
                if (dur > 0) totalDurationMs = dur
            }

            val listener = object : Player.Listener {
                override fun onRenderedFirstFrame() {
                    isVideoReady = true
                    videoError = false
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {
                        Player.STATE_READY -> {
                            isVideoReady = true
                            videoError = false
                            val dur = exoPlayer.duration
                            if (dur > 0) totalDurationMs = dur
                        }
                        Player.STATE_ENDED -> {
                            isPlaying = false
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
            exoPlayer.addListener(listener)

            onDispose {
                exoPlayer.removeListener(listener)
                exoPlayer.release()
            }
        } else {
            onDispose { }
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

    // Continuous progress tracking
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

    // Update player parameters when speed or mute state changes
    LaunchedEffect(isMuted, playbackSpeed, exoPlayer) {
        exoPlayer?.let { player ->
            player.volume = if (isMuted) 0f else 1f
            player.playbackParameters = PlaybackParameters(playbackSpeed)
        }
    }

    // Autohide controls after 3 seconds of inactivity
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(3500)
            showControls = false
        }
    }

    // Current phase calculation (4 phases: 0-3s approach, 3-7s hazard, 7-17s maneuver, 17-25s legal)
    val progressRatio = (currentPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    val activeCaption = remember(progressRatio, isFilipino, isProperManeuver, metadata, diagram) {
        // Diagram steps describe the correct-answer animation only, never the "what went wrong" clip.
        if (diagram != null && isProperManeuver) {
            val step = diagram.steps.lastOrNull { currentPositionMs >= it.startMs } ?: diagram.steps.first()
            return@remember step.captionEn
        }
        when {
            progressRatio < 0.20f -> if (isFilipino) metadata.step1CaptionFil.ifBlank { metadata.step1CaptionEn } else metadata.step1CaptionEn
            progressRatio < 0.50f -> if (isFilipino) metadata.hazardIdentifiedFil.ifBlank { metadata.hazardIdentified } else metadata.hazardIdentified
            progressRatio < 0.85f -> {
                if (isProperManeuver) {
                    if (isFilipino) metadata.step2CaptionFil.ifBlank { metadata.step2CaptionEn } else metadata.step2CaptionEn
                } else {
                    if (isFilipino) metadata.unsafeConsequenceSummaryFil.ifBlank { metadata.unsafeConsequenceSummary } else metadata.unsafeConsequenceSummary
                }
            }
            else -> {
                if (isProperManeuver) {
                    if (isFilipino) metadata.step3CaptionFil.ifBlank { metadata.step3CaptionEn } else metadata.step3CaptionEn
                } else {
                    if (isFilipino) "Babala: Ang maling aksyon ay labag sa ${metadata.legalReferenceFil}" else "Safety Alert: Unsafe maneuver violates ${metadata.legalReference}"
                }
            }
        }
    }

    // Embed Content
    val content: @Composable (isFull: Boolean) -> Unit = { isFull ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (isFull) Modifier.fillMaxHeight() else Modifier.aspectRatio(16f / 9f))
                .clip(RoundedCornerShape(if (isFull) 0.dp else 16.dp))
                .background(RoadSafeNavyDark)
                .border(
                    width = 1.5.dp,
                    color = if (isProperManeuver) RoadSafeGreen.copy(alpha = 0.6f) else RoadSafeRed.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(if (isFull) 0.dp else 16.dp)
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    showControls = !showControls
                }
        ) {
            // LAYER 1: Hardware-accelerated ExoPlayer TextureView PlayerView (single active surface prevents black screen)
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
            } else if (fallbackContent != null && videoError) {
                fallbackContent()
            }

            // LAYER 1.5: Standby / Loading Poster Overlay (Smoothly fades out once video is ready)
            AnimatedVisibility(
                visible = !isVideoReady || videoError,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                val posterBitmap = remember(scenarioNumber) {
                    ScenarioAssetLoader.loadScenarioImage(context, scenarioNumber)
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (posterBitmap != null) {
                        Image(
                            bitmap = posterBitmap,
                            contentDescription = "Scenario $scenarioNumber 3D Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(RoadSafeNavyMid, RoadSafeNavyDark)
                                    )
                                )
                        )
                    }

                    if (!videoError) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            CircularProgressIndicator(
                                color = RoadSafeGold,
                                modifier = Modifier.size(36.dp),
                                strokeWidth = 3.dp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (isFilipino) "3D DEMONSTRASYON: SITWASYON #${scenarioNumber}" else "3D DEMONSTRATION: SCENARIO #${scenarioNumber}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = metadata.hazardCategory,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = RoadSafeGoldLight
                                )
                            )
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = RoadSafeGoldLight,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (videoUnavailable) {
                                    if (isFilipino) "Hindi pa available ang video na ito. Sundin ang mga hakbang sa ibaba." else "This demonstration video is not available yet. Follow the steps below."
                                } else {
                                    if (isFilipino) "Hindi ma-load ang 3D video. Subukang muli." else "Unable to play 3D video. Tap below to retry."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(color = PureWhite, fontWeight = FontWeight.SemiBold),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            if (!videoUnavailable) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { resolvedUri = null; retryCounter++ },
                                colors = ButtonDefaults.buttonColors(containerColor = RoadSafeGold, contentColor = RoadSafeNavyDark)
                            ) {
                                Text(text = if (isFilipino) "Subukang Muli" else "Retry Playback", fontWeight = FontWeight.Bold, fontSize = AppFontSize.label)
                            }
                            }
                        }
                    }
                }
            }

            // LAYER 2: TOP HUD OVERLAY (Scenario ID, Perspective, Mode Badge, Fullscreen & SFX Toggles)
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
                    // Badge: Mode & Scenario #
                    Surface(
                        shape = AppShapeTokens.RadiusSm,
                        color = if (isProperManeuver) RoadSafeGreen.copy(alpha = 0.9f) else RoadSafeRed.copy(alpha = 0.9f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isProperManeuver) Icons.Rounded.VerifiedUser else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when {
                                    !isProperManeuver -> "HAZARD REPLAY • #%02d".format(scenarioNumber)
                                    diagram != null -> "CORRECT WAY • ANIMATION • #%02d".format(scenarioNumber)
                                    else -> "PROPER 3D DEMO • #%02d".format(scenarioNumber)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = AppFontSize.micro,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = PureWhite
                            )
                        }
                    }

                    // Action Controls: Speed, Audio, Fullscreen
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Playback Speed Toggle (1.0x -> 0.75x -> 0.5x -> 1.0x)
                        Surface(
                            shape = AppShapeTokens.RadiusXs,
                            color = Color.Black.copy(alpha = 0.6f),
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
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = AppFontSize.micro,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = RoadSafeGoldLight,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }

                        // Mute/Audio SFX Toggle
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Audio SFX",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        // Fullscreen Toggle
                        IconButton(
                            onClick = { isFullscreen = !isFullscreen },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isFull) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = "Fullscreen",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // LAYER 3: TRANSPORT CONTROLS & SCRUBBER (Show/Hide with touch; captions sit below 16:9 viewport when !isFull)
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
                                fontSize = AppFontSize.label,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 15.sp
                            ),
                            color = PureWhite,
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }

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
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.90f))
                                )
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        // Interactive Scrubber Slider
                        Slider(
                            value = currentPositionMs.toFloat().coerceIn(0f, totalDurationMs.toFloat().coerceAtLeast(1000f)),
                            onValueChange = { targetMs ->
                                val seekPos = targetMs.toLong()
                                currentPositionMs = seekPos
                                exoPlayer?.seekTo(seekPos)
                            },
                            valueRange = 0f..totalDurationMs.toFloat().coerceAtLeast(1000f),
                            colors = SliderDefaults.colors(
                                thumbColor = RoadSafeGold,
                                activeTrackColor = RoadSafeGold,
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(18.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Play/Pause, Replay, Timestamp Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Play / Pause Button
                                IconButton(
                                    onClick = {
                                        exoPlayer?.let { player ->
                                            if (player.isPlaying) player.pause() else player.play()
                                        } ?: run {
                                            isPlaying = !isPlaying
                                        }
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play/Pause",
                                        tint = RoadSafeGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                // Replay Button
                                IconButton(
                                    onClick = {
                                        exoPlayer?.seekTo(0)
                                        exoPlayer?.play()
                                        currentPositionMs = 0L
                                        isPlaying = true
                                    },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = "Replay",
                                        tint = PureWhite.copy(alpha = 0.85f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Current Time / Total Time
                                val curSec = (currentPositionMs / 1000).toInt()
                                val totSec = (totalDurationMs / 1000).toInt().coerceAtLeast(1)
                                Text(
                                    text = "%02d:%02d / %02d:%02d".format(curSec / 60, curSec % 60, totSec / 60, totSec % 60),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = AppFontSize.micro,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = PureWhite.copy(alpha = 0.8f)
                                )
                            }

                            // Legal Tag Pill
                            Surface(
                                shape = AppShapeTokens.RadiusXs,
                                color = RoadSafeNavyMid.copy(alpha = 0.85f),
                                border = androidx.compose.foundation.BorderStroke(0.5.dp, RoadSafeGold.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = metadata.legalReference.substringBefore(" (").take(22),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = AppFontSize.micro,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = RoadSafeGoldLight,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Normal In-Screen Card View (100% unobstructed 16:9 cockpit viewport + synchronized caption bar below)
    Column(modifier = modifier.fillMaxWidth()) {
        content(false)
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = AppShapeTokens.RadiusMd,
            color = RoadSafeNavyDark,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isProperManeuver) RoadSafeGreen.copy(alpha = 0.45f) else RoadSafeRed.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = activeCaption,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = AppFontSize.label,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 15.5.sp
                ),
                color = PureWhite,
                maxLines = 2,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }
    }

    // Fullscreen Dialog View
    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = true,
                dismissOnClickOutside = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                SecureDialogWindowEffect(enabled = true)
                content(true)
            }
        }
    }
}
