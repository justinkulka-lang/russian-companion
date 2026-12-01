package dev.russiancompanion.v2
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
class Unit26PostalInstructionTest {
    @Test fun completeComponentAndFormatTeachingPrecedesPracticeAndReturnsAfterAMiss() {
        val p=Unit26PostalFixture.plant(pack());val s=p.unit(26)!!.sessions.single { it.id=="u26-s-gap-postal-address" };val t=s.steps.takeWhile { it.kind!="GUIDED" }.filter { it.kind=="TEACH" };assertEquals(2,t.size)
        val text=t.joinToString("\n") { it.body };val items=p.items.filter { it.objectiveId=="obj-u26-postal-address" }
        for(i in items) { assertTrue(i.id,text.contains(i.promptLetter!!));i.options.forEach { assertTrue("${i.id}: $it",text.contains(it)) } }
        assertTrue(text.contains("country on the final line"));assertTrue(text.contains("not a universal international rule"));assertTrue(text.contains("not declare every shorter domestic address invalid"))
        val r=s.steps.single { it.id=="u26-postal-remediate" };assertEquals(t.joinToString("\n\n") { it.body },r.body);assertEquals(t.flatMap { it.exampleIds }.distinct(),r.exampleIds)
    }
    @Test fun sampleComparisonAndOrderingKeysAreBoundToTheirDisplayedModel() {
        val p=Unit26PostalFixture.plant(pack());val i=p.item("u26-i-postal-5")!!;assertEquals("the regional and country lines are absent from this shorter model",i.answer);assertTrue(i.prompt.contains("supplied full model"))
        val order=p.item("u26-i-postal-11")!!;assertTrue(order.prompt.contains("supplied format"));assertFalse(order.options.contains("recipient, premises, city, and postcode alone are not the complete order"))
        assertEquals("recipient, then premises, then locality, then the applicable region, then the country, then the postcode",order.answer)
        assertEquals("Анна Петрова / ул. Садовая, д. 12, кв. 4 / г. Казань / Республика Татарстан / Россия / 420000",order.promptLetter)
    }
    @Test fun exactPostalIntakeRejectsHistoricalUniversalityAndUnboundApplications() {
        val p=Unit26PostalFixture.plant(pack());val cap=p.sourceCapabilities.single { it.id=="cap-obj-u26-postal-address" };assertEquals(ContentAuditSources.SOURCE_ID,cap.sourceId);assertTrue(correctedCapabilityDefects(p,cap).joinToString("\n"),correctedCapabilityDefects(p,cap).isEmpty())
        val old=p.provenanceRecords.first { it.sourceHash=="546e52bec4a95e4454791c68858a19e6d713d3218d6dde3f43c041fbd3f83a97" };val restored=cap.copy(sourceId=old.sourceId,sourceRevision=old.sourceRevision,sourceRecordId=old.sourceRecordId,sourceHash=old.sourceHash,exactSpan=old.originalSourceText);assertTrue(V2Validator.validate(p.copy(sourceCapabilities=p.sourceCapabilities.map { if(it.id==restored.id)restored else it })).errors.any { it.contains("retired universal postal-order") })
        for(bad in listOf(cap.copy(sourceHash="0".repeat(64)),cap.copy(unitNumber=25),cap.copy(supportedClaim="letter-writing"),cap.copy(exactSpan=cap.exactSpan+"unbound")))assertTrue(correctedCapabilityDefects(p,bad).isNotEmpty())
        val target=p.item("u26-i-postal-11")!!;val changed=target.copy(prompt="Which order applies to every international letter?");assertTrue(correctedCapabilityDefects(p.copy(items=p.items.map { if(it.id==target.id)changed else it }),cap).isNotEmpty())
        val removed=p.copy(items=p.items.filter { it.id!="u26-i-postal-10" });assertTrue(correctedCapabilityDefects(removed,cap).isNotEmpty())
        val records=p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-u26-postal-") };assertEquals(97,records.size);records.forEach { assertContentAuditResearch(it) };assertTrue(V2Validator.validate(p).errors.any { it.contains("six-component postal model retired by D75a") });assertEquals("DEVELOPMENT",p.unit(26)!!.installState)
    }
    @Test fun hashedApplicationPairsRejectReuseOfAllowedWords() {
        val p=Unit26PostalFixture.plant(pack());val cap=p.sourceCapabilities.single { it.id=="cap-obj-u26-postal-address" }
        val full=p.item("u26-i-postal-11")!!;val person=p.item("u26-i-postal-1")!!
        val changed=full.copy(promptLetter=person.promptLetter,assessment=full.assessment!!.copy(
            relationParticipantIds=listOf(person.assessment!!.relationParticipantIds.first())+full.assessment.relationParticipantIds.drop(1)))
        val records=p.provenanceRecords.map { r ->
            if(r.objectiveId==cap.objectiveId && r.synthesis!=null) r.copy(synthesis=r.synthesis.copy(
                applications=r.synthesis.applications.map { a -> if(a.cue==full.promptLetter)a.copy(cue=person.promptLetter!!) else a })) else r
        }
        val forged=p.copy(items=p.items.map { if(it.id==full.id)changed else it },provenanceRecords=records)
        assertTrue(correctedCapabilityDefects(forged,cap).joinToString("\n"),correctedCapabilityDefects(forged,cap).any { it.contains("exact guided and independent contextual postal applications") })
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(forged,26).any { it.claim=="postal-address" })
        assertEquals(cap,p.sourceCapabilities.single { it.id==cap.id })
        assertTrue(correctedCapabilityDefects(p,cap).isEmpty())
    }
    // T19a (D75a): live six-component coverage -> exact Wikibooks three-line recognition.
    @Test fun liveNotationUsesOnlyThePinnedFrozenEntries() {
        val live = pack()
        val capability = live.sourceCapabilities.single { it.objectiveId == Unit26PostalNotation.OBJECTIVE }
        assertTrue(Unit26PostalNotation.matches(capability))
        assertTrue(Unit26PostalNotation.hasCheckChain(live))
        assertFalse(live.items.any { it.id in setOf("u26-i-postal-6", "u26-i-postal-11") })
        // T19a: old required every postal record to be a frozen Wikibooks row. English coverage rows stay
        // content-audit; the notation rows stay frozen.
        val notation = live.provenanceRecords.filter { it.objectiveId == capability.objectiveId && it.synthesis == null }
        assertTrue(notation.isNotEmpty())
        assertTrue(notation.all { it.sourceId == capability.sourceId })
        assertTrue(live.provenanceRecords.filter { it.objectiveId == capability.objectiveId && it.synthesis != null }
            .all { it.sourceRecordId.startsWith("ca-coverage:") })
        val validation = V2Validator.validate(live)
        assertTrue(validation.errors.joinToString("\n"), validation.ok)
        assertFalse(V2Validator.unresolvedRequiredSourceCapabilities(live, 26).any { it.claim == capability.supportedClaim })

        val item = live.item("u26-i-postal-2")!!
        val forged = live.copy(items = live.items.map {
            if (it.id == item.id) it.copy(prompt = "Which entry gives the recipient?") else it
        })
        assertFalse(Unit26PostalNotation.hasCheckChain(forged))
        assertTrue(V2Validator.unresolvedRequiredSourceCapabilities(forged, 26).any { it.claim == capability.supportedClaim })
    }
    private fun pack():V2CurriculumPack=V2PackLoader.parse((System.getProperty("unit26.postal.baseline")?.let(::File)?:File(if(File("app").isDirectory) "." else "..","app/src/main/assets/content/v2-curriculum.json")).readText())
}
