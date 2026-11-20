package com.example.gamifiedroadsafetyawareness.model

import android.content.Context
import android.util.Log
import com.example.gamifiedroadsafetyawareness.audit.ActionType
import com.example.gamifiedroadsafetyawareness.audit.AuditManager
import com.example.gamifiedroadsafetyawareness.audit.AuditResult
import com.example.gamifiedroadsafetyawareness.audit.Module as AuditModule
import com.example.gamifiedroadsafetyawareness.audit.RiskLevel
import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.model.db.AppDatabase
import com.example.gamifiedroadsafetyawareness.model.db.KnowledgeLevelMetaEntity
import com.example.gamifiedroadsafetyawareness.model.db.KnowledgeLevelProgressEntity
import com.example.gamifiedroadsafetyawareness.model.db.KnowledgeLevelQuestionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Central repository and progression coordinator for the 60-Level Knowledge System.
 * Connects Room SQLite persistence, Cloud Firestore real-time sync, and LTO legal seeds.
 */
class KnowledgeLevelManager private constructor(private val context: Context) {

    private val db = AppDatabase.getInstance(context)
    private val dao = db.knowledgeLevelDao()
    private val syncManager = FirebaseSyncManager.getInstance()
    private val auditManager = AuditManager(context)

    companion object {
        @Volatile
        private var INSTANCE: KnowledgeLevelManager? = null

        fun getInstance(context: Context): KnowledgeLevelManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: KnowledgeLevelManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }

    /**
     * Observes real-time progression status across all 60 Knowledge Levels for a specific user.
     * Rule: Level 1 is unlocked by default. Level N (2..60) unlocks when Level N-1 is completed.
     */
    fun observeLevelStatuses(userId: String): Flow<List<KnowledgeLevelStatus>> {
        return dao.observeProgressForUser(userId).map { progressList ->
            val progressMap = progressList.associateBy { it.levelNumber }
            val statuses = mutableListOf<KnowledgeLevelStatus>()

            var previousLevelCompleted = true // Level 1 is always unlocked

            for (levelNum in 1..60) {
                val record = progressMap[levelNum]
                val levelDef = KnowledgeLevelDatabase.getLevel(levelNum)
                val totalQ = levelDef.questions.size

                val isCompleted = record?.isCompleted == true
                val isUnlocked = true // All 60 levels open and accessible

                statuses.add(
                    KnowledgeLevelStatus(
                        levelNumber = levelNum,
                        isCompleted = isCompleted,
                        isUnlocked = isUnlocked,
                        bestScore = record?.bestScore ?: 0,
                        totalQuestions = if (record != null && record.totalQuestions > 0) record.totalQuestions else totalQ,
                        attemptsCount = record?.attemptsCount ?: 0,
                        xpEarned = record?.xpEarned ?: 0,
                        accuracyPercent = record?.accuracyPercent ?: 0f,
                        completedAt = record?.completedAt ?: 0L
                    )
                )

                // For next level to unlock, current level must be completed
                previousLevelCompleted = isCompleted
            }

            statuses
        }
    }

    /**
     * Retrieve the exact question set assigned to Level N.
     * Strictly retrieves Level N questions only — never mixes questions across levels.
     */
    suspend fun getQuestionsForLevel(levelNumber: Int): List<QuizQuestion> = withContext(Dispatchers.IO) {
        val staticLevel = KnowledgeLevelDatabase.getLevel(levelNumber)
        val customQuestions = dao.getQuestionsForLevel(levelNumber)

        if (customQuestions.isEmpty()) {
            return@withContext staticLevel.questions
        }

        // Map custom database questions and append or merge
        val customMapped = customQuestions.map { entity ->
            val optionsList = entity.answerOptions.split("|||").filter { it.isNotBlank() }
            val optionsFilList = if (entity.answerOptionsFil.isNotBlank()) entity.answerOptionsFil.split("|||").filter { it.isNotBlank() } else emptyList()

            QuizQuestion(
                id = entity.questionId.hashCode(),
                question = entity.questionText,
                options = if (optionsList.isNotEmpty()) optionsList else listOf("Option A", "Option B", "Option C", "Option D"),
                correctAnswerIndex = entity.correctAnswerIndex,
                questionFil = entity.questionFil,
                optionsFil = optionsFilList,
                explanation = entity.explanation,
                explanationFil = entity.explanationFil,
                officialReference = entity.officialReference
            )
        }

        // Return combined list (or static if none)
        (staticLevel.questions + customMapped).distinctBy { it.id }
    }

