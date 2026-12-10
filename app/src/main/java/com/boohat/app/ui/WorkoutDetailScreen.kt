package com.boohat.app.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.data.RoutinePlanItem
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo
import com.boohat.app.ui.theme.WarmUp

@Composable
fun WorkoutDetailScreen(
    workoutId: Long,
    onBack: () -> Unit,
    onOpenExercise: (Long) -> Unit,
    justFinished: Boolean = false,
    onShare: (Long) -> Unit = {},
) {
    val app = rememberApp()
    val context = LocalContext.current
    val data by remember(workoutId) { app.dao.observeWorkout(workoutId) }.collectAsStateWithLifecycle(null)
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val recordCount by produceState(0, data?.workout?.id, data?.workout?.endedAt) {
        val w = data ?: return@produceState
        value = app.dao.recordsFor(w).sumOf { it.records.size }
    }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BhTopBar(
                title = "Workout",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onShare(workoutId) }) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share workout")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Workout options")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Save as routine") },
                                onClick = {
                                    menuOpen = false
                                    data?.let { w ->
                                        val items = w.exercises
                                            .sortedBy { it.item.position }
                                            .map { ex ->
                                                RoutinePlanItem(
                                                    exerciseId = ex.item.exerciseId,
                                                    sets = ex.sets.count { !it.isWarmup }.coerceAtLeast(1),
                                                    warmupSets = ex.sets.count { it.isWarmup },
                                                    restSeconds = ex.item.restSeconds,
                                                    useLbs = ex.item.useLbs,
                                                )
                                            }
                                        app.write { saveRoutine(null, w.workout.name, items) }
                                        Toast.makeText(context, "Saved as routine", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Delete workout", color = MaterialTheme.colorScheme.error) },
                                onClick = {
                                    menuOpen = false
                                    confirmDelete = true
                                },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        val w = data ?: return@Scaffold
        val exercises = w.exercises.sortedBy { it.item.position }
        val workingSets = exercises.flatMap { it.sets }.filter { !it.isWarmup }
        val volume = workingSets.sumOf { (it.weight ?: 0.0) * (it.reps ?: 0) }

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (justFinished) {
                item { FinishedBanner(recordCount) { onShare(workoutId) } }
            }
            item {
                Column {
                    Text(w.workout.name, style = MaterialTheme.typography.headlineSmall)
                    Text(formatDateTime(w.workout.startedAt), color = TextLo)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        MiniStat("Time", formatDuration((w.workout.endedAt ?: w.workout.startedAt) - w.workout.startedAt))
                        MiniStat("Volume", formatVolume(volume))
                        MiniStat("Sets", "${workingSets.size}")
                    }
                }
            }
            items(exercises, key = { it.item.id }) { ex ->
                Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            ex.exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = Accent,
                            modifier = Modifier.clickable { onOpenExercise(ex.exercise.id) },
                        )
                        Spacer(Modifier.height(6.dp))
                        var working = 0
                        ex.sets.sortedBy { it.position }.forEach { set ->
                            Row(Modifier.padding(vertical = 2.dp)) {
                                if (set.isWarmup) {
                                    Text("W", color = WarmUp, modifier = Modifier.width(28.dp))
                                    Text(formatSetLong(set.weight, set.reps, ex.item.useLbs), color = TextLo)
                                } else {
                                    working++
                                    Text("$working", color = TextLo, modifier = Modifier.width(28.dp))
                                    Text(formatSetLong(set.weight, set.reps, ex.item.useLbs))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete workout?",
            text = "It will be removed from your history and progress. This can't be undone.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = {
                onBack()
                app.write { deleteWorkout(workoutId) }
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** Shown right after finishing a workout: a nudge to make a share card, with the records count. */
@Composable
private fun FinishedBanner(recordCount: Int, onShare: () -> Unit) {
    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Accent)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Workout done!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    when (recordCount) {
                        0 -> "Make a picture of it to share"
                        1 -> "1 new record. Show it off?"
                        else -> "$recordCount new records. Show them off?"
                    },
                    color = TextLo,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Button(onClick = onShare) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share")
            }
        }
    }
}
