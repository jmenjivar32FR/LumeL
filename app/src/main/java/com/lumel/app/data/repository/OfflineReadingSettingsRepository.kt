package com.lumel.app.data.repository

import android.content.Context
import com.lumel.app.domain.repository.ReadingSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class OfflineReadingSettingsRepository(context: Context) : ReadingSettingsRepository {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE
    )
    private val _dailyGoalMinutes = MutableStateFlow(
        preferences.getInt(KEY_DAILY_GOAL_MINUTES, DEFAULT_DAILY_GOAL_MINUTES)
            .coerceIn(MIN_DAILY_GOAL_MINUTES, MAX_DAILY_GOAL_MINUTES)
    )

    override val dailyGoalMinutes: StateFlow<Int> = _dailyGoalMinutes.asStateFlow()

    override suspend fun setDailyGoalMinutes(minutes: Int) {
        require(minutes in MIN_DAILY_GOAL_MINUTES..MAX_DAILY_GOAL_MINUTES) {
            "El objetivo debe estar entre $MIN_DAILY_GOAL_MINUTES y $MAX_DAILY_GOAL_MINUTES minutos."
        }
        preferences.edit().putInt(KEY_DAILY_GOAL_MINUTES, minutes).apply()
        _dailyGoalMinutes.value = minutes
    }

    private companion object {
        const val PREFERENCES_NAME = "reading_settings"
        const val KEY_DAILY_GOAL_MINUTES = "daily_goal_minutes"
        const val DEFAULT_DAILY_GOAL_MINUTES = 30
        const val MIN_DAILY_GOAL_MINUTES = 5
        const val MAX_DAILY_GOAL_MINUTES = 600
    }
}
