package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.ThemePreference

private val LightColorScheme = lightColorScheme(
    primary = MonoInkBlack,
    onPrimary = Color.White,
    primaryContainer = MonoPaperVariant,
    onPrimaryContainer = MonoInkBlack,
    secondary = MonoInkDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2E2E7),
    onSecondaryContainer = MonoInkBlack,
    tertiary = MonoInkMuted,
    onTertiary = Color.White,
    tertiaryContainer = MonoPaperVariant,
    onTertiaryContainer = MonoInkDark,
    background = MonoPaperBg,
    onBackground = MonoInkBlack,
    surface = MonoPaperSurface,
    onSurface = MonoInkBlack,
    surfaceVariant = MonoPaperVariant,
    onSurfaceVariant = MonoInkMuted,
    outline = MonoOutlineLight,
    error = MonoInkBlack,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = MonoPureWhite,
    onPrimary = MonoInkBlack,
    primaryContainer = MonoGraphite,
    onPrimaryContainer = MonoPureWhite,
    secondary = MonoSilver,
    onSecondary = MonoInkBlack,
    secondaryContainer = MonoSlate,
    onSecondaryContainer = MonoPureWhite,
    tertiary = MonoAsh,
    onTertiary = MonoInkBlack,
    tertiaryContainer = MonoCharcoal,
    onTertiaryContainer = MonoSilver,
    background = MonoPureBlack,
    onBackground = MonoPureWhite,
    surface = MonoObsidian,
    onSurface = MonoPureWhite,
    surfaceVariant = MonoCharcoal,
    onSurfaceVariant = MonoAsh,
    outline = MonoOutlineDark,
    error = MonoPureWhite,
    onError = MonoInkBlack
)

val DeshChiniShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun DeshChiniTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = DeshChiniShapes,
        content = content
    )
}
