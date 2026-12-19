package com.example.riderbks.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class BksColors(
    val background: Color,
    val surface: Color,
    val card: Color,
    val cardElevated: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val isDark: Boolean
)

private val DarkBksColors = BksColors(
    background = BksBgDark,
    surface = BksSurfaceDark,
    card = BksCardDark,
    cardElevated = BksCardElevatedDark,
    border = BksBorderDark,
    textPrimary = BksTextPrimaryDark,
    textSecondary = BksTextSecondaryDark,
    textMuted = BksTextMutedDark,
    isDark = true
)

private val LightBksColors = BksColors(
    background = BksBgLight,
    surface = BksSurfaceLight,
    card = BksCardLight,
    cardElevated = BksCardElevatedLight,
    border = BksBorderLight,
    textPrimary = BksTextPrimaryLight,
    textSecondary = BksTextSecondaryLight,
    textMuted = BksTextMutedLight,
    isDark = false
)

val LocalBksColors = staticCompositionLocalOf { DarkBksColors }

private val DarkMaterialScheme = darkColorScheme(
    primary = BksYellow,
    onPrimary = Color(0xFF0A0C0F),
    secondary = BksGreen,
    onSecondary = Color.White,
    error = BksRed,
    onError = Color.White,
    background = BksBgDark,
    onBackground = BksTextPrimaryDark,
    surface = BksSurfaceDark,
    onSurface = BksTextPrimaryDark,
    surfaceVariant = BksCardDark,
    onSurfaceVariant = BksTextSecondaryDark,
    outline = BksBorderDark
)

private val LightMaterialScheme = lightColorScheme(
    primary = BksYellow,
    onPrimary = Color(0xFF0A0C0F),
    secondary = BksGreen,
    onSecondary = Color.White,
    error = BksRed,
    onError = Color.White,
    background = BksBgLight,
    onBackground = BksTextPrimaryLight,
    surface = BksSurfaceLight,
    onSurface = BksTextPrimaryLight,
    surfaceVariant = BksCardElevatedLight,
    onSurfaceVariant = BksTextSecondaryLight,
    outline = BksBorderLight
)

object BksTheme {
    val colors: BksColors
        @Composable get() = LocalBksColors.current
}

@Composable
fun RIDERBKSTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val bksColors = if (darkTheme) DarkBksColors else LightBksColors
    val colorScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalBksColors provides bksColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
