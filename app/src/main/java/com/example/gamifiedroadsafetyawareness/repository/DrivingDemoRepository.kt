package com.example.gamifiedroadsafetyawareness.repository

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.gamifiedroadsafetyawareness.model.DemoStage
import com.example.gamifiedroadsafetyawareness.model.DrivingDemoMetadata
import com.example.gamifiedroadsafetyawareness.model.SimulationAssetRegistry
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Repository orchestrating 3D Driving Demonstrations across RoadSafe AI.
 *
 * Core Capabilities:
 * 1. Complete Catalog of 20 3D Driving Demonstrations with statutory citations (R.A. 4136, DPWH, LTO).
 * 2. Smart Context-Aware Question Matching: Maps any quiz question or hazard to its best 3D demo.
 * 3. Offline-First Disk Caching: Extracts MP4 videos from assets to local cache to guarantee zero
 *    decoder buffering deadlock and instant random seeking on all Android devices.
 * 4. Google Cloud Firestore Synchronization: Tracks view/completion engagement and supports remote overrides.
 */
object DrivingDemoRepository {

    private const val TAG = "DrivingDemoRepository"
    private const val DEMO_COLLECTION = "driving_demonstrations"
    private val DIAGRAM_STEP_TITLES_FIL = listOf("Sitwasyon", "Panganib", "Tamang Kilos", "Ligtas na Resulta")

    // In-memory catalog initialized from authoritative SimulationAssetRegistry
    private val demoCatalog = ConcurrentHashMap<String, DrivingDemoMetadata>()
    private val scenarioIndexMap = ConcurrentHashMap<Int, String>()
    private val extractMutex = Mutex()

    init {
        initializeCatalog()
    }

    private fun initializeCatalog() {
        for (i in SimulationAssetRegistry.demonstrationScenarioNumbers()) {
            val meta = SimulationAssetRegistry.getMetadata(i)
            val demoId = "demo_${String.format(Locale.US, "%02d", i)}"
            // Bird's-eye instructional animation: its own four on-screen steps and timings, no
            // separate "what went wrong" clip, and labelled as generated (not verified footage).
            val diagram = com.example.gamifiedroadsafetyawareness.model.DiagramDemonstrations.all[i]

            val stages = diagram?.steps?.map { step ->
                DemoStage(
                    stageNumber = step.number,
                    titleEn = step.titleEn,
                    titleFil = DIAGRAM_STEP_TITLES_FIL.getOrElse(step.number - 1) { step.titleEn },
                    captionEn = step.captionEn,
                    captionFil = "", // Filipino captions to be supplied by the owner; the player falls back to English.
                    startMs = step.startMs,
                    endMs = step.endMs
                )
            } ?: listOf(
                DemoStage(
                    stageNumber = 1,
                    titleEn = "Road Situation & Hazard Identification",
                    titleFil = "Sitwasyon sa Kalsada at Pagtukoy ng Panganib",
                    captionEn = meta.step1CaptionEn,
                    captionFil = meta.step1CaptionFil,
                    startMs = 0L,
                    endMs = 4400L
                ),
                DemoStage(
                    stageNumber = 2,
                    titleEn = "Proper First-Person Driving Maneuver",
                    titleFil = "Tamang Kilos sa Pagmamaneho (Driver POV)",
                    captionEn = meta.step2CaptionEn,
                    captionFil = meta.step2CaptionFil,
                    startMs = 4400L,
                    endMs = 10200L
                ),
                DemoStage(
                    stageNumber = 3,
                    titleEn = "Safety Rule & Statutory Compliance",
                    titleFil = "Alituntunin sa Kaligtasan at Pagsunod sa Batas",
                    captionEn = meta.step3CaptionEn,
                    captionFil = meta.step3CaptionFil,
                    startMs = 10200L,
                    endMs = 14500L
                )
            )

            val topics = extractTopicsForScenario(i)
            val sc = com.example.gamifiedroadsafetyawareness.model.ChatScenarios.all.firstOrNull { it.scenarioNumber == i }

            val demo = DrivingDemoMetadata(
                demoId = demoId,
                scenarioNumber = i,
                title = meta.title,
                titleFil = meta.title,
                description = meta.safeActionSummary,
                descriptionFil = meta.safeActionSummaryFil,
                hazardCategory = meta.hazardCategory,
                hazardCategoryFil = meta.hazardCategory,
                legalReference = meta.legalReference,
                legalReferenceFil = meta.legalReferenceFil,
                videoAssetPath = SimulationAssetRegistry.properVideoAssetPath(i),
                remoteVideoUrl = null,
                posterAssetPath = SimulationAssetRegistry.posterAssetPath(i),
                remotePosterUrl = null,
                stages = stages,
                isEnabled = true,
                viewCount = 0,
                completionCount = 0,
                associatedTopics = topics,
                associatedQuestionIds = listOf(i),
                scenarioId = sc?.id ?: "sim_${String.format(Locale.US, "%02d", i)}",
                questionId = i,
                scenarioTitle = sc?.title ?: meta.title,
                properManeuverVideoUrl = null,
                whatWentWrongVideoUrl = null,
                properManeuverAssetPath = SimulationAssetRegistry.properVideoAssetPath(i),
                whatWentWrongAssetPath = if (i in 1..20) SimulationAssetRegistry.wrongVideoAssetPath(i) else "",
                incorrectAnswerMapping = sc?.options?.filter { !it.isCorrect }?.associate { it.label to it.riskLevel } ?: emptyMap(),
                hazardDescription = sc?.hazardIdentified?.ifBlank { meta.hazardIdentified } ?: meta.hazardIdentified,
                recommendedAction = sc?.recommendedAction?.ifBlank { meta.safeActionSummary } ?: meta.safeActionSummary,
                safetyPrinciple = sc?.safetyPrinciple?.ifBlank { meta.legalReference } ?: meta.legalReference,
                weatherCondition = sc?.weather?.ifBlank { "Clear Daylight" } ?: "Clear Daylight",
                roadCondition = sc?.roadGripReduction?.ifBlank { "0% Grip Loss" } ?: "0% Grip Loss",
                videoDurationSec = diagram?.let { (it.durationMs / 1000L).toInt() } ?: 15,
                videoStatus = when {
                    diagram != null -> "GENERATED_DIAGRAM_ANIMATION"
                    i in 1..20 -> "VERIFIED_FPV_PHOTOREAL_V8"
                    else -> "VERIFIED_FPV_PHOTOREAL_3D"
                }
            )

            demoCatalog[demoId] = demo
            scenarioIndexMap[i] = demoId
        }
    }

