package dev.russiancompanion.acceptance

import dev.russiancompanion.acceptance.ReviewedCurriculumSourceGuard.text
import dev.russiancompanion.v2.curriculum.V2Validator
import kotlinx.serialization.json.*
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ReviewedCurriculumSourceGuardTest {
    @get:Rule val temporaryFolder = TemporaryFolder()

    @Test fun binaryFontExclusionKeepsCyrillicTextInResourcesGuarded() {
        val app = temporaryFolder.newFolder("app")
        val text = "<resources><string name=\"fixture\">${0x0410.toChar()}</string></resources>"
        val guarded = listOf(
            "src/main/res/values/fixture.xml",
            "src/main/res/font/fixture.xml",
            "src/main/res/font/nested/fixture.ttf",
            "src/main/res/font-v26/fixture.otf",
        )
        val excluded = listOf("src/main/res/font/fixture.ttf", "src/main/res/font/fixture.otf")
        (guarded + excluded).forEach { path ->
            val file = File(app, path)
            file.parentFile.mkdirs()
            file.writeText(text)
        }

        val fixtures = ReviewedCurriculumSourceGuard.sources(app)
        assertEquals(guarded.toSet(), fixtures.keys)
        assertEquals(
            guarded.sorted(),
            ReviewedCurriculumSourceGuard.offenders(
                ReviewedCurriculumSourceGuard.sources() + fixtures,
                ReviewedCurriculumSourceGuard.pack(),
            ),
        )
    }

    @Test fun exactComparisonFilesKeepAllLiteralBindingsAndPendingResearchStatus() {
        val pack = ReviewedCurriculumSourceGuard.pack()
        val entries = ReviewedCurriculumSourceGuard.entries
        // T18de (D72): 6 -> 6 reviewed files, 193 -> 193 bindings, and 30 -> 30 item references.
        assertEquals(6, entries.size)
        val currentBindings = entries.flatMap { it["bindings"]!!.jsonArray }.map { it.jsonObject }
        assertEquals(193, currentBindings.size)
        assertEquals(30, currentBindings.count { it.text("kind") == "ITEM_ID" })
        assertEquals(0, currentBindings.count { it.text("purpose") == "EXISTING_RESEARCH_CUE_COMPARISON_PENDING_SOURCE_REVIEW" })
        assertEquals(emptyList<String>(), ReviewedCurriculumSourceGuard.offenders(ReviewedCurriculumSourceGuard.sources(), pack))
        val result = V2Validator.validate(pack)
        assertTrue(result.errors.joinToString("\n"), result.ok)
    }

    @Test fun newUiResourceAndCurriculumTextCannotBorrowAnExistingLiteral() {
        val sources = ReviewedCurriculumSourceGuard.sources()
        val value = ReviewedCurriculumSourceGuard.entries.first()["bindings"]!!.jsonArray.first().jsonObject.text("value")
        val paths = listOf("src/main/java/dev/russiancompanion/v2/ui/Unreviewed.kt",
            "src/main/java/dev/russiancompanion/v2/curriculum/Unreviewed.kt", "src/main/res/values/unreviewed.xml")
        val changed = sources + paths.associateWith { value }
        assertEquals(paths.sorted(), ReviewedCurriculumSourceGuard.offenders(changed, ReviewedCurriculumSourceGuard.pack()))
        val escaped = sources + (paths.first() to "val text = \"\\u0410\"")
        assertEquals(listOf(paths.first()), ReviewedCurriculumSourceGuard.offenders(escaped, ReviewedCurriculumSourceGuard.pack()))
    }

    @Test fun changedMovedAndMissingComparisonFilesRemainBlocked() {
        val sources = ReviewedCurriculumSourceGuard.sources()
        val original = ReviewedCurriculumSourceGuard.entries.first().text("path")
        val moved = "src/main/java/dev/russiancompanion/v2/ui/CopiedPin.kt"
        val pack = ReviewedCurriculumSourceGuard.pack()
        assertEquals(listOf(original), ReviewedCurriculumSourceGuard.offenders(sources + (original to sources.getValue(original) + "\n// changed"), pack))
        assertEquals(listOf(original, moved).sorted(), ReviewedCurriculumSourceGuard.offenders(sources - original + (moved to sources.getValue(original)), pack))
        assertEquals(listOf(original), ReviewedCurriculumSourceGuard.offenders(sources - original, pack))
    }

    @Test fun coherentSourceForgeryAndRemovedItemIdsCannotKeepUnchangedCodeAdmitted() {
        val sources = ReviewedCurriculumSourceGuard.sources()
        val pack = ReviewedCurriculumSourceGuard.pack()
        val entry = ReviewedCurriculumSourceGuard.entries.first { row ->
            row["bindings"]!!.jsonArray.any { "record" in it.jsonObject }
        }
        val expected = entry["bindings"]!!.jsonArray.map { it.jsonObject }
            .first { "record" in it }["record"]!!.jsonObject
        val id = expected.text("itemId")
        val changed = pack.copy(provenanceRecords = pack.provenanceRecords.map { r ->
            if (r.itemId != id) r else r.copy(originalSourceText = r.originalSourceText + "!",
                sourceHash = ReviewedCurriculumSourceGuard.hash(r.originalSourceText + "!"),
                shippedText = r.shippedText + "!", contentHash = ReviewedCurriculumSourceGuard.hash(r.shippedText + "!"))
        })
        assertTrue(entry.text("path") in ReviewedCurriculumSourceGuard.offenders(sources, changed))
        assertTrue(entry.text("path") in ReviewedCurriculumSourceGuard.offenders(sources,
            pack.copy(provenanceRecords = pack.provenanceRecords.filter { it.itemId != id })))
        val policy = ReviewedCurriculumSourceGuard.entries.single { it.text("path").endsWith("/V2CumulativeReview.kt") }
        val itemId = policy["bindings"]!!.jsonArray.first().jsonObject.text("value")
        assertTrue(policy.text("path") in ReviewedCurriculumSourceGuard.offenders(sources,
            pack.copy(items = pack.items.filter { it.id != itemId })))
        val catalog = ReviewedCurriculumSourceGuard.entries.flatMap { it["bindings"]!!.jsonArray }
            .map { it.jsonObject }.first { it.text("kind") == "CATALOG_FRAGMENT" }.text("catalogPath")
        val affected = ReviewedCurriculumSourceGuard.entries.filter { row -> row["bindings"]!!.jsonArray.any {
            it.jsonObject["catalogPath"]?.jsonPrimitive?.content == catalog
        } }.map { it.text("path") }.sorted()
        assertTrue(affected.isNotEmpty())
        assertEquals(affected, ReviewedCurriculumSourceGuard.offenders(sources, pack) { path ->
            java.io.File(ReviewedCurriculumSourceGuard.root(), path).readText() + if (path == catalog) "!" else ""
        })
        assertEquals(affected, ReviewedCurriculumSourceGuard.offenders(sources, pack) { path ->
            if (path == catalog) null else java.io.File(ReviewedCurriculumSourceGuard.root(), path).readText()
        })
    }

    @Test fun presentItemReferencesStayBoundAndEachMissingItemStaysBlocked() {
        val path = "src/main/java/dev/russiancompanion/v2/curriculum/V2CumulativeReview.kt"
        val reviewed = ReviewedCurriculumSourceGuard.entries.associateBy { it.text("path") }.getValue(path)
        val bindings = reviewed.getValue("bindings").jsonArray.map { it.jsonObject }
        val expected = setOf("u4-i-verb-говорить-мы", "u4-i-verb-видеть-он", "u4-i-verb-писать-вы", "u4-i-verb-идти-они",
            "u1-i-е-identity", "u1-i-ё-identity", "u1-i-ю-identity", "u1-i-я-identity")
        val present = bindings.filter { it.text("value") in expected }
        assertEquals(expected, present.map { it.text("value") }.toSet())
        assertTrue(present.all { it.text("kind") == "ITEM_ID" && it.text("purpose") == "PERSISTED_ITEM_ID_REFERENCE" })
        val sources = ReviewedCurriculumSourceGuard.sources()
        val text = sources.getValue(path)
        val literalPattern = Regex("\"([^\"\n]*)\"")
        val literals = literalPattern.findAll(text).map { it.groupValues[1] }
            .filter { value -> value.any { it.code in 0x0400..0x04FF } }.toSet()
        assertEquals(bindings.map { it.text("value") }.toSet(), literals)
        val pack = ReviewedCurriculumSourceGuard.pack()
        assertEquals(emptyList<String>(), ReviewedCurriculumSourceGuard.offenders(sources, pack))
        expected.forEach { id ->
            assertTrue(pack.items.any { it.id == id })
            assertTrue("Missing current present-form item must invalidate the exact-file reference: $id",
                path in ReviewedCurriculumSourceGuard.offenders(sources, pack.copy(items = pack.items.filter { it.id != id })))
        }
    }
}
