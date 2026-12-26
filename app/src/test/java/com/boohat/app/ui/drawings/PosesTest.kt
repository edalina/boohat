package com.boohat.app.ui.drawings

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Checks the joints only: drawing needs a real device. */
class PosesTest {
    private val steps = (0..20).map { it / 20f }

    // These three have their own drawing code, which needs Android to load.
    private val posed = previews - setOf("Push-up", "Lat Pulldown", "Back Squat (Barbell)")

    private fun near(message: String, expected: Float, a: Offset, b: Offset) = assertEquals(message, expected, gap(a, b), 1.5f)

    /** Legs and forearms never stretch. Upper arms may look shorter when they turn towards the viewer. */
    private fun check(name: String, j: Joints) {
        for (leg in listOf(j.leg, j.farLeg)) {
            near("$name thigh", THIGH, leg.top, leg.mid)
            near("$name shin", SHIN, leg.mid, leg.end)
            assertTrue("$name foot is under the floor", leg.end.y < FLOOR)
        }
        near("$name forearm", FORE, j.arm.mid, j.arm.end)
        assertTrue("$name upper arm", gap(j.arm.top, j.arm.mid) <= UPPER + 1)
    }

    @Test
    fun limbsKeepTheirLengthThroughEveryRep() {
        val hangingFrame = setOf("Hanging Leg Raise", "Hanging Knee Raise")
        for ((name, make) in posed) {
            val drawing = make() as? SideDrawing ?: continue
            if (name !in hangingFrame) steps.forEach { check(name, drawing.jointsAt(it)) }
        }
    }

    /** Their guides say to keep the arms straight, so the drawings must too. */
    @Test
    fun straightArmExercisesKeepTheArmsStraight() {
        val straight = listOf(
            "Deadlift (Barbell)", "Rack Pull (Barbell)", "Romanian Deadlift", "Stiff-Leg Deadlift", "Ab Wheel Rollout",
            "Hanging Leg Raise", "Hanging Knee Raise", "Straight-Arm Pulldown (Cable)", "Front Raise (Dumbbell)",
            "Chest Fly (Dumbbell)", "Incline Chest Fly (Dumbbell)", "Cable Crossover", "Cable Fly", "Rear Delt Fly", "Reverse Pec Deck",
            "Lateral Raise (Dumbbell)", "Lateral Raise (Cable)", "Shrug (Dumbbell)", "Shrug (Barbell)", "Sumo Deadlift (Barbell)",
            "Trap Bar Deadlift", "Pullover (Dumbbell)", "Rear Delt Fly (Cable)", "Single-Leg Romanian Deadlift (Dumbbell)",
            "Kettlebell Swing", "Cable Pull-Through", "Bodyweight Squat", "V-up",
        )
        val bent = straight.mapNotNull { name ->
            val drawing = posed.getValue(name)()
            val reach = steps.minOf { p ->
                when (drawing) {
                    is SideDrawing -> drawing.jointsAt(p).let { gap(it.shoulder, it.hand) }
                    is FrontDrawing -> drawing.jointsAt(p).rightArm.let { (it.end - it.top).length }
                    else -> 0f
                }
            }
            if (reach < 0.92f * (UPPER + FORE)) "$name $reach" else null
        }
        assertEquals(emptyList<String>(), bent)
    }

    @Test
    fun jointsMoveSmoothly() {
        for ((name, make) in posed) {
            val drawing = make() as? SideDrawing ?: continue
            steps.zipWithNext { a, b ->
                val from = drawing.jointsAt(a)
                val to = drawing.jointsAt(b)
                val moves = listOf(from.arm.mid to to.arm.mid, from.hand to to.hand, from.leg.mid to to.leg.mid, from.foot to to.foot, from.shoulder to to.shoulder)
                assertTrue("$name jumps at $a: ${moves.map { (x, y) -> gap(x, y) }}", moves.all { (x, y) -> gap(x, y) < 32f })
            }
        }
    }

    @Test
    fun jointsStayInsideThePicture() {
        for ((name, make) in posed) {
            val d = make()
            val joints = steps.flatMap { p ->
                when (d) {
                    is SideDrawing -> d.jointsAt(p).let { listOf(it.hand, it.foot, it.shoulder, it.hip, it.leg.mid, it.arm.mid) }
                    is FrontDrawing -> d.jointsAt(p).let { listOf(it.rightArm.end.flat, it.leftArm.end.flat, it.rightLeg.end.flat, it.chest) }
                    else -> emptyList()
                }
            }
            joints.forEach {
                assertTrue("$name: $it", it.x in d.left..d.left + d.width && it.y in d.top..d.top + d.height)
            }
        }
    }
}
