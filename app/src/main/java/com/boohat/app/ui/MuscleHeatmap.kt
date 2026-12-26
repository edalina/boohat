package com.boohat.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boohat.app.data.Muscle
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.Panel2
import com.boohat.app.ui.theme.TextHi
import com.boohat.app.ui.theme.TextLo
import kotlin.math.roundToInt

/**
 * Body map (front and back) shaded by points per muscle, then a list of the points.
 * [missingLabel], if set, adds a line naming the muscles that got no points ("Not trained: …").
 */
@Composable
fun MuscleSummary(
    points: Map<Muscle, Double>,
    modifier: Modifier = Modifier,
    missingLabel: String? = null,
) {
    val max = points.values.maxOrNull() ?: 0.0
    Column(modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth(),
        ) {
            BodyFigure("FRONT", FrontShapes, points, max, Modifier.weight(1f, fill = false).width(120.dp))
            BodyFigure("BACK", BackShapes, points, max, Modifier.weight(1f, fill = false).width(120.dp))
        }
        Spacer(Modifier.height(14.dp))
        val ranked = points.entries.sortedWith(compareByDescending<Map.Entry<Muscle, Double>> { it.value }.thenBy { it.key.ordinal })
        ranked.forEach { (muscle, value) -> PointsRow(muscle.label, value, if (max > 0) (value / max).toFloat() else 0f) }
        if (missingLabel != null) {
            val missing = Muscle.entries.filter { (points[it] ?: 0.0) <= 0.0 }
            if (missing.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "$missingLabel: " + missing.joinToString(", ") { it.label },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLo,
                )
            }
        }
    }
}

/** "3", "1.5": points are whole or half sets. */
fun formatPoints(value: Double): String =
    if (value == value.roundToInt().toDouble()) value.roundToInt().toString() else "%.1f".format(value)

@Composable
private fun PointsRow(label: String, value: Double, fraction: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextHi, modifier = Modifier.width(96.dp))
        Box(
            Modifier
                .weight(1f)
                .height(8.dp)
                .background(Panel2, RoundedCornerShape(4.dp)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0.03f, 1f))
                    .fillMaxHeight()
                    .background(heatColor(fraction), RoundedCornerShape(4.dp)),
            )
        }
        Text(
            formatPoints(value),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextHi,
            textAlign = TextAlign.End,
            modifier = Modifier.width(44.dp),
        )
    }
}

/** From the empty colour towards the accent; even a little work shows clearly. */
@Composable
private fun heatColor(fraction: Float): Color = lerp(Panel2, Accent, 0.3f + 0.7f * fraction.coerceIn(0f, 1f))

