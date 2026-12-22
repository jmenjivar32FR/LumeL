package com.lumel.app.data.repository

import androidx.room.withTransaction
import com.lumel.app.data.local.LumeLDatabase
import com.lumel.app.data.mapper.toDomain
import com.lumel.app.data.mapper.toEntity
import com.lumel.app.domain.model.ReadingSession
import com.lumel.app.domain.model.ReadingSessionStatus
import com.lumel.app.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineReadingSessionRepository(
    private val database: LumeLDatabase
) : ReadingSessionRepository {

    private val bookDao = database.bookDao()
    private val sessionDao = database.readingSessionDao()

    override fun observeCurrentSession(): Flow<ReadingSession?> {
        return sessionDao.observeCurrentSession().map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun startSession(
        bookId: Long,
        startedAtEpochMillis: Long,
        elapsedRealtimeMillis: Long
    ): Long = database.withTransaction {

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

        sessionDao.insert(session.toEntity())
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
    }
}