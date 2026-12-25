package com.boohat.app.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.boohat.app.PlannerDetails
import com.boohat.app.data.Activity
import com.boohat.app.data.Aim
import com.boohat.app.data.BodyDetails
import com.boohat.app.data.DailyGoal
import com.boohat.app.data.GoalPlan
import com.boohat.app.data.GoalPlanner
import com.boohat.app.data.Pace
import com.boohat.app.data.PlanResult
import com.boohat.app.data.Sex
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextLo
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val CM_PER_INCH = 2.54

/** Suggests daily calories and macros for losing weight, gaining weight or gaining muscle. */
@Composable
fun GoalPlannerScreen(onDone: () -> Unit) {
    val app = rememberApp()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saved = remember { app.settings.planner }
    val lbs = Units.lbs

    var aim by rememberSaveable { mutableStateOf(saved.aim) }
    var pace by rememberSaveable { mutableStateOf(saved.pace) }
    var sex by rememberSaveable { mutableStateOf(saved.sex) }
    var birthYear by rememberSaveable { mutableStateOf(saved.birthYear?.toString().orEmpty()) }
    var inFeet by rememberSaveable { mutableStateOf(saved.heightInFeet) }
    var cm by rememberSaveable { mutableStateOf(saved.heightCm?.let { formatNumber(it.roundToInt().toDouble()) }.orEmpty()) }
    val totalInches = saved.heightCm?.let { (it / CM_PER_INCH).roundToInt() }
    var feet by rememberSaveable { mutableStateOf(totalInches?.let { "${it / 12}" }.orEmpty()) }
    var inches by rememberSaveable { mutableStateOf(totalInches?.let { "${it % 12}" }.orEmpty()) }
    var weight by rememberSaveable { mutableStateOf(formatBodyWeight(saved.weightKg, lbs)) }
    var target by rememberSaveable { mutableStateOf(formatBodyWeight(saved.targetKg, lbs)) }
    var activity by rememberSaveable { mutableStateOf(saved.activity) }
    var weightNote by rememberSaveable { mutableStateOf<String?>(null) }
    var activityNote by rememberSaveable { mutableStateOf<String?>(null) }
    var pickActivity by remember { mutableStateOf(false) }
    var manual by remember { mutableStateOf(false) }

    val heightCm = if (inFeet) {
        feet.toIntOrNull()?.let { (it * 12 + (inches.toDoubleOrNull() ?: 0.0)) * CM_PER_INCH }
    } else {
        cm.toDoubleOrNull()
    }
    val weightKg = fromDisplay(weight.toDoubleOrNull(), lbs)
    val targetKg = fromDisplay(target.toDoubleOrNull()?.takeIf { it > 0 }, lbs)
    val year = birthYear.toIntOrNull()
    val a = activity
    val s = sex
    val result = if (s != null && a != null && year != null && birthYear.length == 4 && heightCm != null && weightKg != null) {
        GoalPlanner.plan(BodyDetails(s, LocalDate.now().year - year, heightCm, weightKg, a, aim, pace, targetKg)) { kg ->
            // Rounded up, so the weight shown is itself allowed.
            "${formatNumber(ceil(toDisplay(kg, lbs) * 10) / 10)} ${unitLabel(lbs)}"
        }
    } else {
        null
    }

    fun autofill() {
        scope.launch {
            val logged = app.foodDao.getWeights().lastOrNull()
            val first = app.dao.firstWorkoutAt()
            if (logged != null) {
                weight = formatBodyWeight(logged.weightKg, lbs)
                weightNote = "From your weight log"
            }
            if (first != null) {
                val now = System.currentTimeMillis()
                val dayMs = 24L * 60 * 60 * 1000
                val perWeek = GoalPlanner.workoutsPerWeek(app.dao.workoutCountSince(now - 28 * dayMs), (now - first) / dayMs)
                activity = GoalPlanner.activityFor(perWeek)
                activityNote = "You average ${formatNumber((perWeek * 10).roundToInt() / 10.0)} workouts a week in Boohat"
            }
            // Saved details come back too, in case they were changed on screen.
            saved.sex?.let { sex = it }
            saved.birthYear?.let { birthYear = "$it" }
            if (logged == null && first == null && saved.sex == null) {
                Toast.makeText(context, "Nothing to fill in yet. Log a workout or your weight first.", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun saveDetails() = app.settings.updatePlanner(
        PlannerDetails(s, year, heightCm, inFeet, weightKg, targetKg, a, aim, pace),
    )

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar("Goal planner", onBack = onDone) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SectionLabel("What's your goal?")
            ChoiceRow(Aim.entries.map { it to it.label }, aim, { aim = it; target = "" })

            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel("Your details", Modifier.weight(1f))
                TextButton(onClick = ::autofill) {
                    Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("AUTOFILL", color = Accent)
                }
            }
            Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Sex (used by the formula)", style = MaterialTheme.typography.bodySmall, color = TextLo)
                    ChoiceRow(Sex.entries.map { it to it.label }, sex, { sex = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AmountField("Birth year", birthYear, { birthYear = it }, Modifier.weight(1f), decimal = false)
                        AmountField("Weight (${unitLabel(lbs)})", weight, { weight = it; weightNote = null }, Modifier.weight(1f))
                    }
                    weightNote?.let { AutoNote(it) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (inFeet) {
                            AmountField("Feet", feet, { feet = it }, Modifier.weight(1f), decimal = false)
                            AmountField("Inches", inches, { inches = it }, Modifier.weight(1f))
                        } else {
                            AmountField("Height (cm)", cm, { cm = it }, Modifier.weight(1f))
                        }
                        TextButton(onClick = {
                            // Carry the height over to the other unit.
                            heightCm?.let { h ->
                                if (inFeet) cm = "${h.roundToInt()}"
                                else (h / CM_PER_INCH).roundToInt().let { feet = "${it / 12}"; inches = "${it % 12}" }
                            }
                            inFeet = !inFeet
                        }) { Text(if (inFeet) "Use cm" else "Use ft/in", color = Accent) }
                    }
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(BhShape)
                                .background(Panel2)
                                .clickable { pickActivity = true }
                                .padding(12.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Activity", style = MaterialTheme.typography.bodySmall, color = TextLo)
                                Text(a?.let { "${it.label} · ${it.detail}" } ?: "Choose")
                            }
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = TextLo)
                        }
                        DropdownMenu(expanded = pickActivity, onDismissRequest = { pickActivity = false }) {
                            Activity.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(option.label)
                                            Text(option.detail, style = MaterialTheme.typography.bodySmall, color = TextLo)
                                        }
                                    },
                                    onClick = { activity = option; activityNote = null; pickActivity = false },
                                )
                            }
                        }
                    }
                    activityNote?.let { AutoNote("$it. Physical job? Choose a higher level.") }
                    AmountField("Target weight (${unitLabel(lbs)}, optional)", target, { target = it }, Modifier.fillMaxWidth(), last = true)
                }
            }

            SectionLabel("Pace")
            ChoiceRow(Pace.entries.map { it to it.label }, pace, { pace = it })

            Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    when (result) {
                        null -> Text("Fill in your details to see a suggestion.", color = TextLo)
                        is PlanResult.Problem -> Text(result.message, color = MaterialTheme.colorScheme.error)
                        is PlanResult.Ready -> PlanSummary(result.plan, targetKg, lbs)
                    }
                }
            }
            Text(
                "For adults 18 and over. These are estimates, not medical advice. If you're pregnant or have a health condition, " +
                    "ask a doctor or dietitian first. Your details stay on this phone.",
                style = MaterialTheme.typography.bodySmall,
                color = TextLo,
            )
            PrimaryButton("USE THIS PLAN", enabled = result is PlanResult.Ready, onClick = {
                (result as? PlanResult.Ready)?.let {
                    saveDetails()
                    app.settings.updateGoal(it.plan.goal)
                    onDone()
                }
            })
            TextButton(onClick = { manual = true }, modifier = Modifier.fillMaxWidth()) { Text("SET NUMBERS MYSELF", color = Accent) }
        }
    }

    if (manual) {
        ManualGoalDialog(
            start = (result as? PlanResult.Ready)?.plan?.goal ?: app.settings.goal,
            canRemove = app.settings.goal.isSet,
            onDismiss = { manual = false },
            onSave = {
                app.settings.updateGoal(it)
                manual = false
                onDone()
            },
        )
    }
}

