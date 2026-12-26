@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)

package com.boohat.app.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.RestTimer
import com.boohat.app.data.WorkoutExerciseWithSets
import com.boohat.app.data.WorkoutSetEntity
import com.boohat.app.data.Suggestion
import com.boohat.app.data.SetTarget
import com.boohat.app.data.Progression
import com.boohat.app.data.LoggedSet
import com.boohat.app.data.WorkoutWithExercises
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import com.boohat.app.ui.theme.WarmUp
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.math.ceil

private sealed interface Load {
    data object Loading : Load
    data object Missing : Load
    data class Ready(val workout: WorkoutWithExercises) : Load
}

@Composable
fun ActiveWorkoutScreen(onClose: () -> Unit, onFinished: (Long) -> Unit) {
    val app = rememberApp()
    val dao = app.dao
    val state by remember {
        dao.observeActiveWorkoutId().flatMapLatest<Long?, Load> { id ->
            if (id == null) {
                flowOf(Load.Missing)
            } else {
                dao.observeWorkout(id).map { w -> if (w == null) Load.Missing else Load.Ready(w) }
            }
        }
    }.collectAsStateWithLifecycle(Load.Loading)

    // Set while we finish/discard, so the "workout disappeared" check below doesn't also navigate.
    var leaving by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        if (state is Load.Missing && !leaving) onClose()
    }

    val ready = state as? Load.Ready
    if (ready == null) {
        Box(Modifier.fillMaxSize())
        return
    }
    val workoutId = ready.workout.workout.id

    ActiveWorkoutContent(
        data = ready.workout,
        onClose = onClose,
        onFinish = {
            leaving = true
            app.restTimer.stop()
            app.appScope.launch {
                app.write { finishWorkout(workoutId) }.join()
                onFinished(workoutId)
            }
        },
        onDiscard = {
            leaving = true
            app.restTimer.stop()
            app.write { deleteWorkout(workoutId) }
            onClose()
        },
    )
}

