package dev.russiancompanion.v2.curriculum

import java.text.Normalizer
import kotlinx.serialization.Serializable

@Serializable
internal enum class V2DesignSignalKind { STRUCTURAL_ERROR, REVIEW_SIGNAL }

@Serializable
internal data class V2DesignSignal(
    val rule: String,
    val kind: V2DesignSignalKind,
    val unit: Int?,
    val entityIds: List<String>,
    val field: String,
    val relatedStepIds: List<String> = emptyList(),
    val explanation: String,
)

@Serializable
internal data class V2DesignReport(
    val reportSchemaVersion: Int = 1,
    val diagnosticVersion: String = "assessment-teaching-a2-lint-v3",
    val verdict: String,
    val counts: Map<String, Int>,
    val authoredRequiredKeyPositions: Map<Int, Int>,
    val signals: List<V2DesignSignal>,
    val unitAssessments: List<V2UnitAssessmentSummary> = emptyList(),
    val limitations: List<String> = listOf(
        "Review signals are not confirmed linguistic or pedagogical defects.",
        "A2-23 shortfalls require a recorded Product Owner acceptance; the report does not grant a variance.",
        "Catalog audio is not verified audio. Conditional dictation checks require the per-unit verified clip registry (T13); no owner-verified clips are registered yet.",
        "Lexical absence may be legitimate transfer; lexical presence does not prove adequate teaching.",
        "Authored key positions do not establish displayed positions after runtime permutation.",
        "This report neither replaces runtime validation nor grants review, rights or release approval.",
    ),
) {
    val structuralErrors: Int get() = signals.count { it.kind == V2DesignSignalKind.STRUCTURAL_ERROR }
    val reviewSignals: Int get() = signals.count { it.kind == V2DesignSignalKind.REVIEW_SIGNAL }
}

