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
@Config(sdk=[33])
class Unit17QuestionTransferTest {
    @get:Rule val compose=createComposeRule()
    @Test fun questionCompletionRequiresIndependentCuesDistinctFromGuidedPractice() {
        val p=pack();val o=p.unit(17)!!.objectives.single { it.id=="obj-u17-clock" }
        LocalStore.openInMemory(context()).use { store ->
            for(id in o.practiceStepIds.flatMap { p.step(it)!!.second.itemIds }+o.checkItemIds) {
                val step=p.unit(17)!!.sessions.flatMap { it.steps }.first { id in it.itemIds }
                store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T19:00")!!)
            }
            assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p))
            val guided=o.practiceStepIds.flatMap { p.step(it)!!.second.itemIds }.map { p.item(it)!!.promptLetter }
            assertTrue("Independent question recognition needs distinct complete native cues, rather than replaying the same guided gloss tuple",
                o.checkItemIds.all { p.item(it)!!.promptLetter !in guided })
        }
    }

    @Test fun optionalOriginalGlossesKeepTeachingAndSavedSelectionsWithoutCredit() {
        // T21-FIX (D90, T21-30) expectation change: the three Unit 17 clock-question gloss items (u17-g-clock-0, u17-i-clock-1/2)
        // had no session placement and are retired with OWNER_ACCEPTED rows. The optional vocabulary objective keeps its teaching,
        // offers no retired item in its practice queue, and still gives no credit.
        val p=pack();val retired=listOf("u17-g-clock-0","u17-i-clock-1","u17-i-clock-2")
        retired.forEach { assertNull(it,p.item(it)) }
        val ref=p.unit(17)!!.objectives.single { it.id=="obj-u17-clock-vocabulary" }
        assertFalse(ref.gating);assertTrue(ref.checkItemIds.isEmpty());assertTrue(ref.instructionStepIds.isNotEmpty())
        LocalStore.openInMemory(context()).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(currentUnitNumber=17,startingPoint="RESUME_FROM_BOOK"))
            val queue=practiceQueue(p,store.v2LearnerView(),"vocabulary")
            assertTrue(queue.none { it.id in retired })
            assertTrue(store.v2Attempts().isEmpty());assertTrue(creditItemIds(p,store.v2LearnerView()).isEmpty())
        }
    }
    @Test fun guidedAppleChoiceCannotCompleteIndependentQuestionChecks() {
        val p=pack();val o=objective(p)
        LocalStore.openInMemory(context()).use { store ->
            record(p,store,listOf("u17-g-question-apple"))
            assertEquals(1,creditItemIds(p,store.v2LearnerView()).size)
            assertEquals(V2ObjectiveState.REVIEW_REQUIRED,objectiveState(o,store.v2LearnerView(),p))
            assertTrue(currentUnitRequirements(p,p.unit(17)!!,store.v2LearnerView()).remaining.contains("Demonstrate every check for ${o.title}"))
        }
    }
    @Test fun playerRejectsBookSelectionAsTheClockQuestionMeaning() = wrong("u17-i-question-clock","Asks which book the listener wants.")
    @Test fun playerRejectsClockTimeAsTheBookQuestionMeaning() = wrong("u17-i-question-book","Asks for the current clock time.")
    private fun wrong(id:String,answer:String) {
        val p=pack();val item=p.item(id)!!;val step=p.unit(17)!!.sessions.flatMap { it.steps }.first { id in it.itemIds };val owner=p.step(step.id)!!
        LocalStore.openInMemory(context()).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted=true,currentUnitNumber=17,startingPoint="RESUME_FROM_BOOK",
                currentSessionId=owner.first.id,currentStepIndex=owner.first.steps.indexOf(step)).verifiedResume(p))
            store.recordAnswersBefore(p, step, id)
            compose.setContent { V2App(store=store,pack=p,onRetryOpen={}) }
            compose.onNodeWithTag("v2-continue").performClick()
            compose.onNodeWithTag("v2-option-$id-$answer").performScrollTo().performClick()
            compose.onNodeWithTag("v2-item-feedback-$id").performScrollTo().assertTextEquals("Not quite. Try again. ${item.feedback}")
            assertFalse(id in creditItemIds(p,store.v2LearnerView()))
        }
    }
    @Test fun coordinatedKeyAndApplicationCannotMakeTheClockQuestionAskForABook() {
        val p=pack();val item=p.item("u17-i-question-clock")!!;val a=item.assessment!!;val ids=a.relationParticipantIds;val wrong=item.options[2]
        val reasons=listOf(item.distractorRationales[0],item.distractorRationales[2],"")
        val changed=item.copy(answer=wrong,distractorRationales=reasons,assessment=a.copy(relationParticipantIds=listOf(ids[0],ids[3],ids[2],ids[1]),
            answerSourceIds=listOf(ids[3]),distractorSourceIds=listOf(ids[2],ids[1],""),distractorDifference=reasons))
        val records=p.provenanceRecords.map { r -> if(r.sourceRecordId!="ca-rule-context:${item.id}")r else r.copy(synthesis=r.synthesis!!.copy(
            applications=r.synthesis.applications.map { it.copy(answer=wrong,distractors=listOf(item.options[0],item.answer)) })) }
        assertTrue(records.zip(p.provenanceRecords).all { (x,y)->x.originalSourceText==y.originalSourceText && x.sourceHash==y.sourceHash })
        val result=V2Validator.validate(p.copy(items=p.items.map { if(it.id==item.id)changed else it },provenanceRecords=records))
        assertFalse(result.ok);assertTrue(result.errors.joinToString("\n"),result.errors.any { it.contains("complete rule context") })
    }
    @Test fun coherentNativeTextAndHashForgeryCannotChangeTheAppleQuestion() {
        val p=pack();val records=p.provenanceRecords.map { r -> if(r.itemId!="prov-u17-question-native-apple-ru")r else {
            val text=r.originalSourceText.replace("Которое яблоко моё?","Которое яблоко твоё?");val shipped="Которое яблоко твоё?"
            r.copy(originalSourceText=text,sourceHash=sha(text),shippedText=shipped,contentHash=sha(shipped))
        } }
        val result=V2Validator.validate(p.copy(provenanceRecords=records));assertFalse(result.ok)
        assertTrue(result.errors.joinToString("\n"),result.errors.any { it.contains("frozen distinct question application chain") })
    }
    @Test fun completeNativeQuestionsAndOptionalScopeValidateWithoutProductionClaims() {
        val p=pack();val rs=p.provenanceRecords.filter { it.itemId.startsWith("prov-u17-question-native-") };assertEquals(7,rs.size)
        val raw=File(root(),"catalog/sources/units-3-5/wikibooks/interrogative-4220316.txt").readText()
        rs.forEach { assertTrue(it.originalSourceText in raw);assertTrue(it.shippedText in V2Validator.unfoldWikiLabels(it.originalSourceText));assertEquals(sha(it.originalSourceText),it.sourceHash) }
        assertEquals(setOf("Которое яблоко моё?","Который час?","Которую книгу вы хотите?"),p.items.filter { it.id in setOf("u17-g-question-apple","u17-i-question-clock","u17-i-question-book") }.map { it.promptLetter }.toSet())
        val ref=p.unit(17)!!.objectives.single { it.id=="obj-u17-clock-vocabulary" };assertFalse(ref.gating);assertEquals("GUIDANCE",ref.kind)
        val v=V2Validator.validate(p);assertTrue(v.errors.joinToString("\n"),v.ok)
    }
    private fun record(p:V2CurriculumPack,store:LocalStore,ids:List<String>) {
        for(id in ids) { val step=p.unit(17)!!.sessions.flatMap { it.steps }.first { id in it.itemIds }
            store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T19:00")!!) }
    }
    private fun objective(p:V2CurriculumPack)=p.unit(17)!!.objectives.single { it.id=="obj-u17-clock" }
    private fun sha(s:String)=java.security.MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it.toInt() and 255)}
    private fun context():Context=ApplicationProvider.getApplicationContext()
    private fun root()=File(if(File("app").isDirectory)"." else "..")
    private fun pack()=V2PackLoader.parse(File(root(),"app/src/main/assets/content/v2-curriculum.json").readText())
}
