package foss.pragmaticlogic.app.data.prefs

import android.content.Context
import foss.pragmaticlogic.app.ui.state.AccentPalette
import foss.pragmaticlogic.app.ui.state.AppearanceState
import foss.pragmaticlogic.app.ui.state.FontSelection
import foss.pragmaticlogic.app.ui.theme.ThemeMode

class AppearancePreferences(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppearanceState {
        val themeMode = parseEnum(
            raw = prefs.getString(KEY_THEME_MODE, null),
            fallback = ThemeMode.FOLLOW_SYSTEM
        )
        val accentPalette = parseEnum(
            raw = prefs.getString(KEY_ACCENT_PALETTE, null),
            fallback = AccentPalette.TERRACOTTA
        )
        val customAccentArgb = if (prefs.contains(KEY_CUSTOM_ACCENT_ARGB)) {
            prefs.getInt(KEY_CUSTOM_ACCENT_ARGB, 0)
        } else {
            null
        }
        val useDynamicColor = prefs.getBoolean(KEY_USE_DYNAMIC_COLOR, false)
        val fontPreset = parseEnum(
            raw = prefs.getString(KEY_FONT_PRESET, null),
            fallback = FontSelection.DEFAULT
        )
        val customFontLabel = prefs.getString(KEY_CUSTOM_FONT_LABEL, null)
        val customFontFileName = prefs.getString(KEY_CUSTOM_FONT_FILE_NAME, null)

        return AppearanceState(
            themeMode = themeMode,
            accentPalette = accentPalette,
            customAccentArgb = customAccentArgb,
            useDynamicColor = useDynamicColor,
            fontPreset = fontPreset,
            customFontLabel = customFontLabel,
            customFontFileName = customFontFileName,
            fontError = null
        )
    }

    fun save(state: AppearanceState) {
        val editor = prefs.edit()
            .putString(KEY_THEME_MODE, state.themeMode.name)
            .putString(KEY_ACCENT_PALETTE, state.accentPalette.name)
            .putBoolean(KEY_USE_DYNAMIC_COLOR, state.useDynamicColor)
            .putString(KEY_FONT_PRESET, state.fontPreset.name)
            .putString(KEY_CUSTOM_FONT_LABEL, state.customFontLabel)
            .putString(KEY_CUSTOM_FONT_FILE_NAME, state.customFontFileName)
        if (state.customAccentArgb != null) {
            editor.putInt(KEY_CUSTOM_ACCENT_ARGB, state.customAccentArgb)
        } else {
            editor.remove(KEY_CUSTOM_ACCENT_ARGB)
        }
        editor.apply()
    }

    fun clearCustomFont() {
        prefs.edit()
            .remove(KEY_CUSTOM_FONT_LABEL)
            .remove(KEY_CUSTOM_FONT_FILE_NAME)
            .apply()
    }

    private inline fun <reified T : Enum<T>> parseEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    companion object {
        private const val PREFS_NAME = "pragmatic_logic_appearance"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_ACCENT_PALETTE = "accent_palette"
        private const val KEY_CUSTOM_ACCENT_ARGB = "custom_accent_argb"
        private const val KEY_USE_DYNAMIC_COLOR = "use_dynamic_color"
        private const val KEY_FONT_PRESET = "font_preset"
        private const val KEY_CUSTOM_FONT_LABEL = "custom_font_label"
        private const val KEY_CUSTOM_FONT_FILE_NAME = "custom_font_file_name"
    }
}
