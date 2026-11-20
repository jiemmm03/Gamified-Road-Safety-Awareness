package com.example.gamifiedroadsafetyawareness.model.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores learner's progress per Knowledge Level (1 to 60).
 */
@Entity(
    tableName = "knowledge_level_progress",
    primaryKeys = ["user_id", "level_number"],
    indices = [
        Index("user_id"),
        Index("level_number"),
        Index(value = ["user_id", "level_number"])
    ]
)
data class KnowledgeLevelProgressEntity(
    @ColumnInfo(name = "user_id")
    val userId: String,

    @ColumnInfo(name = "level_number")
    val levelNumber: Int,

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "best_score")
    val bestScore: Int = 0,

    @ColumnInfo(name = "total_questions")
    val totalQuestions: Int = 0,

    @ColumnInfo(name = "attempts_count")
    val attemptsCount: Int = 0,

    @ColumnInfo(name = "xp_earned")
    val xpEarned: Int = 0,

    @ColumnInfo(name = "accuracy_percent")
    val accuracyPercent: Float = 0f,

    @ColumnInfo(name = "completed_at")
    val completedAt: Long = 0L,

    @ColumnInfo(name = "last_attempt_at")
    val lastAttemptAt: Long = 0L
)

/**
 * Stores custom administrator-created or updated questions for Knowledge Levels.
 */
@Entity(
    tableName = "knowledge_level_questions",
    indices = [
        Index("level_number")
    ]
)
data class KnowledgeLevelQuestionEntity(
    @PrimaryKey
    @ColumnInfo(name = "question_id")
    val questionId: String,

    @ColumnInfo(name = "level_number")
    val levelNumber: Int,

    @ColumnInfo(name = "question_text")
    val questionText: String,

    @ColumnInfo(name = "question_fil")
    val questionFil: String = "",

    @ColumnInfo(name = "answer_options")
    val answerOptions: String, // Delimited or JSON string

    @ColumnInfo(name = "answer_options_fil")
    val answerOptionsFil: String = "",

    @ColumnInfo(name = "correct_answer")
    val correctAnswer: String,

    @ColumnInfo(name = "correct_answer_index")
    val correctAnswerIndex: Int = 0,

    @ColumnInfo(name = "explanation")
    val explanation: String = "",

    @ColumnInfo(name = "explanation_fil")
    val explanationFil: String = "",

    @ColumnInfo(name = "question_image")
    val questionImage: String = "",

    @ColumnInfo(name = "category")
    val category: String = "Road Safety",

    @ColumnInfo(name = "official_reference")
    val officialReference: String = "LTO / DPWH / RA 4136",

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Stores administrative configuration overrides for individual Knowledge Levels (XP rewards, publishing status).
 */
@Entity(
    tableName = "knowledge_level_meta"
)
data class KnowledgeLevelMetaEntity(
    @PrimaryKey
    @ColumnInfo(name = "level_number")
    val levelNumber: Int,

    @ColumnInfo(name = "stage_number")
    val stageNumber: Int,

    @ColumnInfo(name = "stage_title")
    val stageTitle: String,

    @ColumnInfo(name = "level_title")
    val levelTitle: String,

    @ColumnInfo(name = "level_title_fil")
    val levelTitleFil: String = "",

    @ColumnInfo(name = "learning_objective")
    val learningObjective: String,

    @ColumnInfo(name = "learning_objective_fil")
    val learningObjectiveFil: String = "",

    @ColumnInfo(name = "complexity")
    val complexity: String = "Foundational",

    @ColumnInfo(name = "xp_reward")
    val xpReward: Int = 100,

    @ColumnInfo(name = "passing_score_percent")
    val passingScorePercent: Int = 75,

    @ColumnInfo(name = "is_published")
    val isPublished: Boolean = true,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = System.currentTimeMillis()
)
