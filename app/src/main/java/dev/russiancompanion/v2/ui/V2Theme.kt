package dev.russiancompanion.v2.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import dev.russiancompanion.R
import dev.russiancompanion.domain.appearance.AppearancePreference

internal val RussianReadingFont = FontFamily(
    Font(R.font.pt_serif_regular),
    Font(R.font.pt_serif_bold, FontWeight.Bold),
)

internal val RussianExampleSize = 28.sp

// Design refresh (12/12/2026): a deep-blue primary, a warm terracotta accent and a green for right answers, on
// neutral paper backgrounds. Every text/background pair below meets WCAG AA (4.5:1) in both modes.
internal val CompanionDarkColors = darkColorScheme(
    primary = Color(0xFFAFC6FF),
    onPrimary = Color(0xFF0E2D5E),
    primaryContainer = Color(0xFF2A4677),
    onPrimaryContainer = Color(0xFFDCE6FF),
    secondary = Color(0xFFFFB59E),
    onSecondary = Color(0xFF5A1B06),
    secondaryContainer = Color(0xFF6E3220),
    onSecondaryContainer = Color(0xFFFFDBD0),
    tertiary = Color(0xFF9DD4A6),
    onTertiary = Color(0xFF00391A),
    tertiaryContainer = Color(0xFF1F5130),
    onTertiaryContainer = Color(0xFFB9F0C1),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE3E2E8),
    surface = Color(0xFF181A20),
    onSurface = Color(0xFFE3E2E8),
    surfaceVariant = Color(0xFF262A33),
    onSurfaceVariant = Color(0xFFC6C8D2),
    surfaceContainer = Color(0xFF1E2027),
    surfaceContainerHigh = Color(0xFF282A31),
    outline = Color(0xFF8E909A),
    outlineVariant = Color(0xFF44474F),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

internal val CompanionLightColors = lightColorScheme(
    primary = Color(0xFF2F5597),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDAE4FF),
    onPrimaryContainer = Color(0xFF001A43),
    secondary = Color(0xFF9A4A31),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBD0),
    onSecondaryContainer = Color(0xFF3A0B00),
    tertiary = Color(0xFF2E6B40),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB9F0C1),
    onTertiaryContainer = Color(0xFF00210C),
    background = Color(0xFFF7F6F2),
    onBackground = Color(0xFF1A1B20),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1B20),
    surfaceVariant = Color(0xFFECEDF3),
    onSurfaceVariant = Color(0xFF43474F),
    surfaceContainer = Color(0xFFF1F1F5),
    surfaceContainerHigh = Color(0xFFE8E9EF),
    outline = Color(0xFF6F7380),
    outlineVariant = Color(0xFFC4C6D0),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val BaseTypography = androidx.compose.material3.Typography()

/** Slightly larger, firmer headings and roomier body text than the Material defaults. */
internal val CompanionTypography = BaseTypography.copy(
    headlineMedium = BaseTypography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = BaseTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = BaseTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = BaseTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = BaseTypography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = BaseTypography.bodyLarge.copy(lineHeight = 26.sp),
    bodyMedium = BaseTypography.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
    labelLarge = BaseTypography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

internal val CompanionShapes = androidx.compose.material3.Shapes(
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
    small = androidx.compose.foundation.shape.RoundedCornerShape(10.dp),
    medium = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
    large = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
)

@Composable
internal fun CompanionTheme(
    appearance: AppearancePreference,
    content: @Composable () -> Unit,
) {
    val followSystemDark = isSystemInDarkTheme()
    val useDark = appearance == AppearancePreference.DARK ||
        (appearance == AppearancePreference.FOLLOW_SYSTEM && followSystemDark)
    val colors = if (useDark) CompanionDarkColors else CompanionLightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.background.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDark
            controller.isAppearanceLightNavigationBars = !useDark
        }
    }
    MaterialTheme(colorScheme = colors, typography = CompanionTypography, shapes = CompanionShapes) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content,
        )
    }
}
