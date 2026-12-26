@file:OptIn(ExperimentalMaterial3Api::class)

package com.boohat.app.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.data.ExerciseGuides
import com.boohat.app.data.ExerciseSetRecord
import com.boohat.app.ui.drawings.previews
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import com.boohat.app.ui.theme.Accent
import java.util.Locale

/** Estimated one-rep max (Epley formula). */
fun estimatedOneRepMax(weight: Double?, reps: Int?): Double {
    if (weight == null || reps == null || weight <= 0.0 || reps <= 0) return 0.0
    return if (reps == 1) weight else weight * (1 + reps / 30.0)
}

private class Session(val startedAt: Long, val sets: List<ExerciseSetRecord>) {
    val heaviest = sets.maxOf { it.weight ?: 0.0 }
    val bestE1rm = sets.maxOf { estimatedOneRepMax(it.weight, it.reps) }
    val volume = sets.sumOf { (it.weight ?: 0.0) * (it.reps ?: 0) }
    val mostReps = sets.maxOf { it.reps ?: 0 }
}

private enum class Metric(val label: String) {
    E1RM("Est. 1RM"),
    HEAVIEST("Heaviest"),
    VOLUME("Volume"),
    REPS("Best reps"),
}

@Composable
fun ExerciseDetailScreen(exerciseId: Long, onBack: () -> Unit) {
    val app = rememberApp()
    val exercise by remember(exerciseId) { app.dao.observeExercise(exerciseId) }.collectAsStateWithLifecycle(null)
    val loaded by remember(exerciseId) { app.dao.observeExerciseRecords(exerciseId) }
        .collectAsStateWithLifecycle(null)
    val records = loaded.orEmpty()

    val sessions = remember(records) {
        records.groupBy { it.workoutId }.values.map { Session(it.first().startedAt, it) }
    }
    val usesWeight = sessions.any { it.heaviest > 0.0 }
    // Show records in the unit this exercise was last logged in.
    val lbs = records.lastOrNull()?.useLbs ?: Units.lbs
    // The guide starts open until there are records to show; after a tap, it stays as you left it.
    var guideToggled by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val guideOpen = guideToggled ?: (loaded?.isEmpty() == true)
    var metric by remember(usesWeight) { mutableStateOf(if (usesWeight) Metric.E1RM else Metric.REPS) }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar(title = exercise?.name ?: "", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(exercise?.muscleGroup ?: "", color = TextLo)
            }
            exercise?.let { ex ->
                if (ex.name in previews) {
                    item(key = "preview") {
                        Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                            ExercisePreview(ex, Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp))
                        }
                    }
                }
                ExerciseGuides.of(ex.name)?.let { guide ->
                    item(key = "guide") { GuideCard(guide, guideOpen, onToggle = { guideToggled = !guideOpen }) }
                }
            }
            if (loaded == null) {
                // Still loading: don't flash "No sets logged yet".
            } else if (sessions.isEmpty()) {
                item { EmptyCard("No sets logged yet", "Finish a workout with this exercise to see records.") }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("Heaviest", kg(sessions.maxOf { it.heaviest }, lbs), Modifier.weight(1f))
                            StatTile("Best est. 1RM", kg(sessions.maxOf { it.bestE1rm }, lbs), Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatTile("Most reps", "${sessions.maxOf { it.mostReps }}", Modifier.weight(1f))
                            StatTile("Best session", formatVolume(sessions.maxOf { it.volume }, lbs), Modifier.weight(1f))
                        }
                    }
                }
                item {
                    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(vertical = 12.dp)) {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                items(Metric.entries.toList()) { m ->
                                    FilterChip(
                                        selected = metric == m,
                                        onClick = { metric = m },
                                        label = { Text(m.label) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Panel,
                                            labelColor = TextHi,
                                            selectedContainerColor = Accent,
                                            selectedLabelColor = Ink,
                                        ),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            val values = sessions.map {
                                when (metric) {
                                    Metric.E1RM -> it.bestE1rm
                                    Metric.HEAVIEST -> it.heaviest
                                    Metric.VOLUME -> it.volume
                                    Metric.REPS -> it.mostReps.toDouble()
                                }
                            }
                            LineChart(
                                values = values,
                                labelFor = { v -> if (metric == Metric.REPS) "%.0f".format(v) else compactKg(v, lbs) },
                                modifier = Modifier.fillMaxWidth().height(180.dp).padding(horizontal = 12.dp),
                            )
                            Row(Modifier.fillMaxWidth().padding(start = 56.dp, end = 12.dp, top = 4.dp)) {
                                Text(formatShortDate(sessions.first().startedAt), style = MaterialTheme.typography.labelSmall, color = TextLo, modifier = Modifier.weight(1f))
                                if (sessions.size > 1) {
                                    Text(formatShortDate(sessions.last().startedAt), style = MaterialTheme.typography.labelSmall, color = TextLo)
                                }
                            }
                        }
                    }
                }
                item { SectionLabel("History", Modifier.padding(top = 8.dp)) }
                items(sessions.reversed()) { session ->
                    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp)) {
                            Text(formatDay(session.startedAt), style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                session.sets.joinToString("   ") { formatSetShort(it.weight, it.reps, lbs) },
                                color = TextLo,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun kg(value: Double, lbs: Boolean): String =
    if (value <= 0.0) "—" else "${formatNumber(roundToHalf(toDisplay(value, lbs)))} ${unitLabel(lbs)}"

private fun compactKg(value: Double, lbs: Boolean): String =
    toDisplay(value, lbs).let { v -> if (v >= 10_000) "%.0fk".format(Locale.US, v / 1000) else formatNumber(roundToHalf(v)) }

private fun roundToHalf(value: Double): Double = Math.round(value * 2) / 2.0
