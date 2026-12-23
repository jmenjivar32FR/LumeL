package com.lumel.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingSessionTest {
    @Test
    fun durationMillisAt_neverAddsNegativeElapsedTime() {
        val session = runningSession(anchor = 20_000L, accumulated = 3_000L)

        assertEquals(3_000L, session.durationMillisAt(10_000L))
        assertFalse(session.hasValidElapsedAnchor(10_000L))
    }

    @Test
    fun pauseAndResume_preserveSavedDurationAndResetAnchor() {
        val paused = runningSession(anchor = 5_000L, accumulated = 2_000L).pause(9_000L)
        val resumed = paused.resume(40_000L)

        assertEquals(6_000L, paused.accumulatedDurationMillis)
        assertEquals(6_000L, resumed.durationMillisAt(40_000L))
        assertTrue(resumed.hasValidElapsedAnchor(40_000L))
    }

    @Test
    fun interruptedSession_canResumeWithoutInventingTheLostRunningSegment() {
        val interrupted = runningSession(anchor = 5_000L, accumulated = 2_000L).interrupt()
        val resumed = interrupted.resume(50_000L)

        assertEquals(2_000L, resumed.durationMillisAt(50_000L))
        assertEquals(ReadingSessionStatus.RUNNING, resumed.status)
    }

    private fun runningSession(anchor: Long, accumulated: Long) = ReadingSession(
        bookId = 1L,
        startPage = 0,
        startedAtEpochMillis = 1_000L,
        accumulatedDurationMillis = accumulated,
        runningSinceElapsedRealtimeMillis = anchor,
        status = ReadingSessionStatus.RUNNING
    )
}