    private fun extractTopicsForScenario(scenarioNumber: Int): List<String> {
        return when (scenarioNumber) {
            1 -> listOf("pedestrian", "crosswalk", "public market", "vendor", "tricycle")
            2 -> listOf("traffic light", "amber", "yellow", "poblacion", "intersection", "stop line")
            3 -> listOf("school zone", "20 km/h", "children", "dismissal", "dagami central school")
            4 -> listOf("stop sign", "four-way", "multicab", "right of way", "barangay junction")
            5 -> listOf("right turn", "cyclist", "bicycle", "underbone motorcycle", "30 meters", "right-hook")
            6 -> listOf("tailgating", "delivery van", "flashing headlights", "provincial road", "give way")
            7 -> listOf("monsoon", "heavy rain", "oily asphalt", "low-beam", "wipers", "following distance")
            8 -> listOf("jeepney", "emergency braking", "threshold braking", "no brake lights", "abs")
            9 -> listOf("overtaking", "cargo truck", "palay", "solid yellow line", "hill crest")
            10 -> listOf("jaywalker", "parked bus", "occluded pedestrian", "bumper", "horn warning")
            11 -> listOf("night driving", "high-beam", "glare", "unlit road", "white edge line")
            12 -> listOf("carabao", "livestock", "farmer", "rural road", "rice paddies")
            13 -> listOf("roundabout", "rotonda", "circulating", "third exit", "yield")
            14 -> listOf("lane-splitting", "10-wheeler", "blind spot", "no-zone", "narrow bridge")
            15 -> listOf("distracted driving", "smartphone", "phone call", "text message", "ra 10913")
            16 -> listOf("brake fade", "hydraulic failure", "steep descent", "downshift", "engine braking")
            17 -> listOf("hydroplaning", "aquaplaning", "standing water", "typhoon", "ease off accelerator")
            18 -> listOf("ambulance", "code-3", "emergency vehicle", "narrow bridge", "shoulder")
            19 -> listOf("blind curve", "night fog", "overloaded truck", "encroachment", "right shoulder")
            20 -> listOf("tire blowout", "front-left wheel", "70 km/h", "counter-steer", "no hard brake")
            31 -> listOf("uphill", "hill start", "steep incline", "rollback", "brake and accelerator")
            35 -> listOf("sloping roadside", "parking brake", "curb", "wheel position", "park gear")
            40 -> listOf("motorcycle blind spot", "shoulder check", "left lane change", "mirrors")
            41 -> listOf("motorcycle traffic", "dense urban traffic", "predictable lane", "early signal")
            42 -> listOf("intersection conflict", "uncontrolled four-way", "fast cross traffic", "defensive yield")
            43 -> listOf("wrong-way vehicle", "opposing vehicle in lane", "safe space", "provincial road")
            else -> listOf("defensive driving", "safety")
        }
    }

