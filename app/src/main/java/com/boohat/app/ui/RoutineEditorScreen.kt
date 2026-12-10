package com.boohat.app.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.boohat.app.data.ExerciseEntity
import com.boohat.app.data.MuscleMap
import com.boohat.app.data.RoutinePlanItem
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import com.boohat.app.ui.theme.WarmUp

private data class DraftItem(
    val uid: Long,
    val exercise: ExerciseEntity,
    val sets: Int,
    val warmups: Int,
    val restSeconds: Int? = null,
    val useLbs: Boolean = false,
)

/** Create a routine ([routineId] < 0) or edit an existing one. */
@Composable
fun RoutineEditorScreen(routineId: Long, onDone: () -> Unit) {
    val app = rememberApp()
    val isNew = routineId < 0
    var name by remember { mutableStateOf("") }
    val items = remember { mutableStateListOf<DraftItem>() }
    var nextUid by remember { mutableLongStateOf(0L) }
    var loaded by remember { mutableStateOf(isNew) }
    var showPicker by remember { mutableStateOf(false) }
    var replacingUid by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(routineId) {
        if (!isNew) {
            app.dao.getRoutine(routineId)?.let { routine ->
                name = routine.routine.name
                items.clear()
                routine.exercises.sortedBy { it.item.position }.forEach {
                    items.add(
                        DraftItem(nextUid++, it.exercise, it.item.targetSets, it.item.warmupSets, it.item.restSeconds, it.item.useLbs)
                    )
                }
            }
        }
        loaded = true
    }

    val canSave = loaded && name.isNotBlank() && items.isNotEmpty()

    fun save() {
        val trimmed = name.trim()
        val payload = items.map { RoutinePlanItem(it.exercise.id, it.sets, it.warmups, it.restSeconds, it.useLbs) }
        app.write { saveRoutine(if (isNew) null else routineId, trimmed, payload) }
        onDone()
    }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            BhTopBar(
                title = if (isNew) "New routine" else "Edit routine",
                onBack = onDone,
                actions = {
                    TextButton(onClick = ::save, enabled = canSave) {
                        Text("SAVE", color = if (canSave) Accent else TextLo)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 40) name = it },
                    label = { Text("Routine name") },
                    placeholder = { Text("e.g. Push day") },
                    singleLine = true,
                    colors = bhTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item { SectionLabel("Exercises", Modifier.padding(top = 8.dp)) }
            if (items.isEmpty()) {
                item {
                    Text(
                        "Add the exercises for this routine. You can set how many warm-up and working sets each one starts with.",
                        color = TextLo,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            itemsIndexed(items, key = { _, item -> item.uid }) { index, item ->
                DraftRow(
                    item = item,
                    canMoveUp = index > 0,
                    canMoveDown = index < items.lastIndex,
                    onMoveUp = { items.swap(index, index - 1) },
                    onMoveDown = { items.swap(index, index + 1) },
                    onSetsChange = { sets -> items[index] = item.copy(sets = sets) },
                    onWarmupsChange = { warmups -> items[index] = item.copy(warmups = warmups) },
                    defaultRestSeconds = app.restTimer.defaultSeconds,
                    onRestChange = { seconds -> items[index] = item.copy(restSeconds = seconds) },
                    onUnitToggle = { items[index] = item.copy(useLbs = !item.useLbs) },
                    showProgress = app.settings.progressiveOverload,
                    onProgressionChange = { min, max, inc ->
                        items[index] = item.copy(exercise = item.exercise.copy(repMin = min, repMax = max, incrementKg = inc))
                        app.write { updateExerciseProgression(item.exercise.id, min, max, inc) }
                    },
                    onReplace = { replacingUid = item.uid },
                    onRemove = { items.removeAt(index) },
                )
            }
            item {
                OutlinedButton(
                    onClick = { showPicker = true },
                    shape = BhShape,
                    border = BorderStroke(1.dp, Accent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("ADD EXERCISES")
                }
            }
            if (items.isNotEmpty()) {
                item(key = "muscles") {
                    val points = MuscleMap.points(items.map { it.exercise to it.sets })
                    Column {
                        SectionLabel("Muscles worked", Modifier.padding(top = 8.dp))
                        Text(
                            "1 point per working set for the main muscle, ½ for helpers.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLo,
                        )
                        Spacer(Modifier.height(8.dp))
                        Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                            MuscleSummary(points, Modifier.padding(16.dp), missingLabel = "Not worked")
                        }
                    }
                }
            }
        }
    }

    val replacingItem = replacingUid?.let { uid -> items.find { it.uid == uid } }
    if (replacingItem != null) {
        ExercisePicker(
            replacing = replacingItem.exercise,
            onDismiss = { replacingUid = null },
            onAdd = { picked ->
                val new = picked.firstOrNull()
                val index = items.indexOfFirst { it.uid == replacingItem.uid }
                // Same set counts, rest and unit; only the exercise changes.
                if (new != null && index >= 0) items[index] = replacingItem.copy(exercise = new)
                replacingUid = null
            },
        )
    }

    if (showPicker) {
        ExercisePicker(
            onDismiss = { showPicker = false },
            onAdd = { picked ->
                picked.forEach { items.add(DraftItem(nextUid++, it, sets = 3, warmups = 0, useLbs = app.settings.useLbs)) }
                showPicker = false
            },
        )
    }
}

private fun <T> MutableList<T>.swap(a: Int, b: Int) {
    val tmp = this[a]
    this[a] = this[b]
    this[b] = tmp
}

@Composable
private fun DraftRow(
    item: DraftItem,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onSetsChange: (Int) -> Unit,
    onWarmupsChange: (Int) -> Unit,
    defaultRestSeconds: Int,
    onRestChange: (Int?) -> Unit,
    onUnitToggle: () -> Unit,
    showProgress: Boolean,
    onProgressionChange: (repMin: Int, repMax: Int, incrementKg: Double?) -> Unit,
    onRemove: () -> Unit,
    onReplace: () -> Unit,
) {
    var restPickerOpen by remember { mutableStateOf(false) }
    var progressionOpen by remember { mutableStateOf(false) }
    if (progressionOpen) {
        ProgressionDialog(
            exercise = item.exercise,
            useLbs = item.useLbs,
            suggestion = null,
            onSave = onProgressionChange,
            onDismiss = { progressionOpen = false },
        )
    }
    if (restPickerOpen) {
        RestPickerDialog(
            exerciseName = item.exercise.name,
            current = item.restSeconds,
            defaultSeconds = defaultRestSeconds,
            onPick = onRestChange,
            onDismiss = { restPickerOpen = false },
        )
    }
    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
        ) {
            Column {
                SmallIcon(Icons.Rounded.KeyboardArrowUp, "Move up", enabled = canMoveUp, onClick = onMoveUp)
                SmallIcon(Icons.Rounded.KeyboardArrowDown, "Move down", enabled = canMoveDown, onClick = onMoveDown)
            }
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.exercise.name, style = MaterialTheme.typography.titleSmall)
                        Text(item.exercise.muscleGroup, style = MaterialTheme.typography.bodySmall, color = TextLo)
                    }
                    SmallIcon(Icons.Rounded.SwapHoriz, "Replace exercise", onClick = onReplace)
                    SmallIcon(Icons.Rounded.Close, "Remove exercise", onClick = onRemove)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Stepper(
                        value = item.warmups,
                        label = "warm-up",
                        color = WarmUp,
                        min = 0,
                        max = 5,
                        onChange = onWarmupsChange,
                        modifier = Modifier.weight(1f),
                    )
                    Stepper(
                        value = item.sets,
                        label = "sets",
                        color = TextHi,
                        min = 1,
                        max = 10,
                        onChange = onSetsChange,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RestChip(
                        seconds = item.restSeconds,
                        defaultSeconds = defaultRestSeconds,
                        onClick = { restPickerOpen = true },
                    )
                    if (item.exercise.tracksWeight) UnitChip(useLbs = item.useLbs, onToggle = onUnitToggle)
                }
                if (showProgress) {
                    Spacer(Modifier.height(6.dp))
                    ProgressChip(
                        exercise = item.exercise,
                        useLbs = item.useLbs,
                        suggestion = null,
                        planning = true,
                        onClick = { progressionOpen = true },
                    )
                }
            }
        }
    }
}

@Composable
private fun Stepper(
    value: Int,
    label: String,
    color: Color,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        SmallIcon(Icons.Rounded.Remove, "Fewer $label sets", enabled = value > min) { onChange(value - 1) }
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp)) {
            Text("$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = color)
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextLo)
        }
        SmallIcon(Icons.Rounded.Add, "More $label sets", enabled = value < max) { onChange(value + 1) }
    }
}

@Composable
private fun SmallIcon(
    icon: ImageVector,
    description: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(4.dp))
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Icon(
            icon,
            contentDescription = description,
            tint = if (enabled) TextHi else TextLo.copy(alpha = 0.35f),
            modifier = Modifier.size(20.dp),
        )
    }
}
