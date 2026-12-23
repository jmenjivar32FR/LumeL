package com.lumel.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemClock
import android.provider.Settings
import androidx.room.withTransaction
import com.lumel.app.data.local.LumeLDatabase
import com.lumel.app.data.mapper.toDomain
import com.lumel.app.data.mapper.toEntity
import com.lumel.app.domain.model.ReadingSession
import com.lumel.app.domain.model.ReadingSessionStatus
import com.lumel.app.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class OfflineReadingSessionRepository(
    private val database: LumeLDatabase,
    context: Context,
    private val preferences: SharedPreferences = context.applicationContext.getSharedPreferences(
        "reading_session_runtime",
        Context.MODE_PRIVATE
    )
) : ReadingSessionRepository {

    private val applicationContext = context.applicationContext
    private val bookDao = database.bookDao()
    private val sessionDao = database.readingSessionDao()

    override fun observeCurrentSession(): Flow<ReadingSession?> {
        return flow {
            recoverSessionAfterReboot()
            emitAll(sessionDao.observeCurrentSession().map { entity ->
                entity?.toDomain()
            })
        }
    }

    override fun observeCompletedSessions(): Flow<List<ReadingSession>> =
        sessionDao.observeCompletedSessions().map { sessions ->
            sessions.map { it.toDomain() }
        }

    override suspend fun startSession(
        bookId: Long,
        startedAtEpochMillis: Long,
        elapsedRealtimeMillis: Long
    ): Long {
        recoverSessionAfterReboot()
        return database.withTransaction {

        check(sessionDao.getCurrentSession() == null) {
            "Ya existe una sesión de lectura activa."
        }

        val book = bookDao.getWithChapters(bookId)
            ?: throw IllegalArgumentException(
                "No se encontró el libro."
            )

        val totalPages = book.chapters.maxOfOrNull {
            it.endPage
        } ?: 0

        require(totalPages > 0) {
            "El libro todavía no tiene capítulos."
        }

        require(book.book.currentPage < totalPages) {
            "Este libro ya está terminado."
        }

        val session = ReadingSession(
            bookId = bookId,
            startPage = book.book.currentPage,
            startedAtEpochMillis = startedAtEpochMillis,
            accumulatedDurationMillis = 0L,
            runningSinceElapsedRealtimeMillis = elapsedRealtimeMillis,
            status = ReadingSessionStatus.RUNNING
        )

        val sessionId = sessionDao.insert(session.toEntity())
        rememberBoot(sessionId)
        sessionId
        }
    }

    override suspend fun pauseSession(
        sessionId: Long,
        elapsedRealtimeMillis: Long
    ) = database.withTransaction {

        val session = sessionDao.getById(sessionId)
            ?.toDomain()
            ?: throw IllegalArgumentException(
                "No se encontró la sesión."
            )

        val pausedSession = session.pause(
            elapsedRealtimeMillis
        )

        sessionDao.update(
            pausedSession.toEntity()
        )
        clearBootMarker()
    }

    override suspend fun resumeSession(
        sessionId: Long,
        elapsedRealtimeMillis: Long
    ) = database.withTransaction {

        val session = sessionDao.getById(sessionId)
            ?.toDomain()
            ?: throw IllegalArgumentException(
                "No se encontró la sesión."
            )

        val resumedSession = session.resume(
            elapsedRealtimeMillis
        )

        sessionDao.update(
            resumedSession.toEntity()
        )
        rememberBoot(sessionId)
    }

    override suspend fun completeSession(
        sessionId: Long,
        endPage: Int,
        finishedAtEpochMillis: Long,
        elapsedRealtimeMillis: Long
    ) = database.withTransaction {

        val session = sessionDao.getById(sessionId)
            ?.toDomain()
            ?: throw IllegalArgumentException(
                "No se encontró la sesión."
            )

        val book = bookDao.getWithChapters(session.bookId)
            ?: throw IllegalArgumentException(
                "No se encontró el libro."
            )

        val totalPages = book.chapters.maxOfOrNull {
            it.endPage
        } ?: 0

        require(endPage in session.startPage..totalPages) {
            "La página final no es válida."
        }

        require(endPage >= book.book.currentPage) {
            "La página final no puede ser anterior al progreso actual."
        }

        val completedSession = session.complete(
            endPage,
            finishedAtEpochMillis,
            elapsedRealtimeMillis
        )

        sessionDao.update(
            completedSession.toEntity()
        )

        bookDao.update(
            book.book.copy(
                currentPage = endPage
            )
        )
        clearBootMarker()
    }

    private suspend fun recoverSessionAfterReboot() = database.withTransaction {
        val entity = sessionDao.getCurrentSession() ?: return@withTransaction
        if (entity.status != ReadingSessionStatus.RUNNING.name) return@withTransaction

        val session = entity.toDomain()
        val currentElapsed = SystemClock.elapsedRealtime()
        val savedSessionId = preferences.getLong(KEY_SESSION_ID, -1L)
        val savedBootCount = preferences.getInt(KEY_BOOT_COUNT, -1)
        val savedBootEpochMillis = preferences.getLong(KEY_BOOT_EPOCH_MILLIS, 0L)
        val currentBootCount = Settings.Global.getInt(
            applicationContext.contentResolver,
            Settings.Global.BOOT_COUNT,
            -1
        )
        val currentBootEpochMillis = System.currentTimeMillis() - currentElapsed
        val hasBootCount = currentBootCount >= 0 && savedBootCount >= 0
        val hasBootEpoch = savedBootEpochMillis > 0L
        val bootChanged = when {
            hasBootCount -> currentBootCount != savedBootCount
            hasBootEpoch -> kotlin.math.abs(currentBootEpochMillis - savedBootEpochMillis) > BOOT_EPOCH_TOLERANCE_MILLIS
            else -> true
        }
        val rebootDetected = savedSessionId != session.id ||
                !session.hasValidElapsedAnchor(currentElapsed) ||
                bootChanged

        if (rebootDetected) {
            sessionDao.update(session.interrupt().toEntity())
            clearBootMarker()
        }
    }

    private fun rememberBoot(sessionId: Long) {
        val bootCount = Settings.Global.getInt(
            applicationContext.contentResolver,
            Settings.Global.BOOT_COUNT,
            -1
        )
        preferences.edit()
            .putLong(KEY_SESSION_ID, sessionId)
            .putInt(KEY_BOOT_COUNT, bootCount)
            .putLong(KEY_BOOT_EPOCH_MILLIS, System.currentTimeMillis() - SystemClock.elapsedRealtime())
            .apply()
    }

    private fun clearBootMarker() {
        preferences.edit()
            .remove(KEY_SESSION_ID)
            .remove(KEY_BOOT_COUNT)
            .remove(KEY_BOOT_EPOCH_MILLIS)
            .apply()
    }

    companion object {
        private const val KEY_SESSION_ID = "session_id"
        private const val KEY_BOOT_COUNT = "boot_count"
        private const val KEY_BOOT_EPOCH_MILLIS = "boot_epoch_millis"
        private const val BOOT_EPOCH_TOLERANCE_MILLIS = 120_000L
    }
}
