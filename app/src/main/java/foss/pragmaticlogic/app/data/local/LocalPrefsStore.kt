package foss.pragmaticlogic.app.data.local

import android.content.Context
import foss.pragmaticlogic.app.core.model.MemoryProgress

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class LocalPrefsStore(context: Context) {
    private val prefs = context.getSharedPreferences("pragmatic_logic_prefs", Context.MODE_PRIVATE)

    fun loadThemeMode(): ThemeMode =
        runCatching { ThemeMode.valueOf(prefs.getString("theme_mode", ThemeMode.SYSTEM.name)!!) }
            .getOrDefault(ThemeMode.SYSTEM)

    fun saveThemeMode(mode: ThemeMode) {
        prefs.edit().putString("theme_mode", mode.name).apply()
    }

    fun loadFontPreset(): String = prefs.getString("font_preset", "system") ?: "system"

    fun saveFontPreset(preset: String) {
        prefs.edit().putString("font_preset", preset).apply()
    }

    fun loadProgress(stationNumber: Int): MemoryProgress = MemoryProgress(
        stationNumber = stationNumber,
        attempts = prefs.getInt("st_${stationNumber}_att", 0),
        correct = prefs.getInt("st_${stationNumber}_cor", 0),
        stampUnlocked = prefs.getBoolean("st_${stationNumber}_stamp", false),
        lastReviewedEpochDay = prefs.getLong("st_${stationNumber}_day", 0L)
    )

    fun saveProgress(progress: MemoryProgress) {
        prefs.edit()
            .putInt("st_${progress.stationNumber}_att", progress.attempts)
            .putInt("st_${progress.stationNumber}_cor", progress.correct)
            .putBoolean("st_${progress.stationNumber}_stamp", progress.stampUnlocked)
            .putLong("st_${progress.stationNumber}_day", progress.lastReviewedEpochDay)
            .apply()
    }
}
