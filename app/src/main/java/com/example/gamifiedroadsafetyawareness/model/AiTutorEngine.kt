package com.example.gamifiedroadsafetyawareness.model

import com.example.gamifiedroadsafetyawareness.firebase.FirebaseSyncManager
import com.example.gamifiedroadsafetyawareness.model.lto.LtoQuizDatabase

/**
 * One rendered chat turn from RoadSafe AI. Plain data — [ui.screens.AiTutorScreen] decides how
 * to render it.
 *
 * Fields:
 * - [text]         — the main AI response body (always present)
 * - [answerLabel]  — "Answer:" prefix line (only for quiz/scenario responses)
 * - [explanation]  — "Explanation:" section body (for quiz/scenario answers and topic lookups)
 * - [safetyTip]    — "Safety Tip:" section body (for quiz/scenario answers and topic lookups)
 * - [answerOptions] — when non-empty, this message is a question awaiting a choice; the UI
 *                     renders them as [AnswerOptionsColumn] buttons wired to
 *                     [AiTutorEngine.submitAnswer] rather than free-text input.
 * - [quickReplies] — plain suggestion chips that re-submit their own text via
 *                    [AiTutorEngine.handleFreeText].
 * - [isStructured] — true when the message carries Answer/Explanation/Tip sections to be
 *                    rendered as formatted sections rather than a single flat text block.
 * - [topicTag]     — short display label (e.g., "Right-of-Way") shown as a chip on the bubble.
 * - [reference]    — legal/official standard basis (e.g. "R.A. 4136, Sec. 42 / DPWH Standards").
 */
data class TutorMessage(
    val text: String,
    val answerLabel: String = "",
    val explanation: String = "",
    val safetyTip: String = "",
    val topicTag: String = "",
    val isStructured: Boolean = false,
    val quickReplies: List<String> = emptyList(),
    val answerOptions: List<String> = emptyList(),
    val reference: String = ""
)

/**
 * Rule-based local dialogue engine for "RoadSafe AI" — no LLM, no network calls.
 *
 * Priorities applied in every response (per Master Prompt):
 *   1. Accuracy   — every explanation is grounded in R.A. 4136 / DPWH / LTO curriculum.
 *   2. Relevance  — off-topic queries are redirected with a respectful gate message.
 *   3. Safety     — every non-trivial response surfaces at least one safety tip.
 *   4. Clarity    — responses use the structured Answer / Explanation / Safety Tip format.
 *   5. Conciseness — conversational messages are short; structured messages are thorough.
 *
 * Language detection: if the user writes in Filipino/Tagalog (≥2 Filipino keywords present),
 * the engine returns the FIL variant of explanations and tips. Language is auto-detected
 * per message — no explicit mode switch is required.
 *
 * Firestore sync: every interaction is logged to the [FirebaseSyncManager.syncAiInteraction]
 * so the Admin Web panel can display real AI activity feed.
 */
