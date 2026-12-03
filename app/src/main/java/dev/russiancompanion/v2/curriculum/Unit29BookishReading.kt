package dev.russiancompanion.v2.curriculum

/** AF-1b / FS06. The order-of-events application uses one pinned frozen sentence
 * and two independently authored English alternatives that change its timing.
 */
internal object Unit29BookishReading {
    private const val OBJECTIVE = "obj-u29-bookish-note"
    private const val CUE = "prov-ex-u29-bookish-note-0-ru"
    private const val KEY = "prov-u29-bookish-note-x-0"
    private const val SPAN_HASH = "81d3d51990e27aee8e876c7b2a68cf9237d7ac26be64cb7e52d336cdf0d4a74d"
    private val OPTIONS = mapOf(
        "prov-ca-af1b-u29-78bcbb7ec8e367881eadd2" to "I ate after I went for a walk.",
        "prov-ca-af1b-u29-91db57d5085098643f503c" to "I ate while I was out walking.",
    )

    fun appliesTo(cue: V2ProvenanceRecord, distractors: List<V2ProvenanceRecord>): Boolean =
        cue.unitNumber == 29 && cue.objectiveId == OBJECTIVE && cue.itemId == CUE &&
            distractors.any { it.itemId in OPTIONS }

    fun matches(
        cue: V2ProvenanceRecord,
        answer: V2ProvenanceRecord,
        distractors: List<V2ProvenanceRecord>,
    ): Boolean =
        cue.unitNumber == 29 && cue.objectiveId == OBJECTIVE && cue.itemId == CUE &&
            cue.synthesis == null && cue.sourceId == "src-wikipedia-russian-grammar-1369617627" &&
            cue.sourceRevision == "1369617627" && cue.sourceHash == SPAN_HASH &&
            V2Validator.displayedInFrozen(cue) &&
            answer.itemId == KEY && answer.objectiveId == OBJECTIVE && answer.unitNumber == 29 &&
            answer.synthesis == null && answer.sourceRevision == cue.sourceRevision && answer.sourceId == cue.sourceId &&
            answer.sourceHash == SPAN_HASH && answer.originalSourceText == cue.originalSourceText &&
            answer.shippedText == "Having eaten, I went for a walk" && V2Validator.displayedInFrozen(answer) &&
            distractors.size == OPTIONS.size &&
            distractors.map { it.itemId }.toSet() == OPTIONS.keys &&
            distractors.all {
                it.unitNumber == 29 && it.objectiveId == OBJECTIVE && it.synthesis != null &&
                    it.sourceId == "src-content-audit-research" && OPTIONS[it.itemId] == it.shippedText
            }
}
