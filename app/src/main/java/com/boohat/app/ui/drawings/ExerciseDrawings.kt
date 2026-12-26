package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import com.boohat.app.data.RepTiming
import com.boohat.app.ui.theme.AccentColor
import com.boohat.app.ui.theme.BhPalette
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/*
 * The side-view figure used by the exercise previews, drawn from points so it needs no image files.
 *
 * Body parts are in "body coordinates": the shoulder joint is (0, 0), the hip (126, 0), and the head points
 * towards -x; +y is the front of the body. Limbs are outlines along a bone: "t,w" pairs, where t runs from
 * 0 (first joint) to 1 (second joint) and w is the distance to the side.
 */

/** One animated exercise. [draw] shows it at p = 0 (start of the rep) to 1 (the far end). */
internal abstract class ExerciseDrawing(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val timing: RepTiming,
    val description: String,
) {
    /** Where it is seen from, if not from the side. */
    open val view: String? get() = null

    abstract fun DrawScope.draw(p: Float, c: PreviewColors)
}

/** The figure's colours for the current theme and accent. */
internal class PreviewColors(palette: BhPalette) {
    private val dark = palette.isDark
    private val accent = palette.accent
    private fun pick(onDark: Long, onLight: Long) = Color(if (dark) onDark else onLight)

    val skin = pick(0xFF7C7C7C, 0xFFC4BFB9)
    val muscle = pick(0xFF8E8E8E, 0xFFD3CEC9)
    val arm = pick(0xFF838383, 0xFFC9C4BE)
    val armMuscle = pick(0xFF939393, 0xFFD6D1CC)
    val armEdge = pick(0xFF4A4A4A, 0xFF8A857F)
    val detail = pick(0xFF555555, 0xFF97918B)
    val far = pick(0xFF434343, 0xFFDDD8D3)
    val farShoe = pick(0xFF363636, 0xFFCBC6C0)
    val shorts = pick(0xFF303030, 0xFF8B8680)
    val shortsEdge = pick(0xFF454545, 0xFF736E69)
    val hair = pick(0xFF303030, 0xFF4A4642)
    val shoe = pick(0xFF474747, 0xFF6B6661)
    val shoeEdge = pick(0xFF2F2F2F, 0xFF4F4B47)
    val sole = pick(0xFFA8A8A8, 0xFF3F3B38)
    val floor = pick(0xFF3A3A3A, 0xFFCFC9C2)
    val frame = pick(0xFF3C4045, 0xFFA3A8AE)
    val steel = pick(0xFF6B7178, 0xFF868C94)
    val pad = pick(0xFF26282C, 0xFF5A5E64)
    val plateStill = pick(0xFF50555B, 0xFFB4B9BF)
    val plateMoving = pick(0xFF7A8088, 0xFF7A8088)
    val cable = pick(0xFFA8ADB3, 0xFF6E747B)
    val bar = pick(0xFFD0D4D9, 0xFF5A5F66)
    val dark1 = pick(0xFF22252A, 0xFFE6E8EA)
    val pin = pick(0xFFFFC857, 0xFFFFC857)
    val farPlate = pick(0xFF26292E, 0xFFD8DBDF)
    val farPlateEdge = pick(0xFF4A4F56, 0xFFB9BEC4)
    val plateEdge = pick(0xFF9AA0A8, 0xFF7B8189)
    val muscleEdge = lerp(accent, Color.Black, 0.7f)
    val fibre = Color(0x33000000)

    // Muscles fade towards black on dark themes. Otherwise, and for the grey accent, they fade towards the skin.
    // Fading to the skin colour needs a bigger step to show.
    private val toBlack = dark && accent != AccentColor.MONO.onDark
    private fun faded(amount: Float) = if (toBlack) lerp(accent, Color.Black, amount) else lerp(accent, skin, amount * 2)
    val main = accent
    val helper = faded(0.22f)

    /** Muscles brighten as they work harder. */
    fun main(p: Float) = lerp(faded(0.12f), main, effort(p))
    fun helper(p: Float) = lerp(faded(0.36f), faded(0.18f), effort(p))

    private fun effort(p: Float) = 0.3f + 0.7f * sin(min(1f, p * 1.1f) * PI.toFloat() / 2)
}

