@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.boohat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.data.DefaultExercises
import com.boohat.app.data.ExerciseEntity
import com.boohat.app.data.SimilarExercises
import androidx.compose.ui.text.style.TextOverflow
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo

/**
 * Full-screen multi-select list of exercises, with search, muscle filter and custom exercises.
 *
 * With [replacing] set, it becomes a single-pick "replace" list: similar exercises come first,
 * and tapping any exercise picks it straight away.
 */
@Composable
fun ExercisePicker(
    onDismiss: () -> Unit,
    onAdd: (List<ExerciseEntity>) -> Unit,
    replacing: ExerciseEntity? = null,
) {
    val app = rememberApp()
    val withCounts by remember { app.dao.observeExercisesWithCounts() }.collectAsStateWithLifecycle(emptyList())
    val listed by remember { app.dao.observeExercises() }.collectAsStateWithLifecycle(emptyList())
    val all = remember(listed, replacing) { listed.filter { it.id != replacing?.id } }
    var query by remember { mutableStateOf("") }
    var group by remember { mutableStateOf<String?>(null) }
    val selected = remember { mutableStateListOf<Long>() }
    var showCreate by remember { mutableStateOf(false) }

    val filtered = remember(all, query, group) {
        val q = query.trim()
        all.filter { ex ->
            (group == null || ex.muscleGroup == group) && (q.isEmpty() || ex.name.contains(q, ignoreCase = true))
        }
    }
    val similar = remember(all, withCounts, replacing) {
        if (replacing == null) emptyList()
        else SimilarExercises.suggest(
            original = replacing,
            all = all,
            timesDone = withCounts.associate { it.exercise.id to it.sessionCount },
        )
    }
    val showSimilar = similar.isNotEmpty() && query.isBlank() && group == null
    val pick: (ExerciseEntity) -> Unit = { ex ->
        if (replacing != null) onAdd(listOf(ex))
        else if (ex.id in selected) selected.remove(ex.id) else selected.add(ex.id)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(color = Ink, modifier = Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().imePadding()) {
                TopAppBar(
                    title = {
                        if (replacing == null) {
                            Text("Add exercises")
                        } else {
                            Column {
                                Text("Replace exercise")
                                Text(
                                    replacing.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextLo,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Close") }
                    },
                    actions = {
                        TextButton(onClick = { showCreate = true }) { Text("+ CUSTOM", color = Accent) }
                    },
                    colors = bhTopBarColors(),
                    windowInsets = WindowInsets(0, 0, 0, 0),
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search exercises") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    colors = bhTextFieldColors(),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        GroupChip("All", selected = group == null) { group = null }
                    }
                    items(DefaultExercises.groups) { g ->
                        GroupChip(g, selected = group == g) { group = if (group == g) null else g }
                    }
                }
                LazyColumn(Modifier.weight(1f)) {
                    if (showSimilar) {
                        item(key = "similar-label") {
                            SectionLabel("Similar", Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 2.dp))
                        }
                        items(similar, key = { "similar-${it.id}" }) { ex ->
                            ExerciseRow(ex, isSelected = false, showDot = false, highlight = true) { pick(ex) }
                        }
                        item(key = "all-label") {
                            SectionLabel("All exercises", Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 2.dp))
                        }
                    }
                    items(filtered, key = { it.id }) { ex ->
                        ExerciseRow(ex, isSelected = ex.id in selected, showDot = replacing == null) { pick(ex) }
                    }
                    if (filtered.isEmpty()) {
                        item {
                            Text(
                                "No matches. Tap + CUSTOM to add your own exercise.",
                                color = TextLo,
                                modifier = Modifier.padding(16.dp),
                            )
                        }
                    }
                }
                if (replacing == null) Button(
                    onClick = { onAdd(selected.mapNotNull { id -> all.find { it.id == id } }) },
                    enabled = selected.isNotEmpty(),
                    shape = BhShape,
                    contentPadding = PaddingValues(vertical = 14.dp),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                ) {
                    Text(
                        when (selected.size) {
                            0 -> "SELECT EXERCISES"
                            1 -> "ADD 1 EXERCISE"
                            else -> "ADD ${selected.size} EXERCISES"
                        }
                    )
                }
            }
        }
    }

    if (showCreate) {
        CreateExerciseDialog(
            initialName = query.trim(),
            initialGroup = group ?: "Other",
            onDismiss = { showCreate = false },
            onCreate = { name, muscleGroup, tracksWeight ->
                showCreate = false
                app.write {
                    val created = ExerciseEntity(name = name, muscleGroup = muscleGroup, isCustom = true, tracksWeight = tracksWeight)
                    val id = insertExercise(created)
                    // app.write runs on the main thread, so handing this back to the screen is safe.
                    if (replacing != null) onAdd(listOf(created.copy(id = id))) else selected.add(id)
                }
            },
        )
    }
}

@Composable
private fun ExerciseRow(
    ex: ExerciseEntity,
    isSelected: Boolean,
    showDot: Boolean,
    highlight: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        if (highlight) {
            Box(Modifier.size(width = 3.dp, height = 32.dp).clip(CircleShape).background(Accent))
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(ex.name, style = MaterialTheme.typography.bodyLarge, color = if (isSelected) Accent else TextHi)
            Text(
                listOfNotNull(ex.muscleGroup, "Custom".takeIf { ex.isCustom }, "Reps only".takeIf { !ex.tracksWeight }).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = TextLo,
            )
        }
        if (showDot) SelectionDot(isSelected)
    }
}

@Composable
private fun GroupChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Panel,
            labelColor = TextHi,
            selectedContainerColor = Accent,
            selectedLabelColor = Ink,
        ),
    )
}

@Composable
private fun SelectionDot(selected: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(if (selected) Accent else Panel2),
    ) {
        if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Ink, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun CreateExerciseDialog(
    initialName: String,
    initialGroup: String,
    onDismiss: () -> Unit,
    onCreate: (name: String, muscleGroup: String, tracksWeight: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var group by remember { mutableStateOf(initialGroup) }
    var tracksWeight by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Custom exercise") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 50) name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    colors = bhTextFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(12.dp))
                SectionLabel("Muscle group")
                Spacer(Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DefaultExercises.groups.forEach { g ->
                        GroupChip(g, selected = group == g) { group = g }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SectionLabel("Logged as")
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GroupChip("Weight × reps", selected = tracksWeight) { tracksWeight = true }
                    GroupChip("Reps only", selected = !tracksWeight) { tracksWeight = false }
                }
                if (!tracksWeight) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "For bodyweight moves like push-ups: no weight box when logging.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextLo,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name.trim(), group, tracksWeight) }, enabled = name.isNotBlank()) {
                Text("Create", color = if (name.isNotBlank()) Accent else TextLo)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextLo) }
        },
    )
}
