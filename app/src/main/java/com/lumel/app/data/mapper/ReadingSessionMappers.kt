package com.lumel.app.data.mapper

import com.lumel.app.data.local.entity.ReadingSessionEntity
import com.lumel.app.domain.model.ReadingSession
import com.lumel.app.domain.model.ReadingSessionStatus

fun ReadingSession.toEntity() = ReadingSessionEntity(
    id = id,
    bookId = bookId,
    startPage = startPage,
    endPage = endPage,
    startedAtEpochMillis = startedAtEpochMillis,
    finishedAtEpochMillis = finishedAtEpochMillis,
    accumulatedDurationMillis = accumulatedDurationMillis,
    runningSinceElapsedRealtimeMillis = runningSinceElapsedRealtimeMillis,
    status = status.name
)

fun ReadingSessionEntity.toDomain() = ReadingSession(
    id = id,
    bookId = bookId,
    startPage = startPage,
    endPage = endPage,
    startedAtEpochMillis = startedAtEpochMillis,
    finishedAtEpochMillis = finishedAtEpochMillis,
    accumulatedDurationMillis = accumulatedDurationMillis,
    runningSinceElapsedRealtimeMillis = runningSinceElapsedRealtimeMillis,
    status = ReadingSessionStatus.valueOf(status)
)