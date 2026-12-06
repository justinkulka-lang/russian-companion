package dev.russiancompanion.v2
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
class Unit26WrittenInstructionTest {
    @Test fun letterCaseTeachingSeparatesRecipientContextFromPluralShape() {
        val text=completeLesson("vy-capital",3)
        assertTrue(text.contains("Minuscule means a lowercase letter"))
        // T19a: old -> new. "does not establish" is assessment commentary.
        assertTrue(text.contains("capital initial alone does not show how many people are addressed"))
        assertTrue(text.contains("Lowercase outside this convention is not automatically rude"))
        assertTrue(text.contains("Capitalization cannot be heard in speech"))
        assertTrue(text.contains("sentence-initial capital"))
    }
    @Test fun addressMarksTeachingExplainsEveryRetainedComponentAndRestoresAllExamples() {
        val text=completeLesson("address-notation",3)
        assertTrue(text.contains("кв. identifies the apartment"))
        assertTrue(text.contains("д. identifies the building"))
        // T19a: old -> new. "first mark" was a position prompt; the universal-order claim had no frozen witness.
        assertTrue(text.contains("ул. identifies the street"))
        assertTrue(text.contains("An apartment number appears only when the premises has one."))
        assertEquals(3,pack().unit(26)!!.sessions.single { it.id=="u26-s-address-notation" }.steps.single { it.kind=="REMEDIATE" }.exampleIds.size)
    }
    @Test fun correspondenceTeachingDistinguishesEnclosureClosingAndProductionLimits() {
        val text=completeLesson("correspondence",2)
        assertTrue(text.contains("enclosure function"))
        assertTrue(text.contains("closing formula before the signature"))
        assertTrue(text.contains("enclosed please find does not close the letter"))
        assertTrue(text.contains("not universal formulas for every recipient"))
        val p=pack();val records=p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-u26-written-") };assertEquals(37,records.size);records.forEach { assertContentAuditResearch(it) }
        assertEquals("DEVELOPMENT",p.unit(26)!!.installState)
        assertTrue(V2Validator.validate(p).errors.joinToString("\n"),V2Validator.validate(p).ok)
    }
    // T21-FIX (D90, D96) expectation change: Group 1 drops the decorative cues of the typed items (u26-i-type-enclosure,
    // u26-i-type-closing), so only a shown cue must be taught; every shown option is still checked.
    private fun completeLesson(slug:String,count:Int):String {
        val p=pack();val s=p.unit(26)!!.sessions.single { it.id=="u26-s-$slug" }
        val all=s.steps.filter { it.kind=="TEACH" };val before=s.steps.takeWhile { it.kind!="GUIDED" }.filter { it.kind=="TEACH" };assertEquals(count,before.size);assertEquals(all,before)
        val text=before.joinToString("\n") { it.body };p.items.filter { it.objectiveId=="obj-u26-$slug" && it.kind != "TYPED_DICTATION" }.forEach { i -> i.promptLetter?.let { assertTrue(i.id,text.contains(it)) };i.options.forEach { assertTrue("${i.id}: $it",text.contains(it)) } }
        val rem=s.steps.single { it.kind=="REMEDIATE" };assertEquals(before.joinToString("\n\n") { it.body },rem.body);assertEquals(before.flatMap { it.exampleIds }.distinct(),rem.exampleIds)
        s.steps.filter { it.kind in setOf("GUIDED","CHECK") }.forEach { assertEquals(rem.id,it.remediationStepId) }
        return text
    }
    private fun pack():V2CurriculumPack=V2PackLoader.parse((System.getProperty("unit26.written.baseline")?.let(::File)?:File(if(File("app").isDirectory) "." else "..","app/src/main/assets/content/v2-curriculum.json")).readText())
}
