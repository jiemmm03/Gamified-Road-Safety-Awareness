package com.example.gamifiedroadsafetyawareness

import com.example.gamifiedroadsafetyawareness.model.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Rigorous Unit Test Suite for RoadSafe AI's 20-Scenario Simulation Engine,
 * Asset Registry, Philippine Traffic Law References, and Bilingual Parity.
 */
class SimulationAssetRegistryTest {

    @Test
    fun testRegistryValidationPasses() {
        val result = SimulationAssetRegistry.validateRegistry()
        assertTrue("Asset registry issues: ${result.issues.joinToString()}", result.isValid)
        assertEquals(20, result.totalMapped)
        assertTrue(result.missingScenarios.isEmpty())
        assertTrue(result.issues.isEmpty())
    }

    @Test
    fun testAllTwentyScenariosPresentInCatalog() {
        val allScenarios = ChatScenarios.all
        assertEquals(20, allScenarios.size)

        val scenarioNumbers = allScenarios.map { it.scenarioNumber }.sorted()
        assertEquals((1..20).toList(), scenarioNumbers)

        val uniqueIds = allScenarios.map { it.id }.toSet()
        assertEquals(20, uniqueIds.size)

        for (i in 1..20) {
            val expectedId = String.format("sim_%02d", i)
            val scenario = allScenarios.find { it.scenarioNumber == i }
            assertNotNull("Scenario $i must exist", scenario)
            assertEquals(expectedId, scenario?.id)
            assertTrue("Scenario $i title must not be blank", scenario!!.title.isNotBlank())
            assertTrue("Scenario $i description must not be blank", scenario.description.isNotBlank())
        }
    }

