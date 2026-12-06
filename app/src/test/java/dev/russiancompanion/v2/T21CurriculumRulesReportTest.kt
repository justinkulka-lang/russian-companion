package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.V2AssessmentDiagnostics
import dev.russiancompanion.v2.curriculum.V2DesignDiagnostics
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2Session
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.V2TypedAnswerKey
import dev.russiancompanion.v2.curriculum.V2Validator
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

    // T21-FIX (D90), before the fixes. Column order matches rules above. Units 16–30 are the FIX-B baseline.
    private val before = listOf(
        "1/3/0", "5/1/2", "0/0/0", "0/0/0", "2/0/0",
        "2/0/0", "31/0/0", "12/0/0", "14/0/0", "12/0/0",
        "18/0/0", "6/0/0", "13/0/0", "4/0/0", "17/0/0",
        "7/0/0", "18/0/0", "10/0/0", "13/0/0", "3/0/0",
        "9/0/0", "1/0/0", "9/3/0", "6/2/0", "1/0/0",
        "3/0/0", "7/0/0", "1/0/0", "1/0/0", "5/0/8",
    )

    @Test fun reportPerUnitCounts() {
        val signals = V2AssessmentDiagnostics.packetRules(pack).groupBy { it.unit }
        assertEquals((1..30).toList(), pack.units.map { it.number })
        for (unit in pack.units) {
            val findings = signals[unit.number].orEmpty()
            val counts = rules.map { rule -> findings.count { it.rule == rule } }
            println("T21 Unit ${unit.number}: ${before[unit.number - 1]} -> ${counts.joinToString("/")}")
            findings.forEach { println("  ${it.rule} ${it.entityIds.joinToString()} ${it.field} ${it.explanation}") }
        }
    }

    // T21-FIX-B Group 4 (D90, D100f) expectation change: enforcement covers Units 1–30 (was 1–15). Every unit has zero
    // findings for the three rules except the four D96c sequence exemptions.
    @Test fun enforcesZeroFindingsInEveryUnitExceptTheFourExemptions() {
        val signals = V2AssessmentDiagnostics.packetRules(pack)
        val exempt = V2AssessmentDiagnostics.SEQUENCE_EXEMPTIONS
        for (unit in 1..30) {
            val findings = signals.filter { it.unit == unit }
            val expected = exempt.keys.filter { id -> pack.items.single { it.id == id }.objectiveId.startsWith("obj-u$unit-") }
            assertEquals("unit $unit: $findings", expected.size, findings.size)
            assertTrue("unit $unit: $findings", findings.all {
                it.rule == V2AssessmentDiagnostics.SEQUENCE_DISCLOSURE && it.entityIds.size == 1 &&
                    exempt[it.entityIds.single()] == it.field
            })
        }
        assertEquals(4, signals.size)
        assertEquals(0, V2AssessmentDiagnostics.enforcedPacketRules(pack).size)
    }

    @Test fun validatorRejectsAnEarlyRepeatedPlacement() {
        val unit = pack.units.first()
        val checks = unit.sessions.flatMap { it.steps }
            .filter { it.kind == "CHECK" && it.id != "u1-st-cumul" && it.itemIds.isNotEmpty() }
        val source = checks.first()
        val destination = checks[1]
        val duplicate = source.itemIds.first()
        val changedUnit = unit.copy(sessions = unit.sessions.map { session ->
            session.copy(steps = session.steps.map { step ->
                if (step.id == destination.id) step.copy(itemIds = step.itemIds + duplicate) else step
            })
        })
        val changed = pack.copy(units = listOf(changedUnit) + pack.units.drop(1))
        val errors = V2Validator.validate(changed).errors
        assertTrue(errors.toString(), errors.any {
            it.startsWith(V2DesignDiagnostics.ITEM_REUSED_ACROSS_STEPS) && "in unit 1 for $duplicate" in it
        })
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
    // DELTA-FIX (D103, DELTA-08): the Unit 9 range spacing.
    .replace("15 through19", "15 through 19")
    .replace("genitive plural;11 through14", "genitive plural; 11 through 14")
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
    "u13-g-tense-keep-0" -> sentence in setOf(
        "The same tense label fits this nationality report: we keep the tense the same.",
        "The other label describes changing the reported tense in the English comparison.",
        "This is the shown example, not a rule that every report must preserve every tense or word unchanged.",
        "we usually change the tense is the label for the English backshift comparison, not the same tense classification of the shown Russian nationality report.",
    )
    "u13-st-rem-tense-keep" -> sentence in setOf(
        "Keeping the tense the same describes this Russian reporting comparison; it does not mean every verb in a report has the same tense.",
        "It expresses a future act of telling him in the evening.",
        "In this comparison, English can shift a present statement to a past form after a past reporting verb.",
        "The label we usually change the tense names that English backshift comparison.",
        "Backshift is not mandatory in every English report.",
        "The contrasting Russian example does not require automatic English-style backshift of the embedded statement.",
        "Compare the supplied direct and reported evening examples.",
    )
    "u15-st-rem-imperative" -> sentence in setOf(
        "It extends the shown singular form with the plural/polite ending.",
        "Use the imperative form shown here.",
        "The cue shows the plural/polite imperative; choose the singular imperative.",
        "Both are imperative forms of the shown infinitive; the singular form is informal, while spelling alone does not identify the actual number of listeners.",
    )
    else -> false
}
