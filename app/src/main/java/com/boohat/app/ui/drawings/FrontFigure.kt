package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.boohat.app.data.ExerciseEntity
import com.boohat.app.data.Muscle
import com.boohat.app.data.MuscleMap
import com.boohat.app.data.RepTiming
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * The same figure seen from the front or from behind, for exercises that move sideways. The body's centre line
 * is x = 0. Depth (z) points out of the figure's chest, so arms can reach forwards: they're worked out in three
 * dimensions and then drawn flat.
 */

internal data class Point3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(o: Point3) = Point3(x + o.x, y + o.y, z + o.z)
    operator fun minus(o: Point3) = Point3(x - o.x, y - o.y, z - o.z)
    operator fun times(k: Float) = Point3(x * k, y * k, z * k)
    fun dot(o: Point3) = x * o.x + y * o.y + z * o.z
    val length get() = sqrt(dot(this))
    val flat get() = Offset(x, y)
}

private fun mix(a: Point3, b: Point3, p: Float) = a + (b - a) * p

/** Finds the elbow or knee between [a] and [b], bending towards [pole]. */
private fun joint(a: Point3, b: Point3, first: Float, second: Float, pole: Point3): Point3 {
    val line = b - a
    val d = line.length.coerceIn(1f, first + second - 0.4f)
    val u = line * (1f / line.length.coerceAtLeast(1f))
    val along = (first * first - second * second + d * d) / (2 * d)
    val side = pole - u * pole.dot(u)
    return a + u * along + side * (sqrt(max(0f, first * first - along * along)) / side.length.coerceAtLeast(0.01f))
}

/** Where a hand is, measured from the shoulder. Written for the right of the picture; the left mirrors it. */
internal sealed interface Reach {
    /** [x] outwards, [y] down, [z] forwards. */
    data class To(val x: Float, val y: Float, val z: Float) : Reach

    /** A nearly straight arm: [out] is 0 down, 90 level, 180 up; [forward] is 0 to the side, 90 straight ahead. */
    data class Arc(val out: Float, val forward: Float, val length: Float = 138f) : Reach
}

/**
 * One end of a movement. [elbow] is the way the elbow points (outwards, down, forwards).
 * [height] squashes the torso when it leans towards or away from the viewer, and [turn] rotates the shoulders.
 */
internal class FrontPose(
    val hip: Offset,
    val hand: Reach,
    val otherHand: Reach? = null,
    val elbow: Point3 = Point3(0.3f, 1f, -0.3f),
    val foot: Point3,
    val knee: Point3 = Point3(0.25f, 0f, 1f),
    val height: Float = 1f,
    val turn: Float = 0f,
    val shrug: Float = 0f,
    /** How much farther forward the hands go halfway, so long arms swing round instead of cutting across. */
    val swing: Float = 0f,
)

internal enum class View(val label: String) { FRONT("From the front"), BACK("From behind"), ABOVE("From above") }

internal class FrontLimb(val top: Point3, val mid: Point3, val end: Point3)

internal class FrontJoints(a: FrontPose, b: FrontPose, p: Float) {
    val hip = mix(a.hip, b.hip, p)
    val height = mix(a.height, b.height, p)
    val turn = mix(a.turn, b.turn, p)
    val shrug = mix(a.shrug, b.shrug, p)

    /** The middle of the shoulders. */
    val chest = Offset(hip.x, hip.y - SPINE * height)
    val rightArm = arm(a, b, p, 1f)
    val leftArm = arm(a, b, p, -1f)
    val rightLeg = leg(a, b, p, 1f)
    val leftLeg = leg(a, b, p, -1f)
    val hands get() = mix(rightArm.end, leftArm.end, 0.5f)

    /** A spot on the torso: [x] across, [y] down from the shoulders. The hips turn less than the shoulders. */
    fun onBody(x: Float, y: Float): Offset {
        val upper = (1 - y / 100f).coerceIn(0f, 1f)
        val lift = if (kotlin.math.abs(x) > 20f) shrug * (1 - y / 30f).coerceIn(0f, 1f) else 0f
        return Offset(
            chest.x + x * cos(turn * upper * RAD) + sin(turn * upper * RAD) * 14f,
            chest.y + (y - lift) * height,
        )
    }

