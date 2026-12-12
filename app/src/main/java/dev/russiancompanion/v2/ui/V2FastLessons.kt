package dev.russiancompanion.v2.ui

/**
 * FAST companion lessons (FSI FAST Russian, Lessons 1-10; U.S. Government work, public domain), transcribed into
 * personal/src/fast and built into assets/fast. FAST 11 is held back for the owner's mock test and is not bundled.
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
}
