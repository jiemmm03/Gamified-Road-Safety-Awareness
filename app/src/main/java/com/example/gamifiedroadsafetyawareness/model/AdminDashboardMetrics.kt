package com.example.gamifiedroadsafetyawareness.model

import com.example.gamifiedroadsafetyawareness.model.db.QuizAttemptEntity
import com.example.gamifiedroadsafetyawareness.model.db.UserProgressEntity

data class AdminDashboardMetrics(
    val totalRegisteredLearners: Int,
    val activeLearners7d: Int,
    val eligibleModuleAssignments: Int,
    val completedModuleAssignments: Int,
    val moduleCompletionPercent: Int?,
    val validGradedAttempts: Int,
    val passedAttempts: Int,
    val quizPassRatePercent: Int?
)

object AdminDashboardMetricCalculator {
    fun calculate(
        accounts: List<UserAccount>,
        progress: List<UserProgressEntity>,
        attempts: List<QuizAttemptEntity>,
        eligibleModuleIds: Set<String>,
        nowMillis: Long = System.currentTimeMillis(),
        activeWindowMillis: Long = 7L * 24 * 60 * 60 * 1000
    ): AdminDashboardMetrics {
        val learnerAccounts = accounts
            .filter { it.role.trim().equals("USER", ignoreCase = true) }
            .map { it.copy(username = it.username.trim().lowercase()) }
            .distinctBy { it.username }
        val learnerUsernames = learnerAccounts.map { it.username }.toSet()
        val activeAccountUsernames = learnerAccounts
            .filter { it.isActive }
            .map { it.username }
            .toSet()
        val cutoff = nowMillis - activeWindowMillis

        val canonicalProgress = progress
            .filter { it.userId.trim().lowercase() in activeAccountUsernames }
            .distinctBy { it.userId.trim().lowercase() }
        val activeProgress = canonicalProgress
            .filter { it.updatedAt >= cutoff }
            .map { it.userId.trim().lowercase() }
        val activeAttempts = attempts
            .filter { it.completedAt >= cutoff }
            .filter { it.userId.trim().lowercase() in activeAccountUsernames }
            .map { it.userId.trim().lowercase() }
        val activeLearners7d = (activeProgress + activeAttempts).distinct().size

        val moduleIds = eligibleModuleIds.map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        val eligibleAssignments = learnerUsernames.size * moduleIds.size
        val completedAssignments = canonicalProgress.sumOf { progressEntity ->
            val completed = progressEntity.completedModuleIds
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            completed.intersect(moduleIds).size
        }

        val validAttempts = attempts.filter { attempt ->
            attempt.userId.trim().lowercase() in learnerUsernames &&
                attempt.completedAt > 0L &&
                attempt.totalQuestions > 0 &&
                attempt.scorePercent in 0..100 &&
                attempt.attemptNumber > 0
        }
        val passedAttempts = validAttempts.count { it.passed }

        return AdminDashboardMetrics(
            totalRegisteredLearners = learnerAccounts.size,
            activeLearners7d = activeLearners7d,
            eligibleModuleAssignments = eligibleAssignments,
            completedModuleAssignments = completedAssignments,
            moduleCompletionPercent = if (eligibleAssignments > 0) {
                (completedAssignments * 100 / eligibleAssignments).coerceIn(0, 100)
            } else null,
            validGradedAttempts = validAttempts.size,
            passedAttempts = passedAttempts,
            quizPassRatePercent = if (validAttempts.isNotEmpty()) {
                (passedAttempts * 100 / validAttempts.size).coerceIn(0, 100)
            } else null
        )
    }
}
