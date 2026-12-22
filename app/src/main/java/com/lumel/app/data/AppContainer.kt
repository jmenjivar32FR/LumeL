package com.lumel.app.data

import android.content.Context
import com.lumel.app.data.local.LumeLDatabase
import com.lumel.app.data.repository.OfflineBookRepository
import com.lumel.app.domain.repository.BookRepository

class AppContainer(context: Context) {

    private val database = LumeLDatabase.getInstance(context)

    val bookRepository: BookRepository = OfflineBookRepository(
        database = database,
        bookDao = database.bookDao(),
        chapterDao = database.chapterDao()
    )
}