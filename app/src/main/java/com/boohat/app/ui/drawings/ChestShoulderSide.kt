package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import com.boohat.app.data.RepTiming
import com.boohat.app.ui.drawings.Arm.At
import com.boohat.app.ui.drawings.Arm.From
import com.boohat.app.ui.drawings.Arm.On
import com.boohat.app.ui.drawings.Leg.Foot

// Chest and shoulder exercises seen from the side.

private val LYING = Offset(250f, 300f)
private val BENCH_FOOT = Foot(165f, 421f)

/** Lying on a flat bench, pressing. [low] is where the hands stop. */
private fun flatPress(
    name: String, frame: Frame, description: String, low: Arm, flare: Float = 0.35f,
    behind: SideScene.() -> Unit = {}, inFront: SideScene.() -> Unit,
) = SideDrawing(
    name, frame, LOWER, description,
    from = Pose(-90f, LYING, BENCH_FOOT, arm = From(0f, -143f)),
    to = Pose(-90f, LYING, BENCH_FOOT, arm = low, flare = flare),
    clearArm = true,
    behind = { floor(110f, 480f); behind(); bench(228f, 462f, 331f) },
    inFront = inFront,
)

private val INCLINE_HIP = Offset(240f, 330f)

private fun inclinePress(
    name: String, frame: Frame, description: String, low: Arm,
    behind: SideScene.() -> Unit, inFront: SideScene.() -> Unit,
) = SideDrawing(
    name, frame, LOWER, description,
    from = Pose(-52f, INCLINE_HIP, Foot(140f, 421f), arm = From(-2f, -143f)),
    to = Pose(-52f, INCLINE_HIP, Foot(140f, 421f), arm = low, flare = 0.35f),
    clearArm = true,
    behind = {
        floor(90f, 440f)
        behind()
        frame(330f, 300f, 330f, 436f)
        seat(196f, 276f, 359f)
        bodyPad(-40f, 118f)
    },
    inFront = inFront,
)

/** A push-up on the toes. The body stays straight, so its [up] and [low] angles place the shoulders. */
internal fun pushUp(
    name: String, frame: Frame, description: String, foot: Offset, handX: Float, up: Float, low: Float, flare: Float,
    behind: SideScene.() -> Unit,
) = SideDrawing(
    name, frame, LOWER, description,
    from = standing(up, -up, -up, At(handX, 432f), foot = foot, toe = -68f, tilt = -10f),
    to = standing(low, -low, -low, At(handX, 432f), foot = foot, toe = -76f, tilt = -10f, flare = flare),
    flatHands = true,
    clearArm = true,
    behind = behind,
)