@Composable
private fun BodyFigure(label: String, shapes: List<BodyShape>, points: Map<Muscle, Double>, max: Double, modifier: Modifier) {
    // Colours are read here, in composition; the Canvas lambda below can't read theme values.
    val empty = Panel2
    val neutral = Line
    val accent = Accent
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(BOX_W / BOX_H)) {
            val s = size.width / BOX_W
            for (shape in shapes) {
                val fill = when (val m = shape.muscle) {
                    null -> neutral
                    else -> {
                        val p = points[m] ?: 0.0
                        if (p <= 0.0 || max <= 0.0) empty else lerp(empty, accent, 0.3f + 0.7f * (p / max).toFloat())
                    }
                }
                when (shape) {
                    is BodyShape.Oval -> drawOval(
                        fill,
                        topLeft = Offset((shape.cx - shape.rx) * s, (shape.cy - shape.ry) * s),
                        size = Size(shape.rx * 2 * s, shape.ry * 2 * s),
                    )
                    is BodyShape.Poly -> {
                        drawPath(polyPath(shape.points, s, mirror = false), fill)
                        if (shape.mirrored) drawPath(polyPath(shape.points, s, mirror = true), fill)
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp, color = TextLo)
    }
}

private fun polyPath(points: FloatArray, scale: Float, mirror: Boolean): Path = Path().apply {
    for (i in points.indices step 2) {
        val x = (if (mirror) BOX_W - points[i] else points[i]) * scale
        val y = points[i + 1] * scale
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

// ---------- The figures ----------
// Drawn on a 100 × 190 grid, angular to match the logo. Most shapes are drawn on the left and mirrored.

private const val BOX_W = 100f
private const val BOX_H = 190f

private sealed interface BodyShape {
    val muscle: Muscle?

    class Poly(override val muscle: Muscle?, val points: FloatArray, val mirrored: Boolean = true) : BodyShape
    class Oval(override val muscle: Muscle?, val cx: Float, val cy: Float, val rx: Float, val ry: Float) : BodyShape
}

private fun p(muscle: Muscle?, vararg xy: Float) = BodyShape.Poly(muscle, xy)

private val Head = BodyShape.Oval(null, 50f, 11f, 8f, 10f)
private val Neck = BodyShape.Poly(null, floatArrayOf(45f, 19f, 55f, 19f, 56f, 25f, 44f, 25f), mirrored = false)
private val SideDelt = p(Muscle.SIDE_DELTS, 31f, 29f, 27f, 32f, 25f, 40f, 28f, 45f, 30f, 44f, 29f, 36f)
private val Forearm = p(Muscle.FOREARMS, 30f, 65f, 26f, 64f, 21f, 78f, 20f, 84f, 24f, 85f, 28f, 76f)
private val Hand = p(null, 24f, 87f, 20f, 87f, 18f, 94f, 22f, 95f)

private val FrontShapes: List<BodyShape> = listOf(
    Head, Neck,
    p(Muscle.TRAPS, 45f, 22f, 45f, 27f, 37f, 28f),
    p(Muscle.CHEST, 49f, 29f, 38f, 29f, 35f, 34f, 36f, 44f, 42f, 47f, 49f, 46f),
    p(Muscle.FRONT_DELTS, 37f, 28f, 31f, 29f, 29f, 36f, 30f, 44f, 35f, 36f),
    SideDelt,
    p(Muscle.BICEPS, 33f, 43f, 28f, 46f, 25f, 58f, 27f, 63f, 31f, 62f, 33f, 53f),
    Forearm, Hand,
    p(Muscle.OBLIQUES, 37f, 46f, 41f, 48f, 42f, 62f, 41f, 78f, 39f, 82f, 37f, 70f, 36f, 56f),
    p(Muscle.ABS, 43f, 48f, 49f, 48f, 49f, 56f, 43f, 56f),
    p(Muscle.ABS, 43f, 58f, 49f, 58f, 49f, 66f, 43f, 66f),
    p(Muscle.ABS, 43f, 68f, 49f, 68f, 49f, 76f, 43f, 76f),
    p(Muscle.ABS, 43f, 78f, 49f, 78f, 49f, 88f, 45f, 84f),
    p(Muscle.ADDUCTORS, 45f, 90f, 49f, 94f, 49f, 104f, 47.5f, 114f, 46f, 102f),
    p(Muscle.QUADS, 37f, 86f, 43.5f, 89f, 45f, 102f, 47f, 118f, 45f, 130f, 40f, 132f, 37f, 124f, 35f, 106f),
    p(null, 40f, 134f, 46f, 134f, 45f, 138f, 40f, 138f),
    p(Muscle.CALVES, 39f, 140f, 46f, 140f, 45f, 158f, 43f, 176f, 40f, 176f, 38f, 158f),
    p(null, 40f, 178f, 44f, 178f, 45f, 186f, 37f, 186f),
)

private val BackShapes: List<BodyShape> = listOf(
    Head, Neck,
    p(Muscle.TRAPS, 49f, 20f, 45f, 21f, 36f, 29f, 42f, 32f, 49f, 42f),
    p(Muscle.REAR_DELTS, 37f, 28f, 31f, 29f, 29f, 36f, 30f, 44f, 35f, 36f),
    SideDelt,
    p(Muscle.UPPER_BACK, 42f, 33f, 37f, 31f, 36f, 36f, 39f, 43f, 49f, 49f, 49f, 44f),
    p(Muscle.LATS, 36f, 38f, 35f, 48f, 37f, 60f, 42f, 70f, 46f, 62f, 44f, 53f, 38f, 45f),
    p(Muscle.LOWER_BACK, 49f, 51f, 46f, 57f, 44f, 70f, 43f, 78f, 49f, 82f),
    p(Muscle.TRICEPS, 33f, 43f, 28f, 46f, 25f, 58f, 27f, 63f, 31f, 62f, 33f, 53f),
    Forearm, Hand,
    p(Muscle.GLUTES, 49f, 85f, 41f, 80f, 36f, 88f, 37f, 98f, 42f, 102f, 49f, 100f),
    p(Muscle.HAMSTRINGS, 36f, 101f, 42f, 105f, 48f, 103f, 47f, 118f, 45f, 130f, 40f, 132f, 37f, 122f, 35f, 108f),
    p(Muscle.CALVES, 39f, 136f, 46f, 136f, 47f, 150f, 44f, 168f, 41f, 168f, 38f, 150f),
    p(null, 40f, 170f, 45f, 170f, 45f, 186f, 37f, 186f),
)
