package com.lumel.app.data.repository

import android.content.Context
import android.os.SystemClock
import android.provider.Settings
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lumel.app.data.local.LumeLDatabase
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.Chapter
import com.lumel.app.domain.model.ReadingSessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineReadingSessionRepositoryTest {
    private lateinit var context: Context
    private lateinit var database: LumeLDatabase
    private lateinit var testPreferences: android.content.SharedPreferences

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, LumeLDatabase::class.java).build()
        testPreferences = context.getSharedPreferences("reading_session_runtime_test", Context.MODE_PRIVATE)
        testPreferences.edit().clear().commit()
    }

    @After
    fun tearDown() {
        database.close()
        testPreferences.edit().clear().commit()
    }

    @Test
    fun completeSession_persistsHistoryAndBookProgress() = runBlocking {
        val books = OfflineBookRepository(database, database.bookDao(), database.chapterDao())
        val bookId = books.createBook(sampleBook())
        val sessions = OfflineReadingSessionRepository(database, context, testPreferences)
        val sessionId = sessions.startSession(
            bookId = bookId,
            startedAtEpochMillis = System.currentTimeMillis(),
            elapsedRealtimeMillis = SystemClock.elapsedRealtime()
        )

        sessions.completeSession(
            sessionId = sessionId,
            endPage = 15,
            finishedAtEpochMillis = System.currentTimeMillis(),
            elapsedRealtimeMillis = SystemClock.elapsedRealtime()
        )

        assertEquals(15, books.getBook(bookId)?.currentPage)
        val history = sessions.observeCompletedSessions().first()
        assertEquals(1, history.size)
        assertEquals(ReadingSessionStatus.COMPLETED, history.single().status)
        assertEquals(15, history.single().endPage)
    }

    @Test
    fun observeCurrentSession_marksSessionInterruptedWhenBootCountChanges() = runBlocking {
        val bootCount = Settings.Global.getInt(
            context.contentResolver,
            Settings.Global.BOOT_COUNT,
            -1
        )
        org.junit.Assume.assumeTrue("Boot count is unavailable", bootCount >= 0)

        val books = OfflineBookRepository(database, database.bookDao(), database.chapterDao())
        val bookId = books.createBook(sampleBook())
        val sessions = OfflineReadingSessionRepository(database, context, testPreferences)
        sessions.startSession(
            bookId = bookId,
            startedAtEpochMillis = System.currentTimeMillis(),
            elapsedRealtimeMillis = SystemClock.elapsedRealtime()
        )
        testPreferences.edit().putInt("boot_count", bootCount + 1).commit()

        val recovered = sessions.observeCurrentSession().first()

        assertEquals(ReadingSessionStatus.INTERRUPTED, recovered?.status)
        assertTrue(recovered?.runningSinceElapsedRealtimeMillis == null)
    }

    private fun sampleBook() = Book(
        title = "Libro de prueba",
        author = "Autora",
        chapters = listOf(
            Chapter(title = "Capítulo 1", startPage = 1, endPage = 10, position = 1),
            Chapter(title = "Capítulo 2", startPage = 11, endPage = 20, position = 2)
        ),
        createdAtEpochMillis = 1L
    )
}
