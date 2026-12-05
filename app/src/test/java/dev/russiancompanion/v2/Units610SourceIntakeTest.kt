package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.V2Validator
import dev.russiancompanion.v2.curriculum.advancementDecision
import dev.russiancompanion.v2.curriculum.unit
import dev.russiancompanion.v2.review.buildUnitReviewPackage
import dev.russiancompanion.v2.review.governedMappingFacts
import dev.russiancompanion.v2.review.mappingPackageDigest
import dev.russiancompanion.v2.review.renderUnitReviewFiles
import dev.russiancompanion.v2.review.reviewManifestName
import dev.russiancompanion.v2.review.validateUnitReviewFiles
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class Units610SourceIntakeTest {
    @Test
    fun unitsSixThroughTenStayReviewPendingAndSourceBound() {
        val pack = pack()
        val validation = V2Validator.validate(pack)
        assertTrue(validation.errors.joinToString("\n"), validation.ok)
        val expectedIndependent = mapOf(6 to 18, 7 to 22, 8 to 18, 9 to 26, 10 to 22)
        val expectedGuided = mapOf(6 to 5, 7 to 6, 8 to 5, 9 to 7, 10 to 6)
        listOf(6, 7, 8, 9, 10).forEach { number ->
            val unit = pack.unit(number)!!
            assertEquals("DEVELOPMENT", unit.installState)
            assertEquals("CONTENT_COMPLETE_REVIEW_PENDING", unit.readiness)
            assertEquals("PENDING_CURRICULUM_REVIEWER", unit.mappingStatus)
            assertEquals("IMPLEMENTED_PENDING_FINAL_AUDIT", pack.unitReviews.single { it.unitNumber == number }.status)
            assertTrue(pack.unitReviews.single { it.unitNumber == number }.reviewer.isNullOrBlank())
            val steps = unit.sessions.flatMap { it.steps }
            val independent = steps.filter { it.kind == "CHECK" }.flatMap { it.itemIds }.distinct()
            val guided = steps.filter { it.kind == "GUIDED" }.flatMap { it.itemIds }.distinct()
            assertTrue("unit $number independent ${independent.size}", independent.size >= expectedIndependent.getValue(number))
            assertTrue("unit $number guided ${guided.size}", guided.size >= expectedGuided.getValue(number))
            unit.objectives.filter { it.kind == "RECOGNITION" }.forEach { objective ->
                assertTrue(objective.exampleIds.size >= 2)
                assertTrue(objective.checkItemIds.size >= 2)
                assertEquals(1, objective.remediationStepIds.size)
                val remediation = objective.remediationStepIds.single()
                assertTrue(steps.filter { it.kind == "CHECK" && it.itemIds.any { id -> id in objective.checkItemIds } }.all { it.remediationStepId == remediation })
            }
            val review = buildUnitReviewPackage(pack, number)
            assertTrue(review.unresolved.joinToString("\n"), review.unresolved.isEmpty())
            assertEquals(mappingPackageDigest(governedMappingFacts(number)), review.mappingPackageDigest)
            assertNotEquals(review.contentReviewDigest, review.packContentReviewDigest)
        }
        assertEquals("56-67", governedMappingFacts(6).let { "${it.printedPageStart}-${it.printedPageEnd}" })
        assertEquals("107-121", governedMappingFacts(10).let { "${it.printedPageStart}-${it.printedPageEnd}" })
    }

    @Test
    fun earlierUnitDigestsStayPutAndLaterUnitsStayIsolated() {
        val pack = pack()
        // D7b: frozen selection records join Unit 3 (was 6bab7d2e...; T15f 9c2ab4f1...; T15e e6159274...).
        // T16-n1 (D28c): the Unit 3 mapping note and attribution notice changed (was b1986b78...).
        // T17g expectation change, old -> new: 81f65bc5 -> c5166e9b (Unit 3 binder task own-table wording (column lint)).
        // T14-A1 (D82a): c5166e9b -> cbb66b25 after required dictation.
        // T14-A1 (D82a): cbb66b25 -> 839bfe2f after refreshing dictation feedback.
        // AF-1b (FS15): 839bfe2f -> 83a04c17 after correcting the Unit 3–5 attribution.
        // AF-2 / D56f: 83a04c17 -> 94164f1e for the corrected Unit 3 content.
        // RA-FIX C (D87b): 94164f1e -> 2ad635b9 because unit content binds the explicit-stress rule.
        // T21-FIX (D90): 2ad635b94c059bfac381d8fa80797a9fa9970b0f13c6aede298424fc6437abda -> 5b138bad79c485845fe7f73255af2f4c6f17a9391256a93d5608cc786ea9369c
        // T21-FIX (D90): 5b138bad79c485845fe7f73255af2f4c6f17a9391256a93d5608cc786ea9369c -> 917dbff90602cc787f0f341639676c5057f3d65e7ee079ca73fc0ef578c94f34 after retiring superseded Unit 3 wording.
        assertEquals("917dbff90602cc787f0f341639676c5057f3d65e7ee079ca73fc0ef578c94f34", V2Validator.unitContentReviewDigest(pack, 3))
        assertEquals(
            mappingPackageDigest(governedMappingFacts(5)),
            buildUnitReviewPackage(pack, 5).mappingPackageDigest,
        )
        // T17f: follows the Units 1-30 curriculum commit 98a95ab3 (was 89e18e86... at 80c7219b). T17e: follows the Units 1-30 curriculum commit 80c7219b (was e472f63a... at fc91121a). T16c-n3: follows the Units 1-30 curriculum commit fc91121a (was 4c784718... at 53fcc674). T16c-n2: follows the Units 1-30 curriculum commit 53fcc674 (was c4882499... at 0f839433). T17d: follows the Units 1-30 curriculum commit 0f839433 (was 9d1a6cb3... at 6810533d). T17c: follows the Units 1-30 curriculum commit 6810533d (was 98bd3f59... at b0216798). T17b: follows the Units 1-30 curriculum commit b0216798 (was 5f1018d6... at 569341cc). T17a: follows the Units 1-30 curriculum commit 569341cc (was aaf3ae36... at 16350eb1). T16f: follows the Units 1-30 curriculum commit 16350eb1 (was d3b04bbc... at abaaa6b4). T16e: follows the Units 1-30 curriculum commit abaaa6b4 (was ab51a887... at f5861810). T16d: follows the Units 1-30 curriculum commit f5861810 (was f075c3d8... at e4245f3b). T16c: follows the Units 1-30 curriculum commit e4245f3b (was 513b9271... at b1c94322). T16-n2: follows the Units 1-30 curriculum commit b1c94322 (was 5d323636... at e95b504c). T16b CI fix: follows the Units 1-30 curriculum commit e95b504c (was a1266aa0... at b5abd07b; 92f69ed5... at 35c6bc4c; d11cab3c... at 8b1ee268; df28cdd7... at d74e3d9f; 6c5a3bb3... at 1b0dd1cc; a81a842b... at cdfba75e; abe8771d... at 6db5f5b2; fd93b562... at c4c65b24; 8e2ea00e...; D7b 7a95a65d...).
        // T17g expectation change, old -> new: e6f84850 -> 8c83ed9f (Unit 3 review package: Unit 3 binder wording and the T17g curriculum pin).
        // T17f-n1 expectation change, old -> new: 8c83ed9f -> af6cf1ff (Unit 3 review package follows the T17f-n1 curriculum pin).
        // T18a-1 expectation change, old -> new: af6cf1ff -> 18907666 (Unit 3 review package follows the T18a-1 curriculum pin ad00f774).
        // T18a-2 expectation change, old -> new: 18907666 -> 84b3f914 (Unit 3 review package follows the T18a-2 curriculum pin 9043034a).
        // T18b expectation change, old -> new: 84b3f914 -> fe90e42e (Unit 3 review package follows the T18b curriculum pin a1e9d21e).
        // T18c-1 (D57a, D58b): fe90e42e -> 15d50bae after pinning the content commit.
        // T18c-2 (D57b–e, D60): 15d50bae -> 61574558 after binding the Unit 23 content commit.
        // T18d (D62): 61574558 -> 73128f2a with the Unit 24 content commit.
        // T18d (D62): 73128f2a -> 0ebf78d2 after the Unit 24 phrase-audit fix.
        // T18cd-fix (D63 correction): 0ebf78d2 -> b72dd319 after binding the corrected curriculum commit.
        // T18e (D64): b72dd319 -> 19fbe297 after binding the Unit 25 content commit.
        // T18e (D64): 19fbe297 -> 66a56763 after the verification fix.
        // T18de (D67, D71): 66a56763 -> 7221a600 for the verified content update.
        // T18de (D72): 7221a600 -> 911553dd for the updated Unit 25 record identity.
        // T19a (D75a): 911553dd -> db0dbbac after the curriculum source pin moved.
        // T19a standard: db0dbbac -> fb65bf9e after the curriculum pin moved to 806322e7.
        // T19a standard: fb65bf9e -> 9ae9cbfd after the curriculum pin moved to dbdc5d56.
        // T19b (D78a): 9ae9cbfd -> def1b231 after the curriculum pin moved to ecbd2a72.
        // T19b selection-boundary fix: def1b231 -> d70ecb6b after the curriculum pin moved to 85501dd7.
        // T19d (D77d): d70ecb6b -> bff13eaa after the curriculum pin moved to a3164282.
        // T19c integration: 5812c384 / a57612c6 -> 20342a95 after the merged curriculum pin.
        // T19f: 20342a95 -> c419174a after the curriculum pin moved to 7c9cebbe.
        // T19f fix-once: c419174a -> 158e0cf3 after the curriculum pin moved to f10db07c.
        // T19f-2: 158e0cf3 -> 77d659ef after the curriculum pin moved.
        // T-VAL-1b-1 (D80): 77d659ef -> 87850c76 for the curriculum revision.
        // T-VAL-1b-2 (D80): 87850c76 -> c354553e after the frozen bindings.
        // T-VAL-1b-3 (D80): c354553e -> e1e5bc12 after the frozen bindings.
        // T14-A1 (D82a): e1e5bc12 -> 2f6bf690 after required dictation.
        // T14-A1 (D82a): 2f6bf690 -> e06da767 after refreshing dictation feedback.
        // AF-1b (D56f): e06da767 -> d6cbd325 for the new curriculum revision.
        // AF-2 / FS08: Unit 3 review package digest d6cbd325 -> caff7ec7.
        // RA-FIX C (D87b): caff7ec7 -> b3d12308 because the Unit 3 review package binds the new key and source commit.
        // T21-FIX (D90): b3d123080d61bad8fa9a73e86ae4164544ecf90d4317abec6ef389c6f42fae1e -> 64e839b443487a9d893e1e7fca1b759390bcbb07351fa7fb5e07260671e55707
        // T21-FIX (D90): 64e839b443487a9d893e1e7fca1b759390bcbb07351fa7fb5e07260671e55707 -> b032aca949982e522e15fba1a07ef722d6eb9af1454d7c67838d1f5a1af108a9 after retiring superseded Unit 3 wording.
        assertEquals("b032aca949982e522e15fba1a07ef722d6eb9af1454d7c67838d1f5a1af108a9", buildUnitReviewPackage(pack, 3).reviewPackageDigest)
        val unitSix = V2Validator.unitContentReviewDigest(pack, 6)
        val unitSeven = V2Validator.unitContentReviewDigest(pack, 7)
        val localSix = pack.copy(
            items = pack.items.map { item ->
                if (item.id.startsWith("u6-")) item.copy(feedback = item.feedback + " local") else item
            },
        )
        assertNotEquals(unitSix, V2Validator.unitContentReviewDigest(localSix, 6))
        assertEquals(unitSeven, V2Validator.unitContentReviewDigest(localSix, 7))
        assertEquals(V2Validator.unitContentReviewDigest(pack, 5), V2Validator.unitContentReviewDigest(localSix, 5))
        val shared = pack.copy(
            sources = pack.sources.map { source ->
                if (source.id == "src-wikibooks-russian-cc-by-sa") source.copy(attribution = source.attribution + " shared") else source
            },
        )
        assertNotEquals(unitSix, V2Validator.unitContentReviewDigest(shared, 6))
        assertNotEquals(unitSeven, V2Validator.unitContentReviewDigest(shared, 7))
        assertNotEquals(V2Validator.unitContentReviewDigest(pack, 3), V2Validator.unitContentReviewDigest(shared, 3))
        val swapped = buildUnitReviewPackage(pack, 7)
        assertNotEquals(buildUnitReviewPackage(pack, 6).reviewPackageDigest, swapped.reviewPackageDigest)
        val before = (1..9).associateWith { buildUnitReviewPackage(pack, it).reviewPackageDigest }
        val contentBefore = (1..9).associateWith { V2Validator.unitContentReviewDigest(pack, it) }
        val laterOnly = pack.copy(
            items = pack.items.map { item ->
                if (item.objectiveId.startsWith("obj-u10-")) item.copy(feedback = item.feedback + " later only") else item
            },
        )
        (1..9).forEach { number ->
            assertEquals(contentBefore.getValue(number), V2Validator.unitContentReviewDigest(laterOnly, number))
            assertEquals(before.getValue(number), buildUnitReviewPackage(laterOnly, number).reviewPackageDigest)
        }
        assertNotEquals(V2Validator.unitContentReviewDigest(pack, 10), V2Validator.unitContentReviewDigest(laterOnly, 10))
        assertNotEquals(V2Validator.contentReviewDigest(pack), V2Validator.contentReviewDigest(laterOnly))
        val sharedSource = pack.copy(
            sources = pack.sources.map { source ->
                if (source.id == "src-wikibooks-russian-cc-by-sa") source.copy(attribution = source.attribution + " shared later") else source
            },
        )
        assertEquals(V2Validator.unitContentReviewDigest(pack, 1), V2Validator.unitContentReviewDigest(sharedSource, 1))
        assertEquals(buildUnitReviewPackage(pack, 1).reviewPackageDigest, buildUnitReviewPackage(sharedSource, 1).reviewPackageDigest)
        assertNotEquals(V2Validator.unitContentReviewDigest(pack, 6), V2Validator.unitContentReviewDigest(sharedSource, 6))
        assertNotEquals(buildUnitReviewPackage(pack, 6).reviewPackageDigest, buildUnitReviewPackage(sharedSource, 6).reviewPackageDigest)
    }

    @Test
    fun wrongUnitPacketSubstitutionFails() {
        val pack = pack()
        val unitOne = renderUnitReviewFiles(pack, 1).files
        val unitTen = renderUnitReviewFiles(pack, 10).files
        val swapped = unitOne + (reviewManifestName(1) to unitTen.getValue(reviewManifestName(10)))
        val errors = validateUnitReviewFiles(pack, 1, swapped)
        assertTrue(errors.joinToString("\n"), errors.any { it.contains("not for Unit 1") || it.contains("does not match") })
    }

    @Test
    fun governedContrastsStaySourceBoundAndBookAttestationDoesNotAdvance() {
        val pack = pack()
        val joined = pack.units.filter { it.number in 6..10 }.joinToString("\n") { unit ->
            unit.sessions.joinToString("\n") { session -> session.steps.joinToString("\n") { it.body + (it.bookDirection ?: "") } }
        }
        assertTrue(joined.contains("Я шёл в дом"))
        assertTrue(joined.contains("Я жил в Лондоне"))
        val quantityTeaching = pack.unit(9)!!.sessions.single { it.id == "u9-s-quantity" }.steps.filter { it.kind == "TEACH" }
        assertTrue(quantityTeaching.any { it.body.contains("last two digits first") &&
            it.body.contains("11, 12, 13 or 14") && it.body.contains("genitive plural") })
        assertFalse(joined.contains("not a statement of a present-day amount"))
        assertTrue(joined.contains("keep the same form across case, gender, and number"))
        assertTrue(joined.contains("Я хочу нового кролика."))
        assertTrue(joined.contains("У меня есть Х"))
        assertTrue(joined.contains("У меня́ нет сы́на"))
        assertFalse(joined.contains("счастлив"))
        assertFalse(joined.contains("хорошое"))
        assertFalse(joined.contains("до "))
        val unit = pack.unit(9)!!
        val attestedOnly = advancementDecision(pack, unit, learner(unit.number, book = true, correct = emptySet(), steps = emptySet()))
        assertFalse(attestedOnly.allowed)
        val oneObjective = unit.objectives.first { it.kind == "RECOGNITION" }
        val partial = advancementDecision(
            pack,
            unit,
            learner(
                unit.number,
                book = true,
                correct = oneObjective.checkItemIds.toSet(),
                steps = unit.sessions.flatMap { it.steps }.map { it.id }.toSet(),
            ),
        )
        assertFalse(partial.allowed)
        assertTrue(partial.remaining.joinToString("\n"), partial.remaining.any { it.contains("Demonstrate") })
    }

    @Test
    fun noPenguinAudioOrNetworkWasAdded() {
        val root = repo()
        val curriculum = File(root, "app/src/main/assets/content/v2-curriculum.json").readText()
        assertFalse(curriculum.contains("The New Penguin Russian Course"))
        assertFalse(curriculum.contains("PENGUIN_EDITION_MAPPING_INPUT"))
        assertEquals(0, pack().audioAssets.size)
        assertEquals(0, pack().admissions.generatedRussianWords)
        assertEquals(0, pack().admissions.catalogAudioBoundToUnits)
        assertFalse(File(root, "app/src/main/AndroidManifest.xml").readText().contains("android.permission.INTERNET"))
        assertTrue(File(root, "app/src/main/assets/licenses/units-6-10-curriculum-notice.txt").isFile)
        assertTrue(File(root, "catalog/sources/units-6-10/FREEZE.json").isFile)
        assertTrue(File(root, "catalog/sources/units-6-10/openrussian/adjectives.csv").isFile)
    }

    @Test
    fun retainedSourceBytesMatchImmutableRevisions() {
        val root = repo()
        val freezeRoot = File(root, "catalog/sources/units-6-10")
        val parser = Json { ignoreUnknownKeys = true }
        val freeze = parser.parseToJsonElement(File(freezeRoot, "FREEZE.json").readText()).jsonObject
        val openrussian = freeze.getValue("openrussian").jsonObject
        assertEquals("50e210c4803237779cb562bc1abcea529066031c", openrussian.getValue("commit").jsonPrimitive.content)
        assertEquals("CC BY-SA 4.0", openrussian.getValue("licenseId").jsonPrimitive.content)
        assertEquals("https://creativecommons.org/licenses/by-sa/4.0/", openrussian.getValue("licenseUrl").jsonPrimitive.content)
        val license = File(freezeRoot, openrussian.getValue("licenseFile").jsonPrimitive.content)
        assertEquals(openrussian.getValue("licenseSha256").jsonPrimitive.content, sha256(license.readBytes()))
        val files = openrussian.getValue("files").jsonObject
        val linesByFile = files.mapValues { (_, element) ->
            val meta = element.jsonObject
            val data = File(freezeRoot, meta.getValue("path").jsonPrimitive.content).readBytes()
            val name = meta.getValue("url").jsonPrimitive.content.substringAfterLast("/")
            assertEquals(meta.getValue("sha256").jsonPrimitive.content, sha256(data))
            assertEquals(meta.getValue("gitBlob").jsonPrimitive.content, gitBlobSha1(data))
            assertTrue(meta.getValue("url").jsonPrimitive.content.contains("/blob/50e210c4803237779cb562bc1abcea529066031c/$name"))
            File(freezeRoot, meta.getValue("path").jsonPrimitive.content).readText().lineSequence().toSet()
        }
        openrussian.getValue("rows").jsonArray.forEach { element ->
            val row = element.jsonObject
            val line = row.getValue("line").jsonPrimitive.content
            assertTrue(row.getValue("recordId").jsonPrimitive.content, line in linesByFile.getValue(row.getValue("file").jsonPrimitive.content))
            assertEquals(row.getValue("recordId").jsonPrimitive.content, row.getValue("sha256").jsonPrimitive.content, sha256(line.toByteArray(Charsets.UTF_8)))
        }
        val expectedOldids = mapOf(
            "accusative" to "4330404",
            "adjectives" to "4292379",
            "genitive" to "4567338",
            "numbers" to "4371358",
            "gender" to "4310736",
            "pronouns" to "4585698",
            "nominative" to "4213267",
            "prepositional" to "4567336",
            "prepositions" to "4446858",
            "personal-pronouns" to "3598527",
            "copyrights" to "4622060",
            "adverbs" to "3197995",
            "adverb-formation" to "1374548415",
        )
        freeze.getValue("wikibooks").jsonObject.getValue("pages").jsonArray.forEach { element ->
            val page = element.jsonObject
            val key = page.getValue("key").jsonPrimitive.content
            val data = File(freezeRoot, page.getValue("file").jsonPrimitive.content).readBytes()
            val revision = parser.parseToJsonElement(File(freezeRoot, page.getValue("revisionFile").jsonPrimitive.content).readText()).jsonObject
            assertEquals(expectedOldids.getValue(key), page.getValue("oldid").jsonPrimitive.content)
            assertEquals(page.getValue("oldid").jsonPrimitive.content, revision.getValue("revid").jsonPrimitive.content)
            assertEquals(page.getValue("mediawikiSha1").jsonPrimitive.content, sha1(data))
            assertEquals(revision.getValue("sha1").jsonPrimitive.content, sha1(data))
            assertEquals(page.getValue("size").jsonPrimitive.content, data.size.toString())
            assertEquals(page.getValue("sha256").jsonPrimitive.content, sha256(data))
            assertFalse(page.getValue("file").jsonPrimitive.content.contains("oldid="))
        }
        assertTrue(File(freezeRoot, "../units-3-5/wikibooks/copyrights-4622060.txt").readText().contains("Creative Commons Attribution-ShareAlike 4.0"))
    }

    private fun sha256(bytes: ByteArray): String = digest("SHA-256", bytes)

    private fun sha1(bytes: ByteArray): String = digest("SHA-1", bytes)

    private fun gitBlobSha1(data: ByteArray): String {
        val header = "blob ${data.size}\u0000".toByteArray(Charsets.UTF_8)
        val message = MessageDigest.getInstance("SHA-1")
        message.update(header)
        message.update(data)
        return message.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun digest(algorithm: String, bytes: ByteArray): String {
        return MessageDigest.getInstance(algorithm).digest(bytes).joinToString("") { byte -> "%02x".format(byte) }
    }

    private fun learner(number: Int, book: Boolean, correct: Set<String>, steps: Set<String>) = V2LearnerView(
        onboardingCompleted = true,
        currentUnitNumber = number,
        startingPoint = V2StartingPoint.NEW_TO_CYRILLIC,
        hasPenguin = true,
        hasAnki = false,
        hasBinder = false,
        hasTutor = false,
        dailyMinutes = 25,
        transliterationEnabled = true,
        currentSessionId = null,
        currentStepIndex = 0,
        completedStepIds = steps,
        correctItemIds = correct,
        bookAttestedUnits = if (book) setOf(number) else emptySet(),
        completedUnitNumbers = emptySet(),
    )

    private fun pack() = V2PackLoader.parse(File(repo(), "app/src/main/assets/content/v2-curriculum.json").readText())

    private fun repo(): File = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
}
