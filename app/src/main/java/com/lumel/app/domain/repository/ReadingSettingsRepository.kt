package com.lumel.app.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface ReadingSettingsRepository {
    val dailyGoalMinutes: StateFlow<Int>

    suspend fun setDailyGoalMinutes(minutes: Int)
}
