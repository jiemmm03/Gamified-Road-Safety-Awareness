package com.example.gamifiedroadsafetyawareness.model.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface XpHistoryDao {
    @Insert
    suspend fun insert(entity: XpHistoryEntity): Long

    @Query("SELECT * FROM xp_history WHERE user_id = :userId ORDER BY created_at DESC LIMIT :limit")
    suspend fun getRecentForUser(userId: String, limit: Int): List<XpHistoryEntity>
}
