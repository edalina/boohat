package com.boohat.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.saveable.rememberSaveable
import com.boohat.app.data.MuscleMap
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo

@Composable
fun ProgressScreen(onOpen: (Long) -> Unit) {
    val app = rememberApp()
    val all by remember { app.dao.observeExercisesWithCounts() }.collectAsStateWithLifecycle(emptyList())
    var query by remember { mutableStateOf("") }
    val logged = all.filter { it.sessionCount > 0 }
    val shown = logged.filter { query.isBlank() || it.exercise.name.contains(query.trim(), ignoreCase = true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column {
                ScreenTitle("Progress")
                Text("Records and trends for every exercise you've logged.", color = TextLo)
            }
        }
        if (logged.isNotEmpty()) {
            item(key = "muscles") { MuscleReportCard() }
        }
        if (logged.isEmpty()) {
            item { EmptyCard("Nothing to chart yet", "Finish a workout and your exercises will appear here.") }
        } else {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    colors = bhTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        items(shown, key = { it.exercise.id }) { row ->
            Surface(
                color = Panel,
                shape = CardShape,
                modifier = Modifier.fillMaxWidth().clickable { onOpen(row.exercise.id) },
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(row.exercise.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${row.exercise.muscleGroup} · ${row.sessionCount} session${if (row.sessionCount == 1) "" else "s"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLo,
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextLo)
                }
            }
        }
    }
}

private enum class ReportPeriod(val label: String, val days: Int) { WEEK("Week", 7), MONTH("Month", 30) }

/** Points per muscle over the last 7 or 30 days, from ticked working sets in finished workouts. */
@Composable
private fun MuscleReportCard() {
    val app = rememberApp()
    var period by rememberSaveable { mutableStateOf(ReportPeriod.WEEK) }
    val since = remember(period) { System.currentTimeMillis() - period.days * 24L * 60 * 60 * 1000 }
    val sets by remember(since) { app.dao.observeWorkingSetsSince(since) }.collectAsStateWithLifecycle(emptyList())
    val workouts by remember(since) { app.dao.observeWorkoutCountSince(since) }.collectAsStateWithLifecycle(0)
    val points = remember(sets) { MuscleMap.points(sets.map { it.exercise to it.sets }) }
    val totalSets = sets.sumOf { it.sets }

    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Muscles worked", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                SingleChoiceSegmentedButtonRow {
                    ReportPeriod.entries.forEachIndexed { index, p ->
                        SegmentedButton(
                            selected = period == p,
                            onClick = { period = p },
                            shape = SegmentedButtonDefaults.itemShape(index, ReportPeriod.entries.size),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = Accent,
                                activeContentColor = Ink,
                                inactiveContainerColor = Panel,
                                inactiveContentColor = TextHi,
                                activeBorderColor = Accent,
                                inactiveBorderColor = Line,
                            ),
                            icon = {},
                        ) { Text(p.label) }
                    }
                }
            }
            Text(
                "Last ${period.days} days · $workouts workout${if (workouts == 1) "" else "s"} · $totalSets working set${if (totalSets == 1) "" else "s"}",
                style = MaterialTheme.typography.bodySmall,
                color = TextLo,
            )
            Spacer(Modifier.height(14.dp))
            if (points.isEmpty()) {
                Text("No workouts in the last ${period.days} days.", color = TextLo)
            } else {
                MuscleSummary(points, missingLabel = "Not trained")
            }
        }
    }
}
