package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressionTest {

    private fun s(weight: Double?, reps: Int) = LoggedSet(weight, reps)

    private fun suggest(vararg sessions: List<LoggedSet>, weighted: Boolean = true, inc: Double = 2.5) =
        Progression.suggest(sessions.toList(), weighted, repMin = 8, repMax = 12, incrementKg = inc)

    @Test
    fun noHistoryGivesNoSuggestion() {
        assertNull(suggest())
        assertNull(suggest(listOf(s(60.0, 0))))
    }

    @Test
    fun belowTopOfRangeAddsOneRepPerSet() {
        val result = suggest(listOf(s(60.0, 10), s(60.0, 9), s(60.0, 8)))!!
        assertEquals(ProgressionStep.ADD_REPS, result.step)
        assertEquals(listOf(SetTarget(60.0, 11), SetTarget(60.0, 10), SetTarget(60.0, 9)), result.targets)
    }

    @Test
    fun repsAreCappedAtTopOfRangeWhileOtherSetsCatchUp() {
        val result = suggest(listOf(s(60.0, 12), s(60.0, 11)))!!
        assertEquals(ProgressionStep.ADD_REPS, result.step)
        assertEquals(listOf(SetTarget(60.0, 12), SetTarget(60.0, 12)), result.targets)
    }

    @Test
    fun missedRepsBelowRangeAimForBottomOfRange() {
        val result = suggest(listOf(s(60.0, 6)))!!
        assertEquals(SetTarget(60.0, 8), result.targets.single())
    }

    @Test
    fun allSetsAtTopOfRangeAddsWeightAndResetsReps() {
        val result = suggest(listOf(s(60.0, 12), s(60.0, 12), s(60.0, 13)))!!
        assertEquals(ProgressionStep.ADD_WEIGHT, result.step)
        assertEquals(List(3) { SetTarget(62.5, 8) }, result.targets)
    }

    @Test
    fun backOffSetsKeepTheirWeightWhenTopSetsGoUp() {
        val result = suggest(listOf(s(100.0, 12), s(80.0, 10)))!!
        assertEquals(ProgressionStep.ADD_WEIGHT, result.step)
        assertEquals(listOf(SetTarget(102.5, 8), SetTarget(80.0, 11)), result.targets)
    }

    @Test
    fun threeSessionsWithoutProgressSuggestDeload() {
        val stuck = listOf(s(100.0, 8), s(100.0, 7))
        val result = suggest(stuck, stuck, stuck)!!
        assertEquals(ProgressionStep.DELOAD, result.step)
        assertEquals(listOf(SetTarget(90.0, 8), SetTarget(90.0, 8)), result.targets)
    }

    @Test
    fun deloadRoundsDownToIncrement() {
        val stuck = listOf(s(92.5, 9))
        val result = suggest(stuck, stuck, stuck)!!
        assertEquals(82.5, result.targets.single().weightKg!!, 1e-9) // 83.25 → 82.5
    }

    @Test
    fun slowButRealProgressIsNotADeload() {
        val result = suggest(
            listOf(s(100.0, 9), s(100.0, 8)), // most recent
            listOf(s(100.0, 8), s(100.0, 8)),
            listOf(s(100.0, 8), s(100.0, 7)),
        )!!
        assertEquals(ProgressionStep.ADD_REPS, result.step)
    }

    @Test
    fun newWeightResetsTheStallCount() {
        val result = suggest(
            listOf(s(102.5, 8)),
            listOf(s(100.0, 12)),
            listOf(s(100.0, 12)),
        )!!
        assertEquals(ProgressionStep.ADD_REPS, result.step)
        assertEquals(SetTarget(102.5, 9), result.targets.single())
    }

    @Test
    fun repsOnlyExercisesJustAddARep() {
        val result = suggest(listOf(s(null, 20), s(null, 15)), weighted = false)!!
        assertEquals(ProgressionStep.ADD_REPS, result.step)
        assertEquals(listOf(SetTarget(null, 21), SetTarget(null, 16)), result.targets)
    }

    @Test
    fun poundIncrementsLandOnRoundPounds() {
        val lb = 1 / 2.20462262185
        val result = suggest(listOf(s(225 * lb, 12)), inc = 5 * lb)!!
        assertEquals(230.0, result.targets.single().weightKg!! / lb, 1e-6)
    }

    @Test
    fun extraSetsCopyTheLastTarget() {
        val result = suggest(listOf(s(60.0, 10)))!!
        assertEquals(SetTarget(60.0, 11), result.forSet(3))
    }
}
