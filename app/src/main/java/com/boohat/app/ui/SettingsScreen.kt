package com.boohat.app.ui

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Brush
import com.boohat.app.ui.theme.LocalBhPalette
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.AccentColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.boohat.app.Chime
import com.boohat.app.data.CsvExport
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import com.boohat.app.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Rest lengths offered for the app-wide default. */
private val defaultRestOptions = listOf(30, 45, 60, 75, 90, 120, 150, 180, 240, 300)

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val app = rememberApp()
    val settings = app.settings
    val context = LocalContext.current
    var restDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar("Settings", onBack = onBack) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { SectionLabel("Workout") }
            item {
                SettingsCard {
                    SettingRow(
                        title = "Default rest time",
                        subtitle = "Used after a set unless the exercise has its own rest.",
                        onClick = { restDialog = true },
                    ) {
                        Text(formatClock(settings.restSeconds), color = Accent, style = MaterialTheme.typography.titleMedium)
                    }
                    CardDivider()
                    SwitchRow(
                        title = "Chime when rest ends",
                        subtitle = "Plays at media volume, so it follows your music volume.",
                        checked = settings.chimeOnRestEnd,
                        onChange = { on ->
                            settings.updateChimeOnRestEnd(on)
                            if (on) Chime.play(context)
                        },
                    )
                    CardDivider()
                    SwitchRow(
                        title = "Vibrate when rest ends",
                        checked = settings.vibrateOnRestEnd,
                        onChange = settings::updateVibrateOnRestEnd,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "Progressive overload",
                        subtitle = "Suggests today's weight and reps (grey hints) from your last sessions. Set each exercise's rep range and increment by tapping its trend chip.",
                        checked = settings.progressiveOverload,
                        onChange = settings::updateProgressiveOverload,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "Keep screen on during workouts",
                        subtitle = "The screen won't turn off while the workout screen is open.",
                        checked = settings.keepScreenOn,
                        onChange = settings::updateKeepScreenOn,
                    )
                    CardDivider()
                    SwitchRow(
                        title = "Scroll to the next set",
                        subtitle = "After ticking a set near the bottom of the screen.",
                        checked = settings.autoScroll,
                        onChange = settings::updateAutoScroll,
                    )
                }
            }

            item { SectionLabel("Food", Modifier.padding(top = 8.dp)) }
            item {
                SettingsCard {
                    SwitchRow(
                        title = "Calorie tracker",
                        subtitle = "Adds a Food tab for logging calories, macros and body weight. Turning it off hides the tab and keeps what you've logged.",
                        checked = settings.foodTab,
                        onChange = settings::updateFoodTab,
                    )
                }
            }

            item { SectionLabel("Appearance", Modifier.padding(top = 8.dp)) }
            item {
                SettingsCard {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text("Theme", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Phone matches your phone's own dark mode setting. Share cards are always dark.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLo,
                        )
                        Spacer(Modifier.size(10.dp))
                        val modes = ThemeMode.entries.map { it to it.label }
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            modes.forEachIndexed { index, (mode, label) ->
                                SegmentedButton(
                                    selected = settings.themeMode == mode,
                                    onClick = { settings.updateThemeMode(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = Accent,
                                        activeContentColor = Ink,
                                        inactiveContainerColor = Panel,
                                        inactiveContentColor = TextHi,
                                        activeBorderColor = Accent,
                                        inactiveBorderColor = Line,
                                    ),
                                    icon = {},
                                ) { Text(label) }
                            }
                        }
                        Spacer(Modifier.size(18.dp))
                        Text("Accent colour", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Used for buttons, highlights, the logo's barbell and share cards. The app icon stays orange.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLo,
                        )
                        Spacer(Modifier.size(12.dp))
                        AccentPicker(selected = settings.accent, onSelect = settings::updateAccent)
                    }
                }
            }

            item { SectionLabel("Units", Modifier.padding(top = 8.dp)) }
            item {
                SettingsCard {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text("Default weight unit", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Used for exercises you add from now on. Existing routines and workouts keep their unit. Switch any single exercise with its kg / lb chip; weights convert automatically.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLo,
                        )
                        Spacer(Modifier.size(10.dp))
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            listOf(false to "kg", true to "lb").forEachIndexed { index, (lbs, label) ->
                                SegmentedButton(
                                    selected = settings.useLbs == lbs,
                                    onClick = { settings.updateUseLbs(lbs) },
                                    shape = SegmentedButtonDefaults.itemShape(index, 2),
                                    colors = SegmentedButtonDefaults.colors(
                                        activeContainerColor = Accent,
                                        activeContentColor = Ink,
                                        inactiveContainerColor = Panel,
                                        inactiveContentColor = TextHi,
                                        activeBorderColor = Accent,
                                        inactiveBorderColor = Line,
                                    ),
                                    icon = {},
                                ) { Text(label) }
                            }
                        }
                    }
                }
            }

            item { SectionLabel("Your data", Modifier.padding(top = 8.dp)) }
            item {
                SettingsCard {
                    CsvImporter { launch ->
                        SettingRow(
                            title = "Import workouts",
                            subtitle = "From a CSV export, e.g. Hevy's \"Export workouts\".",
                            onClick = launch,
                        )
                    }
                    CardDivider()
                    CsvExporter { launch ->
                        SettingRow(
                            title = "Export workouts",
                            subtitle = "Saves all finished workouts as a CSV file you choose where to keep. Boohat can import it again.",
                            onClick = launch,
                        )
                    }
                    if (settings.foodTab) {
                        CardDivider()
                        FoodImporter { launch ->
                            SettingRow(
                                title = "Import food diary",
                                subtitle = "From a file made with Export food diary.",
                                onClick = launch,
                            )
                        }
                        CardDivider()
                        FoodExporter { launch ->
                            SettingRow(
                                title = "Export food diary",
                                subtitle = "Saves your foods, meals, logged days and body weights as a CSV file. Your goal isn't included.",
                                onClick = launch,
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    "Everything stays on this phone. Boohat has no account and doesn't connect to the internet, " +
                        "so export a backup before uninstalling or switching phones.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLo,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            item { SectionLabel("About", Modifier.padding(top = 8.dp)) }
            item {
                SettingsCard {
                    SettingRow(title = "Boohat", subtitle = "Version ${appVersion(LocalContext.current)}")
                }
            }
        }
    }

    if (restDialog) {
        AlertDialog(
            onDismissRequest = { restDialog = false },
            containerColor = Panel,
            title = { Text("Default rest time") },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    defaultRestOptions.forEach { seconds ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    settings.updateRestSeconds(seconds)
                                    restDialog = false
                                }
                                .padding(vertical = 2.dp),
                        ) {
                            RadioButton(
                                selected = settings.restSeconds == seconds,
                                onClick = null,
                                colors = RadioButtonDefaults.colors(selectedColor = Accent),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(formatClock(seconds), color = TextHi)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { restDialog = false }) { Text("Close", color = TextLo) }
            },
        )
    }
}

// ---------- Export ----------

private sealed interface ExportState {
    data object Idle : ExportState
    data object Working : ExportState
    data class Done(val workouts: Int, val sets: Int) : ExportState
    data class Failed(val message: String) : ExportState
}

/** Export flow with any trigger: [trigger] gets a function that asks where to save the file. */
@Composable
fun CsvExporter(trigger: @Composable (launch: () -> Unit) -> Unit) {
    val app = rememberApp()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<ExportState>(ExportState.Idle) }

    val saver = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        state = ExportState.Working
        scope.launch {
            state = try {
                val workouts = app.dao.getFinishedWorkouts()
                val csv = withContext(Dispatchers.Default) { CsvExport.write(workouts) }
                withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openOutputStream(uri, "wt")
                        ?: error("Couldn't open the file")
                    stream.use { it.write(csv.toByteArray(Charsets.UTF_8)) }
                }
                ExportState.Done(workouts.size, workouts.sumOf { w -> w.exercises.sumOf { it.sets.size } })
            } catch (e: Exception) {
                ExportState.Failed("Couldn't save the file. Try another folder.")
            }
        }
    }

    trigger { saver.launch("boohat-workouts-${LocalDate.now()}.csv") }

    when (val s = state) {
        ExportState.Idle -> Unit
        ExportState.Working -> AlertDialog(
            onDismissRequest = {},
            containerColor = Panel,
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Accent, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(16.dp))
                    Text("Exporting…", color = TextHi)
                }
            },
            confirmButton = {},
        )
        is ExportState.Done -> AlertDialog(
            onDismissRequest = { state = ExportState.Idle },
            containerColor = Panel,
            title = { Text("Export complete") },
            text = {
                Text(
                    if (s.workouts == 0) "There were no finished workouts yet, so the file only has column headings."
                    else "Saved ${s.workouts} workout${if (s.workouts == 1) "" else "s"} and ${s.sets} sets.",
                    color = TextLo,
                )
            },
            confirmButton = {
                TextButton(onClick = { state = ExportState.Idle }) { Text("OK", color = Accent) }
            },
        )
        is ExportState.Failed -> AlertDialog(
            onDismissRequest = { state = ExportState.Idle },
            containerColor = Panel,
            title = { Text("Couldn't export") },
            text = { Text(s.message, color = TextLo) },
            confirmButton = {
                TextButton(onClick = { state = ExportState.Idle }) { Text("OK", color = Accent) }
            },
        )
    }
}