internal val chestSideDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Bench Press (Barbell)" to {
        flatPress(
            "Bench Press (Barbell)", Frame(95f, 100f, 392f, 348f),
            "Barbell bench press from the side: the bar is lowered to the chest, then pressed up until the arms are straight",
            On(26f, 44f),
            behind = { frame(462f, 160f, 462f, 436f); farPlate(radius = 44f) },
        ) { plate(radius = 44f) }
    },
    "Incline Bench Press (Barbell)" to {
        inclinePress(
            "Incline Bench Press (Barbell)", Frame(70f, 53f, 377f, 395f),
            "Incline barbell press from the side: on a sloped bench, the bar is lowered to the upper chest, then pressed up",
            On(10f, 44f), behind = { farPlate(radius = 44f) },
        ) { plate(radius = 44f) }
    },
    "Bench Press (Dumbbell)" to {
        flatPress(
            "Bench Press (Dumbbell)", Frame(95f, 126f, 392f, 322f),
            "Dumbbell bench press from the side: the dumbbells are lowered to the sides of the chest, then pressed up",
            On(22f, 34f),
            behind = { dumbbellEnd(j.farHand + Offset(-6f, -3f), far = true) },
        ) { dumbbellEnd() }
    },
    "Incline Bench Press (Dumbbell)" to {
        inclinePress(
            "Incline Bench Press (Dumbbell)", Frame(70f, 78f, 377f, 370f),
            "Incline dumbbell press from the side: on a sloped bench, the dumbbells are lowered to the upper chest, then pressed up",
            On(8f, 34f), behind = { dumbbellEnd(j.farHand + Offset(-6f, -3f), far = true) },
        ) { dumbbellEnd() }
    },
    "Chest Press (Machine)" to {
        SideDrawing(
            "Chest Press (Machine)", Frame(158f, 41f, 329f, 407f), PULL,
            "Machine chest press from the side: sitting against the pad, the handles are pushed forward until the arms are almost straight",
            from = Pose(-6f, Offset(330f, 316f), Foot(228f, 421f), arm = On(30f, 46f), flare = 0.35f),
            to = Pose(-6f, Offset(330f, 316f), Foot(228f, 421f), arm = On(26f, 140f)),
            clearArm = true,
            behind = {
                floor(170f, 480f)
                frame(400f, 60f, 400f, 436f)
                frame(400f, 60f, 330f, 60f)
                seat(290f, 372f, 345f)
                bodyPad(-10f, 100f)
                rod(Offset(330f, 60f), j.farHand, 7f, c.steel)
            },
            inFront = { rod(Offset(330f, 60f), j.hand, 7f, c.steel); pulley(Offset(330f, 60f)); grip(radius = 7f) },
        )
    },
    "Dip" to {
        SideDrawing(
            "Dip", Frame(161f, 1f, 358f, 447f), LOWER,
            "Dip from the side: held up by straight arms on parallel bars, the body lowers until the elbows are bent, then pushes back up",
            from = Pose(12f, Offset(336f, 214f), Leg.Swing(8f, -84f), arm = At(312f, 234f)),
            to = Pose(30f, Offset(362f, 268f), Leg.Swing(12f, -92f), arm = At(312f, 234f), flare = 0.12f),
            clearArm = true,
            behind = {
                floor(200f, 480f)
                frame(236f, 236f, 236f, 436f, 6f)
                frame(230f, 236f, 420f, 236f, 6f)
            },
            inFront = { rod(Offset(236f, 242f), Offset(414f, 242f), 8f, c.steel); frame(236f, 242f, 236f, 436f); frame(414f, 242f, 414f, 436f) },
        )
    },
    "Decline Bench Press (Barbell)" to {
        SideDrawing(
            "Decline Bench Press (Barbell)", Frame(85f, 107f, 402f, 341f), LOWER,
            "Decline barbell press from the side: with the head lower than the hips, the bar is lowered to the lower chest, then pressed up",
            from = Pose(-106f, Offset(250f, 272f), Foot(155f, 345f), arm = From(0f, -143f)),
            to = Pose(-106f, Offset(250f, 272f), Foot(155f, 345f), arm = On(38f, 44f), flare = 0.35f),
            clearArm = true,
            behind = {
                floor(110f, 480f)
                farPlate(radius = 44f)
                frame(400f, 345f, 400f, 436f)
                frame(150f, 300f, 230f, 436f)
                frame(232f, 300f, 232f, 436f)
                bodyPad(-50f, 140f)
                drawCircle(c.pad, 13f, Offset(180f, 300f))
            },
            inFront = { drawCircle(c.pad, 12f, Offset(136f, 330f)); drawCircle(c.steel, 4f, Offset(136f, 330f)); plate(radius = 44f) },
        )
    },
    "Smith Machine Bench Press" to {
        flatPress(
            "Smith Machine Bench Press", Frame(95f, 77f, 392f, 371f),
            "Smith machine bench press from the side: the bar slides down its rails to the chest, then is pressed up",
            From(0f, -46f),
            behind = {
                frame(376f, 90f, 376f, 436f, 7f)
                frame(330f, 90f, 422f, 90f)
                farPlate(radius = 44f)
            },
        ) { plate(radius = 44f) }
    },
    "Floor Press (Dumbbell)" to {
        SideDrawing(
            "Floor Press (Dumbbell)", Frame(85f, 238f, 412f, 213f), LOWER,
            "Dumbbell floor press from the side: lying on the floor, the dumbbells are lowered until the upper arms touch the floor, then pressed up",
            from = Pose(-90f, Offset(250f, 412f), Foot(155f, 421f), arm = From(0f, -143f)),
            to = Pose(-90f, Offset(250f, 412f), Foot(155f, 421f), arm = From(-22f, -52f), flare = 0.6f),
            clearArm = true,
            behind = { floor(110f, 490f); dumbbellEnd(j.farHand + Offset(-6f, -3f), far = true) },
            inFront = { dumbbellEnd() },
        )
    },
    "Decline Push-up" to {
        pushUp(
            "Decline Push-up", Frame(40f, 250f, 507f, 198f),
            "Decline push-up from the side: with the feet on a bench, the straight body lowers until the chest is near the floor, then pushes back up",
            foot = Offset(470f, 302f), handX = 150f, up = 87.8f, low = 102.5f, flare = 0.28f,
        ) { floor(60f, 540f); bench(420f, 530f, 352f) }
    },
    "Pullover (Dumbbell)" to {
        SideDrawing(
            "Pullover (Dumbbell)", Frame(95f, 94f, 483f, 354f), LOWER,
            "Dumbbell pullover from the side: lying on a bench, nearly straight arms lower one dumbbell behind the head, then pull it back over the chest",
            from = Pose(-90f, LYING, BENCH_FOOT, arm = Arm.Swing(174f, 188f)),
            to = Pose(-90f, LYING, BENCH_FOOT, arm = Arm.Swing(254f, 268f)),
            clearArm = true,
            behind = { floor(110f, 560f); bench(228f, 440f, 331f) },
            inFront = { dumbbell(j.hand + dir(j.arm.turn) * 18f, j.arm.turn + 90f) },
        )
    },
)

