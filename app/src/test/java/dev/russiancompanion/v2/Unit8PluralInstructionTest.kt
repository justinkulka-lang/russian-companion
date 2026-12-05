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
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[33])
class Unit8PluralInstructionTest {
 @get:Rule val compose=createComposeRule()
 @Test fun everyPluralCardPrecedesPracticeAndFullRemediationRestoresFourteenForms() {
  val p=pack();val s=p.unit(8)!!.sessions.single{it.id=="u8-s-plural"};val t=s.steps.filter{it.kind=="TEACH"};val rem=s.steps.single{it.kind=="REMEDIATE"}
  assertEquals(8,t.size);assertEquals(8,s.steps.takeWhile{it.kind!="GUIDED"}.count{it.kind=="TEACH"});assertEquals(t.joinToString("\n\n"){it.body},rem.body);assertEquals(t.flatMap{it.exampleIds}.distinct(),rem.exampleIds);assertEquals(14,rem.exampleIds.size)
  // T15c: the dictionary-label commentary (inventory entry 791) is removed and the algorithm-scope claim (812) is
  // reworded to an instruction; the gender teaching (793) is kept and marked.
  assertFalse(rem.body.contains("dictionary labels, not plural English translations"));assertTrue(rem.body.contains("retains its dictionary gender"));assertFalse(rem.body.contains("not establish an unrestricted productive plural algorithm"));assertTrue(rem.body.contains("Review these seven pairs."))
  assertTrue("retains its dictionary gender" in rem.russianFacts.single{it.startsWith("Each noun retains its dictionary gender")})
 }
 @Test fun earlierSevenAnswerPluralCompletionCannotCreditLaterSpellingReinforcement() {
  val p=pack();val u=p.unit(8)!!;assertTrue(u.sessions.indexOfFirst{it.id=="u8-s-plural"}<u.sessions.indexOfFirst{it.id=="u8-s-spelling"});val o=objective(p,"plural")
  // T15g (CC010): the spelling guide moved from кни́га (u8-i-plural-6's cue) to the adjective хоро́ший.
  assertEquals(p.provenanceRecords.single { it.itemId == "prov-t15c-u8-plural-kniga-sg-dat" }.shippedText,
      p.item("u8-i-plural-6")!!.promptLetter);assertEquals("хоро́ший",p.item("u8-g-spelling-0")!!.promptLetter)
  LocalStore.openInMemory(context()).use { store ->
   record(p,store,o.practiceStepIds.flatMap{p.step(it)!!.second.itemIds}+o.checkItemIds);assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p));assertEquals(13,creditItemIds(p,store.v2LearnerView()).size) /* T15c: 1 guided + 6 closed + 6 typed plural checks */
   assertFalse("u8-g-spelling-0" in creditItemIds(p,store.v2LearnerView()));assertTrue(objective(p,"spelling").checkItemIds.none{it in creditItemIds(p,store.v2LearnerView())});assertNotEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(objective(p,"spelling"),store.v2LearnerView(),p))
  }
 }
 @Test fun laterSpellingNeedsItsOwnReverseNounAndAdjectiveEvidence() {
  val p=pack();val o=objective(p,"spelling");LocalStore.openInMemory(context()).use { store ->
   record(p,store,o.practiceStepIds.flatMap{p.step(it)!!.second.itemIds});assertNotEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p))
   assertEquals("кни́га",p.item("u8-i-spelling-1")!!.answer);assertEquals("хоро́шие",p.item("u8-i-spelling-2")!!.answer);assertEquals("хоро́шее",p.item("u8-i-spelling-3")!!.answer);assertEquals("хоро́ший",p.item("u8-i-spelling-4")!!.answer)
   record(p,store,o.checkItemIds);assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p))
  }
 }
 @Test fun playerRejectsSingularWordForPluralAndOffersFullPluralRemediation() {
  val p=pack();val i=p.item("u8-i-plural-5")!!;val step=p.unit(8)!!.sessions.flatMap{it.steps}.single{i.id in it.itemIds};val owner=p.step(step.id)!!
  LocalStore.openInMemory(context()).use { store ->
   store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted=true,currentUnitNumber=8,startingPoint="RESUME_FROM_BOOK",currentSessionId=owner.first.id,currentStepIndex=owner.first.steps.indexOf(step)).verifiedResume(p))
   store.recordAnswersBefore(p, step, i.id)
   compose.setContent { V2App(store=store,pack=p,onRetryOpen={}) };compose.onNodeWithTag("v2-continue").performClick()
   compose.onNodeWithTag("v2-option-${i.id}-${i.promptLetter}").performScrollTo().performClick();compose.onNodeWithTag("v2-item-feedback-${i.id}").performScrollTo().assertTextEquals("Not quite. Try again. ${i.feedback}")
   assertFalse(i.id in creditItemIds(p,store.v2LearnerView()))
   compose.onNodeWithTag("v2-remediation-${i.id}").performScrollTo().performClick()
   compose.onNodeWithTag("v2-step-title").assertTextEquals("Review all seven supplied nominative pairs")
   compose.onNodeWithTag("v2-example-ex-or-u8-plural-13").performScrollTo().assertIsDisplayed()
   assertEquals(14,p.unit(8)!!.sessions.single{it.id=="u8-s-plural"}.steps.single{it.kind=="REMEDIATE"}.exampleIds.size)
  }
 }
 private fun objective(p:V2CurriculumPack,k:String)=p.unit(8)!!.objectives.single{it.id=="obj-u8-$k"}
 private fun record(p:V2CurriculumPack,store:LocalStore,ids:List<String>) {for(id in ids){val step=p.unit(8)!!.sessions.flatMap{it.steps}.single{id in it.itemIds};store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T23:00")!!)}}
 private fun context():Context=ApplicationProvider.getApplicationContext()
 private fun pack()=V2PackLoader.parse(File(if(File("app").isDirectory)"." else "..","app/src/main/assets/content/v2-curriculum.json").readText())
}
