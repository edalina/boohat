package com.boohat.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.data.WorkoutSummary
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun HistoryScreen(onOpen: (Long) -> Unit) {
    val app = rememberApp()
    val history by remember { app.dao.observeHistory() }.collectAsStateWithLifecycle(emptyList())
    val weekStart = remember {
        LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val thisWeek = history.count { it.startedAt >= weekStart }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle("History", Modifier.weight(1f))
                CsvImportButton()
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("This week", "$thisWeek", Modifier.weight(1f))
                StatTile("All time", "${history.size}", Modifier.weight(1f))
            }
        }
        if (history.isEmpty()) {
            item {
                EmptyCard(
                    "No workouts yet",
                    "Finished workouts show up here. Coming from another app? Tap IMPORT to bring in a CSV export, e.g. from Hevy.",
                )
            }
        }
        items(history, key = { it.id }) { summary ->
            HistoryCard(summary, onClick = { onOpen(summary.id) })
        }
    }
}

@Composable
private fun HistoryCard(summary: WorkoutSummary, onClick: () -> Unit) {
    Surface(
        color = Panel,
        shape = CardShape,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(summary.name, style = MaterialTheme.typography.titleMedium)
            Text(formatDateTime(summary.startedAt), style = MaterialTheme.typography.bodySmall, color = TextLo)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                MiniStat("Time", formatDuration((summary.endedAt ?: summary.startedAt) - summary.startedAt))
                MiniStat("Volume", formatVolume(summary.volume))
                MiniStat("Sets", "${summary.setCount}")
                MiniStat("Exercises", "${summary.exerciseCount}")
            }
        }
    }
}

@Composable
fun MiniStat(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextLo)
        Text(value, style = MaterialTheme.typography.titleSmall, color = Accent)
    }
}
