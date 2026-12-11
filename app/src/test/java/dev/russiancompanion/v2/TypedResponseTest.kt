package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Synthetic English keys only; the two single-letter alphabet fixtures are writing-system facts. */
class TypedResponseTest {
    private fun reviewed(key: V2TypedAnswerKey): V2TypedAnswerKey = key.copy(review = V2TypedKeyReview(
        "English fixture reviewer", RESEARCH_VERIFIED, typedAnswerKeyDigest(key)))

    private fun item(answers: List<String> = listOf("Hello", "Hi"), kind: String = "TYPED_FORM"): V2CheckItem =
        V2CheckItem("typed-fixture", kind, "en", "Type the taught response.", options = emptyList(),
            answer = answers.first(), feedback = "Compare with the taught response.", objectiveId = "obj-fixture",
            sourceId = "src-app-english-v2", reviewStatus = IMPLEMENTED_PENDING_FINAL_AUDIT,
            typedAnswerKey = reviewed(V2TypedAnswerKey("english-key", 1, answers)))

    private fun pack(): V2CurriculumPack {
        val root = listOf(File("."), File("..")).first { File(it, "app/src/main").exists() }
        return V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText())
    }

    @Test fun exactListedVariantsAndOnlyThePermittedNormalizationAreScored() {
        val i = item()
        assertTrue(typedItemDefects(i).isEmpty())
        // Owner leniency (12/10/2026): case and a final end mark no longer matter; spelling and inner spaces still do.
        for (answer in listOf("Hello", "hello", "Hi", "hi", "He\u0301llo", "HELLO", "hEllo", "Hello!", "Hello."))
            assertEquals(answer, true, scoreCheckedResponse(i, answer))
        for (answer in listOf("Hell o", "Helo", "Hey", "Hello,"))
            assertEquals(answer, false, scoreCheckedResponse(i, answer))
        assertNull(scoreCheckedResponse(i, ""))
        assertNull(scoreCheckedResponse(i, "  "))
        assertEquals(true, scoreCheckedResponse(item(listOf("two words")), "Two words"))
        assertEquals(true, scoreCheckedResponse(item(listOf("two words")), "Two Words"))
        assertEquals(true, scoreCheckedResponse(item(listOf("two words")), "two  words"))
        assertEquals(false, scoreCheckedResponse(item(listOf("two words")), "twowords"))
        assertEquals(true, scoreCheckedResponse(item(listOf("café")), "cafe")) // acute is the stress mark; it is compared separately
        assertEquals(false, scoreCheckedResponse(item(listOf("test")), "te\u0300st"))
    }

    @Test fun explicitStressMustMatchTheKeyWhileOmissionIsAllowed() {
        val castle = pack().item("u2-g-type-castle")!!
        val pairs = listOf(
            Triple(castle, "\u0437\u0430\u0301\u043c\u043e\u043a", "\u0437\u0430\u043c\u043e\u0301\u043a"),
            Triple(item(listOf("\u043c\u0443\u0301\u043a\u0430")), "\u043c\u0443\u0301\u043a\u0430", "\u043c\u0443\u043a\u0430\u0301"),
            Triple(item(listOf("\u043c\u0443\u043a\u0430\u0301")), "\u043c\u0443\u043a\u0430\u0301", "\u043c\u0443\u0301\u043a\u0430"),
        )
        for ((question, key, other) in pairs) {
            assertEquals(true, scoreCheckedResponse(question, key))
            assertEquals(true, scoreCheckedResponse(question, key.replace("\u0301", "")))
            assertEquals(false, scoreCheckedResponse(question, other))
        }
        val unmarked = item(listOf("\u0434\u043e\u043c"))
        assertEquals(true, scoreCheckedResponse(unmarked, "\u0434\u043e\u0301\u043c"))
        val keyWithBoth = item(listOf(pairs[0].second, pairs[0].second.replace("\u0301", "")))
        assertEquals(false, scoreCheckedResponse(keyWithBoth, pairs[0].third))
    }

    @Test fun explicitStressHasADistinctRuleIdentityAndKeepsHistoricalResults() {
        // RA-FIX C (D87b): 9fe02564 -> c778d697 identifies the explicit-stress rule.
        val previous = "9fe02564bf35eefede46615f7634b709d57db65ffdae222135abeb625fd79bfb"
        assertEquals(previous, typedResponseRuleV2Digest())
        assertEquals("c778d697595dc3ed3c6bc5bb43cd0617d4ca4f77f5ea319d9b8365c5be2e8350", typedResponseRuleDigest())
        val p = pack()
        val castle = p.item("u2-g-type-castle")!!
        val key = castle.typedAnswerKey!!
        val oldKeyDigest = reviewHash(typedAnswerKeyContent(key).replace(typedResponseRuleDigest(), previous))
        assertNotEquals(oldKeyDigest, key.review!!.reviewedDigest)
        assertEquals(typedAnswerKeyDigest(key), key.review.reviewedDigest)

        val plan = unitTestPlan(p, p.unit(2)!!)!!
        // RA-FIX C (D87b): the old Unit 2 plan predates the stress-aware rule identity.
        val historical = V2UnitTestAttempt("historical", 2,
            "31b73ff52db9e27bf272f73cf1ab2879226dcaa1df24e34e623745a95e345bfd", plan.itemIds, plan.passMarkPercent,
            listOf(V2UnitTestAnswer(0, p.item(plan.itemIds.first())!!.answer)), submittedOrder = 1, correctCount = 1)
        val restored = Json.decodeFromString(V2UnitTestAttempt.serializer(), Json.encodeToString(V2UnitTestAttempt.serializer(), historical))
        assertEquals(historical, restored)
        assertFalse(unitTestAttemptCurrent(p, restored))
    }

    @Test fun leadingAndTrailingWhitespaceAreTrimmedAndInnerSpaceRunsCollapse() {
        val i = item()
        assertEquals(true, scoreCheckedResponse(i, " Hello"))
        assertEquals(true, scoreCheckedResponse(i, "Hello "))
        assertEquals(true, scoreCheckedResponse(i, "\tHello\r\n"))
        assertEquals(true, scoreCheckedResponse(item(listOf("two words")), " Two words "))
        assertEquals(true, scoreCheckedResponse(item(listOf("two words")), " Two  words "))
        assertEquals(true, scoreCheckedResponse(item(listOf("two words")), "two\u00a0words"))
        assertEquals(true, scoreCheckedResponse(item(listOf("two\u00a0words")), "two words"))
        assertEquals(false, scoreCheckedResponse(i, " Hel lo "))
        assertEquals(true, scoreCheckedResponse(i, " HELLO "))
        assertEquals(true, scoreCheckedResponse(i, " Hello! "))
    }

    @Test fun alphabetVariantsStressAndUnicodeCompositionAreAllowed() {
        val i = item(listOf("\u0451"))
        for (answer in listOf("\u0451", "\u0435", "\u0401", "\u0415", "\u0435\u0301"))
            assertEquals(true, scoreCheckedResponse(i, answer))
        // NFC: е + combining diaeresis is ё, which counts as е.
        assertEquals(true, scoreCheckedResponse(i, "\u0435\u0308"))
        assertEquals(true, scoreCheckedResponse(item(listOf("a\u0451")), "a\u0415"))
        assertEquals("(hello)", normalizeTypedResponse("(Hello)"))
        assertEquals("hello", normalizeTypedResponse(normalizeTypedResponse("He\u0301llo")))
        // Simple first-letter case applies to a full code point, not half a surrogate pair.
        val upper = String(Character.toChars(0x10400))
        val lower = String(Character.toChars(0x10428))
        assertEquals(lower, normalizeTypedResponse(upper))
    }

    @Test fun allClosedTypedKindsUseFiniteKeysAndUnverifiedDictationAndOpenWritingStayUnavailable() {
        for (kind in listOf("TYPED_FORM", "TYPED_TRANSFORMATION", "TYPED_TRANSLATION")) {
            assertEquals(true, scoreCheckedResponse(item(kind = kind), "Hi"))
            assertEquals(false, scoreCheckedResponse(item(kind = kind), "Other response"))
        }
        assertNull(scoreCheckedResponse(item(kind = "FREE_WRITING"), "Hi"))
        val dictation = item(kind = "TYPED_DICTATION").copy(dictationAudioAssetId = "unverified-catalog-id")
        assertNull(scoreCheckedResponse(dictation, "Hello"))
        assertTrue(typedItemDefects(dictation).any { it.contains("verified clip") })
        val choice = item().copy(kind = "LETTER_IDENTITY", options = listOf("Hello", "Other"), typedAnswerKey = null)
        assertEquals(true, scoreCheckedResponse(choice, "Hello"))
        assertEquals(false, scoreCheckedResponse(choice, "Other"))
        assertNull(scoreCheckedResponse(choice, "hello"))
        assertNull(scoreCheckedResponse(choice, "Not an option"))
    }

    @Test fun everyOtherUtf16CharacterIsPreservedAfterTheFirstLetter() {
        // The first letter is fixed; no later character may gain case folding,
        // decomposition, punctuation stripping, whitespace repair or fuzzy matching.
        for (code in 0..0xffff) {
            val expected = when (code) {
                0x0301 -> "q"
                0x0401 -> "q" + 0x0415.toChar()
                0x0451 -> "q" + 0x0435.toChar()
                else -> "q" + code.toChar()
            }
            assertEquals("Code point $code", expected, normalizeTypedResponse("q" + code.toChar()))
        }
    }

    @Test fun malformedUnreviewedChangedAndAmbiguousKeysFailClosed() {
        val i = item(); val k = i.typedAnswerKey!!
        val keys = listOf(k.copy(review = null), k.copy(id = ""), k.copy(version = 0), k.copy(schema = 2),
            k.copy(acceptedAnswers = emptyList()), k.copy(acceptedAnswers = listOf("Hello", "Hello")),
            k.copy(acceptedAnswers = listOf("Hello", " ")), k.copy(acceptedAnswers = listOf("Hello", "Changed")),
            k.copy(review = k.review!!.copy(reviewer = "")), k.copy(review = k.review.copy(status = "REJECTED")),
            k.copy(review = k.review.copy(reviewedDigest = "0".repeat(64))))
        for (key in keys) {
            val changed = i.copy(typedAnswerKey = key)
            assertTrue(typedItemDefects(changed).isNotEmpty())
            assertNull(scoreCheckedResponse(changed, "Hello"))
        }
        assertNull(scoreCheckedResponse(i.copy(typedAnswerKey = null), "Hello"))
        assertNull(scoreCheckedResponse(i.copy(answer = "Not listed"), "Hello"))
        assertNull(scoreCheckedResponse(i.copy(options = listOf("Hello")), "Hello"))
        assertNull(scoreCheckedResponse(i.copy(dictationAudioAssetId = "unexpected"), "Hello"))
        assertNull(scoreCheckedResponse(item(listOf("\u0301")), "\u0301"))
        assertTrue(typedItemDefects(i.copy(kind = "LETTER_IDENTITY")).isNotEmpty())
    }

    @Test fun schemaRoundTripsAndKeyIdentityVariantsAndVersionBindAllRelevantDigests() {
        val i = item(); val key = i.typedAnswerKey!!
        assertEquals(i, Json.decodeFromString(V2CheckItem.serializer(), Json.encodeToString(V2CheckItem.serializer(), i)))
        val p = pack(); val original = p.items.first()
        val candidate = i.copy(id = original.id, objectiveId = original.objectiveId)
        val base = p.copy(items = p.items.map { if (it.id == original.id) candidate else it })
        val number = p.units.first { u -> u.objectives.any { it.id == original.objectiveId } }.number
        for (changed in listOf(key.copy(id = "other-key"), key.copy(version = 2), key.copy(acceptedAnswers = listOf("Hello", "Greetings")))) {
            val replacement = candidate.copy(typedAnswerKey = reviewed(changed))
            val next = p.copy(items = p.items.map { if (it.id == original.id) replacement else it })
            assertNotEquals(typedAnswerKeyDigest(key), typedAnswerKeyDigest(changed))
            assertNotEquals(V2Validator.checkItemContentDigest(candidate), V2Validator.checkItemContentDigest(replacement))
            assertNotEquals(V2Validator.unitContentReviewDigest(base, number), V2Validator.unitContentReviewDigest(next, number))
            assertNotEquals(V2Validator.contentReviewDigest(base), V2Validator.contentReviewDigest(next))
        }
        // Review metadata is not content and cannot sign a changed key into validity.
        val metadataOnly = i.copy(typedAnswerKey = key.copy(review = key.review!!.copy(reviewer = "Another fixture reviewer")))
        assertEquals(V2Validator.checkItemContentDigest(i), V2Validator.checkItemContentDigest(metadataOnly))
        assertNotEquals(closedResponseRuleDigest(), typedResponseRuleDigest())
        assertNull(original.typedAnswerKey)
    }

    @Test fun packValidatorChecksKeysAndEveryAcceptedAlphabetVariantSourceBinding() {
        val p = pack()
        val objective = p.units.first().objectives.first().id
        val valid = item().copy(objectiveId = objective)
        val invalid = valid.copy(typedAnswerKey = valid.typedAnswerKey!!.copy(review = null))
        assertTrue(V2Validator.validate(p.copy(items = p.items + invalid)).errors.any { it.contains("unreviewed or changed") })
        val letter = p.letters.first()
        val sourced = item(listOf(letter.uppercase, letter.lowercase)).copy(objectiveId = objective, sourceId = letter.sourceId)
        assertFalse(V2Validator.validate(p.copy(items = p.items + sourced)).errors.any { it.contains("accepted answer has no admitted source binding") })
        val unbound = sourced.copy(sourceId = "src-app-english-v2")
        assertTrue(V2Validator.validate(p.copy(items = p.items + unbound)).errors.any { it.contains("accepted answer has no admitted source binding") })
        // T16c-n2 expectation change (owner decision D39b): old: the synthetic English fixture produced no "Typed item" errors.
        // New: every typed item must cite the frozen cell or line its key comes from, and this synthetic key has no frozen
        // source, so the only typed error is the missing citation; every other typed check still passes.
        val typedErrors = V2Validator.validate(p.copy(items = p.items + valid)).errors.filter { it.contains("Typed item") }
        assertEquals(listOf("Typed item typed-fixture cites no frozen cell or line for its key"), typedErrors)
    }

    /** Owner report 12/10/2026: correct й, ъ, ь answers in the Unit 1 test were marked wrong (7 of 10 every time). */
    @Test fun unit1TypedLettersAcceptWhatPhoneKeyboardsAndHandwritingActuallySend() {
        val p = pack()
        val plan = unitTestPlan(p, p.unit(1)!!)!!
        val typed = plan.itemIds.take(3).map { p.item(it)!! }
        assertEquals(listOf("\u0439", "\u044a", "\u044c"), typed.map { it.answer })
        for (item in typed) {
            val lower = item.answer; val upper = lower.uppercase()
            val variants = listOf(lower, upper, " $lower ", "$upper$lower", "$upper $lower", "$upper/$lower", "$upper, $lower",
                "$lower\u200b", "\ufeff$lower", "$lower.", "\u00a0$upper\u00a0")
            for (v in variants) assertEquals("${item.id} <$v>", true, scoreCheckedResponse(item, v))
        }
        val shortI = typed[0]
        assertEquals(true, scoreCheckedResponse(shortI, "\u0438\u0306"))           // и + combining breve
        assertEquals(true, scoreCheckedResponse(shortI, "\u0418\u0306\u0438\u0306")) // Й й, both decomposed
        assertEquals(true, scoreCheckedResponse(typed[2], "b"))                    // handwriting reads ь as Latin b
        // Still wrong: another letter, or two different letters.
        assertEquals(false, scoreCheckedResponse(shortI, "\u0438"))
        assertEquals(false, scoreCheckedResponse(typed[1], "\u044c"))
        assertEquals(false, scoreCheckedResponse(typed[2], "\u044a"))
        assertEquals(false, scoreCheckedResponse(shortI, "\u0439\u0439\u0439"))
        assertEquals(false, scoreCheckedResponse(shortI, "\u0419\u044c"))
    }

    @Test fun latinLookAlikesCountOnlyForCyrillicKeysAndEveryShippedKeyStillScores() {
        val home = item(listOf("\u0434\u043e\u043c"))
        assertEquals(true, scoreCheckedResponse(home, "\u0434o\u043c"))  // Latin o
        assertTrue(responseHasLatinLetters(home, "\u0434o\u043c"))
        assertFalse(responseHasLatinLetters(home, "\u0434\u043e\u043c"))
        assertEquals(false, scoreCheckedResponse(item(listOf("Hello")), "Hell\u043e")) // English key: no mapping
        val p = pack()
        for (i in p.items.filter { it.isTypedResponse() && typedItemDefects(it).isEmpty() }) for (key in i.typedAnswerKey!!.acceptedAnswers) {
            assertEquals(i.id, true, scoreCheckedResponse(i, key))
            assertEquals(i.id, true, scoreCheckedResponse(i, " ${key.uppercase()} "))
            assertEquals(i.id, true, scoreCheckedResponse(i, key.replace('\u00a0', ' ')))
        }
    }
}
