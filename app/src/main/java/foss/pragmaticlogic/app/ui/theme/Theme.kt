package foss.pragmaticlogic.app.ui.theme

import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import foss.pragmaticlogic.app.data.font.FontStorageManager
import foss.pragmaticlogic.app.ui.state.AccentPalette
import foss.pragmaticlogic.app.ui.state.AppearanceState
import foss.pragmaticlogic.app.ui.state.FontSelection

enum class ThemeMode {
    LIGHT,
    DARK,
    FOLLOW_SYSTEM
}

private fun buildCustomScheme(primary: Color, darkTheme: Boolean): ColorScheme {
    val onPrimary = if (primary.luminance() > 0.52f) Color(0xFF141414) else Color.White
    val secondary = lerp(primary, if (darkTheme) Color.White else Color.Black, 0.22f)
    val containerLight = lerp(primary, Color.White, 0.78f)
    val containerDark = lerp(primary, Color.Black, 0.58f)
    return if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = containerDark,
            onPrimaryContainer = containerLight,
            secondary = secondary,
            onSecondary = onPrimary,
            onSurface = Color.White,
            onBackground = Color.White,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = containerLight,
            onPrimaryContainer = containerDark,
            secondary = secondary,
            onSecondary = onPrimary,
        )
    }
}

private fun paletteColorScheme(palette: AccentPalette, darkTheme: Boolean): ColorScheme {
    val seed = when (palette) {
        AccentPalette.TERRACOTTA -> Color(0xFF9E3A1E)
        AccentPalette.COBALT -> Color(0xFF1D4ED8)
        AccentPalette.FOREST -> Color(0xFF1F6F4A)
        AccentPalette.SLATE -> Color(0xFF334155)
        AccentPalette.PLUM -> Color(0xFF7E22CE)
        AccentPalette.MONO -> Color(0xFF262626)
    }
    return buildCustomScheme(seed, darkTheme)
}

@Composable
fun PragmaticLogicTheme(
    appearance: AppearanceState,
    fontStorage: FontStorageManager,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = when (appearance.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.FOLLOW_SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = when {
        appearance.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (darkTheme) base.copy(onSurface = Color.White, onBackground = Color.White) else base
        }
        appearance.customAccentArgb != null -> {
            buildCustomScheme(Color(appearance.customAccentArgb), darkTheme)
        }
        else -> paletteColorScheme(appearance.accentPalette, darkTheme)
    }

    val fontFamily = remember(
        appearance.fontPreset,
        appearance.customFontFileName,
        fontStorage
    ) {
        resolveFontFamily(appearance, fontStorage)
    }

    val typography = remember(fontFamily) {
        Typography().withFontFamily(fontFamily)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}

private fun resolveFontFamily(
    appearance: AppearanceState,
    fontStorage: FontStorageManager
): FontFamily {
    return when (appearance.fontPreset) {
        FontSelection.DEFAULT -> FontFamily.Default
        FontSelection.SANS_SERIF -> FontFamily.SansSerif
        FontSelection.SERIF -> FontFamily.Serif
        FontSelection.MONOSPACE -> FontFamily.Monospace
        FontSelection.CUSTOM -> {
            val file = fontStorage.fileFor(appearance.customFontFileName) ?: return FontFamily.Default
            val typeface = runCatching { Typeface.createFromFile(file) }.getOrNull() ?: return FontFamily.Default
            FontFamily(typeface)
        }
    }
}

private fun Typography.withFontFamily(family: FontFamily): Typography = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)
