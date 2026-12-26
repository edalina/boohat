package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.boohat.app.data.ExerciseEntity
import com.boohat.app.data.Muscle
import com.boohat.app.data.MuscleMap
import com.boohat.app.data.RepTiming
import com.boohat.app.ui.drawings.Figure.head
import com.boohat.app.ui.drawings.Figure.outlined
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/*
 * A side-view figure that can take any pose. It faces left. An exercise is two poses, the equipment, and
 * whichever muscles MuscleMap gives it, so the colours always match the muscle points.
 *
 * Limb angles are in degrees: 0 points down, 90 forwards (left), 180 up and -90 backwards.
 * Lean is the torso's angle: 0 is upright, 90 face down and -90 face up.
 */

internal const val FLOOR = 442f
internal const val THIGH = 107f
internal const val SHIN = 107f
internal const val UPPER = 81f
internal const val FORE = 64f
internal const val SPINE = 126f

/** The unit vector for a limb angle. */
internal fun dir(degrees: Float) = Offset(-sin(degrees * RAD), cos(degrees * RAD))
internal fun angleOf(from: Offset, to: Offset) = atan2(from.x - to.x, to.y - from.y) / RAD
internal fun mix(a: Float, b: Float, p: Float) = a + (b - a) * p
internal fun mix(a: Offset, b: Offset, p: Float) = Offset(mix(a.x, b.x, p), mix(a.y, b.y, p))
internal fun gap(a: Offset, b: Offset) = hypot(a.x - b.x, a.y - b.y)

/** Where a hand is, or how the arm is angled. */
internal sealed interface Arm {
    /** The hand is at a fixed place in the scene. */
    data class At(val x: Float, val y: Float) : Arm

    /** The hand is at a place on the body, in body coordinates. */
    data class On(val x: Float, val y: Float) : Arm

    /** The hand is this far from the shoulder. */
    data class From(val x: Float, val y: Float) : Arm

    /** Upper arm and forearm angles. */
    data class Swing(val upper: Float, val fore: Float) : Arm
}

internal sealed interface Leg {
    /** The ankle is at a fixed place, and the knee bends to fit. */
    data class Foot(val x: Float, val y: Float) : Leg

    /** Thigh and shin angles. */
    data class Swing(val thigh: Float, val shin: Float) : Leg
}

/**
 * One end of a movement. Give either [hip], or a [stand]ing foot with leg angles to work the hip out from.
 * [curl] rounds the back, [flare] turns the upper arm out of the picture (0 to 1), and [toe] turns the shoe
 * (by default it's flat for a placed foot, and square to the shin otherwise).
 */
internal class Pose(
    val lean: Float,
    val hip: Offset? = null,
    val leg: Leg? = null,
    val stand: Offset? = null,
    val arm: Arm,
    val farArm: Arm? = null,
    val farLeg: Leg? = null,
    val curl: Float = 0f,
    val tilt: Float = 0f,
    val flare: Float = 0f,
    val toe: Float? = null,
    val farToe: Float? = null,
    val wrist: Float = 0f,
)

/** A standing pose: the hip follows from the foot and the leg angles. */
internal fun standing(
    lean: Float, thigh: Float, shin: Float, arm: Arm,
    foot: Offset = Offset(312f, 421f), farArm: Arm? = null, farLeg: Leg? = null,
    curl: Float = 0f, tilt: Float = 0f, flare: Float = 0f, toe: Float = 0f, farToe: Float? = null,
) = Pose(lean, null, Leg.Swing(thigh, shin), foot, arm, farArm, farLeg, curl, tilt, flare, toe, farToe)

/** A leg or arm once its joints are known. */
internal class Limb(val top: Offset, val mid: Offset, val end: Offset, val turn: Float)

/** The figure's joints at one moment. */
internal class Joints(from: Pose, to: Pose, p: Float, bend: Float, lean: Float = mix(from.lean, to.lean, p)) {
    private val topLean: Float
    private val spine = Array(11) { Offset.Zero }
    private val curl = mix(from.curl, to.curl, p)
    val tilt = mix(from.tilt, to.tilt, p)
    private val baseLean = lean
    val hip: Offset
    val shoulder: Offset
    val leg: Limb
    val farLeg: Limb
    val arm: Limb
    val farArm: Limb
    val hand: Offset get() = arm.end
    val farHand: Offset get() = farArm.end
    val foot: Offset get() = leg.end