/** Explicit authoring diagnostics. Deliberately not called by the app's compatibility validator. */
internal object V2DesignDiagnostics {
    private val spaces = Regex("\\s+")
    private val markup = Regex("'{2,}|\\[\\[|\\]\\]|\\{\\{|\\}\\}|\\{\\||\\|\\}|</?(?:ref|br|span|div|small|sup|sub|nowiki)\\b|&(?:nbsp|amp|lt|gt|quot);", RegexOption.IGNORE_CASE)
    private val sourceLink = Regex("\\[(?:https?://|mailto:)|^={2,}.*={2,}\\s*$", setOf(RegexOption.IGNORE_CASE, RegexOption.MULTILINE))
    private val rawHtml = Regex("</?[a-z][^>]*>|&(?:#[0-9]+|#x[0-9a-f]+|[a-z][a-z0-9]+);", RegexOption.IGNORE_CASE)
    private val governance = Regex("\\b(?:admitted|frozen|retained|review[- _]pending|CONTENT_COMPLETE_REVIEW_PENDING|IMPLEMENTED_PENDING_FINAL_AUDIT|RESEARCH_VERIFIED|OWNER_ACCEPTED)\\b", RegexOption.IGNORE_CASE)
    // A2-26 learner voice (owner direction, T14-n2): learner text teaches; it does not narrate where a fact came from
    // or talk about the app's checks. Attribution stays in the source and provenance records.
    private val provenanceNarration = Regex(
        "\\bthe dictionary (?:gives|lists|places|records)\\b|\\bdictionary entr(?:y|ies)\\b|\\bthe grammar (?:page|table) (?:says|gives|records)\\b|" +
            "\\b(?:form|row) glossed\\b|\\bquoted exactly\\b|\\bcomes? from the (?:dictionary|grammar)\\b|\\bfrom the grammar (?:page|table)\\b|" +
            "\\bchecks? (?:asks?|requests?)\\b|\\bwhen the check\\b|\\bwhither\\b|\\bwhence\\b",
        RegexOption.IGNORE_CASE,
    )
    // T15f (owner decisions D6c and D8, approved rule changes): the narration lint also catches source narration and
    // source framing, commentary about how exercises, assessment and the course records work, and raw table-cell markup.
    // Short operating instructions ("A miss returns to the explanation", retry wording) stay allowed (D8). Sentences
    // that are self-attestation, licence or attribution notices, or the learner's own book and binder directions, are
    // exempt from these added patterns only.
    private val sourceNarration = Regex(
        "\\bthe (?:frozen|retained|current) (?:note|source|example|line|page|table|text|entry|row|record|span|paragraph)s?\\b|" +
            "\\bthe (?:note|source|dictionary|grammar|page|table|entry|record|wordlist|glossary)s? (?:says|said|pairs|classif(?:y|ies)|lists?|gives?|" +
            "records?|places?|shows?|marks?|states?|labels?|glosses|spells?|translates?|writes|names|uses|illustrates|introduces|identifies)\\b|" +
            "\\bsource (?:example|line|row|table|text|note|span|entry|page)s?\\b|\\btable forms?\\b|" +
            "\\b(?:nominative|genitive|dative|accusative|instrumental|prepositional|plural|singular|table|other|same|bare|object) (?:table )?rows?\\b|" +
            "\\bproposed records?\\b|\\blicensed set\\b|\\baudio is mapped\\b|" +
            // T15g (D18d): source framing of a single clause or sentence ("the source chair clause").
            "\\bthe source (?:\\w+ )?(?:clause|sentence|phrase|pair)s?\\b",
        RegexOption.IGNORE_CASE,
    )
    private val assessmentCommentary = Regex(
        "\\b(?:the|these|this|that) (?:guided |typed |closed |review |later |unit |final |wording )?(?:choice|check|question|exercise|task|item|test|quiz)" +
            // T16-n1 (owner decision D28c): "requires" and its close variants ("the question requires", "this check requires").
            "(?:e?s)? (?:below |above )?(?:asks?|requests?|requir(?:es?|ed)|recogni[sz]es?|accepts?|tests?|scores?|counts?|marks?|wants?|expects?|keys?|practi[sc]es?)\\b|" +
            "\\bchecks? recogni[sz]e\\b|\\bdoes(?: not|n't) demonstrate\\b|\\bseparate from\\b[^.]*\\bchecks?\\b|" +
            "\\b(?:this|the) unit does(?: not|n't) teach\\b|\\bstays? out of this unit\\b|" +
            "\\bdemonstrated (?:app |in-app )?(?:check|ability)\\b|\\bpending reviewer\\b|\\breviewer assignment\\b|" +
            "\\bapproved mapping\\b|\\bapprove (?:a|the) (?:mapping|proposed records)\\b|\\bdo(?:es)? not replace (?:that|the|this) lesson\\b|" +
            // T15g (owner decision D18d): the manual misses from the T15f check, as patterns.
            "\\b(?:these|this|the) steps? (?:asks?|requests?|tests?|checks?)\\b|\\bguided practice (?:chooses|uses|asks|keeps|checks)\\b|" +
            "\\b(?:independent|guided|typed|closed|new) (?:\\w+ )?checks? (?:retains?|keeps?|classif(?:y|ies)|repeats?|uses?)\\b|" +
            "\\bdo(?:es)?(?: not|n't) establish\\b|\\bclaim is tested\\b|\\bproductive mastery\\b|\\bno universal\\b[^.]*\\bclaim\\b|" +
            "\\b(?:in|from) (?:these|the|this) choices\\b|\\bwhen the (?:task|question|exercise) (?:shows|asks)\\b|" +
            "\\b(?:all )?(?:the|these) options are\\b|\\bbeyond (?:this|the) check\\b|\\bit asks only\\b",
        RegexOption.IGNORE_CASE,
    )
    // T16-n2 (owner decision D30b, approved rule change): review and workflow status, table and record framing, and question
    // framing. Ordinary grammar wording stays allowed: "dictionary form", the furniture noun "table" in a gloss ("... — table",
    // "on the table"), and the learner's own binder directions ("make a table ... with rows for ...").
    private val workflowAndFraming = Regex(
        // (a) review and workflow status
        "\\bpending (?:qualified )?review\\b|\\bqualified review\\b|\\breviewed examples\\b|\\breviewers?\\b|\\bapprov(?:e|es|ed|ing)\\b|" +
            "\\bsigns? an app note\\b|\\brelease (?:stays|remains|is) blocked\\b|" +
            // (b) table and record framing. T16c-n1 (owner decision D36b, approved rule change): "row" is flagged only as table
            // framing (a row of/in a table, a case, form or count row, "read the row", "this row", "the requested row", "in the
            // row"); ordinary meanings ("the row of soldiers") and furniture ("the surface of the table") pass. "rows for" is
            // checked separately (rowsFor) and exempt only in binder-direction fields (was: every "row" except before "for",
            // in every field, and "of the table").
            "\\brows? (?:of|in) (?:a|the|this|that) table\\b|" +
            "\\b(?:case|form|table|source|requested|this|that|each|every|next|previous|following|last|nominative|genitive|dative|" +
            "accusative|instrumental|prepositional|locative|singular|plural|masculine|feminine|neuter|future|past|present|person|speaker|" +
            "object|subject|answer|[a-z]+-(?:hour|year|minute)) rows?\\b|" +
            "\\bread (?:the|this|that|each) rows?\\b|\\b(?:in|from) (?:the|this|that|its|another|which) rows?\\b|" +
            "\\b(?:in|from) (?:this|the|that) table\\b|\\bthis table\\b|\\btable (?:rows?|numbers?|cells?|fields?|positions?)\\b|" +
            "\\brecorded (?:\\w+ ){0,3}forms?\\b|\\brequested (?:[\\w-]+ ){0,4}(?:forms?|rows?)\\b|\\bthe requested\\b|\\brequested here\\b|\\bkeyed\\b|\\bcells?\\b|" +
            "\\bfrom the dictionary\\b|" +
            // (c) question framing
            "\\bthe question here is\\b|\\brequested by (?:this|the) question\\b",
        RegexOption.IGNORE_CASE,
    )
    /** D36b/D41e: "rows for" frames a table, in every field; only the learner's own table ([ownTable]) is exempt, in binder fields. */
    private val rowsFor = Regex("\\brows? for\\b", RegexOption.IGNORE_CASE)
    /**
     * T17g (owner decision D51b, approved rule change): a column is table framing in every field ("the other motion column",
     * "Selecting the collective column", "in another column for father"); teach the forms directly instead. As for "rows for",
     * the only exemption is the learner's own table in a binder-direction field ([ownTable], "make a table" with "with columns
     * headed"), removed before this pattern runs (was: "column" was not flagged anywhere).
     */
    private val columnFraming = Regex("\\bcolumns?\\b", RegexOption.IGNORE_CASE)
    /**
     * T16c-n2 (owner decision D40c, approved rule change): in a binder-direction field, wording about the learner's own binder
     * table ("in each row of your table", "the first column of your table") is a direction, not table framing, and is removed
     * before the framing patterns run. Framing that points back to a source table still fails ("Copy the genitive row into your
     * binder.").
     */
    private val ownTable = Regex(
        "\\b(?:(?:in|into|on|across|down) )?(?:each|every|the|a|one|that|this|its|first|second|last|next) (?:[a-z-]+ )?(?:rows?|columns?) " +
            "of your (?:own )?(?:binder )?table\\b",
        RegexOption.IGNORE_CASE,
    )
    /**
     * T16c-n2 (owner decision D41e): the learner's own table being made ("make a table of ... with rows for ...").
     * T16c-n3 (owner decision D46c, approved rule change): only the two exact phrases are exempt, "make a table" and the
     * "with rows for" that follows it in the same sentence; everything between and after them is linted normally (was: the
     * whole span from "make a table" to "with rows for" was removed unread).
     */
    private val makeTable = Regex("\\b(?:make|draw|set up|build|start) (?:a|your own|a new) (?:binder )?table\\b", RegexOption.IGNORE_CASE)
    private val withRowsFor = Regex("\\bwith (?:rows?|columns?) (?:for|headed)\\b", RegexOption.IGNORE_CASE)
    private fun withoutOwnTable(sentence: String): String {
        var text = ownTable.replace(sentence, " ")
        val made = makeTable.find(text) ?: return text
        withRowsFor.find(text, made.range.last + 1)?.let { text = text.replaceRange(it.range, " ") }
        return text.replaceRange(made.range, " ")
    }
    private val tableCell = Regex("\\|{1,2}[ \\t]*\\p{L}")
    // T15g (owner decision D18d, approved rule change): only the notice or direction sentence itself is exempt, identified
    // by owner (the ref-*-attribution licence notices) or by exact template (the D8 self-attestation sentence). A sentence
    // is never exempt merely because it contains a word such as "contributors", "attribution" or "your book".
    // T15h (owner decision D25d, approved rule change): no owner is exempt. A sentence is exempt only when the whole
    // sentence is exactly one of these notice or direction sentences; anything else in the same field is linted.
    internal val NOTICE_TEMPLATES: List<String> = listOf(
        "Marking this done records your own report; it is not scored.",
        "Marking this done records your own check; it is not scored.",
        // The licence notice of the batch attribution references (ref-u35, -u610, -u1115, -u1620, -u2125, -u2630).
        "The course records in these units are a separate licensed set and do not copy the book.",
    )
    private fun lintedSentences(value: String): List<String> = value.split(sentenceBreak).filter { it.trim() !in NOTICE_TEMPLATES }
    private fun widenedNarration(value: String, binder: Boolean = false): Boolean = lintedSentences(value)
        .map { if (binder) withoutOwnTable(it) else it }
        // T16c-n2 (owner decision D41e, approved rule change): in a binder field the only exemption is the learner's own table
        // (ownTable, removed above); "rows for" is otherwise flagged in every field (was: exempt in every binder field).
        .any { sourceNarration.containsMatchIn(it) || assessmentCommentary.containsMatchIn(it) || workflowAndFraming.containsMatchIn(it) ||
            rowsFor.containsMatchIn(it) || columnFraming.containsMatchIn(it) }
    private fun tableCellMarkup(value: String): Boolean = lintedSentences(value).any { tableCell.containsMatchIn(it) }
    /**
     * T16d (owner decision D32b): the learner-voice rules applied to one hardcoded UI string (governance terms, provenance and
     * widened narration, table-cell markup), with the same patterns and notice exemptions as the pack fields above.
     */
    internal fun learnerVoiceRules(value: String): List<String> = buildList {
        if (governance.containsMatchIn(value)) add("LEARNER_GOVERNANCE_TERM")
        if (provenanceNarration.containsMatchIn(value) || widenedNarration(value)) add("LEARNER_PROVENANCE_NARRATION")
        if (tableCellMarkup(value)) add("LEARNER_TABLE_CELL_MARKUP")
    }
    private val answerInstruction = Regex("\\b(?:choose|select|selecting|the answer|matching description|is the matching)\\b", RegexOption.IGNORE_CASE)
    private val sentenceBreak = Regex("(?<=[.;!?])\\s+")

