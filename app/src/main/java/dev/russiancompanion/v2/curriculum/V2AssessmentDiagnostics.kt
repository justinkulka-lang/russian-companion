package dev.russiancompanion.v2.curriculum

import kotlinx.serialization.Serializable
import java.text.Normalizer

@Serializable
internal data class V2UnitAssessmentSummary(
    val unit: Int,
    val checkedItems: Int,
    val requiredChecks: Int,
    val typedRequiredChecks: Int,
    val verifiedAudioClips: Int,
    val boundDictationItems: Int,
)

/** A2-23/24 checks. A catalog audio record does not establish an owner-verified clip. */
internal object V2AssessmentDiagnostics {
    private val labelOrPosition = Regex(
        "\\b(?:label|position|column|row|first option|second option|third option|equals sign|" +
            "frozen line|admitted line|source set|source line|written (?:after|beside)|listed (?:after|under))\\b",
        RegexOption.IGNORE_CASE,
    )

    private val whitespace = Regex("\\s+")

    private fun normalizeDisclosure(text: String) = normalizeTypedResponse(Normalizer.normalize(text, Normalizer.Form.NFC))
        .trim().replace(whitespace, " ")

    private fun keyPatterns(item: V2CheckItem): List<Regex> {
        val keys = if (item.isTypedResponse()) item.typedAnswerKey?.acceptedAnswers.orEmpty() else listOf(item.answer)
        // Check for a whole word or phrase, including when the text uses capitalization or leaves off optional stress.
        return keys.map(::normalizeDisclosure).filter { it.isNotBlank() }.distinct().map { key ->
            Regex("(?<![\\p{L}\\p{N}])${Regex.escape(key)}(?![\\p{L}\\p{N}])", RegexOption.IGNORE_CASE)
        }
    }

    fun keyDisclosures(pack: V2CurriculumPack): List<V2DesignSignal> = buildList {
        val items = pack.items.associateBy { it.id }
        val examples = pack.examples.associateBy { it.id }
        val references = pack.references.associateBy { it.id }
        fun stepText(step: V2Step): List<String> = (
            listOfNotNull(step.title, step.body, step.bookDirection, step.companionDirection, step.unavailableReason, step.dominantAction) +
                step.exampleIds.mapNotNull(examples::get).flatMap { listOf(it.display, it.note) } +
                step.referenceIds.mapNotNull { references[it]?.title }
            ).map(::normalizeDisclosure)

        for (unit in pack.units) {
            val required = unit.objectives.filter { it.gating }.flatMap { it.checkItemIds }.toSet()
            val patterns = required.mapNotNull { id -> items[id]?.let { id to keyPatterns(it) } }.toMap()
            fun add(rule: String, itemId: String, field: String, explanation: String, steps: List<String> = emptyList()) {
                add(V2DesignSignal(rule, V2DesignSignalKind.STRUCTURAL_ERROR, unit.number, listOf(itemId), field, steps, explanation))
            }
            for ((id, keys) in patterns) {
                val item = items.getValue(id)
                if (keys.any { it.containsMatchIn(normalizeDisclosure(item.prompt)) }) {
                    add("A2_24_KEY_IN_PROMPT", id, "prompt", "An accepted key occurs in the prompt.")
                }
                val cue = item.promptLetter?.takeIf { item.promptLetterRole == "CUE" }
                if (cue != null && keys.any { it.containsMatchIn(normalizeDisclosure(cue)) }) {
                    add("A2_24_KEY_ON_CHECK_SCREEN", id, "promptLetter", "An accepted key occurs in the displayed cue.")
                }
            }
            for (session in unit.sessions) {
                val teaching = mutableListOf<Pair<String, List<String>>>()
                val sessionTitle = normalizeDisclosure(session.title)
                for (step in session.steps) {
                    val text = stepText(step)
                    for (id in step.itemIds) {
                        val keys = patterns[id] ?: continue
                        fun reveals(fields: List<String>) = fields.any { value -> keys.any { it.containsMatchIn(value) } }
                        // The item is presented alone. Its own choices are the response control; feedback comes after answering.
                        if (reveals(text + sessionTitle)) {
                            add("A2_24_KEY_ON_CHECK_SCREEN", id, "step", "An accepted key occurs in the surrounding check screen.", listOf(step.id))
                        }
                        val revealing = teaching.filter { (_, fields) -> reveals(fields) }.map { (stepId, _) -> stepId }
                        if (revealing.isNotEmpty()) {
                            add("A2_24_EXACT_KEY_IN_TEACHING", id, "instructionStepIds",
                                "An earlier teaching step in the session states an accepted key.", revealing)
                        }
                    }
                    if (step.kind == "TEACH") teaching += step.id to text
                }
            }
        }
    }

