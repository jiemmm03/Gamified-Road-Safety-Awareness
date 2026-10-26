package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.lto.LtoQuizDatabase
import com.example.gamifiedroadsafetyawareness.model.lto.MasterSignDatabase
import com.example.gamifiedroadsafetyawareness.model.lto.QuizDifficultyLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LtoQuizDatabaseTest {

    @Test
    fun testMasterSignDatabaseIntegrity() {
        // Runs strict validation
        val result = MasterSignDatabase.validateMasterSignDatabase()
        assertTrue("MasterSignDatabase validation should pass", result)

        val easySigns = MasterSignDatabase.getSignsForLevel(QuizDifficultyLevel.EASY)
        val mediumSigns = MasterSignDatabase.getSignsForLevel(QuizDifficultyLevel.MEDIUM)
        val hardSigns = MasterSignDatabase.getSignsForLevel(QuizDifficultyLevel.HARD)

        assertEquals("Easy level must have 12 signs", 12, easySigns.size)
        assertEquals("Medium level must have 10 signs", 10, mediumSigns.size)
        assertEquals("Hard level must have 8 signs", 8, hardSigns.size)
        assertEquals("Total dedicated signs must be 30", 30, MasterSignDatabase.dedicatedQuizSigns.size)

        // Strict 0-overlap verification
        val allImages = MasterSignDatabase.dedicatedQuizSigns.map { it.imageRes }.toSet()
        assertEquals("All 30 signs must have distinct drawable resources", 30, allImages.size)
    }

    @Test
    fun testLtoQuizDatabaseIntegrity() {
        val result = LtoQuizDatabase.runIntegrityVerification()
        assertTrue("LtoQuizDatabase integrity verification should succeed", result)

        assertEquals("Easy questions count", 20, LtoQuizDatabase.easyQuestions.size)
        assertEquals("Medium questions count", 20, LtoQuizDatabase.mediumQuestions.size)
        assertEquals("Hard questions count", 20, LtoQuizDatabase.hardQuestions.size)

        val all = LtoQuizDatabase.easyQuestions + LtoQuizDatabase.mediumQuestions + LtoQuizDatabase.hardQuestions
        assertEquals("Total questions count must be 60", 60, all.size)

        // Verify ID continuity 1..60
        val ids = all.map { it.id }.sorted()
        assertEquals("IDs must cover 1..60 exactly", (1..60).toList(), ids)

        // Verify dedicated signage questions count: 12 + 10 + 8 = 30
        val signageQuestions = all.filter { it.imageRes != null }
        assertEquals("Dedicated signage questions must be exactly 30", 30, signageQuestions.size)

        // Verify that all 30 signage images are completely unique (no repeating signs)
        val signageImages = signageQuestions.map { it.imageRes }.toSet()
        assertEquals("Every signage question must display a unique sign with zero repeats", 30, signageImages.size)

        // Verify all 4 choices per question & non-blank explanations
        all.forEach { q ->
            assertEquals("Question #${q.id} must have 4 options", 4, q.options.size)
            assertTrue("Question #${q.id} correct answer index valid", q.correctAnswerIndex in 0..3)
            assertTrue("Question #${q.id} has explanation", q.explanation.isNotBlank())
            assertNotNull("Question #${q.id} has official reference", q.officialReference)
        }
    }
}
