
package com.lumel.app.domain.repository

import com.lumel.app.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {

    fun observeBooks(): Flow<List<Book>>

    suspend fun getBook(bookId: Long): Book?

    suspend fun createBook(book: Book): Long
}
