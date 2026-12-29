package foss.pragmaticlogic.app.ui.state

import foss.pragmaticlogic.app.ui.theme.ThemeMode

enum class AccentPalette(val displayName: String) {
    TERRACOTTA("Terracotta"),
    COBALT("Cobalt"),
    FOREST("Forest"),
    SLATE("Slate"),
    PLUM("Plum"),
    MONO("Monochrome"),
}

data class AppearanceState(
    val themeMode: ThemeMode = ThemeMode.FOLLOW_SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.TERRACOTTA,
    val customAccentArgb: Int? = null,
    val useDynamicColor: Boolean = false,
    val fontPreset: FontSelection = FontSelection.DEFAULT,
    val customFontLabel: String? = null,
    val customFontFileName: String? = null,
    val fontError: String? = null,
)
