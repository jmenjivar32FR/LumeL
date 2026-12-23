package com.lumel.app.domain.model


data class ReadingSession(
    val id: Long = 0L,
    val bookId: Long,
    val startPage: Int,
    val endPage: Int? = null,
    val startedAtEpochMillis: Long,
    val finishedAtEpochMillis: Long? = null,
    val accumulatedDurationMillis: Long = 0L,
    val runningSinceElapsedRealtimeMillis: Long? = null,
    val status: ReadingSessionStatus
) {

    init {
        require(startedAtEpochMillis >= 0L) {
            "Session start timestamp cannot be negative"
        }

        require(startPage >= 0) {
            "Start page cannot be negative"
        }

        require(endPage == null || endPage >= startPage) {
            "End page cannot be before start page"
        }

        require(accumulatedDurationMillis >= 0L) {
            "Duration cannot be negative"
        }

        when (status) {
            ReadingSessionStatus.RUNNING -> {
                require(endPage == null)
                require(finishedAtEpochMillis == null)
                require(runningSinceElapsedRealtimeMillis != null)
                require(requireNotNull(runningSinceElapsedRealtimeMillis) >= 0L)
            }

            ReadingSessionStatus.PAUSED,
            ReadingSessionStatus.INTERRUPTED -> {
                require(endPage == null)
                require(finishedAtEpochMillis == null)
                require(runningSinceElapsedRealtimeMillis == null)
            }

            ReadingSessionStatus.COMPLETED -> {
                require(endPage != null)
                require(finishedAtEpochMillis != null)
                require(runningSinceElapsedRealtimeMillis == null)
            }
        }
    }

    val pagesRead: Int
        get() = endPage?.minus(startPage) ?: 0

    fun durationMillisAt(elapsedRealtimeNowMillis: Long): Long {
        if (status != ReadingSessionStatus.RUNNING) {
            return accumulatedDurationMillis
        }

        val resumedAt = requireNotNull(
            runningSinceElapsedRealtimeMillis
        )

        val elapsed = elapsedRealtimeNowMillis - resumedAt

        return accumulatedDurationMillis +
                elapsed.coerceAtLeast(0L)
    }

    fun pause(elapsedRealtimeNowMillis: Long): ReadingSession {
        require(status == ReadingSessionStatus.RUNNING) {
            "Only running sessions can be paused"
        }

        val resumedAt = requireNotNull(
            runningSinceElapsedRealtimeMillis
        )

        require(elapsedRealtimeNowMillis >= resumedAt) {
            "Invalid elapsed realtime"
        }

        return copy(
            accumulatedDurationMillis =
                durationMillisAt(elapsedRealtimeNowMillis),
            runningSinceElapsedRealtimeMillis = null,
            status = ReadingSessionStatus.PAUSED
        )
    }

    fun resume(elapsedRealtimeNowMillis: Long): ReadingSession {
        require(
            status == ReadingSessionStatus.PAUSED ||
                    status == ReadingSessionStatus.INTERRUPTED
        ) {
            "Only paused or interrupted sessions can resume"
        }

        require(elapsedRealtimeNowMillis >= 0L) {
            "Invalid elapsed realtime"
        }

        return copy(
            runningSinceElapsedRealtimeMillis =
                elapsedRealtimeNowMillis,
            status = ReadingSessionStatus.RUNNING
        )
    }

    fun complete(
        endPage: Int,
        finishedAtEpochMillis: Long,
        elapsedRealtimeNowMillis: Long
    ): ReadingSession {

        require(
            status == ReadingSessionStatus.RUNNING ||
                    status == ReadingSessionStatus.PAUSED
        ) {
            "Session cannot be completed in its current state"
        }

        require(endPage >= startPage) {
            "End page cannot be before start page"
        }

        require(finishedAtEpochMillis >= 0L) {
            "Invalid finish timestamp"
        }

        return copy(
            endPage = endPage,
            finishedAtEpochMillis = finishedAtEpochMillis,
            accumulatedDurationMillis =
                durationMillisAt(elapsedRealtimeNowMillis),
            runningSinceElapsedRealtimeMillis = null,
            status = ReadingSessionStatus.COMPLETED
        )
    }

    fun interrupt(): ReadingSession {
        require(status == ReadingSessionStatus.RUNNING) {
            "Only running sessions can be interrupted"
        }

        return copy(
            runningSinceElapsedRealtimeMillis = null,
            status = ReadingSessionStatus.INTERRUPTED
        )
    }

    fun hasValidElapsedAnchor(elapsedRealtimeNowMillis: Long): Boolean {
        if (status != ReadingSessionStatus.RUNNING) return true
        val anchor = runningSinceElapsedRealtimeMillis ?: return false
        return elapsedRealtimeNowMillis >= anchor
    }
}