// ---------- Drawing helpers ----------

internal const val RAD = (PI / 180).toFloat()

internal fun pts(s: String): FloatArray =
    s.trim().split(' ').flatMap { it.split(',') }.map { it.toFloat() }.toFloatArray()

/** A smooth curve through the points (x, y, x, y, …), closed into a shape unless [open]. */
internal fun smooth(p: FloatArray, open: Boolean = false): Path {
    val n = p.size / 2
    fun at(i: Int) = if (open) i.coerceIn(0, n - 1) else (i + n) % n
    return Path().apply {
        moveTo(p[0], p[1])
        for (i in 0 until if (open) n - 1 else n) {
            val a = at(i - 1) * 2
            val b = at(i) * 2
            val c = at(i + 1) * 2
            val d = at(i + 2) * 2
            cubicTo(
                p[b] + (p[c] - p[a]) / 6, p[b + 1] + (p[c + 1] - p[a + 1]) / 6,
                p[c] - (p[d] - p[b]) / 6, p[c + 1] - (p[d + 1] - p[b + 1]) / 6,
                p[c], p[c + 1],
            )
        }
        if (!open) close()
    }
}

internal fun shape(s: String) = smooth(pts(s))
internal fun curve(s: String) = smooth(pts(s), open = true)

/** Places limb points ("t,w" pairs) along the bone from [a] to [b]. */
internal fun along(a: Offset, b: Offset, s: FloatArray): FloatArray {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val l = hypot(dx, dy)
    return FloatArray(s.size) { i ->
        val t = s[i - i % 2]
        val w = s[i - i % 2 + 1]
        if (i % 2 == 0) a.x + dx * t - dy / l * w else a.y + dy * t + dx / l * w
    }
}

internal fun limb(a: Offset, b: Offset, s: FloatArray, open: Boolean = false) = smooth(along(a, b, s), open)

internal fun DrawScope.line(path: Path, color: Color, width: Float = 1.2f) =
    drawPath(path, color, style = Stroke(width, cap = StrokeCap.Round))

internal fun DrawScope.muscle(path: Path, color: Color, c: PreviewColors) {
    drawPath(path, color)
    drawPath(path, c.muscleEdge, style = Stroke(1f))
}

internal fun DrawScope.box(x: Float, y: Float, w: Float, h: Float, color: Color, r: Float = 2f) =
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(r))

internal inline fun DrawScope.placed(at: Offset, degrees: Float = 0f, block: DrawScope.() -> Unit) =
    withTransform({ translate(at.x, at.y); rotate(degrees, Offset.Zero) }) { block() }

/**
 * Finds the elbow between shoulder [s] and hand [h] for the given bone lengths.
 * [side] is 1 to bend it one way, -1 for the other.
 */
internal fun elbow(s: Offset, h: Offset, upper: Float, fore: Float, side: Float): Offset {
    val d = min(hypot(h.x - s.x, h.y - s.y), upper + fore - 0.4f)
    val ux = (h.x - s.x) / d
    val uy = (h.y - s.y) / d
    val a = (upper * upper - fore * fore + d * d) / (2 * d)
    val q = sqrt(max(0f, upper * upper - a * a)) * side
    return Offset(s.x + ux * a + uy * q, s.y + uy * a - ux * q)
}

// ---------- Shared body parts ----------

// Drawings use these through with(Figure), which hides their own shapes of the same name: keep names distinct.
internal object Figure {
    val TORSO = shape("-34,-15 -16,-23 4,-29 28,-31 55,-27 80,-18 98,-15 114,-21 130,-29 144,-28 152,-12 150,8 141,21 128,21 108,20 85,22 66,27 48,34 28,35 8,29 -8,20 -26,14")
    val CHEST = shape("-4,11 16,4 44,8 60,18 56,27 40,33 20,32 4,26")
    val ABS = shape("74,10 98,4 104,18 86,20 74,24")
    val WAISTBAND = curve("104,-17 103,2 108,20")
    val TRAPS = shape("-30,-13 -12,-21 6,-27 24,-28 14,-15 -6,-8 -22,-7")
    val BACK = shape("16,-14 36,-25 58,-24 80,-14 94,-6 82,2 62,7 44,5 26,-2")
    val SHOE = shape("-10,-11 9,-11 13,2 17,13 14,20 -10,20 -38,20 -48,16 -42,8 -24,3 -12,-2")
    private val ABS_LINES = listOf("84,9 83,20", "94,7 94,18").map(::curve)
    private val RIBS = listOf("52,12 58,16 62,22", "62,11 67,15 71,20").map(::curve)

