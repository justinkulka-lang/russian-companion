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
class Unit9AgreementTransferTest {
    @get:Rule val compose=createComposeRule()
    @Test fun completedAgreementNeedsADifferentIndependentMasculineNoun() {
        val p=pack();val o=p.unit(9)!!.objectives.single { it.id=="obj-u9-odindva" }
        LocalStore.openInMemory(context()).use { store ->
            for(id in o.practiceStepIds.flatMap { p.step(it)!!.second.itemIds }+o.checkItemIds) {
                val step=p.unit(9)!!.sessions.flatMap { it.steps }.first { id in it.itemIds }
                store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T20:00")!!)
            }
            assertEquals(V2ObjectiveState.DEMONSTRATED_IN_APP_CHECKS,objectiveState(o,store.v2LearnerView(),p))
            val guided=o.practiceStepIds.flatMap { p.step(it)!!.second.itemIds }.map { p.item(it)!!.promptLetter }
            assertTrue("Independent masculine one evidence must use a different supplied noun, not repeat the guided noun",
                p.item("u9-i-odindva-4")!!.promptLetter !in guided)
        }
    }

    @Test fun guidedAndOtherCorrectPairsCannotCompleteTheIndependentMasculineNoun() {
        val p=pack();val o=objective(p)
        LocalStore.openInMemory(context()).use { store ->
            record(p,store,listOf("u9-g-odindva-0","u9-i-odindva-1","u9-i-odindva-2","u9-i-odindva-3","u9-i-odindva-5"))
            assertEquals(5,creditItemIds(p,store.v2LearnerView()).size)
            assertEquals(V2ObjectiveState.REVIEW_REQUIRED,objectiveState(o,store.v2LearnerView(),p))
        }
    }
    @Test fun playerRejectsTheFeminineFormAndExplainsTheGender() {
        val p=pack();val item=p.item("u9-i-odindva-4")!!;val step=p.unit(9)!!.sessions.flatMap { it.steps }.first { item.id in it.itemIds };val owner=p.step(step.id)!!
        LocalStore.openInMemory(context()).use { store ->
            store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted=true,currentUnitNumber=9,startingPoint="RESUME_FROM_BOOK",
                currentSessionId=owner.first.id,currentStepIndex=owner.first.steps.indexOf(step)).verifiedResume(p))
            store.recordAnswersBefore(p, step, item.id)
            compose.setContent { V2App(store=store,pack=p,onRetryOpen={}) }
            compose.onNodeWithTag("v2-continue").performClick()
            compose.onNodeWithTag("v2-option-${item.id}-одна").performScrollTo().performClick()
            compose.onNodeWithTag("v2-item-feedback-${item.id}").performScrollTo().assertTextEquals("Not quite. Try again. ${item.feedback}")
            assertFalse(item.id in creditItemIds(p,store.v2LearnerView()))
        }
    }
    @Test fun allSixCardsPrecedePracticeAndRemediationRestoresThem() {
        val p=pack();val session=p.unit(9)!!.sessions.single { it.id=="u9-s-odindva" };val teach=session.steps.filter { it.kind=="TEACH" }
        assertEquals(6,teach.size);assertEquals(6,session.steps.takeWhile { it.kind!="GUIDED" }.count { it.kind=="TEACH" })
        val rem=session.steps.single { it.kind=="REMEDIATE" };assertEquals(teach.joinToString("\n\n") { it.body },rem.body)
        assertEquals(teach.flatMap { it.exampleIds }.distinct(),rem.exampleIds)
        assertTrue(teach.last().body.contains("один час"));assertTrue(teach.last().body.contains("час"));assertEquals(10,rem.exampleIds.size)
    }
    @Test fun coordinatedKeyAndApplicationCannotMakeTheFeminineAMasculineAnswer() {
        val p=pack();val item=p.item("u9-i-odindva-4")!!;val a=item.assessment!!;val ids=a.relationParticipantIds
        val reasons=listOf(item.distractorRationales[1],"");val changed=item.copy(answer="одна",distractorRationales=reasons,assessment=a.copy(
            relationParticipantIds=listOf(ids[0],ids[2],ids[1]),answerSourceIds=listOf(ids[2]),distractorSourceIds=listOf(ids[1],""),distractorDifference=reasons))
        val rs=p.provenanceRecords.map { r -> if(r.sourceRecordId!="ca-rule-context:${item.id}")r else r.copy(synthesis=r.synthesis!!.copy(
            applications=r.synthesis.applications.map { it.copy(answer="одна",distractors=listOf("один")) })) }
        assertTrue(rs.zip(p.provenanceRecords).all { (x,y)->x.sourceHash==y.sourceHash && x.originalSourceText==y.originalSourceText })
        val v=V2Validator.validate(p.copy(items=p.items.map { if(it.id==item.id)changed else it },provenanceRecords=rs));assertFalse(v.ok)
        assertTrue(v.errors.joinToString("\n"),v.errors.any { it.contains("complete rule context") })
    }
    @Test fun coherentNativeTextAndHashForgeryCannotChangeTheHourSource() {
        val p=pack();val rs=p.provenanceRecords.map { r -> if(r.itemId!="prov-u9-agreement-transfer-native-noun")r else {
            val text=r.originalSourceText.replace("один час","одна минута");r.copy(originalSourceText=text,sourceHash=sha(text),shippedText="минута",contentHash=sha("минута"))
        } }
        val v=V2Validator.validate(p.copy(provenanceRecords=rs));assertFalse(v.ok)
        assertTrue(v.errors.joinToString("\n"),v.errors.any { it.contains("frozen distinct masculine numeral application chain") })
    }
    private fun record(p:V2CurriculumPack,store:LocalStore,ids:List<String>) {
        for(id in ids) { val step=p.unit(9)!!.sessions.flatMap { it.steps }.first { id in it.itemIds }
            store.v2RecordGovernedAttempt(prepareGovernedAttempt(p,id,p.item(id)!!.answer,PRESCRIBED_CHECK,step.id,"2026-10-13T20:00")!!) }
    }
    private fun objective(p:V2CurriculumPack)=p.unit(9)!!.objectives.single { it.id=="obj-u9-odindva" }
    private fun sha(s:String)=java.security.MessageDigest.getInstance("SHA-256").digest(s.toByteArray(Charsets.UTF_8)).joinToString(""){"%02x".format(it.toInt() and 255)}
    private fun context():Context=ApplicationProvider.getApplicationContext()
    private fun root()=File(if(File("app").isDirectory)"." else "..")
    private fun pack()=V2PackLoader.parse(File(root(),"app/src/main/assets/content/v2-curriculum.json").readText())
}