    /** The rotation that lines body coordinates up with the chest and head. */
    val chestTurn: Float get() = 90f - topLean

    init {
        val a = from.leg
        val b = to.leg
        hip = if (from.stand != null && to.stand != null && a is Leg.Swing && b is Leg.Swing) {
            mix(from.stand, to.stand, p) - dir(mix(a.shin, b.shin, p)) * SHIN - dir(mix(a.thigh, b.thigh, p)) * THIGH
        } else {
            mix(from.hip!!, to.hip!!, p)
        }
        // The back is straight below the waist, bends evenly over the next 70 units, then is straight again.
        spine[0] = hip + up(baseLean) * 14f
        for (i in 1..10) spine[i] = spine[i - 1] + up(baseLean + curl * (i - 0.5f) / 10) * 7f
        topLean = baseLean + curl
        shoulder = onBody(0f, 0f)
        leg = legAt(a!!, b!!, from.toe, to.toe, p, hip)
        val farHip = hip + FAR
        farLeg = if (from.farLeg != null && to.farLeg != null) {
            legAt(from.farLeg, to.farLeg, from.farToe, to.farToe, p, farHip)
        } else {
            Limb(farHip, leg.mid + FAR, leg.end + FAR, leg.turn)
        }
        val upper = UPPER * (1 - mix(from.flare, to.flare, p))
        arm = armAt(from.arm, to.arm, p, shoulder, upper, bend)
        val farShoulder = shoulder + Offset(-4f, 2f)
        farArm = if (from.farArm != null && to.farArm != null) {
            armAt(from.farArm, to.farArm, p, farShoulder, UPPER, bend)
        } else {
            Limb(farShoulder, arm.mid + Offset(-4f, 0f), arm.end + Offset(-4f, -2f), arm.turn)
        }
    }

    private fun up(lean: Float) = Offset(-sin(lean * RAD), -cos(lean * RAD))
    private fun front(lean: Float) = Offset(-cos(lean * RAD), sin(lean * RAD))

    /** A place on the body in the scene, following the bend of the back. */
    fun onBody(x: Float, y: Float): Offset = when {
        x >= 112f -> hip + up(baseLean) * (SPINE - x) + front(baseLean) * y
        x <= 42f -> spine[10] + up(topLean) * (42f - x) + front(topLean) * y
        else -> {
            val t = (112f - x) / 7f
            val i = t.toInt().coerceAtMost(9)
            mix(spine[i], spine[i + 1], t - i) + front(baseLean + curl * t / 10) * y
        }
    }

    private fun legAt(a: Leg, b: Leg, toeA: Float?, toeB: Float?, p: Float, hip: Offset): Limb {
        if (a is Leg.Swing && b is Leg.Swing) {
            val shin = mix(a.shin, b.shin, p)
            val knee = hip + dir(mix(a.thigh, b.thigh, p)) * THIGH
            return Limb(hip, knee, knee + dir(shin) * SHIN, mix(toeA ?: a.shin, toeB ?: b.shin, p))
        }
        val end = mix(ankle(a, hip), ankle(b, hip), p)
        val knee = elbow(hip, end, THIGH, SHIN, -1f)
        return Limb(hip, knee, knee + (end - knee) * (SHIN / gap(knee, end)), mix(toeA ?: 0f, toeB ?: 0f, p))
    }

    private fun ankle(leg: Leg, hip: Offset) = when (leg) {
        is Leg.Foot -> Offset(leg.x, leg.y)
        is Leg.Swing -> hip + dir(leg.thigh) * THIGH + dir(leg.shin) * SHIN
    }

    private fun armAt(a: Arm, b: Arm, p: Float, s: Offset, upper: Float, bend: Float): Limb {
        val mid: Offset
        val end: Offset
        if (a is Arm.Swing && b is Arm.Swing) {
            mid = s + dir(mix(a.upper, b.upper, p)) * upper
            end = mid + dir(mix(a.fore, b.fore, p)) * FORE
        } else {
            val h = mix(place(a, s, upper), place(b, s, upper), p)
            // An arm that can't reach stops at its full length.
            end = s + (h - s) * min(1f, (upper + FORE - 0.5f) / gap(s, h))
            mid = elbow(s, end, upper, FORE, bend)
        }
        return Limb(s, mid, end, angleOf(mid, end))
    }

