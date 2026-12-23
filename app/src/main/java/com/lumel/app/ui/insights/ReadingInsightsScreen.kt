package com.lumel.app.ui.insights

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lumel.app.domain.model.Book
import com.lumel.app.domain.model.ReadingAnalytics
import com.lumel.app.domain.model.ReadingSession
import com.lumel.app.domain.model.ReadingSessionStatus
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun ReadingCalendarScreen(
    books: List<Book>,
    sessions: List<ReadingSession>,
    modifier: Modifier = Modifier
) {
    val zone = remember { ZoneId.systemDefault() }
    var month by remember { mutableStateOf(YearMonth.now(zone)) }
    var selectedDate by remember { mutableStateOf(LocalDate.now(zone)) }
    val booksById = remember(books) { books.associateBy(Book::id) }
    val sessionsByDate = remember(sessions, zone) {
        sessions.asSequence()
            .filter { it.status == ReadingSessionStatus.COMPLETED }
            .mapNotNull { session ->
                session.finishedAtEpochMillis?.let { instant ->
                    Instant.ofEpochMilli(instant).atZone(zone).toLocalDate() to session
                }
            }
            .groupBy({ it.first }, { it.second })
    }
    val monthLabel = remember(month) {
        month.atDay(1).format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("es")))
            .replaceFirstChar { it.titlecase(Locale.forLanguageTag("es")) }
    }
    val selectedSessions = sessionsByDate[selectedDate].orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Bitácora de lectura", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Tus días entre páginas, reunidos en un solo lugar.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            month = month.minusMonths(1)
                            selectedDate = month.atDay(1)
                        },
                        shape = CircleShape
                    ) { Text("‹") }
                    Text(monthLabel, style = MaterialTheme.typography.titleLarge)
                    OutlinedButton(
                        onClick = {
                            month = month.plusMonths(1)
                            selectedDate = month.atDay(1)
                        },
                        shape = CircleShape
                    ) { Text("›") }
                }

                Row(Modifier.fillMaxWidth()) {
                    listOf("L", "M", "X", "J", "V", "S", "D").forEach { day ->
                        Text(
                            day,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val offset = month.atDay(1).dayOfWeek.value - 1
                val cellCount = ((offset + month.lengthOfMonth() + 6) / 7) * 7
                repeat(cellCount / 7) { week ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { dayOfWeek ->
                            val dayNumber = week * 7 + dayOfWeek - offset + 1
                            if (dayNumber in 1..month.lengthOfMonth()) {
                                val date = month.atDay(dayNumber)
                                val hasSession = !sessionsByDate[date].isNullOrEmpty()
                                val isSelected = date == selectedDate
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clickable { selectedDate = date },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface,
                                        modifier = Modifier.size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                dayNumber.toString(),
                                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                                else MaterialTheme.colorScheme.onSurface,
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Box(
                                        Modifier
                                            .size(4.dp)
                                            .background(
                                                if (hasSession) MaterialTheme.colorScheme.secondary
                                                else MaterialTheme.colorScheme.surface,
                                                CircleShape
                                            )
                                    )
                                }
                            } else {
                                Spacer(Modifier.weight(1f).height(44.dp))
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                selectedDate.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale.forLanguageTag("es")))
                    .replaceFirstChar { it.titlecase(Locale.forLanguageTag("es")) },
                style = MaterialTheme.typography.titleLarge
            )
            if (selectedSessions.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        "Aún no hay sesiones terminadas este día.",
                        modifier = Modifier.padding(18.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                selectedSessions.forEach { session ->
                    val book = booksById[session.bookId]
                    val chapters = book?.chapters.orEmpty()
                    val chapterCount = ReadingAnalytics.completedChapterCount(session, chapters)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("L", color = MaterialTheme.colorScheme.onPrimaryContainer)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(book?.title ?: "Libro eliminado", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${formatDuration(session.accumulatedDurationMillis)} · " +
                                            "$chapterCount ${if (chapterCount == 1) "capítulo" else "capítulos"} terminados",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReadingStatisticsScreen(
    books: List<Book>,
    sessions: List<ReadingSession>,
    dailyGoalMinutes: Int,
    currentSession: ReadingSession?,
    onDailyGoalChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val zone = remember { ZoneId.systemDefault() }
    var goalDraft by remember(dailyGoalMinutes) { mutableFloatStateOf(dailyGoalMinutes.toFloat()) }
    var currentElapsed by remember { mutableStateOf(android.os.SystemClock.elapsedRealtime()) }
    LaunchedEffect(currentSession?.id, currentSession?.status) {
        while (currentSession?.status == ReadingSessionStatus.RUNNING) {
            currentElapsed = android.os.SystemClock.elapsedRealtime()
            kotlinx.coroutines.delay(1_000)
        }
    }

    val today = LocalDate.now(zone)
    val completedToday = ReadingAnalytics.completedDurationOn(sessions, today, zone)
    val activeToday = currentSession
        ?.takeIf {
            it.status == ReadingSessionStatus.RUNNING &&
                    Instant.ofEpochMilli(it.startedAtEpochMillis).atZone(zone).toLocalDate() == today
        }
        ?.durationMillisAt(currentElapsed) ?: 0L
    val todayDuration = completedToday + activeToday
    val totalDuration = sessions.sumOf { it.accumulatedDurationMillis }
    val pagesPerMinute = ReadingAnalytics.pagesPerMinute(sessions)
    val todayProgress = (todayDuration.toDouble() / (dailyGoalMinutes * 60_000.0)).toFloat().coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Tu lectura", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Pequeños avances que se convierten en grandes historias.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("OBJETIVO DE HOY", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(formatDuration(todayDuration), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("de $dailyGoalMinutes min", modifier = Modifier.padding(bottom = 5.dp), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                }
                LinearProgressIndicator(
                    progress = { todayProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)
                )
                Text(
                    if (todayDuration >= dailyGoalMinutes * 60_000L) "Objetivo diario alcanzado. ¡Buen trabajo!"
                    else "Te faltan ${formatDuration((dailyGoalMinutes * 60_000L - todayDuration).coerceAtLeast(0L))} para tu objetivo.",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Ritmo medio", if (pagesPerMinute > 0.0) "${String.format(Locale.forLanguageTag("es-ES"), "%.1f", pagesPerMinute)} pág/min" else "Aún sin datos", Modifier.weight(1f))
            StatCard("Tiempo total", formatDuration(totalDuration), Modifier.weight(1f))
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Tu meta diaria", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Elige cuánto tiempo quieres dedicar a leer cada día.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("${goalDraft.toInt()} minutos", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Slider(
                    value = goalDraft,
                    onValueChange = { goalDraft = (it / 5f).toInt() * 5f },
                    valueRange = 5f..600f,
                    steps = 118
                )
                Button(
                    onClick = { onDailyGoalChange(goalDraft.toInt()) },
                    enabled = goalDraft.toInt() != dailyGoalMinutes,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar objetivo") }
            }
        }

        Text("Progreso por libro", style = MaterialTheme.typography.titleLarge)
        if (books.isEmpty()) {
            Text("Cuando registres libros, aquí aparecerá su ritmo de lectura.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            books.forEach { book ->
                val bookSessions = sessions.filter { it.bookId == book.id }
                val bookRate = ReadingAnalytics.pagesPerMinute(bookSessions)
                val remaining = ReadingAnalytics.estimatedMinutesRemaining(book, sessions)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(book.title, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("${book.progressPercentage.toInt()}%", color = MaterialTheme.colorScheme.primary)
                        }
                        LinearProgressIndicator(
                            progress = { (book.progressPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = when {
                                remaining == 0L -> "Libro terminado"
                                bookRate <= 0.0 || remaining == null ->
                                    "Aún no hay sesiones suficientes para estimar el tiempo restante."
                                else -> "${String.format(Locale.forLanguageTag("es-ES"), "%.1f", bookRate)} pág/min · " +
                                        "aprox. ${formatDuration(remaining * 60_000L)} restantes"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        }
    }
}

private fun formatDuration(durationMillis: Long): String {
    val totalMinutes = (durationMillis.coerceAtLeast(0L) / 60_000L)
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return if (hours > 0L) "$hours h ${minutes} min" else "$minutes min"
}