    private fun arm(a: FrontPose, b: FrontPose, p: Float, side: Float): FrontLimb {
        val s = onBody(41f * side, 4f).let { Point3(it.x, it.y, 41f * -side * sin(turn * RAD)) }
        val from = if (side < 0) a.otherHand ?: a.hand else a.hand
        val to = if (side < 0) b.otherHand ?: b.hand else b.hand
        val offset = if (from is Reach.Arc && to is Reach.Arc) {
            place(Reach.Arc(mix(from.out, to.out, p), mix(from.forward, to.forward, p), mix(from.length, to.length, p)))
        } else {
            mix(place(from), place(to), p) + Point3(0f, 0f, a.swing * sin(p * 180f * RAD))
        }
        val limit = UPPER + FORE - 1f
        val fit = if (offset.length > limit) offset * (limit / offset.length) else offset
        val hand = s + Point3(fit.x * side, fit.y, fit.z)
        val pole = mix(a.elbow, b.elbow, p)
        return FrontLimb(s, joint(s, hand, UPPER, FORE, Point3(pole.x * side, pole.y, pole.z)), hand)
    }

    private fun place(r: Reach) = when (r) {
        is Reach.To -> Point3(r.x, r.y, r.z)
        is Reach.Arc -> Point3(
            sin(r.out * RAD) * cos(r.forward * RAD), cos(r.out * RAD), sin(r.out * RAD) * sin(r.forward * RAD),
        ) * r.length
    }

    private fun leg(a: FrontPose, b: FrontPose, p: Float, side: Float): FrontLimb {
        val h = Point3(hip.x + 20f * side, hip.y + 4f, 0f)
        val f = mix(a.foot, b.foot, p)
        val ankle = Point3(f.x * side, f.y, f.z)
        val pole = mix(a.knee, b.knee, p)
        return FrontLimb(h, joint(h, ankle, THIGH, SHIN, Point3(pole.x * side, pole.y, pole.z)), ankle)
    }
}

internal class FrontScene(private val scope: DrawScope, val c: PreviewColors, val j: FrontJoints, val start: FrontJoints, val p: Float) :
    DrawScope by scope