@Composable
private fun ActiveWorkoutContent(
    data: WorkoutWithExercises,
    onClose: () -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    val app = rememberApp()
    val dao = app.dao
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()

    // Optional (Settings): keep the screen awake while this screen is open.
    val view = LocalView.current
    val keepAwake = app.settings.keepScreenOn
    DisposableEffect(view, keepAwake) {
        view.keepScreenOn = keepAwake
        onDispose { view.keepScreenOn = false }
    }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val exercises = remember(data) {
        data.exercises
            .sortedBy { it.item.position }
            .map { it.copy(sets = it.sets.sortedBy { s -> s.position }) }
    }
    val exerciseIds = exercises.map { it.item.exerciseId }.distinct()
    val previous by produceState(emptyMap<Long, List<WorkoutSetEntity>>(), exerciseIds) {
        value = exerciseIds.associateWith { dao.previousSets(it) }
    }
    // Progressive overload: the last few sessions of each exercise, and today's suggestion from them.
    val recent by produceState(emptyMap<Long, List<List<LoggedSet>>>(), exerciseIds) {
        value = exerciseIds.associateWith { dao.recentSessions(it) }
    }
    val overloadOn = app.settings.progressiveOverload
    val suggestions = remember(exercises, recent, overloadOn) {
        if (!overloadOn) emptyMap() else exercises.associate { ex ->
            ex.item.id to Progression.suggest(
                sessions = recent[ex.item.exerciseId].orEmpty(),
                tracksWeight = ex.exercise.tracksWeight,
                repMin = ex.exercise.repMin,
                repMax = ex.exercise.repMax,
                incrementKg = incrementKg(ex.exercise, ex.item.useLbs),
            )
        }
    }
    // Labels ("W", 1, 2…), last-time values and targets, worked out once per data change, not on every frame.
    val rowsByExercise = remember(exercises, previous, suggestions) {
        exercises.associate { ex ->
            ex.item.id to labelSets(ex.sets, previous[ex.item.exerciseId].orEmpty(), suggestions[ex.item.id])
        }
    }
    // Position of each set row in the LazyColumn below. Keep in step with the items it emits:
    // stats row, [empty card], then per exercise: header, column labels, set rows, add buttons.
    val listIndexOfSet = remember(exercises) {
        buildMap {
            var index = 1 + if (exercises.isEmpty()) 1 else 0
            exercises.forEach { ex ->
                index += 2
                ex.sets.forEach { put(it.id, index++) }
                index += 1
            }
        }
    }
    val setOrder = remember(exercises) { exercises.flatMap { it.sets } }

    /** After a set is ticked, bring the next unticked set into view if it's near or below the bottom edge. */
    fun revealNextSet(tickedId: Long) {
        val after = setOrder.dropWhile { it.id != tickedId }.drop(1)
        val next = after.firstOrNull { !it.done } ?: return
        val target = listIndexOfSet[next.id] ?: return
        scope.launch {
            // Wait two frames so the rest-timer bar has appeared and the list has its new height.
            withFrameNanos { }
            withFrameNanos { }
            val info = listState.layoutInfo
            val margin = with(density) { 24.dp.roundToPx() }
            val visible = info.visibleItemsInfo.firstOrNull { it.index == target }
            if (visible != null) {
                val overflow = visible.offset + visible.size - (info.viewportEndOffset - margin)
                if (overflow > 0) listState.animateScrollBy(overflow.toFloat())
            } else if (target > (info.visibleItemsInfo.lastOrNull()?.index ?: 0)) {
                // Below the screen: scroll so the next set sits a few rows from the top.
                listState.animateScrollToItem((target - 3).coerceAtLeast(0))
            }
        }
    }

    val allSets = exercises.flatMap { it.sets }
    val doneSets = allSets.filter { it.done }
    // Warm-ups are logged, but the totals only count working sets.
    val workingSets = allSets.filter { !it.isWarmup }
    val doneWorking = workingSets.filter { it.done }
    val volume = doneWorking.sumOf { (it.weight ?: 0.0) * (it.reps ?: 0) }

    var showFinish by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var replacing by remember { mutableStateOf<WorkoutExerciseWithSets?>(null) }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimise workout")
                    }
                },
                title = {
                    Column {
                        Text(
                            data.workout.name,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        ElapsedText(data.workout.startedAt)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            showFinish = true
                        },
                        shape = BhShape,
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        modifier = Modifier.padding(end = 8.dp),
                    ) { Text("FINISH") }
                },
                colors = bhTopBarColors(),
            )
        },
        bottomBar = { RestTimerBar(app.restTimer) },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            item(contentType = "stats") {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    StatTile("Volume", formatVolume(volume), Modifier.weight(1f))
                    StatTile("Sets", "${doneWorking.size} / ${workingSets.size}", Modifier.weight(1f))
                }
            }

            if (exercises.isEmpty()) {
                item {
                    Box(Modifier.padding(16.dp)) {
                        EmptyCard("Empty workout", "Add your first exercise to start logging sets.")
                    }
                }
            }

            exercises.forEach { ex ->
                item(key = "ex-${ex.item.id}", contentType = "exercise") {
                    ExerciseHeader(
                        ex = ex,
                        defaultRestSeconds = app.restTimer.defaultSeconds,
                        onRestChange = { seconds -> app.write { updateWorkoutExerciseRest(ex.item.id, seconds) } },
                        onUnitToggle = { app.write { updateWorkoutExerciseUnit(ex.item.id, !ex.item.useLbs) } },
                        showProgress = overloadOn,
                        suggestion = suggestions[ex.item.id],
                        onProgressionChange = { min, max, inc ->
                            app.write { updateExerciseProgression(ex.exercise.id, min, max, inc) }
                        },
                        onReplace = { replacing = ex },
                        onRemove = { app.write { deleteWorkoutExercise(ex.item.id) } },
                    )
                }
                item(key = "hdr-${ex.item.id}", contentType = "columns") {
                    SetHeaderRow(useLbs = ex.item.useLbs, tracksWeight = ex.exercise.tracksWeight)
                }
                val rows = rowsByExercise[ex.item.id].orEmpty()
                items(rows, key = { "set-${it.set.id}" }, contentType = { "set" }) { row ->
                    val set = row.set
                    val prev = row.prev
                    SetRow(
                        label = row.label,
                        useLbs = ex.item.useLbs,
                        tracksWeight = ex.exercise.tracksWeight,
                        set = set,
                        target = row.target,
                        prev = prev,
                        onToggleWarmup = { app.write { updateSetWarmup(set.id, !set.isWarmup) } },
                        onWeight = { w -> app.write { updateSetWeight(set.id, w) } },
                        onReps = { r -> app.write { updateSetReps(set.id, r) } },
                        onToggle = { typedWeight, typedReps ->
                            focusManager.clearFocus()
                            if (set.done) {
                                app.write { updateSetDone(set.id, false, typedWeight, typedReps) }
                            } else {
                                val w = if (ex.exercise.tracksWeight) typedWeight ?: row.target?.weightKg ?: prev?.weight else null
                                val r = typedReps ?: row.target?.reps ?: prev?.reps
                                if (r == null || r <= 0) {
                                    Toast.makeText(context, "Enter reps first", Toast.LENGTH_SHORT).show()
                                } else {
                                    app.write { updateSetDone(set.id, true, w, r) }
                                    app.restTimer.start(ex.item.restSeconds)
                                    if (app.settings.autoScroll) revealNextSet(set.id)
                                }
                            }
                        },
                        onDelete = { app.write { deleteSet(set.id) } },
                    )
                }
                item(key = "add-${ex.item.id}", contentType = "add") {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                        TextButton(
                            onClick = { app.write { addWarmupSet(ex.item.id) } },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = WarmUp)
                            Spacer(Modifier.width(4.dp))
                            Text("WARM-UP", color = WarmUp)
                        }
                        TextButton(
                            onClick = { app.write { addSet(ex.item.id) } },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = TextHi)
                            Spacer(Modifier.width(4.dp))
                            Text("ADD SET", color = TextHi)
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(16.dp)) {
                    OutlinedButton(
                        onClick = { showPicker = true },
                        shape = BhShape,
                        border = BorderStroke(1.dp, Accent),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
                        contentPadding = PaddingValues(vertical = 14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("ADD EXERCISE")
                    }
                    Spacer(Modifier.height(8.dp))
                    TextButton(onClick = { showDiscard = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("DISCARD WORKOUT", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showPicker) {
        ExercisePicker(
            onDismiss = { showPicker = false },
            onAdd = { picked ->
                showPicker = false
                app.write { addExercisesToWorkout(data.workout.id, picked.map { it.id }, app.settings.useLbs) }
            },
        )
    }

    replacing?.let { old ->
        ExercisePicker(
            replacing = old.exercise,
            onDismiss = { replacing = null },
            onAdd = { picked ->
                replacing = null
                picked.firstOrNull()?.let { new -> app.write { replaceWorkoutExercise(old.item.id, new.id) } }
            },
        )
    }

    if (showFinish) {
        if (doneSets.isEmpty()) {
            AlertDialog(
                onDismissRequest = { showFinish = false },
                containerColor = Panel,
                title = { Text("Nothing logged yet") },
                text = { Text("Tick at least one set before finishing, or discard this workout.", color = TextLo) },
                confirmButton = { TextButton(onClick = { showFinish = false }) { Text("OK", color = Accent) } },
            )
        } else {
            val unticked = allSets.size - doneSets.size
            ConfirmDialog(
                title = "Finish workout?",
                text = if (unticked > 0) {
                    "$unticked unticked set${if (unticked == 1) "" else "s"} will be removed."
                } else {
                    "Nice work. This will be saved to your history."
                },
                confirmLabel = "Finish",
                onConfirm = onFinish,
                onDismiss = { showFinish = false },
            )
        }
    }

    if (showDiscard) {
        ConfirmDialog(
            title = "Discard workout?",
            text = "Everything logged in this workout will be deleted.",
            confirmLabel = "Discard",
            destructive = true,
            onConfirm = onDiscard,
            onDismiss = { showDiscard = false },
        )
    }
}

@Composable
private fun ExerciseHeader(
    ex: WorkoutExerciseWithSets,
    defaultRestSeconds: Int,
    onRestChange: (Int?) -> Unit,
    onUnitToggle: () -> Unit,
    showProgress: Boolean,
    suggestion: Suggestion?,
    onProgressionChange: (repMin: Int, repMax: Int, incrementKg: Double?) -> Unit,
    onRemove: () -> Unit,
    onReplace: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var restPickerOpen by remember { mutableStateOf(false) }
    var progressionOpen by remember { mutableStateOf(false) }
    var howToOpen by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                ex.exercise.name,
                style = MaterialTheme.typography.titleMedium,
                color = Accent,
            )
            Spacer(Modifier.height(4.dp))
            // Wraps when the phone's text size is large.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RestChip(
                    seconds = ex.item.restSeconds,
                    defaultSeconds = defaultRestSeconds,
                    onClick = { restPickerOpen = true },
                )
                if (ex.exercise.tracksWeight) UnitChip(useLbs = ex.item.useLbs, onToggle = onUnitToggle)
                if (hasHowTo(ex.exercise.name)) HowToChip(onClick = { howToOpen = true })
            }
            if (showProgress) {
                Spacer(Modifier.height(6.dp))
                ProgressChip(
                    exercise = ex.exercise,
                    useLbs = ex.item.useLbs,
                    suggestion = suggestion,
                    onClick = { progressionOpen = true },
                )
            }
        }
        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Rounded.MoreVert, contentDescription = "Exercise options", tint = TextLo)
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text("Replace exercise") },
                    onClick = { menuOpen = false; onReplace() },
                )
                DropdownMenuItem(
                    text = { Text("Remove exercise", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; onRemove() },
                )
            }
        }
    }
    if (howToOpen) HowToSheet(ex.exercise, onDismiss = { howToOpen = false })
    if (progressionOpen) {
        ProgressionDialog(
            exercise = ex.exercise,
            useLbs = ex.item.useLbs,
            suggestion = suggestion,
            onSave = onProgressionChange,
            onDismiss = { progressionOpen = false },
        )
    }
    if (restPickerOpen) {
        RestPickerDialog(
            exerciseName = ex.exercise.name,
            current = ex.item.restSeconds,
            defaultSeconds = defaultRestSeconds,
            onPick = onRestChange,
            onDismiss = { restPickerOpen = false },
        )
    }
}