    private val HEAD = shape("-20,-16 -36,-15 -47,-23 -64,-27 -80,-20 -88,-4 -85,11 -76,18 -70,19 -63,24 -57,28 -54,23.5 -50,24.5 -47,23 -42,24.5 -36,22 -33,15 -30,10 -18,16")
    private val HAIR = shape("-40,-18 -48,-24 -64,-28 -81,-21 -90,-4 -87,10 -79,13 -76,4 -66,1 -60,-7 -50,-6 -44,-12")
    private val EAR = shape("-59,-5 -53,-7 -48,-3 -50,2 -56,3")
    private val EAR_LINE = curve("-57,-3 -52,-3 -52,1")
    private val EYE = curve("-70,13 -66,16 -65,19")
    private val MOUTH = curve("-49,20 -51,24")
    private val JAW = curve("-46,4 -39,12 -36,20")
    private val NECK = curve("-36,-6 -24,2 -12,10")

    private val SHOE_SOLE = curve("14,19 -10,20 -36,20 -47,17")
    private val SHOE_TOP = curve("-10,-9 0,-7 9,-9")
    private val LACES = listOf("-20,3 -17,9", "-26,5 -23,11").map(::curve)
    val FIST = shape("-11,-5 -8,-12 3,-14 11,-9 12,3 6,11 -5,11 -11,4")

    val THIGH = pts("-.15,16 0,24 .3,26 .6,22 .85,17 1,17 1.11,9 1.13,-3 1.05,-13 .9,-15 .6,-20 .3,-26 0,-28 -.2,-22 -.26,-4")
    val SHIN = pts("0,15 .2,12 .5,11 .8,8 1,9 1.05,0 1,-9 .8,-9 .55,-16 .3,-21 .12,-17 0,-14 -.08,0")
    val CALF = pts(".1,-14 .3,-19 .52,-15 .66,-9 .5,-4 .25,-5")
    val KNEECAP = pts("1,13 1.09,7 1.08,-2 1,-3 .94,5")
    val UPPER_ARM = pts("-.2,4 -.14,14 0,19 .22,19.5 .48,15.5 .75,14.5 .95,11 1.12,5 1.13,-5 1,-12 .8,-14 .55,-17.5 .3,-17 0,-15 -.16,-7")
    val FOREARM = pts("-.1,0 0,12 .2,14.5 .42,13 .7,9 .95,7 1.05,0 .95,-7 .7,-8 .42,-11 .18,-13 0,-11")
    val FOREARM_MUSCLE = pts(".05,8 .2,11.5 .42,9.5 .66,4.5 .42,1.5 .16,1.5")
    val DELT = pts("-.17,4 -.08,14 .06,18 .24,17.5 .42,12 .55,3 .4,-6 .2,-13 .02,-13 -.13,-7")
    val TRICEPS = pts(".3,-13.5 .45,-15.5 .6,-15 .8,-12 .94,-8 .8,-3 .55,-4")
    val BICEPS = pts(".42,13.5 .56,14.5 .74,13.5 .93,9.5 .88,3 .68,1 .5,4")

    /** [tilt] turns the face away from the line of the body, in degrees. */
    fun DrawScope.head(c: PreviewColors, tilt: Float) = withTransform({
        translate(9f, -1f)
        rotate(tilt, Offset(-30f, 0f))
    }) {
        drawPath(HEAD, c.skin)
        drawPath(HAIR, c.hair)
        drawPath(EAR, c.muscle)
        line(EAR_LINE, c.detail, 1f)
        line(EYE, c.armEdge, 1.6f)
        line(MOUTH, c.armEdge)
        line(JAW, c.detail, 1.1f)
        line(NECK, c.detail, 1.3f)
    }

    fun DrawScope.front(c: PreviewColors) {
        drawPath(CHEST, c.muscle)
        drawPath(ABS, c.muscle)
        ABS_LINES.forEach { line(it, c.detail, 1f) }
        RIBS.forEach { line(it, c.detail) }
    }

