package dev.russiancompanion.v2

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.russiancompanion.v2.ui.V2Scaffold
import dev.russiancompanion.v2.ui.V2Tab
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.RussianCompanionApplication
import dev.russiancompanion.data.local.LocalStore
import dev.russiancompanion.v2.curriculum.*
import dev.russiancompanion.v2.ui.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Saved-instance-state restoration; no process-death or device-acceptance claim. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ScreenStateRestorationTest {
    @get:Rule val compose = createComposeRule()

    @Test
    @Config(qualifiers = "w820dp-h920dp")
    fun navigationKeepsTheCurrentTabWhenTheWindowWidensAndNarrows() {
        var width by mutableStateOf(420.dp)
        var tab by mutableStateOf(V2Tab.TODAY)
        compose.setContent {
            Box(Modifier.width(width)) {
                V2Scaffold("Window", tab, { tab = it }) {}
            }
        }
        compose.onNodeWithTag("v2-bottom-nav").assertIsDisplayed()
        compose.onNodeWithText("Reference").performClick()
        compose.runOnIdle { width = 720.dp }
        compose.onNodeWithTag("v2-navigation-rail").assertIsDisplayed()
        compose.onNodeWithTag("v2-bottom-nav").assertDoesNotExist()
        compose.runOnIdle { assertEquals(V2Tab.REFERENCE, tab) }
        compose.onNodeWithText("Course").performClick()
        compose.runOnIdle { width = 420.dp }
        compose.onNodeWithTag("v2-bottom-nav").assertIsDisplayed()
        compose.runOnIdle { assertEquals(V2Tab.COURSE, tab) }
    }

    @Test fun referenceQuerySurvivesRestoreWithoutOpeningOrWritingAnything() = withStore { store ->
        val p = OptionPresentationFixture.pack
        val before = store.governedLearnerDocument()
        var opens = 0
        val restore = StateRestorationTester(compose)
        restore.setContent { V2ReferenceScreen(p, store.v2LearnerView(), {}, { opens++ }) }
        val query = "unmatched-reference-query"
        compose.onNodeWithTag("v2-reference-search").performTextInput(query)
        compose.onNodeWithText("No lessons or reference entries match.").assertIsDisplayed()
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithTag("v2-reference-search").assertTextContains(query)
        compose.onNodeWithText("No lessons or reference entries match.").assertIsDisplayed()
        assertEquals(0, opens)
        assertEquals(before, store.governedLearnerDocument())
    }

    @Test fun alphabetChoiceSurvivesRestoreAndRemainsSelectableByItsLabel() = withStore { store ->
        val p = OptionPresentationFixture.pack
        val before = store.governedLearnerDocument()
        val letter = p.letters.first()
        var recognitions = 0
        val restore = StateRestorationTester(compose)
        restore.setContent { V2AlphabetLabScreen(p, store.v2LearnerView(), {}, { recognitions++ }) }
        val tile = compose.onNodeWithTag("v2-letter-${letter.uppercase}")
        tile.performScrollTo().assertTextContains(letter.uppercase).assertHasClickAction().assertIsNotSelected()
        tile.performClick().assertIsSelected()
        restore.emulateSavedInstanceStateRestore()
        tile.performScrollTo().assertTextContains(letter.uppercase).assertIsSelected()
        assertEquals(0, recognitions)
        assertEquals(before, store.governedLearnerDocument())
    }

    @Test fun expandedTodayPlanSurvivesRestoreAndResetsForANewUnit() = withStore { store ->
        val p = OptionPresentationFixture.pack
        val learner = mutableStateOf(store.v2LearnerView().copy(onboardingCompleted = true, currentUnitNumber = 1))
        val before = store.governedLearnerDocument()
        var continues = 0
        val restore = StateRestorationTester(compose)
        restore.setContent {
            V2TodayScreen(p, learner.value, continueTarget(p, learner.value), {}, { continues++ }, {})
        }
        compose.onNodeWithText("Show full unit plan").performScrollTo().performClick()
        compose.onNodeWithText("Hide full unit plan").assertIsDisplayed()
        restore.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Hide full unit plan").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { learner.value = learner.value.copy(currentUnitNumber = 2) }
        compose.onNodeWithText("Show full unit plan").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Hide full unit plan").assertDoesNotExist()
        assertEquals(0, continues)
        assertEquals(before, store.governedLearnerDocument())
    }

    private fun withStore(block: (LocalStore) -> Unit) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        (context.applicationContext as RussianCompanionApplication).closeStartupStoreForTests()
        LocalStore.openInMemory(context).use(block)
    }
}
