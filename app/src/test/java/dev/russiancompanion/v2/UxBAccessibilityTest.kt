package dev.russiancompanion.v2

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import dev.russiancompanion.v2.curriculum.V2ContinueTarget
import dev.russiancompanion.v2.curriculum.V2LearnerView
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.curriculum.V2Session
import dev.russiancompanion.v2.curriculum.V2StartingPoint
import dev.russiancompanion.v2.curriculum.V2Step
import dev.russiancompanion.v2.curriculum.governedSelectionKey
import dev.russiancompanion.v2.curriculum.isDictation
import dev.russiancompanion.v2.ui.V2SessionScreen
import dev.russiancompanion.v2.ui.V2PracticeScreen
import dev.russiancompanion.v2.ui.V2TodayScreen
import dev.russiancompanion.v2.ui.V2SettingsScreen
import dev.russiancompanion.domain.appearance.AppearancePreference
import dev.russiancompanion.v2.ui.V2FastAudioScreen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], qualifiers = "w360dp-h800dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UxBAccessibilityTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val pack by lazy {
        val context = ApplicationProvider.getApplicationContext<Context>()
        V2PackLoader.parse(requireNotNull(V2PackLoader.readAsset(context)))
    }
    private val learner = V2LearnerView(
        onboardingCompleted = true, currentUnitNumber = 2, startingPoint = V2StartingPoint.CAN_READ_CYRILLIC,
        hasPenguin = false, hasAnki = false, hasBinder = false, hasTutor = false, dailyMinutes = 20,
        transliterationEnabled = false, currentSessionId = null, currentStepIndex = 0, completedStepIds = emptySet(),
        correctItemIds = emptySet(), bookAttestedUnits = emptySet(), completedUnitNumbers = emptySet(),
    )
    private val cyrillic = Regex("\\p{IsCyrillic}")

    @Test fun compactPracticeHasOneRecommendedAction() = assertPracticeRecommendation("v2-bottom-nav")

    @Test
    @Config(qualifiers = "w900dp-h800dp-mdpi")
    fun expandedPracticeHasOneRecommendedAction() = assertPracticeRecommendation("v2-navigation-rail")

    private fun assertPracticeRecommendation(navigationTag: String) {
        compose.setContent { V2PracticeScreen(pack, learner, {}, {}, {}, {}) }
        compose.waitUntil(10_000) {
            compose.onAllNodesWithTag("v2-practice-recommended").fetchSemanticsNodes().size == 1
        }
        compose.onAllNodesWithTag("v2-practice-recommended").assertCountEquals(1)
        compose.onNodeWithTag("v2-practice-recommended").assertIsDisplayed()
        compose.onNodeWithTag(navigationTag).assertIsDisplayed()
    }

    @Test fun todayAndNavigationLabelsWrapAt200Percent() {
        val target = V2ContinueTarget("Continue the lesson", "Resume your current work", null, 0, 2)
        showLarge {
            V2TodayScreen(pack, learner, target, onTab = {}, onContinue = {}, onSavedWork = {})
        }
        compose.onNodeWithTag("v2-continue").assertIsDisplayed()
        compose.onNodeWithText("Reference").assertIsDisplayed()
        assertTextFits()
    }

    @Test fun currentUnitPickerCanMoveInBothDirectionsAt200Percent() {
        var applied = 1
        showLarge {
            V2SettingsScreen(
                AppearancePreference.FOLLOW_SYSTEM, false, false, {}, {}, {}, {},
                pack = pack, currentUnit = 1, onSetCurrentUnit = { applied = it },
            )
        }
        val later = compose.onNodeWithTag("v2-current-unit-later")
        val earlier = compose.onNodeWithTag("v2-current-unit-earlier")
        later.performScrollTo().assertIsDisplayed().performClick()
        earlier.performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("v2-current-unit-set").assertDoesNotExist()
        later.performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("v2-current-unit-set").performScrollTo().assertIsDisplayed().performClick()
        assertEquals(2, applied)
        assertTextFits()
    }

    @Test fun fastTrackNamesAndControlsWrapAt200Percent() {
        showLarge { V2FastAudioScreen(1, {}) }
        compose.onNodeWithTag("v2-fast-audio-help").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Play Track 1").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Play Supplement 2").performScrollTo().assertIsDisplayed()
        assertTextFits()
    }

    @Test fun lessonExamplesWrapAndExposeRussianLocaleSpans() {
        val examples = pack.examples.associateBy { it.id }
        val (session, step) = sessionStep { current ->
            current.kind == "TEACH" && current.exampleIds.any { cyrillic.containsMatchIn(examples.getValue(it).display) }
        }
        val example = examples.getValue(step.exampleIds.first { cyrillic.containsMatchIn(examples.getValue(it).display) })
        showLarge { Lesson(session, step) }

        val exampleNode = compose.onNodeWithTag("v2-example-${example.id}")
        exampleNode.performScrollTo().assertIsDisplayed()
        val spoken = exampleNode.fetchSemanticsNode().config[SemanticsProperties.Text].single()
        assertEquals(example.display, spoken.text)
        spoken.text.forEachIndexed { index, character ->
            if (cyrillic.matches(character.toString())) {
                assertTrue(spoken.spanStyles.any { index in it.start until it.end && it.item.localeList == LocaleList("ru") })
            }
        }
        assertTextFits(requireRussian = true)
    }

    @Test fun dictationPromptAndFeedbackWrapAt200Percent() {
        val items = pack.items.associateBy { it.id }
        val (session, step) = sessionStep { current ->
            current.kind == "CHECK" && current.itemIds.any { items.getValue(it).isDictation() }
        }
        val item = step.itemIds.map(items::getValue).first { it.isDictation() }
        val selections = mutableStateOf(emptyMap<String, String>())
        showLarge { Lesson(session, step, selections.value) }
        compose.onNodeWithTag("v2-item-prompt-${item.id}").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(item.answer).assertDoesNotExist()
        assertTextFits()

        compose.runOnIdle { selections.value = mapOf(governedSelectionKey(step.id, item.id) to "test input") }
        compose.onNodeWithTag("v2-item-feedback-${item.id}").performScrollTo().assertIsDisplayed()
        assertTextFits()
    }

    private fun sessionStep(matches: (V2Step) -> Boolean): Pair<V2Session, V2Step> =
        pack.units.asSequence().flatMap { it.sessions.asSequence() }
            .flatMap { session -> session.steps.asSequence().map { session to it } }.first { matches(it.second) }

    private fun showLarge(content: @Composable () -> Unit) {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f), content = content)
        }
    }

    @Composable
    private fun Lesson(session: V2Session, step: V2Step, selections: Map<String, String> = emptyMap()) {
        V2SessionScreen(
            pack, learner, session.id, session.steps.indexOf(step), false, selections,
            emptySet(), emptySet(), emptyMap(), {}, { _, _ -> }, { _, _, _ -> false },
            { _, _ -> }, { _, _ -> }, { _, _ -> }, { _, _ -> }, {}, {}, {}, { _, _ -> }, {},
        )
    }

    private fun assertTextFits(requireRussian: Boolean = false) {
        val nodes = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        val layouts = mutableListOf<TextLayoutResult>()
        compose.runOnIdle {
            nodes.forEach { node -> node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts) }
        }
        assertTrue(layouts.isNotEmpty())
        if (requireRussian) assertTrue(layouts.any { cyrillic.containsMatchIn(it.layoutInput.text.text) })
        layouts.forEach { result ->
            // Plain Text may report the full available paragraph width through semantics even
            // when its measured width fits every glyph. Check actual line bounds as well.
            val clippedLine = (0 until result.lineCount).any { line ->
                result.isLineEllipsized(line) ||
                    result.getLineRight(line) - result.getLineLeft(line) > result.size.width + 1f
            }
            assertFalse(
                "Text overflow: ${result.layoutInput.text.text}; size=${result.size}; " +
                    "constraints=${result.layoutInput.constraints}; " +
                    "width=${result.didOverflowWidth}; height=${result.didOverflowHeight}",
                result.didOverflowHeight || clippedLine,
            )
        }
    }
}
