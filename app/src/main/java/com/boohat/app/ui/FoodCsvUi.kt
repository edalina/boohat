package com.boohat.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import com.boohat.app.data.CsvImportException
import com.boohat.app.data.FoodBackup
import com.boohat.app.data.FoodCsv
import com.boohat.app.data.FoodRestoreResult
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface FoodFileState {
    data object Idle : FoodFileState
    data class Working(val message: String) : FoodFileState
    data class Preview(val backup: FoodBackup) : FoodFileState
    data class Message(val title: String, val text: String) : FoodFileState
}

private const val MAX_FOOD_FILE_BYTES = 20L * 1024 * 1024

/** Saves the food diary as a CSV file wherever the user chooses. */
@Composable
fun FoodExporter(trigger: @Composable (launch: () -> Unit) -> Unit) {
    val app = rememberApp()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<FoodFileState>(FoodFileState.Idle) }
    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        state = FoodFileState.Working("Exporting…")
        scope.launch {
            state = try {
                val backup = app.foodDao.backup()
                val csv = withContext(Dispatchers.Default) { FoodCsv.write(backup) }
                withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openOutputStream(uri, "wt") ?: error("Couldn't open the file")
                    stream.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                }
                FoodFileState.Message("Export complete", "Saved " + summary(backup) + ".")
            } catch (e: Exception) {
                FoodFileState.Message("Couldn't export", "Couldn't save the file. Try another folder.")
            }
        }
    }
    trigger { saver.launch("boohat-food-${LocalDate.now()}.csv") }
    FoodFileDialog(state, onImport = {}, onClose = { state = FoodFileState.Idle })
}

/** Reads a file made by [FoodExporter], shows what's in it, then adds what isn't here yet. */
@Composable
fun FoodImporter(trigger: @Composable (launch: () -> Unit) -> Unit) {
    val app = rememberApp()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<FoodFileState>(FoodFileState.Idle) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        state = FoodFileState.Working("Reading file…")
        scope.launch {
            state = try {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        val bytes = input.readBytes()
                        if (bytes.size > MAX_FOOD_FILE_BYTES) throw CsvImportException("That file is too large to be a food export.")
                        bytes.toString(Charsets.UTF_8)
                    }
                } ?: throw CsvImportException("Couldn't open that file.")
                val backup = withContext(Dispatchers.Default) { FoodCsv.parse(text) }
                if (backup.isEmpty) FoodFileState.Message("Couldn't import", "There's nothing to import in this file.")
                else FoodFileState.Preview(backup)
            } catch (e: CsvImportException) {
                FoodFileState.Message("Couldn't import", e.message ?: "Couldn't read this file.")
            } catch (e: Exception) {
                FoodFileState.Message("Couldn't import", "Couldn't read this file as CSV.")
            }
        }
    }
    trigger {
        picker.launch(arrayOf("text/csv", "text/comma-separated-values", "application/csv", "text/plain", "application/vnd.ms-excel", "application/octet-stream"))
    }
    FoodFileDialog(
        state,
        onImport = { backup ->
            state = FoodFileState.Working("Importing…")
            scope.launch {
                var added: FoodRestoreResult? = null
                app.writeFood { added = runCatching { restore(backup) }.getOrNull() }.join()
                state = added?.let {
                    FoodFileState.Message(
                        "Import complete",
                        "Added ${count(it.foods, "food")}, ${count(it.meals, "meal")}, ${count(it.entries, "diary entry", "diary entries")} and " +
                            "${count(it.weights, "body weight")}. Anything already here was left as it is.",
                    )
                } ?: FoodFileState.Message("Couldn't import", "Import failed, nothing was saved.")
            }
        },
        onClose = { state = FoodFileState.Idle },
    )
}

private fun count(n: Int, one: String, many: String = one + "s") = "$n ${if (n == 1) one else many}"

private fun summary(b: FoodBackup) =
    "${count(b.foods.size, "food")}, ${count(b.meals.size, "meal")}, ${count(b.entries.size, "diary entry", "diary entries")} and ${count(b.weights.size, "body weight")}"

@Composable
private fun FoodFileDialog(state: FoodFileState, onImport: (FoodBackup) -> Unit, onClose: () -> Unit) {
    when (state) {
        FoodFileState.Idle -> Unit
        is FoodFileState.Working -> AlertDialog(
            onDismissRequest = {},
            containerColor = Panel,
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text(state.message, color = TextHi)
                }
            },
            confirmButton = {},
        )
        is FoodFileState.Preview -> AlertDialog(
            onDismissRequest = onClose,
            containerColor = Panel,
            title = { Text("Import food diary?") },
            text = { Text("This file has ${summary(state.backup)}. Only what isn't here yet is added.", color = TextLo) },
            confirmButton = { TextButton(onClick = { onImport(state.backup) }) { Text("Import", color = Accent) } },
            dismissButton = { TextButton(onClick = onClose) { Text("Cancel", color = TextLo) } },
        )
        is FoodFileState.Message -> AlertDialog(
            onDismissRequest = onClose,
            containerColor = Panel,
            title = { Text(state.title) },
            text = { Text(state.text, color = TextLo) },
            confirmButton = { TextButton(onClick = onClose) { Text("OK", color = Accent) } },
        )
    }
}
