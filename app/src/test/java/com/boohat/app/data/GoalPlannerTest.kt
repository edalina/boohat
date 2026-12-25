package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalPlannerTest {
    private val me = BodyDetails(Sex.MALE, 30, 170.0, 70.0, Activity.MODERATE, Aim.LOSE, Pace.STANDARD, 66.0)

    private fun ready(d: BodyDetails) = (GoalPlanner.plan(d) as PlanResult.Ready).plan
    private fun problem(d: BodyDetails) = (GoalPlanner.plan(d) as PlanResult.Problem).message

    @Test
    fun restingCaloriesFollowMifflinStJeor() {
        assertEquals(1617.5, GoalPlanner.restingCalories(Sex.MALE, 30, 170.0, 70.0), 0.001)
        assertEquals(1451.5, GoalPlanner.restingCalories(Sex.FEMALE, 30, 170.0, 70.0), 0.001)
    }

    @Test
    fun plansMatchTheApprovedMockup() {
        val lose = ready(me)
        assertEquals(DailyGoal(2130, 140, 260, 59), lose.goal)
        assertEquals(2510, lose.maintenance)
        assertEquals(-15, lose.percent)
        assertEquals(12, lose.weeksToTarget)
        assertEquals(DailyGoal(2880, 112, 428, 80), ready(me.copy(aim = Aim.GAIN, targetKg = null)).goal)
        assertEquals(DailyGoal(2760, 126, 391, 77), ready(me.copy(aim = Aim.MUSCLE, targetKg = null)).goal)
    }

    @Test
    fun macrosAddUpToTheCalories() {
        for (aim in Aim.entries) for (pace in Pace.entries) for (kg in listOf(50.0, 70.0, 95.0, 160.0)) {
            val g = ready(me.copy(aim = aim, pace = pace, weightKg = kg.coerceAtLeast(54.0), targetKg = null)).goal
            assertEquals(g.calories.toDouble(), g.protein * 4.0 + g.carbs * 4 + g.fat * 9, 3.0)
        }
    }

    @Test
    fun neverSuggestsBelowTheMinimum() {
        val small = BodyDetails(Sex.FEMALE, 60, 150.0, 48.0, Activity.SEDENTARY, Aim.LOSE, Pace.FASTER)
        val plan = ready(small)
        assertTrue(plan.atMinimum)
        assertTrue("was ${plan.goal.calories}", plan.goal.calories <= plan.maintenance)
        assertTrue(plan.goal.calories >= minOf(1200, plan.maintenance))
        assertFalse(ready(me).atMinimum)
    }

    @Test
    fun refusesUnsafeOrImpossibleRequests() {
        assertTrue(problem(me.copy(age = 17)).contains("adults"))
        assertTrue(problem(me.copy(weightKg = 52.0, targetKg = null)).contains("healthy range"))
        assertTrue(problem(me.copy(targetKg = 50.0)).contains("54 kg"))
        assertTrue(problem(me.copy(targetKg = 75.0)).contains("below"))
        assertTrue(problem(me.copy(aim = Aim.GAIN, targetKg = 65.0)).contains("above"))
        assertTrue(problem(me.copy(heightCm = 17.0)).contains("height"))
    }

    @Test
    fun noTargetMeansNoEstimateOfWeeks() = assertNull(ready(me.copy(targetKg = null)).weeksToTarget)

    @Test
    fun activityComesFromRecentTraining() {
        assertEquals(4.0, GoalPlanner.workoutsPerWeek(16, 200), 0.001)
        assertEquals("only started 10 days ago", 3.5, GoalPlanner.workoutsPerWeek(5, 10), 0.001)
        assertEquals(3.0, GoalPlanner.workoutsPerWeek(3, 2), 0.001)
        assertEquals(Activity.MODERATE, GoalPlanner.activityFor(4.0))
        assertEquals(Activity.LIGHT, GoalPlanner.activityFor(2.0))
        assertEquals(Activity.SEDENTARY, GoalPlanner.activityFor(0.25))
        assertEquals(Activity.HIGH, GoalPlanner.activityFor(6.0))
    }
}
