package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import com.boohat.app.ui.drawings.Arm.At
import com.boohat.app.ui.drawings.Arm.From
import com.boohat.app.ui.drawings.Arm.On
import com.boohat.app.ui.drawings.Leg.Foot

// Back exercises seen from the side.

private val HIP_ON_SEAT = Offset(330f, 316f)
private val FEET = Foot(226f, 421f)

/** Bent over and rowing towards the body. */
private fun bentRow(name: String, frame: Frame, description: String, behind: SideScene.() -> Unit, inFront: SideScene.() -> Unit) =
    SideDrawing(
        name, frame, PULL, description,
        from = standing(60f, 35f, -8f, From(6f, 143f)),
        to = standing(60f, 35f, -8f, On(84f, 38f)),
        clearArm = true,
        behind = behind,
        inFront = inFront,
    )

/** Hanging from a bar at (300, 40). */
private fun hangingPull(name: String, frame: Frame, description: String, flare: Float, top: Float) = SideDrawing(
    name, frame, PULL, description,
    from = Pose(4f, Offset(315f, 308f), Leg.Swing(6f, -104f), arm = At(300f, 40f), tilt = -6f),
    to = Pose(-10f, Offset(300f + top, 202f), Leg.Swing(14f, -98f), arm = At(300f, 40f), flare = flare, tilt = -12f),
    clearArm = true,
    behind = { frame(300f, 40f, 440f, 40f); frame(440f, 40f, 440f, 436f); floor(200f, 480f) },
    inFront = { grip(Offset(300f, 40f), 7f) },
)

