package com.lumel.app.ui.reading

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lumel.app.domain.model.ReadingSessionStatus
import kotlinx.coroutines.delay

@Composable
fun ReadingScreen(viewModel: ReadingViewModel) {

    val books by viewModel.books.collectAsState()
    val session by viewModel.currentSession.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var selectedBookId by rememberSaveable {
        mutableStateOf<Long?>(null)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    var currentElapsed by remember {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    var endPage by rememberSaveable(session?.id) {
        mutableStateOf(session?.startPage?.toString() ?: "0")
    }

    LaunchedEffect(books, session?.bookId) {
        if (session != null) {
            selectedBookId = session?.bookId
        } else if (selectedBookId == null) {
            selectedBookId = books.firstOrNull()?.id
        }
    }

    LaunchedEffect(session?.id, session?.status) {
        while (session?.status == ReadingSessionStatus.RUNNING) {
            currentElapsed = SystemClock.elapsedRealtime()
            delay(1000)
        }
    }

    val selectedBook = books.firstOrNull {
        it.id == (session?.bookId ?: selectedBookId)
    }

    val duration = session?.durationMillisAt(currentElapsed) ?: 0L

    val totalSeconds = duration / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Sesión de lectura",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        if (books.isEmpty()) {

            Text("Primero necesitas registrar un libro en tu biblioteca.")

        } else {

            Box {

                OutlinedButton(
                    onClick = { expanded = true },
                    enabled = session == null
                ) {
                    Text(selectedBook?.title ?: "Seleccionar libro")
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    books.forEach { book ->
                        DropdownMenuItem(
                            text = { Text(book.title) },
                            onClick = {
                                selectedBookId = book.id
                                expanded = false
                            }
                        )
                    }
                }
            }

            selectedBook?.let { book ->

                Text(
                    text = "Progreso: ${book.currentPage} / ${book.totalPages} páginas"
                )

                LinearProgressIndicator(
                    progress = {
                        (book.progressPercentage / 100.0)
                            .toFloat()
                            .coerceIn(0f, 1f)
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Tiempo de lectura",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "%02d:%02d:%02d".format(
                            hours,
                            minutes,
                            seconds
                        ),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = when (session?.status) {
                            ReadingSessionStatus.RUNNING -> "Sesión en curso"
                            ReadingSessionStatus.PAUSED -> "Sesión pausada"
                            ReadingSessionStatus.INTERRUPTED -> "Sesión interrumpida"
                            else -> "No hay una sesión activa"
                        }
                    )
                }
            }

            if (session == null) {

                Button(
                    onClick = {
                        selectedBook?.let {
                            viewModel.startSession(it.id)
                        }
                    },
                    enabled = selectedBook != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Iniciar lectura")
                }

            } else {

                OutlinedTextField(
                    value = endPage,
                    onValueChange = { endPage = it },
                    label = { Text("Página final leída") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (session?.status == ReadingSessionStatus.RUNNING) {

                    Button(
                        onClick = { viewModel.pauseSession() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Pausar")
                    }

                } else {

                    Button(
                        onClick = { viewModel.resumeSession() },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Reanudar")
                    }
                }

                Button(
                    onClick = {
                        endPage.toIntOrNull()?.let {
                            viewModel.completeSession(it)
                        }
                    },
                    enabled = endPage.toIntOrNull() != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Finalizar sesión")
                }
            }
        }

        errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}