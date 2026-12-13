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

/**
 * Owner-directed leniency (12/10/2026, Unit 1 test fix). Typed answers are compared after this normalization on BOTH the
 * response and the key, so a correct answer is never marked wrong because of how a phone keyboard or handwriting input
 * encodes it. It only ever accepts more: every response the earlier v3 comparison accepted is still accepted, so saved
 * credit stays valid and the rule identity (typedResponseRuleDigest) is deliberately unchanged.
 *  - Unicode NFC (U+0438 + U+0306 becomes U+0439); invisible characters (zero-width, soft hyphen, BOM) are removed.
 *  - Any space character (no-break space, thin space, tab) counts as one ordinary space; runs collapse; ends are trimmed.
 *  - Case is ignored; U+0451 counts as U+0435; stress marks are compared separately (see scoreCheckedResponse).
 *  - Spaces before punctuation are dropped, and final . ! ? or … are ignored. Commas and other inner punctuation still count.
 *  - When the key is Cyrillic, Latin look-alike letters (a c e o p x y, A B C E H K M O P T X Y, and handwritten b for U+044C)
 *    are read as the Cyrillic letters they look like.
 */
internal fun lenientTypedForm(value: String, keepStress: Boolean = false, cyrillicKey: Boolean = true): String {
    val decomposed = java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFD)
    val composed = java.text.Normalizer.normalize(
        if (keepStress) decomposed else decomposed.replace("\u0301", ""), java.text.Normalizer.Form.NFC)
    val text = buildString {
        composed.forEach { c ->
            when {
                c.code in INVISIBLE_CODES -> Unit
                c.code == 0x0301 -> if (keepStress) append(c)
                c.code == 0x0401 || c.code == 0x0451 -> append(0x0435.toChar())
                Character.isWhitespace(c) || Character.isSpaceChar(c) -> append(' ')
                cyrillicKey && c in LATIN_LOOKALIKES -> append(LATIN_LOOKALIKES.getValue(c))
                else -> append(c.lowercaseChar())
            }
        }
    }
    return text.replace(Regex(" +"), " ").replace(Regex(" ([,.!?;:…])"), "$1").trim()
        .replace(Regex("[.!?…]+$"), "").trim()
}

private val INVISIBLE_CODES = setOf(0x00AD, 0x200B, 0x200C, 0x200D, 0x200E, 0x200F, 0x2060, 0xFEFF)

/** Latin letter to the Cyrillic letter it looks like (code points, so no Russian literal sits in source). */
private val LATIN_LOOKALIKES: Map<Char, Char> = mapOf<Char, Int>(
    'a' to 0x0430, 'c' to 0x0441, 'e' to 0x0435, 'o' to 0x043E, 'p' to 0x0440, 'x' to 0x0445,
    'y' to 0x0443, 'b' to 0x044C, 'A' to 0x0430, 'B' to 0x0432, 'C' to 0x0441, 'E' to 0x0435,
    'H' to 0x043D, 'K' to 0x043A, 'M' to 0x043C, 'O' to 0x043E, 'P' to 0x0440, 'T' to 0x0442,
    'X' to 0x0445, 'Y' to 0x0443,
).mapValues { it.value.toChar() }

private fun hasCyrillic(text: String): Boolean = text.any { Character.UnicodeBlock.of(it) == Character.UnicodeBlock.CYRILLIC }

/**
 * In isolation a final voiced obstruent sounds like its voiceless partner, including before
 * a final soft sign. This comparison is only for listening distractors, never typed grading.
 * Input has already gone through lenientTypedForm. As above, map Unicode letter values.
 */
internal fun devoiceFinalConsonant(word: String): String {
    val index = word.lastIndex - if (word.lastOrNull()?.code == 0x044C) 1 else 0
    val letter = word.getOrNull(index) ?: return word
    if (Character.UnicodeBlock.of(letter) != Character.UnicodeBlock.CYRILLIC) return word
    val voiceless = when (letter.code) {
        0x0431 -> 0x043F // b to p
        0x0432 -> 0x0444 // v to f
        0x0433 -> 0x043A // g to k
        0x0434 -> 0x0442 // d to t
        0x0436 -> 0x0448 // zh to sh
        0x0437 -> 0x0441 // z to s
        else -> return word
    }
    return word.replaceRange(index, index + 1, voiceless.toChar().toString())
}

/** True when the response contains Latin letters while the key is Cyrillic; shown as a keyboard hint, never as a grade. */
internal fun responseHasLatinLetters(item: V2CheckItem, response: String): Boolean =
    item.typedAnswerKey?.acceptedAnswers?.any(::hasCyrillic) == true && response.any { it in 'a'..'z' || it in 'A'..'Z' }

/** For a one-letter key, both print cases of the same letter (capital and small, with or without a space or slash) also count. */
private fun singleLetterCasePair(response: String, key: String): Boolean {
    if (key.length != 1 || !key[0].isLetter()) return false
    val letters = response.filterNot { it == ' ' || it == '/' || it == ',' || it == '-' }
    return letters.length in 1..2 && letters.all { it == key[0] }
}

/** Null means unavailable/invalid input; false is a valid submitted wrong answer. */
internal fun scoreCheckedResponse(item: V2CheckItem, response: String): Boolean? {
    if (response.isBlank() || item.kind !in CLOSED_ITEM_KINDS) return null
    if (!item.isTypedResponse()) {
        if (typedItemDefects(item).isNotEmpty() || item.answer !in item.options || response !in item.options) return null
        return response == item.answer
    }
    if (typedItemDefects(item).isNotEmpty()) return null
    val keys = item.typedAnswerKey!!.acceptedAnswers
    val cyrillic = keys.any(::hasCyrillic)
    val input = java.text.Normalizer.normalize(response, java.text.Normalizer.Form.NFC).trim()
    if (lenientTypedForm(input, cyrillicKey = cyrillic).isBlank()) return null
    val plain = lenientTypedForm(input, cyrillicKey = cyrillic)
    val matchingSpelling = keys.filter { key ->
        val k = lenientTypedForm(key, cyrillicKey = cyrillic)
        k == plain || singleLetterCasePair(plain, k)
    }
    if ('\u0301' !in input) return matchingSpelling.isNotEmpty()
    val markedKeys = matchingSpelling.filter { '\u0301' in it }
    // A source that supplies only the unmarked spelling establishes no particular stress.
    if (markedKeys.isEmpty()) return matchingSpelling.isNotEmpty()
    val marked = lenientTypedForm(input, keepStress = true, cyrillicKey = cyrillic)
    return markedKeys.any { lenientTypedForm(it, keepStress = true, cyrillicKey = cyrillic) == marked }
}