private val SEAT_HIP = Offset(330f, 316f)
private val SEAT_FOOT = Foot(226f, 421f)

internal val shoulderSideDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Overhead Press (Barbell)" to {
        SideDrawing(
            "Overhead Press (Barbell)", Frame(82f, -120f, 454f, 568f), PULL,
            "Barbell overhead press from the side: standing, the bar is pressed from the shoulders until the arms are straight overhead",
            from = standing(-3f, 0f, 0f, From(-34f, -10f), flare = 0.1f),
            to = standing(0f, 0f, 0f, From(0f, -144f)),
            behind = { floor(200f, 420f); farPlate(radius = 44f) },
            inFront = { plate(radius = 44f) },
        )
    },
    "Front Raise (Dumbbell)" to {
        SideDrawing(
            "Front Raise (Dumbbell)", Frame(97f, -8f, 365f, 456f), PULL,
            "Dumbbell front raise from the side: standing, nearly straight arms lift forward to shoulder height",
            from = standing(0f, 0f, 0f, Arm.Swing(6f, 14f)),
            to = standing(0f, 0f, 0f, Arm.Swing(84f, 92f)),
            behind = { floor(140f, 420f); dumbbellEnd(j.farHand + Offset(-5f, -4f), far = true) },
            inFront = { dumbbellEnd() },
        )
    },
    "Shoulder Press (Machine)" to {
        SideDrawing(
            "Shoulder Press (Machine)", Frame(156f, 28f, 341f, 420f), PULL,
            "Machine shoulder press from the side: sitting against the pad, the handles are pushed up until the arms are almost straight",
            from = Pose(-6f, SEAT_HIP, SEAT_FOOT, arm = From(-34f, -22f), flare = 0.2f),
            to = Pose(-6f, SEAT_HIP, SEAT_FOOT, arm = From(-10f, -140f)),
            behind = {
                floor(170f, 490f)
                frame(430f, 130f, 430f, 436f)
                seat(290f, 372f, 345f)
                bodyPad(0f, 100f)
                rod(Offset(430f, 150f), j.farHand, 7f, c.steel)
            },
            inFront = { rod(Offset(430f, 150f), j.hand, 7f, c.steel); pulley(Offset(430f, 150f)); grip(radius = 7f) },
        )
    },
    "Landmine Press" to {
        SideDrawing(
            "Landmine Press", Frame(-48f, -52f, 475f, 500f), PULL,
            "Landmine press from the side: standing with a slight lean, one end of the bar is pressed up and forward from the shoulder",
            from = standing(10f, 6f, -8f, From(-40f, 0f), farArm = Arm.Swing(8f, 20f)),
            to = standing(14f, 6f, -8f, From(-88f, -112f), farArm = Arm.Swing(8f, 20f)),
            behind = { floor(-40f, 420f) },
            inFront = {
                val pivot = Offset(-10f, 430f)
                val along = (j.hand - pivot) / gap(j.hand, pivot)
                rod(pivot, j.hand + along * 16f, 7f, c.bar)
                slab(j.hand - along * 62f, j.hand - along * 46f, 72f)
                box(-34f, 424f, 44f, 17f, c.frame, 4f)
            },
        )
    },
    "Pike Push-up" to {
        SideDrawing(
            "Pike Push-up", Frame(82f, 166f, 385f, 286f), LOWER,
            "Pike push-up from the side: with the hips high, the elbows bend until the head is near the floor, then push back up",
            from = Pose(133f, Offset(318f, 208f), Foot(407f, 402f), arm = At(184f, 432f), toe = -38f, tilt = -8f),
            to = Pose(147f, Offset(296f, 230f), Foot(407f, 402f), arm = At(184f, 432f), flare = 0.15f, toe = -38f, tilt = -14f),
            flatHands = true,
            behind = { floor(90f, 460f) },
        )
    },
    "Push Press (Barbell)" to {
        SideDrawing(
            "Push Press (Barbell)", Frame(87f, -120f, 454f, 568f), RepTiming(0.8f, 0.4f, 1.6f, 0.5f),
            "Push press from the side: from a small knee bend, the legs straighten fast and the bar is pressed overhead",
            from = standing(-3f, 28f, -20f, From(-34f, -10f), flare = 0.1f),
            to = standing(0f, 0f, 0f, From(0f, -144f)),
            behind = { floor(200f, 430f); farPlate(radius = 44f) },
            inFront = { plate(radius = 44f) },
        )
    },
)
