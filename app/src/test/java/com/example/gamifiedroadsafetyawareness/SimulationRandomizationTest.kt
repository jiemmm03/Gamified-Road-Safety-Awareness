package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.ChatScenarios
import com.example.gamifiedroadsafetyawareness.model.QuizRandomizationEngine
import com.example.gamifiedroadsafetyawareness.model.SimulationAssetRegistry
import com.example.gamifiedroadsafetyawareness.model.SimulationScenario
import com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/**
 * Randomization must never break the link between a question, its answers and its media.
 * Builds attempts exactly as SimulationScreen does and checks every scenario in every attempt.
 */
class SimulationRandomizationTest {

    private val seeds = 1L..500L

    private fun attempt(seed: Long) = QuizRandomizationEngine.generateAttempt(
        questions = ChatScenarios.all,
        questionId = SimulationScenario::id,
        answerIds = { s -> s.options.map { it.id } },
        correctAnswerId = { s -> s.options.single { it.isCorrect }.id },
        randomizeQuestions = true,
        randomizeAnswers = true,
        random = Random(seed)
    )

    @Test
    fun everyAttemptContainsEachScenarioOnceWithItsOwnAnswersAndMedia() {
        val byId = ChatScenarios.all.associateBy { it.id }
        for (seed in seeds) {
            val order = attempt(seed)
            assertEquals("seed $seed: every scenario exactly once", byId.keys, order.map { it.questionId }.toSet())
            assertEquals(byId.size, order.size)
            for (item in order) {
                val scenario = byId.getValue(item.questionId)
                // Shuffled answers are a permutation of this scenario's own options.
                assertEquals("seed $seed ${scenario.id}", scenario.options.map { it.id }.sorted(), item.answerOrder.sorted())
                // The displayed options resolve by id, so correctness follows the option, not the position.
                val displayed = item.answerOrder.map { id -> scenario.options.single { it.id == id } }
                assertEquals(scenario.options.single { it.isCorrect }, displayed.single { it.isCorrect })
                // Media is looked up by the scenario's own number: never another scenario's image or video.
                assertEquals(scenario.scenarioNumber, SimulationAssetRegistry.getMetadata(scenario.scenarioNumber).scenarioNumber)
                assertEquals(SimulationAssetRegistry.posterAssetPath(scenario.scenarioNumber),
                    String.format(java.util.Locale.US, "scenarios/scenario_%02d.webp", scenario.scenarioNumber))
                val demo = DrivingDemoRepository.getDemoByScenarioNumber(scenario.scenarioNumber)
                if (SimulationAssetRegistry.hasDemonstration(scenario.scenarioNumber)) {
                    assertEquals("seed $seed ${scenario.id}: wrong demo", scenario.scenarioNumber, demo?.scenarioNumber)
                } else {
                    assertEquals("seed $seed ${scenario.id}: must have no demo, not a substitute", null, demo)
                }
            }
        }
    }

    @Test
    fun correctAnswerPositionIsSpreadAcrossAllFourLetters() {
        // The source questions put the correct answer almost always in B or C and never in D.
        // Shuffling per attempt must spread it over A-D so the position gives nothing away.
        val counts = IntArray(4)
        val byId = ChatScenarios.all.associateBy { it.id }
        for (seed in seeds) {
            for (item in attempt(seed)) {
                val correctId = byId.getValue(item.questionId).options.single { it.isCorrect }.id
                counts[item.answerOrder.indexOf(correctId)]++
            }
        }
        val total = counts.sum().toDouble()
        counts.forEachIndexed { i, c ->
            val share = c / total
            assertTrue("Letter ${'A' + i} holds the correct answer ${"%.1f".format(share * 100)}% of the time", share in 0.20..0.30)
        }
    }
}
