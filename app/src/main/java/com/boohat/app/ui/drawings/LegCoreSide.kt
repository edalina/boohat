package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import com.boohat.app.data.RepTiming
import com.boohat.app.ui.drawings.Arm.At
import com.boohat.app.ui.drawings.Arm.From
import com.boohat.app.ui.drawings.Arm.On
import com.boohat.app.ui.drawings.Leg.Foot

// Leg exercises seen from the side.

private val HIP_ON_SEAT = Offset(330f, 316f)
private val HANGING = Arm.Swing(-2f, 6f)

/** Two poses that differ only in a few numbers: hips back and down with a level bar path. */
private fun hinge(name: String, frame: Frame, description: String, low: Pose, radius: Float) = SideDrawing(
    name, frame, LOWER, description,
    from = standing(2f, 2f, 0f, At(290f, 224f)),
    to = low,
    behind = { floor(170f, 470f); farPlate(radius = radius) },
    inFront = { plate(radius = radius) },
)

/** A lunge or split stance holding dumbbells. */
private fun dumbbellLunge(
    name: String, frame: Frame, description: String, from: Pose, to: Pose,
    timing: RepTiming = LOWER, front: SideScene.() -> Unit = {}, behind: SideScene.() -> Unit,
) = SideDrawing(
    name, frame, timing, description, from, to,
    behind = { behind(); dumbbell(j.farHand + Offset(-8f, -4f), far = true) },
    inFront = { front(); dumbbell() },
)

private fun SideScene.legPressSeat() {
    floor(90f, 490f)
    rod(Offset(116f, 172f), Offset(330f, 386f), 9f, c.frame)
    frame(116f, 172f, 116f, 436f)
    frame(330f, 386f, 330f, 436f)
    frame(440f, 330f, 440f, 436f)
    bodyPad(-46f, 126f)
    rod(j.onBody(118f, -37f), Offset(372f, 398f), 13f, c.pad)
}

