package com.lumel.app.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lumel.app.data.local.LumeLDatabase
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.Chapter
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineBookRepositoryTest {

    private lateinit var database: LumeLDatabase

    @Before
    fun setUp() {
        val context =
            InstrumentationRegistry.getInstrumentation().targetContext

        database = Room.inMemoryDatabaseBuilder(
            context,
            LumeLDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun createBook_persistsBookAndChapters() = runBlocking {

        val repository = OfflineBookRepository(
            database = database,
            bookDao = database.bookDao(),
            chapterDao = database.chapterDao()
        )

        val book = Book(
            title = "The Great Gatsby",
            author = "F. Scott Fitzgerald",
            currentPage = 0,
            chapters = listOf(
                Chapter(
                    title = "Chapter 1",
                    startPage = 1,
                    endPage = 10,
                    position = 1
                ),
                Chapter(
                    title = "Chapter 2",
                    startPage = 11,
                    endPage = 20,
                    position = 2
                )
            ),
            createdAtEpochMillis = 1L
        )

        val bookId = repository.createBook(book)

        val savedBook = repository.getBook(bookId)
            ?: error("Book was not found")

        assertEquals(bookId, savedBook.id)
        assertEquals("The Great Gatsby", savedBook.title)
        assertEquals(2, savedBook.chapters.size)
        assertEquals(20, savedBook.totalPages)
        assertEquals(11, savedBook.chapters[1].startPage)
    }
}