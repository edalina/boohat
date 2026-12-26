package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RepTimingTest {
    private val timing = RepTiming(1.6f, 0.25f, 1f, 0.45f)

    @Test
    fun runsOutHoldsAndComesBack() {
        assertEquals(0f, timing.positionAt(0f), 0.001f)
        assertEquals(0.5f, timing.positionAt(0.8f), 0.001f)
        assertEquals(1f, timing.positionAt(1.7f), 0.001f)
        assertEquals(0.5f, timing.positionAt(2.35f), 0.001f)
        assertEquals(0f, timing.positionAt(3.1f), 0.001f)
        assertEquals(0.5f, timing.positionAt(timing.cycleSeconds + 0.8f), 0.001f)
    }

    @Test
    fun neverJumps() {
        val steps = (0..330).map { timing.positionAt(it / 100f) }
        assertTrue(steps.all { it in 0f..1f })
        assertTrue(steps.zipWithNext().all { (a, b) -> kotlin.math.abs(a - b) < 0.02f })
    }

    @Test
    fun playingOnFromADraggedPositionDoesNotJump() {
        listOf(0f, 0.1f, 0.5f, 0.9f, 1f).forEach {
            assertEquals(it, timing.positionAt(timing.secondsAt(it)), 0.001f)
        }
    }
}