    fun DrawScope.shoe(c: PreviewColors, ankle: Offset) = placed(ankle) {
        drawPath(SHOE, c.shoe)
        line(SHOE_SOLE, c.sole, 3.5f)
        line(SHOE_TOP, c.shoeEdge, 2.5f)
        LACES.forEach { line(it, c.sole, 1.5f) }
    }

    fun DrawScope.farLeg(c: PreviewColors, hip: Offset, knee: Offset, ankle: Offset) =
        withTransform({ translate(-13f, -4f) }) {
            drawPath(limb(hip, knee, THIGH), c.far)
            drawPath(limb(knee, ankle, SHIN), c.far)
            placed(ankle) { drawPath(SHOE, c.farShoe) }
        }

    fun DrawScope.outlined(path: Path, fill: Color, edge: Color?) {
        drawPath(path, fill)
        if (edge != null) drawPath(path, edge, style = Stroke(1.2f))
    }
}

// ---------- Push-up ----------

internal object PushUpDrawing : ExerciseDrawing(
    left = 105f, top = 22f, width = 530f, height = 240f,
    timing = RepTiming(1.6f, 0.25f, 1f, 0.45f),
    description = "Push-up from the side: the body lowers in a straight line until the elbows are bent, then pushes back up",
) {
    private val ANKLE = Offset(560f, 198f)
    private val HAND = Offset(252f, 236f)
    private const val LENGTH = 341f

    private val FAR_LEG = shape("150,-30 166,-25 186,-23 210,-19 230,-13 246,-15 264,-21 284,-17 306,-10 328,-8 345,-10 347,0 344,9 325,8 300,9 275,11 252,12 240,15 230,18 214,21 190,27 165,28 145,24 138,-5")
    private val BODY = shape("-34,-15 -16,-23 4,-29 28,-31 55,-27 80,-18 98,-15 114,-21 132,-30 150,-30 166,-25 186,-23 210,-19 230,-13 246,-15 264,-21 284,-17 306,-10 328,-8 345,-9 347,0 344,9 325,8 300,9 275,11 252,12 240,15 230,18 214,21 190,27 165,28 145,24 128,19 108,20 85,22 66,27 48,34 28,35 8,29 -8,20 -26,14")
    private val MUSCLES = listOf(
        "66,9 84,3 104,-3 106,8 90,11 70,17",
        "172,1 202,0 222,6 224,13 206,17 174,23",
        "172,-21 204,-17 226,-10 206,-4 174,-3",
        "226,7 236,7 240,12 232,16 225,13",
        "240,-12 262,-18 282,-14 300,-7 276,-3 250,-4",
    ).map(::shape)
    private val LINES = listOf(
        "52,9 58,13 62,19", "60,7 66,11 70,16", "178,-1 204,-2 228,-3", "246,0 274,0 304,-3 330,-4",
    ).map(::curve)
    private val STEADY_ABS = shape("74,12 88,7 101,5 102,19 86,21 73,25")
    private val STEADY_ABS_LINES = listOf("83,10 82,21", "93,7 93,19").map(::curve)
    private val SHORTS = shape("102,-17 115,-23 132,-32 151,-32 163,-27.5 172,-26 175,0 174,29.5 160,29.5 145,26 127,21 106,22 100,2")
    private val HEM = curve("169,-24 171,2 170,27")
    private val WORKING_CHEST = shape("-5,9 16,0 44,3 68,14 70,22 52,33 30,36 10,31 -7,21")
    private val WORKING_CHEST_LINE = curve("6,15 28,12 56,18")
    private val TOE_SHOE = shape("-13,-11 -2,-14 9,-14 15,-6 16,8 15,24 12,37 8,47 -6,48 -20,47 -23,42 -16,35 -11,26 -12,12")
    private val TOE_SHOE_SOLE = curve("16,-4 18,10 17,25 14,38 9,46")
    private val TOE_SHOE_TOP = curve("-12,-9 -10,1 -12,11")
    private val TOE_SHOE_LACES = listOf("-8,17 0,14", "-7,23 1,20", "-9,29 0,26").map(::curve)
    private val FLAT_HAND = shape("8,-9 -4,-10 -16,-5 -30,1 -46,5 -51,8 -46,10 -20,10 8,10 13,4")
    private val FRONT_DELT = pts("-.17,5 -.08,15 .06,18.5 .24,18.5 .42,14 .56,7 .36,4 .1,3")
    private val WORKING_TRICEPS = pts(".26,-13.5 .42,-16.5 .6,-16 .8,-12 .96,-8 .84,-3 .6,1 .46,-3 .32,-9")
    private val DASH = Stroke(1.8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 3.5f)))

    override fun DrawScope.draw(p: Float, c: PreviewColors) = with(Figure) {
        val y = 95f + p * 95f
        val s = Offset(ANKLE.x - sqrt(LENGTH * LENGTH - (ANKLE.y - y) * (ANKLE.y - y)), y)
        val angle = atan2(ANKLE.y - y, ANKLE.x - s.x) / RAD
        val upper = 81f * (1 - 0.28f * p)

        drawLine(c.floor, Offset(118f, 246f), Offset(625f, 246f), 2f)

        val farS = Offset(s.x + 8, s.y + 2)
        val farH = Offset(HAND.x + 16, HAND.y - 4)
        val farE = elbow(farS, farH, upper, 64f, 1f)
        drawPath(limb(farE, farH, FOREARM), c.far)
        placed(farH) { drawPath(FLAT_HAND, c.far) }
        drawPath(limb(farS, farE, UPPER_ARM), c.far)
        placed(Offset(s.x - 9, s.y - 2), angle) { drawPath(FAR_LEG, c.far) }

        withTransform({ translate(ANKLE.x, ANKLE.y); rotate(angle * 0.12f, Offset(0f, 46f)) }) {
            drawPath(TOE_SHOE, c.shoe)
            line(TOE_SHOE_SOLE, c.sole, 3.5f)
            line(TOE_SHOE_TOP, c.shoeEdge, 2.5f)
            TOE_SHOE_LACES.forEach { line(it, c.sole, 1.5f) }
        }

        placed(s, angle) {
            drawPath(BODY, c.skin)
            drawPath(TRAPS, c.muscle)
            drawPath(BACK, c.muscle)
            MUSCLES.forEach { drawPath(it, c.muscle) }
            LINES.forEach { line(it, c.detail) }
            drawPath(STEADY_ABS, c.skin)
            drawPath(STEADY_ABS, c.main, style = DASH)
            STEADY_ABS_LINES.forEach { line(it, c.detail, 1f) }
            drawPath(SHORTS, c.shorts)
            line(WAISTBAND, c.shortsEdge, 3f)
            line(HEM, c.shortsEdge, 1.5f)
            drawPath(WORKING_CHEST, c.main(p))
            line(WORKING_CHEST_LINE, c.fibre, 1f)
            head(c, 14f)
        }

        val e = elbow(s, HAND, upper, 64f, 1f)
        drawPath(limb(e, HAND, FOREARM), c.arm)
        drawPath(limb(e, HAND, FOREARM_MUSCLE), c.armMuscle)
        placed(HAND) { drawPath(FLAT_HAND, c.arm) }
        // The upper arm is see-through, so the chest behind it stays visible.
        val arm = limb(s, e, UPPER_ARM)
        drawPath(arm, c.arm, alpha = 0.45f)
        drawPath(arm, c.armEdge, style = Stroke(1.2f))
        muscle(limb(s, e, WORKING_TRICEPS), c.helper(p), c)
        muscle(limb(s, e, FRONT_DELT), c.helper(p), c)
    }
}