/** Body weights to one decimal, in the user's unit; empty when unknown. */
fun formatBodyWeight(kg: Double?, lbs: Boolean): String =
    kg?.let { formatNumber((toDisplay(it, lbs) * 10).roundToInt() / 10.0) }.orEmpty()

@Composable
private fun AutoNote(text: String) = Text(text, style = MaterialTheme.typography.bodySmall, color = Accent)

@Composable
private fun PlanSummary(plan: GoalPlan, targetKg: Double?, lbs: Boolean) {
    Text("Suggested each day", style = MaterialTheme.typography.bodySmall, color = TextLo)
    Row {
        Text(formatCalories(plan.goal.calories.toDouble()), style = MaterialTheme.typography.headlineLarge, color = Accent, modifier = Modifier.alignByBaseline())
        Text(" cal", modifier = Modifier.alignByBaseline())
    }
    val maintenance = formatCalories(plan.maintenance.toDouble())
    Text(
        when {
            plan.percent == 0 -> "About your maintenance level ($maintenance)"
            else -> "${abs(plan.percent)}% ${if (plan.percent < 0) "below" else "above"} maintenance ($maintenance)"
        },
        style = MaterialTheme.typography.bodySmall,
        color = TextLo,
    )
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Protein" to plan.goal.protein, "Carbs" to plan.goal.carbs, "Fat" to plan.goal.fat).forEach { (label, grams) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f).clip(BhShape).background(Panel2).padding(vertical = 10.dp),
            ) {
                Text("$grams g", style = MaterialTheme.typography.titleMedium)
                Text(label, style = MaterialTheme.typography.bodySmall, color = TextLo)
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    if (plan.kgPerWeek >= 0.05) {
        val change = "About ${formatBodyWeight(plan.kgPerWeek, lbs)} ${unitLabel(lbs)} a week"
        val weeks = plan.weeksToTarget
        Text(
            if (weeks == null) change
            else "$change, roughly $weeks week${if (weeks == 1) "" else "s"} to ${formatBodyWeight(targetKg, lbs)} ${unitLabel(lbs)}",
            style = MaterialTheme.typography.bodySmall,
            color = TextLo,
        )
    }
    if (plan.atMinimum) {
        Spacer(Modifier.height(6.dp))
        Text("This is the lowest amount Boohat suggests, so progress may be slower.", style = MaterialTheme.typography.bodySmall, color = Accent)
    }
}

