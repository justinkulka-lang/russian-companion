package dev.russiancompanion.v2.curriculum

import kotlinx.serialization.Serializable

internal val TYPED_ITEM_KINDS = setOf("TYPED_FORM", "TYPED_TRANSFORMATION", "TYPED_TRANSLATION", "TYPED_DICTATION")

@Serializable
internal data class V2TypedKeyReview(val reviewer: String, val status: String, val reviewedDigest: String)

@Serializable
internal data class V2TypedAnswerKey(
    val id: String,
    val version: Int,
    val acceptedAnswers: List<String>,
    val schema: Int = 1,
    val review: V2TypedKeyReview? = null,
)

internal fun V2CheckItem.isTypedResponse(): Boolean = kind in TYPED_ITEM_KINDS

internal fun V2CheckItem.isDictation(): Boolean = kind == "TYPED_DICTATION"

internal fun responseRuleDigest(item: V2CheckItem): String =
    if (item.isTypedResponse()) typedResponseRuleDigest() else closedResponseRuleDigest()

/** Review signatures/status stay outside the content they sign. */
internal fun typedAnswerKeyContent(key: V2TypedAnswerKey): String = canonicalParts(listOf(
    "typed-answer-key", key.schema.toString(), key.id, key.version.toString(),
    "a2-21-owner-trim-v2", typedResponseRuleDigest(), canonicalParts(key.acceptedAnswers),
))

internal fun typedAnswerKeyDigest(key: V2TypedAnswerKey): String = reviewHash(typedAnswerKeyContent(key))

/** The original identity remains available for recognizing historical review presentation. */
internal fun typedResponseRuleV2Digest(): String = reviewHash(canonicalParts(listOf(
    "closed-typed-response-v2", "finite reviewed versioned key; exact membership; trim response leading/trailing whitespace before comparison",
    "only first-letter simple case, combining acute U+0301 removal, and U+0401/U+0451 to U+0415/U+0435",
    "no inner-whitespace, punctuation, other-letter case, Unicode decomposition, spelling, synonym or fuzzy normalization",
)))

internal fun typedResponseRuleDigest(): String = reviewHash(canonicalParts(listOf(
    "closed-typed-response-v3",
    "finite reviewed versioned key; trim response leading and trailing whitespace before comparison",
    "compare exact spelling with only first-letter simple case, U+0401/U+0451 to U+0415/U+0435, and U+0301 ignored",
    "when the response contains U+0301 and a key of the matching spelling is marked, require an exact stress match to a marked key",
    "when the response omits U+0301 or all keys of the matching spelling are unmarked, compare spelling alone",
    "no inner-whitespace, punctuation, other-letter case, Unicode decomposition, spelling, synonym or fuzzy normalization",
)))

/** Only A2-21's three permitted changes; preserve every other character. */
internal fun normalizeTypedResponse(value: String, keepStress: Boolean = false): String {
    val text = buildString {
        value.forEach { c ->
            // Unicode scalar operations on the entered response, not authored curriculum text.
            when (c.code) {
                0x0301 -> if (keepStress) append(c) else Unit
                0x0401 -> append(0x0415.toChar())
                0x0451 -> append(0x0435.toChar())
                else -> append(c)
            }
        }
    }
    var index = 0
    while (index < text.length) {
        val code = text.codePointAt(index)
        val size = Character.charCount(code)
        if (Character.isLetter(code)) {
            return text.replaceRange(index, index + size, String(Character.toChars(Character.toLowerCase(code))))
        }
        index += size
    }
    return text
}

internal fun typedItemDefects(item: V2CheckItem): List<String> {
    if (!item.isTypedResponse()) return if (item.typedAnswerKey != null || item.dictationAudioAssetId != null || item.dictationClipSha256 != null)
        listOf("Item ${item.id} has typed data on a non-typed kind") else emptyList()
    val errors = mutableListOf<String>()
    if (item.options.isNotEmpty() || item.distractorRationales.isNotEmpty())
        errors += "Typed item ${item.id} must not expose choice options"
    val key = item.typedAnswerKey
    if (key == null) errors += "Typed item ${item.id} has no reviewed answer key"
    else {
        if (key.schema != 1 || key.version <= 0 || key.id.isBlank())
            errors += "Typed item ${item.id} has an invalid key identity/version"
        if (key.acceptedAnswers.isEmpty() || key.acceptedAnswers.any { it.isBlank() || normalizeTypedResponse(it).isBlank() } ||
            key.acceptedAnswers.distinct().size != key.acceptedAnswers.size || item.answer !in key.acceptedAnswers)
            errors += "Typed item ${item.id} has an invalid finite answer key"
        val review = key.review
        if (review == null || review.reviewer.isBlank() || review.status !in REVIEW_CHAIN ||
            review.reviewedDigest != typedAnswerKeyDigest(key))
            errors += "Typed item ${item.id} answer key is unreviewed or changed since review"
    }
    if (item.isDictation()) {
        if (item.dictationAudioAssetId.isNullOrBlank() || !isSha256(item.dictationClipSha256))
            errors += "Typed dictation ${item.id} requires a verified clip ID and SHA-256"
        if (item.promptLetter != null || key?.acceptedAnswers != listOf(item.answer))
            errors += "Typed dictation ${item.id} must have only its clip text as a hidden key"
    } else if (item.dictationAudioAssetId != null || item.dictationClipSha256 != null) {
        errors += "Typed item ${item.id} has an unexpected dictation clip"
    }
    return errors
}

/** Null means unavailable/invalid input; false is a valid submitted wrong answer. */
internal fun scoreCheckedResponse(item: V2CheckItem, response: String): Boolean? {
    if (response.isBlank() || item.kind !in CLOSED_ITEM_KINDS) return null
    if (!item.isTypedResponse()) {
        if (typedItemDefects(item).isNotEmpty() || item.answer !in item.options || response !in item.options) return null
        return response == item.answer
    }
    if (typedItemDefects(item).isNotEmpty()) return null
    val input = response.trim()
    val plain = normalizeTypedResponse(input)
    val matchingSpelling = item.typedAnswerKey!!.acceptedAnswers.filter { normalizeTypedResponse(it) == plain }
    if ('\u0301' !in input) return matchingSpelling.isNotEmpty()
    val markedKeys = matchingSpelling.filter { '\u0301' in it }
    // A source that supplies only the unmarked spelling establishes no particular stress.
    if (markedKeys.isEmpty()) return matchingSpelling.isNotEmpty()
    val marked = normalizeTypedResponse(input, keepStress = true)
    return markedKeys.any { normalizeTypedResponse(it, keepStress = true) == marked }
}
