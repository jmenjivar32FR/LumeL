package com.lumel.app.domain.model

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object ReadingAnalytics {
    fun completedChapterCount(session: ReadingSession, chapters: List<Chapter>): Int {
        val endPage = session.endPage ?: return 0
        if (session.status != ReadingSessionStatus.COMPLETED) return 0
        return chapters.count { it.endPage > session.startPage && it.endPage <= endPage }
    }

    fun completedDurationOn(
        sessions: List<ReadingSession>,
        date: LocalDate,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long = sessions.asSequence()
        .filter { it.status == ReadingSessionStatus.COMPLETED }
        .filter { session ->
            val finishedAt = session.finishedAtEpochMillis ?: return@filter false
            Instant.ofEpochMilli(finishedAt).atZone(zoneId).toLocalDate() == date
        }
        .sumOf { it.accumulatedDurationMillis }

    fun pagesPerMinute(sessions: List<ReadingSession>): Double {
        val completed = sessions.filter { it.status == ReadingSessionStatus.COMPLETED }
        val durationMillis = completed.sumOf { it.accumulatedDurationMillis }
        if (durationMillis <= 0L) return 0.0
        return completed.sumOf { it.pagesRead.coerceAtLeast(0) } /
                (durationMillis.toDouble() / 60_000.0)
    }

    fun estimatedMinutesRemaining(book: Book, sessions: List<ReadingSession>): Long? {
        if (book.remainingPages <= 0) return 0L
        val bookRate = pagesPerMinute(sessions.filter { it.bookId == book.id })
        if (!bookRate.isFinite() || bookRate <= 0.0) return null
        return kotlin.math.ceil(book.remainingPages / bookRate).toLong().coerceAtLeast(1L)
    }
}
