
package com.lumel.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.lumel.app.data.local.entity.BookEntity
import com.lumel.app.data.local.entity.ChapterEntity

data class BookWithChapters(

    @Embedded
    val book: BookEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "bookId"
    )
    val chapters: List<ChapterEntity>
)
