package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

// Gym equipment for the side view. Sizes are in the same units as the figure.

internal fun DrawScope.rod(a: Offset, b: Offset, width: Float, color: Color) = drawLine(color, a, b, width, StrokeCap.Round)

internal fun SideScene.floor(from: Float, to: Float) = drawLine(c.floor, Offset(from, FLOOR), Offset(to, FLOOR), 2f)

internal fun SideScene.frame(x1: Float, y1: Float, x2: Float, y2: Float, width: Float = 9f) =
    rod(Offset(x1, y1), Offset(x2, y2), width, c.frame)

/** A flat bench with its top at [y]. */
internal fun SideScene.bench(from: Float, to: Float, y: Float) {
    box(from + 18, y + 8, 9f, FLOOR - y - 8, c.frame)
    box(to - 27, y + 8, 9f, FLOOR - y - 8, c.frame)
    box(from, y, to - from, 13f, c.pad, 6f)
}

/** A seat on one post. */
internal fun SideScene.seat(from: Float, to: Float, y: Float) {
    box((from + to) / 2 - 6, y + 8, 12f, FLOOR - y - 8, c.frame)
    box(from, y, to - from, 13f, c.pad, 6f)
}

/** A pad along the body, from x1 to x2 in body coordinates; behind the back, or against the chest if [chest]. */
internal fun SideScene.bodyPad(x1: Float, x2: Float, chest: Boolean = false) {
    val y = if (chest) 42f else -37f
    rod(start.onBody(x1, y), start.onBody(x2, y), 14f, c.pad)
}

/** The far end of a barbell, drawn before the body. */
internal fun SideScene.farPlate(at: Offset = j.hand, radius: Float = 50f) {
    val o = Offset(at.x - 6, at.y - 3)
    drawCircle(c.farPlate, radius, o)
    drawCircle(c.farPlateEdge, radius, o, style = Stroke(3f))
}

/** The near end, see-through so the body behind it stays visible. */
internal fun SideScene.plate(at: Offset = j.hand, radius: Float = 50f) {
    drawCircle(c.steel, radius, at, alpha = 0.25f)
    drawCircle(c.plateEdge, radius, at, style = Stroke(3.5f))
    drawCircle(c.plateEdge, radius * 0.75f, at, alpha = 0.45f, style = Stroke(1.5f))
    drawCircle(c.steel, 13f, at)
    drawCircle(c.bar, 6f, at)
}

/** Weights on a bar seen edge-on: a slab from [a] to [b]. */
internal fun SideScene.slab(a: Offset, b: Offset, height: Float) {
    drawLine(c.plateEdge, a, b, height + 3f)
    drawLine(c.plateMoving, a + (b - a) * 0.12f, a + (b - a) * 0.88f, height)
}

/** A dumbbell seen from the side, with its handle at [turn] degrees from level. */
internal fun SideScene.dumbbell(at: Offset = j.hand, turn: Float = 0f, far: Boolean = false) {
    val weight = if (far) c.farPlate else c.plateMoving
    val edge = if (far) c.farPlateEdge else c.plateEdge
    dumbbellShape(at, turn, weight, edge, if (far) null else c.bar)
}

/** Two weights with a handle between them, level unless [turn]ed. */
internal fun DrawScope.dumbbellShape(at: Offset, turn: Float, weight: Color, edge: Color, handle: Color?) = placed(at, turn) {
    if (handle != null) box(-22f, -3f, 44f, 6f, handle)
    for (side in intArrayOf(-1, 1)) {
        val x = if (side < 0) -34f else 13f
        box(x, -15f, 21f, 30f, weight, 5f)
        drawRoundRect(
            edge, Offset(x, -15f), Size(21f, 30f), CornerRadius(5f), style = Stroke(1.5f),
        )
    }
}

/** A dumbbell pointing at the viewer, so only its end shows. */
internal fun SideScene.dumbbellEnd(at: Offset = j.hand, far: Boolean = false) {
    drawCircle(if (far) c.farPlate else c.plateMoving, 17f, at, alpha = if (far) 1f else 0.85f)
    drawCircle(if (far) c.farPlateEdge else c.plateEdge, 17f, at, style = Stroke(2f))
    if (!far) drawCircle(c.bar, 5f, at)
}

/** The end of a bar or handle held in the fist. */
internal fun SideScene.grip(at: Offset = j.hand, radius: Float = 5.5f) {
    drawCircle(c.bar, radius, at)
    drawCircle(c.armEdge, radius, at, style = Stroke(1.2f))
}

internal fun SideScene.pulley(at: Offset) {
    drawCircle(c.steel, 11f, at)
    drawCircle(c.dark1, 4f, at)
}

internal fun SideScene.cable(from: Offset, to: Offset) = drawLine(c.cable, from, to, 2.2f)

/** A weight stack whose left edge is at [x], with the lifted plates [up] from the rest. */
internal fun SideScene.stack(x: Float, up: Float, top: Float = 20f) {
    box(x, top, 9f, FLOOR - top - 6, c.frame)
    box(x + 61, top, 9f, FLOOR - top - 6, c.frame)
    box(x, top - 3, 70f, 10f, c.frame)
    box(x - 4, FLOOR - 9, 82f, 9f, c.frame)
    for (i in 4 until 8) box(x + 11, 322f + i * 13, 48f, 11.5f, c.plateStill)
    val lift = up.coerceIn(0f, 300f - top)
    cable(Offset(x + 35, top + 5), Offset(x + 35, 320f - lift))
    for (i in 0 until 4) box(x + 11, 322f + i * 13 - lift, 48f, 11.5f, c.plateMoving)
}

/** A cable machine in front of the figure: stack, [pulley][at], and a cable to [to] that lifts the weights. */
internal fun SideScene.cableMachine(at: Offset, to: Offset, toAtStart: Offset, x: Float = at.x - 78) {
    stack(x, 6f + kotlin.math.abs(gap(at, to) - gap(at, toAtStart)))
    rod(Offset(x + 66, at.y), at, 6f, c.steel)
    pulley(at)
    cable(at, to)
}

/** A cable machine behind the figure, with its stack to the right of the pulley [at]. */
internal fun SideScene.rearCableMachine(at: Offset, to: Offset, toAtStart: Offset) {
    val x = at.x + 14
    stack(x, 6f + kotlin.math.abs(gap(at, to) - gap(at, toAtStart)))
    rod(Offset(x + 4, at.y), at, 6f, c.steel)
    pulley(at)
    cable(at, to)
}

/** A kettlebell hanging from the hand, in line with the arm. */
internal fun SideScene.kettlebell(at: Offset = j.hand, turn: Float = j.arm.turn) = kettlebellShape(at, turn, c)

private fun DrawScope.kettlebellShape(at: Offset, turn: Float, colors: PreviewColors) = placed(at, turn) {
    drawLine(colors.bar, Offset(-9f, 0f), Offset(9f, 0f), 7f, StrokeCap.Round)
    for (side in floatArrayOf(-1f, 1f)) drawLine(colors.bar, Offset(9f * side, 0f), Offset(13f * side, 18f), 6f, StrokeCap.Round)
    drawCircle(colors.plateMoving, 21f, Offset(0f, 33f))
    drawCircle(colors.plateEdge, 21f, Offset(0f, 33f), style = Stroke(2f))
}