    /**
     * Retrieve all 20 driving demonstrations.
     */
    fun getAllDemos(): List<DrivingDemoMetadata> {
        return demoCatalog.values.sortedBy { it.scenarioNumber }
    }

    /**
     * Retrieve a demonstration by its unique demo ID.
     */
    fun getDemoById(demoId: String): DrivingDemoMetadata? {
        return demoCatalog[demoId]
    }

    /**
     * Retrieve a demonstration by scenario number (1..20).
     */
    /** The demonstration recorded for this scenario, or null if it has none (never another scenario's video). */
    fun getDemoByScenarioNumber(scenarioNumber: Int): DrivingDemoMetadata? {
        val demoId = scenarioIndexMap[scenarioNumber] ?: return null
        return demoCatalog[demoId]
    }

    /**
     * Context-aware matching: Finds the most educational 3D demonstration
     * corresponding to a quiz question's content or question ID.
     */
    fun getDemoForQuestion(questionId: Int, questionText: String): DrivingDemoMetadata {
        val qLower = questionText.lowercase(Locale.ROOT)

        // 1. Check keyword topic matching against Dagami 20-scenario catalog
        val matchedScenario = when {
            qLower.contains("market") || qLower.contains("crosswalk") || qLower.contains("vendor") -> 1
            qLower.contains("amber") || qLower.contains("traffic light") || qLower.contains("dilaw") -> 2
            qLower.contains("school") || qLower.contains("paaralan") || qLower.contains("20 km/h") -> 3
            qLower.contains("stop sign") || qLower.contains("multicab") || qLower.contains("octagonal") -> 4
            qLower.contains("cyclist") || qLower.contains("bicycle") || qLower.contains("right turn") -> 5
            qLower.contains("tailgat") || qLower.contains("brake-check") || qLower.contains("delivery van") -> 6
            qLower.contains("monsoon") || qLower.contains("oily") || (qLower.contains("rain") && qLower.contains("low-beam")) -> 7
            qLower.contains("jeepney") || qLower.contains("threshold braking") -> 8
            qLower.contains("palay") || qLower.contains("solid yellow") || qLower.contains("overtaking") -> 9
            qLower.contains("jaywalker") || qLower.contains("parked bus") || qLower.contains("bumper") -> 10
            qLower.contains("high-beam") || qLower.contains("high beam") || qLower.contains("glare") || qLower.contains("silaw") -> 11
            qLower.contains("carabao") || qLower.contains("kalabaw") || qLower.contains("livestock") -> 12
            qLower.contains("rotonda") || qLower.contains("roundabout") -> 13
            qLower.contains("10-wheeler") || qLower.contains("no-zone") || qLower.contains("lane-splitting") -> 14
            qLower.contains("phone") || qLower.contains("smartphone") || qLower.contains("10913") || qLower.contains("distract") -> 15
            qLower.contains("brake fade") || qLower.contains("hydraulic") || qLower.contains("downshift") -> 16
            qLower.contains("hydroplan") || qLower.contains("aquaplan") || qLower.contains("standing water") -> 17
            qLower.contains("ambulance") || qLower.contains("emergency") || qLower.contains("siren") -> 18
            qLower.contains("fog") || qLower.contains("hamog") || qLower.contains("blind curve") -> 19
            qLower.contains("tire") || qLower.contains("gulong") || qLower.contains("blowout") -> 20
            else -> {
                ((questionId - 1).coerceAtLeast(0) % 20) + 1
            }
        }

        // matchedScenario is always 1..20, and each of those has a catalogued demo.
        return checkNotNull(getDemoByScenarioNumber(matchedScenario)) { "No demo catalogued for scenario $matchedScenario" }
    }

    /**
     * Phase 10: Returns true ONLY when the playable demonstration file is actually present in local
     * disk cache (never claims offline availability based solely on a URL or database row).
     */
    fun isVideoCachedLocally(
        context: Context,
        scenarioNumber: Int,
        isProperManeuver: Boolean = true
    ): Boolean {
        val suffix = if (isProperManeuver) "proper" else "wrong"
        val dir = demoCacheDir(context)
        val localExtracted = File(dir, "scenario_${String.format(Locale.US, "%02d", scenarioNumber)}_$suffix.mp4")
        val remoteCached = File(dir, "remote_scenario_${String.format(Locale.US, "%02d", scenarioNumber)}_$suffix.mp4")
        return (localExtracted.isFile && localExtracted.length() > 50_000L) ||
            (remoteCached.isFile && remoteCached.length() > 50_000L)
    }

