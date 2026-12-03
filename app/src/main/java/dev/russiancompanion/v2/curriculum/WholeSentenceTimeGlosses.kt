package dev.russiancompanion.v2.curriculum

/**
 * AF-1b / FS18. Full English readings for eight sentences from two frozen
 * Pressbooks tables. The literal time cells still identify the relations
 * accepted for each Russian cue. A reading applies only at its pinned table,
 * objective and record; a new English string never acquires this treatment.
 */
internal object WholeSentenceTimeGlosses {
    private data class Reading(
        val objective: String,
        val sourceId: String,
        val revision: String,
        val sourceHash: String,
        val literal: String,
        val gloss: String,
    )

    const val TRANSFORMATION = "af1b whole-sentence time gloss"

    private val readings = mapOf(
        "prov-af1b-u17-quarter-hour-0-en" to Reading(
            "obj-u17-quarter-hour", "src-pressbooks-diverse-russian-traditions-grammar", "ab2170e37d529a318f395f6e657d8024d0eaed8d7c5c9b34f8831d348b8b76b3",
            "acb19271d29f20803d8790208264b0c98aa9b8948681e029ce1f475694841913", "18.00", "The concert starts at six o'clock.",
        ),
        "prov-af1b-u17-quarter-hour-1-en" to Reading(
            "obj-u17-quarter-hour", "src-pressbooks-diverse-russian-traditions-grammar", "ab2170e37d529a318f395f6e657d8024d0eaed8d7c5c9b34f8831d348b8b76b3",
            "acb19271d29f20803d8790208264b0c98aa9b8948681e029ce1f475694841913", "7.15 – quarter of the eighth hour", "I'll come at a quarter past seven.",
        ),
        "prov-af1b-u17-quarter-hour-2-en" to Reading(
            "obj-u17-quarter-hour", "src-pressbooks-diverse-russian-traditions-grammar", "ab2170e37d529a318f395f6e657d8024d0eaed8d7c5c9b34f8831d348b8b76b3",
            "acb19271d29f20803d8790208264b0c98aa9b8948681e029ce1f475694841913", "4.30 – half of the fifth hour", "Our flight leaves at half past four.",
        ),
        "prov-af1b-u17-quarter-hour-3-en" to Reading(
            "obj-u17-quarter-hour", "src-pressbooks-diverse-russian-traditions-grammar", "ab2170e37d529a318f395f6e657d8024d0eaed8d7c5c9b34f8831d348b8b76b3",
            "acb19271d29f20803d8790208264b0c98aa9b8948681e029ce1f475694841913", "2.45 – 3 without a quarter", "The programme starts at a quarter to three.",
        ),
        "prov-af1b-u23-elapsed-0-en" to Reading(
            "obj-u23-elapsed", "src-pressbooks-diverse-russian-usa-grammar", "87815b8724cb11aecba5bb6d8b6438f783408f2354e2560a3c0fe026fac1e171",
            "f310acc597e151f39823aba356eaed26968c2b26bb95a6f6a5f4e4b6506bbbed", "before", "We went to the park before dinner.",
        ),
        "prov-af1b-u23-elapsed-1-en" to Reading(
            "obj-u23-elapsed", "src-pressbooks-diverse-russian-usa-grammar", "87815b8724cb11aecba5bb6d8b6438f783408f2354e2560a3c0fe026fac1e171",
            "f310acc597e151f39823aba356eaed26968c2b26bb95a6f6a5f4e4b6506bbbed", "after", "I watched a film after work.",
        ),
        "prov-af1b-u23-elapsed-2-en" to Reading(
            "obj-u23-elapsed", "src-pressbooks-diverse-russian-usa-grammar", "87815b8724cb11aecba5bb6d8b6438f783408f2354e2560a3c0fe026fac1e171",
            "f310acc597e151f39823aba356eaed26968c2b26bb95a6f6a5f4e4b6506bbbed", "in (a period of time)", "We're going to Latvia in a year.",
        ),
        "prov-af1b-u23-elapsed-3-en" to Reading(
            "obj-u23-elapsed", "src-pressbooks-diverse-russian-usa-grammar", "87815b8724cb11aecba5bb6d8b6438f783408f2354e2560a3c0fe026fac1e171",
            "f310acc597e151f39823aba356eaed26968c2b26bb95a6f6a5f4e4b6506bbbed", "ago", "We went to Kazakhstan a year ago.",
        ),

    )

    fun literalCell(record: V2ProvenanceRecord): String? {
        val reading = readings[record.itemId] ?: return null
        return reading.literal.takeIf {
            record.transformation == TRANSFORMATION && record.synthesis == null &&
                record.objectiveId == reading.objective && record.sourceId == reading.sourceId &&
                record.sourceRevision == reading.revision && record.sourceHash == reading.sourceHash &&
                record.shippedText == reading.gloss
        }
    }
}
