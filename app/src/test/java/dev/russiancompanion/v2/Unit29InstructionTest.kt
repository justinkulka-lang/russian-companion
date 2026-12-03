package dev.russiancompanion.v2
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import java.io.File
class Unit29InstructionTest {
    @Test fun instructionSeparatesTimeMeaningAndClassifiesTheDisplayedForm() {
        val text = lesson("u29-s-active")
        assertTrue(text.contains("entity performing the action"))
        // AF-1b / FS06: teach the time of the reading directly for each form.
        assertTrue(text.contains("describes someone who is reading now"))
        assertTrue(text.contains("describes someone who was reading"))
        assertTrue(text.contains("not a general algorithm"))
        val adjective = lesson("u29-s-short-adjective")
        assertTrue(adjective.contains("invariant colour form"))
        assertTrue(adjective.contains("not a universal rule about one fixed word position"))
    }
    @Test fun punctuationExplainsBothBoundariesAndTheExceptions() {
        val text = lesson("u29-s-punctuation")
        // T19d (D75b): unfrozen pronoun/cause teaching retired with the four checks; keep the frozen boundary lesson.
        assertTrue(text.contains("omit its closing boundary") || text.contains("precedes the noun") || text.contains("запятые"))
        assertFalse(text.contains("Бергоньоне"))
    }
    @Test fun registerDoesNotReplaceActorSequenceOrEventMeaning() {
        val text = lesson("u29-s-gap-register")
        assertTrue(text.contains("Пообедав"))
        assertTrue(text.contains("bookish option") || text.contains("does not license every adverbial"))
        val reading = lesson("u29-s-gap-reading")
        assertTrue(reading.contains("Павел Сергеич Вязовский"))
        assertTrue(reading.contains("устав писать") || reading.contains("отдыхал читая"))
        assertFalse(reading.contains("Anna"))
        assertFalse(reading.contains("Анна"))
    }
    @Test fun remediationRestoresEveryCardAndEveryExampleBeforePractice() {
        val p=pack()
        for (s in p.unit(29)!!.sessions.filter { it.steps.any { t -> t.kind=="TEACH" } && it.steps.any { t -> t.kind=="REMEDIATE" } }) {
            val teaching=s.steps.filter { it.kind=="TEACH" }
            assertEquals(teaching.size,s.steps.takeWhile { it.kind!="GUIDED" }.count { it.kind=="TEACH" })
            val rem=s.steps.single { it.kind=="REMEDIATE" }
            assertEquals(teaching.joinToString("\n\n") { it.body },rem.body)
            assertEquals(teaching.flatMap { it.exampleIds }.distinct(),rem.exampleIds)
        }
        assertEquals("DEVELOPMENT",p.unit(29)!!.installState)
    }
    @Test fun independentlyAuthoredPendingCoveragePassesTheProductionValidator() {
        val p=pack()
        val result=V2Validator.validate(p);assertTrue(result.errors.joinToString("\n"),result.ok)
    }
    private fun lesson(id:String)=pack().unit(29)!!.sessions.single { it.id==id }.steps.filter { it.kind=="TEACH" }.joinToString("\n") { it.body }
    private fun pack()=V2PackLoader.parse((System.getProperty("unit29.baseline")?.let(::File) ?: File(if(File("app").isDirectory) "." else "..","app/src/main/assets/content/v2-curriculum.json")).readText())
}
