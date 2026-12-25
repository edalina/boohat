package com.boohat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.boohat.app.data.CsvImport
import com.boohat.app.data.CsvImportException
import com.boohat.app.data.ImportPlan
import com.boohat.app.data.ImportResult
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private sealed interface ImportState {
    data object Idle : ImportState
    data class Working(val message: String) : ImportState
    data class Preview(val plan: ImportPlan, val newExercises: List<String>) : ImportState
    data class Done(val result: ImportResult) : ImportState
    data class Failed(val message: String) : ImportState
}

private const val MAX_FILE_BYTES = 20L * 1024 * 1024

/**
 * "IMPORT" button for the History screen. Opens the system file picker, reads a CSV export
 * (e.g. Hevy's "Export workouts"), shows what will be imported, then saves it on confirm.
 * Everything happens on the phone; the file is never uploaded anywhere.
 */
@Composable
fun CsvImportButton() {
    CsvImporter { launch ->
        TextButton(onClick = launch) {
            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = Accent)
            Spacer(Modifier.width(4.dp))
            Text("IMPORT", color = Accent)
        }
    }
}

/** Import flow with any trigger: [trigger] gets a function that opens the file picker. */
@Composable
fun CsvImporter(trigger: @Composable (launch: () -> Unit) -> Unit) {
    val app = rememberApp()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<ImportState>(ImportState.Idle) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        state = ImportState.Working("Reading file…")
        scope.launch {
            state = try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = input.readBytes()
                        if (bytes.size > MAX_FILE_BYTES) throw CsvImportException("That file is too large to be a workout export.")
                        bytes.toString(Charsets.UTF_8)
                    }
                } ?: throw CsvImportException("Couldn't open that file.")
                val plan = withContext(Dispatchers.Default) { CsvImport.parse(text) }
                if (plan.workouts.isEmpty()) {
                    ImportState.Failed("No workouts with reps were found in this file.")
                } else {
                    val known = app.dao.getExercises().map { it.name.lowercase() }.toSet()
                    ImportState.Preview(plan, plan.exerciseNames.filter { it.trim().lowercase() !in known })
                }
            } catch (e: CsvImportException) {
                ImportState.Failed(e.message ?: "Couldn't read this file.")
            } catch (e: Exception) {
                ImportState.Failed("Couldn't read this file as CSV.")
            }
        }
    }

    trigger {
        picker.launch(
                arrayOf(
                    "text/csv",
                    "text/comma-separated-values",
                    "application/csv",
                    "text/plain",
                    "application/vnd.ms-excel",
                    "application/octet-stream",
                )
        )
    }

    when (val s = state) {
        ImportState.Idle -> Unit

        is ImportState.Working -> AlertDialog(
            onDismissRequest = {},
            containerColor = Panel,
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(s.message, color = TextHi)
                }
            },
            confirmButton = {},
        )

        is ImportState.Preview -> {
            val plan = s.plan
            // Only used when the file doesn't name its unit; starts on the unit from Settings.
            var fileInLbs by remember(plan) { mutableStateOf(app.settings.useLbs) }
            AlertDialog(
                onDismissRequest = { state = ImportState.Idle },
                containerColor = Panel,
                title = { Text("Import workouts?") },
                text = {
                    Column {
                        val first = plan.workouts.first().startedAt
                        val last = plan.workouts.last().startedAt
                        Text(
                            "${plan.workouts.size} workout${plural(plan.workouts.size)} with " +
                                "${"%,d".format(Locale.US, plan.setCount)} sets, from ${formatDay(first)} to ${formatDay(last)}.",
                            color = TextHi,
                        )
                        if (plan.unitUnknown) {
                            Spacer(Modifier.height(12.dp))
                            Text("This file doesn't say if its weights are in kg or lb. Which are they?", color = TextHi)
                            Spacer(Modifier.height(8.dp))
                            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                listOf(false, true).forEachIndexed { index, lbs ->
                                    SegmentedButton(
                                        selected = fileInLbs == lbs,
                                        onClick = { fileInLbs = lbs },
                                        shape = SegmentedButtonDefaults.itemShape(index, 2),
                                        colors = SegmentedButtonDefaults.colors(
                                            activeContainerColor = Accent,
                                            activeContentColor = Ink,
                                            inactiveContainerColor = Panel2,
                                            inactiveContentColor = TextHi,
                                            activeBorderColor = Accent,
                                            inactiveBorderColor = Line,
                                        ),
                                        icon = {},
                                    ) { Text(unitLabel(lbs)) }
                                }
                            }
                        }
                        if (s.newExercises.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            val shown = s.newExercises.take(5).joinToString(", ")
                            val more = s.newExercises.size - 5
                            Text(
                                "${s.newExercises.size} exercise${plural(s.newExercises.size)} aren't in Boohat yet and " +
                                    "will be added as custom exercises: $shown" + if (more > 0) " and $more more." else ".",
                                color = TextLo,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        if (plan.skippedRows > 0) {
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "${plan.skippedRows} row${plural(plan.skippedRows)} without reps (e.g. cardio or timed sets) will be skipped.",
                                color = TextLo,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Workouts you've already imported are skipped, so importing the same file again is safe.",
                            color = TextLo,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        state = ImportState.Working("Importing…")
                        scope.launch {
                            state = try {
                                ImportState.Done(app.writeAndGet { importWorkouts(if (fileInLbs) plan.readAsLbs() else plan) })
                            } catch (e: Exception) {
                                ImportState.Failed("Import failed, nothing was saved.")
                            }
                        }
                    }) { Text("Import", color = Accent) }
                },
                dismissButton = {
                    TextButton(onClick = { state = ImportState.Idle }) { Text("Cancel", color = TextLo) }
                },
            )
        }

        is ImportState.Done -> {
            val r = s.result
            AlertDialog(
                onDismissRequest = { state = ImportState.Idle },
                containerColor = Panel,
                title = { Text("Import complete") },
                text = {
                    Column {
                        Text(
                            "Imported ${r.imported} workout${plural(r.imported)} and ${"%,d".format(Locale.US, r.sets)} sets.",
                            color = TextHi,
                        )
                        if (r.duplicates > 0) {
                            Spacer(Modifier.height(6.dp))
                            Text("${r.duplicates} were already in Boohat and were skipped.", color = TextLo)
                        }
                        if (r.newExercises > 0) {
                            Spacer(Modifier.height(6.dp))
                            Text("Added ${r.newExercises} custom exercise${plural(r.newExercises)}.", color = TextLo)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { state = ImportState.Idle }) { Text("OK", color = Accent) }
                },
            )
        }

        is ImportState.Failed -> AlertDialog(
            onDismissRequest = { state = ImportState.Idle },
            containerColor = Panel,
            title = { Text("Couldn't import") },
            text = { Text(s.message, color = TextLo) },
            confirmButton = {
                TextButton(onClick = { state = ImportState.Idle }) { Text("OK", color = Accent) }
            },
        )
    }
}

private fun plural(n: Int) = if (n == 1) "" else "s"
