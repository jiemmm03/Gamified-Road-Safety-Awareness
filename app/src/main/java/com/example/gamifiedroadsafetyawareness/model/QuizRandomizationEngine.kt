package com.example.gamifiedroadsafetyawareness.model

import kotlin.random.Random

data class RandomizedQuestionOrder<QuestionId, AnswerId>(
    val questionId: QuestionId,
    val answerOrder: List<AnswerId>
)

object QuizRandomizationEngine {
    fun <Question, QuestionId, AnswerId> generateAttempt(
        questions: List<Question>,
        requiredCount: Int = questions.size,
        questionId: (Question) -> QuestionId,
        answerIds: (Question) -> List<AnswerId>,
        correctAnswerId: (Question) -> AnswerId,
        randomizeQuestions: Boolean = true,
        randomizeAnswers: Boolean = true,
        preserveAnswerOrder: (Question) -> Boolean = { false },
        random: Random = Random.Default
    ): List<RandomizedQuestionOrder<QuestionId, AnswerId>> {
        require(requiredCount > 0) { "An attempt must contain at least one question." }
        require(questions.size >= requiredCount) { "Not enough eligible questions for this attempt." }

        val ids = questions.map(questionId)
        require(ids.toSet().size == ids.size) { "Question IDs must be unique." }

        val selectedQuestions = if (randomizeQuestions) {
            questions.shuffled(random).take(requiredCount)
        } else {
            questions.take(requiredCount)
        }

        return selectedQuestions.map { question ->
            val choices = answerIds(question)
            require(choices.isNotEmpty()) { "Questions must have at least one answer choice." }
            require(choices.toSet().size == choices.size) { "Answer IDs must be unique within a question." }
            require(correctAnswerId(question) in choices) { "The correct answer must reference an available answer." }

            RandomizedQuestionOrder(
                questionId = questionId(question),
                answerOrder = if (randomizeAnswers && !preserveAnswerOrder(question)) {
                    choices.shuffled(random)
                } else {
                    choices
                }
            )
        }
    }
}