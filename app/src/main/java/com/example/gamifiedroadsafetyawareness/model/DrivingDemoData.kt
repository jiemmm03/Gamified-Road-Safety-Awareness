package com.example.gamifiedroadsafetyawareness.model

/**
 * RoadSafe AI â€” Realistic 3D Driving Demonstration and Interactive Visual Learning System Data Architecture.
 *
 * Grounded in:
 * - R.A. 4136 (Land Transportation and Traffic Code)
 * - DPWH Highway Safety Design Standards & Manuals
 * - LTO Frontline Driver's Manual and Administrative Orders
 *
 * Defines the complete structured representation of a 3D driving demonstration,
 * its multi-stage educational progression, bilingual subtitles, and contextual trigger data.
 */
data class DrivingDemoMetadata(
    val demoId: String,
    val scenarioNumber: Int,
    val title: String,
    val titleFil: String,
    val description: String,
    val descriptionFil: String,
    val hazardCategory: String,
    val hazardCategoryFil: String,
    val legalReference: String,
    val legalReferenceFil: String,
    val videoAssetPath: String,
    val remoteVideoUrl: String? = null,
    val posterAssetPath: String,
    val remotePosterUrl: String? = null,
    val stages: List<DemoStage> = emptyList(),
    val isEnabled: Boolean = true,
    val viewCount: Int = 0,
    val completionCount: Int = 0,
    val associatedTopics: List<String> = emptyList(),
    val associatedQuestionIds: List<Int> = emptyList(),
    // Extended Metadata Mapping (Section 12 of Master Specification)
    val scenarioId: String = "sim_${String.format(java.util.Locale.US, "%02d", scenarioNumber)}",
    val questionId: Int = scenarioNumber,
    val scenarioTitle: String = title,
    val properManeuverVideoUrl: String? = remoteVideoUrl,
    val whatWentWrongVideoUrl: String? = null,
    val properManeuverAssetPath: String = "demonstrations/scenario_${String.format(java.util.Locale.US, "%02d", scenarioNumber)}_proper.mp4",
    val whatWentWrongAssetPath: String = "demonstrations/scenario_${String.format(java.util.Locale.US, "%02d", scenarioNumber)}_wrong.mp4",
    val incorrectAnswerMapping: Map<String, String> = emptyMap(),
    val hazardDescription: String = description,
    val recommendedAction: String = "",
    val safetyPrinciple: String = legalReference,
    val weatherCondition: String = "Clear Daylight",
    val roadCondition: String = "Dry Asphalt",
    val videoDurationSec: Int = 12,
    val videoStatus: String = "VERIFIED_3D_MOTION"
) {
    val durationMs: Long
        get() = stages.lastOrNull()?.endMs ?: 12000L
}

/**
 * Stage in the 3-stage instructional demonstration:
 * - Stage 1: The Road Situation (Hazard recognition & approach)
 * - Stage 2: The Correct Driving Action (Physical 3D vehicle maneuver)
 * - Stage 3: Safety & Legal Explanation (Philippine statutory reference & collision avoidance)
 */
data class DemoStage(
    val stageNumber: Int, // 1, 2, or 3
    val titleEn: String,
    val titleFil: String,
    val captionEn: String,
    val captionFil: String,
    val startMs: Long,
    val endMs: Long
)

/**
 * Context provided when a user answers incorrectly and triggers
 * the "WATCH CORRECT DRIVING DEMONSTRATION" educational flow.
 */
data class DemoTriggerContext(
    val sourceQuizOrScenario: String,
    val questionId: String,
    val questionTitle: String,
    val selectedAnswerText: String,
    val correctAnswerText: String,
    val whyIncorrectExplanation: String,
    val whyCorrectExplanation: String,
    val legalReference: String,
    val isFilipino: Boolean = false,
    val demoMetadata: DrivingDemoMetadata
)
