package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import com.boohat.app.data.RepTiming
import com.boohat.app.ui.drawings.Arm.At
import com.boohat.app.ui.drawings.Arm.From
import com.boohat.app.ui.drawings.Arm.On
import com.boohat.app.ui.drawings.Leg.Foot

// Arm exercises seen from the side.

private val HIP_ON_SEAT = Offset(330f, 316f)
private val FEET = Foot(226f, 421f)

/** A standing curl. */
private fun curl(
    name: String, frame: Frame, description: String, end: Float = 142f,
    behind: SideScene.() -> Unit = {}, inFront: SideScene.() -> Unit,
) = SideDrawing(
    name, frame, PULL, description,
    from = standing(0f, 0f, 0f, Arm.Swing(2f, 10f)),
    to = standing(0f, 0f, 0f, Arm.Swing(12f, end)),
    behind = { floor(180f, 420f); behind() },
    inFront = inFront,
)

private fun pushdown(name: String, frame: Frame, description: String, inFront: SideScene.() -> Unit) = SideDrawing(
    name, frame, PULL, description,
    from = standing(10f, 6f, -6f, Arm.Swing(6f, 112f)),
    to = standing(10f, 6f, -6f, Arm.Swing(4f, 8f)),
    behind = { floor(80f, 420f); cableMachine(Offset(226f, 10f), j.hand, start.hand, x = 90f) },
    inFront = inFront,
)

