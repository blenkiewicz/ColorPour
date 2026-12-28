package com.colorpour.app.data

import android.content.Context
import androidx.core.content.edit

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Progress(
    val currentLevel: Int = 1,
    val extremeLevel: Int = 1,
    val hintBalance: Int = 3,
    val solvedCount: Int = 0,
    val dailyStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastDailySolvedEpochDay: Long = Long.MIN_VALUE,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val largeText: Boolean = false,
    val haptics: Boolean = true,
    val colorblindSymbols: Boolean = false,
    val tutorialDone: Boolean = false
)

fun nextDailyStreak(currentStreak: Int, lastSolvedEpochDay: Long, todayEpochDay: Long): Int = when {
    lastSolvedEpochDay == todayEpochDay -> currentStreak
    lastSolvedEpochDay == todayEpochDay - 1 -> currentStreak + 1
    else -> 1
}

class GameRepository(context: Context) {
    private val preferences = context.getSharedPreferences("colorpour_progress", Context.MODE_PRIVATE)

    fun read(): Progress {
        val solvedCount = preferences.getInt("solved_count", 0)
        return Progress(
            currentLevel = preferences.getInt("current_level", 1),
            extremeLevel = preferences.getInt("extreme_level", 1),
            hintBalance = preferences.getInt("hint_balance", 3),
            solvedCount = solvedCount,
            dailyStreak = preferences.getInt("daily_streak", 0),
            bestStreak = preferences.getInt("best_streak", 0),
            lastDailySolvedEpochDay = preferences.getLong("last_daily_solved_day", Long.MIN_VALUE),
            themeMode = runCatching {
                ThemeMode.valueOf(preferences.getString("theme_mode", ThemeMode.DARK.name)!!)
            }.getOrDefault(ThemeMode.DARK),
            largeText = preferences.getBoolean("large_text", false),
            haptics = preferences.getBoolean("haptics", true),
            colorblindSymbols = preferences.getBoolean("colorblind_symbols", false),
            tutorialDone = preferences.getBoolean("tutorial_done", solvedCount > 0)
        )
    }

    fun save(progress: Progress) {
        preferences.edit {
            putInt("current_level", progress.currentLevel)
            putInt("extreme_level", progress.extremeLevel)
            putInt("hint_balance", progress.hintBalance)
            putInt("solved_count", progress.solvedCount)
            putInt("daily_streak", progress.dailyStreak)
            putInt("best_streak", progress.bestStreak)
            putLong("last_daily_solved_day", progress.lastDailySolvedEpochDay)
            putString("theme_mode", progress.themeMode.name)
            putBoolean("large_text", progress.largeText)
            putBoolean("haptics", progress.haptics)
            putBoolean("colorblind_symbols", progress.colorblindSymbols)
            putBoolean("tutorial_done", progress.tutorialDone)
        }
    }
}