private val SetColWidth = 40.dp
private val WeightColWidth = 72.dp
private val RepsColWidth = 56.dp
private val CheckColWidth = 38.dp

@Composable
private fun SetHeaderRow(useLbs: Boolean, tracksWeight: Boolean) {
    val style = MaterialTheme.typography.labelSmall
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Text("SET", style = style, color = TextLo, modifier = Modifier.width(SetColWidth))
        Text("PREVIOUS", style = style, color = TextLo, modifier = Modifier.weight(1f))
        Text(
            if (tracksWeight) unitLabel(useLbs).uppercase() else "",
            style = style,
            color = TextLo,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(WeightColWidth),
        )
        Spacer(Modifier.width(8.dp))
        Text("REPS", style = style, color = TextLo, textAlign = TextAlign.Center, modifier = Modifier.width(RepsColWidth))
        Spacer(Modifier.width(8.dp))
        Spacer(Modifier.width(CheckColWidth))
    }
}

/** The workout clock. Lives in its own small composable so its 1-second tick only redraws this text. */
@Composable
private fun ElapsedText(startedAt: Long) {
    val now = rememberNow()
    Text(
        formatElapsed(now - startedAt),
        style = MaterialTheme.typography.labelLarge,
        color = Accent,
    )
}

private class LabelledSet(
    val set: WorkoutSetEntity,
    val label: String,
    val prev: WorkoutSetEntity?,
    /** Progressive overload target (working sets only). */
    val target: SetTarget? = null,
)