    fun audit(pack: V2CurriculumPack, verifiedAudioByUnit: Map<Int, Set<String>> = emptyMap()):
        Pair<List<V2UnitAssessmentSummary>, List<V2DesignSignal>> {
        val signals = mutableListOf<V2DesignSignal>()
        val summaries = mutableListOf<V2UnitAssessmentSummary>()
        val items = pack.items.associateBy { it.id }
        for (unit in pack.units.sortedBy { it.number }) {
            val steps = unit.sessions.flatMap { it.steps }.associateBy { it.id }
            val requiredIds = unit.objectives.filter { it.gating }.flatMap { it.checkItemIds }.toSet()
            val checkedIds = (unit.objectives.flatMap { it.checkItemIds } + steps.values
                .filter { it.kind in setOf("CHECK", "PRACTICE") }.flatMap { it.itemIds }).toSet()
            val clips = verifiedAudioByUnit[unit.number].orEmpty()
            fun verifiedDictation(item: V2CheckItem): Boolean = item.kind == "TYPED_DICTATION" &&
                item.dictationAudioAssetId in clips &&
                typedItemDefects(item).isEmpty()
            val checked = checkedIds.mapNotNull(items::get).filter { scoreCheckedResponse(it, it.answer) != null }
            val typed = requiredIds.mapNotNull(items::get).count {
                it.isTypedResponse() && typedItemDefects(it).isEmpty()
            }
            val dictations = checked.count(::verifiedDictation)
            summaries += V2UnitAssessmentSummary(unit.number, checked.size, requiredIds.size, typed, clips.size, dictations)
            fun add(rule: String, ids: List<String>, field: String, explanation: String, linked: List<String> = emptyList()) {
                signals += V2DesignSignal(rule, V2DesignSignalKind.REVIEW_SIGNAL, unit.number,
                    ids.distinct().sorted(), field, linked.distinct().sorted(), explanation)
            }
            if (checked.size < 20) add("A2_23_CHECKED_MINIMUM", listOf(unit.id), "checkedItems",
                "${checked.size} checked items; at least 20 required. Any shortfall needs a recorded reason accepted by the Product Owner.")
            // Integer arithmetic avoids rounding 29.9 percent up to the required 30 percent.
            if (unit.number >= 3 && (requiredIds.isEmpty() || typed * 10 < requiredIds.size * 3))
                add("A2_23_TYPED_MINIMUM", listOf(unit.id), "requiredChecks",
                    "$typed of ${requiredIds.size} required checks are available typed items; at least 30 percent required from Unit 3.")
            if (clips.isNotEmpty() && dictations == 0) add("A2_23_DICTATION_MINIMUM", listOf(unit.id), "dictationAudioAssetId",
                "Verified audio is available but no checked dictation item is bound to one of those clips.")
            for (id in requiredIds.sorted()) {
                val item = items[id]
                if (item == null) {
                    add("A2_24_MISSING_REQUIRED_ITEM", listOf(id), "checkItemIds", "The declared required check does not exist.")
                    continue
                }
                val distractors = item.options.filter { it != item.answer }.distinct()
                if (!item.isTypedResponse() && distractors.size == 1 && item.promptLetterRole == "CUE" &&
                    distractors.single() == item.promptLetter) add("A2_24_ONLY_DISTRACTOR_IS_CUE", listOf(id), "options",
                    "The only distractor is the displayed cue; rejecting that cue gives away the key.")
                if (labelOrPosition.containsMatchIn(item.prompt)) add("A2_24_LABEL_OR_POSITION", listOf(id), "prompt",
                    "Prompt refers to a label or position; review whether it checks retrieval rather than Russian.")
            }
        }
        return summaries to (signals + keyDisclosures(pack))
    }
}
