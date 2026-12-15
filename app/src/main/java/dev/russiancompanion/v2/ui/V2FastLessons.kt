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
     * Binder self-audit 12/15/2026: the binder lesson (= unit) that first uses each FAST album track, from the audio
     * lines of "FAST pages for the binder" (rev 16.3), which Study Guide rev 17 keeps. FAST 9 track 07 is test-prep
     * work after Lesson 20. Supplement tracks (S01, S02) go with Lesson 2.
     */
    private val trackLessons: Map<Int, List<Pair<IntRange, Int>>> = mapOf(
        1 to listOf(1..6 to 1, 7..11 to 2),
        2 to listOf(1..3 to 3),
        3 to listOf(1..5 to 4),
        4 to listOf(1..2 to 5, 3..4 to 6),
        5 to listOf(1..5 to 7),
        6 to listOf(1..2 to 8, 3..3 to 12),
        7 to listOf(1..7 to 9, 8..11 to 10, 12..12 to 11),
        8 to listOf(1..3 to 13, 4..5 to 14, 6..7 to 17),
        9 to listOf(1..7 to 20),
        10 to listOf(1..3 to 16, 4..6 to 18, 7..9 to 19),
    )

    /** The binder lesson for an album track such as "07" or "S01"; null when the binder does not list it. */
    fun binderLesson(fastNumber: Int, track: String): Int? {
        if (track.firstOrNull() == 'S') return if (fastNumber == 1) 2 else null
        val n = track.toIntOrNull() ?: return null
        return trackLessons[fastNumber]?.firstOrNull { n in it.first }?.second
    }
}
