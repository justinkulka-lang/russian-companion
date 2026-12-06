package dev.russiancompanion.v2

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.dropbox.differ.SimpleImageComparator
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.RoborazziTaskType
import com.github.takahirom.roborazzi.captureRoboImage
import dev.russiancompanion.v2.curriculum.V2PackLoader
import dev.russiancompanion.v2.ui.RussianExampleSize
import dev.russiancompanion.v2.ui.V2LearnerText
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [33], qualifiers = "w1000dp-h760dp-mdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@OptIn(ExperimentalRoborazziApi::class)
class UxBStressRenderingTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun ptSerifAt100Percent() = capture("pt-serif-100", 1f, usePtSerif = true)
    @Test fun ptSerifAt200Percent() = capture("pt-serif-200", 2f, usePtSerif = true)
    @Test fun defaultAt100Percent() = capture("default-100", 1f, usePtSerif = false)
    @Test fun defaultAt200Percent() = capture("default-200", 2f, usePtSerif = false)

    private data class Sample(val itemId: String, val word: String)

    private fun samples(): List<Sample> {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pack = V2PackLoader.parse(requireNotNull(V2PackLoader.readAsset(context)))
        val word = Regex("\\p{IsCyrillic}[\\p{IsCyrillic}\\p{M}]+")
        val candidates = pack.items.asSequence().flatMap { item ->
            sequenceOf(item.answer, *item.options.toTypedArray()).flatMap { text ->
                word.findAll(text).filter { it.value.length <= 11 }.map { Sample(item.id, it.value) }
            }
        }.distinctBy { it.word }.toList()
        val stress = candidates.filter { sample -> sample.word.any { it.code == 0x0301 } }.take(12)
        val diaeresis = candidates.filter { sample ->
            sample !in stress && sample.word.any { it.lowercaseChar().code == 0x0451 }
        }.take(3)
        check(stress.size == 12 && diaeresis.size == 3)
        return stress + diaeresis
    }

    private fun capture(name: String, scale: Float, usePtSerif: Boolean) {
        val samples = samples()
        val directory = File("src/test/snapshots/ux-b-stress-render").absoluteFile
        val record = System.getenv("UX_B_RECORD_STRESS_GOLDENS") == "true"
        if (record) {
            directory.mkdirs()
            File(directory, "index.md").writeText(buildString {
                appendLine("# UX-B stress rendering")
                appendLine()
                appendLine("Each image shows these pack item samples in the same order, left to right and top to bottom.")
                appendLine()
                appendLine("| Position | Item ID | Sample |")
                appendLine("| --- | --- | --- |")
                samples.forEachIndexed { index, sample ->
                    val kind = if (index < 12) "Combining acute (U+0301)" else "Letter with diaeresis (U+0451)"
                    appendLine("| ${index + 1} | `${sample.itemId}` | $kind |")
                }
            })
        } else {
            check(File(directory, "$name.png").isFile)
        }
        val task = if (record) RoborazziTaskType.Record else RoborazziTaskType.Verify
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, scale)) {
                MaterialTheme {
                    Surface(Modifier.fillMaxSize()) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            samples.chunked(3).forEach { row ->
                                Row(Modifier.fillMaxWidth()) {
                                    row.forEach { sample ->
                                        val cell = Modifier.weight(1f)
                                        if (usePtSerif) {
                                            V2LearnerText(sample.word, cell, russianExample = true)
                                        } else {
                                            Text(sample.word, cell, fontSize = RussianExampleSize)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        val defaultComparison = RoborazziOptions.CompareOptions()
        val comparison = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) {
            // Windows antialiasing differs by at most 0.0272 in per-pixel RGBA distance.
            // Keep the same pixel positions and require every pixel to match within this color tolerance.
            defaultComparison.copy(imageComparator = SimpleImageComparator(maxDistance = 0.028f))
        } else {
            defaultComparison
        }
        compose.onRoot().captureRoboImage(
            File(directory, "$name.png"),
            RoborazziOptions(taskType = task, compareOptions = comparison),
        )
    }
}
