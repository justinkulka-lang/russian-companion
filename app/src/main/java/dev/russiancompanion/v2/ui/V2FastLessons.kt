package dev.russiancompanion.v2.ui

/**
 * FAST companion lessons (FSI FAST Russian, Lessons 1-10; U.S. Government work, public domain), transcribed into
 * personal/src/fast and built into assets/fast.
 * Pairing follows the owner's Year One binder rev 17: FAST 1 -> Penguin 1-2, 2 -> 3, 3 -> 4, 4 -> 5-6, 5 -> 7,
 * 6 -> 8 and 12, 7 -> 9-12, 8 -> 13, 14 and 17, 9 -> 20, 10 -> 16, 18 and 19.
 */
internal object FastLessons {
    val titles: Map<Int, String> = mapOf(
        1 to "The alphabet",
        2 to "Geography",
        3 to "Meeting people",
        4 to "Family",
        5 to "Where do you work?",
        6 to "Where do you live?",
        7 to "Shopping",
        8 to "At the restaurant",
        9 to "Getting around",
        10 to "At the hotel",
    )

    private val unitsByFast: Map<Int, List<Int>> = mapOf(
        1 to listOf(1, 2),
        2 to listOf(3),
        3 to listOf(4),
        4 to listOf(5, 6),
        5 to listOf(7),
        6 to listOf(8, 12),
        7 to listOf(9, 10, 11, 12),
        8 to listOf(13, 14, 17),
        9 to listOf(20),
        10 to listOf(16, 18, 19),
    )

    /** The FAST lessons that go with a unit (unit N follows Penguin Lesson N). */
    fun forUnit(unitNumber: Int): List<Int> = unitsByFast.filterValues { unitNumber in it }.keys.sorted()

    /** The first unit a FAST lesson goes with, used to place its lines in the unit range of a practice test. */
    fun firstUnit(fastNumber: Int): Int? = unitsByFast[fastNumber]?.minOrNull()

    fun label(fastNumber: Int): String = "FAST $fastNumber: ${titles[fastNumber].orEmpty()}"

    /**
     * The binder lessons (= units) that use each FAST album track, from "FAST pages for the binder" (rev 16.3), which
     * Study Guide rev 17 keeps. Codex audit H4 (12/16/2026): a track that spans two binder lessons lists both.
     * [FAST_PREP] is test prep week 1, after Lesson 20. Supplement tracks (S01, S02) go with Lesson 2.
     */
    private val trackLessons: Map<Int, List<Pair<IntRange, List<Int>>>> = mapOf(
        1 to listOf(1..6 to listOf(1), 7..11 to listOf(2)),
        2 to listOf(1..3 to listOf(3)),
        3 to listOf(1..5 to listOf(4)),
        4 to listOf(1..2 to listOf(5), 3..4 to listOf(6)),
        5 to listOf(1..5 to listOf(7)),
        6 to listOf(1..2 to listOf(8), 3..3 to listOf(12)),
        7 to listOf(1..5 to listOf(9), 6..7 to listOf(9, 10), 8..9 to listOf(10), 10..11 to listOf(10, 11), 12..12 to listOf(11, 12)),
        8 to listOf(1..3 to listOf(13), 4..4 to listOf(14), 5..5 to listOf(14, 17), 6..7 to listOf(17)),
        9 to listOf(1..4 to listOf(20), 5..6 to listOf(20, FAST_PREP), 7..7 to listOf(FAST_PREP)),
        10 to listOf(1..2 to listOf(16), 3..3 to listOf(16, 18), 4..6 to listOf(18), 7..9 to listOf(19)),
    )

    /** Every binder lesson that uses a track; empty when the binder does not list it. */
    fun binderLessons(fastNumber: Int, track: String): List<Int> {
        if (track.firstOrNull() == 'S') return if (fastNumber == 1) listOf(2) else emptyList()
        val n = track.toIntOrNull() ?: return emptyList()
        return trackLessons[fastNumber]?.firstOrNull { n in it.first }?.second.orEmpty()
    }

    /** How the player names a track's binder lessons, such as "Units 11 and 12" or "Unit 20 and test prep". */
    fun binderLabel(fastNumber: Int, track: String): String? {
        val lessons = binderLessons(fastNumber, track)
        val units = lessons.filter { it != FAST_PREP }
        val prep = FAST_PREP in lessons
        val unitText = when (units.size) {
            0 -> null
            1 -> "Unit ${units[0]}"
            else -> "Units ${units.dropLast(1).joinToString(", ")} and ${units.last()}"
        }
        return when {
            unitText != null && prep -> "$unitText and test prep"
            unitText != null -> unitText
            prep -> "Test prep"
            else -> null
        }
    }

    /** The binder lesson for an album track such as "07" or "S01"; null when the binder does not list it. */
    fun binderLesson(fastNumber: Int, track: String): Int? = binderLessons(fastNumber, track).firstOrNull()
}

/** Test prep week 1 (sittings 401-404), after Lesson 20. */
internal const val FAST_PREP = 21