internal class FrontDrawing(
    name: String,
    frame: Frame,
    timing: RepTiming,
    description: String,
    private val from: FrontPose,
    private val to: FrontPose,
    private val sight: View = View.FRONT,
    /** Only the arm on the right of the picture works. */
    private val oneArm: Boolean = false,
    private val behind: FrontScene.() -> Unit = {},
    private val inFront: FrontScene.() -> Unit = {},
) : ExerciseDrawing(frame.left, frame.top, frame.width, frame.height, timing, description) {
    private val targets = MuscleMap.targetsOf(ExerciseEntity(name = name, muscleGroup = ""))
    private val back = sight == View.BACK || (sight == View.ABOVE && Muscle.REAR_DELTS in targets.main)
    private val start by lazy { jointsAt(0f) }
    override val view get() = sight.label

    fun jointsAt(p: Float) = FrontJoints(from, to, p)

    override fun DrawScope.draw(p: Float, c: PreviewColors) {
        val j = jointsAt(p)
        val scene = FrontScene(this, c, j, start, p)
        fun colorOf(m: Muscle): Color? = when (m) {
            in targets.main -> c.main(p)
            in targets.helpers -> c.helper(p)
            else -> null
        }
        val toward = if (back) -1f else 1f
        val arms = listOf(j.leftArm to -1f, j.rightArm to 1f)
        fun away(arm: FrontLimb) = (arm.mid.z + arm.end.z) * toward < -8f
        fun armColor(side: Float): (Muscle) -> Color? = if (oneArm && side < 0) { _ -> null } else ::colorOf
        scene.behind()
        arms.filter { away(it.first) }.forEach { (arm, side) -> arm(c, arm, side, armColor(side)) }
        // Bent legs that point at the viewer hide part of the body.
        val legsInFront = !back && j.rightLeg.mid.z > 40f
        if (legsInFront) torso(c, j, ::colorOf)
        leg(c, j.leftLeg, -1f, ::colorOf)
        leg(c, j.rightLeg, 1f, ::colorOf)
        if (!legsInFront) torso(c, j, ::colorOf)
        // From the front, only the outer edge of the glutes shows, and it wraps round the top of the legs.
        if (!back) colorOf(Muscle.GLUTES)?.let { color -> for (s in floatArrayOf(-1f, 1f)) muscle(half(j, FrontParts.HIP_SIDE, s), color, c) }
        arms.filterNot { away(it.first) }.forEach { (arm, side) -> arm(c, arm, side, armColor(side)) }
        scene.inFront()
    }

    /** Half of a torso outline: [side] is 1 for the right of the picture, -1 to mirror it. */
    private fun half(j: FrontJoints, s: FloatArray, side: Float) = smooth(FloatArray(s.size) { i ->
        val o = j.onBody(s[i - i % 2] * side, s[i - i % 2 + 1])
        if (i % 2 == 0) o.x else o.y
    })

    private fun DrawScope.torso(c: PreviewColors, j: FrontJoints, colorOf: (Muscle) -> Color?) {
        fun side(s: FloatArray, side: Float) = half(j, s, side)
        val outline = FrontParts.OUTLINE
        val whole = FloatArray(outline.size * 2)
        for (i in outline.indices step 2) {
            val r = j.onBody(outline[i], outline[i + 1])
            val l = j.onBody(-outline[i], outline[i + 1])
            whole[i] = r.x
            whole[i + 1] = r.y
            whole[whole.size - 2 - i] = l.x
            whole[whole.size - 1 - i] = l.y
        }
        drawPath(smooth(whole), c.skin)
        val still = if (back) FrontParts.BACK_STILL else FrontParts.FRONT_STILL
        for (s in floatArrayOf(-1f, 1f)) still.forEach { drawPath(side(it, s), c.muscle) }
        for (s in floatArrayOf(-1f, 1f)) drawPath(side(FrontParts.SHORTS, s), c.shorts)
        val working = if (back) FrontParts.BACK else FrontParts.FRONT
        working.forEach { (m, shape) ->
            colorOf(m)?.let { color -> for (s in floatArrayOf(-1f, 1f)) muscle(side(shape, s), color, c) }
        }
        val waist = listOf(j.onBody(-36f, 107f), j.onBody(0f, 112f), j.onBody(36f, 107f)).flatMap { listOf(it.x, it.y) }
        line(smooth(waist.toFloatArray(), open = true), c.shortsEdge, 3f)
        head(c, j.onBody(0f, -34f) + Offset(sin(j.turn * RAD) * 6f, -18f))
    }

    private fun DrawScope.head(c: PreviewColors, at: Offset) = placed(at) {
        drawPath(FrontParts.HEAD, c.skin)
        for (s in floatArrayOf(-1f, 1f)) drawCircle(c.muscle, 4.5f, Offset(20f * s, 2f))
        if (back) {
            drawPath(FrontParts.HAIR_BACK, c.hair)
        } else {
            drawPath(FrontParts.HAIR, c.hair)
            FrontParts.FACE.forEach { line(it, c.armEdge, 1.6f) }
            for (s in floatArrayOf(-1f, 1f)) drawCircle(c.armEdge, 2.1f, Offset(7.5f * s, -1f))
        }
    }

    /** A limb between two joints; one that points at the viewer is drawn as a rounded stub. */
    private fun DrawScope.part(a: Offset, b: Offset, s: FloatArray, side: Float, width: Float, fill: Color, edge: Color?) {
        if (gap(a, b) < width * 1.1f) {
            if (edge != null) drawLine(edge, a, b + Offset(0.01f, 0f), width + 2.4f, StrokeCap.Round)
            drawLine(fill, a, b + Offset(0.01f, 0f), width, StrokeCap.Round)
        } else {
            val path = limb(a, b, flip(s, side))
            drawPath(path, fill)
            if (edge != null) line(path, edge)
        }
    }

    private fun flip(s: FloatArray, side: Float) = FloatArray(s.size) { if (it % 2 == 1) s[it] * side else s[it] }

    private fun DrawScope.patch(a: Offset, b: Offset, s: FloatArray, side: Float, color: Color, c: PreviewColors) {
        if (gap(a, b) > 24f) muscle(limb(a, b, flip(s, side)), color, c)
    }

    private fun DrawScope.arm(c: PreviewColors, arm: FrontLimb, side: Float, colorOf: (Muscle) -> Color?) {
        val s = arm.top.flat
        val e = arm.mid.flat
        val h = arm.end.flat
        val foreFirst = (arm.end.z - arm.top.z) * (if (back) -1f else 1f) < -20f
        fun fore() {
            part(e, h, FrontParts.FORE, side, 22f, c.arm, c.armEdge)
            colorOf(Muscle.FOREARMS)?.let { patch(e, h, FrontParts.FORE_WORKING, side, it, c) }
            drawCircle(c.arm, 11f, h)
            drawCircle(c.armEdge, 11f, h, style = Stroke(1.2f))
        }
        if (foreFirst) fore()
        part(s, e, FrontParts.UPPER, side, 27f, c.arm, c.armEdge)
        colorOf(if (back) Muscle.TRICEPS else Muscle.BICEPS)?.let { patch(s, e, FrontParts.UPPER_WORKING, side, it, c) }
        val delts = if (back) FrontParts.BACK_DELTS else FrontParts.FRONT_DELTS
        delts.forEach { (m, shape) ->
            val color = colorOf(m) ?: return@forEach
            if (gap(s, e) > 30f) {
                patch(s, e, shape, side, color, c)
            } else {
                drawCircle(color, 14f, s)
                drawCircle(c.muscleEdge, 14f, s, style = Stroke(1f))
            }
        }
        if (!foreFirst) fore()
    }

    private fun innerThigh(hip: Offset, knee: Offset, side: Float) = smooth(
        floatArrayOf(
            hip.x - 15 * side, hip.y + 4, hip.x - 3 * side, hip.y + 2, knee.x + 1 * side, knee.y - 6,
            knee.x - 3 * side, knee.y + 11, knee.x - 14 * side, knee.y + 12, hip.x - 16 * side, hip.y + 21,
        ),
    )

    private fun DrawScope.leg(c: PreviewColors, leg: FrontLimb, side: Float, colorOf: (Muscle) -> Color?) {
        val hip = leg.top.flat
        val knee = leg.mid.flat
        val ankle = leg.end.flat
        val thigh = {
            part(hip, knee, FrontParts.THIGH, side, 42f, c.skin, null)
            colorOf(if (back) Muscle.HAMSTRINGS else Muscle.QUADS)?.let { patch(hip, knee, FrontParts.THIGH_WORKING, side, it, c) }
            if (gap(hip, knee) > 46f) {
                drawPath(limb(hip, knee, flip(FrontParts.THIGH_SHORTS, side)), c.shorts)
            } else {
                drawLine(c.shorts, hip, mix(hip, knee, 0.5f), 44f, StrokeCap.Round)
            }
            // Over the shorts, so it still shows when the thigh points at the viewer.
            if (!back) colorOf(Muscle.ADDUCTORS)?.let { muscle(innerThigh(hip, knee, side), it, c) }
        }
        val shin = {
            part(knee, ankle, FrontParts.SHIN, side, 25f, c.skin, null)
            placed(ankle) { drawPath(FrontParts.SHOE, c.shoe); line(FrontParts.SOLE, c.sole, 3f) }
        }
        // Whichever is nearer goes on top.
        if ((leg.mid.z > 40f) != back) { shin(); thigh(); drawCircle(c.muscle, 13f, knee) } else { thigh(); shin() }
    }
}

