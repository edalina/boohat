package com.boohat.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.R
import com.boohat.app.data.RoutineWithExercises
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.DarkPalette
import com.boohat.app.ui.theme.LocalBhPalette
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onOpenWorkout: () -> Unit, onEditRoutine: (Long) -> Unit, onOpenSettings: () -> Unit) {
    val app = rememberApp()
    val dao = app.dao
    val scope = rememberCoroutineScope()
    val routines by remember { dao.observeRoutines() }.collectAsStateWithLifecycle(emptyList())
    val active by remember { dao.observeActiveWorkout() }.collectAsStateWithLifecycle(null)

    // A start request that is waiting because another workout is still open.
    var pendingStart by remember { mutableStateOf<StartRequest?>(null) }
    var deleteTarget by remember { mutableStateOf<RoutineWithExercises?>(null) }

    fun start(routine: RoutineWithExercises?) {
        scope.launch {
            dao.startWorkout(routine?.routine?.name ?: defaultWorkoutName(), routine)
            onOpenWorkout()
        }
    }

    fun requestStart(routine: RoutineWithExercises?) {
        if (active != null) pendingStart = StartRequest(routine) else start(routine)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)) {
                BooHatLogo(Modifier.size(56.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    BooHatWordmark()
                    Text("Bones don't skip leg day.", style = MaterialTheme.typography.bodyMedium, color = TextLo)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextLo)
                }
            }
        }
        item {
            Button(
                onClick = { if (active != null) onOpenWorkout() else start(null) },
                shape = BhShape,
                contentPadding = PaddingValues(vertical = 16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (active != null) "RESUME WORKOUT" else "START EMPTY WORKOUT")
            }
        }
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 12.dp),
            ) {
                SectionLabel("My routines", Modifier.weight(1f))
                TextButton(onClick = { onEditRoutine(-1L) }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("NEW")
                }
            }
        }
        if (routines.isEmpty()) {
            item {
                EmptyCard(
                    title = "No routines yet",
                    body = "Save the workouts you repeat (Push day, Legs, Full body…) and start them in one tap.",
                )
            }
        }
        items(routines, key = { it.routine.id }) { routine ->
            RoutineCard(
                routine = routine,
                onStart = { requestStart(routine) },
                onEdit = { onEditRoutine(routine.routine.id) },
                onDelete = { deleteTarget = routine },
            )
        }
    }

    pendingStart?.let { request ->
        AlertDialog(
            onDismissRequest = { pendingStart = null },
            containerColor = Panel,
            title = { Text("Workout in progress") },
            text = { Text("Finish or discard your current workout before starting a new one.", color = TextLo) },
            confirmButton = {
                TextButton(onClick = {
                    pendingStart = null
                    onOpenWorkout()
                }) { Text("Resume", color = Accent) }
            },
            dismissButton = {
                TextButton(onClick = {
                    pendingStart = null
                    active?.let { current ->
                        app.restTimer.stop()
                        scope.launch {
                            app.write { deleteWorkout(current.id) }.join()
                            start(request.routine)
                        }
                    }
                }) { Text("Discard & start new", color = MaterialTheme.colorScheme.error) }
            },
        )
    }

    deleteTarget?.let { routine ->
        ConfirmDialog(
            title = "Delete routine?",
            text = "\"${routine.routine.name}\" will be removed. Your workout history stays.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = { app.write { deleteRoutine(routine.routine.id) } },
            onDismiss = { deleteTarget = null },
        )
    }
}

private class StartRequest(val routine: RoutineWithExercises?)

@Composable
private fun RoutineCard(
    routine: RoutineWithExercises,
    onStart: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val names = routine.exercises.sortedBy { it.item.position }.joinToString(", ") { it.exercise.name }

    Surface(
        color = Panel,
        shape = CardShape,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit),
    ) {
        Column(Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    routine.routine.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Routine options", tint = TextLo)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Edit") }, onClick = { menuOpen = false; onEdit() })
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { menuOpen = false; onDelete() },
                        )
                    }
                }
            }
            Text(
                text = names.ifEmpty { "No exercises" },
                style = MaterialTheme.typography.bodyMedium,
                color = TextLo,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 12.dp),
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onStart,
                shape = BhShape,
                border = BorderStroke(1.dp, Accent),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
                modifier = Modifier.fillMaxWidth().padding(end = 12.dp),
            ) {
                Text("START ROUTINE")
            }
        }
    }
}

/**
 * The app's skull-and-barbell mark, drawn from the launcher icon's own shapes (values/icon_paths.xml)
 * and cropped to the artwork. The barbell takes the chosen accent colour.
 */
@Composable
private fun BooHatLogo(modifier: Modifier = Modifier) {
    val palette = LocalBhPalette.current
    // The skull is cream, so on the light theme it sits on a dark tile, like the app icon.
    val onTile = !palette.isDark
    val tile = if (onTile) Modifier.clip(RoundedCornerShape(14.dp)).background(DarkPalette.ink) else Modifier
    val paths = listOf(
        stringResource(R.string.bh_icon_bar),
        stringResource(R.string.bh_icon_knurl),
        stringResource(R.string.bh_icon_plates),
        stringResource(R.string.bh_icon_cranium),
        stringResource(R.string.bh_icon_jaw),
        stringResource(R.string.bh_icon_crack),
    )
    val barbell = if (onTile) palette.accentBright else palette.accent
    val logo = remember(paths, barbell, onTile) { skullLogo(paths, barbell, margin = if (onTile) 8.5f else 0f) }
    Image(rememberVectorPainter(logo), contentDescription = "Boohat", modifier = modifier.then(tile))
}

/** Builds the mark on the 108-unit icon grid, showing only the 67 units around the artwork (plus [margin]). */
private fun skullLogo(paths: List<String>, barbell: Color, margin: Float): ImageVector {
    val (bar, knurl, plates, cranium, jaw, crack) = paths
    val ink = DarkPalette.ink
    val bone = Color(0xFFF3EEE6)
    val size = 67f + 2 * margin
    val origin = 20.5f - margin
    fun nodes(d: String) = PathParser().parsePathString(d).toNodes()
    return ImageVector.Builder("BooHatLogo", 56.dp, 56.dp, size, size)
        .addGroup(translationX = -origin, translationY = -origin)
        .addPath(nodes(bar), stroke = SolidColor(barbell), strokeLineWidth = 3f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        .addPath(nodes(knurl), fill = SolidColor(ink))
        .addPath(nodes(plates), fill = SolidColor(barbell))
        .addPath(nodes(cranium), fill = SolidColor(bone), pathFillType = PathFillType.EvenOdd)
        .addPath(nodes(jaw), fill = SolidColor(bone), pathFillType = PathFillType.EvenOdd)
        .addPath(nodes(crack), stroke = SolidColor(ink), strokeLineWidth = 0.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        .clearGroup()
        .build()
}

private operator fun <T> List<T>.component6(): T = this[5]
