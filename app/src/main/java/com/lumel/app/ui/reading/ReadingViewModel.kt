package com.lumel.app.ui.reading

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.ReadingSession
import com.lumel.app.domain.repository.BookRepository
import com.lumel.app.domain.repository.ReadingSessionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReadingViewModel(
    bookRepository: BookRepository,
    private val sessionRepository: ReadingSessionRepository
) : ViewModel() {

    val books: StateFlow<List<Book>> =
        bookRepository.observeBooks().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val currentSession: StateFlow<ReadingSession?> =
        sessionRepository.observeCurrentSession().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = null
        )

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun startSession(bookId: Long) {
        execute {
            sessionRepository.startSession(
                bookId = bookId,
                startedAtEpochMillis = System.currentTimeMillis(),
                elapsedRealtimeMillis = SystemClock.elapsedRealtime()
            )
        }
    }

    fun pauseSession() {
        execute {
            currentSession.value?.let { session ->
                sessionRepository.pauseSession(
                    sessionId = session.id,
                    elapsedRealtimeMillis = SystemClock.elapsedRealtime()
                )
            }
        }
    }

    fun resumeSession() {
        execute {
            currentSession.value?.let { session ->
                sessionRepository.resumeSession(
                    sessionId = session.id,
                    elapsedRealtimeMillis = SystemClock.elapsedRealtime()
                )
            }
        }
    }

    fun completeSession(endPage: Int) {
        execute {
            currentSession.value?.let { session ->
                sessionRepository.completeSession(
                    sessionId = session.id,
                    endPage = endPage,
                    finishedAtEpochMillis = System.currentTimeMillis(),
                    elapsedRealtimeMillis = SystemClock.elapsedRealtime()
                )
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun execute(action: suspend () -> Unit) {
        viewModelScope.launch {
            _errorMessage.value = null

            try {
                action()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _errorMessage.value =
                    exception.message ?: "No se pudo completar la operación."
            }
        }
    }
}

class ReadingViewModelFactory(
    private val bookRepository: BookRepository,
    private val sessionRepository: ReadingSessionRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReadingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ReadingViewModel(
                bookRepository,
                sessionRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}