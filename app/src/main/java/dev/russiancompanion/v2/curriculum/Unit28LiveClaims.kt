package dev.russiancompanion.v2.curriculum

import java.security.MessageDigest

/**
 * T19c (D77c / D15b). Live Unit 28 timing claims use frozen R14 episodes.
 * Absolute "usually present" / "can only be past" wording stays on planted fixtures.
 */
internal object Unit28LiveClaims {
    const val IMPERFECTIVE_OBJECTIVE = "obj-u28-imperfective-adverb"
    const val PERFECTIVE_OBJECTIVE = "obj-u28-perfective-adverb"
    const val IMPERFECTIVE_CLAIM = "imperfective-verbal-adverb"
    const val PERFECTIVE_CLAIM = "perfective-verbal-adverb"
    const val IMPERFECTIVE_CAP = "cap-obj-u28-imperfective-adverb"
    const val PERFECTIVE_CAP = "cap-obj-u28-perfective-adverb"

    /** R14 resting-and-reading episode (timing paragraph). */
    const val TIMING_HASH = "f5a8d1c819401c77eafb9cce88010acdfbee067ae3f9da640bc55ba464bb2c16"
    const val TIMING_RECORD = "vechera-timing-full-paragraph:$TIMING_HASH"

    /** R14 future acceptance after hearing (proposal line). */
    const val FUTURE_HASH = "a9d6f9252b8355bf7ded66ff1a28183fa22d24ae50e10931f8ecd07c25a9b9c8"
    const val FUTURE_RECORD = "vechera-timing-future-acceptance:$FUTURE_HASH"

    fun imperfective(capability: V2SourceCapability): Boolean =
        capability.id == IMPERFECTIVE_CAP &&
            capability.supportedClaim == IMPERFECTIVE_CLAIM &&
            capability.unitNumber == 28 &&
            capability.objectiveId == IMPERFECTIVE_OBJECTIVE &&
            capability.sourceId == RemainingSources.VECHERA_SOURCE &&
            capability.sourceRevision == RemainingSources.VECHERA_REVISION &&
            capability.sourceRecordId == TIMING_RECORD &&
            capability.sourceHash == TIMING_HASH &&
            sha256(capability.exactSpan) == TIMING_HASH

    fun perfective(capability: V2SourceCapability): Boolean =
        capability.id == PERFECTIVE_CAP &&
            capability.supportedClaim == PERFECTIVE_CLAIM &&
            capability.unitNumber == 28 &&
            capability.objectiveId == PERFECTIVE_OBJECTIVE &&
            capability.sourceId == RemainingSources.VECHERA_SOURCE &&
            capability.sourceRevision == RemainingSources.VECHERA_REVISION &&
            capability.sourceRecordId == FUTURE_RECORD &&
            capability.sourceHash == FUTURE_HASH &&
            sha256(capability.exactSpan) == FUTURE_HASH

    fun matches(capability: V2SourceCapability): Boolean =
        imperfective(capability) || perfective(capability)

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
