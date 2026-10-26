package com.example.gamifiedroadsafetyawareness.model

import com.example.gamifiedroadsafetyawareness.model.lto.LtoQuizDatabase

/**
 * Road Signage Quiz – RoadSafe AI / LTO Philippines Driving Quiz
 *
 * 60 questions grounded in:
 *   R.A. 4136 (Land Transportation and Traffic Code)
 *   LTO Frontline Driver's Manual Vol. 1 2nd Ed. (2023)
 *   DPWH Road-Sign and Pavement-Marking Standards
 *
 * Each difficulty pool contains exactly 20 questions with distinct IDs:
 *   Easy Quiz: IDs 1..20 (12 Unique Signage + 8 Basic Rules)
 *   Medium Quiz: IDs 21..40 (10 Unique Signs/Markings + 10 Scenarios)
 *   Hard Quiz: IDs 41..60 (8 Unique Signs/Markings + 12 Advanced Scenarios)
 *
 * STRICT NO-REPEATING SIGNAGE RULE:
 * 30 dedicated signage questions use 30 completely distinct verified Philippine signs and markings.
 */
object QuizData {

    val quiz_easy: Quiz = Quiz(
        id = "quiz_easy",
        title = "Easy Quiz - Road Sign Recognition",
        moduleType = ModuleType.EASY,
        questions = LtoQuizDatabase.easyQuestions
    )

    val quiz_medium: Quiz = Quiz(
        id = "quiz_medium",
        title = "Medium Quiz - Situational Application",
        moduleType = ModuleType.MEDIUM,
        questions = LtoQuizDatabase.mediumQuestions
    )

    val quiz_hard: Quiz = Quiz(
        id = "quiz_hard",
        title = "Hard Quiz - Advanced Scenarios",
        moduleType = ModuleType.HARD,
        questions = LtoQuizDatabase.hardQuestions
    )
}
