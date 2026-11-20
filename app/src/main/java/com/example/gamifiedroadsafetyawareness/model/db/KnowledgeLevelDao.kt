package com.example.gamifiedroadsafetyawareness.model.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface KnowledgeLevelDao {

    // ── Learner Progress ────────────────────────────────────────────────────────
    @Query("SELECT * FROM knowledge_level_progress WHERE user_id = :userId ORDER BY level_number ASC")
    fun observeProgressForUser(userId: String): Flow<List<KnowledgeLevelProgressEntity>>

    @Query("SELECT * FROM knowledge_level_progress WHERE user_id = :userId ORDER BY level_number ASC")
    suspend fun getProgressForUser(userId: String): List<KnowledgeLevelProgressEntity>

    @Query("SELECT * FROM knowledge_level_progress WHERE user_id = :userId AND level_number = :levelNumber LIMIT 1")
    suspend fun getLevelProgress(userId: String, levelNumber: Int): KnowledgeLevelProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: KnowledgeLevelProgressEntity)

    @Query("DELETE FROM knowledge_level_progress WHERE user_id = :userId")
    suspend fun resetUserProgress(userId: String)

    @Query("DELETE FROM knowledge_level_progress")
    suspend fun resetAllProgress()

    @Query("SELECT COUNT(*) FROM knowledge_level_progress WHERE user_id = :userId AND is_completed = 1")
    suspend fun getCompletedLevelsCount(userId: String): Int

    // ── Custom / Override Questions ─────────────────────────────────────────────
    @Query("SELECT * FROM knowledge_level_questions WHERE level_number = :levelNumber ORDER BY created_at ASC")
    suspend fun getQuestionsForLevel(levelNumber: Int): List<KnowledgeLevelQuestionEntity>

    @Query("SELECT * FROM knowledge_level_questions ORDER BY level_number ASC, created_at ASC")
    fun observeAllQuestions(): Flow<List<KnowledgeLevelQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: KnowledgeLevelQuestionEntity)

    @Query("DELETE FROM knowledge_level_questions WHERE question_id = :questionId")
    suspend fun deleteQuestion(questionId: String)

    // ── Level Metadata Overrides ────────────────────────────────────────────────
    @Query("SELECT * FROM knowledge_level_meta WHERE level_number = :levelNumber LIMIT 1")
    suspend fun getMeta(levelNumber: Int): KnowledgeLevelMetaEntity?

    @Query("SELECT * FROM knowledge_level_meta ORDER BY level_number ASC")
    fun observeAllMeta(): Flow<List<KnowledgeLevelMetaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateMeta(meta: KnowledgeLevelMetaEntity)
}
