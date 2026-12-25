package com.boohat.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Line
import com.boohat.app.ui.theme.TextLo

/**
 * Minimal line chart: one series, three labelled grid lines. Points are evenly spaced unless
 * [positions] (ascending, one per value) says where each belongs, e.g. its day.
 */
@Composable
fun LineChart(
    values: List<Double>,
    modifier: Modifier = Modifier,
    positions: List<Double>? = null,
    /** The least the vertical axis covers, so tiny changes don't look huge. */
    minRange: Double = 0.0,
    labelFor: (Double) -> String,
) {
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(color = TextLo, fontSize = 11.sp)
    // Theme colours, read here because the drawing code below runs outside composition.
    val gridColor = Line
    val accent = Accent
    val ink = Ink

    Canvas(modifier) {
        if (values.isEmpty()) return@Canvas

        val leftPad = 44.dp.toPx()
        val topPad = 10.dp.toPx()
        val bottomPad = 10.dp.toPx()
        val chartW = size.width - leftPad
        val chartH = size.height - topPad - bottomPad

        var minV = values.min()
        var maxV = values.max()
        if (maxV - minV < 1e-6) {
            minV -= 1.0
            maxV += 1.0
        }
        if (maxV - minV < minRange) {
            val middle = (minV + maxV) / 2
            minV = middle - minRange / 2
            maxV = middle + minRange / 2
        }
        val pad = (maxV - minV) * 0.1
        minV = (minV - pad).coerceAtLeast(0.0)
        maxV += pad
        val range = maxV - minV

        val span = positions?.takeIf { it.size == values.size }?.let { it.last() - it.first() } ?: 0.0
        fun xAt(i: Int): Float = leftPad + when {
            values.size == 1 -> chartW / 2f
            positions != null && span > 0 -> (chartW * ((positions[i] - positions.first()) / span)).toFloat()
            else -> chartW * i / (values.size - 1)
        }

        fun yAt(v: Double): Float =
            topPad + chartH * (1f - ((v - minV) / range).toFloat())

        // Grid + labels
        for (g in 0..2) {
            val v = minV + range * g / 2.0
            val y = yAt(v)
            drawLine(gridColor, Offset(leftPad, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            val layout = measurer.measure(labelFor(v), labelStyle)
            drawText(layout, topLeft = Offset(0f, y - layout.size.height / 2f))
        }

        if (values.size > 1) {
            val line = Path()
            values.forEachIndexed { i, v ->
                if (i == 0) line.moveTo(xAt(i), yAt(v)) else line.lineTo(xAt(i), yAt(v))
            }
            val area = Path().apply {
                addPath(line)
                lineTo(xAt(values.lastIndex), topPad + chartH)
                lineTo(xAt(0), topPad + chartH)
                close()
            }
            drawPath(
                area,
                Brush.verticalGradient(
                    listOf(accent.copy(alpha = 0.25f), Color.Transparent),
                    startY = topPad,
                    endY = topPad + chartH,
                ),
            )
            drawPath(
                line,
                color = accent,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        values.forEachIndexed { i, v ->
            val c = Offset(xAt(i), yAt(v))
            drawCircle(ink, radius = 5.dp.toPx(), center = c)
            drawCircle(accent, radius = 3.5.dp.toPx(), center = c)
        }
    }
}