internal val armSideDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Bicep Curl (Barbell)" to {
        curl(
            "Bicep Curl (Barbell)", Frame(117f, -8f, 365f, 456f),
            "Barbell curl from the side: with the elbows at the sides, the bar is curled up to the shoulders, then lowered",
            behind = { farPlate(radius = 36f) },
        ) { plate(radius = 36f) }
    },
    "Bicep Curl (Dumbbell)" to {
        curl(
            "Bicep Curl (Dumbbell)", Frame(117f, -8f, 365f, 456f),
            "Dumbbell curl from the side: with the elbows at the sides and palms up, the dumbbells are curled up to the shoulders",
            behind = { dumbbellEnd(j.farHand + Offset(-5f, -3f), far = true) },
        ) { dumbbellEnd() }
    },
    "Hammer Curl" to {
        curl(
            "Hammer Curl", Frame(117f, -8f, 365f, 456f),
            "Hammer curl from the side: with the palms facing each other, the dumbbells are curled up with the thumbs on top",
            behind = { dumbbell(j.farHand + Offset(-5f, -3f), j.arm.turn, far = true) },
        ) { dumbbell(turn = j.arm.turn) }
    },
    "Preacher Curl" to {
        SideDrawing(
            "Preacher Curl", Frame(125f, 105f, 312f, 343f), PULL,
            "Preacher curl from the side: with the upper arms resting on a sloped pad, the bar is curled up, then lowered slowly",
            from = Pose(14f, HIP_ON_SEAT, FEET, arm = Arm.Swing(55f, 64f)),
            to = Pose(14f, HIP_ON_SEAT, FEET, arm = Arm.Swing(55f, 164f)),
            behind = {
                floor(170f, 430f)
                seat(290f, 372f, 345f)
                frame(262f, 262f, 262f, 436f)
                val s = start.arm.top
                val e = start.arm.mid
                val below = Offset(13f, 19f)
                rod(s + below + dir(55f) * 10f, e + below + dir(55f) * 20f, 14f, c.pad)
                farPlate(radius = 28f)
            },
            inFront = { plate(radius = 28f) },
        )
    },
    "Tricep Pushdown (Cable)" to {
        pushdown(
            "Tricep Pushdown (Cable)", Frame(67f, -9f, 366f, 457f),
            "Cable tricep pushdown from the side: with the elbows at the sides, the bar is pushed down until the arms are straight",
        ) { grip(radius = 7f) }
    },
    "Skull Crusher" to {
        SideDrawing(
            "Skull Crusher", Frame(95f, 114f, 412f, 334f), LOWER,
            "Skull crusher from the side: lying on a bench, only the elbows bend to lower the bar towards the head, then straighten",
            from = Pose(-90f, Offset(250f, 300f), Foot(165f, 421f), arm = Arm.Swing(188f, 188f)),
            to = Pose(-90f, Offset(250f, 300f), Foot(165f, 421f), arm = Arm.Swing(194f, 296f)),
            behind = { floor(110f, 500f); farPlate(radius = 30f); bench(228f, 462f, 331f) },
            inFront = { plate(radius = 30f) },
        )
    },
    "Overhead Tricep Extension" to {
        SideDrawing(
            "Overhead Tricep Extension", Frame(79f, -129f, 462f, 577f), LOWER,
            "Overhead tricep extension from the side: with the upper arms still, a dumbbell is lowered behind the head, then lifted overhead",
            from = standing(0f, 0f, 0f, Arm.Swing(176f, 182f)),
            to = standing(0f, 0f, 0f, Arm.Swing(170f, 312f)),
            behind = { floor(200f, 420f) },
            inFront = { dumbbell(j.hand + dir(j.arm.turn) * 22f, j.arm.turn + 90f) },
        )
    },
    "EZ-Bar Curl" to {
        curl(
            "EZ-Bar Curl", Frame(117f, -8f, 365f, 456f),
            "EZ-bar curl from the side: with the elbows at the sides, the angled bar is curled up to the shoulders, then lowered",
            behind = { farPlate(radius = 28f) },
        ) { plate(radius = 28f) }
    },
    "Cable Curl" to {
        SideDrawing(
            "Cable Curl", Frame(32f, -7f, 395f, 455f), PULL,
            "Cable curl from the side: facing a low cable, the bar is curled up to the shoulders, then lowered slowly",
            from = standing(-3f, 0f, 0f, Arm.Swing(4f, 24f)),
            to = standing(-3f, 0f, 0f, Arm.Swing(12f, 138f)),
            behind = { floor(40f, 420f); cableMachine(Offset(158f, 414f), j.hand, start.hand) },
            inFront = { grip(radius = 7f) },
        )
    },
    "Incline Curl (Dumbbell)" to {
        SideDrawing(
            "Incline Curl (Dumbbell)", Frame(120f, 147f, 357f, 301f), PULL,
            "Incline dumbbell curl from the side: leaning back on a sloped bench with the arms hanging, the dumbbells are curled up",
            from = Pose(-34f, Offset(290f, 326f), Foot(190f, 421f), arm = Arm.Swing(-4f, 4f)),
            to = Pose(-34f, Offset(290f, 326f), Foot(190f, 421f), arm = Arm.Swing(2f, 136f)),
            behind = {
                floor(130f, 470f)
                dumbbellEnd(j.farHand + Offset(-6f, -3f), far = true)
                frame(392f, 240f, 392f, 436f)
                seat(246f, 326f, 355f)
                bodyPad(-40f, 116f)
            },
            inFront = { dumbbellEnd() },
        )
    },
    "Concentration Curl" to {
        SideDrawing(
            "Concentration Curl", Frame(132f, 149f, 325f, 299f), PULL,
            "Concentration curl from the side: sitting and leaning forward with the arm against the thigh, one dumbbell is curled up",
            from = Pose(46f, HIP_ON_SEAT, Foot(236f, 421f), arm = Arm.Swing(2f, 8f), farArm = At(232f, 312f), tilt = 10f),
            to = Pose(46f, HIP_ON_SEAT, Foot(236f, 421f), arm = Arm.Swing(2f, 136f), farArm = At(232f, 312f), tilt = 10f),
            behind = { floor(140f, 450f); bench(280f, 430f, 345f) },
            inFront = { dumbbellEnd() },
        )
    },
    "Reverse Curl (EZ-Bar)" to {
        curl(
            "Reverse Curl (EZ-Bar)", Frame(117f, -8f, 365f, 456f),
            "Reverse curl from the side: with the palms facing down, the bar is curled up to chest height, then lowered", end = 124f,
            behind = { farPlate(radius = 28f) },
        ) { plate(radius = 28f) }
    },
    "Wrist Curl" to {
        SideDrawing(
            "Wrist Curl", Frame(102f, 132f, 355f, 316f), RepTiming(0.9f, 0.4f, 1.1f, 0.35f),
            "Wrist curl from the side: with the forearms resting on the thighs, only the hands curl up, then lower",
            from = Pose(36f, HIP_ON_SEAT, Foot(236f, 421f), arm = At(204f, 288f), wrist = -45f),
            to = Pose(36f, HIP_ON_SEAT, Foot(236f, 421f), arm = At(204f, 288f), wrist = 50f),
            behind = { floor(110f, 450f); bench(280f, 430f, 345f) },
            inFront = { plate(j.hand + dir(j.arm.turn + wrist) * 15f, 24f) },
        )
    },
    "Close-Grip Bench Press" to {
        SideDrawing(
            "Close-Grip Bench Press", Frame(95f, 100f, 392f, 348f), LOWER,
            "Close-grip bench press from the side: with the elbows near the ribs, the bar is lowered to the lower chest, then pressed up",
            from = Pose(-90f, Offset(250f, 300f), Foot(165f, 421f), arm = From(0f, -143f)),
            to = Pose(-90f, Offset(250f, 300f), Foot(165f, 421f), arm = On(46f, 44f), flare = 0.1f),
            clearArm = true,
            behind = { floor(110f, 480f); frame(462f, 160f, 462f, 436f); farPlate(radius = 44f); bench(228f, 462f, 331f) },
            inFront = { plate(radius = 44f) },
        )
    },
    "Rope Pushdown (Cable)" to {
        pushdown(
            "Rope Pushdown (Cable)", Frame(67f, -9f, 366f, 457f),
            "Rope pushdown from the side: with the elbows at the sides, the rope is pushed down until the arms are straight",
        ) {
            val down = dir(j.arm.turn - 40f * (1 - p))
            rod(j.hand, j.hand + down * 20f, 6f, c.cable)
            drawCircle(c.bar, 6f, j.hand + down * 22f)
        }
    },
    "Tricep Kickback (Dumbbell)" to {
        SideDrawing(
            "Tricep Kickback (Dumbbell)", Frame(92f, 114f, 385f, 334f), PULL,
            "Tricep kickback from the side: leaning forward with the upper arm beside the body, the elbow straightens to lift the dumbbell back",
            from = standing(68f, 30f, -10f, Arm.Swing(-78f, 6f), farArm = At(196f, 312f)),
            to = standing(68f, 30f, -10f, Arm.Swing(-78f, -76f), farArm = At(196f, 312f)),
            behind = { floor(100f, 470f); bench(110f, 260f, 324f) },
            inFront = { dumbbell(turn = j.arm.turn) },
        )
    },
    "Tricep Dip (Bench)" to {
        SideDrawing(
            "Tricep Dip (Bench)", Frame(82f, 98f, 425f, 350f), LOWER,
            "Bench dip from the side: with the hands on a bench behind the body, the hips lower towards the floor, then push back up",
            from = Pose(-4f, Offset(322f, 312f), Foot(152f, 412f), arm = At(378f, 330f), toe = 40f),
            to = Pose(4f, Offset(330f, 384f), Foot(152f, 412f), arm = At(378f, 330f), toe = 46f),
            flatHands = true,
            behind = { floor(90f, 500f); bench(352f, 480f, 340f) },
        )
    },
    "Diamond Push-up" to {
        pushUp(
            "Diamond Push-up", Frame(41f, 237f, 506f, 213f),
            "Diamond push-up from the side: with the hands together under the chest and the elbows close, the straight body lowers, then pushes back up",
            foot = Offset(470f, 393f), handX = 162f, up = 72.2f, low = 86.2f, flare = 0.05f,
        ) { floor(60f, 540f) }
    },
    "Overhead Tricep Extension (Cable)" to {
        SideDrawing(
            "Overhead Tricep Extension (Cable)", Frame(182f, -62f, 415f, 511f), PULL,
            "Cable overhead tricep extension from the side: facing away from the machine, the elbows straighten to pull the rope from behind the head",
            from = Pose(14f, Offset(318f, 218f), Foot(262f, 421f), arm = Arm.Swing(152f, 286f), farLeg = Foot(376f, 396f), farToe = -52f),
            to = Pose(14f, Offset(318f, 218f), Foot(262f, 421f), arm = Arm.Swing(152f, 156f), farLeg = Foot(376f, 396f), farToe = -52f),
            behind = { floor(190f, 590f); rearCableMachine(Offset(476f, 60f), j.hand, start.hand) },
            inFront = { grip(radius = 7f) },
        )
    },
    "Preacher Curl (Machine)" to {
        SideDrawing(
            "Preacher Curl (Machine)", Frame(42f, 105f, 395f, 343f), PULL,
            "Machine preacher curl from the side: with the upper arms on a sloped pad, the handles are curled up, then lowered slowly",
            from = Pose(14f, HIP_ON_SEAT, FEET, arm = Arm.Swing(55f, 64f)),
            to = Pose(14f, HIP_ON_SEAT, FEET, arm = Arm.Swing(55f, 164f)),
            behind = {
                floor(50f, 430f)
                stack(66f, 6f + 60f * p, top = 150f)
                seat(290f, 372f, 345f)
                frame(262f, 262f, 262f, 436f)
                frame(136f, 300f, 262f, 300f)
                val below = Offset(13f, 19f)
                rod(start.arm.top + below + dir(55f) * 10f, start.arm.mid + below + dir(55f) * 20f, 14f, c.pad)
            },
            inFront = {
                val side = dir(j.arm.turn - 90f) * 17f
                rod(j.arm.mid + side, j.hand + side, 7f, c.steel)
                rod(j.hand + side, j.hand, 7f, c.steel)
                pulley(j.arm.mid + side)
                grip(radius = 7f)
            },
        )
    },
    "Spider Curl" to {
        SideDrawing(
            "Spider Curl", Frame(142f, 111f, 335f, 337f), PULL,
            "Spider curl from the side: lying chest down on a sloped bench with the arms hanging, the dumbbells are curled up, then lowered slowly",
            from = Pose(52f, Offset(356f, 262f), Foot(410f, 421f), arm = Arm.Swing(0f, 6f)),
            to = Pose(52f, Offset(356f, 262f), Foot(410f, 421f), arm = Arm.Swing(0f, 140f)),
            behind = {
                floor(150f, 470f)
                dumbbellEnd(j.farHand + Offset(-6f, -3f), far = true)
                frame(322f, 310f, 322f, 436f)
                frame(276f, 436f, 368f, 436f)
                bodyPad(6f, 116f, chest = true)
            },
            inFront = { dumbbellEnd() },
        )
    },
)