/**
 * Warm-ups show as "W" and working sets are numbered 1, 2, 3… skipping warm-ups.
 * "Previous" is matched within the same kind: 1st warm-up ↔ last time's 1st warm-up, and so on.
 */
private fun labelSets(
    sets: List<WorkoutSetEntity>,
    previous: List<WorkoutSetEntity>,
    suggestion: Suggestion?,
): List<LabelledSet> {
    val prevWarmups = previous.filter { it.isWarmup }
    val prevWorking = previous.filter { !it.isWarmup }
    var warmupIndex = 0
    var workingIndex = 0
    return sets.map { set ->
        if (set.isWarmup) {
            LabelledSet(set, "W", prevWarmups.getOrNull(warmupIndex++))
        } else {
            workingIndex++
            LabelledSet(set, "$workingIndex", prevWorking.getOrNull(workingIndex - 1), suggestion?.forSet(workingIndex - 1))
        }
    }
}

@Composable
private fun SetRow(
    label: String,
    useLbs: Boolean,
    tracksWeight: Boolean,
    /** Progressive overload target, shown as the grey hint and used if the boxes are left empty. */
    target: SetTarget?,
    set: WorkoutSetEntity,
    prev: WorkoutSetEntity?,
    onToggleWarmup: () -> Unit,
    onWeight: (Double?) -> Unit,
    onReps: (Int?) -> Unit,
    onToggle: (typedWeight: Double?, typedReps: Int?) -> Unit,
    onDelete: () -> Unit,
) {
    var weightText by remember(set.id) { mutableStateOf(formatWeight(set.weight, useLbs)) }
    var repsText by remember(set.id) { mutableStateOf(set.reps?.toString() ?: "") }
    var weightFocused by remember { mutableStateOf(false) }
    var repsFocused by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    // Pick up values written from elsewhere (e.g. ticking a set fills it from last time),
    // but never fight the user while they're typing in the field.
    LaunchedEffect(set.weight, weightFocused, useLbs) {
        if (!weightFocused && !sameWeight(fromDisplay(weightText.toDoubleOrNull(), useLbs), set.weight)) {
            weightText = formatWeight(set.weight, useLbs)
        }
    }
    LaunchedEffect(set.reps, repsFocused) {
        if (!repsFocused && repsText.toIntOrNull() != set.reps) repsText = set.reps?.toString() ?: ""
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(if (set.done) Accent.copy(alpha = 0.10f) else Ink)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Box(Modifier.width(SetColWidth)) {
            Text(
                label,
                fontWeight = FontWeight.Bold,
                color = when {
                    set.isWarmup -> WarmUp
                    set.done -> Accent
                    else -> TextHi
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { menuOpen = true }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                DropdownMenuItem(
                    text = { Text(if (set.isWarmup) "Make working set" else "Make warm-up set") },
                    onClick = { menuOpen = false; onToggleWarmup() },
                )
                DropdownMenuItem(
                    text = { Text("Delete set", color = MaterialTheme.colorScheme.error) },
                    onClick = { menuOpen = false; onDelete() },
                )
            }
        }
        Text(
            prev?.let { if (tracksWeight) formatSetShort(it.weight, it.reps, useLbs) else "${it.reps ?: 0} reps" } ?: "—",
            style = MaterialTheme.typography.bodyMedium,
            color = TextLo,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        if (tracksWeight) {
            CompactNumberField(
                value = weightText,
                onValueChange = { input ->
                    sanitizeDecimal(input)?.let { clean ->
                        weightText = clean
                        onWeight(fromDisplay(clean.toDoubleOrNull(), useLbs))
                    }
                },
                placeholder = (target?.weightKg ?: prev?.weight)?.let { formatWeight(it, useLbs) } ?: "",
                decimal = true,
                modifier = Modifier
                    .width(WeightColWidth)
                    .onFocusChanged { weightFocused = it.isFocused },
            )
        } else {
            Spacer(Modifier.width(WeightColWidth))
        }
        Spacer(Modifier.width(8.dp))
        CompactNumberField(
            value = repsText,
            onValueChange = { input ->
                sanitizeInt(input)?.let { clean ->
                    repsText = clean
                    onReps(clean.toIntOrNull())
                }
            },
            placeholder = (target?.reps ?: prev?.reps)?.toString() ?: "",
            decimal = false,
            modifier = Modifier
                .width(RepsColWidth)
                .onFocusChanged { repsFocused = it.isFocused },
        )
        Spacer(Modifier.width(8.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(CheckColWidth)
                .clip(RoundedCornerShape(4.dp))
                .background(if (set.done) Accent else Panel2)
                .clickable {
                    val typedWeight = if (tracksWeight) fromDisplay(weightText.toDoubleOrNull(), useLbs) else null
                    onToggle(typedWeight, repsText.toIntOrNull())
                },
        ) {
            Icon(
                Icons.Rounded.Check,
                contentDescription = if (set.done) "Mark set not done" else "Mark set done",
                tint = if (set.done) Ink else TextLo,
            )
        }
    }
}

@Composable
private fun RestTimerBar(timer: RestTimer) {
    val end = timer.endAt ?: return
    val now = rememberNow(200L)
    val remainingMs = (end - now).coerceAtLeast(0L)
    val totalMs = (timer.totalSeconds * 1000f).coerceAtLeast(1f)
    val secondsLeft = ceil(remainingMs / 1000.0).toInt()

    Surface(color = Panel) {
        Column {
            LinearProgressIndicator(
                progress = { (remainingMs / totalMs).coerceIn(0f, 1f) },
                color = Accent,
                trackColor = Panel2,
                modifier = Modifier.fillMaxWidth().height(4.dp),
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    SectionLabel("Rest")
                    Text(formatClock(secondsLeft), style = MaterialTheme.typography.headlineSmall, color = Accent)
                }
                TimerButton("−15") { timer.adjust(-15) }
                Spacer(Modifier.width(8.dp))
                TimerButton("+15") { timer.adjust(15) }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { timer.stop() },
                    shape = BhShape,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) { Text("SKIP") }
            }
        }
    }
}

@Composable
private fun TimerButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = BhShape,
        border = BorderStroke(1.dp, TextLo),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextHi),
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) { Text(label) }
}

/** True when two stored kg weights are the same to within rounding from a lb conversion. */
private fun sameWeight(a: Double?, b: Double?): Boolean =
    if (a == null || b == null) a == b else kotlin.math.abs(a - b) < 0.001
