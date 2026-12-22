
package com.lumel.app.data.repository

import androidx.room.withTransaction
import com.lumel.app.data.local.LumeLDatabase
import com.lumel.app.data.local.dao.BookDao
import com.lumel.app.data.local.dao.ChapterDao
import com.lumel.app.data.mapper.toDomain
import com.lumel.app.data.mapper.toEntity
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineBookRepository(
    private val database: LumeLDatabase,
    private val bookDao: BookDao,
    private val chapterDao: ChapterDao
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> {

        return bookDao.observeAllWithChapters()
            .map { books ->
                books.map { it.toDomain() }
            }
    }

    override suspend fun getBook(bookId: Long): Book? {

        return bookDao.getWithChapters(bookId)?.toDomain()
    }

    override suspend fun createBook(book: Book): Long {

        require(book.id == 0L) {
            "A new book must not have a database ID"
        }

        require(book.chapters.isNotEmpty()) {
            "A book must contain at least one chapter"
        }

        return database.withTransaction {

            val bookId = bookDao.insert(book.toEntity())

            val chapterEntities = book.chapters.map { chapter ->
                chapter.toEntity(bookId)
            }

            chapterDao.insertAll(chapterEntities)

            bookId
        }
    }
}
