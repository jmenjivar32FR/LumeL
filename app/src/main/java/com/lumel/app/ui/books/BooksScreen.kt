package com.lumel.app.ui.books

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.ChapterStatus
import com.lumel.app.domain.model.ReadingSessionStatus
import com.lumel.app.ui.reading.ReadingViewModel
import com.lumel.app.ui.insights.ReadingCalendarScreen
import com.lumel.app.ui.insights.ReadingStatisticsScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class ChapterDraft(
    val title: String = "",
    val endPage: String = ""
)

@Composable
fun BooksScreen(
    viewModel: BooksViewModel,
    readingViewModel: ReadingViewModel,
    modifier: Modifier = Modifier
) {
    val books by viewModel.books.collectAsState()
    val sessions by readingViewModel.completedSessions.collectAsState()
    val currentSession by readingViewModel.currentSession.collectAsState()
    val dailyGoalMinutes by readingViewModel.dailyGoalMinutes.collectAsState()
    var selectedBookId by rememberSaveable { mutableStateOf<Long?>(null) }
    var destination by rememberSaveable { mutableStateOf("library") }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    val selectedBook = books.firstOrNull { it.id == selectedBookId }

    BackHandler(enabled = selectedBook != null) {
        selectedBookId = null
    }

    if (selectedBook != null) {
        BookDetailScreen(
            book = selectedBook,
            readingViewModel = readingViewModel,
            onBack = { selectedBookId = null },
            modifier = modifier
        )
    } else {
        Column(modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = destination,
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "library_destination"
            ) { target ->
                when (target) {
                    "calendar" -> ReadingCalendarScreen(books, sessions)
                    "statistics" -> ReadingStatisticsScreen(
                        books = books,
                        sessions = sessions,
                        dailyGoalMinutes = dailyGoalMinutes,
                        currentSession = currentSession,
                        onDailyGoalChange = readingViewModel::updateDailyGoal
                    )
                    else -> LibraryScreen(
                        books = books,
                        onAddBook = { showDialog = true },
                        onBookSelected = { selectedBookId = it }
                    )
                }
            }
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                listOf(
                    Triple("library", "▤", "Biblioteca"),
                    Triple("calendar", "◷", "Calendario"),
                    Triple("statistics", "✧", "Estadísticas")
                ).forEach { (route, symbol, label) ->
                    NavigationBarItem(
                        selected = destination == route,
                        onClick = { destination = route },
                        icon = { Text(symbol, style = MaterialTheme.typography.titleLarge) },
                        label = { Text(label) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        CreateBookDialog(viewModel = viewModel, onDismiss = { showDialog = false })
    }
}

@Composable
private fun LibraryScreen(
    books: List<Book>,
    onAddBook: () -> Unit,
    onBookSelected: (Long) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("LumeL", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
            Text("Mi biblioteca", style = MaterialTheme.typography.headlineLarge)
            Text(
                "${books.size} ${if (books.size == 1) "libro" else "libros"} en tu rincón de lectura",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (books.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(28.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("✦", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(12.dp))
                Text("Tu próxima historia empieza aquí", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Registra un libro y guarda tu lugar entre sus páginas.",
                    modifier = Modifier.padding(top = 6.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = onAddBook) { Text("Agregar primer libro") }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(books, key = { it.id }) { book ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onBookSelected(book.id) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(54.dp),
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                                    Text(
                                        book.title.firstOrNull()?.uppercase() ?: "L",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(book.title, style = MaterialTheme.typography.titleLarge)
                                Text(
                                    book.author ?: "Autor no registrado",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { (book.progressPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().padding(top = 5.dp)
                                )
                                Text(
                                    "${book.currentPage} de ${book.totalPages} páginas · ${book.chapters.size} capítulos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(onClick = onAddBook, modifier = Modifier.fillMaxWidth()) {
                        Text("+  Agregar otro libro")
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
@Composable
private fun BookDetailScreen(
    book: Book,
    readingViewModel: ReadingViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Biblioteca")
        }

        Text(
            text = book.title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = book.author ?: "Autor no registrado",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Progreso: ${book.currentPage} / ${book.totalPages} páginas"
        )

        LinearProgressIndicator(
            progress = {
                (book.progressPercentage / 100.0)
                    .toFloat()
                    .coerceIn(0f, 1f)
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Capítulos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(book.chapters.sortedBy { it.position }) { chapter ->

                val status = chapter.status(book.currentPage)

                val statusText = when (status) {
                    ChapterStatus.NOT_STARTED -> "Sin empezar"
                    ChapterStatus.IN_PROGRESS -> "En curso"
                    ChapterStatus.COMPLETED -> "Completado"
                }

                val containerColor = when (status) {
                    ChapterStatus.NOT_STARTED ->
                        MaterialTheme.colorScheme.surfaceVariant

                    ChapterStatus.IN_PROGRESS ->
                        MaterialTheme.colorScheme.secondaryContainer

                    ChapterStatus.COMPLETED ->
                        MaterialTheme.colorScheme.primaryContainer
                }

                val contentColor = when (status) {
                    ChapterStatus.NOT_STARTED ->
                        MaterialTheme.colorScheme.onSurfaceVariant

                    ChapterStatus.IN_PROGRESS ->
                        MaterialTheme.colorScheme.onSecondaryContainer

                    ChapterStatus.COMPLETED ->
                        MaterialTheme.colorScheme.onPrimaryContainer
                }

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "${chapter.position}. ${chapter.title}",
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Páginas ${chapter.startPage}–${chapter.endPage}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Surface(
                            color = containerColor,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = statusText,
                                color = contentColor,
                                modifier = Modifier.padding(
                                    horizontal = 10.dp,
                                    vertical = 6.dp
                                ),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        BookTimerPanel(
            book = book,
            viewModel = readingViewModel
        )
    }
}

@Composable
private fun BookTimerPanel(
    book: Book,
    viewModel: ReadingViewModel
) {
    val session by viewModel.currentSession.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    val observedSession = session

    var currentElapsed by remember {
        mutableLongStateOf(SystemClock.elapsedRealtime())
    }

    var endPage by rememberSaveable(book.id, observedSession?.id) {
        mutableStateOf(
            observedSession
                ?.takeIf { it.bookId == book.id }
                ?.startPage
                ?.toString()
                ?: book.currentPage.toString()
        )
    }

    LaunchedEffect(observedSession?.id, observedSession?.status) {
        while (observedSession?.status == ReadingSessionStatus.RUNNING) {
            currentElapsed = SystemClock.elapsedRealtime()
            delay(1000)
        }
    }

    val bookSession = observedSession?.takeIf {
        it.bookId == book.id
    }

    val anotherBookHasSession =
        observedSession != null && observedSession.bookId != book.id

    val duration = bookSession?.durationMillisAt(currentElapsed) ?: 0L

    val totalSeconds = duration / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Tiempo de lectura",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "%02d:%02d:%02d".format(
                    hours,
                    minutes,
                    seconds
                ),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            when {
                anotherBookHasSession -> {
                    Text(
                        "Tienes una sesión activa en otro libro. " +
                                "Vuelve a ese libro para controlar su cronómetro."
                    )
                }

                bookSession == null -> {
                    Button(
                        onClick = {
                            viewModel.startSession(book.id)
                        },
                        enabled = book.totalPages > book.currentPage,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (book.totalPages > book.currentPage) {
                                "Iniciar lectura"
                            } else {
                                "Libro terminado"
                            }
                        )
                    }
                }

                else -> {
                    val activeSession = bookSession

                    Text(
                        text = when (activeSession.status) {
                            ReadingSessionStatus.RUNNING ->
                                "Sesión en curso"

                            ReadingSessionStatus.PAUSED ->
                                "Sesión pausada"

                            ReadingSessionStatus.INTERRUPTED ->
                                "Sesión interrumpida"

                            ReadingSessionStatus.COMPLETED ->
                                "Sesión terminada"
                        }
                    )

                    if (activeSession.status == ReadingSessionStatus.INTERRUPTED) {
                        Text(
                            text = "Se conservó el tiempo guardado antes de la interrupción. " +
                                    "El tramo no guardado no se sumó.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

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

                    val enteredPage = endPage.toIntOrNull()

                    val canComplete =
                        (activeSession.status == ReadingSessionStatus.RUNNING ||
                                activeSession.status == ReadingSessionStatus.PAUSED) &&
                                enteredPage != null &&
                                enteredPage >= activeSession.startPage &&
                                enteredPage >= book.currentPage &&
                                enteredPage <= book.totalPages

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                when (activeSession.status) {
                                    ReadingSessionStatus.RUNNING ->
                                        viewModel.pauseSession()

                                    ReadingSessionStatus.PAUSED ->
                                        viewModel.resumeSession()

                                    ReadingSessionStatus.INTERRUPTED ->
                                        viewModel.resumeSession()

                                    else -> Unit
                                }
                            },
                            enabled =
                                activeSession.status == ReadingSessionStatus.RUNNING ||
                                        activeSession.status == ReadingSessionStatus.PAUSED ||
                                        activeSession.status == ReadingSessionStatus.INTERRUPTED,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                when (activeSession.status) {
                                    ReadingSessionStatus.RUNNING -> "Pausar"
                                    ReadingSessionStatus.PAUSED -> "Reanudar"
                                    ReadingSessionStatus.INTERRUPTED -> "Continuar sesión"
                                    else -> "No disponible"
                                }
                            )
                        }

                        Button(
                            onClick = {
                                enteredPage?.let { page ->
                                    viewModel.completeSession(page)
                                }
                            },
                            enabled = canComplete,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Finalizar")
                        }
                    }
                }
            }

            errorMessage?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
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
                    .heightIn(max = 450.dp)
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
                    "Capítulos",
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

                    Text("Capítulo ${index + 1}: desde página $startPage")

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
                        it,
                        color = MaterialTheme.colorScheme.error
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
                            errorMessage = exception.message
                                ?: "No se pudo guardar el libro."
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
