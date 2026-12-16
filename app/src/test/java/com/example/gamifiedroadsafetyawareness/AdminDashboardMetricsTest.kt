package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.AdminDashboardMetricCalculator
import com.example.gamifiedroadsafetyawareness.model.UserAccount
import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AdminDashboardMetricsTest {
    private fun account(username: String, role: String = "USER") = UserAccount(
        username,
        "",
        role,
        username,
        emptySet(),
        isActive = username != "inactive"
    )

    private fun progress(username: String, completed: String, updatedAt: Long) =
        UserProgressEntity(username, completedModuleIds = completed, updatedAt = updatedAt)

    private fun attempt(username: String, passed: Boolean, completedAt: Long, score: Int = if (passed) 80 else 40, attemptNumber: Int = 1, totalQuestions: Int = 20) =
        QuizAttemptEntity(
            userId = username,
            quizId = "quiz_easy",
            moduleId = "mod_easy_quiz",
            quizTitle = "Easy Quiz",
            difficulty = "EASY",
            attemptNumber = attemptNumber,
            totalQuestions = totalQuestions,
            correctCount = if (passed) 16 else 8,
            incorrectCount = if (passed) 4 else 12,
            unansweredCount = 0,
            scorePercent = score,
            passed = passed,
            xpEarned = 0,
            bestComboStreak = 0,
            leveledUp = false,
            levelAfter = 1,
            timeSpentSeconds = 60,
            timeChallengeCompleted = false,
            startedAt = completedAt - 60_000,
            completedAt = completedAt
        )

    @Test
    fun emptyDataReturnsNoDataPercentages() {
        val metrics = AdminDashboardMetricCalculator.calculate(
            emptyList(), emptyList(), emptyList(), setOf("mod_easy_quiz"), 10_000L
        )
        assertEquals(0, metrics.totalRegisteredLearners)
        assertEquals(0, metrics.eligibleModuleAssignments)
        assertNull(metrics.moduleCompletionPercent)
        assertEquals(0, metrics.validGradedAttempts)
        assertNull(metrics.quizPassRatePercent)
    }

    @Test
    fun canonicalUsersAndAssignedModulesAreNotDoubleCounted() {
        val now = 10_000L
        val metrics = AdminDashboardMetricCalculator.calculate(
            accounts = listOf(account(" learner "), account("LEARNER"), account("inactive"), account("admin", "ADMIN")),
            progress = listOf(
                progress(" learner ", "mod_easy_quiz,mod_medium_quiz", now - 100),
                progress("LEARNER", "mod_easy_quiz", now - 100)
            ),
            attempts = listOf(
                attempt("LEARner", true, now - 100),
                attempt("learner", false, now - 100),
                attempt("inactive", true, now - 100),
                attempt("admin", true, now - 100)
            ),
            eligibleModuleIds = setOf("mod_easy_quiz", "mod_medium_quiz"),
            nowMillis = now,
            activeWindowMillis = 1_000L
        )
        assertEquals(2, metrics.totalRegisteredLearners)
        assertEquals(1, metrics.activeLearners7d)
        assertEquals(4, metrics.eligibleModuleAssignments)
        assertEquals(2, metrics.completedModuleAssignments)
        assertEquals(50, metrics.moduleCompletionPercent)
        assertEquals(3, metrics.validGradedAttempts)
        assertEquals(2, metrics.passedAttempts)
        assertEquals(66, metrics.quizPassRatePercent)
    }

    @Test
    fun invalidAttemptsAndNoDenominatorAreHandled() {
        val now = 100_000L
        val metrics = AdminDashboardMetricCalculator.calculate(
            accounts = listOf(account("alice")),
            progress = listOf(progress("alice", "mod_easy_quiz", now - 500)),
            attempts = listOf(
                attempt("alice", true, now - 500),
                attempt("alice", true, 0),
                attempt("alice", true, now - 500, score = 101),
                attempt("alice", true, now - 500, attemptNumber = 0),
                attempt("alice", true, now - 500, totalQuestions = 0)
            ),
            eligibleModuleIds = setOf("mod_easy_quiz"),
            nowMillis = now
        )
        assertEquals(1, metrics.eligibleModuleAssignments)
        assertEquals(1, metrics.completedModuleAssignments)
        assertEquals(100, metrics.moduleCompletionPercent)
        assertEquals(1, metrics.validGradedAttempts)
        assertEquals(100, metrics.quizPassRatePercent)
    }
}
