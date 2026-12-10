@file:OptIn(ExperimentalLayoutApi::class)

package com.boohat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.boohat.app.data.ExerciseEntity
import com.boohat.app.data.ProgressionStep
import com.boohat.app.data.Suggestion
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import com.boohat.app.ui.theme.WarmUp

/** 2.5 kg, or 5 lb for exercises logged in lb. */
fun defaultIncrementKg(useLbs: Boolean): Double = if (useLbs) 5.0 / LB_PER_KG else 2.5

fun incrementKg(exercise: ExerciseEntity, useLbs: Boolean): Double =
    exercise.incrementKg ?: defaultIncrementKg(useLbs)

private fun formatIncrement(kg: Double, useLbs: Boolean) = "${formatNumber(toDisplay(kg, useLbs))} ${unitLabel(useLbs)}"

/**
 * Progressive overload chip under an exercise name. In a workout it shows today's step
 * ("+1 rep", "+2.5 kg", "Deload"); in the routine editor ([suggestion] = null, [planning] = true)
 * it shows the rep range and increment. Tapping opens [ProgressionDialog] (weighted exercises only).
 */
@Composable
fun ProgressChip(
    exercise: ExerciseEntity,
    useLbs: Boolean,
    suggestion: Suggestion?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    planning: Boolean = false,
) {
    val inc = incrementKg(exercise, useLbs)
    val (text, highlight) = when {
        planning && exercise.tracksWeight -> "${exercise.repMin}–${exercise.repMax} reps · +${formatIncrement(inc, useLbs)}" to false
        planning -> "+1 rep each time" to false
        suggestion == null -> if (exercise.tracksWeight) "${exercise.repMin}–${exercise.repMax} reps" to false else return
        suggestion.step == ProgressionStep.ADD_REPS -> "+1 rep" to true
        suggestion.step == ProgressionStep.ADD_WEIGHT -> "+${formatIncrement(inc, useLbs)}" to true
        else -> "Deload" to true
    }
    val down = suggestion?.step == ProgressionStep.DELOAD
    val tint = when {
        !highlight -> TextLo
        down -> WarmUp
        else -> Accent
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Panel2)
            .then(if (exercise.tracksWeight) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Icon(
            if (down) Icons.AutoMirrored.Rounded.TrendingDown else Icons.AutoMirrored.Rounded.TrendingUp,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = if (highlight) TextHi else TextLo)
    }
}

/** Explains today's suggestion and edits the exercise's rep range and weight increment. */
@Composable
fun ProgressionDialog(
    exercise: ExerciseEntity,
    useLbs: Boolean,
    suggestion: Suggestion?,
    onSave: (repMin: Int, repMax: Int, incrementKg: Double?) -> Unit,
    onDismiss: () -> Unit,
) {
    var repMin by remember { mutableStateOf(exercise.repMin) }
    var repMax by remember { mutableStateOf(exercise.repMax) }
    var increment by remember { mutableStateOf(exercise.incrementKg) }
    val options = if (useLbs) listOf(2.5, 5.0, 10.0, 20.0).map { it / LB_PER_KG } else listOf(1.0, 1.25, 2.0, 2.5, 5.0, 10.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text(exercise.name) },
        text = {
            Column {
                Text(explain(exercise, useLbs, suggestion), color = TextHi, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                SectionLabel("Rep range")
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    MiniStepper(repMin, onChange = { v -> repMin = v.coerceIn(1, 30); if (repMax < repMin) repMax = repMin })
                    Text("to", color = TextLo, modifier = Modifier.padding(horizontal = 8.dp))
                    MiniStepper(repMax, onChange = { v -> repMax = v.coerceIn(repMin, 50) })
                    Text("reps", color = TextLo, modifier = Modifier.padding(start = 8.dp))
                }
                Spacer(Modifier.height(12.dp))
                SectionLabel("Add when you go up")
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OptionChip("Default (${formatIncrement(defaultIncrementKg(useLbs), useLbs)})", increment == null) { increment = null }
                    options.forEach { kg ->
                        val selected = increment?.let { kotlin.math.abs(it - kg) < 0.001 } == true
                        OptionChip(formatIncrement(kg, useLbs), selected) { increment = kg }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Applies to ${exercise.name} in every workout and routine.",
                    color = TextLo,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(repMin, repMax, increment); onDismiss() }) { Text("Save", color = Accent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextLo) }
        },
    )
}

private fun explain(exercise: ExerciseEntity, useLbs: Boolean, suggestion: Suggestion?): String {
    val range = "${exercise.repMin}–${exercise.repMax}"
    val first = suggestion?.targets?.firstOrNull()
    val weight = first?.weightKg?.let { "${formatWeight(it, useLbs)} ${unitLabel(useLbs)}" }
    return when (suggestion?.step) {
        null -> "Work in the $range rep range. Add a rep each session; once every set reaches ${exercise.repMax}, " +
            "the weight goes up. Suggestions start after you've logged this exercise once."
        ProgressionStep.ADD_REPS -> "Same weight${weight?.let { " ($it)" } ?: ""}, one more rep per set. " +
            "Once every set reaches ${exercise.repMax}, the weight goes up."
        ProgressionStep.ADD_WEIGHT -> "You hit ${exercise.repMax} on every set last time. " +
            "Go up to ${weight ?: "the next weight"} and start again at ${exercise.repMin} reps."
        ProgressionStep.DELOAD -> "No progress at this weight for 3 sessions. " +
            "Drop to ${weight ?: "about 90%"} and build back up; you'll pass your old best soon."
    }
}

@Composable
private fun MiniStepper(value: Int, onChange: (Int) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Panel2),
    ) {
        IconButton(onClick = { onChange(value - 1) }, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Remove, contentDescription = "Fewer", tint = TextLo, modifier = Modifier.size(16.dp))
        }
        Text("$value", color = TextHi, textAlign = TextAlign.Center, modifier = Modifier.width(24.dp))
        IconButton(onClick = { onChange(value + 1) }, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Rounded.Add, contentDescription = "More", tint = TextLo, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun OptionChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) Ink else TextHi,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) Accent else Panel)
            .border(1.dp, if (selected) Accent else Line, RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    )
}