    /**
     * Resolves the playable video URI for ExoPlayer.
     * Supports remote Firebase Storage / HTTPS URLs with local disk caching, bounded retries on
     * transient network failures, zero duplicate downloads, and graceful offline fallback to bundled
     * Play Asset Delivery MP4 assets.
     */
    suspend fun resolvePlayableVideoUri(
        context: Context,
        demo: DrivingDemoMetadata,
        isProperManeuver: Boolean = true,
        // Set on a retry after a playback error: discard the cached copy (it may be damaged) and
        // re-extract this scenario's own bundled video. Never substitutes another scenario's video.
        forceRefresh: Boolean = false
    ): Uri {
        return withContext(Dispatchers.IO) {
            val remoteUrl = if (isProperManeuver) {
                demo.properManeuverVideoUrl?.takeIf { it.isNotBlank() } ?: demo.remoteVideoUrl?.takeIf { it.isNotBlank() }
            } else {
                demo.whatWentWrongVideoUrl?.takeIf { it.isNotBlank() }
            }
            val assetPath = if (isProperManeuver) demo.properManeuverAssetPath else demo.whatWentWrongAssetPath

            // Serialized: two players (dialog + inline card) may request the same video at once.
            extractMutex.withLock {
                val suffix = if (isProperManeuver) "proper" else "wrong"
                val cacheDir = demoCacheDir(context)

                // 1. Remote override with persistent local disk cache, retry, and graceful offline fallback
                if (!remoteUrl.isNullOrBlank()) {
                    val remoteTarget = File(cacheDir, "remote_scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_$suffix.mp4")
                    if (forceRefresh && remoteTarget.exists()) remoteTarget.delete()
                    if (remoteTarget.isFile && remoteTarget.length() > 50_000L) {
                        return@withContext Uri.fromFile(remoteTarget)
                    }
                    var attempt = 0
                    while (attempt < 2) {
                        attempt++
                        try {
                            val tempRemote = File(cacheDir, "remote_scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_$suffix.tmp")
                            val conn = (java.net.URL(remoteUrl).openConnection() as java.net.HttpURLConnection).apply {
                                connectTimeout = 5_000
                                readTimeout = 10_000
                                instanceFollowRedirects = true
                            }
                            try {
                                if (conn.responseCode in 200..299) {
                                    conn.inputStream.use { input ->
                                        FileOutputStream(tempRemote).use { output -> input.copyTo(output) }
                                    }
                                    if (tempRemote.length() > 50_000L) {
                                        if (remoteTarget.exists()) remoteTarget.delete()
                                        if (!tempRemote.renameTo(remoteTarget)) {
                                            tempRemote.copyTo(remoteTarget, overwrite = true)
                                            tempRemote.delete()
                                        }
                                        return@withContext Uri.fromFile(remoteTarget)
                                    }
                                }
                            } finally {
                                conn.disconnect()
                            }
                        } catch (e: Exception) {
                            Log.w(TAG, "Remote video fetch attempt $attempt failed for $remoteUrl", e)
                        }
                    }
                    // If remote media is missing/offline and no bundled asset exists, return remote URI for ExoPlayer error handling
                    if (assetPath.isBlank()) {
                        return@withContext Uri.parse(remoteUrl)
                    }
                }

                val targetFile = File(cacheDir, "scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_$suffix.mp4")
                if (forceRefresh && targetFile.exists()) targetFile.delete()
                if (targetFile.exists() && targetFile.length() > 50000L) {
                    return@withContext Uri.fromFile(targetFile)
                }

                // 2. Extract the single bundled asset for this demonstration variant
                if (assetPath.isNotBlank()) {
                    try {
                        val tempFile = File(cacheDir, "scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_$suffix.tmp")
                        context.assets.open(assetPath).use { input ->
                            FileOutputStream(tempFile).use { output -> input.copyTo(output) }
                        }
                        if (targetFile.exists()) targetFile.delete()
                        if (!tempFile.renameTo(targetFile)) {
                            tempFile.copyTo(targetFile, overwrite = true)
                            tempFile.delete()
                        }
                        if (targetFile.length() > 50000L) {
                            return@withContext Uri.fromFile(targetFile)
                        }
                    } catch (e: Exception) {
                        Log.w(TAG, "Failed extracting asset $assetPath", e)
                    }
                }
            }

            // 3. Fallback: stream directly from the APK asset (stored uncompressed)
            Uri.parse("asset:///$assetPath")
        }
    }