    private fun place(arm: Arm, s: Offset, upper: Float) = when (arm) {
        is Arm.At -> Offset(arm.x, arm.y)
        is Arm.On -> onBody(arm.x, arm.y)
        is Arm.From -> s + Offset(arm.x, arm.y)
        is Arm.Swing -> s + dir(arm.upper) * upper + dir(arm.fore) * FORE
    }

    private companion object {
        val FAR = Offset(-13f, -4f)
    }
}

/** What an exercise's equipment code can use: the joints now, and where they were at the start. */
internal class SideScene(private val scope: DrawScope, val c: PreviewColors, val j: Joints, val start: Joints, val p: Float, val wrist: Float) :
    DrawScope by scope

internal class SideDrawing(
    name: String,
    frame: Frame,
    timing: RepTiming,
    description: String,
    private val from: Pose,
    private val to: Pose,
    /** 1 bends the elbow the usual way, -1 the other. */
    private val bend: Float = 1f,
    /** Leans the body so this spot on it stays above [balanceX]. */
    private val balance: Offset? = null,
    private val balanceX: Float = 300f,
    private val flatHands: Boolean = false,
    /** Shows the chest and back through the arm. */
    private val clearArm: Boolean = false,
    private val behind: SideScene.() -> Unit = {},
    private val inFront: SideScene.() -> Unit = {},
) : ExerciseDrawing(frame.left, frame.top, frame.width, frame.height, timing, description) {
    private val targets = MuscleMap.targetsOf(ExerciseEntity(name = name, muscleGroup = ""))
    private val start by lazy { jointsAt(0f) }

    fun jointsAt(p: Float): Joints {
        val spot = balance ?: return Joints(from, to, p, bend)
        var lo = -20f
        var hi = 75f
        repeat(18) {
            val mid = (lo + hi) / 2
            if (Joints(from, to, p, bend, mid).onBody(spot.x, spot.y).x > balanceX) lo = mid else hi = mid
        }
        return Joints(from, to, p, bend, lo)
    }

    override fun DrawScope.draw(p: Float, c: PreviewColors) {
        val j = jointsAt(p)
        val scene = SideScene(this, c, j, start, p, mix(from.wrist, to.wrist, p))
        fun colorOf(m: Muscle): Color? = when (m) {
            in targets.main -> c.main(p)
            in targets.helpers -> c.helper(p)
            else -> null
        }
        scene.behind()
        farArm(c, j)
        farLeg(c, j)
        torso(c, j, ::colorOf)
        nearLeg(c, j, ::colorOf)
        nearArm(c, j, scene.wrist, ::colorOf)
        scene.inFront()
    }

    private fun DrawScope.fist(at: Offset, turn: Float, wrist: Float, fill: Color, edge: Color?) =
        placed(at, if (flatHands) 0f else turn + wrist) { outlined(if (flatHands) SideParts.PALM else Figure.FIST, fill, edge) }

    private fun DrawScope.farArm(c: PreviewColors, j: Joints) {
        val a = j.farArm
        drawPath(limb(a.top, a.mid, Figure.UPPER_ARM), c.far)
        drawPath(limb(a.mid, a.end, Figure.FOREARM), c.far)
        fist(a.end, a.turn, 0f, c.far, null)
    }

    private fun DrawScope.farLeg(c: PreviewColors, j: Joints) {
        val l = j.farLeg
        drawPath(limb(l.top, l.mid, Figure.THIGH), c.far)
        drawPath(limb(l.mid, l.end, Figure.SHIN), c.far)
        placed(l.end, l.turn) { drawPath(Figure.SHOE, c.farShoe) }
    }

    private fun DrawScope.torso(c: PreviewColors, j: Joints, colorOf: (Muscle) -> Color?) {
        fun body(s: FloatArray, open: Boolean = false): Path {
            val out = FloatArray(s.size)
            for (i in s.indices step 2) j.onBody(s[i], s[i + 1]).let { out[i] = it.x; out[i + 1] = it.y }
            return smooth(out, open)
        }
        drawPath(body(SideParts.TORSO), c.skin)
        SideParts.STILL.forEach { drawPath(body(it), c.muscle) }
        SideParts.LINES.forEach { line(body(it, open = true), c.detail, 1f) }
        SideParts.WORKING.forEach { (muscle, s) -> colorOf(muscle)?.let { muscle(body(s), it, c) } }
        drawPath(body(SideParts.WAIST), c.shorts)
        line(body(SideParts.WAISTBAND, open = true), c.shortsEdge, 3f)
        placed(j.shoulder, j.chestTurn) { head(c, 8f + j.tilt) }
    }

    private fun DrawScope.nearLeg(c: PreviewColors, j: Joints, colorOf: (Muscle) -> Color?) {
        val hip = j.leg.top
        val knee = j.leg.mid
        val ankle = j.leg.end
        drawPath(limb(knee, ankle, Figure.SHIN), c.skin)
        drawPath(limb(knee, ankle, SideParts.SHIN_FRONT), c.muscle)
        val calf = limb(knee, ankle, Figure.CALF)
        colorOf(Muscle.CALVES)?.let { muscle(calf, it, c) } ?: drawPath(calf, c.muscle)
        drawPath(limb(hip, knee, Figure.THIGH), c.skin)
        drawPath(limb(hip, knee, SideParts.SHORTS), c.shorts)
        drawPath(limb(hip, knee, Figure.KNEECAP), c.muscle)
        val quads = colorOf(Muscle.QUADS)
        val hamstrings = colorOf(Muscle.HAMSTRINGS)
        if (quads != null) {
            muscle(limb(hip, knee, SideParts.QUADS), quads, c)
            line(limb(hip, knee, SideParts.QUAD_LINE, open = true), c.fibre, 1f)
        } else {
            drawPath(limb(hip, knee, SideParts.QUAD_STILL), c.muscle)
        }
        if (hamstrings != null) muscle(limb(hip, knee, SideParts.HAMSTRINGS), hamstrings, c)
        line(limb(hip, knee, SideParts.HEM, open = true), c.shoeEdge.copy(alpha = 0.6f), 2f)
        colorOf(Muscle.GLUTES)?.let { color ->
            val pelvis = listOf(j.onBody(108f, -14f), j.onBody(121f, -26f), j.onBody(135f, -31f))
            val top = j.onBody(112f, -3f)
            val points = pelvis.flatMap { listOf(it.x, it.y) }.toFloatArray()
            muscle(smooth(points + along(hip, knee, SideParts.GLUTE_THIGH) + floatArrayOf(top.x, top.y)), color, c)
        }
        placed(ankle, j.leg.turn) { with(Figure) { shoe(c, Offset.Zero) } }
    }

    private fun DrawScope.nearArm(c: PreviewColors, j: Joints, wrist: Float, colorOf: (Muscle) -> Color?) {
        val s = j.arm.top
        val e = j.arm.mid
        val h = j.arm.end
        outlined(limb(e, h, Figure.FOREARM), c.arm, c.armEdge)
        val forearm = limb(e, h, Figure.FOREARM_MUSCLE)
        colorOf(Muscle.FOREARMS)?.let { muscle(limb(e, h, SideParts.FOREARM_WORKING), it, c) } ?: drawPath(forearm, c.armMuscle)
        fist(h, j.arm.turn, wrist, c.arm, c.armEdge)
        val upper = limb(s, e, Figure.UPPER_ARM)
        drawPath(upper, c.arm, alpha = if (clearArm) 0.6f else 1f)
        line(upper, c.armEdge)
        val shoulderWorks = SideParts.DELTS.any { colorOf(it.first) != null }
        if (!shoulderWorks && !clearArm) drawPath(limb(s, e, Figure.DELT), c.armMuscle)
        val triceps = limb(s, e, Figure.TRICEPS)
        colorOf(Muscle.TRICEPS)?.let { muscle(triceps, it, c) } ?: if (!clearArm) drawPath(triceps, c.armMuscle) else Unit
        colorOf(Muscle.BICEPS)?.let { muscle(limb(s, e, Figure.BICEPS), it, c) }
        SideParts.DELTS.forEach { (m, shape) -> colorOf(m)?.let { muscle(limb(s, e, shape), it, c) } }
    }
}