    @Test
    fun testScenarioOptionsIntegrity() {
        val allScenarios = ChatScenarios.all

        for (scenario in allScenarios) {
            assertEquals("Scenario ${scenario.scenarioNumber} must have exactly 4 choices", 4, scenario.options.size)

            val correctOptions = scenario.options.filter { it.isCorrect }
            assertEquals("Scenario ${scenario.scenarioNumber} must have exactly 1 correct answer", 1, correctOptions.size)

            for (option in scenario.options) {
                assertTrue("Scenario ${scenario.scenarioNumber} option ${option.id} description must not be blank", option.description.isNotBlank())
                assertTrue("Scenario ${scenario.scenarioNumber} option ${option.id} explanation must not be blank", option.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun testDifficultyDistribution() {
        val allScenarios = ChatScenarios.all

        for (scenario in allScenarios) {
            when (scenario.scenarioNumber) {
                in 1..5 -> assertEquals("Scenario ${scenario.scenarioNumber} must be EASY", SimulationDifficulty.EASY, scenario.difficulty)
                in 6..15 -> assertEquals("Scenario ${scenario.scenarioNumber} must be MEDIUM", SimulationDifficulty.MEDIUM, scenario.difficulty)
                in 16..20 -> assertEquals("Scenario ${scenario.scenarioNumber} must be HARD", SimulationDifficulty.HARD, scenario.difficulty)
                else -> fail("Invalid scenario number: ${scenario.scenarioNumber}")
            }
        }
    }

    @Test
    fun testPhilippineTrafficLawReferences() {
        for (i in 1..20) {
            val meta = SimulationAssetRegistry.getMetadata(i)
            assertTrue("Scenario $i must have a non-blank legal reference", meta.legalReference.isNotBlank())
            assertTrue("Scenario $i must have a non-blank Filipino legal reference", meta.legalReferenceFil.isNotBlank())

            val hasAuthoritativeKeyword = meta.legalReference.contains("R.A.") ||
                meta.legalReference.contains("Republic Act") ||
                meta.legalReference.contains("DPWH") ||
                meta.legalReference.contains("LTO") ||
                meta.legalReference.contains("Traffic Standards") ||
                meta.legalReference.contains("Defensive Driving")

            assertTrue("Scenario $i legal reference must cite authoritative Philippine law: ${meta.legalReference}", hasAuthoritativeKeyword)
        }
    }

    @Test
    fun testBilingualLocalizationParityForAllTwentyScenarios() {
        val allScenarios = ChatScenarios.all

        for (scenario in allScenarios) {
            val localized = SimulationLocalization.getLocalizedScenario(scenario, isFilipino = true)

            assertTrue("Scenario ${scenario.scenarioNumber} title must be localized in Filipino", localized.title.isNotBlank())
            assertTrue("Scenario ${scenario.scenarioNumber} description must be localized in Filipino", localized.description.isNotBlank())
            assertTrue("Scenario ${scenario.scenarioNumber} prompt must be localized in Filipino", localized.prompt.isNotBlank())
            assertEquals(4, localized.options.size)

            for (opt in localized.options) {
                assertTrue("Scenario ${scenario.scenarioNumber} option ${opt.id} must have non-blank Filipino text", opt.description.isNotBlank())
                assertTrue("Scenario ${scenario.scenarioNumber} option ${opt.id} must have non-blank Filipino explanation", opt.explanation.isNotBlank())
            }

            assertTrue("Scenario ${scenario.scenarioNumber} must have non-blank Filipino legal reference", localized.legalReference.isNotBlank())
        }
    }

    @Test
    fun testAllTwentyPhotorealisticScenarioImagesExist() {
        val assetsDir = java.io.File("src/main/assets/scenarios")
        val altAssetsDir = java.io.File("app/src/main/assets/scenarios")
        val dir = if (assetsDir.exists()) assetsDir else altAssetsDir
        assertTrue("Scenarios asset directory must exist", dir.exists())

        for (i in 1..20) {
            val fileName = String.format(java.util.Locale.US, "scenario_%02d.webp", i)
            val file = java.io.File(dir, fileName)
            assertTrue("Scenario image $fileName must exist on disk", file.exists())
            // WebP header: "RIFF" <size> "WEBP"
            val header = file.inputStream().use { it.readNBytes(12) }
            assertEquals("Scenario image $fileName must be a WebP file", "RIFF", String(header, 0, 4, Charsets.US_ASCII))
            assertEquals("Scenario image $fileName must be a WebP file", "WEBP", String(header, 8, 4, Charsets.US_ASCII))
            // A full 1280x720 photo is well over 50KB even as WebP; anything smaller is a placeholder.
            assertTrue("Scenario image $fileName must be at least 50KB (actual: ${file.length()} bytes)", file.length() > 50_000)
        }
    }

    @Test
    fun testEveryDemoAssetPathResolvesToABundledFile() {
        val assetsDir = java.io.File("src/main/assets").takeIf { it.exists() } ?: java.io.File("app/src/main/assets")
        val demos = com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository.getAllDemos()
        assertEquals(20, demos.size)
        for (demo in demos) {
            for (path in listOf(demo.videoAssetPath, demo.properManeuverAssetPath, demo.whatWentWrongAssetPath, demo.posterAssetPath)) {
                assertTrue("Scenario ${demo.scenarioNumber}: asset '$path' is not bundled", java.io.File(assetsDir, path).isFile)
            }
            assertNotEquals(
                "Scenario ${demo.scenarioNumber}: proper and wrong demonstrations must be different videos",
                demo.properManeuverAssetPath, demo.whatWentWrongAssetPath
            )
        }
        // Duplicate "_proper" copies were removed; the proper maneuver is the main scenario video.
        val leftovers = java.io.File(assetsDir, "demonstrations").list { _, n -> n.endsWith("_proper.mp4") }.orEmpty()
        assertTrue("Duplicate _proper videos re-added: ${leftovers.joinToString()}", leftovers.isEmpty())
    }

    @Test
    fun testAllTwentyAuthenticThreeDimensionalDemonstrationVideosExist() {
        val assetsDir = java.io.File("src/main/assets/demonstrations")
        val altAssetsDir = java.io.File("app/src/main/assets/demonstrations")
        val dir = if (assetsDir.exists()) assetsDir else altAssetsDir
        assertTrue("Demonstrations asset directory must exist", dir.exists())

        for (i in 1..20) {
            val fileName = String.format(java.util.Locale.US, "scenario_%02d.mp4", i)
            val file = java.io.File(dir, fileName)
            assertTrue("Demonstration video $fileName must exist on disk", file.exists())
            assertTrue("Demonstration video $fileName must be at least 500KB (actual: ${file.length()} bytes)", file.length() > 500_000)
        }
    }
}
