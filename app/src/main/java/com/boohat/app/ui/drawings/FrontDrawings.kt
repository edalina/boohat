package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.boohat.app.data.RepTiming
import com.boohat.app.ui.drawings.Reach.Arc
import com.boohat.app.ui.drawings.Reach.To

// Exercises seen from the front, from behind or from above.

private val STANDING = Offset(0f, 203f)
private val SEATED = Offset(0f, 312f)
private val STAND_FEET = Point3(30f, 421f, 0f)
private val SEATED_FEET = Point3(48f, 421f, 100f)
private val ELBOW_BACK = Point3(0.2f, 0.3f, -1f)
private val ELBOW_DOWN = Point3(0.2f, 1f, 0f)

// ---------- Equipment ----------

private fun FrontScene.ground(half: Float = 170f) = drawLine(c.floor, Offset(-half, FLOOR), Offset(half, FLOOR), 2f)

/** A dumbbell held level across the picture, or at [turn] degrees. */
private fun FrontScene.weight(at: Offset, turn: Float = 0f) = dumbbellShape(at, turn, c.plateMoving, c.plateEdge, c.bar)

/** A dumbbell pointing at the viewer. */
private fun FrontScene.weightEnd(at: Offset) {
    drawCircle(c.plateMoving, 16f, at, alpha = 0.9f)
    drawCircle(c.plateEdge, 16f, at, style = Stroke(2f))
    drawCircle(c.bar, 5f, at)
}

private fun FrontScene.bothHands(block: (Offset) -> Unit) {
    block(j.leftArm.end.flat)
    block(j.rightArm.end.flat)
}

/** A loaded barbell at height [y], seen end to end. */
private fun FrontScene.barbell(y: Float, radius: Float = 38f, half: Float = 135f) {
    drawLine(c.bar, Offset(-half - 18, y), Offset(half + 18, y), 6f, StrokeCap.Round)
    for (side in floatArrayOf(-1f, 1f)) {
        val x = half * side
        box(x - 7, y - radius, 14f, radius * 2, c.plateMoving, 4f)
        drawRoundRect(c.plateEdge, Offset(x - 7, y - radius), Size(14f, radius * 2), CornerRadius(4f), style = Stroke(1.5f))
    }
}

/** A cable from a post at the side of the picture. */
private fun FrontScene.sideCable(x: Float, y: Float, to: Offset) {
    drawLine(c.frame, Offset(x, 10f), Offset(x, 436f), 16f, StrokeCap.Round)
    drawLine(c.frame, Offset(x - 30, 438f), Offset(x + 30, 438f), 9f, StrokeCap.Round)
    drawLine(c.cable, Offset(x, y), to, 2.2f)
    drawCircle(c.steel, 11f, Offset(x, y))
    drawCircle(c.dark1, 4f, Offset(x, y))
}

private fun FrontScene.chair(back: Boolean = true) {
    ground(140f)
    drawLine(c.frame, Offset(0f, 350f), Offset(0f, 436f), 12f, StrokeCap.Round)
    if (back) box(-34f, 168f, 68f, 160f, c.pad, 12f)
    box(-48f, 334f, 96f, 16f, c.pad, 7f)
}

// ---------- Exercises ----------

/** A straight-arm squeeze, standing between two cables. */
private fun cables(name: String, frame: Frame, description: String, from: Reach, to: Reach, pulleyY: Float) = FrontDrawing(
    name, frame, PULL, description,
    from = FrontPose(STANDING, from, elbow = ELBOW_BACK, foot = STAND_FEET),
    to = FrontPose(STANDING, to, elbow = Point3(1f, 0.2f, -0.2f), foot = STAND_FEET),
    behind = {
        ground(250f)
        sideCable(-230f, pulleyY, j.leftArm.end.flat)
        sideCable(230f, pulleyY, j.rightArm.end.flat)
    },
    inFront = { bothHands { drawCircle(c.bar, 6f, it) } },
)

