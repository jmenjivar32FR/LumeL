package com.lumel.app.ui.books

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lumel.app.domain.model.Book
import kotlinx.coroutines.launch

private data class ChapterDraft(
    val title: String = "",
    val endPage: String = ""
)

@Composable
fun BooksScreen(viewModel: BooksViewModel) {

    val books by viewModel.books.collectAsState()

    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Text(
            text = "Mi biblioteca",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${books.size} libros registrados",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar libro")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (books.isEmpty()) {

            Text(
                text = "Todavía no tienes libros registrados.",
                style = MaterialTheme.typography.bodyLarge
            )

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(books, key = { it.id }) { book ->
                    BookCard(book)
                }
            }
        }
    }

    if (showDialog) {
        CreateBookDialog(
            viewModel = viewModel,
            onDismiss = { showDialog = false }
        )
    }
}

@Composable
private fun BookCard(book: Book) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = book.title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = book.author ?: "Autor no registrado",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = {
                    (book.progressPercentage / 100.0)
                        .toFloat()
                        .coerceIn(0f, 1f)
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${book.currentPage} / ${book.totalPages} páginas"
            )

            Text(
                text = "${book.chapters.size} capítulos"
            )
        }
    }
}

@Composable
private fun CreateBookDialog(
    viewModel: BooksViewModel,
    onDismiss: () -> Unit
) {

    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }

    val chapters = remember {
        mutableStateListOf(ChapterDraft())
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var saving by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    AlertDialog(

        onDismissRequest = {
            if (!saving) onDismiss()
        },

        title = {
            Text("Registrar libro")
        },

        text = {

            Column(
                modifier = Modifier
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título del libro") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Autor (opcional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Capítulos",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                chapters.forEachIndexed { index, chapter ->

                    val startPage = if (index == 0) {
                        1
                    } else {
                        (chapters[index - 1].endPage.toIntOrNull() ?: 0) + 1
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Capítulo ${index + 1}: páginas desde $startPage")

                    OutlinedTextField(
                        value = chapter.title,
                        onValueChange = {
                            chapters[index] = chapter.copy(title = it)
                        },
                        label = { Text("Nombre del capítulo") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = chapter.endPage,
                        onValueChange = {
                            chapters[index] = chapter.copy(endPage = it)
                        },
                        label = { Text("Página final") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    if (chapters.size > 1) {
                        TextButton(
                            onClick = { chapters.removeAt(index) }
                        ) {
                            Text("Eliminar capítulo")
                        }
                    }
                }

                TextButton(
                    onClick = {
                        chapters.add(ChapterDraft())
                    }
                ) {
                    Text("+ Agregar capítulo")
                }

                errorMessage?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {

            TextButton(
                enabled = !saving,
                onClick = {

                    scope.launch {

                        saving = true
                        errorMessage = null

                        try {

                            val chapterInputs = chapters.map {
                                ChapterInput(
                                    title = it.title,
                                    endPage = it.endPage.toIntOrNull() ?: 0
                                )
                            }

                            viewModel.createBook(
                                title = title,
                                author = author,
                                chapters = chapterInputs
                            )

                            onDismiss()

                        } catch (exception: Exception) {

                            errorMessage =
                                exception.message ?: "No se pudo guardar el libro"

                        } finally {
                            saving = false
                        }
                    }
                }
            ) {
                Text(if (saving) "Guardando..." else "Guardar")
            }
        },

        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !saving
            ) {
                Text("Cancelar")
            }
        }
    )
}