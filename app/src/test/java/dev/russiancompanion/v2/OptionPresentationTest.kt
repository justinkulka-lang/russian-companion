package dev.russiancompanion.v2

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.backup.*
import dev.russiancompanion.v2.curriculum.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class OptionPresentationTest {
    @Test fun currentCorpusPreservesEveryOptionAndDispersesCorrectPositionsInAllThreeRoutes() {
        val p = OptionPresentationFixture.pack
        // CC015 adds four guided targets; CC012 later changes exactly four availability items.
        // T14-a appends 18 Units 1-2 items after them (17 checked print pairs and one guided item);
        // T14-b adds nine typed items with no options (eight checked, one guided) for Units 1-2, then two
        // closed gender checks and fourteen typed items (twelve checked, two guided) for Units 3-4;
        // T14-c adds seven typed question-word items (six checked, one guided) for Unit 5; T14-n2 replaces six
        // Unit 2 print pairs with six concept checks and adds one guided concept item. T15a removes four Unit 6
        // cue-only items (earlier in the list) and appends eight typed Unit 6 items. T15b appends fifteen typed
        // Unit 7 items with no options.
        // T15g (CC010/IA016): u10-i-absence-3 and u10-i-absence-4 (list positions 213-214) are retired, so the count is
        // 730 -> 728 and the four guided targets move from 618 to 616. The answer-first count stays 558: the retired
        // u10-i-absence-3 led with its answer and the re-cued u10-i-have-3 now does.
        // T15h (D25i): u10-i-absence-5 is appended (728 -> 729; the guided targets stay at 616) and leads with its answer
        // (answer-first 558 -> 559).
        // T15i (CC027): u7-i-manner-4, before the guided targets and led by its answer, is retired (729 -> 728; the guided
        // targets move from 616 to 615; answer-first 559 -> 558).
        // T16: twelve typed Unit 11 checks with no options are appended (728 -> 740; guided targets and answer-first unchanged).
        // T16b: eight typed Unit 12 checks with no options are appended (740 -> 748); T16c: eleven typed Unit 13 checks (748 -> 759); T16d: fourteen typed Unit 14 checks (759 -> 773); T16e: fourteen typed Unit 15 checks (773 -> 787); T17a: eight typed Unit 16 checks (787 -> 795); T17b: eleven typed Unit 17 checks (795 -> 806); T17c: sixteen typed Unit 18 checks and two typed Unit 18 guided items (806 -> 824); T17d: twelve typed Unit 19 checks and two typed Unit 19 guided items (824 -> 838).
        // T17e: twelve typed Unit 20 checks and two typed Unit 20 guided items are appended (838 -> 852).
        // T18a-2 expectation change, old -> new: 852 -> 867; fifteen typed Unit 21 checks are appended (D54e).
        // T18b expectation change, old -> new: 867 -> 873; six typed Unit 22 checks are appended (D56c).
        // T18c-1 (D57a, D58b): 873 -> 870 items, guided targets start at index 615 -> 612, and answer-first items 557 -> 554.
        // T18c-2 (D57e): 870 -> 880 total items and 662 -> 672 required displays; the ten typed items have no options.
        // T18d (D62): 880 -> 886 items, guided index 612 -> 610, answer-first 554 -> 552.
        // T18e (D64): 886 -> 893 items.
        // T18de (D71): 893 -> 895 items, 685 -> 687 required displays, 552 -> 554 answer-first items and 371 -> 373 answer-first required displays.
        // T19a (D75a): 895 -> 887 items, 687 -> 679 required displays, 554 -> 546 and 373 -> 365 answer-first. T19d: 546 -> 542 and 365 -> 361 after four Unit 29 punctuation items left.
        // T19a: 887 -> 897 items (ten typed Unit 26 checks).
        // T19b (D78a): 897 -> 906 items (nine typed Unit 27 checks).
        // T19c integration: 925 / 919 -> 933.
        // T14-A1 (D82a): 933 -> 950 items with dictation.
        // AF-2 / FS19: 950 -> 948 after removal of two retired guided controls.
        // T21-FIX (D90) expectation change, old -> new: 948 -> 942. T21-FIX-A retires the three Unit 7 checks and their guided
        // wording quiz (948 -> 946; the item-count pins elsewhere already moved); T21-FIX-B retires u17-i-calendar-date-2 (T21-26)
        // and u17-g-clock-0, u17-i-clock-1/2 (T21-30), all OWNER_ACCEPTED.
        // T21-FIX (D90, D99) expectation change, old -> new: 942 -> 938. Group 3 retires u29-i-punctuation-2 and
        // u30-*-letter-names-0..2 (T21-30, OWNER_ACCEPTED); T21-39 replaces u29-i-type-0..8 one for one.
        // T-AUDIO-2 phase 2 (D110a) expectation change: 938 -> 942 after four new typed dictation items.
        assertEquals(942, p.items.size)
        assertEquals(setOf("u4-g-present-говорить-я", "u4-g-present-видеть-я", "u4-g-present-писать-я", "u4-g-present-идти-я"),
            // T18e (D64): guided index 610 -> 609 after retirement of the old policy item.
            // T19a (D75a): 609 -> 601 after eight Unit 26 checks were retired.
            // T19d: 601 -> 597 after four Unit 29 punctuation items left mid-list.
            // AF-1b / FS05: the Unit 27 policy check left this part of the corpus, moving the offset 597 -> 596.
            // AF-2 / FS19: retiring two dictionary controls moves the same guided fixture 596 -> 594.
            // T21-FIX (D90): T21-FIX-A retirements and inserted items before the fixture move it 594 -> 586.
            // T21-FIX (D90, D99) expectation change, old -> new: 586 -> 582. The T21-26/T21-30 Unit 17 retirements and the
            // Group 3 retirements (u29-i-punctuation-2, u30-*-letter-names-0..2) all sit before the fixture; item order is unchanged.
            p.items.drop(582).take(4).map { it.id }.toSet())
        // T17f expectation change: 558 -> 557. u17-i-age-2, which led with its answer, is a typed check with no options (CC028,
        // D50c/D50f); the item count is unchanged.
        // T19d: 546 -> 542 after four Unit 29 punctuation items left the corpus.
        // AF-2 / FS19: 542 -> 540 because both removed controls stored their key first.
        // T21-FIX (D90) expectation change, old -> new: 540 -> 531 items that store their key first (T21-FIX-A and T21-FIX-B
        // retirements and rebuilt guided items; the displays below still disperse it).
        // T21-FIX (D90, D99, D100) expectation change, old -> new: 531 -> 527. Group 3 retires four items that stored their key
        // first (u29-i-punctuation-2, u30-*-letter-names-0..2); u24-i-placement-2 stays as shipped (D100a).
        assertEquals(527, p.items.count { it.options.firstOrNull() == it.answer })
        val routes = p.units.flatMap { it.sessions }.flatMap { it.steps }
            .flatMap { step -> step.itemIds.map { p.item(it)!! to step.id } }
        for ((name, displays) in listOf(
            "lesson" to routes.map { (item, step) -> item to lessonPresentedOptions(item, step) },
            "required" to p.units.flatMap { it.objectives }.filter { it.gating }.flatMap { it.checkItemIds }.distinct().map { id ->
                val item = p.item(id)!!
                val step = routes.first { it.first.id == id }.second
                item to lessonPresentedOptions(item, step)
            },
            "lab" to p.items.map { it to labPresentedOptions(it, "mixed") },
            "review" to p.items.map { it to presentedOptions(it, reviewOptionContext("corpus-distribution", 0)) },
        )) {
            if (name == "required") {
                // T18c-1 (D57a, D58b): 664 -> 662 required displays and 375 -> 373 with the stored answer first.
                // T18d (D62): 672 -> 678 required displays and 373 -> 371 with the answer first.
                // T18e (D64): 678 -> 685 required displays, including seven typed displays.
                // T19a (D75a): 685 -> 679. T19a standard: 679 -> 689 (ten typed Unit 26 checks).
                // T19b (D78a): 689 -> 698 (nine typed Unit 27 checks).
                // T19c integration: 717 / 709 -> 723.
                // T14-A1 (D82a): 723 -> 740 required displays.
                // T21-FIX (D90) expectation change, old -> new: 740 -> 736 required displays (T21-FIX-A 740 -> 737; T21-FIX-B
                // retires u17-i-calendar-date-2).
                // T-AUDIO-2 phase 2 (D110a) expectation change: 736 -> 740 after four new dictation items enter the corpus.
                assertEquals(740, displays.size)
                // T15h: u10-i-absence-5 stores its answer first (376 -> 377); displays still disperse (checked below).
                // T15i: the retired u7-i-manner-4 stored its answer first (377 -> 376).
                // T17f: u17-i-age-2, which stored its answer first, is a typed check with no options (376 -> 375; CC028, D50c/D50f).
                // T21-FIX (D90): 359 -> 355 required displays that store their key first.
                assertEquals(355, displays.count { (item, _) -> item.options.firstOrNull() == item.answer }) // T19d: 365 -> 361 // T19e (D77e): 361 -> 359
            }
            displays.forEach { (item, order) ->
                assertEquals(item.id, item.options.sorted(), order.sorted())
                assertEquals(item.options.size, order.size)
            }
            val positions = displays.groupingBy { (item, order) -> order.indexOf(item.answer) }.eachCount()
            println("CC001 $name displays=${displays.size} correctPositions=$positions")
            // A first-position strategy must fail on a majority of these current displays.
            assertTrue("$name: $positions", (positions[0] ?: 0) < displays.size / 2)
            assertTrue("$name: $positions", positions.size >= 3)
        }
    }

    @Test fun permutationIgnoresAnswerFeedbackAndAuthoredOrderingAndHasAFixedVersionVector() {
        val i = OptionPresentationFixture.pack.items.first { it.options.size >= 3 }
        val first = lessonPresentedOptions(i, "fixed-context")
        assertEquals(first, lessonPresentedOptions(i.copy(answer = i.options.first { it != i.answer },
            feedback = "changed", options = i.options.reversed()), "fixed-context"))
        // Cross-runtime vector catches accidental changes to encoding, SHA ordering or version.
        val vector = i.copy(id = "vector", options = listOf("a", "b", "c"))
        assertEquals(listOf("a", "b", "c"), presentedOptions(vector, "vector-context"))
        assertEquals(i.options, OptionPresentationFixture.pack.item(i.id)!!.options)
    }

    @Test fun lessonLabAndReviewContextsAreStableButReviewAssignmentIdsVaryPresentation() {
        val i = OptionPresentationFixture.pack.items.first { it.options.size >= 3 }
        val order = lessonPresentedOptions(i, "step")
        repeat(10) { assertEquals(order, lessonPresentedOptions(i.copy(), "step")) }
        assertEquals(labPresentedOptions(i, "grammar"), labPresentedOptions(i.copy(), "grammar"))
        val orders = (0..99).map { presentedOptions(i, reviewOptionContext("assignment-$it", 0)) }.toSet()
        assertTrue(orders.size >= 4)
        assertNotEquals(closedResponseRuleDigest(), presentedReviewResponseRuleDigest())
    }


    @Test fun newRulePreservesExactScoringAndOrderThroughBackupAndNamedDatabaseReopen() {
        val p = OptionPresentationFixture.pack
        val context: Context = ApplicationProvider.getApplicationContext()
        val name = "option-presentation-${System.nanoTime()}.db"
        val temp = File(context.cacheDir, "option-backup-${System.nanoTime()}")
        try {
            LocalStore.openInMemory(context).use { s ->
                OptionPresentationFixture.prepare(s)
                val a = s.openCumulativeReview(p, 3, s.learnerMutationEpoch())!!
                assertEquals(presentedReviewResponseRuleDigest(), a.responseRuleDigest)
                val before = a.slots.mapIndexed { index, slot -> reviewPresentedOptions(p.item(slot.itemId)!!, a, index) }
                val ordinary = creditItemIds(p, s.v2LearnerView())
                for ((index, slot) in a.slots.withIndex()) {
                    val item = p.item(slot.itemId)!!
                    assertTrue(s.answerCumulativeReview(p, a.id, index, before[index].first { it != item.answer }, s.learnerMutationEpoch()))
                    assertFalse(index in completedReviewSlots(p, a, s.cumulativeReviewHistory().second))
                    assertTrue(s.answerCumulativeReview(p, a.id, index, before[index].single { it == item.answer }, s.learnerMutationEpoch()))
                    assertTrue(index in completedReviewSlots(p, a, s.cumulativeReviewHistory().second))
                }
                assertEquals(ordinary, creditItemIds(p, s.v2LearnerView()))
                val bytes = ByteArrayOutputStream()
                writeGovernedBackup(bytes, "dev.russiancompanion", p.packId, p.packVersion, "FOLLOW_SYSTEM", s.governedLearnerDocument(), emptyList())
                val read = readGovernedBackup(bytes.toByteArray().inputStream(), "dev.russiancompanion", p.packId, p.packVersion, temp)
                assertTrue(read is BackupReadResult.Valid)
                LocalStore.openNamed(context, name).use { target ->
                    assertEquals(GovernedReplaceOutcome.REPLACED, target.replaceGovernedLearner((read as BackupReadResult.Valid).backup.document, emptyList()))
                }
                LocalStore.openNamed(context, name).use { target ->
                    val resumed = target.openCumulativeReview(p, 3, target.learnerMutationEpoch())!!
                    assertEquals(a, resumed)
                    assertEquals(before, resumed.slots.mapIndexed { index, slot -> reviewPresentedOptions(p.item(slot.itemId)!!, resumed, index) })
                    assertEquals(s.cumulativeReviewHistory(), target.cumulativeReviewHistory())
                    assertEquals(a.slots.indices.toSet(), completedReviewSlots(p, resumed, target.cumulativeReviewHistory().second))
                }
                val forged = a.copy(responseRuleDigest = "0".repeat(64)).let { it.copy(digest = reviewAssignmentDigest(it)) }
                assertFalse(reviewAssignmentCurrent(p, forged))
                assertTrue(reviewPresentedOptions(p.item(a.slots[0].itemId)!!, forged, 0).isEmpty())
            }
        } finally { context.deleteDatabase(name); temp.deleteRecursively() }
    }
}

internal object OptionPresentationFixture {
    val root get() = File(if (File("app").isDirectory) "." else "..")
    val pack by lazy { V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText()).also { V2PackIdentityIndex.warm(it) } }
    fun prepare(s: LocalStore) {
        val p = pack
        for (n in 1..2) {
            s.v2SaveProfile(s.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = n))
            for (step in p.unit(n)!!.sessions.flatMap { it.steps }) {
                for (id in step.itemIds) s.v2RecordGovernedAttempt(prepareGovernedAttempt(p, id, p.item(id)!!.answer,
                    PRESCRIBED_CHECK, step.id, "fixed-clock")!!)
                s.v2CompleteGovernedStep(step.id, governedStepCompletionDigest(p, s.v2LearnerView(), step.id)!!, "fixed-clock")
            }
            s.v2AttestBook(n, "fixed-clock"); s.v2CompleteUnit(n, "fixed-clock")
        }
        s.v2SaveProfile(s.v2Profile().copy(currentUnitNumber = 3))
    }
}