/** Lying on a bench, seen from above. */
private fun lyingFly(name: String, frame: Frame, description: String) = FrontDrawing(
    name, frame, LOWER, description,
    from = FrontPose(STANDING, Arc(88f, 104f), elbow = Point3(1f, 0f, 0f), foot = Point3(46f, 312f, -100f)),
    to = FrontPose(STANDING, Arc(84f, 2f), elbow = Point3(0f, 0.4f, -1f), foot = Point3(46f, 312f, -100f)),
    sight = View.ABOVE,
    behind = { box(-40f, 14f, 80f, 214f, c.pad, 12f) },
    inFront = { bothHands { weight(it, 90f) } },
)

private fun seatedPress(name: String, frame: Frame, description: String, from: FrontPose, to: FrontPose) = FrontDrawing(
    name, frame, PULL, description, from, to,
    behind = { chair() },
    inFront = { bothHands { weight(it) } },
)

internal val frontDrawings: Map<String, () -> ExerciseDrawing> = mapOf(
    "Chest Fly (Dumbbell)" to {
        lyingFly(
            "Chest Fly (Dumbbell)", Frame(-202f, -13f, 403f, 353f),
            "Dumbbell fly from above: lying on a bench, nearly straight arms open wide to the sides, then close over the chest",
        )
    },
    "Incline Chest Fly (Dumbbell)" to {
        FrontDrawing(
            "Incline Chest Fly (Dumbbell)", Frame(-203f, 124f, 405f, 325f), LOWER,
            "Incline dumbbell fly from the front: leaning back on a sloped bench, nearly straight arms open wide, then close over the upper chest",
            from = FrontPose(SEATED, Arc(98f, 104f), elbow = Point3(1f, 0f, 0f), foot = SEATED_FEET, height = 0.82f),
            to = FrontPose(SEATED, Arc(92f, 4f), elbow = Point3(0f, 0.6f, -1f), foot = SEATED_FEET, height = 0.82f),
            behind = {
                ground(170f)
                drawLine(c.frame, Offset(0f, 350f), Offset(0f, 436f), 12f, StrokeCap.Round)
                box(-38f, 150f, 76f, 180f, c.pad, 12f)
                box(-48f, 334f, 96f, 16f, c.pad, 7f)
            },
            inFront = { bothHands { weight(it, 90f) } },
        )
    },
    "Cable Crossover" to {
        cables(
            "Cable Crossover", Frame(-268f, -13f, 540f, 462f),
            "Cable crossover from the front: standing between two high cables, the arms sweep down and together in front of the hips",
            Arc(104f, 10f), Arc(35f, 111f, 136f), 40f,
        )
    },
    "Cable Fly" to {
        cables(
            "Cable Fly", Frame(-268f, -13f, 540f, 462f),
            "Cable fly from the front: standing between two cables at chest height, nearly straight arms close in front of the chest",
            Arc(88f, 6f), Arc(88f, 106f), 92f,
        )
    },
    "Pec Deck (Machine)" to {
        FrontDrawing(
            "Pec Deck (Machine)", Frame(-185f, 82f, 369f, 367f), PULL,
            "Pec deck from the front: sitting against the pad, the handles are brought together in front of the chest, then open slowly",
            from = FrontPose(SEATED, Arc(88f, 4f, 124f), elbow = Point3(0f, 1f, -0.4f), foot = SEATED_FEET),
            to = FrontPose(SEATED, Arc(88f, 104f, 130f), elbow = Point3(1f, 0.4f, 0f), foot = SEATED_FEET),
            behind = {
                chair()
                drawLine(c.frame, Offset(-60f, 96f), Offset(60f, 96f), 12f, StrokeCap.Round)
                drawLine(c.frame, Offset(0f, 96f), Offset(0f, 170f), 12f, StrokeCap.Round)
                bothHands { drawLine(c.steel, Offset(if (it.x < 0) -56f else 56f, 96f), it - Offset(0f, 26f), 7f, StrokeCap.Round) }
            },
            inFront = { bothHands { drawLine(c.bar, it - Offset(0f, 28f), it + Offset(0f, 18f), 8f, StrokeCap.Round) } },
        )
    },
    "Shoulder Press (Dumbbell)" to {
        seatedPress(
            "Shoulder Press (Dumbbell)", Frame(-171f, 24f, 340f, 425f),
            "Dumbbell shoulder press from the front: sitting tall, the dumbbells are pressed from ear height until the arms are straight overhead",
            from = FrontPose(SEATED, To(44f, -46f, 14f), elbow = Point3(0.8f, 1f, 0.1f), foot = SEATED_FEET),
            to = FrontPose(SEATED, To(-4f, -142f, 8f), elbow = Point3(1f, 0.2f, 0.1f), foot = SEATED_FEET),
        )
    },
    "Arnold Press" to {
        seatedPress(
            "Arnold Press", Frame(-171f, 24f, 340f, 425f),
            "Arnold press from the front: the dumbbells start in front of the shoulders with the palms facing in, open out, and are pressed overhead",
            from = FrontPose(SEATED, To(-3f, -12f, 52f), elbow = Point3(0.1f, 1f, 0.6f), foot = SEATED_FEET),
            to = FrontPose(SEATED, To(-2f, -142f, 8f), elbow = Point3(1.4f, 0.1f, 0f), foot = SEATED_FEET),
        )
    },
    "Lateral Raise (Dumbbell)" to {
        FrontDrawing(
            "Lateral Raise (Dumbbell)", Frame(-201f, -13f, 401f, 462f), PULL,
            "Dumbbell lateral raise from the front: standing, the arms lift out to the sides to shoulder height, then lower slowly",
            from = FrontPose(STANDING, Arc(12f, 30f), elbow = ELBOW_BACK, foot = STAND_FEET),
            to = FrontPose(STANDING, Arc(88f, 12f), elbow = ELBOW_BACK, foot = STAND_FEET),
            behind = { ground() },
            inFront = { bothHands { weightEnd(it) } },
        )
    },
    "Lateral Raise (Cable)" to {
        FrontDrawing(
            "Lateral Raise (Cable)", Frame(-193f, -13f, 388f, 462f), PULL,
            "Cable lateral raise from the front: standing side-on to a low cable, the far arm lifts out to the side to shoulder height",
            from = FrontPose(STANDING, Arc(25f, 125f), To(66f, 80f, 0f), elbow = ELBOW_BACK, foot = STAND_FEET),
            to = FrontPose(STANDING, Arc(88f, 12f), To(66f, 80f, 0f), elbow = ELBOW_BACK, foot = STAND_FEET),
            oneArm = true,
            behind = {
                ground(180f)
                sideCable(-150f, 414f, Offset(-150f, 414f))
                drawLine(c.steel, Offset(-150f, 160f), j.leftArm.end.flat, 7f, StrokeCap.Round)
            },
            inFront = {
                drawLine(c.cable, Offset(-150f, 414f), j.rightArm.end.flat, 2.2f)
                drawCircle(c.bar, 6f, j.rightArm.end.flat)
            },
        )
    },
    "Upright Row (Barbell)" to {
        FrontDrawing(
            "Upright Row (Barbell)", Frame(-185f, -13f, 370f, 462f), PULL,
            "Barbell upright row from the front: the bar is pulled up close to the body until the elbows reach shoulder height",
            from = FrontPose(STANDING, To(-2f, 140f, 26f), elbow = Point3(1f, 0f, 0f), foot = STAND_FEET),
            to = FrontPose(STANDING, To(4f, 40f, 34f), elbow = Point3(1f, -0.5f, 0f), foot = STAND_FEET),
            behind = { ground() },
            inFront = { barbell(j.rightArm.end.y, 30f, 118f) },
        )
    },
    "Rear Delt Fly" to {
        FrontDrawing(
            "Rear Delt Fly", Frame(-202f, -13f, 403f, 255f), PULL,
            "Rear delt fly from above: bent forward with a flat back, the arms lift from below the chest out to the sides",
            from = FrontPose(STANDING, Arc(80f, 84f), elbow = Point3(1f, 0f, 0f), foot = Point3(28f, 214f, 212f), knee = Point3(0f, -1f, 0f)),
            to = FrontPose(STANDING, Arc(84f, 6f), elbow = Point3(0f, 0.3f, 1f), foot = Point3(28f, 214f, 212f), knee = Point3(0f, -1f, 0f)),
            sight = View.ABOVE,
            behind = { bothHands { weight(it, 90f) } },
        )
    },
    "Reverse Pec Deck" to {
        FrontDrawing(
            "Reverse Pec Deck", Frame(-198f, 82f, 395f, 367f), PULL,
            "Reverse pec deck from behind: with the chest against the pad, nearly straight arms open out to the sides",
            from = FrontPose(SEATED, Arc(88f, 88f), elbow = Point3(1f, 0.3f, 0f), foot = SEATED_FEET),
            to = FrontPose(SEATED, Arc(88f, 6f), elbow = Point3(0f, 0.6f, 1f), foot = SEATED_FEET),
            sight = View.BACK,
            behind = {
                chair()
                drawLine(c.frame, Offset(-60f, 96f), Offset(60f, 96f), 12f, StrokeCap.Round)
                bothHands {
                    drawLine(c.steel, Offset(if (it.x < 0) -56f else 56f, 96f), it - Offset(0f, 26f), 7f, StrokeCap.Round)
                    drawLine(c.bar, it - Offset(0f, 28f), it + Offset(0f, 18f), 8f, StrokeCap.Round)
                }
            },
        )
    },
    "Shrug (Dumbbell)" to {
        FrontDrawing(
            "Shrug (Dumbbell)", Frame(-185f, -13f, 370f, 462f), PULL,
            "Dumbbell shrug from behind: with straight arms at the sides, the shoulders lift towards the ears, then lower slowly",
            from = FrontPose(STANDING, Arc(12f, 0f, 142f), elbow = Point3(1f, 0f, 0f), foot = STAND_FEET),
            to = FrontPose(STANDING, Arc(12f, 0f, 142f), elbow = Point3(1f, 0f, 0f), foot = STAND_FEET, shrug = 26f),
            sight = View.BACK,
            behind = { ground() },
            inFront = { bothHands { weightEnd(it) } },
        )
    },
    "Shrug (Barbell)" to {
        FrontDrawing(
            "Shrug (Barbell)", Frame(-185f, -13f, 370f, 462f), PULL,
            "Barbell shrug from behind: holding the bar with straight arms, the shoulders lift towards the ears, then lower slowly",
            from = FrontPose(STANDING, To(20f, 138f, 26f), elbow = Point3(1f, 0f, 0f), foot = STAND_FEET),
            to = FrontPose(STANDING, To(20f, 138f, 26f), elbow = Point3(1f, 0f, 0f), foot = STAND_FEET, shrug = 26f),
            sight = View.BACK,
            behind = { ground(); barbell(j.rightArm.end.y, 40f) },
        )
    },
    "Sumo Deadlift (Barbell)" to {
        FrontDrawing(
            "Sumo Deadlift (Barbell)", Frame(-208f, 6f, 415f, 443f), PULL,
            "Sumo deadlift from behind: with a wide stance and the hands inside the legs, the bar is lifted from the floor until the body stands tall",
            from = FrontPose(Offset(0f, 304f), To(-18f, 132f, 40f), foot = Point3(100f, 421f, 0f), knee = Point3(1f, 0f, 0.6f), height = 0.55f),
            to = FrontPose(Offset(0f, 222f), To(-18f, 138f, 24f), foot = Point3(100f, 421f, 0f), knee = Point3(1f, 0f, 0.6f)),
            sight = View.BACK,
            behind = { ground(200f); barbell(j.rightArm.end.y, 54f, 158f) },
        )
    },
    "Hip Abduction (Machine)" to {
        FrontDrawing(
            "Hip Abduction (Machine)", Frame(-148f, 96f, 295f, 352f), PULL,
            "Hip abduction from the front: sitting in the machine, the knees push the pads apart, then come back together slowly",
            from = FrontPose(SEATED, To(14f, 128f, 10f), elbow = ELBOW_BACK, foot = Point3(24f, 414f, 104f), knee = Point3(0f, -0.3f, 1f)),
            to = FrontPose(SEATED, To(14f, 128f, 10f), elbow = ELBOW_BACK, foot = Point3(104f, 408f, 78f), knee = Point3(0.6f, -0.3f, 1f)),
            behind = { chair() },
            inFront = {
                for ((leg, side) in listOf(j.leftLeg to -1f, j.rightLeg to 1f)) {
                    val k = leg.mid.flat + Offset(22f * side, 4f)
                    drawLine(c.steel, Offset(30f * side, 396f), k + Offset(4f * side, 20f), 7f, StrokeCap.Round)
                    box(k.x - 7, k.y - 24, 14f, 50f, c.pad, 6f)
                }
            },
        )
    },
    "Russian Twist" to {
        FrontDrawing(
            "Russian Twist", Frame(-178f, 214f, 355f, 236f), RepTiming(1.1f, 0.3f, 1.1f, 0.3f),
            "Russian twist from the front: sitting on the floor and leaning back, the shoulders turn to move a weight from side to side",
            from = FrontPose(
                Offset(0f, 408f), To(-112f, 66f, 50f), To(24f, 66f, 50f), elbow = ELBOW_DOWN,
                foot = Point3(74f, 422f, 120f), knee = Point3(0.8f, -0.8f, 0.3f), height = 0.86f, turn = -34f,
            ),
            to = FrontPose(
                Offset(0f, 408f), To(24f, 66f, 50f), To(-112f, 66f, 50f), elbow = ELBOW_DOWN,
                foot = Point3(74f, 422f, 120f), knee = Point3(0.8f, -0.8f, 0.3f), height = 0.86f, turn = 34f,
            ),
            behind = { ground(170f) },
            inFront = { weight(j.hands.flat) },
        )
    },
    "Cable Woodchop" to {
        FrontDrawing(
            "Cable Woodchop", Frame(-253f, -13f, 490f, 462f), PULL,
            "Cable woodchop from the front: long arms pull a high cable down and across the body to the opposite hip",
            from = FrontPose(
                STANDING, To(-101f, -58f, 80f), To(19f, -58f, 80f), elbow = ELBOW_DOWN, foot = Point3(52f, 421f, 0f), turn = -30f, swing = 50f,
            ),
            to = FrontPose(
                STANDING, To(9f, 88f, 66f), To(-91f, 88f, 66f), elbow = ELBOW_DOWN, foot = Point3(52f, 421f, 0f), turn = 30f,
            ),
            behind = { ground(230f); sideCable(-210f, 30f, Offset(-210f, 30f)) },
            inFront = {
                drawLine(c.cable, Offset(-210f, 30f), j.hands.flat, 2.2f)
                drawCircle(c.bar, 7f, j.hands.flat)
            },
        )
    },
    "Pallof Press" to {
        FrontDrawing(
            "Pallof Press", Frame(-253f, -13f, 490f, 462f), PRESS_AND_HOLD,
            "Pallof press from the front: standing side-on to a cable, the handle is pressed straight out from the chest without letting the body turn",
            from = FrontPose(STANDING, To(-36f, 34f, 40f), elbow = Point3(1f, 0.6f, 0f), foot = Point3(40f, 421f, 0f)),
            to = FrontPose(STANDING, To(-36f, 26f, 134f), elbow = Point3(1f, 0.6f, 0f), foot = Point3(40f, 421f, 0f)),
            behind = { ground(230f); sideCable(-210f, 118f, Offset(-210f, 118f)) },
            inFront = {
                drawLine(c.cable, Offset(-210f, 118f), j.hands.flat, 2.2f)
                drawCircle(c.bar, 6f + 3f * p, j.hands.flat)
            },
        )
    },
    "Lateral Raise (Machine)" to {
        FrontDrawing(
            "Lateral Raise (Machine)", Frame(-148f, 96f, 295f, 353f), PULL,
            "Machine lateral raise from the front: sitting with bent elbows, the upper arms push the pads out and up to shoulder height",
            from = FrontPose(SEATED, To(14f, 78f, 62f), elbow = Point3(0.2f, 1f, -1f), foot = SEATED_FEET),
            to = FrontPose(SEATED, To(79f, 6f, 62f), elbow = Point3(1f, 0.1f, -1f), foot = SEATED_FEET),
            behind = {
                chair()
                for ((arm, side) in listOf(j.leftArm to -1f, j.rightArm to 1f)) {
                    val pivot = arm.top.flat + Offset(0f, -4f)
                    drawLine(c.frame, Offset(30f * side, 180f), pivot, 9f, StrokeCap.Round)
                    drawLine(c.steel, pivot, arm.mid.flat, 7f, StrokeCap.Round)
                }
            },
            inFront = {
                for ((arm, side) in listOf(j.leftArm to -1f, j.rightArm to 1f)) {
                    val s = arm.top.flat
                    val e = arm.mid.flat
                    val along = (e - s) / gap(s, e)
                    val out = Offset(along.y, -along.x) * (21f * side)
                    drawLine(c.pad, e + out - along * 34f, e + out + along * 4f, 14f, StrokeCap.Round)
                }
            },
        )
    },
    "Rear Delt Fly (Cable)" to {
        FrontDrawing(
            "Rear Delt Fly (Cable)", Frame(-268f, -13f, 540f, 462f), PULL,
            "Cable rear delt fly from behind: holding crossed cables at shoulder height, nearly straight arms open out to the sides",
            from = FrontPose(STANDING, Arc(88f, 106f), elbow = Point3(1f, 0.3f, 0f), foot = STAND_FEET),
            to = FrontPose(STANDING, Arc(88f, 8f), elbow = Point3(0f, 0.6f, 1f), foot = STAND_FEET),
            sight = View.BACK,
            behind = {
                ground(250f)
                sideCable(-230f, 74f, j.rightArm.end.flat)
                sideCable(230f, 74f, j.leftArm.end.flat)
            },
        )
    },
    "Hip Adduction (Machine)" to {
        FrontDrawing(
            "Hip Adduction (Machine)", Frame(-148f, 96f, 295f, 352f), PULL,
            "Hip adduction from the front: sitting in the machine, the knees squeeze the pads together, then open slowly",
            from = FrontPose(SEATED, To(14f, 128f, 10f), elbow = ELBOW_BACK, foot = Point3(104f, 408f, 78f), knee = Point3(0.6f, -0.3f, 1f)),
            to = FrontPose(SEATED, To(14f, 128f, 10f), elbow = ELBOW_BACK, foot = Point3(48f, 414f, 104f), knee = Point3(0f, -0.3f, 1f)),
            behind = { chair() },
            inFront = {
                for ((leg, side) in listOf(j.leftLeg to -1f, j.rightLeg to 1f)) {
                    val k = leg.mid.flat + Offset(-20f * side, 6f)
                    drawLine(c.steel, Offset(12f * side, 400f), k + Offset(0f, 40f), 7f, StrokeCap.Round)
                    box(k.x - 6, k.y + 10, 12f, 36f, c.pad, 6f)
                }
            },
        )
    },
)

private val PRESS_AND_HOLD = RepTiming(1.1f, 0.9f, 1.1f, 0.4f)
