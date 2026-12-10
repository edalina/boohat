package com.boohat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo

/** Rest choices offered for an exercise. null = app default, 0 = no timer. */
private val restOptions: List<Int?> = listOf(null, 0, 30, 45, 60, 75, 90, 120, 150, 180, 240, 300)

/** Short text for a rest setting, e.g. "1:30", "Off" or "Default 1:30". */
fun restLabel(seconds: Int?, defaultSeconds: Int): String = when (seconds) {
    null -> "Default ${formatClock(defaultSeconds)}"
    0 -> "Off"
    else -> formatClock(seconds)
}

/** Small tappable "⏱ 1:30" chip that opens the rest picker. */
@Composable
fun RestChip(seconds: Int?, defaultSeconds: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val custom = seconds != null
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Panel2)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Icon(
            Icons.Rounded.Timer,
            contentDescription = null,
            tint = if (custom) Accent else TextLo,
            modifier = Modifier.size(14.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            "Rest ${restLabel(seconds, defaultSeconds)}",
            style = MaterialTheme.typography.labelMedium,
            color = if (custom) TextHi else TextLo,
        )
    }
}

@Composable
fun RestPickerDialog(
    exerciseName: String,
    current: Int?,
    defaultSeconds: Int,
    onPick: (Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = {
            Text("Rest time", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            LazyColumn(Modifier.heightIn(max = 420.dp)) {
                item {
                    Text(
                        "After each set of $exerciseName",
                        color = TextLo,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                items(restOptions) { option ->
                    val selected = option == current
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .clickable {
                                onPick(option)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                    ) {
                        Text(
                            when (option) {
                                null -> "App default (${formatClock(defaultSeconds)})"
                                0 -> "Off: no timer"
                                else -> formatClock(option)
                            },
                            color = if (selected) Accent else TextHi,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(22.dp).clip(CircleShape).background(Accent),
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Ink, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextLo) }
        },
    )
}

/**
 * kg / lb switch for one exercise. Tapping flips the unit; logged weights are stored in kg,
 * so they're converted automatically (100 kg shows as 220.46 lb).
 */
@Composable
fun UnitChip(useLbs: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(Panel2)
            .clickable(onClickLabel = "Switch to ${unitLabel(!useLbs)}", onClick = onToggle)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        listOf(false, true).forEachIndexed { index, lbs ->
            if (index > 0) Text(" / ", style = MaterialTheme.typography.labelMedium, color = TextLo)
            Text(
                unitLabel(lbs),
                style = MaterialTheme.typography.labelMedium,
                color = if (lbs == useLbs) Accent else TextLo,
            )
        }
    }
}
