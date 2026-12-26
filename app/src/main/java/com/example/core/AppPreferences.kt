package com.example.core

import android.content.Context
import androidx.core.content.edit

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark");

    companion object {
        fun fromRaw(raw: String?): ThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

object AppPreferences {
    private const val PREFS_NAME = "globalpath_prefs"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_HIGH_SCORE_PREFIX = "quest_high_score_"

    fun getThemeMode(context: Context): ThemeMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ThemeMode.fromRaw(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name))
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_THEME_MODE, mode.name) }
    }

    fun getHighScore(context: Context, userId: String): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong("$KEY_HIGH_SCORE_PREFIX$userId", 0L)
    }

    fun updateHighScore(context: Context, userId: String, score: Long): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getLong("$KEY_HIGH_SCORE_PREFIX$userId", 0L)
        return if (score > current) {
            prefs.edit { putLong("$KEY_HIGH_SCORE_PREFIX$userId", score) }
            score
        } else {
            current
        }
    }
}
