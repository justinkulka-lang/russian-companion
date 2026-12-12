package dev.russiancompanion.v2.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Design refresh (12/12/2026): small line icons for the five tabs, drawn here so the app needs no icon library.
 * Each is a 24 x 24 outline; Icon() tints it with the current content colour.
 */
internal object V2Icons {
    private fun icon(build: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = build,
            ).build()

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx + r, cy)
        arcTo(r, r, 0f, true, true, cx - r, cy)
        arcTo(r, r, 0f, true, true, cx + r, cy)
        close()
    }

    /** A sun: today. */
    val Today: ImageVector by lazy {
        icon {
            circle(12f, 12f, 4f)
            moveTo(12f, 2.5f); lineTo(12f, 4.5f)
            moveTo(12f, 19.5f); lineTo(12f, 21.5f)
            moveTo(2.5f, 12f); lineTo(4.5f, 12f)
            moveTo(19.5f, 12f); lineTo(21.5f, 12f)
            moveTo(5.3f, 5.3f); lineTo(6.7f, 6.7f)
            moveTo(17.3f, 17.3f); lineTo(18.7f, 18.7f)
            moveTo(5.3f, 18.7f); lineTo(6.7f, 17.3f)
            moveTo(17.3f, 6.7f); lineTo(18.7f, 5.3f)
        }
    }

    /** An open book: the course. */
    val Course: ImageVector by lazy {
        icon {
            moveTo(3f, 5f); lineTo(9f, 5f); quadTo(12f, 5f, 12f, 8f); lineTo(12f, 20f); quadTo(12f, 18f, 9.5f, 18f); lineTo(3f, 18f); close()
            moveTo(21f, 5f); lineTo(15f, 5f); quadTo(12f, 5f, 12f, 8f); lineTo(12f, 20f); quadTo(12f, 18f, 14.5f, 18f); lineTo(21f, 18f); close()
        }
    }

    /** A pencil: practice. */
    val Practice: ImageVector by lazy {
        icon {
            moveTo(4f, 20f); lineTo(4.5f, 16f); lineTo(15.5f, 5f); quadTo(17f, 3.5f, 18.5f, 5f); lineTo(19f, 5.5f)
            quadTo(20.5f, 7f, 19f, 8.5f); lineTo(8f, 19.5f); close()
            moveTo(13.5f, 7f); lineTo(17f, 10.5f)
        }
    }

    /** A magnifier: look something up. */
    val Reference: ImageVector by lazy {
        icon {
            circle(10.5f, 10.5f, 6f)
            moveTo(15f, 15f); lineTo(20f, 20f)
        }
    }

    /** A filled play triangle for tap-to-hear. */
    val Play: ImageVector by lazy {
        ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .path(fill = SolidColor(Color.Black)) {
                moveTo(8f, 5.5f); lineTo(19f, 12f); lineTo(8f, 18.5f); close()
            }.build()
    }

    /** Rising bars: progress. */
    val Progress: ImageVector by lazy {
        icon {
            moveTo(3f, 20f); lineTo(21f, 20f)
            moveTo(6f, 16f); lineTo(6f, 12f)
            moveTo(12f, 16f); lineTo(12f, 6f)
            moveTo(18f, 16f); lineTo(18f, 9f)
        }
    }
}

internal val V2Tab.icon: ImageVector
    get() = when (this) {
        V2Tab.TODAY -> V2Icons.Today
        V2Tab.COURSE -> V2Icons.Course
        V2Tab.PRACTICE -> V2Icons.Practice
        V2Tab.REFERENCE -> V2Icons.Reference
        V2Tab.PROGRESS -> V2Icons.Progress
    }