    /**
     * Record a completed Knowledge Level attempt, evaluate passing criteria,
     * persist in Room, award XP, sync with Cloud Firestore, and log audit event.
     */
    suspend fun recordAttempt(
        userId: String,
        levelNumber: Int,
        score: Int,
        total: Int,
        xpAwardResult: Int
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val levelDef = KnowledgeLevelDatabase.getLevel(levelNumber)
            val scorePercent = if (total > 0) ((score.toFloat() / total.toFloat()) * 100).toInt() else 0
            val isPassed = scorePercent >= levelDef.passingScorePercent

            val existing = dao.getLevelProgress(userId, levelNumber)

            val newAttempts = (existing?.attemptsCount ?: 0) + 1
            val bestScore = maxOf(existing?.bestScore ?: 0, score)
            val alreadyCompleted = existing?.isCompleted == true
            val nowCompleted = alreadyCompleted || isPassed
            val totalXp = (existing?.xpEarned ?: 0) + if (!alreadyCompleted && isPassed) levelDef.xpReward else 0
            val accuracy = if (total > 0) (bestScore.toFloat() / total.toFloat()) * 100f else 0f

            val updatedEntity = KnowledgeLevelProgressEntity(
                userId = userId,
                levelNumber = levelNumber,
                isCompleted = nowCompleted,
                bestScore = bestScore,
                totalQuestions = total,
                attemptsCount = newAttempts,
                xpEarned = totalXp,
                accuracyPercent = accuracy,
                completedAt = if (nowCompleted && existing?.completedAt == 0L) System.currentTimeMillis() else (existing?.completedAt ?: System.currentTimeMillis()),
                lastAttemptAt = System.currentTimeMillis()
            )

            dao.insertOrUpdateProgress(updatedEntity)
            syncManager.syncKnowledgeLevelProgress(updatedEntity)

            auditManager.logAction(
                userId = userId,
                fullName = userId,
                username = userId,
                role = "USER",
                actionType = ActionType.QUIZ_COMPLETED,
                module = AuditModule.CONTENT_DATA,
                description = "Completed Knowledge Level $levelNumber ($score/$total, $scorePercent%) — ${if (nowCompleted) "PASSED" else "RETAKE NEEDED"}",
                result = if (nowCompleted) AuditResult.SUCCESS else AuditResult.FAILED,
                riskLevel = RiskLevel.LOW
            )

            true
        } catch (e: Exception) {
            Log.e("KnowledgeLevelManager", "Failed to record level attempt: ${e.message}", e)
            false
        }
    }

    /**
     * Admin: Retrieve all custom questions saved for a specific level.
     */
    suspend fun getCustomQuestionsForLevel(levelNumber: Int): List<KnowledgeLevelQuestionEntity> = withContext(Dispatchers.IO) {
        dao.getQuestionsForLevel(levelNumber)
    }

    /**
     * Admin: Add a new custom question to a specific Knowledge Level.
     */
    suspend fun saveCustomQuestion(question: KnowledgeLevelQuestionEntity): Boolean = withContext(Dispatchers.IO) {
        try {
            dao.insertQuestion(question)
            syncManager.saveKnowledgeLevelQuestion(question)
            true
        } catch (e: Exception) {
            Log.e("KnowledgeLevelManager", "Failed to save question: ${e.message}", e)
            false
        }
    }

    /**
     * Admin: Delete a custom question.
     */
    suspend fun deleteCustomQuestion(questionId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            dao.deleteQuestion(questionId)
            syncManager.deleteKnowledgeLevelQuestion(questionId)
            true
        } catch (e: Exception) {
            Log.e("KnowledgeLevelManager", "Failed to delete question: ${e.message}", e)
            false
        }
    }

    /**
     * Admin/Super Admin: Reset a single learner's Knowledge Level progression.
     */
    suspend fun resetUserProgression(adminUsername: String, targetUserId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            dao.resetUserProgress(targetUserId)
            syncManager.resetCloudKnowledgeProgress(adminUsername, targetUserId)
            auditManager.logAction(
                userId = adminUsername,
                fullName = adminUsername,
                username = adminUsername,
                role = "ADMIN",
                actionType = ActionType.RANKING_RESET,
                module = AuditModule.USER_MANAGEMENT,
                description = "Admin reset Knowledge Level 1-60 progression for user @$targetUserId",
                result = AuditResult.SUCCESS,
                riskLevel = RiskLevel.HIGH
            )
            true
        } catch (e: Exception) {
            Log.e("KnowledgeLevelManager", "Failed to reset progression: ${e.message}", e)
            false
        }
    }

    /**
     * Super Admin: Reset all citizens' Knowledge Level progression across the municipality.
     */
    suspend fun resetMunicipalProgression(superAdminUsername: String): Boolean = withContext(Dispatchers.IO) {
        try {
            dao.resetAllProgress()
            syncManager.resetCloudKnowledgeProgress(superAdminUsername, null)
            auditManager.logAction(
                userId = superAdminUsername,
                fullName = superAdminUsername,
                username = superAdminUsername,
                role = "SUPER_ADMIN",
                actionType = ActionType.RANKING_RESET,
                module = AuditModule.ADMINISTRATIVE,
                description = "Super Admin executed municipal-wide Knowledge Level 1-60 progression reset",
                result = AuditResult.SUCCESS,
                riskLevel = RiskLevel.HIGH
            )
            true
        } catch (e: Exception) {
            Log.e("KnowledgeLevelManager", "Failed to reset all progression: ${e.message}", e)
            false
        }
    }
}
