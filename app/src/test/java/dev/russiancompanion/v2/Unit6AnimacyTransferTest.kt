package dev.russiancompanion.v2
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.russiancompanion.v2.ui.V2App
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[33])
class Unit6AnimacyTransferTest {
 @get:Rule val compose=createComposeRule()
 @Test fun completeTeachingPrecedesPracticeAndRemediationRestoresElevenExamples() {
  val p=pack();val s=p.unit(6)!!.sessions.single{it.id=="u6-s-animacy"};val t=s.steps.filter{it.kind=="TEACH"};val r=s.steps.single{it.kind=="REMEDIATE"}
  assertEquals(6,s.steps.takeWhile{it.kind!="GUIDED"}.count{it.kind=="TEACH"});assertEquals(t.joinToString("\n\n"){it.body},r.body);assertEquals(t.flatMap{it.exampleIds}.distinct(),r.exampleIds);assertEquals(11,r.exampleIds.size)
  assertTrue(r.body.contains("Matching a genitive form does not change the accusative"));/* T15g (D18d): the check and mastery commentary is removed */ assertFalse(r.body.contains("does not establish completed action"));assertFalse(r.body.contains("not unseen or unrestricted productive mastery"))
  val v=V2Validator.validate(p);assertTrue(v.errors.joinToString("\n"),v.ok)
 }
 @Test fun teacherAndFriendAnswersCannotReplaceRequiredInanimateClassification() {
  val p=pack();val o=obj(p);LocalStore.openInMemory(context()).use { store ->
   record(p,store,listOf("u6-g-animacy-0","u6-i-animacy-1","u6-i-animacy-2"));assertNotEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p));val i=p.item("u6-i-animacy-3")!!
   val step=p.unit(6)!!.sessions.flatMap{it.steps}.single{i.id in it.itemIds};store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,i.id,i.options[1],PRESCRIBED_CHECK,step.id,"2026-10-14T00:00")!!);assertFalse(i.id in creditItemIds(p,store.v2LearnerView()))
   record(p,store,listOf(i.id));assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p));assertEquals(4,creditItemIds(p,store.v2LearnerView()).size)
  }
 }
 @Test fun coordinatedKeyAndApplicationReversalCannotRedefineInanimateCase() {
  val p=pack();val i=p.item("u6-i-animacy-3")!!;val wrong=i.options[1];val a=i.assessment!!;val flipped=i.copy(answer=wrong,assessment=a.copy(answerSourceIds=listOf(a.relationParticipantIds[2]),distractorSourceIds=listOf(a.relationParticipantIds[1],"")))
  val changed=p.copy(items=p.items.map{if(it.id==i.id)flipped else it},provenanceRecords=p.provenanceRecords.map{r->if(r.sourceRecordId=="ca-rule-context:${i.id}")r.copy(synthesis=r.synthesis!!.copy(applications=r.synthesis.applications.map{it.copy(answer=wrong,distractors=listOf(i.answer))}))else r})
  assertFalse(V2Validator.validate(changed).ok)
 }
 @Test fun wrongInanimateCaseDisplaysFeedbackAndFullRemediation() {
  val p=pack();val i=p.item("u6-i-animacy-3")!!;val step=p.unit(6)!!.sessions.flatMap{it.steps}.single{i.id in it.itemIds};val owner=p.step(step.id)!!
  LocalStore.openInMemory(context()).use { store ->
   store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted=true,currentUnitNumber=6,startingPoint="RESUME_FROM_BOOK",currentSessionId=owner.first.id,currentStepIndex=owner.first.steps.indexOf(step)).verifiedResume(p))
    store.recordAnswersBefore(p, step, i.id)
    compose.setContent{V2App(store=store,pack=p,onRetryOpen={})};compose.onNodeWithTag("v2-continue").performClick()
   compose.onNodeWithTag("v2-option-${i.id}-${i.options[1]}").performScrollTo().performClick();compose.onNodeWithTag("v2-item-feedback-${i.id}").performScrollTo().assertTextEquals("Not quite. Try again. ${i.feedback}");assertFalse(i.id in creditItemIds(p,store.v2LearnerView()))
   compose.onNodeWithTag("v2-remediation-${i.id}").performScrollTo().performClick();compose.onNodeWithTag("v2-step-title").assertTextEquals("Review animate pairs and the inanimate chair");compose.onNodeWithTag("v2-example-ex-u6-animacy-transfer-chair").performScrollTo().assertIsDisplayed()
  }
 }
 private fun obj(p:V2CurriculumPack)=p.unit(6)!!.objectives.single{it.id=="obj-u6-animacy"}
 private fun record(p:V2CurriculumPack,s:LocalStore,ids:List<String>){for(id in ids){val step=p.unit(6)!!.sessions.flatMap{it.steps}.single{id in it.itemIds};s.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-14T00:00")!!)}}
 private fun root()=File(if(File("app").isDirectory)"." else "..")
 private fun pack()=V2PackLoader.parse(File(root(),"app/src/main/assets/content/v2-curriculum.json").readText())
 private fun context():Context=ApplicationProvider.getApplicationContext()
 private fun sha(s:String)=MessageDigest.getInstance("SHA-256").digest(s.toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
}
