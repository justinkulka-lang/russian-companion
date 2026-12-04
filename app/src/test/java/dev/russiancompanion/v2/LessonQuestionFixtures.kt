package dev.russiancompanion.v2

import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.PRESCRIBED_CHECK
import dev.russiancompanion.v2.curriculum.V2CheckItem
import dev.russiancompanion.v2.curriculum.V2CurriculumPack
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.governedSelectionKey
import dev.russiancompanion.v2.curriculum.isTypedResponse
import dev.russiancompanion.v2.curriculum.item
import dev.russiancompanion.v2.curriculum.prepareGovernedAttempt

/** RA-FIX A (D87a): resume a fixture at a later question without giving credit for its earlier questions. */
internal fun LocalStore.recordAnswersBefore(pack: V2CurriculumPack, step: V2Step, itemId: String) {
    for (item in questionsBefore(pack, step, itemId)) {
        val attempt = prepareGovernedAttempt(pack, item.id, item.fixtureWrongAnswer(), PRESCRIBED_CHECK,
            step.id, "2026-12-04T10:00")!!
        v2RecordGovernedAttempt(attempt)
    }
}

internal fun selectionsBefore(pack: V2CurriculumPack, step: V2Step, itemId: String): Map<String, String> =
    questionsBefore(pack, step, itemId).associate { governedSelectionKey(step.id, it.id) to it.fixtureWrongAnswer() }

private fun questionsBefore(pack: V2CurriculumPack, step: V2Step, itemId: String): List<V2CheckItem> =
    step.itemIds.takeWhile { it != itemId }.map { pack.item(it)!! }

private fun V2CheckItem.fixtureWrongAnswer(): String =
    if (isTypedResponse()) "Earlier fixture response" else options.first { it != answer }
