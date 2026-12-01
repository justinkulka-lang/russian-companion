package dev.russiancompanion.v2.curriculum

import java.security.MessageDigest

/** Curated tuple identity supplements the unchanged frozen narrative hash. No audit approval. */
internal object OriginalApplicationTuplePins {
    private const val READING_APPLICATIONS = "4ed073a55bb09c7ce9317b0d3a38ad4394c7f2c7f1da796c5b67e827fe2d0f82"

    private const val DICTIONARY_APPLICATIONS = "998d075b2d016aefa69b719b73cf35ea0e31b1de50a8993c11b7abe5d71f69ec"

    // T18c-1 (owner decision D57a, path B): the completion application tuple pin is removed with obj-u23-completion.

    private const val MANNER_APPLICATIONS = "610003e259e4529bf95af1154c752d3ef57e34262bcf2f9cb6bd66d13245263e"

    /** Other synthesis paths retain their existing checks pending separate negative regressions. */
    fun matchesIfPinned(record: V2ProvenanceRecord): Boolean {
        val (sourceHash, tupleHash) = when(record.sourceRecordId) {
            Phase2Sources.MANNER.recordId -> Phase2Sources.MANNER.sourceHash to MANNER_APPLICATIONS
            Phase3Sources.READING.recordId -> Phase3Sources.READING.sourceHash to READING_APPLICATIONS
            Phase3Sources.DICTIONARY.recordId -> Phase3Sources.DICTIONARY.sourceHash to DICTIONARY_APPLICATIONS
            else -> return true
        }
        if (record.sourceHash != sourceHash) return false
        val applications = record.synthesis?.applications ?: return false
        val canonical = buildString {
            append("tuple-v1:").append(applications.size).append(';')
            fun field(value: String) {
                append(value.toByteArray(Charsets.UTF_8).size).append(':').append(value)
            }
            applications.forEach { application ->
                field(application.cue)
                field(application.answer)
                append(application.distractors.size).append(';')
                application.distractors.forEach { field(it) }
            }
        }
        val hash = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        return hash == tupleHash
    }
}
