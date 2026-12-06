package dev.russiancompanion.v2.curriculum

/** Exact pending corpus intake. This is not a final review or installation approval. */
internal object ContentAuditCapabilityPins {
    data class Pin(val id: String, val recordId: String, val hash: String, val unit: Int,
        val objective: String, val claim: String, val features: Set<String>)
    val all = listOf(
        // T19a (D75a): retained for historical mutation guards. Live validation requires frozen notation.
        Pin("cap-obj-u26-postal-address", "ca-corrected-capability:cap-obj-u26-postal-address", "494257b8f11671d1643aefc7533fbb374966c84bc8a399dadfbe7973403d69f1", 26, "obj-u26-postal-address", "postal-address", setOf("ADDRESSEE_ROLE", "APARTMENT_CONDITIONAL", "COMPLETE_GOVERNED_ADDRESS", "COUNTRY_COMPONENT", "FEDERAL_CITY_WITHOUT_OBLAST", "FOUR_COMPONENT_INCOMPLETE", "POST_OFFICE_BOX_CONDITIONAL", "REGIONAL_UNIT_AS_APPLICABLE", "REJECTED_GREETING", "SIX_DIGIT_POSTCODE", "STREET_AND_PREMISES")),
        Pin("cap-obj-u26-word-order", "ca-corrected-capability:cap-obj-u26-word-order", "308f3311733936d4f25759ef4beaaf0f562e5a7b1d52b8e7aaec608e01614306", 26, "obj-u26-word-order", "word-order", setOf("WORD_ORDER")),
        Pin("cap-obj-u26-letter-writing", "ca-corrected-capability:cap-obj-u26-letter-writing", "08ecc2450691bfbd5b19f22b1c8890f22faebc3be4e9673b57bec18853716d46", 26, "obj-u26-letter-writing", "letter-writing", setOf("LETTER_ADDRESS_LIMIT", "LETTER_STRUCTURE")),
        // T17e: the two Unit 20 spans follow the rewritten instruction and remediation bodies and the new forms step, as in T15f
        // (po-setting-out b157fc48 -> 395c5de9, prefixed-path 8c781f66 -> 38b3d25e).
        // T17g (D51b): both spans follow the two rewritten column sentences of u20-st-teach-motion-2 and u20-st-rem-motion
        // (po-setting-out 395c5de9 -> d7978c68, prefixed-path 38b3d25e -> e5d74fa0).
        // T21-FIX (D90): T21-29/T21-04 rewrite the forms step and remove reviewer-voice sentences from u20-st-teach-motion-5 and
        // u20-st-rem-motion (po-setting-out d7978c68 -> 57429183, prefixed-path e5d74fa0 -> 08c93c30).
        Pin("cap-u20-motion-po-setting-out", "ca-corrected-capability:cap-u20-motion-po-setting-out", "57429183357be3ea77769fc3b45d4ddde7faf54ebb21ee0bd5baed88b2ce8132", 20, "obj-u20-motion", "motion-po-setting-out", setOf("MOTION_SETTING_OUT")),
        Pin("cap-u20-motion-prefixed-path", "ca-corrected-capability:cap-u20-motion-prefixed-path", "08c93c3036f217fed77e5fbc330fb040c080a239ef4b65372239329fdb297c39", 20, "obj-u20-motion", "motion-prefixed-path", setOf("MOTION_NO_ADDED_CLAUSE")),
        Pin("cap-obj-u28-imperfective-adverb", "ca-corrected-capability:cap-obj-u28-imperfective-adverb", "06e82261084d6de88e892daf691a913cedc74b11d3b3f45f7bd7d10cd1fb5107", 28, "obj-u28-imperfective-adverb", "imperfective-verbal-adverb", setOf("IMPERFECTIVE_ADVERB_SIMULTANEOUS", "VERBAL_ADVERB_SHARED_SUBJECT")),
        Pin("cap-obj-u28-perfective-adverb", "ca-corrected-capability:cap-obj-u28-perfective-adverb", "7bac1b521a8bf51e48a25af9adf518bd844391d098723752e0e6b07ad5e7c3e8", 28, "obj-u28-perfective-adverb", "perfective-verbal-adverb", setOf("PERFECTIVE_ADVERB_ANTERIOR", "VERBAL_ADVERB_SHARED_SUBJECT")),
        // T21-FIX (D90): d3378d4a5a98ce0fc8186bdb789285f0b702988a20fb583c0b412cf7799b38b2 -> 102579a7ac698f1e33fe0841e5386cca546a37a526dfbb1dd429ec8f3d6a1799; the two retained independent applications replace the retired wording check.
        // DELTA-FIX (D103h, DELTA-09) expectation change, old -> new: 102579a7ac698f1e33fe0841e5386cca546a37a526dfbb1dd429ec8f3d6a1799 ->
        // b4a90f733c8d44dfbfe099dc881f9595b660bef34dd20704b8731818e8feb8ce; u7-st-rem-manner drops the generator wording (T21-12).
        Pin("cap-u7-bounded-manner-adverb", "ca-corrected-capability:cap-u7-bounded-manner-adverb-t21a", "b4a90f733c8d44dfbfe099dc881f9595b660bef34dd20704b8731818e8feb8ce", 7, "obj-u7-adverb-paradigm", "bounded-manner-adverb-formation", setOf("ADJECTIVE_ADVERB_CONTRAST", "ADVERBIAL_FUNCTION")),
        Pin("cap-obj-u27-comprehension", "ca-corrected-capability:cap-obj-u27-comprehension", "74f96df33d743da02fde83beabed4e1b27e654b0af43185ffb803817a5b10a3e", 27, "obj-u27-comprehension", "participle-comprehension", setOf("ALREADY_READ", "PASSIVE_READER_UNSPECIFIED", "WRITER_OF_THE_LETTER"))
    )
}
