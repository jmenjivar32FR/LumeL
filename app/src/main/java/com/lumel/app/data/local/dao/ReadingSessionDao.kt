
package com.lumel.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.lumel.app.data.local.entity.ReadingSessionEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface ReadingSessionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(session: ReadingSessionEntity): Long

    @Update
    suspend fun update(session: ReadingSessionEntity)

    @Delete
    suspend fun delete(session: ReadingSessionEntity)

    @Query(
        """
        SELECT * FROM reading_sessions
        WHERE bookId = :bookId
        ORDER BY startedAtEpochMillis DESC
    """
    )
    fun observeByBookId(
        bookId: Long
    ): Flow<List<ReadingSessionEntity>>

    @Query(
        """
        SELECT * FROM reading_sessions
        WHERE id = :sessionId
        LIMIT 1
    """
    )
    suspend fun getById(
        sessionId: Long
    ): ReadingSessionEntity?

    @Query(
        """
        SELECT MAX(endPage)
        FROM reading_sessions
        WHERE bookId = :bookId
        AND status = 'COMPLETED'
    """
    )
    suspend fun getMaxCompletedPage(
        bookId: Long
    ): Int?

    @Query(
        """
    SELECT * FROM reading_sessions
    WHERE status IN ('RUNNING', 'PAUSED', 'INTERRUPTED')
    ORDER BY startedAtEpochMillis DESC
    LIMIT 1
"""
    )
    fun observeCurrentSession(): Flow<ReadingSessionEntity?>

    @Query(
        """
        SELECT * FROM reading_sessions
        WHERE status = 'COMPLETED'
        ORDER BY finishedAtEpochMillis DESC
        """
    )
    fun observeCompletedSessions(): Flow<List<ReadingSessionEntity>>

    @Query(
        """
    SELECT * FROM reading_sessions
    WHERE status IN ('RUNNING', 'PAUSED', 'INTERRUPTED')
    ORDER BY startedAtEpochMillis DESC
    LIMIT 1
"""
    )
    suspend fun getCurrentSession(): ReadingSessionEntity?
}