class AiTutorEngine(
    private val xpManager: XpManager,
    private val username: String,
    private val syncManager: FirebaseSyncManager = FirebaseSyncManager.getInstance()
) {

    companion object {
        /** Shown only when the user asks something completely outside road-safety scope. */
        const val OFF_TOPIC_EN =
            "I'm RoadSafe AI — a specialized road safety and driver education assistant. " +
            "I can help you understand Philippine traffic rules, road signs, driving " +
            "scenarios, quiz questions, and road safety topics. " +
            "What road safety question can I answer for you?"

        const val OFF_TOPIC_FIL =
            "Ako ay RoadSafe AI — isang espesyalista sa kaligtasan sa daan at edukasyon " +
            "ng driver. Maaari akong tumulong sa iyo sa mga patakaran sa trapiko sa Pilipinas, " +
            "mga senyas sa daan, senaryo ng pagmamaneho, at mga paksa sa kaligtasan. " +
            "Anong tanong sa kaligtasan sa daan ang maaari kong sagutin para sa iyo?"

        /** Shown when the engine cannot classify a road-safety query to any known topic. */
        const val FALLBACK_EN =
            "I don't have verified information for that specific question. " +
            "Please consult the official LTO learning materials, DPWH road sign manual, " +
            "or the modules in this app for accurate guidance."

        const val FALLBACK_FIL =
            "Wala akong nabe-verify na impormasyon para sa tanong na iyon. " +
            "Mangyaring kumonsulta sa opisyal na materyales ng LTO, manual ng senyas sa daan " +
            "ng DPWH, o mga module sa app na ito para sa tumpak na gabay."

        val QUICK_REPLIES_EN = listOf(
            "Quiz me", "Practice a scenario", "How am I doing?", "Explain a topic", "Hint"
        )
        val QUICK_REPLIES_FIL = listOf(
            "I-quiz mo ako", "Subukan ang senaryo", "Kumusta ang aking progreso?",
            "Ipaliwanag ang paksa", "Pahiwatig"
        )
    }

    private enum class PendingType { NONE, QUIZ, SCENARIO }

    private var pendingType = PendingType.NONE
    private var pendingQuestion: QuizQuestion? = null
    private var pendingQuestionTopic: RoadSafetyTopic? = null
    private var pendingScenario: SimulationScenario? = null
    private var hintStage = 0

    private var lastDifficultyUsed = ModuleType.EASY
    private var sessionCorrect = 0
    private var sessionTotal = 0

    /** Language detected for the current turn. Re-evaluated per call to handleFreeText. */
    private var isFilipinoMode = false

    // ── Public interface ──────────────────────────────────────────────────────────

    suspend fun greet(): TutorMessage {
        val progress = xpManager.getProgress(username)
        val isFil = isFilipinoMode
        val greetText = if (isFil) {
            "Kumusta! Ako si RoadSafe AI, ang iyong guro sa kaligtasan sa daan. " +
            "Maaari akong mag-quiz sa iyo, gabayan ka sa mga senaryo ng pagmamaneho, " +
            "ipaliwanag ang mga paksa, o suriin ang iyong progreso. " +
            "Kasalukuyan kang Level ${progress.currentLevel} na may ${progress.totalXp} XP. " +
            "Ano ang gusto mong gawin?"
        } else {
            "Hi! I'm RoadSafe AI, your road safety tutor. I can quiz you, walk you " +
            "through driving-decision scenarios, explain a traffic topic, or check " +
            "how you're doing. You're currently Level ${progress.currentLevel} with " +
            "${progress.totalXp} XP. What would you like to do?"
        }
        logInteraction(
            prompt = "[GREET]",
            response = greetText,
            topic = "General",
            language = if (isFil) "FIL" else "EN"
        )
        return TutorMessage(
            text = greetText,
            quickReplies = if (isFil) QUICK_REPLIES_FIL else QUICK_REPLIES_EN
        )
    }

    /** Handles typed input or a tapped quick-reply chip (both arrive as plain text). */
    suspend fun handleFreeText(raw: String): TutorMessage {
        val text = raw.trim()
        if (text.isBlank()) return fallback()

        isFilipinoMode = RoadSafetyTopic.isFilipino(text)
        val lower = text.lowercase()
        val specificQuestionId = isSpecificQuestionLookup(lower)
        val directRuleKey = isDirectRuleFaq(lower)

        val result = when {
            isGreeting(lower) -> greet()
            pendingQuestion != null && isQuestionExplanationIntent(lower) -> explainPendingQuestion()
            isHintIntent(lower) -> giveHint()
            specificQuestionId != null -> explainSpecificQuestion(specificQuestionId)
            directRuleKey != null -> answerDirectRuleFaq(directRuleKey)
            isQuizIntent(lower) -> startQuiz(difficultyFrom(lower))
            isScenarioIntent(lower) -> startScenario()
            isProgressIntent(lower) -> progressSummary()
            isTopicListIntent(lower) -> listTopics()
            else -> {
                // Check on-topic guard before doing topic lookup
                if (RoadSafetyTopic.isOnTopic(text)) {
                    topicLookup(lower) ?: fallback()
                } else {
                    offTopic()
                }
            }
        }

        // Log every free-text interaction to Firestore
        val topicName = pendingQuestionTopic?.displayName ?: pendingScenario?.title ?: result.topicTag.ifBlank { "General" }
        logInteraction(
            prompt = text,
            response = result.text.take(500),
            topic = topicName,
            language = if (isFilipinoMode) "FIL" else "EN"
        )

        return result
    }

    /** Handles a tap on one of the current message's [TutorMessage.answerOptions]. */
    suspend fun submitAnswer(index: Int): TutorMessage = when (pendingType) {
        PendingType.QUIZ -> handleQuizAnswer(index)
        PendingType.SCENARIO -> handleScenarioAnswer(index)
        PendingType.NONE -> TutorMessage(
            text = if (isFilipinoMode) "Walang aktibong tanong sa kasalukuyan."
                   else "There's no active question right now.",
            quickReplies = quickReplies()
        )
    }

    // ── Intent detectors ──────────────────────────────────────────────────────────

    private fun isGreeting(t: String) =
        (t == "hi" || t == "hello" || t == "kumusta" || t == "helo") ||
        (t.startsWith("hi ") && t.length <= 10) ||
        (t.startsWith("hello") && t.length <= 10)

    private fun isHintIntent(t: String) =
        t.contains("hint") || t.contains("pahiwatig") || t.contains("clue")

    private fun isQuestionExplanationIntent(t: String) =
        t.contains("explain") || t.contains("why") || t.contains("help") ||
        t.contains("mean") || t.contains("paliwanag") || t.contains("bakit") ||
        t.contains("ano ibig sabihin") || t.contains("maintindihan") ||
        t.contains("guide") || t.contains("clarif")

    private val questionRegex = Regex("""(?:question|tanong|q|#)\s*(\d+)""", RegexOption.IGNORE_CASE)

    private fun isSpecificQuestionLookup(t: String): Int? {
        val match = questionRegex.find(t) ?: return null
        val num = match.groupValues[1].toIntOrNull() ?: return null
        return if (num in 1..60) num else null
    }

    private fun isQuizIntent(t: String) =
        t.contains("quiz") || t.contains("test me") || t.contains("question") ||
        t.contains("i-quiz") || t.contains("tanong") || t.contains("exam")

    private fun isScenarioIntent(t: String) =
        t.contains("scenario") || t.contains("practice") || t.contains("decision") ||
        t.contains("simulate") || t.contains("senaryo") || t.contains("subukan") ||
        t.contains("simulation")

    private fun isProgressIntent(t: String) =
        t.contains("progress") || t.contains("how am i doing") || t.contains("my xp") ||
        t.contains("my level") || t.contains("my score") || t.contains("progreso") ||
        t.contains("kumusta ang") || t.contains("gaano")

    private fun isTopicListIntent(t: String) =
        (t.contains("explain") || t.contains("ipaliwanag") || t.contains("topics") ||
         t.contains("paksa") || t.contains("list")) && topicLookup(t) == null

    // ── Off-topic gate ─────────────────────────────────────────────────────────────

    private fun offTopic(): TutorMessage {
        val msg = if (isFilipinoMode) OFF_TOPIC_FIL else OFF_TOPIC_EN
        logInteraction("[OFF-TOPIC]", msg, "Off-Topic", if (isFilipinoMode) "FIL" else "EN")
        return TutorMessage(text = msg, quickReplies = quickReplies())
    }

    private fun fallback(): TutorMessage {
        val msg = if (isFilipinoMode) FALLBACK_FIL else FALLBACK_EN
        return TutorMessage(text = msg, quickReplies = quickReplies())
    }

    // ── Quiz flow ─────────────────────────────────────────────────────────────────

    private fun quizFor(difficulty: ModuleType): Quiz = when (difficulty) {
        ModuleType.EASY   -> QuizData.quiz_easy
        ModuleType.MEDIUM -> QuizData.quiz_medium
        ModuleType.HARD   -> QuizData.quiz_hard
        ModuleType.KNOWLEDGE_LEVEL -> QuizData.quiz_hard
    }

    private fun difficultyFrom(text: String): ModuleType? = when {
        text.contains("hard") || text.contains("mahirap")  -> ModuleType.HARD
        text.contains("medium") || text.contains("katamtaman") -> ModuleType.MEDIUM
        text.contains("easy") || text.contains("madali")   -> ModuleType.EASY
        else -> null
    }

    private fun adaptiveDifficulty(): ModuleType {
        if (sessionTotal < 3) return lastDifficultyUsed
        val accuracy = sessionCorrect.toFloat() / sessionTotal
        return when {
            accuracy >= 0.8f -> when (lastDifficultyUsed) {
                ModuleType.EASY   -> ModuleType.MEDIUM
                ModuleType.MEDIUM -> ModuleType.HARD
                ModuleType.HARD, ModuleType.KNOWLEDGE_LEVEL -> ModuleType.HARD
            }
            accuracy <= 0.4f -> when (lastDifficultyUsed) {
                ModuleType.HARD   -> ModuleType.MEDIUM
                ModuleType.MEDIUM -> ModuleType.EASY
                ModuleType.EASY, ModuleType.KNOWLEDGE_LEVEL -> ModuleType.EASY
            }
            else -> lastDifficultyUsed
        }
    }

    private fun startQuiz(requestedDifficulty: ModuleType?): TutorMessage {
        val difficulty = requestedDifficulty ?: adaptiveDifficulty()
        val quiz = quizFor(difficulty)
        val candidates = quiz.questions.filter { it.id != pendingQuestion?.id }
        val question = (candidates.ifEmpty { quiz.questions }).random()

        pendingQuestion = question
        pendingQuestionTopic = RoadSafetyTopic.classify(question.question, question.options)
        pendingType = PendingType.QUIZ
        hintStage = 0
        lastDifficultyUsed = difficulty

        val diffLabel = when (difficulty) {
            ModuleType.EASY   -> if (isFilipinoMode) "🟢 Madali (Easy)" else "🟢 Easy Quiz"
            ModuleType.MEDIUM -> if (isFilipinoMode) "🟡 Katamtaman (Medium)" else "🟡 Medium Quiz"
            ModuleType.HARD   -> if (isFilipinoMode) "🔴 Mahirap (Hard)" else "🔴 Hard Quiz"
            ModuleType.KNOWLEDGE_LEVEL -> if (isFilipinoMode) "💎 Antas ng Kaalaman" else "💎 Knowledge Level"
        }
        val topicLabel = pendingQuestionTopic?.displayName ?: ""

        val prompt = if (isFilipinoMode && question.questionFil.isNotBlank())
            "$diffLabel • $topicLabel\n\n${question.question}\n\n(${question.questionFil})"
        else
            "$diffLabel • $topicLabel\n\n${question.question}"

        return TutorMessage(
            text = prompt,
            topicTag = topicLabel,
            quickReplies = listOf(
                if (isFilipinoMode) "Pahiwatig" else "Hint",
                if (isFilipinoMode) "Ipaliwanag ang Tanong" else "Explain Question"
            ),
            answerOptions = question.options.mapIndexed { i, option -> "${'A' + i}. $option" },
            reference = question.officialReference
        )
    }

    private fun explainPendingQuestion(): TutorMessage {
        val q = pendingQuestion ?: return fallback()
        val topic = pendingQuestionTopic ?: RoadSafetyTopic.ROAD_COURTESY
        val isFil = isFilipinoMode
        val text = if (isFil) {
            "Narito ang gabay upang maunawaan ang tanong na ito:\n\n" +
            "Paksa: ${topic.displayName}\n\n" +
            "Tanong: \"${q.question}\"\n\n" +
            "Paano unawain: Ayon sa mga batas trapiko ng Pilipinas (R.A. 4136 / DPWH), laging unahin ang kaligtasan ng buhay at pagsunod sa opisyal na senyas. " +
            "Suriin ang mga pagpipilian sa ibaba — isang pagpipilian lamang ang pinakaligtas at legal na aksyon.\n\n" +
            "Piliin ang pinakaligtas na sagot:"
        } else {
            "Here is a simple breakdown to help you understand this question:\n\n" +
            "Topic: ${topic.displayName}\n\n" +
            "Question: \"${q.question}\"\n\n" +
            "Key Principle: Under Philippine traffic law (R.A. 4136 / DPWH standards), defensive driving and life safety take priority over speed or rushing. " +
            "Look at the options below — one is the lawful, defensive action, while the others are common dangerous mistakes.\n\n" +
            "Tap the option that you believe is the safest and correct choice:"
        }
        return TutorMessage(
            text = text,
            topicTag = topic.displayName,
            quickReplies = listOf(
                if (isFil) "Pahiwatig" else "Hint"
            ),
            answerOptions = q.options.mapIndexed { i, opt -> "${'A' + i}. $opt" },
            reference = q.officialReference
        )
    }

    private fun explainSpecificQuestion(id: Int): TutorMessage {
        val q = LtoQuizDatabase.allQuestions.firstOrNull { it.id == id } ?: return fallback()
        val topic = RoadSafetyTopic.classify(q.question, q.options)
        val isFil = isFilipinoMode
        val correctLetter = ('A' + q.correctAnswerIndex).toString()
        val correctOption = q.options.getOrElse(q.correctAnswerIndex) { "" }

        val explanation = if (isFil && q.explanationFil.isNotBlank()) q.explanationFil else q.explanation
        val tip = if (isFil && q.safetyTipFil.isNotBlank()) q.safetyTipFil else q.safetyTip

        val summary = if (isFil) {
            "Tanong #${q.id}:\n${q.question}\n\n" +
            "Tamang Sagot: $correctLetter. $correctOption"
        } else {
            "Question #${q.id}:\n${q.question}\n\n" +
            "Correct Answer: $correctLetter. $correctOption"
        }

        return TutorMessage(
            text = summary,
            answerLabel = "Question #${q.id} • ${topic.displayName}",
            explanation = explanation,
            safetyTip = tip,
            topicTag = topic.displayName,
            isStructured = true,
            quickReplies = quickReplies(),
            reference = q.officialReference
        )
    }

    private suspend fun handleQuizAnswer(index: Int): TutorMessage {
        val question = pendingQuestion ?: return fallback()
        val topic = pendingQuestionTopic ?: RoadSafetyTopic.ROAD_COURTESY
        val isCorrect = index == question.correctAnswerIndex
        val isFil = isFilipinoMode

        sessionTotal++
        if (isCorrect) sessionCorrect++

        val chosenText = question.options.getOrNull(index) ?: ""
        val correctText = question.options.getOrNull(question.correctAnswerIndex) ?: ""
        val correctLetter = ('A' + question.correctAnswerIndex).toString()
        val chosenLetter = ('A' + index).toString()

        val answerLabel: String
        val summaryText: String

        // Use the question's specific verified explanation and tip
        val explanationText = if (isFil && question.explanationFil.isNotBlank()) {
            question.explanationFil
        } else if (question.explanation.isNotBlank()) {
            question.explanation
        } else {
            if (isFil) topic.explanationFil else topic.explanation
        }

        val tipText = if (isFil && question.safetyTipFil.isNotBlank()) {
            question.safetyTipFil
        } else if (question.safetyTip.isNotBlank()) {
            question.safetyTip
        } else {
            if (isFil) topic.safetyTipFil else topic.safetyTip
        }

        if (isCorrect) {
            val award = xpManager.awardTutorPracticeAnswer(username, question.question.take(60))
            answerLabel = if (isFil) "✅ Tama! (Opsyon $correctLetter)" else "✅ Correct! (Option $correctLetter)"
            summaryText = if (isFil)
                "Magaling! Napili mo: $chosenLetter. $chosenText (+${award.totalAwarded} XP)${if (award.leveledUp) " 🎉 Level Up sa Level ${award.newLevel}!" else ""}"
            else
                "Great job! You selected: $chosenLetter. $chosenText (+${award.totalAwarded} XP)${if (award.leveledUp) " 🎉 Leveled up to Level ${award.newLevel}!" else ""}"
        } else {
            xpManager.recordMissedTopic(username, topic.name)
            answerLabel = if (isFil) "❌ Mali" else "❌ Incorrect"
            summaryText = if (isFil)
                "Ang napili mo: $chosenLetter. $chosenText\n\nTamang sagot: $correctLetter. $correctText"
            else
                "You selected: $chosenLetter. $chosenText\n\nCorrect answer: $correctLetter. $correctText"
        }

        logInteraction(
            prompt = "[QUIZ-ANSWER] ${question.question.take(80)}",
            response = "$answerLabel $summaryText",
            topic = topic.displayName,
            language = if (isFil) "FIL" else "EN"
        )

        pendingQuestion = null
        pendingQuestionTopic = null
        pendingType = PendingType.NONE
        hintStage = 0

        return TutorMessage(
            text = summaryText,
            answerLabel = answerLabel,
            explanation = explanationText,
            safetyTip = tipText,
            topicTag = topic.displayName,
            isStructured = true,
            quickReplies = quickReplies(),
            reference = question.officialReference
        )
    }

    private fun giveHint(): TutorMessage {
        val q = pendingQuestion
        val topic = pendingQuestionTopic
        if (pendingType != PendingType.QUIZ || q == null || topic == null) {
            return TutorMessage(
                text = if (isFilipinoMode)
                    "Walang aktibong tanong sa kasalukuyan. Gusto mo bang mag-quiz?"
                else
                    "There's no active question right now — want me to quiz you?",
                quickReplies = quickReplies()
            )
        }
        hintStage++
        val isFil = isFilipinoMode
        val tip = if (isFil && q.safetyTipFil.isNotBlank()) q.safetyTipFil else if (q.safetyTip.isNotBlank()) q.safetyTip else topic.safetyTip
        val ref = q.officialReference.ifBlank { topic.displayName }

        val text = when (hintStage) {
            1 -> if (isFil)
                    "💡 Pahiwatig 1 (Tip sa Pagmamaneho):\n$tip"
                 else
                    "💡 Hint 1 (Driving Tip):\n$tip"
            2 -> if (isFil)
                    "💡 Pahiwatig 2 (Batas / Pamantayan):\nAyon sa $ref, laging sundin ang opisyal na patakaran para sa ligtas na pagmamaneho."
                 else
                    "💡 Hint 2 (Traffic Law / Rule):\nUnder $ref, safe defensive driving and traffic discipline always take precedence."
            else -> if (isFil)
                    "Iyan na ang lahat ng pahiwatig. Piliin ang pinakaligtas na aksyon sa mga pagpipilian sa ibaba."
                 else
                    "That's all the hints available. Choose the safest and lawful option from the choices below."
        }
        return TutorMessage(
            text = text,
            topicTag = topic.displayName,
            quickReplies = if (hintStage < 2) listOf(if (isFil) "Pahiwatig" else "Hint") else emptyList(),
            answerOptions = q.options.mapIndexed { i, opt -> "${'A' + i}. $opt" },
            reference = q.officialReference
        )
    }

    // ── Scenario flow ─────────────────────────────────────────────────────────────

    private fun startScenario(): TutorMessage {
        val allScenarios = listOf(MockData.activeScenario) + ChatScenarios.all
        val scenario = allScenarios.filter { it.id != pendingScenario?.id }.ifEmpty { allScenarios }.random()

        pendingScenario = scenario
        pendingType = PendingType.SCENARIO

        val hazardsText = scenario.hazards.joinToString("\n")
        val prefix = if (isFilipinoMode) "Senaryo" else "Scenario"
        return TutorMessage(
            text = "$prefix: ${scenario.description}\n\n$hazardsText\n\n${scenario.prompt}",
            topicTag = RoadSafetyTopic.classify(scenario.title, scenario.hazards).displayName,
            answerOptions = scenario.options.map { "${it.label}: ${it.description}" }
        )
    }

    private suspend fun handleScenarioAnswer(index: Int): TutorMessage {
        val scenario = pendingScenario ?: return fallback()
        val option = scenario.options.getOrNull(index) ?: return fallback()
        val isFil = isFilipinoMode

        val ratingLabel = when {
            option.isCorrect -> if (isFil) "🟢 Ligtas" else "🟢 Safe"
            option.riskLevel.contains("Extreme", ignoreCase = true) -> if (isFil) "🔴 Hindi Ligtas" else "🔴 Unsafe"
            else -> if (isFil) "🟡 Kailangan ng Pagpapabuti" else "🟡 Needs Improvement"
        }

        var xpAwarded = 0
        if (option.isCorrect) {
            val award = xpManager.awardSimulationDecision(username, option.tier, option.aiRecommended, scenario.title)
            xpAwarded = award.totalAwarded
        }

        val recommended = scenario.options.firstOrNull { it.aiRecommended } ?: scenario.options.first { it.isCorrect }
        val principleTopic = RoadSafetyTopic.classify(scenario.title, listOf(scenario.prompt) + scenario.hazards)

        val xpLine = if (xpAwarded > 0) "+$xpAwarded XP"
                     else if (isFil) "Walang XP ngayon — ang pinaka-ligtas na pagpili lamang ang nagbibigay ng XP."
                     else "No XP this time — only the safest choice earns XP."

        val summaryText = buildString {
            append(if (isFil) "Iyong Desisyon: " else "Your Decision: ")
            append("${option.description}\n")
            append(if (isFil) "XP: $xpLine" else "XP: $xpLine")
        }

        val explanationText = buildString {
            append(if (isFil) "Inirerekomendang aksyon: ${recommended.description}\n\n" else "Recommended action: ${recommended.description}\n\n")
            append(option.explanation)
        }

        val tipText = if (isFil) principleTopic.safetyTipFil else principleTopic.safetyTip

        logInteraction(
            prompt = "[SCENARIO-ANSWER] ${scenario.title}",
            response = "$ratingLabel | $summaryText",
            topic = principleTopic.displayName,
            language = if (isFil) "FIL" else "EN"
        )

        pendingScenario = null
        pendingType = PendingType.NONE

        return TutorMessage(
            text = summaryText,
            answerLabel = ratingLabel,
            explanation = explanationText,
            safetyTip = tipText,
            topicTag = principleTopic.displayName,
            isStructured = true,
            quickReplies = quickReplies()
        )
    }

    // ── Progress summary ───────────────────────────────────────────────────────────

    private suspend fun progressSummary(): TutorMessage {
        val progress = xpManager.getProgress(username)
        val history = xpManager.getXpHistory(username, 5)
        val unlockedIds = xpManager.getUnlockedAchievementIds(username)
        val isFil = isFilipinoMode

        val missed = progress.missedTopics.split(",").filter { it.isNotBlank() }
        val weakTopicLine = missed.groupingBy { it }.eachCount().entries
            .maxByOrNull { it.value }
            ?.let { (name, count) -> RoadSafetyTopic.entries.find { it.name == name }?.to(count) }
            ?.let { (topic, count) ->
                if (isFil) "Napansin ko na madalas kang nagkakamali sa ${topic.displayName} ($count beses) — gusto mo bang magsanay?"
                else "You've missed ${topic.displayName} questions $count time(s) recently — want to practice that topic?"
            }
            ?: if (isFil) "Walang kahinaan na nakita sa iyong kasaysayan — magaling!" else "No recent weak spots — nice work!"

        data class Candidate(val title: String, val remaining: Int, val target: Int)
        val candidates = listOfNotNull(
            if ("quiz_veteran" !in unlockedIds) Candidate("Quiz Veteran (10 quizzes)", 10 - progress.quizzesCompleted, 10) else null,
            if ("scenario_specialist" !in unlockedIds) Candidate("Scenario Specialist (5 simulations)", 5 - progress.scenariosCompleted, 5) else null,
            if ("question_master" !in unlockedIds) Candidate("Question Master (100 correct)", 100 - progress.completedQuestionsCount, 100) else null,
            if ("dedication_award" !in unlockedIds) Candidate("Dedication Award (5,000 XP)", 5000 - progress.totalXp, 5000) else null,
            if ("streak_master" !in unlockedIds) Candidate("Streak Master (7-day streak)", 7 - progress.longestStreak, 7) else null
        ).filter { it.remaining > 0 }
        val nearest = candidates.minByOrNull { it.remaining.toFloat() / it.target }
        val achievementLine = nearest?.let {
            if (isFil) "Malapit ka na sa \"${it.title}\" — ${it.remaining} pa ang kailangan."
            else "You're getting close to \"${it.title}\" — ${it.remaining} to go."
        } ?: ""

        val recentLine = if (history.isNotEmpty()) {
            val prefix = if (isFil) "Kamakailan: " else "Recent activity: "
            prefix + history.take(3).joinToString("; ") { "${it.activityName} (+${it.totalAwarded} XP)" }
        } else ""

        val levelName = GamificationConstants.getLevelName(progress.currentLevel)
        val text = buildString {
            if (isFil) {
                append("Ikaw ay Level ${progress.currentLevel} ($levelName) ")
                append("na may ${progress.totalXp} kabuuang XP at ${progress.currentStreak}-araw na streak.\n\n")
            } else {
                append("You're Level ${progress.currentLevel} ($levelName) ")
                append("with ${progress.totalXp} total XP and a ${progress.currentStreak}-day streak.\n\n")
            }
            append(weakTopicLine)
            if (achievementLine.isNotEmpty()) append("\n\n$achievementLine")
            if (recentLine.isNotEmpty()) append("\n\n$recentLine")
        }

        logInteraction("[PROGRESS-QUERY]", text.take(300), "Progress", if (isFil) "FIL" else "EN")

        return TutorMessage(text = text, quickReplies = quickReplies())
    }

    // ── Direct Road Safety FAQ & Question Intelligence ───────────────────────────

    private fun isDirectRuleFaq(t: String): String? = when {
        t.contains("yellow line") || t.contains("dilaw na linya") || t.contains("solid yellow") || t.contains("double yellow") || t.contains("broken line") || t.contains("putol na linya") -> "YELLOW_LINES"
        t.contains("yellow box") || t.contains("box junction") -> "YELLOW_BOX"
        t.contains("blinking red") || t.contains("flashing red") || t.contains("kumikislap na pula") -> "FLASHING_RED"
        t.contains("blinking yellow") || t.contains("flashing yellow") || t.contains("kumikislap na dilaw") -> "FLASHING_YELLOW"
        t.contains("stop sign") -> "STOP_SIGN"
        t.contains("give way") || t.contains("yield") -> "GIVE_WAY"
        t.contains("3 second") || t.contains("3-second") || t.contains("three second") || t.contains("following distance") || t.contains("distansya") -> "THREE_SECOND_RULE"
        t.contains("roundabout") || t.contains("rotunda") || t.contains("rotonda") -> "ROUNDABOUT"
        t.contains("ra 4136") || t.contains("r.a. 4136") || t.contains("4136") || t.contains("batas trapiko") -> "RA_4136"
        t.contains("ra 10586") || t.contains("10586") || t.contains("drunk") || t.contains("lasing") || t.contains("alcohol") -> "RA_10586"
        t.contains("ra 10913") || t.contains("10913") || t.contains("distract") || t.contains("texting") || t.contains("cellphone") || t.contains("telepono") -> "RA_10913"
        t.contains("ra 8750") || t.contains("8750") || t.contains("seatbelt") || t.contains("seat belt") -> "RA_8750"
        t.contains("speed limit") || t.contains("limitasyon sa bilis") -> "SPEED_LIMIT"
        t.contains("passing score") || t.contains("passing mark") || t.contains("pasa sa exam") || t.contains("pagsusulit sa lto") -> "PASSING_SCORE"
        t.contains("student permit") -> "STUDENT_PERMIT"
        t.contains("turn right on red") || t.contains("kanan sa pulang ilaw") -> "TURN_RIGHT_ON_RED"
        t.contains("early warning") || t.contains("ewd") -> "EWD"
        t.contains("expressway") || t.contains("tollway") || t.contains("skyway") || t.contains("nlex") || t.contains("slex") -> "EXPRESSWAY"
        t.contains("parking") || t.contains("parada") || t.contains("yellow curb") || t.contains("fire hydrant") -> "PARKING"
        else -> null
    }

    private fun answerDirectRuleFaq(key: String): TutorMessage {
        val isFil = isFilipinoMode
        return when (key) {
            "YELLOW_LINES" -> TutorMessage(
                text = if (isFil) "Mga Panuntunan sa Dilaw at Puting Linya sa Kalsada:" else "Pavement Markings Guide (Yellow & White Lines):",
                answerLabel = "Road Markings • Pavement Rules",
                explanation = if (isFil)
                    "• Solid Yellow Center Line: Bawal lumampas (no overtaking) mula sa magkabilang direksyon. Ipinapahiwatig nito na mapanganib ang visibility sa unahan.\n" +
                    "• Double Solid Yellow Line: Mahigpit na bawal tumawid o mag-overtake kailanman.\n" +
                    "• Broken White Line: Pinapayagan ang paglipat ng linya at pag-overtake kapag malinaw at ligtas ang kalsada.\n" +
                    "• Solid White Line: Manatili sa sariling linya (lane keeping); huwag lumipat lalo na malapit sa interseksyon o tulay."
                else
                    "• Solid Yellow Center Line: Strictly NO overtaking or crossing from either direction. Indicates hazardous or limited forward visibility.\n" +
                    "• Double Solid Yellow Line: Absolute prohibition against overtaking or crossing at all times.\n" +
                    "• Broken White Line: Lane changing and overtaking permitted when the way forward is clear and safe.\n" +
                    "• Solid White Line: Discourages lane changes; drivers must stay within their lane, especially approaching junctions or tunnels.",
                safetyTip = if (isFil) "Huwag kailanman mag-overtake kapag may solid yellow line — hindi mo kita ang paparating na sasakyan." else "Never overtake over a solid yellow line — oncoming traffic cannot be seen in time to prevent a head-on collision.",
                topicTag = "Road Markings",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DPWH Highway Safety Standards / R.A. 4136"
            )
            "YELLOW_BOX" -> TutorMessage(
                text = if (isFil) "Panuntunan sa Yellow Box Junction sa Interseksyon:" else "Yellow Box Junction Rules at Intersections:",
                answerLabel = "Yellow Box Junction • Intersection Law",
                explanation = if (isFil)
                    "• Bawal pumasok sa loob ng yellow box junction kung hindi mo magagawang makalabas nang buo sa kabilang dako.\n" +
                    "• Kahit berde (green) ang ilaw, huwag pumasok kung may trapiko sa unahan na magdudulot ng iyong paghinto sa loob ng kahon.\n" +
                    "• Ang pagharang sa yellow box ay nagdudulot ng gridlock at may karampatang multa."
                else
                    "• Do NOT enter the yellow box junction unless your exit lane is completely clear so you can exit without stopping.\n" +
                    "• Even if the traffic light is green, do NOT enter if traffic ahead will trap you inside the yellow grid.\n" +
                    "• Blocking the yellow box causes massive intersection gridlock and constitutes a traffic violation.",
                safetyTip = if (isFil) "Maghintay bago ang stop line hanggang lumuwag ang exit bago pumasok sa interseksyon." else "Wait before the stop line until your exit is clearly open before driving across the junction.",
                topicTag = "Right-of-Way",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DPWH Road Marking Standards / R.A. 4136"
            )
            "FLASHING_RED" -> TutorMessage(
                text = if (isFil) "Ibig Sabihin ng Kumikislap na Pulang Ilaw (Flashing Red):" else "Meaning of a Flashing Red Traffic Light:",
                answerLabel = "Traffic Signals • Flashing Red Light",
                explanation = if (isFil)
                    "• Ituring ang kumikislap na pulang ilaw bilang isang STOP sign.\n" +
                    "• Ganap na huminto (full stop) bago ang stop line o pedestrian lane.\n" +
                    "• Magbigay-daan sa mga tumatawid na tao at mga sasakyang nasa interseksyon na.\n" +
                    "• Magpatuloy lamang kapag lubos nang ligtas at malinaw ang daan."
                else
                    "• Treat a flashing red light exactly like a STOP sign.\n" +
                    "• Come to a full, complete halt before the stop line or crosswalk.\n" +
                    "• Yield the right-of-way to all pedestrians and approaching vehicles.\n" +
                    "• Proceed only when the intersection is entirely clear and safe.",
                safetyTip = if (isFil) "Huwag magsagawa ng 'rolling stop'. Ihinto ang gulong, lumingon sa kaliwa-kanan-kaliwa, saka magpatuloy." else "Never perform a rolling stop. Bring the vehicle to a complete standstill and look left-right-left before entering.",
                topicTag = "Traffic Signals",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "R.A. 4136 Sec. 42 / DPWH Road Signs Manual"
            )
            "FLASHING_YELLOW" -> TutorMessage(
                text = if (isFil) "Ibig Sabihin ng Kumikislap na Dilaw na Ilaw (Flashing Yellow):" else "Meaning of a Flashing Yellow Traffic Light:",
                answerLabel = "Traffic Signals • Flashing Yellow Light",
                explanation = if (isFil)
                    "• Ang kumikislap na dilaw na ilaw ay nangangahulugang: Magbagal at magpatuloy nang may pag-iingat (slow down and proceed with caution).\n" +
                    "• Hindi kailangang ganap na huminto maliban kung may tumatawid o may ibang sasakyan sa interseksyon.\n" +
                    "• Maging alerto sa mga posibleng panganib o biglaang pagtawid."
                else
                    "• A flashing yellow light means: Slow down and proceed through the intersection with caution.\n" +
                    "• You do NOT need to bring your vehicle to a complete stop unless pedestrians or cross-traffic are present.\n" +
                    "• Scan the intersection actively and be prepared to stop if a hazard develops.",
                safetyTip = if (isFil) "Bawasan ang bilis at ilagay ang paa sa preno (cover brake) habang tumatawid sa kumikislap na dilaw." else "Cover your brake pedal as you cross the intersection so you can stop instantly if someone cuts across.",
                topicTag = "Traffic Signals",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DPWH Road Signs and Pavement Markings Manual"
            )
            "STOP_SIGN" -> TutorMessage(
                text = if (isFil) "Panuntunan sa STOP Sign (Pulang Octagon):" else "Mandatory Rules for STOP Signs (Red Octagon):",
                answerLabel = "Regulatory Signs • STOP Sign",
                explanation = if (isFil)
                    "• Ang octagonal na pulang STOP sign ay legal na nag-aatas sa bawat drayber na ganap na huminto (complete stop) sa stop line bago ang tawiran.\n" +
                    "• Mahigpit na bawal ang 'rolling stop' (pagbagal lamang nang hindi ganap na humihinto ang gulong).\n" +
                    "• Pagkatapos huminto, suriin ang trapiko mula kaliwa at kanan, at magpatuloy lamang kapag ligtas na."
                else
                    "• An octagonal red STOP sign legally mandates every driver to come to a full, complete halt at the stop line before proceeding.\n" +
                    "• A 'rolling stop' is strictly illegal and dangerous.\n" +
                    "• After coming to a dead stop, scan left, right, and left again, yielding to all cross traffic before proceeding.",
                safetyTip = if (isFil) "Siguraduhing tumigil nang 2-3 segundo upang masuri ang lahat ng blind spots bago magpatuloy." else "Ensure tires come to a zero-speed standstill for at least 2 full seconds to properly scan blind spots.",
                topicTag = "Traffic Signs",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "R.A. 4136 Sec. 42 / DPWH Standards"
            )
            "GIVE_WAY" -> TutorMessage(
                text = if (isFil) "Panuntunan sa GIVE WAY / YIELD Sign (Baligtad na Triangulo):" else "Rules for GIVE WAY / YIELD Sign (Inverted Triangle):",
                answerLabel = "Regulatory Signs • GIVE WAY / YIELD",
                explanation = if (isFil)
                    "• Ang GIVE WAY (Yield) sign ay nag-aatas sa drayber na magbagal at magbigay-daan sa lahat ng sasakyan sa pangunahing kalsada.\n" +
                    "• Hindi kailangang ganap na huminto kung walang sasakyan o tao, ngunit dapat huminto kung kinakailangan upang maiwasan ang aksidente."
                else
                    "• An inverted triangle GIVE WAY (Yield) sign requires you to slow down and yield the right of way to vehicles on the through/major road.\n" +
                    "• You are not required to come to a complete stop if the road is clear, but you must stop if necessary to let other vehicles pass.",
                safetyTip = if (isFil) "Huwag ipilit pumasok kung may paparating na mabilis na sasakyan — maghintay ng ligtas na puwang." else "Never force your vehicle into oncoming flow — wait for a comfortable gap before merging.",
                topicTag = "Right-of-Way",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DPWH Highway Safety Standards"
            )
            "THREE_SECOND_RULE" -> TutorMessage(
                text = if (isFil) "Ang 3-Second Following Distance Rule:" else "The 3-Second Following Distance Rule:",
                answerLabel = "Defensive Driving • Safe Following Distance",
                explanation = if (isFil)
                    "• Pumili ng nakatayong palatandaan (poste, puno, o sign) na daraanan ng sasakyan sa unahan mo.\n" +
                    "• Simulang magbilang: 'one thousand one, one thousand two, one thousand three.'\n" +
                    "• Hindi ka dapat makarating sa palatandaan bago matapos ang tatlong segundo.\n" +
                    "• Doblehin hanggang 6 na segundo kapag umuulan, basa ang kalsada, o gabi."
                else
                    "• Pick a stationary marker (signpost, overpass, or tree) as the vehicle ahead passes it.\n" +
                    "• Count: 'one thousand one, one thousand two, one thousand three.'\n" +
                    "• Your vehicle should NOT reach the marker before you finish counting.\n" +
                    "• Double this gap to 5–6 seconds during heavy rain, wet roads, or poor visibility.",
                safetyTip = if (isFil) "Ang pagtutok (tailgating) ang #1 sanhi ng rear-end collision. Laging magpanatili ng space cushion." else "Tailgating is the leading cause of rear-end crashes. Always keep a buffer zone around your vehicle.",
                topicTag = "Following Distance",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "LTO Frontline Driver's Manual Vol. 1"
            )
            "ROUNDABOUT" -> TutorMessage(
                text = if (isFil) "Mga Panuntunan sa Roundabout / Rotunda sa Pilipinas:" else "Roundabout / Rotunda Right-of-Way Rules in the Philippines:",
                answerLabel = "Right-of-Way • Roundabouts / Rotunda",
                explanation = if (isFil)
                    "• Ang mga sasakyang nasa LOOB na ng rotunda ang may karapatang mauna (right of way).\n" +
                    "• Ang mga sasakyang papasok pa lamang sa rotunda ay kailangang magbagal at magbigay-daan sa trapiko sa loob.\n" +
                    "• Mag-signal kapag papasok at papalabas ng rotunda upang malaman ng ibang drayber ang iyong patutunguhan."
                else
                    "• Vehicles already circulating INSIDE the roundabout have legal right-of-way over vehicles entering.\n" +
                    "• Vehicles approaching the roundabout must slow down, yield, and wait for a safe gap in circulating traffic.\n" +
                    "• Always indicate your intentions using turn signals when entering and before taking your exit.",
                safetyTip = if (isFil) "Huwag biglang sumingit sa rotunda — maghintay ng malinaw na puwang sa kaliwa." else "Never cut into circulating traffic. Yield to vehicles coming from your left inside the circle.",
                topicTag = "Right-of-Way",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DPWH Road Guidelines / R.A. 4136"
            )
            "RA_4136" -> TutorMessage(
                text = if (isFil) "R.A. 4136 — Land Transportation and Traffic Code of the Philippines:" else "R.A. 4136 — Land Transportation and Traffic Code of the Philippines:",
                answerLabel = "Traffic Law • Republic Act 4136",
                explanation = if (isFil)
                    "• Ang R.A. 4136 ang pangunahing batas trapiko ng Pilipinas na nagtatakda ng mga alituntunin sa:\n" +
                    "  - Rehistro ng sasakyan at lisensya sa pagmamaneho\n" +
                    "  - Karapatan sa daan (Right of way) sa mga interseksyon\n" +
                    "  - Limitasyon sa bilis (Speed limits) sa iba't ibang kalsada\n" +
                    "  - Pag-overtake, pagliko, at pagparada"
                else
                    "• R.A. 4136 is the fundamental traffic code of the Philippines enacted in 1964, establishing:\n" +
                    "  - Motor vehicle registration and driver licensing systems\n" +
                    "  - Rules on right-of-way at uncontrolled intersections (vehicle on the right goes first)\n" +
                    "  - Speed limits by road classification (school zones, municipal streets, highways)\n" +
                    "  - Rules on overtaking, turning, and parking prohibitions",
                safetyTip = if (isFil) "Lahat ng pagsusulit sa LTO ay nakabatay sa mga prinsipyo ng R.A. 4136." else "All official LTO driver examinations are grounded in the core principles of R.A. 4136.",
                topicTag = "Philippine Traffic Laws",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "Republic Act No. 4136"
            )
            "RA_10586" -> TutorMessage(
                text = if (isFil) "R.A. 10586 — Anti-Drunk and Drugged Driving Act of 2013:" else "R.A. 10586 — Anti-Drunk and Drugged Driving Act of 2013:",
                answerLabel = "Traffic Law • Anti-Drunk Driving",
                explanation = if (isFil)
                    "• Ipinagbabawal ang pagmamaneho sa ilalim ng impluwensya ng alak o droga.\n" +
                    "• Zero-tolerance (0.00% BAC) para sa mga drayber ng pampublikong sasakyan (PUV) at mga propesyonal na lisensya.\n" +
                    "• Hanggang 0.05% BAC para sa mga pribadong drayber.\n" +
                    "• Ang pagtanggi sa Field Sobriety Test o Breath Analyzer ay magreresulta sa agarang kumpiskasyon ng lisensya."
                else
                    "• Strictly prohibits driving under the influence of alcohol or dangerous drugs.\n" +
                    "• Zero-tolerance (0.00% BAC) for all public utility vehicles (PUVs), commercial trucks, and professional drivers.\n" +
                    "• 0.05% maximum BAC for private non-commercial drivers.\n" +
                    "• Refusing Field Sobriety or Breath Analyzer tests leads to automatic license confiscation and penalties.",
                safetyTip = if (isFil) "Kung uminom ng kahit kaunting alak, huwag nang magmaneho — kumuha ng ride o designated driver." else "If you drink any amount of alcohol, do not drive. Appoint a designated driver or use rideshare.",
                topicTag = "Philippine Traffic Laws",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "Republic Act No. 10586"
            )
            "RA_10913" -> TutorMessage(
                text = if (isFil) "R.A. 10913 — Anti-Distracted Driving Act:" else "R.A. 10913 — Anti-Distracted Driving Act:",
                answerLabel = "Traffic Law • Anti-Distracted Driving",
                explanation = if (isFil)
                    "• Bawal humawak at gumamit ng mobile phone o electronic gadget habang nagmamaneho, kahit pansamantalang nakatigil sa pulang ilaw.\n" +
                    "• Pinapayagan ang hands-free mode kung ang telepono ay nakalagay sa dashboard nang hindi humaharang sa paningin ng drayber.\n" +
                    "• May exemption lamang para sa emergency calls sa pulis, ospital, o bombero."
                else
                    "• Prohibits holding or operating mobile phones or electronic gadgets while driving, even when momentarily stopped at red lights.\n" +
                    "• Hands-free use is permitted only if the gadget does not obstruct the driver's direct line of sight.\n" +
                    "• Exemptions apply only to genuine emergency calls (calling police, fire, or hospital services).",
                safetyTip = if (isFil) "Itabi muna nang ligtas ang sasakyan kung kailangang sumagot sa tawag o magbasa ng mensahe." else "Pull completely and safely off the roadway before answering urgent messages or calls.",
                topicTag = "Philippine Traffic Laws",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "Republic Act No. 10913"
            )
            "RA_8750" -> TutorMessage(
                text = if (isFil) "R.A. 8750 — Seat Belts Use Act of 1999:" else "R.A. 8750 — Seat Belts Use Act of 1999:",
                answerLabel = "Traffic Law • Seat Belts Use Act",
                explanation = if (isFil)
                    "• Sapilitan ang pagsusuot ng seat belt para sa drayber at pasahero sa unahang upuan sa lahat ng oras habang umaandar.\n" +
                    "• Mahigpit na ipinagbabawal ang pagpaupo ng mga bata edad 6 pababa sa unahang upuan ng sasakyan."
                else
                    "• Mandates driver and front-seat passengers to wear seat belts at all times while the vehicle is in motion.\n" +
                    "• Children aged 6 and below are strictly prohibited from sitting in the front passenger seat.",
                safetyTip = if (isFil) "I-click ang seatbelt bago pa man simulan ang makina. Ito ang pinakamabisang proteksyon sa banggaan." else "Click your seatbelt before starting the engine. It is the single most effective crash lifesaver.",
                topicTag = "Philippine Traffic Laws",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "Republic Act No. 8750"
            )
            "SPEED_LIMIT" -> TutorMessage(
                text = if (isFil) "Pangkalahatang Limitasyon sa Bilis (Speed Limits) sa Pilipinas:" else "General Speed Limits in the Philippines under R.A. 4136:",
                answerLabel = "Speed Management • Legal Limits",
                explanation = if (isFil)
                    "• Residential at School Zones: 20–30 km/h\n" +
                    "• Mga Kalsada sa Lungsod / Bayan (City/Municipal): 30–50 km/h\n" +
                    "• Pambansang Lansangan (National Highways): 80 km/h\n" +
                    "• Expressways (NLEX, SLEX, Skyway): 60 km/h minimum, 100 km/h maximum (80 km/h sa bus/trak)"
                else
                    "• Residential and School Zones: 20–30 km/h\n" +
                    "• City and Municipal Streets: 30–50 km/h\n" +
                    "• National Open Highways: 80 km/h\n" +
                    "• Expressways (NLEX, SLEX, SCTEX, Skyway): Minimum 60 km/h, Maximum 100 km/h for cars (80 km/h for trucks/buses)",
                safetyTip = if (isFil) "Ang speed limit ay para sa magandang panahon lamang — magbagal kapag umuulan o madulas ang daan." else "Speed limits apply to ideal conditions. Reduce speed significantly in rain, fog, or darkness.",
                topicTag = "Speed Management",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "R.A. 4136 Sec. 35 / DPWH Guidelines"
            )
            "PASSING_SCORE" -> TutorMessage(
                text = if (isFil) "Passing Score sa LTO Driver's License Written Exam:" else "Passing Score Requirements for the LTO Driver's License Exam:",
                answerLabel = "LTO Examination • Passing Requirements",
                explanation = if (isFil)
                    "• Non-Professional License: 48 sa 60 na tanong (80% passing mark)\n" +
                    "• Professional License: 48 sa 60 na tanong (80% passing mark)\n" +
                    "• Conductor's License: 32 sa 40 na tanong (80% passing mark)\n\n" +
                    "Ang 60 tanong ay sumusubok sa mga senyas sa daan, karapatan sa daan (right-of-way), at ligtas na pagmamaneho."
                else
                    "• Non-Professional Driver's License: 48 out of 60 correct answers (80% passing mark)\n" +
                    "• Professional Driver's License: 48 out of 60 correct answers (80% passing mark)\n" +
                    "• Conductor's License: 32 out of 40 correct answers (80% passing mark)\n\n" +
                    "The 60 questions evaluate road signs, right-of-way rules, and practical driving scenarios.",
                safetyTip = if (isFil) "Mag-ensayo sa lahat ng Easy, Medium, at Hard quiz sa app na ito upang makamit ang 100% kahandaan." else "Practice all Easy, Medium, and Hard quizzes in this app to ensure mastery before taking the exam.",
                topicTag = "LTO Licensing",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "LTO Driver's Licensing Examination Manual"
            )
            "STUDENT_PERMIT" -> TutorMessage(
                text = if (isFil) "Mga Panuntunan sa LTO Student Permit:" else "Rules and Restrictions for LTO Student Permits:",
                answerLabel = "LTO Licensing • Student Permit",
                explanation = if (isFil)
                    "• Ang Student Permit ay may bisa ng isang (1) taon mula sa araw ng pagkakaloob.\n" +
                    "• Mahigpit na ipinagbabawal na magmaneho nang mag-isa — kailangang may kasamang lisensyadong drayber (Non-Pro o Pro) na may hawak na kaukulang restriction code para sa sasakyan.\n" +
                    "• Maaaring mag-apply para sa Non-Pro license pagkalipas ng 1 buwan (30 araw) mula nang makuha ang student permit."
                else
                    "• A Student Permit is valid for one (1) year from the date of issue.\n" +
                    "• You may NOT drive alone — you must always be accompanied by a duly licensed driver (Non-Pro or Pro) authorized for that vehicle class.\n" +
                    "• You may apply for a Non-Professional Driver's License after one (1) month (30 days) of holding a valid permit.",
                safetyTip = if (isFil) "Laging dalhin ang orihinal na Student Permit at resibo kapag nagmamaneho sa pagsasanay." else "Always carry your physical permit and official receipt whenever driving during training.",
                topicTag = "LTO Licensing",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "LTO Administrative Order No. 2021-039"
            )
            "TURN_RIGHT_ON_RED" -> TutorMessage(
                text = if (isFil) "Panuntunan sa Pagliko sa Kanan sa Pulang Ilaw (Turn Right on Red):" else "Rules for Turning Right on Red in the Philippines:",
                answerLabel = "Traffic Rules • Turn Right on Red",
                explanation = if (isFil)
                    "• Sa Pilipinas, HINDI awtomatikong pinapayagan ang pagliko sa kanan sa pulang ilaw.\n" +
                    "• Pinapayagan lamang ito kung may nakapaskil na opisyal na sign: 'Turn Right on Red Signal With Care'.\n" +
                    "• Bago lumiko, dapat ganap na huminto, magbigay-daan sa lahat ng pedestrian sa tawiran, at magpatuloy lamang kapag walang parating na sasakyan."
                else
                    "• In the Philippines, turning right on a red traffic light is NOT automatically allowed.\n" +
                    "• It is permitted ONLY when there is an official posted sign stating 'Turn Right on Red Signal With Care'.\n" +
                    "• You must come to a full stop, yield to all pedestrians and through traffic, then proceed when safe.",
                safetyTip = if (isFil) "Kung walang 'Turn Right on Red' sign, maghintay hanggang maging berde ang ilaw o berdeng arrow." else "If there is no explicit sign allowing right turn on red, you must wait until the light or arrow turns green.",
                topicTag = "Traffic Signals",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DPWH Road Guidelines / R.A. 4136"
            )
            "EWD" -> TutorMessage(
                text = if (isFil) "Panuntunan sa Early Warning Device (EWD):" else "Rules for Early Warning Devices (EWD):",
                answerLabel = "Vehicle Safety • Early Warning Device",
                explanation = if (isFil)
                    "• Ang EWD ay binubuo ng dalawang reflective triangles (isang dilaw at isang pula) alinsunod sa Letter of Instruction (LOI) 229.\n" +
                    "• Kapag nasiraan sa kalsada o highway, ilagay ang EWD 50 hanggang 100 metro sa likod at unahan ng sasakyan.\n" +
                    "• I-on din ang hazard warning lights upang mabigyan ng maagang babala ang mga paparating na sasakyan."
                else
                    "• Early Warning Devices consist of two triangular reflective markers (one red, one yellow) required by LOI 229.\n" +
                    "• In case of emergency breakdown or parking on the road shoulder, place them 50 to 100 meters behind and ahead of the vehicle.\n" +
                    "• Activate hazard warning flashers immediately to alert high-speed approaching traffic.",
                safetyTip = if (isFil) "Magsuot ng reflective vest at huwag tumayo sa likod ng sirang sasakyan habang naghihintay ng tow." else "Never stand between a disabled vehicle and oncoming traffic while waiting for assistance.",
                topicTag = "Emergency Protocols",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "Letter of Instruction No. 229 / R.A. 4136"
            )
            "EXPRESSWAY" -> TutorMessage(
                text = if (isFil) "Mga Panuntunan sa Expressway (NLEX, SLEX, Skyway):" else "Expressway Rules & Regulations (NLEX, SLEX, Skyway):",
                answerLabel = "Expressway Rules • Tollways",
                explanation = if (isFil)
                    "• Bilis: Minimum 60 km/h; Maximum 100 km/h (80 km/h para sa trak at bus).\n" +
                    "• Lane Discipline: Manatili sa kanang mga linya. Ang pinakakaliwang linya ay para lamang sa pag-overtake, hindi sa tuloy-tuloy na pagtakbo.\n" +
                    "• Motorsiklo: Tanging 400cc pataas lamang ang pinapayagan.\n" +
                    "• Bawal huminto sa shoulder maliban kung emergency breakdown."
                else
                    "• Speed: Minimum 60 km/h; Maximum 100 km/h for cars (80 km/h for trucks and buses).\n" +
                    "• Lane Discipline: Keep right except when passing. The extreme left lane is an overtaking lane, not a cruising lane.\n" +
                    "• Motorcycles: Only motorcycles with 400cc engine displacement and above are permitted.\n" +
                    "• Shoulder Parking: Strictly prohibited except for genuine emergency breakdowns.",
                safetyTip = if (isFil) "Panatilihin ang 4 na segundong distansya sa 100 km/h upang may sapat na oras mag-brake." else "Maintain at least 4 seconds following distance at 100 km/h to allow sufficient stopping room.",
                topicTag = "Expressway Rules",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "DOTr / TRB Expressway Regulations"
            )
            "PARKING" -> TutorMessage(
                text = if (isFil) "Mga Lugar Kung Saan Bawal Pumarada o Huminto (R.A. 4136):" else "Prohibited Parking and Stopping Zones under R.A. 4136:",
                answerLabel = "Parking & Stopping • Legal Restrictions",
                explanation = if (isFil)
                    "• Sa loob ng interseksyon o sa tawiran ng tao (crosswalk).\n" +
                    "• Sa loob ng 6 na metro (20 talampakan) mula sa kanto o interseksyon.\n" +
                    "• Sa loob ng 4 na metro (13 talampakan) mula sa fire hydrant.\n" +
                    "• Sa tapat ng private driveway o labasan ng bahay o gusali.\n" +
                    "• Sa ibabaw ng tulay, loob ng tunnel, o sa mga kurbada kung saan limitado ang paningin.\n" +
                    "• Sa mga gilid ng kalsada na may solid yellow curb marking o 'No Parking' sign."
                else
                    "• Within an intersection or marked pedestrian crosswalk.\n" +
                    "• Within 6 meters (20 feet) of an intersection or curb corner.\n" +
                    "• Within 4 meters (13 feet) of a fire hydrant.\n" +
                    "• In front of a private driveway or vehicular gate.\n" +
                    "• On bridges, inside tunnels, or on blind curves.\n" +
                    "• Alongside solid yellow curb markings or official 'No Parking' signs.",
                safetyTip = if (isFil) "Huwag kailanman harangan ang fire hydrant kahit saglit — kailangan ito sa panahon ng sunog." else "Never block a fire hydrant even for a minute — emergency fire access cannot be delayed.",
                topicTag = "Parking Restrictions",
                isStructured = true,
                quickReplies = quickReplies(),
                reference = "R.A. 4136 Sec. 46"
            )
            else -> fallback()
        }
    }

    // ── Topic Q&A ─────────────────────────────────────────────────────────────────

    private fun topicLookup(text: String): TutorMessage? {
        val topic = RoadSafetyTopic.entries.firstOrNull { candidate ->
            text.contains(candidate.displayName.lowercase()) ||
            candidate.keywords.any { text.contains(it) }
        } ?: return null

        val isFil = isFilipinoMode
        val summaryText = if (isFil)
            "Narito ang impormasyon tungkol sa ${topic.displayName}:"
        else
            "Here's what you need to know about ${topic.displayName}:"

        logInteraction(
            prompt = text,
            response = (if (isFil) topic.explanationFil else topic.explanation).take(300),
            topic = topic.displayName,
            language = if (isFil) "FIL" else "EN"
        )

        return TutorMessage(
            text = summaryText,
            answerLabel = topic.displayName,
            explanation = if (isFil) topic.explanationFil else topic.explanation,
            safetyTip = if (isFil) topic.safetyTipFil else topic.safetyTip,
            topicTag = topic.displayName,
            isStructured = true,
            quickReplies = quickReplies()
        )
    }

    private fun listTopics(): TutorMessage {
        val isFil = isFilipinoMode
        val names = RoadSafetyTopic.entries.map { it.displayName }
        val prompt = if (isFil) "Sige — alin sa mga paksang ito ang gusto mong ipaliwanag?"
                     else "Sure — which topic would you like explained?"
        return TutorMessage(
            text = "$prompt\n\n" + names.joinToString("\n") { "• $it" },
            quickReplies = names.take(8)
        )
    }

    // ── Helpers ───────────────────────────────────────────────────────────────────

    private fun quickReplies() = if (isFilipinoMode) QUICK_REPLIES_FIL else QUICK_REPLIES_EN

    /**
     * Fire-and-forget Firestore sync for every AI interaction.
     * The Admin Web panel reads from `ai_interactions` to display the real-time feed.
     */
    private fun logInteraction(
        prompt: String,
        response: String,
        topic: String,
        language: String
    ) {
        try {
            syncManager.syncAiInteraction(
                userId = username,
                prompt = prompt,
                response = response,
                topic = topic,
                language = language
            )
        } catch (_: Exception) {
            // Logging is non-critical — never crash the UI thread
        }
    }
}