private object FrontParts {
    val OUTLINE = pts("9,-32 11,-20 26,-12 42,-9 49,4 46,24 41,50 33,78 34,98 39,116 42,132 30,146 8,148 0,146")
    val SHORTS = pts("-1,108 20,110 36,105 41,120 43,136 34,150 12,152 -1,148")
    val FRONT_STILL = listOf(
        "3,12 16,6 32,6 43,13 43,26 33,37 18,40 4,35",
        "2,49 13,47 15,70 14,94 9,106 2,108",
        "9,-22 13,-14 29,-9 22,-4 10,-4",
    ).map(::pts)
    val BACK_STILL = listOf(
        "1,-26 9,-24 15,-14 34,-9 24,6 10,26 1,50",
        "6,60 16,46 30,36 42,28 41,48 33,74 20,92 6,100",
    ).map(::pts)
    val FRONT = listOf(
        Muscle.TRAPS to "9,-24 13,-16 31,-10 23,-4 10,-4",
        Muscle.CHEST to "2,12 16,5 33,5 44,13 44,27 33,38 18,42 3,37",
        Muscle.OBLIQUES to "18,50 30,46 38,52 32,72 29,86 31,102 21,106 16,88",
        Muscle.ABS to "2,48 13,46 15,58 15,82 13,98 8,106 2,107",
    ).map { (m, s) -> m to pts(s) }
    val HIP_SIDE = pts("29,101 39,106 47,120 49,134 42,139 35,128 31,114")
    val BACK = listOf(
        Muscle.LATS to "5,64 16,48 30,38 43,28 42,48 34,74 20,94 6,102",
        Muscle.UPPER_BACK to "8,32 22,8 36,4 44,12 42,27 28,36 14,46 4,56",
        Muscle.TRAPS to "1,-27 8,-25 14,-15 36,-9 24,7 10,27 1,50",
        Muscle.LOWER_BACK to "2,78 10,80 14,96 12,107 2,109",
        Muscle.GLUTES to "2,114 18,108 34,111 41,126 36,143 18,149 3,143",
    ).map { (m, s) -> m to pts(s) }
    val UPPER = pts("-.18,7 -.17,-7 -.02,-16 .2,-18 .45,-14.5 .8,-11.5 1.05,-9 1.12,0 1.05,9 .8,11 .5,14 .2,13.5 0,11")
    val UPPER_WORKING = pts(".34,8 .5,11 .72,9 .92,5 .92,-4 .72,-7 .5,-8 .38,-3")
    val FORE = pts("-.08,0 0,10 .2,13.5 .45,11.5 .8,7 1,6 1,-6 .8,-7 .45,-12 .2,-14 0,-10")
    val FORE_WORKING = pts(".02,-8 .2,-12 .45,-10 .75,-5 .8,2 .45,6 .15,7")
    val FRONT_DELTS = listOf(
        Muscle.FRONT_DELTS to "-.16,8 -.16,-3 0,-7 .22,-7 .5,-1 .36,6 .12,11",
        Muscle.SIDE_DELTS to "-.14,-6 0,-16 .2,-18 .42,-14.5 .56,-6 .3,-5 .08,-4",
    ).map { (m, s) -> m to pts(s) }
    val BACK_DELTS = listOf(
        Muscle.REAR_DELTS to "-.17,8 -.16,-5 0,-11 .24,-11 .54,-3 .36,6 .12,11",
        Muscle.SIDE_DELTS to "-.12,-7 0,-16 .2,-18 .42,-14.5 .54,-7 .3,-8 .08,-8",
    ).map { (m, s) -> m to pts(s) }
    val THIGH = pts("-.16,14 0,18 .25,19 .6,16 .9,12.5 1.05,12 1.12,0 1.05,-12 .9,-13 .6,-19 .3,-23 0,-23 -.18,-16")
    val THIGH_WORKING = pts(".36,14 .6,13 .86,9 .95,3 .9,-9 .62,-15.5 .36,-18 .4,-3")
    val THIGH_SHORTS = pts("-.18,16 0,20 .25,21 .5,19.5 .5,0 .5,-22 .3,-24.5 0,-25 -.18,-18")
    val SHIN = pts("-.06,0 0,12 .12,12 .3,15 .6,11 .95,8 1.04,0 .95,-8 .6,-12 .3,-17 .1,-13 0,-12")
    val SHOE = shape("-9,-9 9,-9 13,6 14,18 0,21 -14,18 -13,6")
    val SOLE = curve("-13,19 0,21.5 13,19")
    val HEAD = shape("0,-27 13,-24 20,-11 19,4 14,18 6,26 0,27 -6,26 -14,18 -19,4 -20,-11 -13,-24")
    val HAIR = shape("0,-30 14,-26 22,-13 20,-3 15,-13 0,-16 -15,-13 -20,-3 -22,-13 -14,-26")
    val HAIR_BACK = shape("0,-30 14,-26 22,-12 20,6 13,16 0,18 -13,16 -20,6 -22,-12 -14,-26")
    val FACE = listOf("-12,-6 -8,-7.5 -4,-6.5", "12,-6 8,-7.5 4,-6.5", "0,-1 -2,6 1,7", "-5,14 0,15 5,14").map(::curve)
}