internal val legSideDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Front Squat (Barbell)" to {
        SideDrawing(
            "Front Squat (Barbell)", Frame(138f, -4f, 362f, 452f), LOWER,
            "Front squat from the side: with the bar on the front of the shoulders and the elbows high, the hips drop, then the body stands up",
            from = standing(0f, -2f, -2f, Arm.Swing(80f, 236f), flare = 0.14f),
            to = standing(0f, 88f, -34f, Arm.Swing(76f, 232f), flare = 0.14f),
            balance = Offset(-8f, 30f), balanceX = 296f,
            behind = { floor(178f, 460f); farPlate(j.onBody(-8f, 32f), 50f) },
            inFront = { plate(j.onBody(-8f, 32f), 50f) },
        )
    },
    "Goblet Squat" to {
        SideDrawing(
            "Goblet Squat", Frame(143f, -5f, 362f, 453f), LOWER,
            "Goblet squat from the side: holding one dumbbell against the chest, the hips drop between the legs, then the body stands up",
            from = standing(0f, -2f, -2f, On(28f, 44f), flare = 0.1f),
            to = standing(0f, 90f, -34f, On(28f, 44f), flare = 0.1f),
            balance = Offset(10f, 18f), balanceX = 304f,
            behind = { floor(190f, 460f) },
            inFront = { dumbbell(j.onBody(26f, 48f), j.chestTurn) },
        )
    },
    "Leg Press" to {
        SideDrawing(
            "Leg Press", Frame(82f, 120f, 430f, 328f), LOWER,
            "Leg press from the side: lying back in the seat, the knees bend to lower the platform, then push it back up",
            from = Pose(-50f, Offset(340f, 360f), Foot(192f, 213f), arm = At(366f, 372f), toe = 135f, tilt = -12f),
            to = Pose(-50f, Offset(340f, 360f), Foot(256f, 277f), arm = At(366f, 372f), toe = 135f, tilt = -12f),
            behind = {
                legPressSeat()
                val o = j.foot + Offset(-19f, -19f)
                drawCircle(c.farPlate, 44f, o + Offset(-24f, -20f))
                drawCircle(c.farPlateEdge, 44f, o + Offset(-24f, -20f), style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                rod(o + Offset(-34f, 34f), o + Offset(44f, -44f), 8f, c.steel)
            },
        )
    },
    "Romanian Deadlift" to {
        hinge(
            "Romanian Deadlift", Frame(134f, -8f, 365f, 456f),
            "Romanian deadlift from the side: the hips push back and the bar slides down the legs to mid-shin, then the body stands up",
            standing(66f, 28f, -6f, At(276f, 326f)), 44f,
        )
    },
    "Stiff-Leg Deadlift" to {
        hinge(
            "Stiff-Leg Deadlift", Frame(124f, -8f, 365f, 456f),
            "Stiff-leg deadlift from the side: with nearly straight legs, the hips bend and the bar lowers close to the legs",
            standing(84f, 14f, 6f, At(268f, 340f)), 44f,
        )
    },
    "Walking Lunge (Dumbbell)" to {
        dumbbellLunge(
            "Walking Lunge (Dumbbell)", Frame(130f, -7f, 370f, 462f),
            "Walking lunge from the side: a long step forward, the back knee lowers to just above the floor, then the body stands up",
            from = Pose(2f, Offset(350f, 208f), Foot(350f, 421f), arm = HANGING, farLeg = Foot(366f, 418f), farToe = 0f),
            to = Pose(2f, Offset(300f, 304f), Foot(232f, 421f), arm = HANGING, farLeg = Foot(392f, 402f), farToe = -52f),
        ) { floor(150f, 480f) }
    },
    "Reverse Lunge (Dumbbell)" to {
        dumbbellLunge(
            "Reverse Lunge (Dumbbell)", Frame(130f, -7f, 370f, 462f),
            "Reverse lunge from the side: a long step back, the back knee lowers to just above the floor, then the body stands up",
            from = Pose(2f, Offset(246f, 208f), Foot(246f, 421f), arm = HANGING, farLeg = Foot(236f, 418f), farToe = 0f),
            to = Pose(8f, Offset(310f, 304f), Foot(246f, 421f), arm = HANGING, farLeg = Foot(402f, 402f), farToe = -52f),
        ) { floor(150f, 480f) }
    },
    "Bulgarian Split Squat" to {
        dumbbellLunge(
            "Bulgarian Split Squat", Frame(142f, 3f, 375f, 445f),
            "Bulgarian split squat from the side: with the back foot on a bench, the body lowers until the front thigh is level, then stands up",
            from = Pose(6f, Offset(296f, 218f), Foot(262f, 421f), arm = HANGING, farLeg = Foot(440f, 326f), farToe = -72f),
            to = Pose(14f, Offset(334f, 302f), Foot(262f, 421f), arm = HANGING, farLeg = Foot(440f, 326f), farToe = -78f),
        ) { floor(150f, 510f); bench(408f, 494f, 352f) }
    },
    "Step-up (Dumbbell)" to {
        dumbbellLunge(
            "Step-up (Dumbbell)", Frame(77f, -95f, 434f, 543f),
            "Dumbbell step-up from the side: with one foot on a box, the front leg pushes until the body stands on top",
            from = Pose(16f, Offset(330f, 216f), Foot(238f, 331f), arm = HANGING, farLeg = Foot(356f, 418f), farToe = 0f),
            to = Pose(2f, Offset(240f, 120f), Foot(238f, 331f), arm = HANGING, farLeg = Foot(252f, 330f), farToe = 0f),
            timing = PULL,
            // In front, so the back foot passes behind the box.
            front = { box(178f, 352f, 104f, 90f, c.frame, 4f); box(178f, 352f, 104f, 10f, c.pad, 4f) },
        ) { floor(130f, 460f) }
    },
    "Leg Extension" to {
        SideDrawing(
            "Leg Extension", Frame(70f, 82f, 377f, 366f), PULL,
            "Leg extension from the side: sitting in the machine, the knees straighten to lift the roller, then bend slowly",
            from = Pose(-14f, Offset(330f, 290f), Leg.Swing(90f, -8f), arm = At(338f, 318f)),
            to = Pose(-14f, Offset(330f, 290f), Leg.Swing(90f, 82f), arm = At(338f, 318f)),
            behind = {
                floor(90f, 440f)
                seat(238f, 366f, 319f)
                bodyPad(-10f, 104f)
                rod(j.leg.mid + Offset(0f, 14f), j.foot + dir(j.leg.turn + 90f) * 22f, 7f, c.steel)
                pulley(j.leg.mid + Offset(0f, 14f))
            },
            inFront = {
                val roller = j.leg.mid + dir(j.leg.turn) * 88f + dir(j.leg.turn + 90f) * 20f
                drawCircle(c.pad, 12f, roller)
                drawCircle(c.steel, 4f, roller)
            },
        )
    },
    "Leg Curl" to {
        SideDrawing(
            "Leg Curl", Frame(62f, 144f, 486f, 304f), PULL,
            "Lying leg curl from the side: face down on the bench, the heels curl towards the glutes, then lower slowly",
            from = Pose(90f, Offset(300f, 290f), Leg.Swing(-90f, -88f), arm = At(150f, 372f), tilt = -14f),
            to = Pose(90f, Offset(300f, 290f), Leg.Swing(-90f, -200f), arm = At(150f, 372f), tilt = -14f),
            behind = { floor(70f, 540f); bench(110f, 390f, 324f); frame(150f, 336f, 150f, 372f, 6f) },
            inFront = {
                val roller = j.leg.mid + dir(j.leg.turn) * 88f + dir(j.leg.turn - 90f) * 22f
                rod(j.leg.mid, roller, 7f, c.steel)
                pulley(j.leg.mid)
                drawCircle(c.pad, 12f, roller)
                drawCircle(c.steel, 4f, roller)
            },
        )
    },
    "Seated Leg Curl (Machine)" to {
        SideDrawing(
            "Seated Leg Curl (Machine)", Frame(72f, 74f, 385f, 374f), PULL,
            "Seated leg curl from the side: with the thighs held down, the heels pull down and under the seat, then rise slowly",
            from = Pose(-16f, Offset(340f, 280f), Leg.Swing(90f, 80f), arm = At(296f, 252f)),
            to = Pose(-16f, Offset(340f, 280f), Leg.Swing(90f, -18f), arm = At(296f, 252f)),
            behind = {
                floor(80f, 450f)
                seat(262f, 376f, 309f)
                bodyPad(-10f, 104f)
            },
            inFront = {
                val roller = j.leg.mid + dir(j.leg.turn) * 88f + dir(j.leg.turn - 90f) * 22f
                rod(j.leg.mid, roller, 7f, c.steel)
                pulley(j.leg.mid)
                drawCircle(c.pad, 12f, roller)
                drawCircle(c.steel, 4f, roller)
                drawCircle(c.pad, 13f, Offset(262f, 243f))
                drawCircle(c.steel, 4f, Offset(262f, 243f))
            },
        )
    },
    "Hip Thrust" to {
        SideDrawing(
            "Hip Thrust", Frame(92f, 207f, 415f, 241f), PULL,
            "Hip thrust from the side: with the upper back on a bench and a bar over the hips, the hips lift until the body is level",
            from = Pose(-54f, Offset(290f, 378f), Foot(166f, 421f), arm = On(116f, 48f), tilt = -18f),
            to = Pose(-90f, Offset(266f, 312f), Foot(166f, 421f), arm = On(116f, 48f), tilt = -18f),
            behind = { floor(100f, 500f); farPlate(j.onBody(124f, 42f), 50f); bench(372f, 480f, 334f) },
            inFront = { plate(j.onBody(124f, 42f), 50f) },
        )
    },
    "Glute Bridge" to {
        SideDrawing(
            "Glute Bridge", Frame(102f, 286f, 405f, 165f), PULL,
            "Glute bridge from the side: lying on the floor with bent knees, the hips lift until the body is straight from shoulders to knees",
            from = Pose(-90f, Offset(266f, 412f), Foot(172f, 421f), arm = At(256f, 428f), flare = 0.06f),
            to = Pose(-114f, Offset(279f, 352f), Foot(172f, 421f), arm = At(256f, 428f), flare = 0.06f, tilt = -24f),
            flatHands = true,
            bend = -1f,
            behind = { floor(110f, 500f) },
        )
    },
    "Calf Raise" to {
        SideDrawing(
            "Calf Raise", Frame(103f, -55f, 402f, 503f), PULL,
            "Calf raise from the side: with the toes on a step, the heels lower for a stretch, then rise as high as they can",
            from = standing(0f, 0f, 0f, HANGING, foot = Offset(318f, 405f), toe = 14f),
            to = standing(0f, 0f, 0f, HANGING, foot = Offset(299f, 374f), toe = -34f),
            behind = {
                floor(190f, 420f)
                dumbbell(j.farHand + Offset(-8f, -4f), far = true)
                box(228f, 412f, 74f, 30f, c.frame, 3f)
            },
            inFront = { dumbbell() },
        )
    },
    "Seated Calf Raise" to {
        SideDrawing(
            "Seated Calf Raise", Frame(102f, 97f, 335f, 351f), PULL,
            "Seated calf raise from the side: with a pad on the thighs and the toes on a step, the heels lower, then rise as high as they can",
            from = Pose(4f, Offset(340f, 312f), Foot(242f, 403f), arm = At(240f, 264f), toe = 14f),
            to = Pose(4f, Offset(340f, 312f), Foot(224f, 374f), arm = At(240f, 240f), toe = -34f),
            behind = {
                floor(110f, 430f)
                seat(300f, 384f, 341f)
                box(152f, 410f, 74f, 32f, c.frame, 3f)
                frame(140f, 300f, 140f, 436f)
                rod(Offset(140f, 304f), Offset(j.leg.mid.x + 14, j.leg.mid.y - 32), 8f, c.steel)
                drawCircle(c.plateMoving, 26f, mix(Offset(140f, 304f), Offset(j.leg.mid.x + 14, j.leg.mid.y - 32), 0.35f))
            },
            inFront = {
                val pad = Offset(j.leg.mid.x + 16, j.leg.mid.y - 30)
                rod(pad - Offset(14f, 0f), pad + Offset(20f, 0f), 15f, c.pad)
            },
        )
    },
    "Hack Squat (Machine)" to {
        SideDrawing(
            "Hack Squat (Machine)", Frame(82f, 45f, 405f, 403f), LOWER,
            "Hack squat from the side: with the back on a sloped pad, the knees bend and the body slides down, then pushes back up",
            from = Pose(-32f, Offset(286f, 228f), Foot(172f, 396f), arm = On(8f, 40f), flare = 0.25f, toe = 24f),
            to = Pose(-32f, Offset(222f, 330f), Foot(172f, 396f), arm = On(8f, 40f), flare = 0.25f, toe = 24f),
            behind = {
                floor(90f, 480f)
                rod(Offset(230f, 424f), Offset(440f, 88f), 9f, c.frame)
                frame(440f, 88f, 440f, 436f)
                rod(Offset(110f, 392f), Offset(206f, 434f), 10f, c.steel)
                rod(j.onBody(-24f, -36f), j.onBody(136f, -36f), 14f, c.pad)
            },
            inFront = { rod(j.onBody(-22f, -28f), j.onBody(-24f, 6f), 13f, c.pad) },
        )
    },
    "Smith Machine Squat" to {
        SideDrawing(
            "Smith Machine Squat", Frame(137f, -7f, 364f, 455f), LOWER,
            "Smith machine squat from the side: the bar slides down its rails as the hips drop, then the body stands up",
            from = standing(0f, -6f, 6f, On(-3f, -28f), foot = Offset(300f, 421f), flare = 0.25f),
            to = standing(0f, 90f, -18f, On(-3f, -28f), foot = Offset(300f, 421f), flare = 0.25f),
            bend = -1f,
            balance = Offset(-3f, -28f), balanceX = 330f,
            behind = {
                floor(170f, 470f)
                frame(330f, 10f, 330f, 436f, 7f)
                frame(280f, 10f, 380f, 10f)
                farPlate(j.onBody(-3f, -28f), 50f)
            },
            inFront = { plate(j.onBody(-3f, -28f), 50f) },
        )
    },
    "Nordic Curl" to {
        SideDrawing(
            "Nordic Curl", Frame(57f, 86f, 470f, 362f), LOWER,
            "Nordic curl from the side: kneeling with the ankles held, the straight body leans forward slowly, then comes back up",
            from = standing(0f, 0f, -90f, On(40f, 56f), foot = Offset(437f, 408f), toe = -168f, flare = 0.2f),
            to = standing(58f, -58f, -90f, On(4f, 66f), foot = Offset(437f, 408f), toe = -168f, flare = 0.2f),
            behind = { floor(90f, 520f); box(300f, 423f, 190f, 18f, c.pad, 6f) },
            inFront = {
                frame(424f, 386f, 424f, 436f, 7f)
                drawCircle(c.pad, 12f, Offset(424f, 386f))
                drawCircle(c.steel, 4f, Offset(424f, 386f))
            },
        )
    },
    "Glute Kickback (Cable)" to {
        SideDrawing(
            "Glute Kickback (Cable)", Frame(42f, 9f, 441f, 449f), PULL,
            "Cable glute kickback from the side: holding the machine and leaning slightly forward, one leg pushes straight back against the cable",
            from = Pose(26f, Offset(316f, 211f), Leg.Swing(16f, -14f), arm = At(182f, 170f), farLeg = Foot(300f, 418f), farToe = 0f),
            to = Pose(32f, Offset(316f, 211f), Leg.Swing(-34f, -44f), arm = At(182f, 170f), farLeg = Foot(300f, 418f), farToe = 0f),
            behind = {
                floor(50f, 470f)
                cableMachine(Offset(166f, 418f), j.foot, start.foot, x = 88f)
                frame(150f, 170f, 182f, 170f, 7f)
            },
            inFront = { rod(j.foot + dir(j.leg.turn + 90f) * 9f, j.foot + dir(j.leg.turn - 90f) * 9f, 8f, c.pad) },
        )
    },
    "Bodyweight Squat" to {
        SideDrawing(
            "Bodyweight Squat", Frame(123f, -5f, 362f, 453f), LOWER,
            "Bodyweight squat from the side: the arms reach forward as the hips drop, then the body stands up",
            from = standing(0f, -2f, -2f, Arm.Swing(6f, 12f)),
            to = standing(0f, 90f, -34f, Arm.Swing(86f, 92f)),
            balance = Offset(10f, 18f), balanceX = 304f,
            behind = { floor(150f, 460f) },
        )
    },
    "Box Squat (Barbell)" to {
        SideDrawing(
            "Box Squat (Barbell)", Frame(147f, -7f, 364f, 455f), RepTiming(1.6f, 0.7f, 1.1f, 0.45f),
            "Box squat from the side: with a bar on the upper back, the hips move back until they rest on a box, pause, then the body stands up",
            from = standing(0f, -2f, -2f, On(-3f, -28f), flare = 0.25f),
            to = standing(0f, 86f, -14f, On(-3f, -28f), flare = 0.25f),
            bend = -1f,
            balance = Offset(-3f, -28f), balanceX = 312f,
            behind = {
                floor(170f, 490f)
                farPlate(j.onBody(-3f, -28f), 50f)
                box(374f, 342f, 92f, 100f, c.frame, 4f)
                box(374f, 342f, 92f, 11f, c.pad, 4f)
            },
            inFront = { plate(j.onBody(-3f, -28f), 50f) },
        )
    },
    "Single-Leg Romanian Deadlift (Dumbbell)" to {
        SideDrawing(
            "Single-Leg Romanian Deadlift (Dumbbell)", Frame(128f, -7f, 439f, 455f), LOWER,
            "Single-leg Romanian deadlift from the side: standing on one leg, the body leans forward as the other leg rises behind, then stands up",
            from = standing(2f, 6f, -6f, Arm.Swing(8f, 14f), farLeg = Leg.Swing(2f, -4f)),
            to = standing(78f, 22f, -8f, Arm.Swing(0f, 4f), farLeg = Leg.Swing(-78f, -82f)),
            behind = { floor(150f, 560f); dumbbellEnd(j.farHand + Offset(-6f, -3f), far = true) },
            inFront = { dumbbellEnd() },
        )
    },
    "Kettlebell Swing" to {
        SideDrawing(
            "Kettlebell Swing", Frame(102f, -8f, 365f, 456f), RepTiming(0.8f, 0.12f, 0.85f, 0.12f),
            "Kettlebell swing from the side: from a hip bend with the kettlebell between the legs, the hips snap forward and it floats to chest height",
            from = standing(62f, 38f, -12f, Arm.Swing(-38f, -34f)),
            to = standing(0f, 0f, 0f, Arm.Swing(82f, 86f)),
            // Behind the near leg while it's between the legs.
            behind = { floor(110f, 460f); if (p < 0.3f) kettlebell() },
            inFront = { if (p >= 0.3f) kettlebell() },
        )
    },
    "Cable Pull-Through" to {
        SideDrawing(
            "Cable Pull-Through", Frame(157f, -8f, 450f, 456f), PULL,
            "Cable pull-through from the side: facing away from a low cable, the hips push forward to stand up with the rope between the legs",
            from = standing(66f, 34f, -10f, Arm.Swing(-36f, -32f)),
            to = standing(0f, 0f, 0f, Arm.Swing(4f, 8f)),
            behind = { floor(170f, 600f); rearCableMachine(Offset(486f, 414f), j.hand, start.hand) },
            inFront = { grip(radius = 7f) },
        )
    },
    "Leg Press Calf Raise" to {
        SideDrawing(
            "Leg Press Calf Raise", Frame(82f, 92f, 430f, 356f), PULL,
            "Leg press calf raise from the side: with nearly straight legs, only the ankles move to push the platform away",
            from = Pose(-50f, Offset(340f, 360f), Foot(194f, 215f), arm = At(366f, 372f), toe = 152f, tilt = -12f),
            to = Pose(-50f, Offset(340f, 360f), Foot(194f, 215f), arm = At(366f, 372f), toe = 106f, tilt = -12f),
            behind = {
                legPressSeat()
                // The platform slides on its rails, staying under the balls of the feet.
                val toes = dir(j.leg.turn + 90f) * 30f + dir(j.leg.turn) * 22f
                val away = dir(135f)
                val o = j.foot + away * (toes.x * away.x + toes.y * away.y)
                val up = dir(225f)
                drawCircle(c.farPlate, 44f, o + up * 34f + away * 30f)
                drawCircle(c.farPlateEdge, 44f, o + up * 34f + away * 30f, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
                rod(o + up * 12f, o + up * 100f, 8f, c.steel)
            },
        )
    },
)

private val LYING = Offset(270f, 412f)

/** Hanging from a bar at (300, 10). */
private fun hangingRaise(name: String, frame: Frame, description: String, to: Leg.Swing) = SideDrawing(
    name, frame, PULL, description,
    from = Pose(3f, Offset(312f, 278f), Leg.Swing(4f, -4f), arm = At(300f, 10f), toe = -14f),
    to = Pose(-10f, Offset(286f, 274f), to, arm = At(300f, 10f), curl = 22f),
    behind = { frame(300f, 10f, 430f, 10f); frame(430f, 10f, 430f, 520f) },
    inFront = { grip(Offset(300f, 10f), 7f) },
)

internal val coreSideDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Crunch" to {
        SideDrawing(
            "Crunch", Frame(102f, 285f, 405f, 166f), PULL,
            "Crunch from the side: lying with bent knees, the shoulders curl up off the floor, then lower slowly",
            from = Pose(-90f, LYING, Foot(172f, 421f), arm = On(-40f, 4f), flare = 0.6f),
            to = Pose(-90f, LYING, Foot(172f, 421f), arm = On(-40f, 4f), flare = 0.6f, curl = 48f),
            behind = { floor(110f, 500f) },
        )
    },
    "Cable Crunch" to {
        SideDrawing(
            "Cable Crunch", Frame(42f, 9f, 465f, 439f), PULL,
            "Cable crunch from the side: kneeling and holding a rope beside the head, the back curls down towards the hips, then rises slowly",
            from = standing(8f, 6f, -90f, On(-44f, 32f), foot = Offset(427f, 425f), toe = -168f),
            to = standing(26f, 14f, -90f, On(-44f, 32f), foot = Offset(427f, 425f), toe = -168f, curl = 66f),
            behind = { floor(50f, 500f); cableMachine(Offset(192f, 40f), j.hand, start.hand, x = 78f) },
            inFront = { rod(j.hand, j.hand + (Offset(192f, 40f) - j.hand) / gap(j.hand, Offset(192f, 40f)) * 26f, 6f, c.cable) },
        )
    },
    "Hanging Leg Raise" to {
        hangingRaise(
            "Hanging Leg Raise", Frame(19f, -13f, 434f, 543f),
            "Hanging leg raise from the side: hanging from a bar, straight legs lift until they are level, then lower slowly", Leg.Swing(96f, 88f),
        )
    },
    "Hanging Knee Raise" to {
        hangingRaise(
            "Hanging Knee Raise", Frame(56f, -13f, 434f, 543f),
            "Hanging knee raise from the side: hanging from a bar, the knees lift towards the chest, then lower slowly", Leg.Swing(112f, 6f),
        )
    },
    "Ab Wheel Rollout" to {
        SideDrawing(
            "Ab Wheel Rollout", Frame(42f, 221f, 545f, 228f), LOWER,
            "Ab wheel rollout from the side: kneeling, the wheel rolls forward until the body is stretched out, then is pulled back",
            from = standing(66f, 2f, -90f, At(285f, 418f), foot = Offset(507f, 425f), toe = -168f, curl = 8f),
            to = standing(78f, -46f, -90f, At(81f, 418f), foot = Offset(507f, 425f), toe = -168f, curl = 4f),
            behind = { floor(50f, 580f) },
            inFront = {
                drawCircle(c.plateMoving, 22f, j.hand + Offset(0f, 2f), alpha = 0.8f)
                drawCircle(c.plateEdge, 22f, j.hand + Offset(0f, 2f), style = androidx.compose.ui.graphics.drawscope.Stroke(4f))
                grip(j.hand + Offset(0f, 2f))
            },
        )
    },
    "Lying Leg Raise" to {
        SideDrawing(
            "Lying Leg Raise", Frame(52f, 164f, 505f, 287f), PULL,
            "Lying leg raise from the side: lying flat, straight legs lift until they point up, then lower to just above the floor",
            from = Pose(-90f, Offset(320f, 412f), Leg.Swing(96f, 94f), arm = At(310f, 428f), flare = 0.06f),
            to = Pose(-90f, Offset(320f, 412f), Leg.Swing(172f, 176f), arm = At(310f, 428f), flare = 0.06f),
            flatHands = true,
            bend = -1f,
            behind = { floor(60f, 550f) },
        )
    },
    "Decline Sit-up" to {
        SideDrawing(
            "Decline Sit-up", Frame(105f, 56f, 382f, 392f), PULL,
            "Decline sit-up from the side: with the legs hooked and the head low, the back curls up towards the thighs, then lowers slowly",
            from = Pose(-106f, Offset(270f, 268f), Foot(175f, 341f), arm = On(44f, 42f), flare = 0.3f),
            to = Pose(-22f, Offset(270f, 268f), Foot(175f, 341f), arm = On(44f, 42f), flare = 0.3f, curl = 34f),
            behind = {
                floor(120f, 480f)
                frame(400f, 340f, 400f, 436f)
                frame(252f, 300f, 252f, 436f)
                frame(170f, 306f, 250f, 436f)
                bodyPad(-46f, 140f)
                drawCircle(c.pad, 13f, Offset(200f, 296f))
            },
            inFront = { drawCircle(c.pad, 12f, Offset(156f, 326f)); drawCircle(c.steel, 4f, Offset(156f, 326f)) },
        )
    },
    "Bicycle Crunch" to {
        SideDrawing(
            "Bicycle Crunch", Frame(48f, 286f, 499f, 163f), RepTiming(1f, 0.3f, 1f, 0.3f),
            "Bicycle crunch from the side: with the shoulders off the floor, one knee comes in as the other leg straightens, then they switch",
            from = Pose(-90f, Offset(300f, 412f), Leg.Swing(158f, 74f), arm = On(-40f, 4f), farLeg = Leg.Swing(106f, 98f), flare = 0.6f, curl = 38f),
            to = Pose(-90f, Offset(300f, 412f), Leg.Swing(106f, 98f), arm = On(-40f, 4f), farLeg = Leg.Swing(158f, 74f), flare = 0.6f, curl = 46f),
            behind = { floor(60f, 540f) },
        )
    },
    "V-up" to {
        SideDrawing(
            "V-up", Frame(44f, 188f, 563f, 264f), PULL,
            "V-up from the side: lying flat with the arms past the head, the legs and upper body lift together until the hands reach towards the feet",
            from = Pose(-90f, Offset(300f, 412f), Leg.Swing(92f, 90f), arm = Arm.Swing(266f, 270f)),
            to = Pose(-46f, Offset(300f, 412f), Leg.Swing(134f, 134f), arm = Arm.Swing(104f, 102f), curl = 16f),
            behind = { floor(60f, 600f) },
        )
    },
)