@Composable
private fun ManualGoalDialog(start: DailyGoal, canRemove: Boolean, onDismiss: () -> Unit, onSave: (DailyGoal) -> Unit) {
    fun text(v: Int) = if (v > 0) "$v" else ""
    var calories by remember { mutableStateOf(text(start.calories)) }
    var protein by remember { mutableStateOf(text(start.protein)) }
    var carbs by remember { mutableStateOf(text(start.carbs)) }
    var fat by remember { mutableStateOf(text(start.fat)) }
    val valid = (calories.toIntOrNull() ?: 0) > 0
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("Daily goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AmountField("Calories", calories, { calories = it }, Modifier.fillMaxWidth(), decimal = false)
                Text("Macros are optional. Leave one empty to skip it.", style = MaterialTheme.typography.bodySmall, color = TextLo)
                AmountField("Protein (g)", protein, { protein = it }, Modifier.fillMaxWidth(), decimal = false)
                AmountField("Carbs (g)", carbs, { carbs = it }, Modifier.fillMaxWidth(), decimal = false)
                AmountField("Fat (g)", fat, { fat = it }, Modifier.fillMaxWidth(), decimal = false, last = true)
                if (canRemove) {
                    TextButton(onClick = { onSave(DailyGoal()) }) { Text("Remove goal", color = MaterialTheme.colorScheme.error) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = {
                onSave(DailyGoal(calories.toInt(), protein.toIntOrNull() ?: 0, carbs.toIntOrNull() ?: 0, fat.toIntOrNull() ?: 0))
            }) { Text("Save", color = if (valid) Accent else TextLo) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextLo) } },
    )
}
