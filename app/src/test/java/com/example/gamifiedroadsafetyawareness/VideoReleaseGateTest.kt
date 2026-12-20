package com.example.gamifiedroadsafetyawareness

import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.gamifiedroadsafetyawareness.model.ChatScenarios
import com.example.gamifiedroadsafetyawareness.model.SimulationAssetRegistry
import com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
import com.example.gamifiedroadsafetyawareness.repository.VideoReleaseGate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Part 18 release gate: the bundled manifest maps every active question to its own video by stable
 * ID, every entry's SHA-256 matches the shipped file, and only APPROVED / INTEGRATED /
 * RELEASE_VERIFIED videos can ever reach the player.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = LayoutTestApp::class)
class VideoReleaseGateTest {

    private val allStatuses = setOf(
        "GENERATED", "UNDER_REVIEW", "REJECTED", "REGENERATION_REQUIRED",
        "APPROVED", "INTEGRATED", "RELEASE_VERIFIED"
    )

    private fun repoFile(path: String): File =
        listOf(File(path), File("app/$path")).firstOrNull { it.exists() } ?: File(path)

    private val packDir: File =
        listOf(File("../demo_videos/src/main/assets"), File("demo_videos/src/main/assets")).first { it.exists() }

    private fun manifest(): Map<String, VideoReleaseGate.Entry> =
        VideoReleaseGate.parse(repoFile("src/main/assets/${VideoReleaseGate.MANIFEST_ASSET}").readText())

    @Test
    fun manifestMapsEveryActiveQuestionToItsOwnVideo() {
        val m = manifest()
        val expected = mutableMapOf<String, String>()
        for (s in ChatScenarios.all) {
            expected[SimulationAssetRegistry.properVideoAssetPath(s.scenarioNumber)] = s.id
            if (s.scenarioNumber in 1..20) {
                expected[SimulationAssetRegistry.wrongVideoAssetPath(s.scenarioNumber)] = s.id
            }
        }
        assertEquals("manifest assets differ from the active question mapping", expected.keys, m.keys)
        for ((asset, questionId) in expected) {
            assertEquals("$asset is mapped to the wrong question", questionId, m.getValue(asset).questionId)
        }
        // Stable IDs: question N always uses scenario_NN, never an array position.
        for (s in ChatScenarios.all) {
            assertEquals(String.format("sim_%02d", s.scenarioNumber), s.id)
        }
    }

    @Test
    fun everyEntryHasAKnownStatusAndMatchesTheShippedFile() {
        val bundled = packDir.resolve("demonstrations").listFiles { f -> f.name.endsWith(".mp4") }!!
            .map { "demonstrations/${it.name}" }.toSet()
        val m = manifest()
        assertEquals("unmapped or missing video files", bundled, m.keys)
        for (e in m.values) {
            assertTrue("${e.asset}: unknown status ${e.status}", e.status in allStatuses)
            val file = File(packDir, e.asset)
            assertTrue("${e.asset}: file missing", file.isFile)
            assertTrue("${e.asset}: zero-byte file", file.length() > 0)
            val actual = file.inputStream().use(VideoReleaseGate::sha256)
            assertEquals("${e.asset}: file changed since the gate ran (re-run gate.py)", e.sha256, actual)
        }
        assertEquals("duplicate content under two questions", m.size, m.values.map { it.sha256 }.toSet().size)
    }

    @Test
    fun onlyProductionStatusesArePlayable() {
        for (status in allStatuses) {
            val e = VideoReleaseGate.Entry("demonstrations/x.mp4", "sim_01", status, "a".repeat(64))
            assertEquals(status, status in setOf("APPROVED", "INTEGRATED", "RELEASE_VERIFIED"), VideoReleaseGate.isReleasable(e))
        }
        // An approved status without a recorded hash is not playable.
        assertFalse(VideoReleaseGate.isReleasable(VideoReleaseGate.Entry("a", "sim_01", "APPROVED", "")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun duplicateManifestEntriesAreRejected() {
        VideoReleaseGate.parse(
            """{"videos":[{"asset":"a","questionId":"sim_01","status":"APPROVED","sha256":""},
                          {"asset":"a","questionId":"sim_02","status":"APPROVED","sha256":""}]}"""
        )
    }

    @Test
    fun rejectedVideosAreNeverResolvedForPlayback() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val real = manifest()
        // Blocked entries in the shipped manifest, if any, must not resolve.
        for (e in real.values.filter { !VideoReleaseGate.isReleasable(it) }) {
            val n = Regex("scenario_(\\d+)").find(e.asset)!!.groupValues[1].toInt()
            val demo = DrivingDemoRepository.getDemoByScenarioNumber(n)!!
            val uri = DrivingDemoRepository.resolvePlayableVideoUri(context, demo, isProperManeuver = !e.asset.endsWith("_wrong.mp4"))
            assertNull("${e.asset} (${e.status}) must not be playable", uri)
        }
        // Independent of the current manifest: every non-production status blocks playback even when
        // the file and its SHA-256 are intact.
        try {
            for (status in allStatuses - setOf("APPROVED", "INTEGRATED", "RELEASE_VERIFIED")) {
                for (wrong in listOf(false, true)) {
                    val asset = if (wrong) SimulationAssetRegistry.wrongVideoAssetPath(2) else SimulationAssetRegistry.properVideoAssetPath(2)
                    val orig = real.getValue(asset)
                    VideoReleaseGate.overrideForTest(real + (asset to orig.copy(status = status)))
                    val demo = DrivingDemoRepository.getDemoByScenarioNumber(2)!!
                    val uri = DrivingDemoRepository.resolvePlayableVideoUri(context, demo, isProperManeuver = !wrong, forceRefresh = true)
                    assertNull("$asset with status $status must not be playable", uri)
                }
            }
        } finally {
            VideoReleaseGate.resetForTest()
        }
    }

    @Test
    fun releasedVideoResolvesToAHashVerifiedCopyOfItsOwnFile() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val released = manifest().values.firstOrNull { VideoReleaseGate.isReleasable(it) && !it.asset.endsWith("_wrong.mp4") }
        assumeTrue("no released videos in this manifest", released != null)
        val n = Regex("scenario_(\\d+)").find(released!!.asset)!!.groupValues[1].toInt()
        val demo = DrivingDemoRepository.getDemoByScenarioNumber(n)!!
        val uri: Uri? = DrivingDemoRepository.resolvePlayableVideoUri(context, demo)
        assertNotNull(uri)
        val file = File(uri!!.path!!)
        assertTrue(file.name.startsWith(String.format("scenario_%02d_", n)))
        assertEquals(released.sha256, file.inputStream().use(VideoReleaseGate::sha256))

        // A damaged cached copy is replaced on retry, never played.
        file.writeBytes(ByteArray(1024))
        val again = DrivingDemoRepository.resolvePlayableVideoUri(context, demo, forceRefresh = true)
        assertNotNull(again)
        assertEquals(released.sha256, File(again!!.path!!).inputStream().use(VideoReleaseGate::sha256))
    }
}
