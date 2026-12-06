package dev.russiancompanion.v2

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createComposeRule
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.V2App
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class Unit7InvariancePreparationUiTest {
    @get:Rule val compose = createComposeRule()
    @Test fun adverbInvarianceLessonShowsTheEnglishRuleAndContinuesToTheNextExplanation() {
        val root = listOf(File("."), File("..")).first { File(it, "app/src/main").isDirectory }
        val pack = V2PackLoader.parse(File(root, "app/src/main/assets/content/v2-curriculum.json").readText())
        val lesson = pack.step("u7-st-teach-adverb-invariance-1")!!
        val next = pack.step("u7-st-teach-adverb-invariance-2")!!.second
        LocalStore.openInMemory(context()).use { store ->
            resume(store, pack, 7, lesson)
            compose.setContent { V2App(store, pack, {}) }
            tag("v2-continue").performClick()
            compose.onNodeWithText(lesson.second.body).performScrollTo().assertIsDisplayed()
            tag("v2-session-continue").performClick()
            compose.waitUntil(30_000) { compose.onAllNodesWithText(next.body).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText(next.body).performScrollTo().assertIsDisplayed()
        }
    }

    private fun resume(store: LocalStore, p: V2CurriculumPack, number: Int, step: Pair<V2Session, V2Step>) {
        store.v2SaveProfile(store.v2Profile().copy(onboardingCompleted = true, currentUnitNumber = number,
            startingPoint = "RESUME_FROM_BOOK", currentSessionId = step.first.id,
            currentStepIndex = step.first.steps.indexOf(step.second)).verifiedResume(p))
    }
    private fun tag(value: String): SemanticsNodeInteraction {
        compose.waitUntil(30_000) { compose.onAllNodesWithTag(value).fetchSemanticsNodes().isNotEmpty() }
        return compose.onNodeWithTag(value)
    }
    private fun context(): Context = ApplicationProvider.getApplicationContext()
}