// ---------- Building blocks ----------

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Column { content() }
    }
}

@Composable
private fun CardDivider() = HorizontalDivider(color = Panel2, modifier = Modifier.padding(horizontal = 16.dp))

@Composable
private fun SettingRow(
    title: String,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextLo)
            }
        }
        Spacer(Modifier.width(12.dp))
        trailing()
    }
}

@Composable
private fun SwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit, subtitle: String? = null) {
    SettingRow(title = title, subtitle = subtitle, onClick = { onChange(!checked) }) {
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink,
                checkedTrackColor = Accent,
                uncheckedThumbColor = TextLo,
                uncheckedTrackColor = Panel2,
                uncheckedBorderColor = Line,
            ),
        )
    }
}

private fun appVersion(context: android.content.Context): String =
    runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "?"

/** A row of colour swatches; each shows the shade that fits the current theme. */
@Composable
private fun AccentPicker(selected: AccentColor, onSelect: (AccentColor) -> Unit) {
    val dark = LocalBhPalette.current.isDark
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        AccentColor.entries.forEach { color ->
            val swatch = if (dark) color.onDark else color.onLight
            val isSelected = color == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clip(BhShape)
                    .clickable { onSelect(color) }
                    .padding(vertical = 6.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(44.dp)
                        .border(2.dp, if (isSelected) TextHi else Color.Transparent, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .then(
                            if (color == AccentColor.MONO) {
                                // Half black, half white, so it reads as "no colour" on any theme.
                                Modifier
                                    .background(Brush.horizontalGradient(0f to Color.Black, 0.5f to Color.Black, 0.5f to Color.White, 1f to Color.White))
                                    .border(1.dp, Line, CircleShape)
                            } else {
                                Modifier.background(swatch)
                            },
                        ),
                ) {
                    val check = if (color == AccentColor.MONO) Color(0xFF888888) else Ink
                    if (isSelected) Icon(Icons.Rounded.Check, contentDescription = null, tint = check, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.size(6.dp))
                Text(
                    color.label.replaceFirst(" ", "\n"), // two short lines, so five swatches fit
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) TextHi else TextLo,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
            }
        }
    }
}
