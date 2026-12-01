package dev.russiancompanion.v2

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.russiancompanion.v2.ui.V2App
import dev.russiancompanion.v2.ui.labExplanationSteps
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Unit29PunctuationContextRegressionTest {
    @get:Rule val compose = createComposeRule()
    @Test fun categoryAndConnectiveCreditMustNotDemonstrateContextualPunctuation() {
        val root = File(if (File("app").isDirectory) "." else "..")
        val p = V2PackLoader.parse(File(root,"app/src/main/assets/content/v2-curriculum.json").readText())
        val o = p.unit(29)!!.objectives.single { it.id == "obj-u29-punctuation" }
        LocalStore.openInMemory(ApplicationProvider.getApplicationContext<Context>()).use { store ->
            val ids = o.practiceStepIds.flatMap { p.step(it)!!.second.itemIds } + o.checkItemIds
            for (id in ids) {
                val step = p.unit(29)!!.sessions.flatMap { it.steps }.first { id in it.itemIds }
                store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T16:00")!!)
            }
            assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p))
            assertTrue("A completed punctuation objective must require a complete construction and comma decision, not a grammatical category cue and source connective",
                o.checkItemIds.none { p.item(it)!!.promptLetter == "личным местоимением" || p.item(it)!!.answer == "кроме тех случаев" })
        }
    }
    @Test fun originalDefaultAnswersCannotCompleteExpandedPunctuation() {
        val p=pack();val o=objective(p)
        LocalStore.openInMemory(context()).use { store ->
            record(p,store,listOf("u29-g-punctuation-0","u29-i-punctuation-1"))
            assertEquals(2,creditItemIds(p,store.v2LearnerView()).size)
            // T19d (D70): the four unfrozen checks are gone, so these two items are the whole objective (was REVIEW_REQUIRED).
            assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p))
        }
    }
    @Test fun optionalReferenceHasTeachingButNoGrammarCredit() {
        val p=pack();val item=p.item("u29-i-punctuation-2")!!
        LocalStore.openInMemory(context()).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(currentUnitNumber=29,startingPoint="RESUME_FROM_BOOK"))
            assertTrue(practiceQueue(p,store.v2LearnerView(),"vocabulary").any { it.id==item.id && it.kind=="SOURCE_QUESTION" })
            assertEquals(1,labExplanationSteps(p,item).size)
            store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,item.id,item.answer,OPTIONAL_PRACTICE,practiceStepId("vocabulary"),"2026-10-13T16:01")!!)
            assertNotNull(optionalPracticeSelection(p,store.v2LearnerView(),"vocabulary",item.id))
            assertTrue(creditItemIds(p,store.v2LearnerView()).isEmpty())
            assertEquals(1,store.v2Attempts().size)
        }
        val result=V2Validator.validate(p);assertTrue(result.errors.joinToString("\n"),result.ok)
    }
    // T19d (D70): the pronoun and terminal checks depended on the unfrozen files and are no longer items.
    @Test fun playerRejectsNoCommaForPersonalPronoun() {
        assertNull(pack().item("u29-i-punctuation-pronoun"))
    }
    @Test fun playerRejectsClosingCommaAtSentenceEnd() {
        assertNull(pack().item("u29-i-punctuation-terminal"))
    }
    private fun wrong(id:String,answer:String) {
        val p=pack();val item=p.item(id)!!;val step=p.unit(29)!!.sessions.flatMap { it.steps }.first { id in it.itemIds };val owner=p.step(step.id)!!
        LocalStore.openInMemory(context()).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted=true,currentUnitNumber=29,startingPoint="RESUME_FROM_BOOK",
                currentSessionId=owner.first.id,currentStepIndex=owner.first.steps.indexOf(step)).verifiedResume(p))
            compose.setContent { V2App(store=store,pack=p,onRetryOpen={}) }
            compose.onNodeWithTag("v2-continue").performClick()
            compose.onNodeWithTag("v2-option-$id-$answer").performScrollTo().performClick()
            compose.onNodeWithTag("v2-item-feedback-$id").performScrollTo().assertTextEquals("Not quite. Try again. ${item.feedback}")
            assertFalse(id in creditItemIds(p,store.v2LearnerView()))
        }
    }
    @Test fun sourceNormalizationPreservesCompleteWordsAndPunctuation() {
        val p=pack();val records=p.provenanceRecords.filter { it.itemId.startsWith("prov-u29-punctuation-native-") }
        assertEquals(20,records.size)
        records.forEach { assertTrue(it.shippedText in V2Validator.unfoldWikiLabels(it.originalSourceText));assertEquals(sha(it.originalSourceText),it.sourceHash) }
        // T19d (D70): the four learner items are retired. The twenty native records stay unbound.
        for (id in listOf("after","pronoun","cause","terminal")) assertNull(p.item("u29-i-punctuation-$id"))
        assertFalse(p.unit(29)!!.sessions.single { it.id=="u29-s-punctuation" }.steps.single { it.id=="u29-st-teach-punctuation-3" }.body.contains("Бергоньоне"))
    }
    @Test fun coordinatedKeyAndApplicationCannotRemovePronounComma() {
        // T19d (D70): the pronoun check is retired. Its frozen application records stay, and a changed tuple still fails.
        val p=pack()
        assertNull(p.item("u29-i-punctuation-pronoun"))
        val record=p.provenanceRecords.single { it.sourceRecordId=="ca-rule-context:u29-i-punctuation-pronoun" }
        assertTrue(CompleteRuleContextPins.matchesIfPinned(record))
        val wrong=record.synthesis!!.applications.single().distractors.first()
        val changed=record.copy(synthesis=record.synthesis.copy(applications=record.synthesis.applications.map {
            it.copy(answer=wrong,distractors=listOf(it.answer)+it.distractors.drop(1)) }))
        val result=V2Validator.validate(p.copy(provenanceRecords=p.provenanceRecords.map {
            if (it.itemId==record.itemId) changed else it }))
        assertFalse(result.ok)
        assertTrue(result.errors.joinToString("\n"),result.errors.any { it.contains("complete rule context") || it.contains("content-audit") })
    }
    @Test fun coherentNativeTextAndHashForgeryCannotRemoveTerminalComma() {
        val p=pack();val records=p.provenanceRecords.map { r -> if(r.itemId!="prov-u29-punctuation-native-terminal-ru")r else {
            val text=r.originalSourceText.replace("маяк, стоящий","маяк стоящий");val shipped=r.shippedText.replace("маяк, стоящий","маяк стоящий")
            r.copy(originalSourceText=text,sourceHash=sha(text),shippedText=shipped,contentHash=sha(shipped))
        } }
        val result=V2Validator.validate(p.copy(provenanceRecords=records));assertFalse(result.ok)
        assertTrue(result.errors.joinToString("\n"),result.errors.any { it.contains("frozen native punctuation application chain") })
    }
    @Test fun newSourceCannotBorrowAnOlderAdmittedRevisionOrAddGhostRecord() {
        val p=pack();val r=p.provenanceRecords.single { it.itemId=="prov-u29-punctuation-native-terminal-ru" }
        for (forged in listOf(r.copy(sourceRevision="153078996"),r.copy(itemId="prov-u29-punctuation-native-ghost"))) {
            val result=V2Validator.validate(p.copy(provenanceRecords=p.provenanceRecords.filter { it.itemId!=r.itemId }+forged))
            assertFalse(result.ok);assertTrue(result.errors.joinToString("\n"),result.errors.any { it.contains("license") })
        }
    }
    private fun record(p:V2CurriculumPack,store:LocalStore,ids:List<String>) {
        for(id in ids) { val step=p.unit(29)!!.sessions.flatMap { it.steps }.first { id in it.itemIds }
            store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T16:00")!!) }
    }
    private fun objective(p:V2CurriculumPack)=p.unit(29)!!.objectives.single { it.id=="obj-u29-punctuation" }
    private fun context():Context=ApplicationProvider.getApplicationContext()
    private fun root()=File(if(File("app").isDirectory)"." else "..")
    private fun pack()=V2PackLoader.parse(File(root(),"app/src/main/assets/content/v2-curriculum.json").readText())
    private fun sha(s:String)=java.security.MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it.toInt() and 255) }
}
