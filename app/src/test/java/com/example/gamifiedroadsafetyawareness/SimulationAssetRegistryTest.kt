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
        // The original 20 keep their ids and numbers; questions from the 40-question reference follow them.
        val allScenarios = ChatScenarios.all.filter { it.scenarioNumber <= 20 }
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
                in 21..ChatScenarios.all.size -> assertEquals("Scenario ${scenario.scenarioNumber} must be MEDIUM (placeholder pending review)", SimulationDifficulty.MEDIUM, scenario.difficulty)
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
        // Filipino text exists for the original 20; the new questions wait for owner-supplied translations.
        val allScenarios = ChatScenarios.all.filter { it.scenarioNumber <= 20 }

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
    fun testFullCatalogHasStableUniqueIds() {
        val all = ChatScenarios.all
        assertEquals("20 original + 19 initial + 4 approved unique target questions", 43, all.size)
        assertEquals((1..all.size).toList(), all.map { it.scenarioNumber }.sorted())
        for (s in all) {
            assertEquals(String.format(java.util.Locale.US, "sim_%02d", s.scenarioNumber), s.id)
        }
        val simIds = all.map { it.simId }.filter { it.isNotBlank() }
        assertEquals("14 reused + 23 new/approved questions are linked to a SIM id", 37, simIds.size)
        assertEquals("A SIM id must be linked to only one question", simIds.size, simIds.toSet().size)
        simIds.forEach { assertTrue("Bad SIM id $it", Regex("SIM-\\d{3}").matches(it) && it.takeLast(3).toInt() in 1..40) }
        // Spot-check links that do not follow position (SIM-019 is the existing tire-blowout question).
        assertEquals("SIM-019", all.single { it.id == "sim_20" }.simId)
        assertEquals("SIM-001", all.single { it.id == "sim_01" }.simId)
        // Verify repaired & newly integrated unique target questions keep stable IDs
        assertEquals("SIM-029", all.single { it.id == "sim_31" }.simId)
        assertEquals("SIM-036", all.single { it.id == "sim_35" }.simId)
        assertEquals("SIM-003", all.single { it.id == "sim_40" }.simId)
        assertEquals("SIM-010", all.single { it.id == "sim_41" }.simId)
        assertEquals("SIM-011", all.single { it.id == "sim_42" }.simId)
        assertEquals("SIM-032", all.single { it.id == "sim_43" }.simId)
        // Duplicate / partial-overlap held targets must NOT be silently duplicated in active catalog
        for (held in listOf("SIM-004", "SIM-016", "SIM-030")) {
            assertTrue("$held must not be integrated without approval", all.none { it.simId == held })
        }
    }

    @Test
    fun testScenariosWithoutTheirOwnDemoNeverBorrowAnotherOne() {
        val repo = com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
        val newScenarios = ChatScenarios.all.filter { it.scenarioNumber > 20 }
        assertTrue(newScenarios.isNotEmpty())
        for (s in newScenarios) {
            val meta = SimulationAssetRegistry.getMetadata(s.scenarioNumber)
            assertEquals("Metadata must come from the scenario itself", s.title, meta.title)
            assertEquals("No borrowed legal reference", s.legalReference, meta.legalReference)
            val demo = repo.getDemoByScenarioNumber(s.scenarioNumber)
            if (!SimulationAssetRegistry.hasDemonstration(s.scenarioNumber)) {
                assertNull("Scenario ${s.scenarioNumber} must not fall back to another scenario's video", demo)
                continue
            }
            // A scenario that has a demo plays only its own files.
            assertNotNull(demo)
            val nn = String.format(java.util.Locale.US, "%02d", s.scenarioNumber)
            assertEquals(s.scenarioNumber, demo!!.scenarioNumber)
            assertEquals(s.id, demo.scenarioId)
            assertEquals("demonstrations/scenario_$nn.mp4", demo.properManeuverAssetPath)
            assertEquals("demonstrations/scenario_$nn.mp4", demo.videoAssetPath)
            assertEquals("scenarios/scenario_$nn.webp", demo.posterAssetPath)
        }
        // Unmapped scenario numbers (e.g. 999) must never borrow another scenario's demo.
        assertFalse(SimulationAssetRegistry.hasDemonstration(999))
        assertNull(repo.getDemoByScenarioNumber(999))
    }

    @Test
    fun testAllActiveQuestionsPassPhase11AutomatedMediaValidation() {
        val appAssets = java.io.File("src/main/assets").takeIf { it.exists() } ?: java.io.File("app/src/main/assets")
        val packAssets = java.io.File("../demo_videos/src/main/assets").takeIf { it.exists() } ?: java.io.File("demo_videos/src/main/assets")
        val records = SimulationAssetRegistry.validateAllQuestionMediaRecords(appAssets, packAssets)
        assertEquals(43, records.size)
        for (record in records) {
            assertEquals(
                "Scenario ${record.questionId} (${record.simId}) failed Phase 11 media validation: ${record.mediaStatus}",
                SimulationAssetRegistry.SimulationMediaStatus.COMPLETE,
                record.mediaStatus
            )
        }
    }

    @Test
    fun testDiagramDemonstrationsAreCompleteAndBelongToTheirOwnQuestion() {
        val repo = com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository
        val appAssets = java.io.File("src/main/assets").takeIf { it.exists() } ?: java.io.File("app/src/main/assets")
        val packAssets = java.io.File("../demo_videos/src/main/assets").takeIf { it.exists() } ?: java.io.File("demo_videos/src/main/assets")
        val diagrams = com.example.gamifiedroadsafetyawareness.model.DiagramDemonstrations.all
        // 17 for questions without recorded footage, plus 6 re-made after the release gate rejected
        // the recorded video (sim_02, 05, 08, 10, 13, 40).
        val remade = setOf(2, 5, 8, 10, 13, 40)
        assertEquals(23, diagrams.size)
        assertTrue(diagrams.keys.containsAll(remade))
        for ((n, entry) in diagrams) {
            assertTrue("Diagram demos are for new questions or rejected recordings", n > 20 || n in remade)
            val s = ChatScenarios.all.single { it.scenarioNumber == n }
            assertEquals("Scenario $n video was made for ${entry.simId}", s.simId, entry.simId)
            // Four steps covering the whole video without gaps, each with its own caption.
            assertEquals(listOf("Situation", "Hazard", "Correct action", "Safe outcome"), entry.steps.map { it.titleEn })
            assertEquals(0L, entry.steps.first().startMs)
            assertEquals(entry.durationMs, entry.steps.last().endMs)
            entry.steps.zipWithNext { a, b -> assertEquals("${entry.simId} steps must be contiguous", a.endMs, b.startMs) }
            entry.steps.forEach { assertTrue("${entry.simId} step ${it.number} caption", it.captionEn.isNotBlank()) }
            // Its own files are bundled and are real WebP / MP4 files.
            val demo = repo.getDemoByScenarioNumber(n)!!
            val poster = java.io.File(appAssets, demo.posterAssetPath)
            val video = java.io.File(packAssets, demo.properManeuverAssetPath)
            assertTrue("$poster missing", poster.isFile)
            val head = poster.inputStream().use { it.readNBytes(12) }
            assertEquals("WEBP", String(head, 8, 4, Charsets.US_ASCII))
            assertTrue("$video missing or too small", video.isFile && video.length() > 100_000)
            val box = video.inputStream().use { it.readNBytes(12) }
            assertEquals("ftyp", String(box, 4, 4, Charsets.US_ASCII))
            // Honest labelling: generated animation, never "verified" footage; no fake "wrong" clip.
            assertEquals("GENERATED_DIAGRAM_ANIMATION", demo.videoStatus)
            // The original 20 keep their own "what went wrong" clip; newer questions have none.
            assertEquals(if (n <= 20) SimulationAssetRegistry.wrongVideoAssetPath(n) else "", demo.whatWentWrongAssetPath)
            assertEquals(entry.steps.size, demo.stages.size)
        }
    }

    @Test
    fun testNewQuestionsMatchTheOwnersContentReferenceVerbatim() {
        val doc = listOf(java.io.File("../docs/simulation-40/TARGET_QUESTIONS.md"), java.io.File("docs/simulation-40/TARGET_QUESTIONS.md"))
            .first { it.exists() }.readText().replace("\r\n", "\n")
        fun norm(t: String) = t.trim().replace(Regex("\\s+"), " ")
        for (s in ChatScenarios.all.filter { it.scenarioNumber > 20 }) {
            val block = doc.substringAfter("## ${s.simId} — ").substringBefore("\n## ")
            assertEquals(norm(block.substringBefore("\n")), s.title.substringAfter("— "))
            assertEquals(norm(block.substringAfter("**Situation:**").substringBefore("**Question:**")), s.description)
            assertEquals(norm(block.substringAfter("**Question:**").substringBefore("\n")), s.prompt)
            val letter = Regex("\\*\\*Correct answer: ([A-D])\\*\\*").find(block)!!.groupValues[1]
            for (opt in s.options) {
                val l = opt.label.removePrefix("Option ")
                val text = Regex("(?m)^$l\\. (.+)$").find(block)!!.groupValues[1]
                assertEquals("${s.simId} option $l text", norm(text), opt.description)
                assertEquals("${s.simId} option $l correctness", l == letter, opt.isCorrect)
            }
            assertEquals(norm(block.substringAfter("**Explanation:**").substringBefore("\n")), s.options.single { it.isCorrect }.explanation)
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
        // Posters are in the app's assets; videos are in the demo_videos asset pack (Play Asset Delivery).
        val appAssets = java.io.File("src/main/assets").takeIf { it.exists() } ?: java.io.File("app/src/main/assets")
        val packAssets = java.io.File("../demo_videos/src/main/assets").takeIf { it.exists() } ?: java.io.File("demo_videos/src/main/assets")
        fun bundled(path: String) = java.io.File(appAssets, path).isFile || java.io.File(packAssets, path).isFile
        val demos = com.example.gamifiedroadsafetyawareness.repository.DrivingDemoRepository.getAllDemos()
        assertEquals(SimulationAssetRegistry.demonstrationScenarioNumbers(), demos.map { it.scenarioNumber })
        for (demo in demos) {
            for (path in listOf(demo.videoAssetPath, demo.properManeuverAssetPath, demo.posterAssetPath)) {
                assertTrue("Scenario ${demo.scenarioNumber}: asset '$path' is not bundled", bundled(path))
            }
            // A "what went wrong" clip, where one is declared, must exist and differ from the proper one.
            if (demo.whatWentWrongAssetPath.isNotEmpty()) {
                assertTrue("Scenario ${demo.scenarioNumber}: '${demo.whatWentWrongAssetPath}' is not bundled", bundled(demo.whatWentWrongAssetPath))
                assertNotEquals(
                    "Scenario ${demo.scenarioNumber}: proper and wrong demonstrations must be different videos",
                    demo.properManeuverAssetPath, demo.whatWentWrongAssetPath
                )
            } else {
                assertTrue("Only scenarios > 20 may ship a single corrective clip without a _wrong clip", demo.scenarioNumber > 20)
            }
        }
        assertTrue("All 20 recorded demos remain", (1..20).all { n -> demos.any { it.scenarioNumber == n } })
        // Duplicate "_proper" copies were removed; the proper maneuver is the main scenario video.
        val leftovers = java.io.File(packAssets, "demonstrations").list { _, n -> n.endsWith("_proper.mp4") }.orEmpty()
        assertTrue("Duplicate _proper videos re-added: ${leftovers.joinToString()}", leftovers.isEmpty())
    }

    @Test
    fun testAllTwentyAuthenticThreeDimensionalDemonstrationVideosExist() {
        val assetsDir = java.io.File("../demo_videos/src/main/assets/demonstrations")
        val altAssetsDir = java.io.File("demo_videos/src/main/assets/demonstrations")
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
