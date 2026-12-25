package com.boohat.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boohat.app.data.FoodEntryEntity
import com.boohat.app.data.NutritionMath
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.BhShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToLong

fun formatCalories(value: Double): String = "%,d".format(Locale.US, value.roundToLong())

fun formatGrams(value: Double): String = "${value.roundToLong()} g"

/** "1.25 × 1 cup", or just "1 cup" for a single serving. Quick adds have no serving. */
fun formatServings(e: FoodEntryEntity): String {
    val one = e.serving.ifBlank {
        if (e.protein == null && e.carbs == null && e.fat == null) "Calories only" else "One-off"
    }
    return if (e.servings == 1.0) one else "${formatNumber(e.servings)} × $one"
}

private val foodDayFormat = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())

fun formatFoodDay(day: Long, today: Long): String = when (day) {
    today -> "Today"
    today - 1 -> "Yesterday"
    else -> foodDayFormat.format(LocalDate.ofEpochDay(day))
}

/** Today as an epoch day; moves on by itself if the app is open past midnight. */
@Composable
fun rememberToday(): Long {
    val now = rememberNow(30_000L)
    return Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
}

/** The typed text as servings, or null if it isn't a usable amount. */
fun parseServings(text: String): Double? = text.toDoubleOrNull()?.takeIf { it > 0 }

@Composable
fun PrimaryButton(text: String, enabled: Boolean = true, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = BhShape,
        contentPadding = PaddingValues(vertical = 14.dp),
        colors = ButtonDefaults.buttonColors(disabledContainerColor = Panel2, disabledContentColor = TextLo),
        modifier = modifier.fillMaxWidth(),
    ) { Text(text) }
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = BhShape,
        border = BorderStroke(1.dp, Accent),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Accent),
        contentPadding = PaddingValues(vertical = 12.dp),
        modifier = modifier.fillMaxWidth(),
    ) { Text(text) }
}

@Composable
fun <T> ChoiceRow(options: List<Pair<T, String>>, selected: T?, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    SingleChoiceSegmentedButtonRow(modifier.fillMaxWidth()) {
        options.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = value == selected,
                onClick = { onSelect(value) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = Accent,
                    activeContentColor = Ink,
                    inactiveContainerColor = Panel,
                    inactiveContentColor = TextHi,
                    activeBorderColor = Accent,
                    inactiveBorderColor = Line,
                ),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                icon = {},
            ) { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 0.sp)) }
        }
    }
}

/** A labelled number box. */
@Composable
fun AmountField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    decimal: Boolean = true,
    last: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> (if (decimal) sanitizeDecimal(input) else input.takeIf { it.length <= 4 && it.all(Char::isDigit) })?.let(onChange) },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        colors = bhTextFieldColors(),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = if (last) ImeAction.Done else ImeAction.Next,
        ),
        modifier = modifier,
    )
}

/** −½ and +½ around a number that can also be typed. */
@Composable
fun ServingsStepper(text: String, onChange: (String) -> Unit) {
    fun step(by: Double) {
        val next = ((text.toDoubleOrNull() ?: 0.0) + by).coerceIn(0.5, 9999.0)
        onChange(formatNumber(next))
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StepButton("−½", "Half a serving less") { step(-0.5) }
        CompactNumberField(
            value = text,
            onValueChange = { input -> sanitizeDecimal(input)?.let(onChange) },
            placeholder = "0",
            decimal = true,
            modifier = Modifier.width(72.dp),
        )
        StepButton("+½", "Half a serving more") { step(0.5) }
    }
}

@Composable
private fun StepButton(label: String, description: String, onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 48.dp, height = 40.dp)
            .clip(BhShape)
            .background(Panel2)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
    ) { Text(label, style = MaterialTheme.typography.titleSmall) }
}

/** A progress bar. Past the goal it stays full and a red part covers its right end, wider the further over. */
@Composable
fun GoalBar(eaten: Double, goal: Int, warnWhenOver: Boolean, height: Dp, modifier: Modifier = Modifier) {
    val filled = NutritionMath.filled(eaten, goal)
    val over = if (warnWhenOver) NutritionMath.overlay(eaten, goal) else 0f
    Box(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(3.dp)).background(Panel2)) {
        if (filled > 0f) Box(Modifier.fillMaxHeight().fillMaxWidth(filled).background(Accent))
        if (over > 0f) {
            Row(Modifier.fillMaxHeight().fillMaxWidth(over).align(Alignment.CenterEnd)) {
                Box(Modifier.fillMaxHeight().width(2.dp).background(Panel))
                Box(Modifier.fillMaxHeight().weight(1f).background(OverRed))
            }
        }
    }
}

/** A stronger red than the theme's danger colour, so it stands out on top of the accent. */
val OverRed = Color(0xFFE5383B)

/** A food or meal in a list: name, details, calories and protein. */
@Composable
fun FoodLine(name: String, detail: String, calories: Double, protein: Double?, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = TextLo)
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(formatCalories(calories))
            Text(protein?.let { "${formatGrams(it)} protein" } ?: "—", style = MaterialTheme.typography.bodySmall, color = TextLo)
        }
        trailing()
    }
}