/** The part of the scene to show. */
internal class Frame(val left: Float, val top: Float, val width: Float, val height: Float)

/** Outlines used only by the posable figure; the rest come from [Figure]. */
private object SideParts {
    val TORSO = pts("-34,-15 -16,-23 4,-29 28,-31 55,-27 80,-18 98,-15 114,-21 130,-29 144,-28 152,-12 150,8 141,21 128,21 108,20 85,22 66,27 48,34 28,35 8,29 -8,20 -26,14")
    val STILL = listOf(
        "-4,11 16,4 44,8 60,18 56,27 40,33 20,32 4,26",
        "74,10 98,4 104,18 86,20 74,24",
        "-30,-13 -12,-21 6,-27 24,-28 14,-15 -6,-8 -22,-7",
        "16,-14 36,-25 58,-24 80,-14 94,-6 82,2 62,7 44,5 26,-2",
    ).map(::pts)
    val LINES = listOf("84,9 83,20", "94,7 94,18", "52,12 58,16 62,22", "62,11 67,15 71,20").map(::pts)
    val WORKING = listOf(
        Muscle.LATS to "14,-8 28,-22 46,-27 68,-21 90,-13 102,-5 96,3 78,8 58,8 38,4 22,0",
        Muscle.UPPER_BACK to "-22,-17 -8,-24 8,-29 26,-30 38,-27 26,-14 6,-9 -8,-12",
        Muscle.TRAPS to "-31,-14 -14,-22 4,-28 20,-29 12,-17 -6,-9 -22,-6",
        Muscle.LOWER_BACK to "60,-25 78,-18 96,-15 112,-19 113,-8 96,-4 78,-7 64,-13",
        Muscle.CHEST to "-5,9 16,0 44,3 62,14 62,24 48,33 28,34 8,28 -7,19",
        Muscle.OBLIQUES to "66,-1 84,-4 104,-6 107,5 90,8 74,12 66,9",
        Muscle.ABS to "60,16 74,11 90,8 107,6 109,19 88,21 70,26 60,29",
    ).map { (muscle, s) -> muscle to pts(s) }
    val WAIST = pts("102,-17 115,-23 130,-31 143,-29.5 152,-13 151,9 142,22 128,23 106,22 100,2")
    val WAISTBAND = pts("104,-17 103,2 108,20")
    val SHORTS = pts("-.2,19 0,25.5 .3,27 .5,24.5 .53,0 .5,-23 .3,-27.5 0,-29.5 -.2,-23 -.28,-3")
    val HEM = pts(".51,25 .54,0 .51,-22")
    val SHIN_FRONT = pts(".12,11 .4,9.5 .7,7 .5,4 .2,4")
    val QUADS = pts(".1,19 .3,25 .6,21.5 .85,16.5 .96,12 .88,5 .6,2 .3,5 .14,11")
    val QUAD_STILL = pts(".56,19 .7,17 .92,12 .8,5 .56,4")
    val QUAD_LINE = pts(".2,14 .5,13 .85,10")
    val HAMSTRINGS = pts(".3,-16 .44,-22 .62,-18.5 .85,-13.5 .97,-9 .84,-3 .6,-2 .4,-5")
    val GLUTE_THIGH = pts(".02,-30 .2,-28 .32,-21 .2,-7 .06,0")
    val FOREARM_WORKING = pts(".02,9 .2,13 .42,11.5 .72,6 .9,3 .7,-3 .42,-5 .16,-4")
    val DELTS = listOf(
        Muscle.REAR_DELTS to "-.16,-5 .02,-14.5 .22,-16.5 .42,-14 .54,-7 .3,-2 .05,-1",
        Muscle.SIDE_DELTS to "-.17,5 -.06,13 .14,13 .38,7 .54,0 .36,-7 .1,-9 -.12,-6",
        Muscle.FRONT_DELTS to "-.17,5 -.08,15 .06,18.5 .24,18.5 .42,14 .56,7 .36,3 .1,1",
    ).map { (muscle, s) -> muscle to pts(s) }
    val PALM = shape("8,-9 -4,-10 -16,-5 -30,1 -46,5 -51,8 -46,10 -20,10 8,10 13,4")
}

/** Paces: the slow part first (presses, squats), or the effort first (pulls, raises). */
internal val LOWER = RepTiming(1.5f, 0.25f, 1.1f, 0.45f)
internal val PULL = RepTiming(1.1f, 0.35f, 1.6f, 0.45f)
