package dev.russiancompanion.v2.curriculum

import java.security.MessageDigest

/** D75a. The three address entries on Wikibooks Russian/Various Stuff, lines 155–157. */
internal object Unit26PostalNotation {
    const val OBJECTIVE = "obj-u26-postal-address"
    const val CLAIM = "postal-address"
    private const val CAPABILITY = "cap-obj-u26-postal-address"
    private const val SOURCE = "src-wikibooks-russian-various-stuff-3353858"
    private const val REVISION = "3353858"
    private const val RECORD = "address:lines-155-157"
    private const val SPAN_HASH = "eb305bd4dea791992d823630e82c65aa8470824aa0a72f8302e477275a333109"
    private const val PREFIX = "prov-t19a-u26-postal-"

    private data class Application(
        val cue: String,
        val answer: String,
        val feature: String,
        val promptHash: String,
    )

    private val applications = mapOf(
        "u26-g-postal-1" to Application("postcode", "locality", "LOCALITY_ROLE",
            "be1b2fc554243c11c529f29b3d68b91f3c70fa627e68d3aa293e4742b0c98e19"),
        "u26-i-postal-1" to Application("premises-part", "recipient", "ADDRESSEE_ROLE",
            "d037f8454e28b149ed98e64d8582696f910ab797f0b9cbc554f21898eabd1a5a"),
        "u26-i-postal-2" to Application("city", "premises", "STREET_AND_PREMISES",
            "442b8c76963d69cc6b847fd9854341b0e828382291cfd5206dd702b8459a9888"),
        "u26-i-postal-3" to Application("name-part", "locality", "SIX_DIGIT_POSTCODE",
            "96d91117e1e6fb6ead9bd7e7e96d5abe400b172090877e485549cc027eb9c1a1"),
    )
    private val entries = setOf("recipient", "locality", "premises")
    private val textHashes = mapOf(
        "recipient" to "d816a915c580d34ab50c608d05b5bc918ea43cc86f88ed16e5e42e9a0e986939",
        "locality" to "bdd91e7d923d79fc07ae002c0fe410f1b535e21a190c20b55f8040aca8f0d71a",
        "premises" to "6ab165b5dc85fb947c0d7d7aa9bb430e151cb5bea41bae7a80f284e1995a523e",
        "city" to "eb63f79a229771cda0cdbb8e2f893003664faac42a98b0e2710e2d01e2dd6056e",
        "name-part" to "fd550dbc777f379f1f15000cb1eedf9b2970d51e91f092d6790399d356c9b8ed",
        "premises-part" to "bcc4e8e53ec0c90b3e69712c6391d69ec53419110826a9b0870a8f9dd7c1d148",
        "postcode" to "3917b16f91f8abe8a418263d64b07cbda7a63d233c1a8fc172ec34b64e9e7a6a",
    )

    fun matches(capability: V2SourceCapability): Boolean =
        capability.id == CAPABILITY && capability.objectiveId == OBJECTIVE &&
            capability.supportedClaim == CLAIM && capability.unitNumber == 26 &&
            capability.sourceId == SOURCE && capability.sourceRevision == REVISION &&
            capability.sourceRecordId == RECORD && capability.sourceHash == SPAN_HASH &&
            hash(capability.exactSpan) == SPAN_HASH

    fun statedApplication(
        cue: V2ProvenanceRecord,
        answer: V2ProvenanceRecord,
        distractors: List<V2ProvenanceRecord>,
    ): Boolean {
        val application = applications.values.firstOrNull { cue.itemId == PREFIX + it.cue } ?: return false
        val expectedDistractors = (entries - application.answer).map { PREFIX + it }.toSet()
        return answer.itemId == PREFIX + application.answer && distractors.size == expectedDistractors.size &&
            distractors.map { it.itemId }.toSet() == expectedDistractors &&
            (listOf(cue, answer) + distractors).all { record ->
                record.unitNumber == 26 && record.objectiveId == OBJECTIVE &&
                    record.sourceId == SOURCE && record.sourceRevision == REVISION &&
                    record.sourceRecordId == RECORD && record.sourceHash == SPAN_HASH &&
                    hash(record.originalSourceText) == SPAN_HASH && record.synthesis == null &&
                    hash(record.shippedText) == textHashes[record.itemId.removePrefix(PREFIX)]
            }
    }

    fun hasCheckChain(pack: V2CurriculumPack): Boolean {
        val objective = pack.unit(26)?.objectives?.firstOrNull { it.id == OBJECTIVE } ?: return false
        val guided = objective.practiceStepIds.flatMap { pack.step(it)?.second?.itemIds.orEmpty() }
        val checks = objective.checkItemIds.mapNotNull(pack::item).filter { it.assessment != null }
        val guidedId = "u26-g-postal-1"
        val guidedItem = pack.item(guidedId) ?: return false
        return guided == listOf(guidedId) && checks.map { it.id }.toSet() == applications.keys - guidedId &&
            checks.size == applications.size - 1 && (checks + guidedItem).all { item ->
                val application = applications.getValue(item.id)
                item.assessment?.testedFeature == application.feature &&
                    item.assessment.independent == (item.id != guidedId) &&
                    item.assessment.relationKind == "STATED_APPLICATION" &&
                    item.assessment.relationParticipantIds.take(2) == listOf(PREFIX + application.cue, PREFIX + application.answer) &&
                    hash(item.prompt) == application.promptHash && V2Validator.structureValid(pack, item).isEmpty()
            }
    }

    private fun hash(text: String): String = MessageDigest.getInstance("SHA-256")
        .digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
}
