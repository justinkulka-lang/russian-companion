package dev.russiancompanion.v2.ui

import android.content.Context

/**
 * Year-one plan, Phase B: weak spots steer Today. Besides unit work, Today asks for the test skills the learner is
 * weakest in: the two-week focus skill picked from an interim test comes first, then anything missed before (listening
 * missed on the first hearing, reading questions missed), then new listening, reading or speaking for the units reached.
 */
internal data class SkillInputs(
    val unitNumber: Int,
    /** The interim-test focus skill, while its two weeks last, and the exclusive end date. */
    val focus: TestSkill?,
    val focusUntil: Long?,
    val listeningMissed: Int,
    val listeningNew: Int,
    /** Units whose reading task had a question wrong last time, lowest first. */
    val readingMissedUnits: List<Int>,
    /** Units reached with no reading task done yet, lowest first. */
    val readingNewUnits: List<Int>,
    val speakingNew: Int,
    val speakingDone: Int,
)

internal data class SkillStep(val kind: StudyStepKind, val skill: TestSkill, val title: String, val detail: String, val unit: Int? = null)

internal const val SKILL_STEPS_MAX = 2

internal fun skillSteps(inputs: SkillInputs): List<SkillStep> {
    val focusNote = inputs.focusUntil?.takeIf { inputs.focus != null }?.let { " Your focus runs through ${planDay(it - 1)}." }.orEmpty()
    fun listening(): SkillStep? = when {
        inputs.listeningMissed > 0 -> SkillStep(StudyStepKind.LISTENING, TestSkill.LISTENING,
            "Listening: redo ${inputs.listeningMissed} missed " + if (inputs.listeningMissed == 1) "conversation" else "conversations",
            "FAST conversations you missed on the first hearing.")
        inputs.listeningNew > 0 -> SkillStep(StudyStepKind.LISTENING, TestSkill.LISTENING,
            "Listening: one new FAST conversation", "${inputs.listeningNew} still new. Normal speed, text hidden first.")
        inputs.focus == TestSkill.LISTENING -> SkillStep(StudyStepKind.LISTENING, TestSkill.LISTENING,
            TestSkill.LISTENING.label, focusAdvice(TestSkill.LISTENING))
        else -> null
    }
    fun reading(): SkillStep? {
        inputs.readingMissedUnits.firstOrNull()?.let { u ->
            return SkillStep(StudyStepKind.READING, TestSkill.READING, "Reading: redo the Unit $u text",
                "You missed a question on it last time.", u)
        }
        val next = inputs.readingNewUnits.firstOrNull()
            ?: if (inputs.focus == TestSkill.READING || inputs.focus == TestSkill.WRITING) inputs.unitNumber.coerceIn(1, 20)
            else return null
        return SkillStep(StudyStepKind.READING, TestSkill.READING, "Reading and writing: Unit $next",
            "A short text, three questions and a few sentences of your own.", next)
    }
    fun speaking(): SkillStep? = when {
        inputs.speakingNew > 0 -> SkillStep(StudyStepKind.SPEAKING, TestSkill.SPEAKING, "Speaking: one timed situation",
            "${inputs.speakingNew} new for the units you have reached. Record, play back, compare.")
        inputs.focus == TestSkill.SPEAKING && inputs.speakingDone > 0 -> SkillStep(StudyStepKind.SPEAKING, TestSkill.SPEAKING,
            "Speaking: repeat a situation", "Do one again without looking at the model first.")
        else -> null
    }
    val language = if (inputs.focus == TestSkill.LANGUAGE) SkillStep(StudyStepKind.WORDS, TestSkill.LANGUAGE,
        TestSkill.LANGUAGE.label, focusAdvice(TestSkill.LANGUAGE)) else null
    val byKind = mapOf(TestSkill.LANGUAGE to language, TestSkill.LISTENING to listening(), TestSkill.READING to reading(), TestSkill.SPEAKING to speaking())
    val out = mutableListOf<SkillStep>()
    // The focus skill first. Writing is practised in the reading-and-writing tasks.
    val focusSkill = if (inputs.focus == TestSkill.WRITING) TestSkill.READING else inputs.focus
    byKind[focusSkill]?.let { out += it.copy(detail = it.detail + focusNote) }
    // Then what was missed before, then what is new.
    val missedFirst = listOfNotNull(
        byKind[TestSkill.LISTENING]?.takeIf { inputs.listeningMissed > 0 },
        byKind[TestSkill.READING]?.takeIf { inputs.readingMissedUnits.isNotEmpty() },
    ) + listOfNotNull(byKind[TestSkill.LISTENING], byKind[TestSkill.READING], byKind[TestSkill.SPEAKING])
    missedFirst.forEach { step -> if (out.none { it.kind == step.kind }) out += step }
    val limit = if (focusSkill != null && focusSkill in byKind && byKind[focusSkill] != null) SKILL_STEPS_MAX + 1 else SKILL_STEPS_MAX
    return out.take(limit)
}

/** Reads the skill stores for Today. Off the main thread: it reads several preference files and three asset lists. */
internal fun readSkillInputs(context: Context, unitNumber: Int, today: Long): SkillInputs {
    val clips = readListeningClips(context).filter { !it.held && (FastLessons.firstUnit(it.fast) ?: Int.MAX_VALUE) <= unitNumber }
    val heard = ListeningStore(context).all().filterValues { it.completed }
    val tasks = readReadingTasks(context).filter { it.unit <= unitNumber }.sortedBy { it.unit }
    val read = ReadingStore(context).all()
    val speaking = readSpeaking(context).filter { it.unit <= unitNumber }
    val speakingStore = SpeakingStore(context)
    val focus = TestPlanStore(context).focus?.takeIf { today - it.second in 0 until FOCUS_DAYS }
    return SkillInputs(
        unitNumber = unitNumber,
        focus = focus?.first,
        focusUntil = focus?.let { it.second + FOCUS_DAYS },
        listeningMissed = clips.count { heard[it.id]?.firstRight == false },
        listeningNew = clips.count { it.id !in heard },
        readingMissedUnits = tasks.filter { t -> read[t.id]?.let { it.right < it.of } == true }.map { it.unit },
        readingNewUnits = tasks.filter { it.id !in read }.map { it.unit },
        speakingNew = speaking.count { speakingStore.lastDay(it.id) == null },
        speakingDone = speaking.count { speakingStore.lastDay(it.id) != null },
    )
}
