package dev.russiancompanion.v2

import dev.russiancompanion.v2.audio.*
import dev.russiancompanion.v2.curriculum.V2PackLoader
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.util.Base64

/** A2-17 per-clip verification record and the A2-18 offline Block 1 listen-check sheet. */
class ListenCheckSheetTest {
    private val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }.canonicalFile
    private val assets = File(root, "app/src/main/assets")
    private val pack by lazy { V2PackLoader.parse(File(assets, "content/v2-curriculum.json").readText()) }
    private val clips by lazy { loadCatalogClips(assets) }
    private val candidates by lazy { listenCheckCandidates(pack, blockUnits(1), clips) }

    @Test fun block1CandidatesAreExactTextMatchesShownInUnitsOneToFive() {
        assertEquals(1..5, blockUnits(1)); assertEquals(26..30, blockUnits(6))
        // T-AUDIO-1 expectation change (owner ruling 2026-11-24): 17 -> 21. A clip now also matches a shown text that differs
        // from its catalog text only in the case of the first letter, which adds the Unit 5 question words (где, как, кто,
        // что) shown capitalized; the 17 clips matched before are still candidates.
        // T14-A1 (D82a): 21 -> 22 with a displayed word cue.
        // T-AUDIO-2 phase 2 (D110a): 22 -> 38 after the AUTO-PASS bundle.
        assertEquals(38, candidates.size)
        assertEquals(candidates.map { it.clipId }.distinct(), candidates.map { it.clipId })
        val byId = clips.associateBy { it.id }
        for (c in candidates) {
            assertEquals(byId.getValue(c.clipId).sha256, c.clipSha256)
            assertEquals(sha256Hex(clipFile(assets, c.clipId).readBytes()), c.clipSha256)
            assertTrue(c.uses.isNotEmpty() && c.uses.all { it.unitNumber in 1..5 })
            // Every use really shows this text (stress marks ignored, nothing else normalized).
            // T-AUDIO-1 expectation change (owner ruling 2026-11-24): stressFree equality -> audioMatchKey equality, which
            // also ignores the case of the first letter only.
            // T-AUDIO-1a expectation change (owner decision D48): audioMatchKey ignores stress marks only in a one-vowel word
            // (was: in every word); the Block 1 candidates are all one-vowel words, so the same 21 still match.
            for (use in c.uses) assertTrue(audioTargetTexts(pack, use.targetKind, use.targetId)!!.any { audioMatchKey(it) == audioMatchKey(c.text) })
        }
        assertTrue(candidates.any { c -> c.uses.any { it.targetKind == "LETTER" } })
        // A later block draws its own candidates; nothing from Units 1–5 leaks into it.
        assertTrue(listenCheckCandidates(pack, blockUnits(2), clips).all { c -> c.uses.all { it.unitNumber in 6..10 } })
    }

    @Test fun committedSheetIsCurrentOfflineAndOffersMatchNoMatchUnsureAndExport() {
        val committed = File(root, "audit/listen-check/block1.html").readText()
        // WAV copies are made by ffmpeg at generation time; here each one must have its Ogg clip's shape.
        val wavs = Regex("src=\"data:audio/wav;base64,([A-Za-z0-9+/=]+)\"").findAll(committed).map { Base64.getDecoder().decode(it.groupValues[1]) }.toList()
        assertEquals(candidates.size, wavs.size)
        val wavById = candidates.map { it.clipId }.zip(wavs).toMap()
        for (c in candidates) {
            val shape = oggVorbisShape(clipFile(assets, c.clipId).readBytes())
            val wavShape = wavPcm16Shape(wavById.getValue(c.clipId))
            assertNotNull(c.clipId, shape)
            assertNotNull(c.clipId, wavShape)
            // T-AUDIO-2 phase 2: libvorbis granule includes the standard 128-sample encoder delay that ffmpeg PCM drops.
            assertEquals(c.clipId, shape!!.channels, wavShape!!.channels)
            assertEquals(c.clipId, shape.sampleRate, wavShape.sampleRate)
            assertTrue(c.clipId, shape.samples == wavShape.samples || shape.samples == wavShape.samples + 128L)
        }
        val ogg = { id: String -> clipFile(assets, id).readBytes() }
        val fresh = listenCheckSheetHtml("block1", "Block 1 listen-check", candidates, ogg) { wavById.getValue(it) }
        assertEquals("audit/listen-check/block1.html is stale; run generateListenCheckSheet -PlistenCheckBlock=1", fresh, committed)
        assertEquals(fresh, listenCheckSheetHtml("block1", "Block 1 listen-check", candidates, ogg) { wavById.getValue(it) })
        // A WAV copy with another rate or length, or a non-PCM file, is refused.
        val first = wavById.getValue(candidates.first().clipId)
        val otherRate = first.copyOf().also { it[24] = (it[24] + 1).toByte() }
        // A well-formed WAV one sample short is refused for its length alone.
        val shorter = first.copyOf(first.size - 2).also { w ->
            fun put(at: Int, v: Int) { for (i in 0..3) w[at + i] = (v shr (8 * i)).toByte() }
            put(4, w.size - 8); put(40, w.size - 44) }
        assertNotNull(wavPcm16Shape(shorter))
        for (bad in listOf(shorter, otherRate, first.copyOf(first.size - 2), clipFile(assets, candidates.first().clipId).readBytes()))
            assertThrows(IllegalArgumentException::class.java) {
                listenCheckSheetHtml("block1", "Block 1 listen-check", candidates, ogg) { if (it == candidates.first().clipId) bad else wavById.getValue(it) }
            }
        assertFalse(Regex("(https?:|<link|<script\\s+src|@import|\\burl\\()", RegexOption.IGNORE_CASE).findAll(committed)
            .any { it.value != "URL(" })
        assertTrue(committed.contains("default-src 'none'"))
        val sources = Regex("src=\"data:audio/ogg;base64,([A-Za-z0-9+/=]+)\"").findAll(committed).map { it.groupValues[1] }.toList()
        assertEquals(candidates.size, sources.size)
        assertEquals(candidates.map { it.clipSha256 }, sources.map { sha256Hex(Base64.getDecoder().decode(it)) })
        for ((index, _) in candidates.withIndex()) for (value in listOf("MATCH", "NO_MATCH", "UNSURE"))
            assertTrue(committed.contains("name=\"d$index\" value=\"$value\""))
        assertTrue(committed.contains("id=\"export\"") && committed.contains("block1") && committed.contains(".download = sheet + \"-results.json\""))
        assertTrue(committed.contains(listenCheckCandidatesDigest("block1", candidates)))
    }

    @Test fun onlyMatchResultsBecomeOwnerListenVerifiedRecordsAndBadExportsAreRefused() {
        val digest = listenCheckCandidatesDigest("block1", candidates)
        val decisions = candidates.mapIndexed { i, c -> ListenCheckResult(c.clipId, c.clipSha256, c.text,
            listOf("MATCH", "NO_MATCH", "UNSURE")[i % 3], "OWNER", "2026-11-11T00:00:00Z") }
        val json = Json { prettyPrint = true }
        fun export(e: ListenCheckExport) = json.encodeToString(ListenCheckExport.serializer(), e)
        val good = ListenCheckExport(LISTEN_CHECK_SCHEMA, "block1", digest, decisions)
        val (records, errors) = listenCheckRecords(export(good), "block1", candidates)
        assertEquals(emptyList<String>(), errors)
        val matched = decisions.filter { it.decision == "MATCH" }.map { it.clipId }.toSet()
        assertEquals(matched, records.map { it.clipId }.toSet())
        assertEquals(candidates.filter { it.clipId in matched }.sumOf { it.uses.size }, records.size)
        assertTrue(records.all { it.status == OWNER_LISTEN_VERIFIED && it.verifier == "OWNER" && it.sheet == "block1" })
        val registry = V2AudioVerificationRegistry(records = records)
        assertEquals(emptyList<String>(), audioVerificationDefects(registry, pack, clips.associateBy { it.id }))
        assertEquals(records.groupBy { it.unitNumber }.mapValues { (_, r) -> r.map { it.clipId }.toSet() }, verifiedAudioByUnit(registry))

        val first = decisions.first()
        val bad = listOf(
            good.copy(candidatesDigest = "0".repeat(64)),
            good.copy(sheet = "block2"),
            good.copy(schema = 2),
            good.copy(results = decisions + first),
            good.copy(results = listOf(first.copy(clipSha256 = "0".repeat(64)))),
            good.copy(results = listOf(first.copy(text = first.text + "x"))),
            good.copy(results = listOf(first.copy(decision = "MAYBE"))),
            good.copy(results = listOf(first.copy(verifier = "SOMEONE"))),
            good.copy(results = listOf(first.copy(clipId = "rus-missing"))),
        )
        for (e in bad) {
            val (none, problems) = listenCheckRecords(export(e), "block1", candidates)
            assertTrue(none.isEmpty()); assertTrue(problems.isNotEmpty())
        }
        assertTrue(listenCheckRecords("not json", "block1", candidates).second.isNotEmpty())
        // An empty export binds nothing.
        assertTrue(listenCheckRecords(export(good.copy(results = emptyList())), "block1", candidates).first.isEmpty())
    }

    @Test fun committedRegistryHoldsOnlyListenCheckRecordsAndCatalogFlagsNeverCountAsVerification() {
        val registry = Json.decodeFromString(V2AudioVerificationRegistry.serializer(), File(assets, "content/audio-verification.json").readText())
        assertEquals(AUDIO_VERIFICATION_SCHEMA, registry.schema)
        // T-AUDIO-1 (D35, D36d): the committed registry now holds owner-confirmed bindings.
        // AF-2 (FS21): non-null block sheet -> exactly one cited owner decision, using the global export only for results absent from all sheets.
        assertTrue(registry.records.isNotEmpty())
        val exports = Json { ignoreUnknownKeys = true }
        val exportDirectory = File(root, "audit/listen-check")
        val globalResults = exports.parseToJsonElement(File(exportDirectory, "owner-verified-clips.json").readText())
            .jsonObject.getValue("results").jsonArray.map { exports.decodeFromJsonElement(ListenCheckResult.serializer(), it) }
        val sheetResults = (1..6).associate { block ->
            val sheet = "block$block"
            sheet to exports.decodeFromString<ListenCheckExport>(File(exportDirectory, "$sheet-results.json").readText()).results
        }
        for (record in registry.records) {
            assertEquals(record.targetId, OWNER_LISTEN_VERIFIED, record.status)
            assertEquals(record.targetId, "OWNER", record.verifier)
            val decision = ListenCheckResult(record.clipId, record.clipSha256, record.text, "MATCH", record.verifier, record.recordedAt)
            val citedResults = record.sheet?.let(sheetResults::getValue) ?: globalResults
            assertEquals("${record.clipId} -> ${record.targetId}", 1, citedResults.count { it == decision })
            if (record.sheet == null) {
                assertTrue(record.targetId, sheetResults.values.none { decision in it })
            }
        }
        assertEquals(registry.records.groupBy { it.unitNumber }.mapValues { (_, r) -> r.map { it.clipId }.toSet() }, verifiedAudioByUnit(registry))
        // The legacy catalog marks clips matchVerified; that never creates a verification record: catalog-flagged clips that no
        // listen-check result decided (the single-letter clips) have no record.
        assertTrue(File(assets, "content/bundled-content.json").readText().contains("\"matchVerified\": true"))
        assertTrue(registry.records.none { it.clipId == "rus-0b80646c" || it.clipId == "rus-a4fd7810" })
        val clipMap = clips.associateBy { it.id }
        assertEquals(emptyList<String>(), audioVerificationDefects(registry, pack, clipMap))
        val c = candidates.first(); val use = c.uses.first()
        val ok = V2AudioVerificationRecord(c.clipId, c.clipSha256, c.text, use.unitNumber, use.targetKind, use.targetId,
            OWNER_LISTEN_VERIFIED, "OWNER", "2026-11-11T00:00:00Z", "block1")
        assertEquals(emptyList<String>(), audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(ok)), pack, clipMap))
        val tampered = listOf(ok.copy(clipSha256 = "0".repeat(64)), ok.copy(text = ok.text + "x"), ok.copy(status = "CATALOG_MATCH"),
            ok.copy(targetId = "missing"), ok.copy(targetKind = "FILENAME"), ok.copy(clipId = "rus-missing"), ok.copy(verifier = " "))
        for (r in tampered) assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(r)), pack, clipMap).isNotEmpty())
        assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(records = listOf(ok, ok)), pack, clipMap).isNotEmpty())
        assertTrue(audioVerificationDefects(V2AudioVerificationRegistry(schema = 2), pack, clipMap).isNotEmpty())
    }
}
