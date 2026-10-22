package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.QuizRandomizationEngine
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRandomizationEngineTest {
    private data class Question(
        val id: Int,
        val answers: List<String>,
        val correct: String,
        val ordered: Boolean = false
    )

    private val questions = listOf(
        Question(1, listOf("a", "b", "c"), "b"),
        Question(2, listOf("d", "e"), "e"),
        Question(3, listOf("f", "g", "h"), "f", ordered = true),
        Question(4, listOf("i", "j"), "j")
    )

    private fun generate() = QuizRandomizationEngine.generateAttempt(
        questions = questions,
        requiredCount = 3,
        questionId = Question::id,
        answerIds = Question::answers,
        correctAnswerId = Question::correct,
        preserveAnswerOrder = Question::ordered
    )

    @Test
    fun attemptHasRequestedUniqueQuestionsAndValidAnswerOrders() {
        val result = generate()

        assertEquals(3, result.size)
        assertEquals(3, result.map { it.questionId }.toSet().size)
        result.forEach { randomized ->
            val source = questions.single { it.id == randomized.questionId }
            assertEquals(source.answers.toSet(), randomized.answerOrder.toSet())
            assertTrue(source.correct in randomized.answerOrder)
            if (source.ordered) assertEquals(source.answers, randomized.answerOrder)
        }
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsInsufficientQuestionPool() {
        QuizRandomizationEngine.generateAttempt(
            questions = questions.take(2),
            requiredCount = 3,
            questionId = Question::id,
            answerIds = Question::answers,
            correctAnswerId = Question::correct
        )
    }

    @Test
    fun repeatedAttemptsCanProduceDifferentQuestionOrders() {
        val orders = (1..30).map { seed ->
            QuizRandomizationEngine.generateAttempt(
                questions = questions,
                requiredCount = 3,
                questionId = Question::id,
                answerIds = Question::answers,
                correctAnswerId = Question::correct,
                preserveAnswerOrder = Question::ordered,
                random = Random(seed)
            ).map { it.questionId }
        }.toSet()

        assertTrue("Expected fresh attempts to produce varied orders", orders.size > 1)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateQuestionIds() {
        QuizRandomizationEngine.generateAttempt(
            questions = listOf(questions.first(), questions.first()),
            questionId = Question::id,
            answerIds = Question::answers,
            correctAnswerId = Question::correct
        )
    }
}