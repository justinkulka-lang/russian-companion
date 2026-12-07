package dev.russiancompanion.v2

import dev.russiancompanion.v2.audio.*
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.scoreCheckedResponse
import dev.russiancompanion.v2.curriculum.V2AssessmentDiagnostics
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.Base64

/**
 * T-AUDIO-1 (owner decisions D35, D36d; owner ruling 2026-11-24 on first-letter case): the owner listen-checked all 34
 * EXISTING_CLIP_CANDIDATE clips and marked every one MATCH. Each block sheet (1-6) is current, its results file records the
 * D35 decision for every sheet clip among the 34 in the schema-1 export format, and the committed registry is exactly what
 * listenCheckRecords makes of those results. Sheet clips outside the decided set stay undecided (open).
 * T-AUDIO-2 phase 2 (D110a): 73 D107 AUTO-PASS MATCH rows are appended (existing 34 D35 rows untouched). Verified-unbound
 * clips are the 5 historical D35 rows plus 6 D107 rows with no eligible EXAMPLE/ITEM target.
 */
class AudioVerificationBindingTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }.canonicalFile
    private val assets = File(root, "app/src/main/assets")
    private val pack by lazy { V2PackLoader.parse(File(assets, "content/v2-curriculum.json").readText()) }
    private val clips by lazy { loadCatalogClips(assets) }
    private val owner by lazy { Json.parseToJsonElement(File(root, "audit/listen-check/owner-verified-clips.json").readText()).jsonObject }
    private val ownerResults by lazy { owner.getValue("results").jsonArray.map { it.jsonObject } }
    private fun field(o: kotlinx.serialization.json.JsonObject, name: String) = o.getValue(name).jsonPrimitive.content
    private val d35At = "2026-11-23T21:22:00Z"
    private val d107At = "2026-12-06T12:00:00Z"
    // T-AUDIO-2 phase 2 (D110a): units that gained verified clips but have no exact frozen key for a dictation.
    private val dictationDeferredUnits = setOf(7, 20, 22)

    @Test fun requiredDictationsUseOnlyTheirBoundOwnerVerifiedClipAndHiddenFrozenKey() {
        val registry = Json.decodeFromString<V2AudioVerificationRegistry>(
            File(assets, "content/audio-verification.json").readText(),
        )
        val catalog = clips.associateBy { it.id }
        val audio = VerifiedWordAudio(registry, pack, catalog)
        val unitsWithClips = verifiedAudioByUnit(registry)
        val (summaries, signals) = V2AssessmentDiagnostics.audit(pack, unitsWithClips)
        // T-AUDIO-2 phase 2 (D110a): 17 -> 24 units carry at least one verified binding after the AUTO-PASS bundle.
        assertEquals(24, unitsWithClips.size)
        val minimums = signals.filter { it.rule in setOf("A2_23_DICTATION_MINIMUM", "A2_23_TYPED_MINIMUM", "A2_23_CHECKED_MINIMUM") }
        // T-AUDIO-2 phase 2 (D110a) expectation change: A2_23_DICTATION_MINIMUM fires only for units 7, 20 and 22
        // (verified clip, no exact frozen key). Typed/checked minima stay clear.
        assertEquals(dictationDeferredUnits, minimums.filter { it.rule == "A2_23_DICTATION_MINIMUM" }.mapNotNull { it.unit }.toSet())
        assertTrue(minimums.filter { it.rule != "A2_23_DICTATION_MINIMUM" }.toString(),
            minimums.none { it.rule != "A2_23_DICTATION_MINIMUM" })
        val dictation = pack.items.filter { it.kind == "TYPED_DICTATION" }
        // T-AUDIO-2 phase 2 (D110a): 17 -> 21 required dictations (units 13, 18, 21, 25 gained one each).
        assertEquals(21, dictation.size)
        assertEquals(unitsWithClips.keys - dictationDeferredUnits, dictation.map { item ->
            pack.units.single { unit -> unit.objectives.any { item.id in it.checkItemIds } }.number
        }.toSet())
        for (item in dictation) {
            val unit = pack.units.single { unit -> unit.objectives.any { item.id in it.checkItemIds } }
            val allSteps = unit.sessions.flatMap { it.steps }
            val step = allSteps.single { item.id in it.itemIds }
            val session = unit.sessions.single { step in it.steps }
            assertEquals(item.id, "CHECK", step.kind)
            assertEquals(item.id, session.steps.first(), step)
            val objective = unit.objectives.single { it.id == item.objectiveId }
            assertTrue(item.id, objective.gating)
            val examples = pack.examples.associateBy { it.id }
            val shownBefore = allSteps.takeWhile { it.id != step.id }
                .filter { it.kind == "TEACH" && it.id in objective.instructionStepIds }
                .flatMap { teaching -> listOf(teaching.body) + teaching.exampleIds.mapNotNull { examples[it]?.display } }
            assertTrue(item.id, shownBefore.any { text ->
                text.split(Regex("[^\\p{L}\\p{M}]+")).any { audioMatchKey(it) == audioMatchKey(item.answer) }
            })
            val clip = catalog.getValue(item.dictationAudioAssetId!!)
            assertEquals(item.id, clip.text, item.answer)
            assertEquals(item.id, listOf(clip.text), item.typedAnswerKey!!.acceptedAnswers)
            assertEquals(item.id, "audio/${clip.id}.ogg", audio.dictation(item))
            assertNull(audio.dictation(item.copy(dictationClipSha256 = "0".repeat(64))))
            assertEquals(true, scoreCheckedResponse(item, clip.text))
            assertFalse(item.answer in item.prompt)
            if (item.id == "u2-i-dictation") {
                // T21-FIX (D90), superseded by D92a: post-answer feedback explains the spelling of the homophone.
                assertEquals("Type the word you hear. It means cat.", item.prompt)
                // DELTA-FIX (D103, DELTA-02) expectation change: the feedback no longer pairs the later u2-i-type-код key with
                // its meaning; the exact owner-specified wording replaces it.
                assertEquals("${item.answer} means cat. A final т and д can sound the same, so the meaning tells you which letter to write.",
                    item.feedback)
            } else {
                assertFalse(item.answer in item.feedback)
            }
            assertEquals(1, summaries.single { it.unit == unit.number }.boundDictationItems)
        }
    }

    /** Clips on each sheet that are not among the 34 and so have no decision. */
    private val open = mapOf(
        1 to setOf("rus-0b80646c", "rus-e58e0540", "rus-055bec5e", "rus-eb558d72", "rus-ec38496b", "rus-43455517", "rus-a4fd7810"),
        2 to setOf("rus-a4fd7810"), 3 to emptySet(), 4 to emptySet(), 5 to emptySet(), 6 to setOf("rus-0b80646c", "rus-e58e0540"),
    )

    /** Owner-verified clips no letter, example or item shows (manifest uses are teaching or reference text only). */
    private val unbound = mapOf(
        "rus-1267a652" to "A04-015", "rus-80cf7d55" to "A05-013",
        // T18de (D52a, D66): A24-007 -> A24-005 for the same clip.
        "rus-12eda911" to "A09-001", "rus-8a9989d5" to "A11-007", "rus-8e14f567" to "A24-005",
        // T-AUDIO-2 phase 2 (D110a): six AUTO-PASS clips with no eligible EXAMPLE/ITEM target.
        "rus-9457577b" to "A06-029", "rus-dfec6e30" to "A09-018", "rus-071fd125" to "A09-021",
        "rus-fcd18eff" to "A09-022", "rus-92e38c28" to "A16-005", "rus-831bbc21" to "A18-015",
    )

    @Test fun theThirtyFourOwnerResultsMatchTheBundledClipsAndTheManifest() {
        assertEquals(1, owner.getValue("schema").jsonPrimitive.int)
        // T-AUDIO-2 phase 2 (D110a): 34 D35 rows + 73 D107 AUTO-PASS rows (existing D35 rows untouched).
        assertEquals(107, ownerResults.size)
        assertEquals(107, ownerResults.map { field(it, "clipId") }.distinct().size)
        val byId = clips.associateBy { it.id }
        val manifest = File(root, "docs/audio/audio-manifest.csv").readLines()
        val d35 = ownerResults.filter { field(it, "recordedAt") == d35At }
        val d107 = ownerResults.filter { field(it, "recordedAt") == d107At }
        assertEquals(34, d35.size)
        assertEquals(73, d107.size)
        for (r in ownerResults) {
            val id = field(r, "clipId")
            assertEquals(id, sha256Hex(clipFile(assets, id).readBytes()), field(r, "clipSha256"))
            assertEquals(id, byId.getValue(id).text, field(r, "text"))
            assertEquals(listOf("MATCH", "OWNER"), listOf(field(r, "decision"), field(r, "verifier")))
            assertTrue(id, field(r, "recordedAt") in setOf(d35At, d107At))
            // D52a: the manifestId is a locator only (binding is by clip ID and SHA-256, OwnerResultsBindByClipTest); it must still
            // point at the clip's current row, so a renumbering is caught and the locator updated.
            assertEquals(id, 1, manifest.count { it.startsWith(field(r, "manifestId") + ",") && it.contains(",$id,") })
        }
        // Historical D35 rows keep their recordedAt; D107 rows use the phase-2 sign-off timestamp.
        assertTrue(d35.all { field(it, "recordedAt") == d35At })
        assertTrue(d107.all { field(it, "recordedAt") == d107At })
    }

    @Test fun everySheetIsCurrentAndItsResultsRecordTheD35DecisionsOnly() {
        val verified = ownerResults.associate { field(it, "clipId") to field(it, "clipSha256") }
        val ownerDecisions = ownerResults.map { result ->
            ListenCheckResult(field(result, "clipId"), field(result, "clipSha256"), field(result, "text"),
                field(result, "decision"), field(result, "verifier"), field(result, "recordedAt"))
        }
        val decisionSheets = (1..6).map { block ->
            val file = File(root, "audit/listen-check/block$block-results.json")
            Json.decodeFromString(ListenCheckExport.serializer(), file.readText())
        }.flatMap { export -> export.results.map { it to export.sheet } }.groupBy({ it.first }, { it.second })
        val expected = mutableListOf<V2AudioVerificationRecord>()
        for (block in 1..6) {
            val sheet = "block$block"
            val candidates = listenCheckCandidates(pack, blockUnits(block), clips)
            val committed = File(root, "audit/listen-check/$sheet.html").readText()
            val wavs = Regex("src=\"data:audio/wav;base64,([A-Za-z0-9+/=]+)\"").findAll(committed)
                .map { Base64.getDecoder().decode(it.groupValues[1]) }.toList()
            assertEquals(sheet, candidates.size, wavs.size)
            val wavById = candidates.map { it.clipId }.zip(wavs).toMap()
            val fresh = listenCheckSheetHtml(sheet, "Block $block listen-check", candidates, { clipFile(assets, it).readBytes() }) { wavById.getValue(it) }
            assertEquals("audit/listen-check/$sheet.html is stale; run generateListenCheckSheet -PlistenCheckBlock=$block", fresh, committed)
            val text = File(root, "audit/listen-check/$sheet-results.json").readText()
            val export = Json.decodeFromString(ListenCheckExport.serializer(), text)
            // T14-A1 (D82a, D52a): preserve the historical exports. New word uses inherit the same clip decision.
            assertEquals(sheet, sheet, export.sheet)
            assertTrue(sheet, export.results.all { it in ownerDecisions })
            assertTrue(sheet, candidates.map { it.clipId }.containsAll(export.results.map { it.clipId }))
            assertEquals(sheet, open.getValue(block), candidates.map { it.clipId }.filter { it !in verified }.toSet())
            assertTrue(export.results.all { it.decision == "MATCH" && it.verifier == "OWNER" && it.recordedAt == d35At &&
                it.clipSha256 == verified[it.clipId] })
            expected += ownerWordBindings(sheet, candidates, ownerDecisions, decisionSheets)
        }
        val registry = Json.decodeFromString(V2AudioVerificationRegistry.serializer(), File(assets, "content/audio-verification.json").readText())
        // T21-FIX (D90): check order can change the order of a clip's uses. Compare every binding and its multiplicity.
        assertEquals(expected.groupingBy { it }.eachCount(), registry.records.groupingBy { it }.eachCount())
        // RA-FIX (RA-06): the plan's verified target count was 179; the registry has 178.
        val plan = File(root, "docs/audio/AUDIO_PLAN.md").readText()
        val plannedTargets = Regex("The registry has ([0-9]+) targets").findAll(plan).single().groupValues[1].toInt()
        assertEquals(registry.records.size, plannedTargets)
        // FS21: every citation identifies an export that actually contains the exact result.
        registry.records.forEach { record ->
            val result = ownerDecisions.single {
                it.clipId == record.clipId && it.clipSha256 == record.clipSha256 &&
                    it.text == record.text && it.recordedAt == record.recordedAt && it.verifier == record.verifier
            }
            if (record.sheet != null) assertTrue(record.targetId, record.sheet in decisionSheets[result].orEmpty())
            else assertTrue(record.targetId, decisionSheets[result].isNullOrEmpty())
        }
        assertEquals(emptyList<String>(), audioVerificationDefects(registry, pack, clips.associateBy { it.id }))
        // T-AUDIO-2 phase 2 (D110a): 29 -> 96 bound clips, 5 -> 11 verified without an eligible target.
        assertEquals(verified.keys - unbound.keys, registry.records.map { it.clipId }.toSet())
        assertEquals(96, registry.records.map { it.clipId }.distinct().size)
        assertTrue(registry.records.none { it.targetKind == "LETTER" })
    }

    @Test fun audioLabsOnlyOfferVerifiedModelsAndDictationsAfterTeaching() {
        val registry = Json.decodeFromString<V2AudioVerificationRegistry>(
            File(assets, "content/audio-verification.json").readText(),
        )
        val audio = VerifiedWordAudio(registry, pack, clips.associateBy { it.id })
        val dictations = mutableListOf<String>()
        val models = mutableListOf<VerifiedLessonClip>()
        for (unit in pack.units) {
            val blank = referenceSearchLearner(unit.number)
                .copy(startingPoint = dev.russiancompanion.v2.curriculum.V2StartingPoint.RESUME_FROM_BOOK)
            val learner = blank.copy(completedStepIds = unit.sessions.flatMap { it.steps }.map { it.id }.toSet())
            val listening = dev.russiancompanion.v2.curriculum.practiceLabSnapshot(pack, learner, "listening", audio = audio)
            assertEquals(listening.items.isNotEmpty(), listening.offer?.runnable)
            listening.items.forEach { item ->
                assertEquals("TYPED_DICTATION", item.kind)
                assertNotNull(audio.dictation(item)?.let(audio::verifiedClip))
                dictations += item.id
            }
            assertFalse(dev.russiancompanion.v2.curriculum.practiceLabSnapshot(pack, blank, "listening", audio = audio).offer!!.runnable)
            assertFalse(dev.russiancompanion.v2.curriculum.practiceLabSnapshot(pack, learner, "listening").offer!!.runnable)
            val pronunciation = pronunciationTargets(pack, learner, audio)
            pronunciation.forEach { target ->
                assertEquals(target.clip, audio.verifiedClip(target.clip.reference))
                models += target.clip
            }
            assertTrue(pronunciationTargets(pack, blank, audio).isEmpty())
            assertTrue(pronunciationTargets(pack, learner, null).isEmpty())
        }
        // T-AUDIO-2 phase 2 (D110a): 17 -> 21 listening-lab dictations.
        assertEquals(21, dictations.distinct().size)
        assertTrue(models.isNotEmpty())
        val unitTwoSteps = pack.units.single { it.number == 2 }.sessions.flatMap { it.steps }.map { it.id }.toSet()
        val locked = referenceSearchLearner(2).copy(completedStepIds = unitTwoSteps)
        assertFalse(dev.russiancompanion.v2.curriculum.practiceLabSnapshot(pack, locked, "listening", audio = audio).offer!!.runnable)
        assertTrue(pronunciationTargets(pack, locked, audio).isEmpty())
    }

    @Test fun firstLetterCaseIsTheOnlyAddedDifference() {
        // The capitalized Unit 5 question word binds to the lowercase catalog clip (owner ruling 2026-11-24).
        val gde = clips.single { it.id == "rus-2aaba201" }
        assertEquals("где", gde.text)
        assertEquals(listOf("Где"), audioTargetTexts(pack, "EXAMPLE", "ex-u5-q-gde"))
        val ok = V2AudioVerificationRecord(gde.id, gde.sha256, gde.text, 5, "EXAMPLE", "ex-u5-q-gde", OWNER_LISTEN_VERIFIED, "OWNER", d35At, "block1")
        val map = clips.associateBy { it.id }
        assertEquals(emptyList<String>(), audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(ok)), pack, map))
        assertEquals(audioMatchKey("Где"), audioMatchKey("где"))
        // T-AUDIO-1a expectation change (owner decision D48): old: any stress-mark difference matched (stressFree). New: only in
        // a word with exactly one vowel letter; где has one, so the stressed and plain forms still match.
        assertEquals(audioMatchKey("где́"), audioMatchKey("Где"))
        assertEquals(audioMatchKey("до́м"), audioMatchKey("дом"))
        // A word with more than one vowel letter must match its stress exactly: за́мок (castle) is not замо́к (lock), and
        // neither is the unmarked замок; ё is not е.
        assertNotEquals(audioMatchKey("за́мок"), audioMatchKey("замо́к"))
        assertNotEquals(audioMatchKey("за́мок"), audioMatchKey("замок"))
        assertNotEquals(audioMatchKey("её"), audioMatchKey("ее"))
        assertNotEquals(audioMatchKey("ёж"), audioMatchKey("еж"))
        // Whitespace is trimmed at the ends only.
        assertEquals(audioMatchKey(" дом "), audioMatchKey("дом"))
        assertNotEquals(audioMatchKey("мой стол"), audioMatchKey("мой  стол"))
        // A multi-vowel record whose stress differs from its target fails the registry check; with matching stress it binds.
        val zamokPack = pack.copy(examples = pack.examples.map { if (it.id == "ex-u5-q-gde") it.copy(display = "за́мок") else it })
        val zamokClip = V2CatalogClip(gde.id, "замо́к", gde.sha256)
        val zamokMap = map + (gde.id to zamokClip)
        val zamok = ok.copy(text = "замо́к")
        assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(zamok)), zamokPack, zamokMap)
            .any { "is not the target's text" in it })
        val castlePack = pack.copy(examples = pack.examples.map { if (it.id == "ex-u5-q-gde") it.copy(display = "замо́к") else it })
        assertEquals(emptyList<String>(), audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(zamok)), castlePack, zamokMap))
        // A record text that differs from a multi-vowel catalog text by its stress mark is not the clip's text either.
        assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(zamok.copy(text = "за́мок"))), castlePack, zamokMap)
            .any { "differs from the clip's catalog text" in it })
        // Any other case difference, or a different letter, is a different text.
        for (other in listOf("ГДЕ", "гДе", "гдЕ", "Гда")) assertNotEquals(other, audioMatchKey("где"), audioMatchKey(other))
        val shouted = pack.copy(examples = pack.examples.map { if (it.id == "ex-u5-q-gde") it.copy(display = "ГДЕ") else it })
        assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(ok)), shouted, map).isNotEmpty())
        // The record's own text must still equal the clip's catalog text (stress marks aside), not merely its key.
        assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(ok.copy(text = "Где"))), pack, map).isNotEmpty())
    }

    /**
     * D48: the narrowed stress rule keeps every binding. Multi-vowel D107 clips must match stress exactly; one-vowel clips
     * may still use the stress allowance.
     */
    @Test fun everyBindingSurvivesTheNarrowedStressRule() {
        val registry = Json.decodeFromString(V2AudioVerificationRegistry.serializer(), File(assets, "content/audio-verification.json").readText())
        // T18de (D52a, D66): 104 -> 105 target bindings when the owner-verified clip also binds to the typed particle.
        // T14-A1 (D82a): 105 -> 179 bindings with visible cues and dictation.
        // AF-2 / FS19: 179 -> 178 after removing the binding for the retired dictionary control.
        // T-AUDIO-2 phase 2 (D110a): 178 -> 406 bindings after the AUTO-PASS bundle.
        assertEquals(406, registry.records.size)
        assertEquals(emptyList<String>(), audioVerificationDefects(registry, pack, clips.associateBy { it.id }))
        val vowels = "аеёиоуыэюяАЕЁИОУЫЭЮЯ"
        // T-AUDIO-2 phase 2 (D110a) expectation change: multi-vowel verified words are allowed; D48 still requires exact
        // stress for those, which audioVerificationDefects already enforces above.
        assertTrue(registry.records.map { it.text }.distinct().any { t -> stressFree(t).count { it in vowels } > 1 })
        val stressOnly = registry.records.count { r ->
            val targets = audioTargetTexts(pack, r.targetKind, r.targetId)!!
            targets.none { audioMatchKey(it) == audioMatchKey(r.text) && stressFree(it) == it } &&
                targets.any { audioMatchKey(it) == audioMatchKey(r.text) }
        }
        // T14-A1 (D82a): 25 -> 44 matches use the one-vowel stress allowance.
        // T-AUDIO-2 phase 2 (D110a): 44 -> 205 after multi-unit AUTO-PASS bindings.
        assertEquals(205, stressOnly)
    }

    @Test fun manifestStatusesFollowTheOwnerResultsAndTheRegistry() {
        val header = File(root, "docs/audio/audio-manifest.csv").readLines().first().split(",")
        assertEquals(listOf("id", "priority", "first_unit", "units", "kind", "text", "status", "clip", "clip_text", "flags", "where"), header)
        val rows = csvRows(File(root, "docs/audio/audio-manifest.csv").readText()).drop(1)
        // T17g (owner decision D52a) expectation change, old -> new: the owner result's row was looked up by its manifestId; now
        // by its clip (a result binds by clip ID and SHA-256; manifestId is a locator only, checked for currency in
        // theThirtyFourOwnerResultsMatchTheBundledClipsAndTheManifest). The status and note assertions are unchanged.
        for (r in ownerResults) {
            val row = rows.single { it[7] == field(r, "clipId") }
            val status = if (field(r, "clipId") in unbound) "VERIFIED" else "BOUND"
            assertEquals(row[0], status, row[6])
            // T-AUDIO-2 phase 2 (D110a): D35 rows keep the historical note; D107 rows cite AUTO-PASS.
            val note = row[9]
            assertTrue(row[0], note.contains("owner listen-check MATCH (D35)") || note.contains("D107 AUTO-PASS"))
        }
        assertEquals(unbound.values.toSet(), rows.filter { it[6] == "VERIFIED" }.map { it[0] }.toSet())
        // T-AUDIO-2 phase 2 (D110a): 29 -> 96 BOUND rows; 5 -> 11 VERIFIED-unbound.
        assertEquals(96, rows.count { it[6] == "BOUND" })
        assertEquals(11, rows.count { it[6] == "VERIFIED" })
        assertEquals(0, rows.count { it[6] == "EXISTING_CLIP_CANDIDATE" })
    }

    /** Minimal RFC 4180 reader: quoted fields may hold commas, quotes and line breaks. */
    private fun csvRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>(); var row = mutableListOf<String>(); val cell = StringBuilder()
        var quoted = false; var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                quoted && c == '"' && i + 1 < text.length && text[i + 1] == '"' -> { cell.append('"'); i++ }
                c == '"' -> quoted = !quoted
                !quoted && c == ',' -> { row += cell.toString(); cell.clear() }
                !quoted && (c == '\n' || c == '\r') -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    row += cell.toString(); cell.clear(); rows += row; row = mutableListOf()
                }
                else -> cell.append(c)
            }
            i++
        }
        if (cell.isNotEmpty() || row.isNotEmpty()) { row += cell.toString(); rows += row }
        return rows
    }
}
