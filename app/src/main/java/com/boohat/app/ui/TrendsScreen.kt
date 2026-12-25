package com.boohat.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.data.BodyWeightEntity
import com.boohat.app.data.DayTotal
import com.boohat.app.data.NutritionMath
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale
import kotlin.math.abs

private val shortDate = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

private val periods = listOf(7 to "7 days", 30 to "30 days")

/** Average calories and protein, calories per day, and body weight over time. */
@Composable
fun TrendsScreen(onBack: () -> Unit) {
    val app = rememberApp()
    val today = rememberToday()
    val lbs = Units.lbs
    val goal = app.settings.goal
    var days by rememberSaveable { mutableIntStateOf(7) }
    val totals by remember(today, days) { app.foodDao.observeDayTotals(today - days, today - 1) }.collectAsStateWithLifecycle(emptyList())
    val weights by remember { app.foodDao.observeWeights() }.collectAsStateWithLifecycle(emptyList())
    val average = remember(totals, today, days) { NutritionMath.average(totals, today, days) }
    val recentWeights = weights.filter { it.day in (today - days)..today }
    var logging by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar("Weight and trends", onBack = onBack) },
        bottomBar = { Box(Modifier.background(Ink).padding(16.dp)) { PrimaryButton("+ LOG WEIGHT", onClick = { logging = today }) } },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { ChoiceRow(periods, days, { days = it }) }
            item {
                Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Daily average", style = MaterialTheme.typography.titleSmall)
                        if (average == null) {
                            Text("Nothing logged in the $days days before today.", color = TextLo)
                        } else {
                            Spacer(Modifier.height(6.dp))
                            Row {
                                BigNumber(formatCalories(average.calories), " cal", Modifier.weight(1f))
                                BigNumber(formatCalories(average.protein), " g protein")
                            }
                            Text(
                                "${average.daysLogged} of $days days logged · today not counted",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLo,
                            )
                            Spacer(Modifier.height(14.dp))
                            CalorieBars(totals, from = today - days, days = days, goal = goal.calories)
                        }
                    }
                }
            }
            item {
                Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Body weight", style = MaterialTheme.typography.titleSmall)
                        val latest = weights.lastOrNull()
                        if (latest == null) {
                            Text("Log your weight to see it change over time.", color = TextLo)
                        } else {
                            Spacer(Modifier.height(6.dp))
                            BigNumber(formatBodyWeight(latest.weightKg, lbs), " ${unitLabel(lbs)}")
                            Text(weightChange(recentWeights, days, lbs), style = MaterialTheme.typography.bodySmall, color = TextLo)
                            if (recentWeights.size > 1) {
                                Spacer(Modifier.height(12.dp))
                                LineChart(
                                    values = recentWeights.map { toDisplay(it.weightKg, lbs) },
                                    positions = recentWeights.map { it.day.toDouble() },
                                    minRange = 1.0,
                                    modifier = Modifier.fillMaxWidth().height(150.dp),
                                    labelFor = { "%.1f".format(Locale.US, it) },
                                )
                            }
                        }
                    }
                }
            }
            if (weights.isNotEmpty()) {
                item { SectionLabel("Logged weights", Modifier.padding(top = 4.dp)) }
                items(weights.asReversed(), key = { it.day }) { w ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clip(CardShape).clickable { logging = w.day }.padding(horizontal = 4.dp, vertical = 12.dp),
                    ) {
                        Text(formatFoodDay(w.day, today), modifier = Modifier.weight(1f))
                        Text("${formatBodyWeight(w.weightKg, lbs)} ${unitLabel(lbs)}", color = TextLo)
                    }
                }
            }
        }
    }

    logging?.let { start ->
        WeightDialog(
            startDay = start,
            today = today,
            weights = weights,
            lbs = lbs,
            onSave = { day, kg -> app.writeFood { saveWeight(BodyWeightEntity(day, kg)) }; logging = null },
            onDelete = { day -> app.writeFood { deleteWeight(day) }; logging = null },
            onDismiss = { logging = null },
        )
    }
}

private fun weightChange(recent: List<BodyWeightEntity>, days: Int, lbs: Boolean): String {
    if (recent.size < 2) return "Log it again in the next $days days to see the change"
    val diff = recent.last().weightKg - recent.first().weightKg
    val shown = formatBodyWeight(abs(diff), lbs)
    return if (shown == "0") "No change in $days days" else "${if (diff < 0) "Down" else "Up"} $shown ${unitLabel(lbs)} in $days days"
}