internal val backSideDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Deadlift (Barbell)" to {
        SideDrawing(
            "Deadlift (Barbell)", Frame(137f, -8f, 365f, 456f), PULL,
            "Barbell deadlift from the side: the bar is lifted from the floor, close to the legs, until the body stands tall",
            from = standing(66f, 72f, -14f, At(286f, 386f)),
            to = standing(0f, 0f, 0f, At(292f, 224f)),
            behind = { floor(170f, 470f); farPlate(radius = 55f) },
            inFront = { plate(radius = 55f) },
        )
    },
    "Pull-up" to {
        hangingPull(
            "Pull-up", Frame(156f, -11f, 367f, 459f),
            "Pull-up from the side: hanging from a bar, the body is pulled up until the chin is over the bar, then lowers slowly", 0.3f, 42f,
        )
    },
    "Chin-up" to {
        hangingPull(
            "Chin-up", Frame(156f, -11f, 367f, 459f),
            "Chin-up from the side: with the palms facing the body, the chin is pulled over the bar, then the body lowers slowly", 0f, 48f,
        )
    },
    "Bent-over Row (Barbell)" to {
        bentRow(
            "Bent-over Row (Barbell)", Frame(142f, 97f, 315f, 351f),
            "Barbell row from the side: bent forward with a flat back, the bar is pulled to the stomach, then lowered",
            behind = { floor(150f, 450f); farPlate(radius = 44f) },
        ) { plate(radius = 44f) }
    },
    "One-arm Row (Dumbbell)" to {
        SideDrawing(
            "One-arm Row (Dumbbell)", Frame(122f, 163f, 365f, 285f), PULL,
            "One-arm dumbbell row from the side: with one hand and knee on a bench, the dumbbell is pulled up beside the ribs",
            from = Pose(80f, Offset(350f, 236f), Foot(352f, 421f), arm = From(6f, 142f), farArm = At(214f, 344f), farLeg = Leg.Swing(3f, -88f)),
            to = Pose(80f, Offset(350f, 236f), Foot(352f, 421f), arm = On(74f, 26f), farArm = At(214f, 344f), farLeg = Leg.Swing(3f, -88f)),
            clearArm = true,
            behind = { floor(130f, 480f); bench(170f, 450f, 353f) },
            inFront = { dumbbell() },
        )
    },
    "Seated Cable Row" to {
        SideDrawing(
            "Seated Cable Row", Frame(2f, 9f, 445f, 439f), PULL,
            "Seated cable row from the side: sitting tall, the handle is pulled to the stomach, then goes forward slowly",
            from = Pose(14f, Offset(350f, 350f), Foot(170f, 362f), arm = From(-128f, 58f), toe = 62f),
            to = Pose(-4f, Offset(350f, 350f), Foot(170f, 362f), arm = On(84f, 46f), toe = 62f),
            clearArm = true,
            behind = {
                floor(10f, 440f)
                cableMachine(Offset(104f, 290f), j.hand, start.hand)
                frame(140f, 420f, 380f, 420f)
                frame(140f, 320f, 140f, 436f, 7f)
                seat(290f, 400f, 379f)
            },
            inFront = { grip(radius = 7f) },
        )
    },
    "T-Bar Row" to {
        bentRow(
            "T-Bar Row", Frame(102f, 97f, 475f, 351f),
            "T-bar row from the side: bent forward with a flat back, the loaded end of the bar is pulled to the stomach, then lowered",
            behind = { floor(110f, 570f) },
        ) {
            val pivot = Offset(545f, 432f)
            val along = (j.hand - pivot) / gap(j.hand, pivot)
            rod(pivot, j.hand + along * 62f, 7f, c.bar)
            slab(j.hand + along * 34f, j.hand + along * 50f, 72f)
            box(526f, 424f, 38f, 17f, c.frame, 4f)
            grip(radius = 7f)
        }
    },
    "Face Pull" to {
        SideDrawing(
            "Face Pull", Frame(-18f, -6f, 445f, 454f), PULL,
            "Face pull from the side: a rope is pulled from a high cable towards the face with the elbows high",
            from = standing(-4f, 4f, -6f, From(-140f, -22f)),
            to = standing(-6f, 4f, -6f, From(-38f, -36f), flare = 0.45f),
            bend = -1f,
            behind = { floor(-10f, 420f); cableMachine(Offset(76f, 44f), j.hand - Offset(24f, 3f), start.hand - Offset(24f, 3f)) },
            inFront = { rod(j.hand - Offset(24f, 3f), j.hand + Offset(8f, 3f), 5f, c.cable) },
        )
    },
    "Pendlay Row (Barbell)" to {
        SideDrawing(
            "Pendlay Row (Barbell)", Frame(142f, 191f, 335f, 257f), PULL,
            "Pendlay row from the side: with the back level, the bar is pulled from the floor to the lower chest, then returns to the floor",
            from = standing(80f, 60f, -14f, At(258f, 386f)),
            to = standing(80f, 60f, -14f, On(62f, 42f)),
            clearArm = true,
            behind = { floor(150f, 470f); farPlate(radius = 55f) },
            inFront = { plate(radius = 55f) },
        )
    },
    "Chest-Supported Row (Dumbbell)" to {
        SideDrawing(
            "Chest-Supported Row (Dumbbell)", Frame(162f, 111f, 315f, 337f), PULL,
            "Chest-supported row from the side: lying chest down on a sloped bench, the dumbbells are pulled up to the sides",
            from = Pose(52f, Offset(356f, 262f), Foot(410f, 421f), arm = From(0f, 143f)),
            to = Pose(52f, Offset(356f, 262f), Foot(410f, 421f), arm = On(70f, 22f)),
            clearArm = true,
            behind = {
                floor(170f, 470f)
                dumbbell(j.farHand + Offset(-8f, -4f), far = true)
                frame(262f, 262f, 262f, 436f)
                frame(262f, 300f, 340f, 436f)
                bodyPad(6f, 116f, chest = true)
            },
            inFront = { dumbbell() },
        )
    },
    "Seated Row (Machine)" to {
        SideDrawing(
            "Seated Row (Machine)", Frame(102f, 101f, 335f, 347f), PULL,
            "Machine row from the side: with the chest against the pad, the handles are pulled back beside the body",
            from = Pose(4f, HIP_ON_SEAT, FEET, arm = From(-138f, 30f)),
            to = Pose(4f, HIP_ON_SEAT, FEET, arm = From(-52f, 66f)),
            clearArm = true,
            behind = {
                floor(110f, 430f)
                seat(290f, 372f, 345f)
                frame(268f, 250f, 200f, 250f)
                frame(200f, 250f, 150f, 436f)
                bodyPad(22f, 76f, chest = true)
                rod(Offset(170f, 380f), j.farHand, 7f, c.steel)
            },
            inFront = { rod(Offset(170f, 380f), j.hand, 7f, c.steel); pulley(Offset(170f, 380f)); grip(radius = 7f) },
        )
    },
    "Inverted Row" to {
        SideDrawing(
            "Inverted Row", Frame(29f, 207f, 488f, 241f), PULL,
            "Inverted row from the side: lying under a bar with a straight body, the chest is pulled up to the bar",
            from = standing(-82f, 82f, 82f, At(420f, 230f), foot = Offset(88f, 418f), toe = 76f),
            to = standing(-66f, 66f, 66f, At(420f, 230f), foot = Offset(88f, 418f), toe = 62f, flare = 0.25f),
            clearArm = true,
            behind = { floor(60f, 510f); frame(420f, 230f, 420f, 436f) },
            inFront = { grip(Offset(420f, 230f), 8f) },
        )
    },
    "Assisted Pull-up (Machine)" to {
        SideDrawing(
            "Assisted Pull-up (Machine)", Frame(114f, -52f, 398f, 498f), PULL,
            "Assisted pull-up from the side: kneeling on a pad that helps lift, the body is pulled up to the handles, then lowers slowly",
            from = Pose(4f, Offset(315f, 266f), Leg.Swing(2f, -84f), arm = At(300f, 0f), tilt = -6f),
            to = Pose(-8f, Offset(338f, 162f), Leg.Swing(2f, -84f), arm = At(300f, 0f), flare = 0.3f, tilt = -10f),
            clearArm = true,
            behind = {
                frame(300f, 0f, 200f, 0f)
                frame(200f, 0f, 200f, 436f)
                frame(170f, 436f, 440f, 436f)
                rod(Offset(200f, 400f), Offset(j.leg.mid.x - 18, j.leg.mid.y + 22), 8f, c.steel)
            },
            inFront = {
                rod(Offset(j.leg.mid.x - 16, j.leg.mid.y + 24), Offset(j.leg.mid.x + 70, j.leg.mid.y + 24), 13f, c.pad)
                grip(Offset(300f, 0f), 7f)
            },
        )
    },
    "Straight-Arm Pulldown (Cable)" to {
        SideDrawing(
            "Straight-Arm Pulldown (Cable)", Frame(-28f, 0f, 455f, 448f), PULL,
            "Straight-arm pulldown from the side: leaning slightly forward, nearly straight arms sweep the bar down to the thighs",
            from = standing(22f, 14f, -8f, Arm.Swing(112f, 122f)),
            to = standing(16f, 12f, -8f, Arm.Swing(-2f, 12f)),
            clearArm = true,
            behind = { floor(-20f, 420f); cableMachine(Offset(82f, 34f), j.hand, start.hand) },
            inFront = { grip(radius = 7f) },
        )
    },
    "Rack Pull (Barbell)" to {
        SideDrawing(
            "Rack Pull (Barbell)", Frame(137f, -8f, 365f, 456f), PULL,
            "Rack pull from the side: the bar is lifted from safety bars at knee height until the body stands tall",
            from = standing(50f, 34f, -6f, At(280f, 300f)),
            to = standing(0f, 0f, 0f, At(292f, 224f)),
            behind = {
                floor(170f, 470f)
                farPlate(radius = 55f)
                frame(210f, 180f, 210f, 436f)
                frame(420f, 180f, 420f, 436f)
                rod(Offset(210f, 310f), Offset(420f, 310f), 7f, c.steel)
            },
            inFront = { plate(radius = 55f) },
        )
    },
    "Back Extension" to {
        SideDrawing(
            "Back Extension", Frame(85f, 59f, 422f, 389f), LOWER,
            "Back extension from the side: with the hips on a sloped pad and the ankles held, the chest lowers, then rises until the body is straight",
            from = Pose(42f, Offset(300f, 232f), Leg.Swing(-42f, -42f), arm = On(48f, 40f), flare = 0.3f, toe = -42f),
            to = Pose(116f, Offset(300f, 232f), Leg.Swing(-42f, -42f), arm = On(48f, 40f), flare = 0.3f, toe = -42f),
            behind = {
                floor(180f, 500f)
                frame(290f, 310f, 290f, 436f)
                frame(290f, 340f, 440f, 424f)
                frame(250f, 436f, 470f, 436f)
                rod(Offset(270f, 268f), Offset(312f, 316f), 18f, c.pad)
            },
            inFront = { drawCircle(c.pad, 12f, j.foot + Offset(4f, -21f)); drawCircle(c.steel, 4f, j.foot + Offset(4f, -21f)) },
        )
    },
    "Close-Grip Lat Pulldown" to {
        SideDrawing(
            "Close-Grip Lat Pulldown", Frame(42f, -13f, 395f, 461f), PULL,
            "Close-grip lat pulldown from the side: sitting with the thighs held down, the handle is pulled from overhead to the upper chest, then rises slowly",
            from = Pose(-12f, HIP_ON_SEAT, FEET, arm = From(-46f, -134f), tilt = -8f),
            to = Pose(-12f, HIP_ON_SEAT, FEET, arm = On(20f, 50f), tilt = -8f),
            clearArm = true,
            behind = {
                floor(50f, 430f)
                val lift = Offset(0f, 26f)
                cableMachine(Offset(312f, 6f), j.hand - lift, start.hand - lift, x = 66f)
                rod(j.hand - lift, j.hand, 7f, c.bar)
                seat(290f, 372f, 345f)
                frame(132f, 283f, 262f, 283f, 7f)
            },
            inFront = { drawCircle(c.pad, 13f, Offset(262f, 283f)); drawCircle(c.steel, 4f, Offset(262f, 283f)); grip(radius = 7f) },
        )
    },
    "Trap Bar Deadlift" to {
        SideDrawing(
            "Trap Bar Deadlift", Frame(137f, -8f, 365f, 456f), PULL,
            "Trap bar deadlift from the side: standing inside the bar with the hands at the sides, the legs push until the body stands tall",
            from = standing(56f, 90f, -20f, At(300f, 386f)),
            to = standing(0f, 0f, 0f, At(306f, 224f)),
            behind = { floor(170f, 470f); farPlate(radius = 55f) },
            inFront = { rod(j.hand - Offset(38f, 0f), j.hand + Offset(38f, 0f), 6f, c.bar); plate(radius = 55f) },
        )
    },
    "Good Morning (Barbell)" to {
        SideDrawing(
            "Good Morning (Barbell)", Frame(121f, -8f, 365f, 456f), LOWER,
            "Good morning from the side: with a bar on the upper back, the hips push back and the flat back leans forward, then the body stands up",
            from = standing(2f, 2f, 0f, On(-3f, -28f), flare = 0.25f),
            to = standing(72f, 22f, -5f, On(-3f, -28f), flare = 0.25f),
            bend = -1f,
            behind = { floor(150f, 460f); farPlate(j.onBody(-3f, -28f), 40f) },
            inFront = { plate(j.onBody(-3f, -28f), 40f) },
        )
    },
)
