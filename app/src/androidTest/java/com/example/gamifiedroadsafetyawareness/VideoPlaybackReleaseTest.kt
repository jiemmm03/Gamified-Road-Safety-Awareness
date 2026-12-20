package com.example.gamifiedroadsafetyawareness

import android.content.Context
import android.graphics.ImageFormat
import android.media.ImageReader
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
import com.example.gamifiedroadsafetyawareness.repository.VideoReleaseGate
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Part 18 in-app playback check. For every video in the release manifest it goes through the app's
 * own resolver (release gate + SHA-256 check + extraction) and, for released videos, plays the
 * result with ExoPlayer to the end, checks pause/resume and replay, and releases the player.
 * Blocked videos must resolve to null (the player then shows its fallback).
 *
 * Results are written to the app's external files dir as playback_results_<online|offline>.json;
 * "offline" is the measured network state, not an argument. Pull them with adb and merge them
 * into docs/video-release/playback_results.json.
 */
@RunWith(AndroidJUnit4::class)
class VideoPlaybackReleaseTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun networkAvailable(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val caps = cm.getNetworkCapabilities(cm.activeNetwork ?: return false) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun manifest(): List<VideoReleaseGate.Entry> =
        context.assets.open(VideoReleaseGate.MANIFEST_ASSET).bufferedReader().use {
            VideoReleaseGate.parse(it.readText()).values.toList()
        }

    @Test
    fun everyManifestVideoBehavesCorrectlyInTheApp() {
        val offline = !networkAvailable()
        val results = JSONArray()
        val failures = mutableListOf<String>()
        val thread = HandlerThread("playback-test").apply { start() }
        val handler = Handler(thread.looper)
        val reader = ImageReader.newInstance(1280, 720, ImageFormat.YUV_420_888, 4).apply {
            setOnImageAvailableListener({ r -> r.acquireLatestImage()?.close() }, handler)
        }
        try {
            for (e in manifest()) {
                val n = Regex("scenario_(\\d+)").find(e.asset)!!.groupValues[1].toInt()
                val proper = !e.asset.endsWith("_wrong.mp4")
                val demo = DrivingDemoRepository.getDemoByScenarioNumber(n)
                val r = JSONObject().put("asset", e.asset).put("sha256", e.sha256).put("status", e.status)
                    .put("offline", offline)
                val uri = demo?.let { runBlocking { DrivingDemoRepository.resolvePlayableVideoUri(context, it, proper) } }
                if (!VideoReleaseGate.isReleasable(e)) {
                    val ok = uri == null
                    r.put("check", "blocked video resolves to fallback").put("passed", ok)
                    if (!ok) failures += "${e.asset}: blocked (${e.status}) but resolved to $uri"
                } else if (uri == null) {
                    r.put("check", "play").put("passed", false).put("error", "released video did not resolve")
                    failures += "${e.asset}: released but did not resolve"
                } else {
                    val p = play(uri.toString(), handler, reader)
                    for ((k, v) in p) r.put(k, v)
                    val ok = p["passed"] == true
                    r.put("check", "play to end, pause/resume, replay, release")
                    if (!ok) failures += "${e.asset}: ${p["error"]}"
                }
                results.put(r)
            }
        } finally {
            reader.close()
            thread.quitSafely()
        }
        val out = JSONObject()
            .put("device", "${Build.MANUFACTURER} ${Build.MODEL} (API ${Build.VERSION.SDK_INT})")
            .put("isEmulator", Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk_gphone") || Build.HARDWARE.contains("ranchu"))
            .put("offline", offline)
            .put("results", results)
        val file = File(context.getExternalFilesDir(null), "playback_results_${if (offline) "offline" else "online"}.json")
        file.writeText(out.toString(1))
        assertTrue("Playback failures:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    /** Plays one file at 2x to the end on a background looper; every step is timed out. */
    private fun play(uri: String, handler: Handler, reader: ImageReader): Map<String, Any> {
        val error = AtomicReference<String?>(null)
        val ended = CountDownLatch(1)
        val ready = CountDownLatch(1)
        val playerRef = AtomicReference<ExoPlayer>()
        fun <T> onPlayer(block: (ExoPlayer) -> T): T {
            val result = AtomicReference<T>()
            val done = CountDownLatch(1)
            handler.post { result.set(block(playerRef.get())); done.countDown() }
            check(done.await(10, TimeUnit.SECONDS)) { "player thread blocked" }
            return result.get()
        }
        val started = System.currentTimeMillis()
        handler.post {
            val p = ExoPlayer.Builder(context).setLooper(handler.looper).build()
            p.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) ready.countDown()
                    if (state == Player.STATE_ENDED) ended.countDown()
                }
                override fun onPlayerError(e: PlaybackException) {
                    error.compareAndSet(null, "${e.errorCodeName}: ${e.message}")
                    ready.countDown(); ended.countDown()
                }
            })
            p.setVideoSurface(reader.surface)
            p.repeatMode = Player.REPEAT_MODE_OFF
            p.playbackParameters = PlaybackParameters(2f)
            p.setMediaItem(MediaItem.fromUri(uri))
            p.prepare()
            p.playWhenReady = true
            playerRef.set(p)
        }
        val out = mutableMapOf<String, Any>()
        try {
            if (!ready.await(15, TimeUnit.SECONDS)) error.compareAndSet(null, "not ready within 15 s")
            val duration = if (error.get() == null) onPlayer { it.duration } else 0L
            out["durationMs"] = duration
            out["loadMs"] = System.currentTimeMillis() - started

            // Pause / resume about one second in.
            if (error.get() == null) {
                Thread.sleep(1000)
                onPlayer { it.pause() }
                // Measure the hold, not the hand-off: wait until the player reports it has stopped.
                var settle = 0
                while (onPlayer { it.isPlaying } && settle < 20) { Thread.sleep(50); settle++ }
                Thread.sleep(200)
                val atPause = onPlayer { it.currentPosition }
                Thread.sleep(600)
                val afterWait = onPlayer { it.currentPosition }
                out["pauseDriftMs"] = afterWait - atPause
                out["pauseHeld"] = kotlin.math.abs(afterWait - atPause) < 100
                if (out["pauseHeld"] != true) error.compareAndSet(null, "position moved ${afterWait - atPause} ms while paused")
                val beforeResume = onPlayer { it.play(); it.currentPosition }
                Thread.sleep(500)
                val afterResume = onPlayer { it.currentPosition }
                out["resumed"] = afterResume > beforeResume
                if (out["resumed"] != true) error.compareAndSet(null, "did not resume after pause")
            }
            // Play to the end.
            if (error.get() == null && !ended.await(duration / 2 + 20_000, TimeUnit.MILLISECONDS)) {
                error.compareAndSet(null, "did not reach the end")
            }
            if (error.get() == null) {
                val counters = onPlayer { it.videoDecoderCounters }
                val rendered = counters?.renderedOutputBufferCount ?: 0
                out["renderedFrames"] = rendered
                out["droppedFrames"] = counters?.droppedBufferCount ?: 0
                out["skippedFrames"] = counters?.skippedOutputBufferCount ?: 0
                if (rendered == 0) error.compareAndSet(null, "no frames rendered")
            }
            // Replay from the start.
            if (error.get() == null) {
                onPlayer { it.seekTo(0); it.play() }
                Thread.sleep(1500)
                val pos = onPlayer { it.currentPosition }
                val state = onPlayer { it.playbackState }
                out["replayPositionMs"] = pos
                if (pos < 300 || state == Player.STATE_ENDED || state == Player.STATE_IDLE) {
                    error.compareAndSet(null, "replay did not play (position $pos, state $state)")
                }
            }
        } finally {
            onPlayer { it?.release(); true }
        }
        out["released"] = true
        error.get()?.let { out["error"] = it }
        out["passed"] = error.get() == null
        return out
    }
}
