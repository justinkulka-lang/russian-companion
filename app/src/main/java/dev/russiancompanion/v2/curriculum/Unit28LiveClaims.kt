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


    val objectives = setOf(IMPERFECTIVE_OBJECTIVE, PERFECTIVE_OBJECTIVE)

    private data class Application(
        val cueId: String,
        val recordId: String,
        val feature: String,
        val independent: Boolean,
        val textHashes: List<String>,
    )

    // R14 line 47 binds overlap, the reader's identity, and the earlier circumstance.
    // R14 line 1139 binds hearing before a future acceptance and the addressee as the actor of both.
    private val applications = listOf(
        Application(
            "prov-t19c-u28-g-imperfective-adverb-0-cue", TIMING_RECORD,
            "IMPERFECTIVE_ADVERB_SIMULTANEOUS", false,
            listOf(
                "0e8aed1a193faba14c8402c0a9c0e3eb3d5492d0114f89c4fe0bf88dcbbe8043",
                "19250809f28305bf6b4a953b2c8b62fb9a25476eb72390662c186da3d01c68b3",
                "8c82e62d495dc482e43bbe86f0775ae2ec33af7cb94850d66d30099189ff49c8",
                "8644b2605ee0fa29321bb41ca2553f86f08db6ef8dc61a60af2d1e247041cc90",
            ),
        ),
        Application(
            "prov-t19c-u28-i-imperfective-adverb-1-cue", TIMING_RECORD,
            "IMPERFECTIVE_ADVERB_SIMULTANEOUS", true,
            listOf(
                "a64fa15f8a677aae23af70c0069322ceda1dfdda85eb8d1df6277767426c14f4",
                "15eda855d78e949d639f2fe623a2584f3984fdcdeef55bcfd1fb7e6bec2d6b90",
                "6820ecb64dd8935a0894990a72274f69015eeeb98825c43791877e52cf929b1d",
                "dea85b3f0f0833e7414497394c663abcae59c314d218a8ab02ccc598367749ee",
            ),
        ),
        Application(
            "prov-t19c-u28-i-imperfective-adverb-2-cue", TIMING_RECORD,
            "VERBAL_ADVERB_SHARED_SUBJECT", true,
            listOf(
                "a64fa15f8a677aae23af70c0069322ceda1dfdda85eb8d1df6277767426c14f4",
                "f7ca8a9ee552994a51551184f750d1589e00e91a5ad303b03f3e744b6fcf41ec",
                "deab92f34af02cda0939b57f58e0a6a4a57ad2eb56f26b9a9515a8939167b690",
                "55506f202c81e57dbc86b7697fcc3408d89864413cc7bcc8a95521fede42ceb5",
            ),
        ),
        Application(
            "prov-t19c-u28-g-perfective-adverb-0-cue", TIMING_RECORD,
            "PERFECTIVE_ADVERB_ANTERIOR", false,
            listOf(
                "0144dd9e65cc85b506fec9e0a88c9ab6fc00d933aa21fd5b413977d6161cd316",
                "55dae7ecef14a0b2929ac0c477d6cab9ef3e235cdc66ac193debaf115301fd72",
                "2f57a8c7befbcee1e1ea58daa342d6c3c98b3688715a6eb76cbb5517229e8a12",
                "46b361c2e79cb086279417d935160a76bca17c30734b25b855ae7f7ef1a839da",
            ),
        ),
        Application(
            "prov-t19c-u28-i-perfective-adverb-1-cue", FUTURE_RECORD,
            "PERFECTIVE_ADVERB_ANTERIOR", true,
            listOf(
                "26cb47e5085dadad3b582f3b2b8fea4c91e1313baa63d25d2a4b016b3eaf626d",
                "08884ee594a55eba27002ef566af4bc0da4a1de9afaf1795e6ca486e9f6fa9f4",
                "376d318adc0d15f92c2ef0d8c788c27bcbf959371fa0dcaec44196ba9f42e993",
                "c5dc3f171b892cc0fb8f9c156b43a2d7a8bd5f8f5d06cbae5e7763f3dcf1d94d",
            ),
        ),
        Application(
            "prov-t19c-u28-i-perfective-adverb-2-cue", FUTURE_RECORD,
            "VERBAL_ADVERB_SHARED_SUBJECT", true,
            listOf(
                "26cb47e5085dadad3b582f3b2b8fea4c91e1313baa63d25d2a4b016b3eaf626d",
                "13c61895b002d223c517ab593aab106464109c66991936f2be42c45e011d305a",
                "98acebb0412be373bfcde13f986bbff86ba93d9d92ae2d81c81662329ba75f86",
                "b1c4f373edf0d3aef73db59a26a960c3b0c1d73da425d4729fa2cae225ed1734",
            ),
        ),
    ).associateBy { it.cueId }

    fun assessedFeatureMatches(item: V2CheckItem): Boolean {
        val assessment = item.assessment ?: return false
        val application = applications[assessment.relationParticipantIds.firstOrNull()] ?: return false
        return assessment.testedFeature == application.feature && assessment.independent == application.independent
    }

    fun statedApplication(cue: V2ProvenanceRecord, answer: V2ProvenanceRecord, distractors: List<V2ProvenanceRecord>): Boolean {
        val application = applications[cue.itemId] ?: return false
        val sourceHash = if (application.recordId == FUTURE_RECORD) FUTURE_HASH else TIMING_HASH
        val participants = listOf(cue, answer) + distractors
        return cue.transformation == "selection" && V2Validator.containsWhole(cue.originalSourceText, cue.shippedText) &&
            sha256(cue.originalSourceText) == sourceHash &&
            participants.map { sha256(it.shippedText) } == application.textHashes &&
            participants.drop(1).all { it.transformation == "formatting" } &&
            participants.all {
                it.unitNumber == 28 && it.objectiveId == cue.objectiveId &&
                    it.sourceId == RemainingSources.VECHERA_SOURCE &&
                    it.sourceRevision == RemainingSources.VECHERA_REVISION &&
                    it.sourceRecordId == application.recordId && it.sourceHash == sourceHash &&
                    it.originalSourceText == cue.originalSourceText && it.synthesis == null
            }
    }

    private fun sha256(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
