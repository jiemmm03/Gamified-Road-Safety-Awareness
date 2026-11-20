package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.KnowledgeLevelDatabase
import com.example.gamifiedroadsafetyawareness.model.KnowledgeStage
import org.junit.Assert.*
import org.junit.Test

/**
 * Exhaustive unit tests for the 60-Level Knowledge Level Progressive Mastery System.
 * Validates:
 * 1. All 60 levels are registered and accessible.
 * 2. All 6 stages correctly map to their designated level ranges.
 * 3. Every level contains unique questions with complete bilingual translations and legal citations.
 * 4. Zero duplicate question IDs across the entire curriculum.
 * 5. Level question retrieval strictly retrieves only the questions for that level.
 */
class KnowledgeLevelSystemTest {

    @Test
    fun testAll60LevelsExistAndAreValid() {
        val allLevels = KnowledgeLevelDatabase.getAllLevels()
        assertEquals("Must contain exactly 60 Knowledge Levels", 60, allLevels.size)

        for (lvlNum in 1..60) {
            val level = KnowledgeLevelDatabase.getLevel(lvlNum)
            assertNotNull("Level $lvlNum must not be null", level)
            assertEquals("Level number must match requested index", lvlNum, level.levelNumber)
            assertTrue("Level $lvlNum title must not be blank", level.title.isNotBlank())
            assertTrue("Level $lvlNum titleFil must not be blank", level.titleFil.isNotBlank())
            assertTrue("Level $lvlNum objective must not be blank", level.learningObjective.isNotBlank())
            assertTrue("Level $lvlNum objectiveFil must not be blank", level.learningObjectiveFil.isNotBlank())
            assertTrue("Level $lvlNum XP reward must be positive", level.xpReward > 0)
            assertTrue("Level $lvlNum passing score must be between 50 and 100", level.passingScorePercent in 50..100)
            assertTrue("Level $lvlNum must contain at least 3 questions", level.questions.size >= 3)
        }
    }

    @Test
    fun testStageRangesAndProgressionMapping() {
        assertEquals("Stage 1 must cover 1..10", 1..10, KnowledgeStage.BASIC_ROAD_SAFETY.levelRange)
        assertEquals("Stage 2 must cover 11..20", 11..20, KnowledgeStage.ROAD_SIGNS_SIGNALS.levelRange)
        assertEquals("Stage 3 must cover 21..30", 21..30, KnowledgeStage.TRAFFIC_LAWS_REGULATIONS.levelRange)
        assertEquals("Stage 4 must cover 31..40", 31..40, KnowledgeStage.APPLIED_DEFENSIVE_DRIVING.levelRange)
        assertEquals("Stage 5 must cover 41..50", 41..50, KnowledgeStage.HAZARD_RISK_ASSESSMENT.levelRange)
        assertEquals("Stage 6 must cover 51..60", 51..60, KnowledgeStage.CRITICAL_DECISION_MAKING.levelRange)

        for (lvl in 1..60) {
            val stage = KnowledgeStage.fromLevel(lvl)
            val levelDef = KnowledgeLevelDatabase.getLevel(lvl)
            assertEquals("Level $lvl must match its defined KnowledgeStage", stage, levelDef.stage)
        }
    }

    @Test
    fun testZeroDuplicateQuestionIdsAcrossAll60Levels() {
        val seenIds = mutableSetOf<Int>()
        var totalQuestionsCount = 0

        for (lvlNum in 1..60) {
            val level = KnowledgeLevelDatabase.getLevel(lvlNum)
            for (q in level.questions) {
                totalQuestionsCount++
                assertFalse(
                    "Duplicate question ID ${q.id} found in Level $lvlNum (already registered)",
                    seenIds.contains(q.id)
                )
                seenIds.add(q.id)
            }
        }

        assertTrue("Total questions across all 60 levels must be at least 180", totalQuestionsCount >= 180)
        assertEquals("Seen IDs count must equal total questions count", totalQuestionsCount, seenIds.size)
    }

    @Test
    fun testQuestionCompletenessBilingualAndLegalCitations() {
        for (lvlNum in 1..60) {
            val level = KnowledgeLevelDatabase.getLevel(lvlNum)
            for (q in level.questions) {
                assertTrue("Question ${q.id} in Level $lvlNum has blank question text", q.question.isNotBlank())
                assertTrue("Question ${q.id} in Level $lvlNum has blank Filipino text", q.questionFil.isNotBlank())
                assertEquals("Question ${q.id} in Level $lvlNum must have 4 options", 4, q.options.size)
                assertEquals("Question ${q.id} in Level $lvlNum must have 4 Filipino options", 4, q.optionsFil.size)
                assertTrue("Question ${q.id} in Level $lvlNum correct index out of bounds", q.correctAnswerIndex in 0..3)
                assertTrue("Question ${q.id} in Level $lvlNum has blank explanation", q.explanation.isNotBlank())
                assertTrue("Question ${q.id} in Level $lvlNum has blank Filipino explanation", q.explanationFil.isNotBlank())
                assertTrue(
                    "Question ${q.id} in Level $lvlNum must have official legal reference",
                    q.officialReference.isNotBlank()
                )
            }
        }
    }

    @Test
    fun testLevelQuestionRetrievalStrictIsolation() {
        for (lvlNum in 1..60) {
            val level = KnowledgeLevelDatabase.getLevel(lvlNum)
            for (q in level.questions) {
                // Ensure IDs match expected level numbering prefix
                val expectedPrefix = lvlNum * 100
                assertTrue(
                    "Question ID ${q.id} in Level $lvlNum should follow level prefix numbering $expectedPrefix..${expectedPrefix + 99}",
                    q.id in expectedPrefix..(expectedPrefix + 99)
                )
            }
        }
    }
}
