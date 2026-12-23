package com.lumel.app.domain.repository

import com.lumel.app.domain.model.ReadingSession
import kotlinx.coroutines.flow.Flow

interface ReadingSessionRepository {

    fun observeCurrentSession(): Flow<ReadingSession?>

    fun observeCompletedSessions(): Flow<List<ReadingSession>>

    suspend fun startSession(
        bookId: Long,
        startedAtEpochMillis: Long,
        elapsedRealtimeMillis: Long
    ): Long

    suspend fun pauseSession(
        sessionId: Long,
        elapsedRealtimeMillis: Long
    )

    suspend fun resumeSession(
        sessionId: Long,
        elapsedRealtimeMillis: Long
    )

    suspend fun completeSession(
        sessionId: Long,
        endPage: Int,
        finishedAtEpochMillis: Long,
        elapsedRealtimeMillis: Long
    )
}
