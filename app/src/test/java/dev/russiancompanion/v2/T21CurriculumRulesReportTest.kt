package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.V2AssessmentDiagnostics
import dev.russiancompanion.v2.curriculum.V2DesignDiagnostics
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2Session
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.V2TypedAnswerKey
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class T21CurriculumRulesReportTest {
    private val rules = listOf(
        V2AssessmentDiagnostics.SEQUENCE_DISCLOSURE,
        V2DesignDiagnostics.GUIDED_CHECK_DUPLICATE,
        V2DesignDiagnostics.ITEM_REUSED_ACROSS_STEPS,
    )

    @Test fun reportPerUnitCounts() {
        val signals = V2AssessmentDiagnostics.packetRules(pack).groupBy { it.unit }
        assertEquals((1..30).toList(), pack.units.map { it.number })
        for (unit in pack.units) {
            val findings = signals[unit.number].orEmpty()
            val counts = rules.map { rule -> findings.count { it.rule == rule } }
            println("T21 Unit ${unit.number}: ${counts.joinToString("/")}")
            findings.forEach { println("  ${it.rule} ${it.entityIds.joinToString()} ${it.field} ${it.explanation}") }
        }
    }

    @Test fun phaseAOnlySelectsFindingsInUnitsOneThroughFifteen() {
        val signals = V2AssessmentDiagnostics.packetRules(pack)
        assertTrue(signals.any { (it.unit ?: 0) in 16..30 })
        assertEquals(signals.filter { (it.unit ?: 0) in 1..15 }, V2AssessmentDiagnostics.enforcedPacketRules(pack))
    }

    @Test fun sharedOptionsOnlyDiscloseTypedKeysWhilePromptsAndCuesCanDiscloseAnyKey() {
        val template = pack.items.first()
        val first = template.copy(id = "first", kind = "FORM_SELECTION", prompt = "Prompt key", promptLetter = "Cue key",
            promptLetterRole = "CUE", options = listOf("Option key", "First key"), answer = "First key", feedback = "Feedback key")
        fun choice(id: String, key: String) = first.copy(id = id, prompt = "Choose the right form", promptLetter = null,
            options = listOf(key, "Another answer"), answer = key, feedback = "Compare the examples.")
        fun typed(id: String, key: String) = choice(id, key).copy(kind = "TYPED_FORM", options = emptyList(),
            typedAnswerKey = V2TypedAnswerKey("key-$id", 1, listOf(key)))
        val items = listOf(first, choice("shared-option", "Option key"), choice("from-prompt", "prompt key"),
            choice("from-cue", "Cue key"), choice("closed-feedback", "Feedback key"),
            typed("typed-feedback", "Feedback key"), typed("typed-option", "Option key"))
        val step = V2Step("check", "CHECK", "Fixture", "Apply the pattern.", itemIds = items.map { it.id })
        val unit = pack.units.first().copy(objectives = emptyList(),
            sessions = listOf(V2Session("session", "Fixture", 1, steps = listOf(step))))
        val fixture = pack.copy(units = listOf(unit), items = items)
        assertEquals(listOf("from-prompt", "from-cue", "typed-feedback", "typed-option"),
            V2AssessmentDiagnostics.sequenceDisclosures(fixture).flatMap { it.entityIds })
    }

    companion object {
        private val pack by lazy {
            val asset = "app/src/main/assets/content/v2-curriculum.json"
            V2PackLoader.parse(sequenceOf(File(asset), File("..", asset)).first(File::isFile).readText())
        }
    }
}

/** Keep the frozen review rows while applying the approved T21 learner wording. */
internal fun t21FactWording(text: String): String = text
    .replace("the supplied ", "the ")
    .replace("The supplied ", "The ")
    .replace("these supplied ", "these ")
    .replace("this supplied ", "this ")
    .replace("11 through19", "11 through 19")
    .replace("11-through14", "11 through 14")
    .replace("kopeks", "kopecks")
    .replace("Kopeks", "Kopecks")

/** T21-FIX (D90): these exact review rows belonged to removed or replaced learner text. */
internal fun t21RetiredFact(owner: String, sentence: String): Boolean = when (owner) {
    "u7-i-manner-1", "u7-g-adverb-invariance-0", "u7-i-adverb-invariance-1", "u7-i-adverb-invariance-2" -> true
    "u7-st-rem-adverb-invariance" -> sentence in setOf(
        "Adverbs do not decline or conjugate: they do not change for case, gender or number agreement.",
        "This grammatical invariance does not mean that comparative forms cannot exist.",
    )
    "u8-st-rem-plural" -> sentence in setOf(
        "In the selected table sense, the plural refers to tables.",
        "Use this taught pair for the item.",
    )
    else -> false
}
