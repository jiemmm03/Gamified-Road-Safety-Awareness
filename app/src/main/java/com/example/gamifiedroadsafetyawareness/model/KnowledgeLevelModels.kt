package com.example.gamifiedroadsafetyawareness.model

/**
 * Data structures for the 60-Level Knowledge Level Progressive Mastery System.
 * Organised into 6 progressive learning stages grounded in Philippine traffic laws:
 * - Levels 1–10: Basic Road Safety Knowledge
 * - Levels 11–20: Philippine Road Signs and Traffic Signals
 * - Levels 21–30: Traffic Laws and Road Regulations
 * - Levels 31–40: Applied Driving Knowledge and Defensive Driving
 * - Levels 41–50: Hazard Recognition and Risk Assessment
 * - Levels 51–60: Advanced Critical Thinking and Driving Decision-Making
 */

enum class KnowledgeStage(
    val stageNumber: Int,
    val title: String,
    val titleFil: String,
    val levelRange: IntRange,
    val description: String,
    val descriptionFil: String,
    val iconName: String
) {
    BASIC_ROAD_SAFETY(
        stageNumber = 1,
        title = "Basic Road Safety Knowledge",
        titleFil = "Batayang Kaalaman sa Kaligtasan sa Daan",
        levelRange = 1..10,
        description = "Core rules, seat belts, pedestrian protocols, school zones, and vehicle inspection.",
        descriptionFil = "Pangunahing patakaran, seat belt, pedestrian, school zone, at pagsusuri ng sasakyan.",
        iconName = "Shield"
    ),
    ROAD_SIGNS_SIGNALS(
        stageNumber = 2,
        title = "Philippine Road Signs & Signals",
        titleFil = "Mga Senyas at Ilaw Trapiko sa Pilipinas",
        levelRange = 11..20,
        description = "DPWH regulatory, warning, guide signs, pavement markings, and light signal hierarchies.",
        descriptionFil = "Mga regulatory, warning, guide sign ng DPWH, marka sa kalsada, at ilaw trapiko.",
        iconName = "Traffic"
    ),
    TRAFFIC_LAWS_REGULATIONS(
        stageNumber = 3,
        title = "Traffic Laws & Road Regulations",
        titleFil = "Mga Batas Trapiko at Regulasyon",
        levelRange = 21..30,
        description = "R.A. 4136, Anti-Drunk Driving (R.A. 10586), Distracted Driving (R.A. 10913), and helmets.",
        descriptionFil = "R.A. 4136, R.A. 10586 (Anti-Drunk Driving), R.A. 10913 (Distracted Driving), at helmet.",
        iconName = "Gavel"
    ),
    APPLIED_DEFENSIVE_DRIVING(
        stageNumber = 4,
        title = "Applied Driving & Defensive Tactics",
        titleFil = "Praktikal na Pagmamaneho at Defensive Driving",
        levelRange = 31..40,
        description = "SIPDE defensive framework, wet weather, hydroplaning, night driving, and truck blind spots.",
        descriptionFil = "SIPDE framework, basang kalsada, night driving, at blind spots ng malalaking truck.",
        iconName = "DirectionsCar"
    ),
    HAZARD_RISK_ASSESSMENT(
        stageNumber = 5,
        title = "Hazard Recognition & Risk Assessment",
        titleFil = "Pagtukoy sa Panganib at Pagsusuri ng Peligro",
        levelRange = 41..50,
        description = "Rural hazards, tire blowouts, brake failures, sudden stops, and collision avoidance.",
        descriptionFil = "Panganib sa probinsya, putok ng gulong, pagpalya ng preno, at pag-iwas sa banggaan.",
        iconName = "Warning"
    ),
    CRITICAL_DECISION_MAKING(
        stageNumber = 6,
        title = "Critical Decision-Making & Mastery",
        titleFil = "Mapanuring Pagpapasiya at Dalubhasang Pagmamaneho",
        levelRange = 51..60,
        description = "Multi-vehicle crashes, flash floods, post-accident legal duties, and master synthesis.",
        descriptionFil = "Aksidente ng maraming sasakyan, baha, legal na obligasyon sa aksidente, at master synthesis.",
        iconName = "EmojiEvents"
    );

    companion object {
        fun fromLevel(level: Int): KnowledgeStage {
            return entries.firstOrNull { level in it.levelRange } ?: BASIC_ROAD_SAFETY
        }
    }
}

/**
 * Metadata and question payload for an individual Knowledge Level (1 to 60).
 */
data class KnowledgeLevel(
    val levelNumber: Int,
    val stage: KnowledgeStage,
    val title: String,
    val titleFil: String,
    val learningObjective: String,
    val learningObjectiveFil: String,
    val complexity: String = "Foundational", // Foundational, Intermediate, Advanced, Expert
    val xpReward: Int = 100,
    val passingScorePercent: Int = 75,
    val questions: List<QuizQuestion> = emptyList(),
    val isPublished: Boolean = true
)

/**
 * Aggregated status of a learner across a specific Knowledge Level.
 */
data class KnowledgeLevelStatus(
    val levelNumber: Int,
    val isCompleted: Boolean = false,
    val isUnlocked: Boolean = false,
    val bestScore: Int = 0,
    val totalQuestions: Int = 0,
    val attemptsCount: Int = 0,
    val xpEarned: Int = 0,
    val accuracyPercent: Float = 0f,
    val completedAt: Long = 0L
)
