package dev.russiancompanion.v2
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
class Unit30InstructionTest {
    @Test fun letterNameAndHeadingQuestionsDoNotChangeTheExampleMeaning() {
        val names=lesson("u30-s-letter-names")
        // T21-FIX (D90) expectation change: T21-27/T21-04 delete the answer-scripting sentence for the optional reference
        // questions, whose items (u30-*-letter-names-0..2) T21-30 retires (OWNER_ACCEPTED).
        assertFalse(names.contains("father when asked for that comparison word"))
        // T19f-2 (D78a): assessment disclaimer -> learner direction for identifying written letters.
        assertTrue(names.contains("Use the names to identify these letters in writing"))
        assertTrue(names.contains("does not practise listening or pronunciation"))
        // DELTA-FIX (D103, DELTA-09) expectation change: the English table-heading discussion is removed; the teaching now
        // states each initialism's meaning and agreement directly.
        assertFalse(lesson("u30-s-abbrev-examples").contains("not the English gloss"))
        assertTrue(lesson("u30-s-abbrev-examples").contains("Both are indeclinable: they take no case endings."))
    }
    @Test fun addressAndAbbreviationTeachingExplainsRolesAndTheSourceLimit() {
        val address=lesson("u30-s-address-marks")
        assertTrue(address.contains("postal code"));assertTrue(address.contains("first mark identifies the street"))
        val abbreviation=lesson("u30-s-abbreviation")
        assertTrue(abbreviation.contains("does not say that every member is pronounced as a single word"))
        // AF-1b / FS15: "permits declined and undeclined use" is now stated directly for this abbreviation.
        assertTrue(abbreviation.contains("This abbreviation can be declined or left unchanged."))
        // T19f: old "not establish an exhaustive taxonomy" (assessment commentary) -> plain limit wording.
        assertTrue(abbreviation.contains("not a complete list of every abbreviation type") ||
            abbreviation.contains("These examples are a small set"))
    }
    @Test fun particlesStoryAndDictionaryRequireMeaningAndInformationLimits() {
        assertTrue(lesson("u30-s-particle").contains("not make this a report of an actual completed reading event"))
        val story=lesson("u30-s-capstone")
        assertTrue(story.contains("not the rescued girl carrying the doll"))
        assertTrue(story.contains("reaction to the doll discovery"))
        val dictionary=lesson("u30-s-dictionary")
        assertTrue(dictionary.contains("does not by itself state the sense"))
        assertTrue(dictionary.contains("does not state the furniture sense"))
    }
    @Test fun allTeachingAndExamplesReturnOnRemediation() {
        val p=pack()
        for(s in p.unit(30)!!.sessions.filter { it.steps.any { t->t.kind=="TEACH" } }) {
            val teaching=s.steps.filter { it.kind=="TEACH" };val rem=s.steps.single { it.kind=="REMEDIATE" }
            assertEquals(teaching.size,s.steps.takeWhile { it.kind!="GUIDED" }.count { it.kind=="TEACH" })
            assertEquals(teaching.joinToString("\n\n") { it.body },rem.body)
            assertEquals(teaching.flatMap { it.exampleIds }.distinct(),rem.exampleIds)
        }
        assertEquals("DEVELOPMENT",p.unit(30)!!.installState)
    }
    @Test fun pendingInstructionAndProductionValidationRemainValid() {
        val p=pack();        // T19e (D78a): stale prov-ca-u30-instruction-* whose shipped text no longer ships were
        // retired; new English is covered by prov-ca-t19e-*. Old 76 -> 48 after T19e rebuild; 48 -> 47 after one more stale instruction host retirement.
        val records=p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-u30-instruction-") }
        // T19f / D78a: 47 -> 46 after an unused instruction row left the pack.
        // AF-1b / FS15: 46 -> 45 after replacing the abbreviation card's source narration.
        // T21-FIX (D90) expectation change: 45 -> 44; T21-27 deletes the scripted address-mark sentence, whose instruction row
        // (prov-ca-u30-instruction-u30-s-address-marks-3) leaves the pack (OWNER_ACCEPTED).
        assertEquals(44,records.size)
        assertTrue(p.provenanceRecords.any {
            it.itemId.startsWith("prov-ca-af1b-") &&
                it.shippedText.contains("This abbreviation can be declined or left unchanged.")
        })
        records.forEach { assertContentAuditResearch(it) }
        assertTrue(p.provenanceRecords.any { it.itemId.startsWith("prov-ca-t19e-") && it.unitNumber == 30 })
        assertTrue(p.provenanceRecords.any { it.itemId.startsWith("prov-ca-t19f-") && it.unitNumber == 30 })
        val result=V2Validator.validate(p);assertTrue(result.errors.joinToString("\n"),result.ok)
    }
    private fun lesson(id:String)=pack().unit(30)!!.sessions.single { it.id==id }.steps.filter { it.kind=="TEACH" }.joinToString("\n") { it.body }
    private fun pack()=V2PackLoader.parse((System.getProperty("unit30.baseline")?.let(::File) ?: File(if(File("app").isDirectory) "." else "..","app/src/main/assets/content/v2-curriculum.json")).readText())
}
