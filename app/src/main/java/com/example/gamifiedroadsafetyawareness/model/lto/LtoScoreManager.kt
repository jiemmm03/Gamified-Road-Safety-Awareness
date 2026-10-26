package com.example.gamifiedroadsafetyawareness.model.lto

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LtoQuizRecord(
    val id: String,
    val difficulty: QuizDifficultyLevel,
    val score: Int,
    val totalQuestions: Int = 20,
    val percentage: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val timestamp: Long,
    val formattedDate: String
)

/**
 * Local offline manager for LTO Philippines Driving Quiz scores and history.
 * Uses persistent Android SharedPreferences. No internet connection or account required.
 */
class LtoScoreManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("lto_driving_quiz_scores", Context.MODE_PRIVATE)

    fun saveQuizAttempt(
        difficulty: QuizDifficultyLevel,
        score: Int,
        totalQuestions: Int = 20,
        correctCount: Int,
        incorrectCount: Int
    ): LtoQuizRecord {
        val percentage = ((score.toDouble() / totalQuestions.toDouble()) * 100).toInt()
        val timestamp = System.currentTimeMillis()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        val formattedDate = dateFormat.format(Date(timestamp))
        val recordId = "attempt_${difficulty.name}_$timestamp"

        val record = LtoQuizRecord(
            id = recordId,
            difficulty = difficulty,
            score = score,
            totalQuestions = totalQuestions,
            percentage = percentage,
            correctCount = correctCount,
            incorrectCount = incorrectCount,
            timestamp = timestamp,
            formattedDate = formattedDate
        )

        // 1. Update High Score for this level
        val currentBest = getHighScore(difficulty)
        if (score > currentBest) {
            prefs.edit().putInt("best_score_${difficulty.name}", score).apply()
        }

        // 2. Append to history array
        val historyJson = prefs.getString("attempt_history", "[]") ?: "[]"
        val jsonArray = try {
            JSONArray(historyJson)
        } catch (_: Exception) {
            JSONArray()
        }

        val recordObj = JSONObject().apply {
            put("id", record.id)
            put("difficulty", record.difficulty.name)
            put("score", record.score)
            put("totalQuestions", record.totalQuestions)
            put("percentage", record.percentage)
            put("correctCount", record.correctCount)
            put("incorrectCount", record.incorrectCount)
            put("timestamp", record.timestamp)
            put("formattedDate", record.formattedDate)
        }

        // Keep last 50 attempts
        val newArray = JSONArray()
        newArray.put(recordObj)
        for (i in 0 until minOf(jsonArray.length(), 49)) {
            newArray.put(jsonArray.getJSONObject(i))
        }

        prefs.edit().putString("attempt_history", newArray.toString()).apply()
        return record
    }

    fun getHighScore(difficulty: QuizDifficultyLevel): Int {
        return prefs.getInt("best_score_${difficulty.name}", 0)
    }

    fun getAttemptHistory(): List<LtoQuizRecord> {
        val historyJson = prefs.getString("attempt_history", "[]") ?: "[]"
        val list = mutableListOf<LtoQuizRecord>()
        try {
            val jsonArray = JSONArray(historyJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val diffStr = obj.optString("difficulty", "EASY")
                val diff = try {
                    QuizDifficultyLevel.valueOf(diffStr)
                } catch (_: Exception) {
                    QuizDifficultyLevel.EASY
                }
                list.add(
                    LtoQuizRecord(
                        id = obj.optString("id", ""),
                        difficulty = diff,
                        score = obj.optInt("score", 0),
                        totalQuestions = obj.optInt("totalQuestions", 20),
                        percentage = obj.optInt("percentage", 0),
                        correctCount = obj.optInt("correctCount", 0),
                        incorrectCount = obj.optInt("incorrectCount", 0),
                        timestamp = obj.optLong("timestamp", 0L),
                        formattedDate = obj.optString("formattedDate", "")
                    )
                )
            }
        } catch (_: Exception) {
        }
        return list
    }
}
