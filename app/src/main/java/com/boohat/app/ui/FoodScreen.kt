package com.boohat.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.data.DailyGoal
import com.boohat.app.data.FoodEntryEntity
import com.boohat.app.data.Nutrition
import com.boohat.app.data.NutritionMath
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import kotlin.math.abs
import kotlin.math.roundToInt

/** The Food tab: today's calories and macros against the goal, and what was eaten. */
@Composable
fun FoodScreen(onAdd: (Long) -> Unit, onOpenGoal: () -> Unit, onOpenTrends: () -> Unit) {
    val app = rememberApp()
    val today = rememberToday()
    // null = today, so the screen moves on to the new day at midnight.
    var pickedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val day = pickedDay ?: today
    val entries by remember(day) { app.foodDao.observeEntries(day) }.collectAsStateWithLifecycle(emptyList())
    val total = remember(entries) { NutritionMath.total(entries) }
    // Meals show as one line; everything else as its own. Order of first appearance is kept.
    val lines = remember(entries) { entries.groupBy { it.mealGroup ?: -it.id }.values.toList() }
    var openGroups by remember(day) { mutableStateOf(emptySet<Long>()) }
    var editing by remember { mutableStateOf<FoodEntryEntity?>(null) }
    var removingGroup by remember { mutableStateOf<FoodEntryEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScreenTitle("Food", Modifier.weight(1f))
                IconButton(onClick = onOpenTrends) {
                    Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = "Weight and trends", tint = Accent)
                }
                IconButton(onClick = onOpenGoal) {
                    Icon(Icons.Rounded.TrackChanges, contentDescription = "Goal planner", tint = Accent)
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { pickedDay = day - 1 }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous day")
                }
                Text(
                    formatFoodDay(day, today),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { pickedDay = (day + 1).takeIf { it < today } }, enabled = day < today) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next day")
                }
            }
        }
        item { TotalsCard(total, app.settings.goal, isToday = day == today, onSetGoal = onOpenGoal) }
        item { PrimaryButton("+ ADD FOOD", onClick = { onAdd(day) }) }
        if (lines.isEmpty()) {
            item { EmptyCard("Nothing logged", "Add what you eat and it will be counted here.") }
        } else {
            item { SectionLabel(if (day == today) "Eaten today" else "Eaten this day", Modifier.padding(top = 4.dp)) }
            items(lines, key = { it.first().id }) { line ->
                val first = line.first()
                val group = first.mealGroup
                Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                    if (group == null) {
                        FoodLine(
                            first.name,
                            formatServings(first),
                            first.calories * first.servings,
                            first.protein?.times(first.servings),
                            Modifier.clickable { editing = first }.padding(16.dp),
                        )
                    } else {
                        val open = group in openGroups
                        val sum = NutritionMath.total(line)
                        Column {
                            FoodLine(
                                first.mealName ?: "Meal",
                                "Meal · " + line.joinToString { it.name },
                                sum.calories,
                                sum.protein,
                                Modifier
                                    .clickable { openGroups = if (open) openGroups - group else openGroups + group }
                                    .padding(16.dp),
                            )
                            if (open) {
                                line.forEach { e ->
                                    FoodLine(
                                        e.name,
                                        formatServings(e),
                                        e.calories * e.servings,
                                        e.protein?.times(e.servings),
                                        Modifier.clickable { editing = e }.padding(start = 32.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                                    )
                                }
                                TextButton(onClick = { removingGroup = first }, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text("Remove meal", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editing?.let { e ->
        var servings by remember(e.id) { mutableStateOf(formatNumber(e.servings)) }
        val amount = parseServings(servings)
        AlertDialog(
            onDismissRequest = { editing = null },
            containerColor = Panel,
            title = { Text(e.name) },
            text = {
                Column {
                    Text("${formatCalories(e.calories)} cal per ${e.serving.ifBlank { "entry" }}", color = TextLo)
                    Spacer(Modifier.height(16.dp))
                    ServingsStepper(servings) { servings = it }
                    Spacer(Modifier.height(12.dp))
                    Text(if (amount == null) "Enter an amount above 0" else "${formatCalories(e.calories * amount)} cal", color = TextHi)
                }
            },
            confirmButton = {
                TextButton(enabled = amount != null, onClick = {
                    amount?.let { app.writeFood { updateEntryServings(e.id, it) } }
                    editing = null
                }) { Text("Save", color = if (amount != null) Accent else TextLo) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        app.writeFood { deleteEntry(e.id) }
                        editing = null
                    }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    TextButton(onClick = { editing = null }) { Text("Cancel", color = TextLo) }
                }
            },
        )
    }

    removingGroup?.let { e ->
        ConfirmDialog(
            title = "Remove ${e.mealName ?: "meal"}?",
            text = "Everything in it is removed from this day. The saved meal stays.",
            confirmLabel = "Remove",
            destructive = true,
            onConfirm = { e.mealGroup?.let { app.writeFood { deleteMealGroup(it) } } },
            onDismiss = { removingGroup = null },
        )
    }
}

@Composable
private fun TotalsCard(total: Nutrition, goal: DailyGoal, isToday: Boolean, onSetGoal: () -> Unit) {
    val danger = MaterialTheme.colorScheme.error
    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            val left = goal.calories - total.calories.roundToInt()
            val over = goal.isSet && left < 0
            Row {
                Text(
                    when {
                        !goal.isSet -> formatCalories(total.calories)
                        else -> formatCalories(abs(left).toDouble())
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (over) danger else Accent,
                    modifier = Modifier.alignByBaseline(),
                )
                Text(
                    if (!goal.isSet) " cal eaten" else if (over) " cal over" else " cal left",
                    modifier = Modifier.weight(1f).alignByBaseline(),
                )
                if (goal.isSet) {
                    Text(
                        "${formatCalories(total.calories)} / ${formatCalories(goal.calories.toDouble())}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextLo,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
            if (goal.isSet) {
                Spacer(Modifier.height(8.dp))
                GoalBar(total.calories, goal.calories, warnWhenOver = true, height = 12.dp)
                if (over) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = danger, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isToday) "You're over today's calorie goal" else "Over the calorie goal this day",
                            style = MaterialTheme.typography.bodySmall,
                            color = danger,
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                MacroCell("Protein", total.protein, goal.protein, Modifier.weight(1f))
                MacroCell("Carbs", total.carbs, goal.carbs, Modifier.weight(1f))
                MacroCell("Fat", total.fat, goal.fat, Modifier.weight(1f))
            }
            if (total.entriesWithoutMacros > 0) {
                Spacer(Modifier.height(10.dp))
                val n = total.entriesWithoutMacros
                Text(
                    if (n == 1) "1 entry is missing macros, so these may be low." else "$n entries are missing macros, so these may be low.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLo,
                )
            }
            if (!goal.isSet) {
                Spacer(Modifier.height(14.dp))
                OutlineButton("SET A DAILY GOAL", onClick = onSetGoal)
            }
        }
    }
}

@Composable
private fun MacroCell(label: String, eaten: Double, goal: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        if (goal > 0) {
            Spacer(Modifier.height(4.dp))
            GoalBar(eaten, goal, warnWhenOver = false, height = 6.dp)
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (goal > 0) "${eaten.roundToInt()} / $goal g" else formatGrams(eaten),
                style = MaterialTheme.typography.bodySmall,
                color = TextLo,
            )
            if (goal > 0 && eaten.roundToInt() >= goal && label == "Protein") {
                Spacer(Modifier.width(3.dp))
                Icon(Icons.Rounded.Check, contentDescription = "Reached", tint = Accent, modifier = Modifier.size(14.dp))
            }
        }
    }
}
