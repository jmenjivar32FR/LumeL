
package com.lumel.app.data.mapper

import com.lumel.app.data.local.entity.BookEntity
import com.lumel.app.data.local.entity.ChapterEntity
import com.lumel.app.data.local.relation.BookWithChapters
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.Chapter

// Domain -> Database
fun Book.toEntity(): BookEntity {
    return BookEntity(
        id = id,
        title = title,
        author = author,
        currentPage = currentPage,
        createdAtEpochMillis = createdAtEpochMillis
    )
}

// Domain -> Database
fun Chapter.toEntity(bookId: Long): ChapterEntity {
    return ChapterEntity(
        id = id,
        bookId = bookId,
        title = title,
        startPage = startPage,
        endPage = endPage,
        position = position
    )
}

// Database -> Domain
fun ChapterEntity.toDomain(): Chapter {
    return Chapter(
        id = id,
        title = title,
        startPage = startPage,
        endPage = endPage,
        position = position
    )
}

// Database -> Domain
fun BookWithChapters.toDomain(): Book {
    return Book(
        id = book.id,
        title = book.title,
        author = book.author,
        currentPage = book.currentPage,
        chapters = chapters
            .sortedBy { it.position }
            .map { it.toDomain() },
        createdAtEpochMillis = book.createdAtEpochMillis
    )
}
