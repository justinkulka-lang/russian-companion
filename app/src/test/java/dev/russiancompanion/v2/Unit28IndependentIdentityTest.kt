package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.security.MessageDigest

/** D77c binds the live applications to frozen R14 witnesses and keeps their identity pending review. */
class Unit28IndependentIdentityTest {
    @Test fun bothIndependentFamiliesKeepTheirExactPendingBindings() {
        val pack = pack()
        assertTrue(V2ContentChecks.matches(pack, "unit28-timing"))
        val validation = V2Validator.validate(pack)
        assertTrue(validation.errors.joinToString("\n"), validation.ok)

        for (item in independent(pack)) {
            val cap = capability(pack, item)
            val participants = item.assessment!!.relationParticipantIds.map { id ->
                pack.provenanceRecords.single { it.itemId == id }
            }
            assertEquals(IMPLEMENTED_PENDING_FINAL_AUDIT, item.reviewStatus)
            assertEquals(sha(cap.exactSpan), cap.sourceHash)
            assertTrue(participants.all {
                it.synthesis == null && it.originalSourceText == cap.exactSpan && it.sourceHash == cap.sourceHash
            })
            assertTrue(V2ContentChecks.admittedNative(pack, "unit28-timing", participants.first()))
            assertEquals(item.promptLetter, participants.first().shippedText)
            assertEquals(item.answer, participants[1].shippedText)
            assertEquals(item.options.filter { it != item.answer }, participants.drop(2).map { it.shippedText })
        }
    }

    @Test fun imperfectiveAuthoritativeApplicationsChangeIdentityAndRejectUnreviewedRewrites() =
        authoritativeChanges("imperfective")

    @Test fun perfectiveAuthoritativeApplicationsChangeIdentityAndRejectUnreviewedRewrites() =
        authoritativeChanges("perfective")

    @Test fun mutableMirrorsCannotOverrideEitherFrozenIndependentFamily() {
        val pack = pack()
        for (item in independent(pack)) {
            val cap = capability(pack, item)
            val ids = item.assessment!!.relationParticipantIds
            for ((index, id) in ids.withIndex()) {
                val original = pack.provenanceRecords.single { it.itemId == id }
                val forgedText = if (index == 0) original.shippedText.substringBefore(" ")
                    else "Changed description"
                val forged = pack.copy(provenanceRecords = pack.provenanceRecords.map {
                    if (it.itemId == id) it.copy(shippedText = forgedText, contentHash = sha(forgedText)) else it
                })
                assertEquals(cap, capability(forged, item))
                assertEquals(pack.provenanceRecords.map { it.originalSourceText to it.sourceHash },
                    forged.provenanceRecords.map { it.originalSourceText to it.sourceHash })
                assertFalse(V2ContentChecks.matches(forged, "unit28-timing"))
                assertTrue(V2Validator.structureValid(forged, item).isNotEmpty())
            }
        }
    }

    private fun authoritativeChanges(kind: String) {
        val pack = pack()
        val identity = V2Validator.unitContentReviewDigest(pack, 28)
        for (item in independent(pack).filter { it.objectiveId == "obj-u28-$kind-adverb" }) {
            val cap = capability(pack, item)
            val ids = item.assessment!!.relationParticipantIds.toSet()
            val span = cap.exactSpan + "\nChanged evidence."
            val hash = sha(span)
            val recordId = cap.sourceRecordId.substringBefore(':') + ":" + hash
            val forgedCap = cap.copy(exactSpan = span, sourceHash = hash, sourceRecordId = recordId)
            val forged = pack.copy(
                sourceCapabilities = pack.sourceCapabilities.map { if (it.id == cap.id) forgedCap else it },
                provenanceRecords = pack.provenanceRecords.map {
                    if (it.itemId in ids) it.copy(originalSourceText = span, sourceHash = hash, sourceRecordId = recordId) else it
                },
            )
            assertNotEquals(identity, V2Validator.unitContentReviewDigest(forged, 28))
            assertFalse(Unit28LiveClaims.matches(forgedCap))
            assertTrue(V2Validator.structureValid(forged, item).isNotEmpty())
            assertFalse(V2ContentChecks.matches(forged, "unit28-timing"))
        }
    }

    private fun independent(pack: V2CurriculumPack) =
        pack.items.filter { it.objectiveId in Unit28LiveClaims.objectives && it.assessment?.independent == true }

    private fun capability(pack: V2CurriculumPack, item: V2CheckItem) =
        pack.sourceCapabilities.single { it.id == "cap-${item.objectiveId}" }

    private fun sha(text: String) = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
        .joinToString("") { "%02x".format(it.toInt() and 255) }

    private fun pack() = V2PackLoader.parse(File(if (File("app").isDirectory) "." else "..",
        "app/src/main/assets/content/v2-curriculum.json").readText())
}