@Composable
private fun BigNumber(number: String, unit: String, modifier: Modifier = Modifier) {
    Row(modifier) {
        Text(number, style = MaterialTheme.typography.headlineSmall, color = Accent, modifier = Modifier.alignByBaseline())
        Text(unit, modifier = Modifier.alignByBaseline())
    }
}

/** One bar per day from [from]; the part above the goal is red, and the goal is a dashed line. */
@Composable
private fun CalorieBars(totals: List<DayTotal>, from: Long, days: Int, goal: Int) {
    val accent = Accent
    val lineColor = TextHi
    val muted = TextLo
    val measurer = rememberTextMeasurer()
    val style = TextStyle(color = muted, fontSize = 11.sp)
    val byDay = totals.associateBy { it.day }
    val top = maxOf(totals.maxOfOrNull { it.calories } ?: 0.0, goal.toDouble(), 1.0)
    val overDays = if (goal > 0) totals.count { it.calories > goal } else 0
    val description = "Calories per day for the last $days days, ${totals.size} logged" + if (goal > 0) ", $overDays over the goal" else ""
    Canvas(Modifier.fillMaxWidth().height(150.dp).semantics { contentDescription = description }) {
        val labelH = 20.dp.toPx()
        val chartTop = 18.dp.toPx()
        val base = size.height - labelH
        val h = base - chartTop
        val slot = size.width / days
        val barW = slot * 0.64f
        fun yOf(v: Double) = base - (h * (v / top)).toFloat()
        for (i in 0 until days) {
            val day = from + i
            val x = slot * i + (slot - barW) / 2
            val total = byDay[day]
            if (total != null) {
                val capped = if (goal > 0) minOf(total.calories, goal.toDouble()) else total.calories
                drawRect(accent, Offset(x, yOf(capped)), Size(barW, base - yOf(capped)))
                if (goal > 0 && total.calories > goal) {
                    val height = maxOf(yOf(goal.toDouble()) - yOf(total.calories), 2.dp.toPx())
                    drawRect(OverRed, Offset(x, yOf(goal.toDouble()) - height), Size(barW, height))
                }
            } else if (days <= 7) {
                val dash = measurer.measure("–", style)
                drawText(dash, topLeft = Offset(slot * i + (slot - dash.size.width) / 2, base - dash.size.height))
            }
            val date = LocalDate.ofEpochDay(day)
            val label = if (days <= 7) date.dayOfWeek.getDisplayName(JavaTextStyle.SHORT, Locale.getDefault())
                else if (i % 7 == 0) shortDate.format(date) else null
            if (label != null) {
                val text = measurer.measure(label, style)
                val left = (slot * i + (slot - text.size.width) / 2).coerceIn(0f, size.width - text.size.width)
                drawText(text, topLeft = Offset(left, size.height - text.size.height))
            }
        }
        if (goal > 0) {
            val y = yOf(goal.toDouble())
            drawLine(lineColor, Offset(0f, y), Offset(size.width, y), 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f)))
            val text = measurer.measure("Goal ${formatCalories(goal.toDouble())}", style)
            drawText(text, topLeft = Offset(size.width - text.size.width, 0f))
        }
    }
}

@Composable
private fun WeightDialog(
    startDay: Long,
    today: Long,
    weights: List<BodyWeightEntity>,
    lbs: Boolean,
    onSave: (Long, Double) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var day by remember { mutableLongStateOf(startDay) }
    val existing = weights.firstOrNull { it.day == day }
    var text by remember(day) { mutableStateOf(formatBodyWeight(existing?.weightKg, lbs)) }
    val kg = fromDisplay(text.toDoubleOrNull(), lbs)?.takeIf { it in 20.0..400.0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Log weight") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { day-- }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day") }
                    Text(formatFoodDay(day, today), textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                    IconButton(onClick = { day++ }, enabled = day < today) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day") }
                }
                AmountField("Weight (${unitLabel(lbs)})", text, { text = it }, Modifier.fillMaxWidth(), last = true)
            }
        },
        confirmButton = {
            TextButton(enabled = kg != null, onClick = { kg?.let { onSave(day, it) } }) { Text("Save", color = if (kg != null) Accent else TextLo) }
        },
        dismissButton = {
            Row {
                if (existing != null) TextButton(onClick = { onDelete(day) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextLo) }
            }
        },
    )
}
