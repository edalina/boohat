@file:OptIn(ExperimentalMaterial3Api::class)

package com.boohat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boohat.app.BooHatApp
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToLong

// ---------- App access ----------

@Composable
fun rememberApp(): BooHatApp {
    val context = LocalContext.current
    return remember(context) { context.applicationContext as BooHatApp }
}

/** Current time, refreshed every [intervalMs]. */
@Composable
fun rememberNow(intervalMs: Long = 1000L): Long {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(intervalMs) {
        while (true) {
            now = System.currentTimeMillis()
            delay(intervalMs)
        }
    }
    return now
}

// ---------- Formatting ----------

/**
 * The app-wide unit from Settings: used for exercises added from now on and for totals that mix
 * exercises (e.g. workout volume). Each exercise in a workout or routine has its own unit.
 * Weights are always stored in kg and converted for display, so switching a unit never loses data.
 */
object Units {
    var lbs by mutableStateOf(false)
    val label: String get() = unitLabel(lbs)
}

fun unitLabel(lbs: Boolean): String = if (lbs) "lb" else "kg"

const val LB_PER_KG = 2.20462262185

/** kg (as stored) → the unit the user sees. */
fun toDisplay(kg: Double, lbs: Boolean = Units.lbs): Double = if (lbs) kg * LB_PER_KG else kg

/** A number the user typed (in their unit) → kg for storage. */
fun fromDisplay(value: Double?, lbs: Boolean = Units.lbs): Double? = value?.let { if (lbs) it / LB_PER_KG else it }

/** A plain number with up to 2 decimals, e.g. "60", "62.5". */
fun formatNumber(value: Double): String {
    val text = "%.2f".format(Locale.US, value).trimEnd('0').trimEnd('.')
    return if (text == "-0") "0" else text
}

/** A stored kg weight shown in the user's unit, without the unit. */
fun formatWeight(weight: Double?, lbs: Boolean = Units.lbs): String = weight?.let { formatNumber(toDisplay(it, lbs)) } ?: ""

/** Compact form for tight columns, e.g. "60×8" or "BW×12". */
fun formatSetShort(weight: Double?, reps: Int?, lbs: Boolean = Units.lbs): String {
    val w = if (weight == null || weight == 0.0) "BW" else formatWeight(weight, lbs)
    return "$w×${reps ?: 0}"
}

/** Long form, e.g. "60 kg × 8" or "12 reps". */
fun formatSetLong(weight: Double?, reps: Int?, lbs: Boolean = Units.lbs): String =
    if (weight == null || weight == 0.0) "${reps ?: 0} reps" else "${formatWeight(weight, lbs)} ${unitLabel(lbs)} × ${reps ?: 0}"

fun formatVolume(volume: Double, lbs: Boolean = Units.lbs): String =
    "%,d %s".format(Locale.US, toDisplay(volume, lbs).roundToLong(), unitLabel(lbs))

fun formatClock(totalSeconds: Int): String = "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)

fun formatElapsed(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

fun formatDuration(ms: Long): String {
    val minutes = (ms / 60_000).coerceAtLeast(0)
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h > 0 -> "${h}h ${m}m"
        minutes < 1 -> "<1m"
        else -> "${m}m"
    }
}

private val dateTimeFormat = DateTimeFormatter.ofPattern("EEE, MMM d · h:mm a", Locale.getDefault())
private val shortDateFormat = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
private val dayFormat = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())

fun formatDateTime(ms: Long): String =
    dateTimeFormat.format(Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()))

fun formatShortDate(ms: Long): String =
    shortDateFormat.format(Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()))

fun formatDay(ms: Long): String =
    dayFormat.format(Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()))

fun defaultWorkoutName(): String = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
    in 4..11 -> "Morning workout"
    in 12..16 -> "Afternoon workout"
    else -> "Evening workout"
}

// ---------- Input sanitising ----------

private val decimalPattern = Regex("^\\d{0,4}([.]\\d{0,2})?$")
private val intPattern = Regex("^\\d{0,3}$")

/** Returns the cleaned text, or null if the change should be rejected. */
fun sanitizeDecimal(input: String): String? {
    val text = input.replace(',', '.')
    return if (decimalPattern.matches(text)) text else null
}

fun sanitizeInt(input: String): String? = if (intPattern.matches(input)) input else null

// ---------- Shared components ----------

@Composable
fun bhTopBarColors() = TopAppBarDefaults.topAppBarColors(
    containerColor = Ink,
    scrolledContainerColor = Ink,
    titleContentColor = TextHi,
    navigationIconContentColor = TextHi,
    actionIconContentColor = TextHi,
)

@Composable
fun BhTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
            }
        },
        actions = actions,
        colors = bhTopBarColors(),
    )
}

@Composable
fun bhTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Accent,
    unfocusedBorderColor = Line,
    focusedLabelColor = Accent,
    cursorColor = Accent,
    focusedContainerColor = Panel,
    unfocusedContainerColor = Panel,
)

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp),
    )
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.5.sp,
        color = TextLo,
        modifier = modifier,
    )
}

@Composable
fun EmptyCard(title: String, body: String) {
    Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = TextLo)
        }
    }
}

@Composable
fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(color = Panel, shape = CardShape, modifier = modifier) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            SectionLabel(label)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = Accent)
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text(title) },
        text = { Text(text, color = TextLo) },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onConfirm()
            }) {
                Text(
                    confirmLabel,
                    color = if (destructive) MaterialTheme.colorScheme.error else Accent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextLo) }
        },
    )
}

/** Small boxed number input used in set rows. */
@Composable
fun CompactNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    decimal: Boolean,
    modifier: Modifier = Modifier,
) {
    val style = MaterialTheme.typography.bodyLarge.copy(
        color = TextHi,
        textAlign = TextAlign.Center,
        fontWeight = FontWeight.SemiBold,
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = style,
        cursorBrush = SolidColor(Accent),
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
            imeAction = ImeAction.Next,
        ),
        modifier = modifier.height(38.dp),
        decorationBox = { inner ->
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(4.dp))
                    .background(Panel2),
                contentAlignment = Alignment.Center,
            ) {
                if (value.isEmpty()) {
                    Text(placeholder, style = style.copy(color = TextLo.copy(alpha = 0.7f)))
                }
                inner()
            }
        },
    )
}
