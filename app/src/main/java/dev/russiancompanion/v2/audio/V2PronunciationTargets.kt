package dev.russiancompanion.v2.audio

import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2UnitState
import dev.russiancompanion.v2.curriculum.completedStepCounts
import dev.russiancompanion.v2.curriculum.currentCompletedUnitNumbers
import dev.russiancompanion.v2.curriculum.openable
import dev.russiancompanion.v2.curriculum.requiredInstructionSteps
import dev.russiancompanion.v2.curriculum.unitState

internal data class PronunciationTarget(
    val stepId: String,
    val phrase: String,
    val clip: VerifiedLessonClip,
)

internal fun pronunciationTargets(
    pack: V2CurriculumPack,
    learner: V2LearnerView,
    audio: LessonAudioClips?,
): List<PronunciationTarget> {
    if (audio == null || pack.schemaVersion != 1) return emptyList()
    val reached = currentCompletedUnitNumbers(pack, learner) + learner.currentUnitNumber
    val examples = pack.examples.associateBy { it.id }
    return buildList {
        for (unit in pack.units.filter {
            it.number in reached && it.openable() && unitState(pack, it, learner) != V2UnitState.LOCKED
        }) {
            for (step in requiredInstructionSteps(unit)) {
                if (!completedStepCounts(pack, learner, step.id)) continue
                for (id in step.exampleIds) {
                    val example = examples[id] ?: continue
                    val reference = audio.exampleReference(example.id, example.display) ?: continue
                    val clip = audio.verifiedClip(reference) ?: continue
                    add(PronunciationTarget(step.id, example.display, clip))
                }
            }
        }
    }.distinctBy { it.clip.id }
}
