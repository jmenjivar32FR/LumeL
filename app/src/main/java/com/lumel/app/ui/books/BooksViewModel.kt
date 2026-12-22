package com.lumel.app.ui.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.Chapter
import com.lumel.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

data class ChapterInput(
    val title: String,
    val endPage: Int
)

class BooksViewModel(
    private val repository: BookRepository
) : ViewModel() {

    val books: StateFlow<List<Book>> =
        repository.observeBooks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    suspend fun createBook(
        title: String,
        author: String?,
        chapters: List<ChapterInput>
    ): Long {

        require(title.isNotBlank()) {
            "El título es obligatorio"
        }

        require(chapters.isNotEmpty()) {
            "Agrega al menos un capítulo"
        }

        val domainChapters = chapters.mapIndexed { index, chapter ->

            val startPage = if (index == 0) {
                1
            } else {
                chapters[index - 1].endPage + 1
            }

            require(chapter.title.isNotBlank()) {
                "Todos los capítulos necesitan un título"
            }

            require(chapter.endPage >= startPage) {
                "El número de página final no es válido en el capítulo ${index + 1}"
            }

            Chapter(
                title = chapter.title.trim(),
                startPage = startPage,
                endPage = chapter.endPage,
                position = index + 1
            )
        }

        val book = Book(
            title = title.trim(),
            author = author?.trim()?.ifBlank { null },
            currentPage = 0,
            chapters = domainChapters,
            createdAtEpochMillis = System.currentTimeMillis()
        )

        return repository.createBook(book)
    }
}

class BooksViewModelFactory(
    private val repository: BookRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(BooksViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BooksViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}