// ---------- Lat pulldown ----------

internal object LatPulldownDrawing : ExerciseDrawing(
    left = 82f, top = 6f, width = 420f, height = 442f,
    timing = RepTiming(1.1f, 0.35f, 1.8f, 0.45f),
    description = "Lat pulldown from the side: the bar is pulled from overhead to the upper chest, then rises slowly",
) {
    private val HIP = Offset(405f, 318f)
    private val KNEE = Offset(298f, 314f)
    private val ANKLE = Offset(305f, 421f)
    private val PULLEY = Offset(366f, 34f)

    private val UPPER_BACK = shape("-22,-17 -8,-24 8,-29 26,-30 34,-26 22,-15 6,-9 -8,-12")
    private val LATS = shape("14,-8 28,-22 46,-27 68,-21 90,-13 102,-5 96,3 78,8 58,8 38,4 22,0")
    private val LAT_LINES = listOf("36,-14 62,-10 88,-6", "30,-6 54,0 78,1").map(::curve)
    private val WAIST = shape("102,-17 115,-23 130,-31 147,-29 157,-14 155,9 144,23 128,23 106,22 100,2")
    private val SHORTS = limb(HIP, KNEE, pts("-.2,20 0,26 .3,26.5 .57,23 .6,0 .58,-22 .3,-27.5 0,-30 -.22,-25 -.31,-3"))
    private val HEM = limb(HIP, KNEE, pts(".54,22 .57,0 .55,-21"), open = true)
    private val SHIN_PATH = limb(KNEE, ANKLE, Figure.SHIN)
    private val CALF_PATH = limb(KNEE, ANKLE, Figure.CALF)
    private val THIGH_PATH = limb(HIP, KNEE, Figure.THIGH)
    private val QUAD_PATH = limb(HIP, KNEE, pts(".4,20 .7,17 .92,12 .8,5 .4,4"))
    private val KNEECAP_PATH = limb(HIP, KNEE, Figure.KNEECAP)
    private val HAM_LINE = limb(HIP, KNEE, pts(".6,-4 .8,-3 .95,-5"), open = true)

    /** Cable from the front pulley to the bar; the weights rise by as much as this grows. */
    private fun cableLength(hand: Offset) = hypot(hand.x - PULLEY.x + 10, hand.y - PULLEY.y)
    private fun hand(p: Float) = Offset(357f + 27f * p, 68f + 130f * p)

    override fun DrawScope.draw(p: Float, c: PreviewColors) = with(Figure) {
        val lean = (8f + 9f * p) * RAD
        val s = Offset(HIP.x + 126f * sin(lean), HIP.y - 126f * cos(lean))
        val h = hand(p)
        val up = cableLength(h) - cableLength(hand(0f)) + 5f

        // Machine
        drawLine(c.floor, Offset(84f, 442f), Offset(500f, 442f), 2f)
        box(92f, 432f, 150f, 9f, c.frame)
        box(92f, 14f, 12f, 422f, c.frame)
        box(226f, 14f, 12f, 422f, c.frame)
        box(92f, 12f, 290f, 13f, c.frame)
        box(232f, 424f, 200f, 9f, c.frame)
        box(138f, 25f, 4f, 408f, c.steel, 0f)
        box(190f, 25f, 4f, 408f, c.steel, 0f)
        for (i in 5 until 10) box(116f, 290f + i * 14, 100f, 12.5f, c.plateStill)
        val cable = Path().apply {
            moveTo(166f, 281f - up)
            lineTo(166f, 34f)
            quadraticTo(166f, 22f, 178f, 22f)
            lineTo(366f, 22f)
            quadraticTo(378f, 22f, 378f, 34f)
            lineTo(h.x, h.y)
        }
        for (x in floatArrayOf(178f, 366f)) {
            drawCircle(c.steel, 12f, Offset(x, 34f))
            drawCircle(c.dark1, 4f, Offset(x, 34f))
        }
        drawPath(cable, c.cable, style = Stroke(2.2f))
        for (i in 0 until 5) box(116f, 290f + i * 14 - up, 100f, 12.5f, c.plateMoving)
        box(160f, 280f - up, 12f, 11f, c.cable)
        drawCircle(c.pin, 3.2f, Offset(166f, 353f - up))

        // Far arm and leg, seat
        val upper = 81f * (1 - 0.26f * p - 0.2f * sin(p * PI.toFloat()))
        val farS = Offset(s.x - 4, s.y + 2)
        val farH = Offset(h.x - 3, h.y - 2)
        val farE = elbow(farS, farH, upper, 64f, 1f)
        drawPath(limb(farS, farE, UPPER_ARM), c.far)
        drawPath(limb(farE, farH, FOREARM), c.far)
        placed(farH, atan2(farH.y - farE.y, farH.x - farE.x) / RAD + 90f) { drawPath(FIST, c.far) }
        farLeg(c, HIP, KNEE, ANKLE)
        box(408f, 356f, 13f, 72f, c.frame)
        box(366f, 346f, 96f, 13f, c.pad, 6f)

        placed(s, 98f + 9f * p) {
            drawPath(TORSO, c.skin)
            front(c)
            drawPath(UPPER_BACK, c.helper(p))
            drawPath(LATS, c.main(p))
            LAT_LINES.forEach { line(it, c.fibre, 1f) }
            drawPath(WAIST, c.shorts)
            line(WAISTBAND, c.shortsEdge, 3f)
            head(c, 8f)
        }

        drawPath(SHIN_PATH, c.skin)
        drawPath(CALF_PATH, c.muscle)
        drawPath(THIGH_PATH, c.skin)
        drawPath(QUAD_PATH, c.muscle)
        drawPath(KNEECAP_PATH, c.muscle)
        line(HAM_LINE, c.detail)
        drawPath(SHORTS, c.shorts)
        line(HEM, c.shortsEdge, 1.5f)
        shoe(c, ANKLE)

        // Thigh pad
        box(232f, 275f, 92f, 8f, c.frame)
        drawCircle(c.pad, 14f, Offset(322f, 279f))
        drawCircle(c.steel, 4f, Offset(322f, 279f))

        val e = elbow(s, h, upper, 64f, 1f)
        outlined(limb(s, e, UPPER_ARM), c.arm, c.armEdge)
        outlined(limb(e, h, FOREARM), c.arm, c.armEdge)
        drawPath(limb(e, h, FOREARM_MUSCLE), c.armMuscle)
        placed(h, atan2(h.y - e.y, h.x - e.x) / RAD + 90f) { outlined(FIST, c.arm, c.armEdge) }
        drawPath(limb(s, e, DELT), c.armMuscle)
        drawPath(limb(s, e, TRICEPS), c.armMuscle)
        muscle(limb(s, e, BICEPS), c.helper(p), c)
        drawCircle(c.bar, 5.5f, h)
        drawCircle(c.armEdge, 5.5f, h, style = Stroke(1.2f))
    }
}