    // Do not lowercase or remove accents: those can change the construct and the correct answer.
    private fun text(value: String): String = spaces.replace(Normalizer.normalize(value, Normalizer.Form.NFC).trim(), " ")
    private fun cue(item: V2CheckItem): String = if (item.promptLetterRole == "CUE") item.promptLetter.orEmpty() else ""
    private fun hasCyrillic(value: String): Boolean = value.any { it.code in 0x0400..0x052F }

    private data class Task(
        val kind: String, val language: String, val prompt: String, val cue: String,
        val options: List<String>, val key: String,
    )

    internal const val GUIDED_CHECK_DUPLICATE = "T21_33_GUIDED_CHECK_DUPLICATE"
    internal const val ITEM_REUSED_ACROSS_STEPS = "T21_46_ITEM_REUSED_ACROSS_STEPS"

    private data class CheckDisplay(val cue: String, val keys: List<String>, val options: List<String>)

    private fun checkDisplay(item: V2CheckItem): CheckDisplay {
        val keys = if (item.isTypedResponse()) item.typedAnswerKey?.acceptedAnswers.orEmpty() else listOf(item.answer)
        return CheckDisplay(text(cue(item)), keys.map(::text).distinct().sorted(), item.options.map(::text).sorted())
    }

    fun checkPlacements(pack: V2CurriculumPack): List<V2DesignSignal> = buildList {
        val items = pack.items.associateBy { it.id }
        val ownerByObjective = pack.units.flatMap { unit -> unit.objectives.map { it.id to unit.number } }.toMap()
        val placements = mutableMapOf<String, MutableList<Pair<Int, String>>>()

        for (unit in pack.units) {
            val steps = unit.sessions.flatMap { it.steps }
            val guidedByDisplay = steps.filter { it.kind == "GUIDED" }.flatMap { step ->
                step.itemIds.mapNotNull(items::get).map { checkDisplay(it) to step.id }
            }.groupBy({ it.first }, { it.second })
            val required = unit.objectives.filter { it.gating }.flatMap { it.checkItemIds }.distinct()
            for (item in required.mapNotNull(items::get)) {
                val duplicates = guidedByDisplay[checkDisplay(item)].orEmpty().distinct()
                if (duplicates.isNotEmpty()) {
                    add(V2DesignSignal(GUIDED_CHECK_DUPLICATE, V2DesignSignalKind.STRUCTURAL_ERROR,
                        unit.number, listOf(item.id), "cue/key/options", duplicates,
                        "A guided item displays the same cue, key and options as this required check."))
                }
            }
            for (step in steps) {
                if (unit.number == 1 && step.id == "u1-st-cumul") continue
                for (id in step.itemIds.distinct()) {
                    placements.getOrPut(id, ::mutableListOf) += unit.number to step.id
                }
            }
        }
        for ((id, steps) in placements) {
            if (steps.size < 2) continue
            val unit = items[id]?.let { ownerByObjective[it.objectiveId] } ?: steps.first().first
            add(V2DesignSignal(ITEM_REUSED_ACROSS_STEPS, V2DesignSignalKind.STRUCTURAL_ERROR,
                unit, listOf(id), "itemIds", steps.map { it.second }, "This item is placed in multiple steps."))
        }
    }