    /**
     * Cache folder for extracted demonstration videos, keyed to this installation's last update.
     * Installing a build with replaced videos therefore never plays a stale cached copy, and
     * copies left by older builds (including the legacy *_vN.mp4 files) are deleted.
     */
    private fun demoCacheDir(context: Context): File {
        val root = File(context.cacheDir, "demonstrations")
        val installStamp = try {
            context.packageManager.getPackageInfo(context.packageName, 0).lastUpdateTime
        } catch (_: Exception) {
            0L
        }
        val current = File(root, "build_$installStamp")
        if (!current.exists()) {
            root.listFiles()?.forEach { stale -> if (stale != current) stale.deleteRecursively() }
            current.mkdirs()
        }
        return current
    }

    /**
     * Increment engagement analytics in local memory and Google Cloud Firestore.
     */
    fun recordDemoView(demoId: String) {
        val current = demoCatalog[demoId] ?: return
        demoCatalog[demoId] = current.copy(viewCount = current.viewCount + 1)

        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection(DEMO_COLLECTION).document(demoId)
                .set(mapOf("viewCount" to FieldValue.increment(1)), SetOptions.merge())
        } catch (_: Throwable) {
            // Offline fallback
        }
    }

    /**
     * Increment completion count when user watches a demonstration to completion.
     */
    fun recordDemoCompletion(demoId: String) {
        val current = demoCatalog[demoId] ?: return
        demoCatalog[demoId] = current.copy(completionCount = current.completionCount + 1)

        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection(DEMO_COLLECTION).document(demoId)
                .set(mapOf("completionCount" to FieldValue.increment(1)), SetOptions.merge())
        } catch (_: Throwable) {
            // Offline fallback
        }
    }

    /**
     * Admin toggle to enable/disable specific demonstrations.
     */
    fun toggleDemoEnabled(demoId: String, isEnabled: Boolean) {
        val current = demoCatalog[demoId] ?: return
        demoCatalog[demoId] = current.copy(isEnabled = isEnabled)

        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection(DEMO_COLLECTION).document(demoId)
                .set(mapOf("isEnabled" to isEnabled), SetOptions.merge())
        } catch (_: Throwable) {
            // Offline fallback
        }
    }

    /**
     * Admin metadata update.
     */
    fun updateDemoMetadata(demo: DrivingDemoMetadata) {
        demoCatalog[demo.demoId] = demo
        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.collection(DEMO_COLLECTION).document(demo.demoId)
                .set(
                    mapOf(
                        "title" to demo.title,
                        "description" to demo.description,
                        "legalReference" to demo.legalReference,
                        "remoteVideoUrl" to demo.remoteVideoUrl,
                        "isEnabled" to demo.isEnabled
                    ),
                    SetOptions.merge()
                )
        } catch (_: Throwable) {
            // Offline fallback
        }
    }

    /**
     * Synchronize all 20 simulation demonstration metadata mappings to Google Cloud Firestore.
     */
    fun syncMetadataToFirestore() {
        try {
            val firestore = FirebaseFirestore.getInstance()
            for (demo in demoCatalog.values) {
                val data = mapOf(
                    "scenarioId" to demo.scenarioId,
                    "questionId" to demo.questionId,
                    "scenarioTitle" to demo.scenarioTitle,
                    "properManeuverVideoUrl" to demo.properManeuverVideoUrl,
                    "whatWentWrongVideoUrl" to demo.whatWentWrongVideoUrl,
                    "properManeuverAssetPath" to demo.properManeuverAssetPath,
                    "whatWentWrongAssetPath" to demo.whatWentWrongAssetPath,
                    "incorrectAnswerMapping" to demo.incorrectAnswerMapping,
                    "hazardDescription" to demo.hazardDescription,
                    "recommendedAction" to demo.recommendedAction,
                    "safetyPrinciple" to demo.safetyPrinciple,
                    "weatherCondition" to demo.weatherCondition,
                    "roadCondition" to demo.roadCondition,
                    "videoDuration" to demo.videoDurationSec,
                    "videoStatus" to demo.videoStatus,
                    "viewCount" to demo.viewCount,
                    "completionCount" to demo.completionCount,
                    "lastSync" to FieldValue.serverTimestamp()
                )
                firestore.collection(DEMO_COLLECTION).document(demo.demoId)
                    .set(data, SetOptions.merge())
            }
        } catch (_: Throwable) {
            // Offline fallback
        }
    }
}
