package com.lumel.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ReadingAnalyticsTest {
    @Test
    fun completedChapterCount_excludesChaptersFinishedBeforeSession() {
        val session = completedSession(startPage = 10, endPage = 25)
        val chapters = listOf(
            Chapter(title = "Uno", startPage = 1, endPage = 10, position = 1),
            Chapter(title = "Dos", startPage = 11, endPage = 20, position = 2),
            Chapter(title = "Tres", startPage = 21, endPage = 30, position = 3)
        )

        assertEquals(1, ReadingAnalytics.completedChapterCount(session, chapters))
    }

    @Test
    fun pagesPerMinute_returnsZeroWhenDurationIsZero() {
        assertEquals(0.0, ReadingAnalytics.pagesPerMinute(listOf(completedSession(0, 10, 0L))), 0.0)
    }

    @Test
    fun estimatedMinutesRemaining_requiresReadingRateForBook() {
        val book = Book(
            title = "Lectura",
            currentPage = 10,
            chapters = listOf(Chapter(title = "Capítulo", startPage = 1, endPage = 100, position = 1)),
            createdAtEpochMillis = 1L
        )

        assertNull(ReadingAnalytics.estimatedMinutesRemaining(book, emptyList()))
    }

    @Test
    fun completedDurationOn_usesProvidedLocalZone() {
        val date = LocalDate.of(2026, 3, 1)
        val session = completedSession(
            startPage = 0,
            endPage = 10,
            durationMillis = 1_000L,
            finishedAt = date.atTime(0, 30).atZone(ZoneId.of("Europe/Madrid")).toInstant().toEpochMilli()
        )

        assertEquals(1_000L, ReadingAnalytics.completedDurationOn(listOf(session), date, ZoneId.of("Europe/Madrid")))
        assertEquals(1_000L, ReadingAnalytics.completedDurationOn(listOf(session), date.minusDays(1), ZoneId.of("UTC")))
    }

    private fun completedSession(
        startPage: Int,
        endPage: Int,
        durationMillis: Long = 60_000L,
        finishedAt: Long = 1L
    ) = ReadingSession(
        bookId = 1L,
        startPage = startPage,
        endPage = endPage,
        startedAtEpochMillis = 1L,
        finishedAtEpochMillis = finishedAt,
        accumulatedDurationMillis = durationMillis,
        status = ReadingSessionStatus.COMPLETED
    )
}
