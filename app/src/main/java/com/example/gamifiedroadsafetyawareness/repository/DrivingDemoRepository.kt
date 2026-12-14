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

    // In-memory catalog initialized from authoritative SimulationAssetRegistry
    private val demoCatalog = ConcurrentHashMap<String, DrivingDemoMetadata>()
    private val scenarioIndexMap = ConcurrentHashMap<Int, String>()

    init {
        initializeCatalog()
    }

    private fun initializeCatalog() {
        for (i in 1..20) {
            val meta = SimulationAssetRegistry.getMetadata(i)
            val demoId = "demo_${String.format(Locale.US, "%02d", i)}"

            val stages = listOf(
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
            val sc = com.example.gamifiedroadsafetyawareness.model.ChatScenarios.all.getOrNull(i - 1)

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
                videoAssetPath = "demonstrations/scenario_${String.format(Locale.US, "%02d", i)}.mp4",
                remoteVideoUrl = null,
                posterAssetPath = "scenarios/scenario_${String.format(Locale.US, "%02d", i)}.jpg",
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
                properManeuverAssetPath = "demonstrations/scenario_${String.format(Locale.US, "%02d", i)}_proper.mp4",
                whatWentWrongAssetPath = "demonstrations/scenario_${String.format(Locale.US, "%02d", i)}_wrong.mp4",
                incorrectAnswerMapping = sc?.options?.filter { !it.isCorrect }?.associate { it.label to it.riskLevel } ?: emptyMap(),
                hazardDescription = sc?.hazardIdentified ?: meta.hazardIdentified,
                recommendedAction = sc?.recommendedAction ?: meta.safeActionSummary,
                safetyPrinciple = sc?.safetyPrinciple ?: meta.legalReference,
                weatherCondition = sc?.weather ?: "Clear Daylight",
                roadCondition = sc?.roadGripReduction ?: "0% Grip Loss",
                videoDurationSec = 15,
                videoStatus = "VERIFIED_FPV_PHOTOREAL_V8"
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
    fun getDemoByScenarioNumber(scenarioNumber: Int): DrivingDemoMetadata {
        val demoId = scenarioIndexMap[scenarioNumber] ?: "demo_01"
        return demoCatalog[demoId] ?: demoCatalog["demo_01"]!!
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

        return getDemoByScenarioNumber(matchedScenario)
    }

    /**
     * Resolves the playable video URI for ExoPlayer.
     * Extracts asset MP4 to app cache if not already cached, providing a direct File URI.
     * Supports both "The Proper Maneuver" and "What Went Wrong" separate video demonstrations.
     */
    suspend fun resolvePlayableVideoUri(
        context: Context,
        demo: DrivingDemoMetadata,
        isProperManeuver: Boolean = true
    ): Uri {
        return withContext(Dispatchers.IO) {
            // 1. If remote video URL is configured and network is preferred, return remote URI
            if (!demo.remoteVideoUrl.isNullOrBlank()) {
                return@withContext Uri.parse(demo.remoteVideoUrl)
            }

            val suffix = if (isProperManeuver) "proper" else "wrong"
            val cacheDir = File(context.cacheDir, "demonstrations")
            if (!cacheDir.exists()) cacheDir.mkdirs()

            // Version 8 guarantees that all previous cached videos are invalidated and superseded by First-Person Photoreal v8
            val targetFile = File(cacheDir, "scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_${suffix}_v8.mp4")
            if (targetFile.exists() && targetFile.length() > 50000L) {
                return@withContext Uri.fromFile(targetFile)
            }

            // Cleanup obsolete legacy versions to prevent storage bloat
            try {
                listOf("_v1.mp4", "_v2.mp4", "_v3.mp4", "_v4.mp4", "_v5.mp4", "_v6.mp4", "_v7.mp4").forEach { oldVer ->
                    val oldFile = File(cacheDir, "scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_${suffix}$oldVer")
                    if (oldFile.exists()) oldFile.delete()
                }
            } catch (_: Exception) {}

            // 2. Try extract candidate from assets
            val candidatePaths = listOf(
                "demonstrations/scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_${suffix}.mp4",
                "demonstrations/scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}.mp4",
                demo.videoAssetPath
            )

            for (path in candidatePaths) {
                try {
                    context.assets.open(path).use { input ->
                        val tempFile = File(cacheDir, "scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_${suffix}_v8.tmp")
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output)
                        }
                        if (targetFile.exists()) {
                            targetFile.delete()
                        }
                        if (tempFile.renameTo(targetFile)) {
                            return@withContext Uri.fromFile(targetFile)
                        } else if (tempFile.exists() && tempFile.length() > 50000L) {
                            tempFile.copyTo(targetFile, overwrite = true)
                            tempFile.delete()
                            if (targetFile.exists() && targetFile.length() > 50000L) {
                                return@withContext Uri.fromFile(targetFile)
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed extracting candidate asset $path", e)
                }
            }

            // 3. Fallback to direct asset Uri with proper suffix first
            val directAssetPath = "demonstrations/scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}_${suffix}.mp4"
            try {
                context.assets.open(directAssetPath).close()
                Uri.parse("asset:///$directAssetPath")
            } catch (_: Exception) {
                Uri.parse("asset:///demonstrations/scenario_${String.format(Locale.US, "%02d", demo.scenarioNumber)}.mp4")
            }
        }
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