    fun audit(pack: V2CurriculumPack, verifiedAudioByUnit: Map<Int, Set<String>> = emptyMap()): V2DesignReport {
        val signals = mutableListOf<V2DesignSignal>()
        val items = pack.items.associateBy { it.id }
        val examples = pack.examples.associateBy { it.id }
        val stepRows = pack.units.flatMap { u -> u.sessions.flatMap { s -> s.steps.map { u.number to it } } }
        val steps = stepRows.associate { it.second.id to it.second }
        val position = stepRows.mapIndexed { index, row -> row.second.id to index }.toMap()
        val owner = pack.units.flatMap { u -> u.objectives.map { it.id to u.number } }.toMap()
        val required = linkedMapOf<String, V2CheckItem>()

        fun add(rule: String, kind: V2DesignSignalKind, unit: Int?, ids: List<String>, field: String,
                explanation: String, linked: List<String> = emptyList()) {
            signals += V2DesignSignal(rule, kind, unit, ids.sorted(), field, linked.distinct().sorted(), explanation)
        }
        val sourceIds = pack.sources.map { it.id }.filter { it.isNotBlank() }.map {
            Regex("(?<![a-zA-Z0-9_-])${Regex.escape(it)}(?![a-zA-Z0-9_-])")
        }
        fun inspectLearnerText(id: String, unit: Int?, field: String, value: String?, binder: Boolean = false) {
            if (value != null && (markup.containsMatchIn(value) || rawHtml.containsMatchIn(value) || sourceLink.containsMatchIn(value))) add("LEARNER_MARKUP", V2DesignSignalKind.STRUCTURAL_ERROR,
                unit, listOf(id), field, "A learner text field contains source-markup syntax; inspect the rendering and correct the governed text.")
            if (value != null && (governance.containsMatchIn(value) || sourceIds.any { it.containsMatchIn(value) }))
                add("LEARNER_GOVERNANCE_TERM", V2DesignSignalKind.REVIEW_SIGNAL, unit, listOf(id), field,
                    "Learner text contains a governance term or source ID prohibited by A2-26.")
            if (value != null && (provenanceNarration.containsMatchIn(value) || widenedNarration(value, binder)))
                add("LEARNER_PROVENANCE_NARRATION", V2DesignSignalKind.REVIEW_SIGNAL, unit, listOf(id), field,
                    "Learner text narrates provenance or talks about the app's checks (A2-26 learner voice); keep attribution in the records.")
            if (value != null && tableCellMarkup(value))
                add("LEARNER_TABLE_CELL_MARKUP", V2DesignSignalKind.REVIEW_SIGNAL, unit, listOf(id), field,
                    "Learner text contains a raw table-cell separator (A2-26 learner voice); present the forms as plain teaching text.")
        }
        fun stepText(step: V2Step): String = buildString {
            append(step.body); append('\n'); append(step.bookDirection.orEmpty()); append('\n'); append(step.companionDirection.orEmpty())
            step.exampleIds.mapNotNull(examples::get).forEach { append('\n'); append(it.display); append('\n'); append(it.note) }
        }

        for (unit in pack.units) for (objective in unit.objectives) {
            if (objective.kind != "RECOGNITION" || !objective.gating || objective.checkItemIds.isEmpty()) continue
            val checked = objective.checkItemIds.distinct().mapNotNull { id ->
                items[id].also { if (it == null) add("MISSING_CHECK_ITEM", V2DesignSignalKind.STRUCTURAL_ERROR,
                    unit.number, listOf(objective.id, id), "checkItemIds", "A gating objective references a missing item.") }
            }
            checked.forEach { required[it.id] = it }
            val teaching = objective.instructionStepIds.mapNotNull { id ->
                steps[id].also { if (it == null) add("MISSING_INSTRUCTION_LINK", V2DesignSignalKind.STRUCTURAL_ERROR,
                    unit.number, listOf(objective.id), "instructionStepIds", "A declared instruction step does not exist.", listOf(id)) }
            }.filter { it.kind == "TEACH" }
            val repairs = objective.remediationStepIds.mapNotNull { id ->
                steps[id].also { if (it == null) add("MISSING_REMEDIATION_LINK", V2DesignSignalKind.STRUCTURAL_ERROR,
                    unit.number, listOf(objective.id), "remediationStepIds", "A declared remediation step does not exist.", listOf(id)) }
            }
            if (teaching.isEmpty()) add("NO_LINKED_TEACHING", V2DesignSignalKind.STRUCTURAL_ERROR,
                unit.number, listOf(objective.id), "instructionStepIds", "A gating recognition objective has no linked teaching card.")
            if (repairs.isEmpty()) add("NO_LINKED_REMEDIATION", V2DesignSignalKind.STRUCTURAL_ERROR,
                unit.number, listOf(objective.id), "remediationStepIds", "A gating recognition objective has no linked remediation.")
            if (checked.size > 1 && checked.map { text(it.answer) }.distinct().size == 1) add("CONSTANT_REQUIRED_KEY",
                V2DesignSignalKind.REVIEW_SIGNAL, unit.number, listOf(objective.id) + checked.map { it.id }, "answer",
                "Every required check has the same key. Review shortcut strategies and the objective's actual construct.")

            val teachingText = text(teaching.joinToString("\n", transform = ::stepText))
            val repairText = text(repairs.joinToString("\n", transform = ::stepText))
            for (item in checked) {
                val shownCue = text(cue(item))
                val key = text(item.answer)
                if (shownCue.isNotEmpty() && item.options.any { it != item.answer && text(it) == shownCue }) add("CUE_AS_DISTRACTOR",
                    V2DesignSignalKind.REVIEW_SIGNAL, unit.number, listOf(item.id), "options",
                    "A distractor exactly repeats the visible cue. Inspect whether rejecting the cue alone gives away the answer.")
                // Typed items have no options by design (A2-22); the option-count review applies to closed choices.
                if (!item.isTypedResponse() && item.options.size < 3) add("FEWER_THAN_THREE_OPTIONS", V2DesignSignalKind.REVIEW_SIGNAL,
                    unit.number, listOf(item.id), "options", "Review diagnostic value and a bounded justification; option count alone does not prove invalidity.")
                // A typed item asks for Russian: its accepted answers count as the Russian it checks.
                val typedRussian = if (item.isTypedResponse()) item.typedAnswerKey?.acceptedAnswers.orEmpty().joinToString(" ") else ""
                if (!hasCyrillic(item.prompt + shownCue + item.options.joinToString(" ") + typedRussian)) add("NO_CYRILLIC_IN_REQUIRED_DISPLAY",
                    V2DesignSignalKind.REVIEW_SIGNAL, unit.number, listOf(item.id), "prompt/cue/options",
                    "The question displays no Cyrillic. Review the Russian-learning construct or make orientation explicitly nongating.")
                val scripts = teaching.filter { step -> stepText(step).split(sentenceBreak).any { sentence ->
                    key.isNotEmpty() && text(sentence).contains(key) && answerInstruction.containsMatchIn(sentence)
                } }
                if (scripts.isNotEmpty()) add("ANSWER_IN_INSTRUCTION_SIGNAL", V2DesignSignalKind.REVIEW_SIGNAL,
                    unit.number, listOf(item.id), "instruction", "An instruction sentence names the key and an answer-selection phrase. A human must distinguish answer scripts from legitimate rules/examples.", scripts.map { it.id })
                fun neither(context: String): Boolean = context.isEmpty() ||
                    (key.isNotEmpty() && !context.contains(key) && (shownCue.isEmpty() || !context.contains(shownCue)))
                if (neither(teachingText)) add("TEACHING_TRANSFER_OR_GAP", V2DesignSignalKind.REVIEW_SIGNAL,
                    unit.number, listOf(item.id), "instruction", "Neither cue nor key was located in linked teaching. Check the taught rule and legitimate transfer; this is not proof the content is untaught.", teaching.map { it.id })
                if (neither(repairText)) add("REMEDIATION_TRANSFER_OR_GAP", V2DesignSignalKind.REVIEW_SIGNAL,
                    unit.number, listOf(item.id), "remediation", "Neither cue nor key was located in linked remediation. Review explanation adequacy rather than inserting answer scripts.", repairs.map { it.id })
                val uses = stepRows.filter { it.second.kind == "CHECK" && item.id in it.second.itemIds }
                if (teaching.isNotEmpty() && uses.any { use -> teaching.none { (position[it.id] ?: Int.MAX_VALUE) < (position[use.second.id] ?: -1) } })
                    add("CHECK_BEFORE_LINKED_TEACHING", V2DesignSignalKind.STRUCTURAL_ERROR, unit.number,
                        listOf(item.id), "step order", "A required check occurs before any linked teaching card.", uses.map { it.second.id })
            }
        }

        required.values.groupBy { Task(it.kind, it.language, text(it.prompt), text(cue(it)), it.options.map(::text).sorted(), text(it.answer)) }
            .values.filter { it.size > 1 }.forEach { group -> add("IDENTICAL_REQUIRED_DISPLAY_TASK", V2DesignSignalKind.REVIEW_SIGNAL,
                null, group.map { it.id }, "prompt/cue/options/key", "Required items have identical visible task signatures. Review context and construct before declaring a duplicate.") }
        for (unit in pack.units) {
            inspectLearnerText(unit.id, unit.number, "title", unit.title)
            inspectLearnerText(unit.id, unit.number, "shortLabel", unit.shortLabel)
            inspectLearnerText(unit.id, unit.number, "topicSummary", unit.topicSummary)
            // T16-n1 (owner decision D28c): the mapping note is rendered (V2Screens), so the learner-text lint reads it too.
            inspectLearnerText(unit.id, unit.number, "mappingNote", unit.mappingNote)
            // T16c-n2 (owner decision D40c): the binder task is rendered learner text, linted as a binder-direction field.
            unit.binderTask?.let { task ->
                inspectLearnerText(task.id, unit.number, "binderTask.prompt", task.prompt, binder = true)
                inspectLearnerText(task.id, unit.number, "binderTask.modelAnswer", task.modelAnswer, binder = true)
            }
            unit.objectives.forEach { inspectLearnerText(it.id, unit.number, "title", it.title) }
            unit.sessions.forEach { inspectLearnerText(it.id, unit.number, "title", it.title) }
        }
        for (letter in pack.letters) {
            inspectLearnerText(letter.id, null, "englishNote", letter.englishNote)
        }
        pack.reviewCopy.titles.forEach { (unit, value) -> inspectLearnerText("review-title-$unit", unit, "title", value) }
        pack.reviewCopy.introductions.forEach { (unit, value) -> inspectLearnerText("review-introduction-$unit", unit, "introduction", value) }
        pack.reviewCopy.messages.forEach { (key, value) -> inspectLearnerText("review-message-$key", null, "message", value) }
        for ((number, step) in stepRows) {
            val binder = step.kind == "BINDER" // D36b: binder-direction fields
            inspectLearnerText(step.id, number, "title", step.title, binder); inspectLearnerText(step.id, number, "body", step.body, binder)
            inspectLearnerText(step.id, number, "bookDirection", step.bookDirection); inspectLearnerText(step.id, number, "companionDirection", step.companionDirection, binder)
            inspectLearnerText(step.id, number, "unavailableReason", step.unavailableReason)
            inspectLearnerText(step.id, number, "dominantAction", step.dominantAction)
        }
        for (example in pack.examples) {
            inspectLearnerText(example.id, owner[example.objectiveId], "display", example.display)
            inspectLearnerText(example.id, owner[example.objectiveId], "note", example.note)
        }
        for (item in pack.items) {
            val number = owner[item.objectiveId]
            inspectLearnerText(item.id, number, "prompt", item.prompt); inspectLearnerText(item.id, number, "visibleCue", cue(item))
            inspectLearnerText(item.id, number, "feedback", item.feedback)
            item.typedAnswerKey?.acceptedAnswers?.forEachIndexed { n, value -> inspectLearnerText(item.id, number, "acceptedAnswers[$n]", value) }
            item.options.forEachIndexed { n, value -> inspectLearnerText(item.id, number, "options[$n]", value) }
            item.distractorRationales.forEachIndexed { n, value -> inspectLearnerText(item.id, number, "distractorRationales[$n]", value) }
        }
        for (entry in pack.references) {
            inspectLearnerText(entry.id, entry.introducedInUnit, "title", entry.title)
            inspectLearnerText(entry.id, entry.introducedInUnit, "summary", entry.summary)
            inspectLearnerText(entry.id, entry.introducedInUnit, "detail", entry.detail)
        }
        val (unitAssessments, assessmentSignals) = V2AssessmentDiagnostics.audit(pack, verifiedAudioByUnit)
        signals += assessmentSignals
        val sorted = signals.distinct().sortedWith(compareBy({ it.rule }, { it.entityIds.joinToString("\u0000") }, { it.field }))
        return V2DesignReport(verdict = if (sorted.isEmpty()) "NO_MECHANICAL_SIGNALS_NOT_ACCEPTANCE" else "NEEDS_CORRECTION_OR_REVIEW",
            counts = linkedMapOf("units" to pack.units.size, "objectives" to pack.units.sumOf { it.objectives.size },
                "items" to pack.items.size, "requiredChecks" to required.size, "structuralErrors" to sorted.count { it.kind == V2DesignSignalKind.STRUCTURAL_ERROR },
                "reviewSignals" to sorted.count { it.kind == V2DesignSignalKind.REVIEW_SIGNAL }),
            authoredRequiredKeyPositions = required.values.groupingBy { it.options.indexOf(it.answer) }.eachCount().toSortedMap(),
            signals = sorted, unitAssessments = unitAssessments)
    }
}