// ---------- Barbell back squat ----------

internal object BackSquatDrawing : ExerciseDrawing(
    left = 170f, top = -10f, width = 290f, height = 458f,
    timing = RepTiming(1.7f, 0.25f, 1.15f, 0.5f),
    description = "Barbell squat from the side: with the bar on the upper back, the hips drop until the thighs are level, then the body stands up",
) {
    private val ANKLE = Offset(312f, 421f)

    /** The bar stays above the middle of the foot. */
    private const val MID_FOOT = 300f

    /** Where the bar rests, in body coordinates. */
    private const val BAR_X = -3f
    private const val BAR_Y = -28f

    private val WAIST = shape("102,-17 115,-23 130,-31 143,-29.5 152,-13 151,9 142,22 128,23 106,22 100,2")
    private val OBLIQUE_LINE = curve("78,-8 92,-6 104,-10")
    private val SHIN_FRONT = pts(".12,11 .4,9.5 .7,7 .5,4 .2,4")
    private val SHORTS = pts("-.2,19 0,25.5 .3,27 .5,24.5 .53,0 .5,-23 .3,-27.5 0,-29.5 -.2,-23 -.28,-3")
    private val HEM = pts(".51,25 .54,0 .51,-22")
    private val QUADS = pts(".1,19 .3,25 .6,21.5 .85,16.5 .96,12 .88,5 .6,2 .3,5 .14,11")
    private val QUAD_LINE = pts(".2,14 .5,13 .85,10")
    private val HAMSTRINGS = pts(".36,-14 .44,-22 .62,-18.5 .85,-13.5 .97,-9 .84,-4 .6,-4 .44,-7")
    private val GLUTE_THIGH = pts(".02,-30 .2,-28 .32,-21 .2,-7 .06,0")

    override fun DrawScope.draw(p: Float, c: PreviewColors) = with(Figure) {
        val shin = (2f + 29f * p) * RAD
        val thigh = (-2f + 94f * p) * RAD
        val thighLength = 107f * (1 - 0.06f * p)
        val knee = Offset(ANKLE.x - 107f * sin(shin), ANKLE.y - 107f * cos(shin))
        val hip = Offset(knee.x + thighLength * sin(thigh), knee.y - thighLength * cos(thigh))

        // Lean forward just enough to keep the bar over the middle of the foot.
        var lo = -10f * RAD
        var hi = 70f * RAD
        repeat(24) {
            val mid = (lo + hi) / 2
            if (hip.x + (BAR_X - 126f) * sin(mid) - BAR_Y * cos(mid) > MID_FOOT) lo = mid else hi = mid
        }
        val lean = lo
        fun onBody(x: Float, y: Float) = Offset(
            hip.x + (x - 126f) * sin(lean) - y * cos(lean),
            hip.y + (x - 126f) * cos(lean) + y * sin(lean),
        )
        val s = onBody(0f, 0f)
        val bar = onBody(BAR_X, BAR_Y)

        drawLine(c.floor, Offset(178f, 442f), Offset(452f, 442f), 2f)

        // Far plate, arm and leg
        val farBar = Offset(bar.x - 6, bar.y - 3)
        drawCircle(c.farPlate, 56f, farBar)
        drawCircle(c.farPlateEdge, 56f, farBar, style = Stroke(3f))
        val farS = Offset(s.x - 4, s.y)
        val farH = Offset(bar.x - 3, bar.y)
        val farE = elbow(farS, farH, 62f, 60f, -1f)
        drawPath(limb(farE, farH, FOREARM), c.far)
        placed(farH) { drawPath(FIST, c.far) }
        drawPath(limb(farS, farE, UPPER_ARM), c.far)
        farLeg(c, hip, knee, ANKLE)

        placed(s, 90f - lean / RAD) {
            drawPath(TORSO, c.skin)
            drawPath(TRAPS, c.muscle)
            drawPath(BACK, c.muscle)
            front(c)
            line(OBLIQUE_LINE, c.detail, 1f)
            drawPath(WAIST, c.shorts)
            line(WAISTBAND, c.shortsEdge, 3f)
            head(c, lean / RAD * 0.6f)
        }

        drawPath(limb(knee, ANKLE, SHIN), c.skin)
        drawPath(limb(knee, ANKLE, CALF), c.muscle)
        drawPath(limb(knee, ANKLE, SHIN_FRONT), c.muscle)
        drawPath(limb(hip, knee, THIGH), c.skin)
        drawPath(limb(hip, knee, SHORTS), c.shorts)
        drawPath(limb(hip, knee, KNEECAP), c.muscle)
        muscle(limb(hip, knee, QUADS), c.main(p), c)
        muscle(limb(hip, knee, HAMSTRINGS), c.helper(p), c)
        line(limb(hip, knee, QUAD_LINE, open = true), c.fibre, 1f)
        line(limb(hip, knee, HEM, open = true), c.shoeEdge.copy(alpha = 0.6f), 2.5f)
        val pelvis = listOf(onBody(108f, -14f), onBody(121f, -26f), onBody(135f, -31f)).flatMap { listOf(it.x, it.y) }
        val top = onBody(112f, -3f)
        muscle(smooth(pelvis.toFloatArray() + along(hip, knee, GLUTE_THIGH) + floatArrayOf(top.x, top.y)), c.main(p), c)
        shoe(c, ANKLE)

        val hand = Offset(bar.x - 1, bar.y + 1)
        val e = elbow(s, hand, 62f, 60f, -1f)
        outlined(limb(e, hand, FOREARM), c.arm, c.armEdge)
        placed(hand) { outlined(FIST, c.arm, c.armEdge) }
        outlined(limb(s, e, UPPER_ARM), c.arm, c.armEdge)
        drawPath(limb(s, e, DELT), c.armMuscle)
        drawPath(limb(s, e, TRICEPS), c.armMuscle)

        // The near plate is see-through, so the head and arm behind it stay visible.
        drawCircle(c.steel, 56f, bar, alpha = 0.25f)
        drawCircle(c.plateEdge, 56f, bar, style = Stroke(3.5f))
        drawCircle(c.plateEdge, 42f, bar, alpha = 0.45f, style = Stroke(1.5f))
        drawCircle(c.steel, 14f, bar)
        drawCircle(c.bar, 6f, bar)
    }
}
