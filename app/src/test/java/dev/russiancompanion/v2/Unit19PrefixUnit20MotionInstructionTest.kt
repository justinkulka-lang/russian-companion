package dev.russiancompanion.v2

import dev.russiancompanion.v2.curriculum.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Unit19PrefixUnit20MotionInstructionTest {
    @Test fun dissuadeCueUsesItsExplicitLicensedAspectPartnerWithoutAnswerLeak() {
        val p = pack()
        val i = p.item("u19-i-prefix-caution-2")!!
        assertEquals("отговаривать", i.promptLetter)
        assertEquals("отговорить", i.answer)
        val cue = p.provenanceRecords.first { it.itemId == i.assessment!!.relationParticipantIds.first() }
        assertEquals("src-wikibooks-russian-cc-by-sa", cue.sourceId)
        assertTrue(cue.originalSourceText.contains("отговаривать"))
        assertTrue(cue.originalSourceText.contains("отговорить"))
        for (id in listOf("u19-g-prefix-caution-0", "u19-i-prefix-caution-1")) {
            val item = p.item(id)!!
            assertFalse(item.prompt.contains(item.answer.removePrefix("to ")))
            assertTrue(item.feedback.contains(item.promptLetter!!))
        }
    }
    @Test fun independentLikelihoodChecksHaveDistinctCuesAndFeatures() {
        val p = pack()
        val eclipse = p.item("u19-i-probability-1")!!
        val employees = p.item("u19-i-probability-2")!!
        assertNotEquals(eclipse.promptLetter, employees.promptLetter)
        assertNotEquals(eclipse.assessment!!.testedFeature, employees.assessment!!.testedFeature)
        // T17d (prep section 1): the employee check names the sense from the frozen entry (W:36) against likelihood and
        // indebtedness (W:39, W:33), classified on the W:33-41 excerpt (was "an obligation" against "an expected event", a
        // content-audit stated application).
        assertEquals("obligation", employees.answer)
        assertEquals(listOf("obligation", "likelihood", "indebtedness"), employees.options)
        assertTrue(employees.promptLetter!!.startsWith("Слу́жащие"))
        assertEquals("RULE_CLASSIFIES_SOURCE_EXAMPLE", employees.assessment!!.relationKind)
        // D2: the eclipse check keeps its likelihood-span pair and adds two frozen competing meanings (W:38, W:35).
        assertEquals("EXPLICIT_SOURCE_PAIR", eclipse.assessment!!.relationKind)
        assertEquals(3, eclipse.options.size)
    }
    @Test fun completePrefixAndMotionInstructionPrecedesPracticeAndRemediation() {
        val p = pack()
        // T17e expectation change: Unit 20 teaches in 8 steps (was 7): the forms step (partners, past and present forms) precedes
        // guided practice and is repeated in remediation.
        for ((number, slug, count) in listOf(Triple(19,"prefix-caution",3),Triple(20,"motion",8))) {
            // T21-FIX (D90, T21-29): Unit 20 teaches in two sessions (meanings and directionality, then forms); guided practice and
            // remediation follow the forms step, so the two sessions are read as one teaching sequence.
            val sessions = p.unit(number)!!.sessions.filter { it.id == "u$number-s-$slug" || (number == 20 && it.id == "u20-s-forms") }
            val s = sessions.first().copy(steps = sessions.flatMap { it.steps })
            val teaches = s.steps.takeWhile { it.kind != "GUIDED" }.filter { it.kind == "TEACH" }
            assertEquals(count, teaches.size)
            val body = teaches.joinToString("\n") { it.body }
            p.items.filter { it.objectiveId == "obj-u$number-$slug" }.forEach {
                // T21-FIX (D90, T21-25) expectation change: the decorative cues of the Unit 20 typed checks are dropped, so an item
                // with no cue has no cue to teach; every remaining cue and every option is still taught before practice.
                it.promptLetter?.let { cue -> assertTrue("${it.id} missing cue", body.contains(cue)) }
                it.options.forEach { option -> assertTrue("${it.id} missing option $option", body.contains(option)) }
            }
            val rem = s.steps.first { it.kind == "REMEDIATE" }
            assertEquals(teaches.joinToString("\n\n") { it.body }, rem.body)
            assertEquals(teaches.flatMap { it.exampleIds }.distinct(), rem.exampleIds)
        }
        val motion = p.unit(20)!!.sessions.first { it.id == "u20-s-motion" }.steps.joinToString("\n") { it.body }
        assertTrue(motion.contains("not an aspect pair"))
        assertTrue(motion.contains("does not itself mean perfective or arrival"))
        assertTrue(motion.contains("does not say that he arrived"))
        assertTrue(motion.contains("does not specify how long"))
    }
    @Test fun sourceAndApplicationChainsValidateAndReviewRemainsPending() {
        val p = pack()
        val records = p.provenanceRecords.filter { it.itemId.startsWith("prov-ca-u1920-") }
        // T21-FIX (D90, D97d) expectation change, old -> new: 64 -> 63 Unit 19/20 content-audit research records; T21-04 removed
        // the reviewer-voice sentence from u20-st-teach-motion-5, so its coverage record prov-ca-u1920-motion-teach-5-body left.
        assertEquals(63, records.size)
        records.forEach { assertContentAuditResearch(it) }
        assertTrue(V2Validator.validate(p).errors.joinToString("\n"), V2Validator.validate(p).ok)
        for (n in listOf(19,20)) assertEquals("DEVELOPMENT", p.unit(n)!!.installState)
    }
    @Test fun omittedReviewDefaultsDecodeToTheSameTypedPack() {
        val file = File(if (File("app").isDirectory) "." else "..", "app/src/main/assets/content/v2-curriculum.json")
        val raw = Json.parseToJsonElement(file.readText()).jsonObject
        val explicit = JsonObject(raw + ("provenanceRecords" to JsonArray(raw.getValue("provenanceRecords").jsonArray.map {
            JsonObject(it.jsonObject + mapOf("reviewerIdentity" to JsonPrimitive(""), "reviewerQualification" to JsonPrimitive(""),
                "reviewDate" to JsonPrimitive(""), "reviewedDigest" to JsonPrimitive(""), "audioAssetId" to JsonNull))
        })))
        val compact = V2PackLoader.parse(file.readText())
        val expanded = V2PackLoader.parse(explicit.toString())
        assertEquals(expanded, compact)
        assertEquals(V2Validator.contentReviewDigest(expanded), V2Validator.contentReviewDigest(compact))
    }
    @Test fun neutralMeaningPromptKeepsOtherTargetAndRelationRequirements() {
        val p = pack()
        val i = p.item("u19-i-prefix-caution-1")!!
        assertTrue(V2Validator.featureValid(p, i))
        assertFalse(V2Validator.featureValid(p, i.copy(prompt="Choose an option.")))
        val wrong = i.copy(assessment=i.assessment!!.copy(testedFeature="DISSUADE_PERFECTIVE"))
        assertFalse(V2Validator.featureValid(p, wrong))
    }
    private fun pack(): V2CurriculumPack = V2PackLoader.parse(
        (System.getProperty("unit1920.instruction.baseline")?.let(::File)
            ?: File(if (File("app").isDirectory) "." else "..", "app/src/main/assets/content/v2-curriculum.json")).readText())
}
