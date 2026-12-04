package dev.russiancompanion.v2
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
class Unit27PastInstructionTest {
    @Test fun completePastPassiveMeaningAndFormTeachingPrecedesPracticeAndRestoresEveryExample() {
        val p=pack();val text=completeLesson("passive",4);assertTrue(text.contains("entity affected by an action"));assertTrue(text.contains("imperfective past passive can exist"));assertTrue(text.contains("not a complete productive formation rule"));assertTrue(text.contains("short form напи́сан"));assertTrue(text.contains("Ivan is the writer"))
        val s=p.unit(27)!!.sessions.single { it.id=="u27-s-passive" };assertEquals(5,s.steps.single { it.kind=="REMEDIATE" }.exampleIds.size)
    }
    @Test fun requiredStressTeachingDistinguishesTheAccentedVowelAndCorrectsTheCompetingLabel() {
        val p = pack()
        val text = completeLesson("stress", 2)
        // RA-FIX B (RA-03, D87a): the three marked examples show the placements and the prose teaches how to find them.
        assertTrue(text.contains("The mark above a vowel shows where to put the stress"))
        assertTrue(text.contains("count to the marked vowel"))
        assertTrue(text.contains("Look up the stress when you meet a new form"))
        // T19b (D75b): old options were stem stress / later-vowel stress on one word.
        // The live check recognizes attested forms. The old pair stays in the historical fixture.
        val i=p.item("u27-g-stress-past")!!;assertEquals(listOf("напи́санный","прочи́танный","сде́ланный"),i.options);assertEquals("напи́санный",i.answer);val participants=i.assessment!!.relationParticipantIds.map { id->p.provenanceRecords.single { it.itemId==id } };assertEquals(listOf(i.promptLetter)+i.options,participants.map { it.shippedText })
    }
    @Test fun meaningChecksRejectSourcePositionRecallAndOptionalPresentFormsStayOutsideGating() {
        val p=pack();for(id in listOf("u27-g-passive-0","u27-i-passive-1","u27-i-passive-2")) { val i=p.item(id)!!;assertEquals("Which English action meaning fits the shown past passive form?",i.prompt);assertTrue(i.feedback.contains(i.answer));if(i.assessment!!.independent)assertTrue(V2Validator.featureValid(p,i)) }
        val i=p.item("u27-i-passive-1")!!;val recalled=i.copy(prompt="Which admitted English label is written beside this shown form?");assertFalse(V2Validator.featureValid(p.copy(items=p.items.map { if(it.id==i.id)recalled else it }),recalled))
        val u=p.unit(27)!!;assertFalse(u.objectives.single { it.id=="obj-u27-present-passive" }.gating);assertEquals(listOf("u27-i-stress-2","u27-i-stress-3","u27-i-stress-first"),u.objectives.single { it.id=="obj-u27-stress" }.checkItemIds)
        val records = p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-u27-past-") }
        // T19f (D78a): 28 -> 23. RA-FIX (D78a): 23 -> 20 after retiring the superseded Unit 27 copy.
        assertEquals(20, records.size)
        records.forEach(::assertContentAuditResearch)
        val replacements = p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-ra-fix-u27-") }
        assertEquals(10, replacements.size)
        replacements.forEach(::assertContentAuditResearch)
        assertEquals("DEVELOPMENT", u.installState)
        val validation = V2Validator.validate(p)
        assertTrue(validation.errors.joinToString("\n"), validation.ok)
    }
    private fun completeLesson(slug:String,count:Int):String {
        val p=pack();val s=p.unit(27)!!.sessions.single { it.id=="u27-s-$slug" };val t=s.steps.takeWhile { it.kind!="GUIDED" }.filter { it.kind=="TEACH" };assertEquals(count,t.size)
        val text = t.joinToString("\n") { it.body }
        val illustrated = t.flatMap { it.exampleIds }.map { p.example(it)!!.display }
        val ids = s.steps.filter { it.kind in setOf("GUIDED", "CHECK") }.flatMap { it.itemIds }
        for (id in ids) {
            p.item(id)!!.options.forEach { assertTrue("$id $it", text.contains(it) || it in illustrated) }
        }
        val r=s.steps.single { it.kind=="REMEDIATE" };assertEquals(t.joinToString("\n\n") { it.body },r.body);assertEquals(t.flatMap { it.exampleIds }.distinct(),r.exampleIds);return text
    }
    private fun pack():V2CurriculumPack=V2PackLoader.parse((System.getProperty("unit27.past.baseline")?.let(::File)?:File(if(File("app").isDirectory) "." else "..","app/src/main/assets/content/v2-curriculum.json")).readText())
}
