package com.boohat.app.data

import com.boohat.app.data.SimilarExercises.Movement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SimilarExercisesTest {

    private val library = DefaultExercises.all.mapIndexed { i, (name, group) ->
        ExerciseEntity(id = i + 1L, name = name, muscleGroup = group)
    }

    private fun ex(name: String) = library.first { it.name == name }
    private fun names(list: List<ExerciseEntity>) = list.map { it.name }

    @Test
    fun everyBuiltInExerciseHasAMovement() {
        val missing = library.filter { SimilarExercises.movementOf(it.name) == null }.map { it.name }
        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun specificPhrasesWinOverGeneralOnes() {
        assertEquals(Movement.KNEE_FLEXION, SimilarExercises.movementOf("Leg Curl"))
        assertEquals(Movement.CURL, SimilarExercises.movementOf("Hammer Curl"))
        assertEquals(Movement.KNEE_EXTENSION, SimilarExercises.movementOf("Leg Extension"))
        assertEquals(Movement.TRICEP, SimilarExercises.movementOf("Overhead Tricep Extension"))
        assertEquals(Movement.LUNGE, SimilarExercises.movementOf("Bulgarian Split Squat"))
        assertEquals(Movement.HINGE, SimilarExercises.movementOf("Romanian Deadlift"))
        assertEquals(Movement.INCLINE_PRESS, SimilarExercises.movementOf("Incline Bench Press (Dumbbell)"))
    }

    @Test
    fun customExerciseNamesAreUnderstood() {
        assertEquals(Movement.CHEST_PRESS, SimilarExercises.movementOf("Smith Machine Bench"))
        assertEquals(Movement.ROW, SimilarExercises.movementOf("Chest-supported row"))
        assertEquals(Movement.SQUAT, SimilarExercises.movementOf("Hack Squat"))
    }

    @Test
    fun benchPressSuggestsOtherPressesFirst() {
        val result = names(SimilarExercises.suggest(ex("Bench Press (Barbell)"), library))
        assertEquals(
            listOf("Bench Press (Dumbbell)", "Chest Press (Machine)", "Decline Bench Press (Barbell)"),
            result.take(3),
        )
        assertFalse("Bench Press (Barbell)" in result)
    }

    @Test
    fun sameMovementBeatsRelatedBeatsSameMuscle() {
        val squat = ex("Back Squat (Barbell)")
        assertEquals(3, SimilarExercises.score(squat, ex("Leg Press")))
        assertEquals(2, SimilarExercises.score(squat, ex("Walking Lunge (Dumbbell)")))
        assertEquals(1, SimilarExercises.score(squat, ex("Calf Raise")))
        assertEquals(0, SimilarExercises.score(squat, ex("Pull-up")))
    }

    @Test
    fun exercisesYouDoMoreRankHigherWithinTheSameScore() {
        val pullUp = ex("Pull-up")
        val pulldown = ex("Lat Pulldown")
        val result = SimilarExercises.suggest(pullUp, library, timesDone = mapOf(pulldown.id to 9))
        assertEquals("Lat Pulldown", result.first().name)
    }

    @Test
    fun excludedExercisesAreLeftOut() {
        val curl = ex("Bicep Curl (Barbell)")
        val hammer = ex("Hammer Curl")
        val result = SimilarExercises.suggest(curl, library, exclude = setOf(hammer.id))
        assertFalse(hammer in result)
        assertTrue(result.isNotEmpty())
    }

    @Test
    fun unknownCustomExerciseFallsBackToMuscleGroup() {
        val custom = ExerciseEntity(id = 999, name = "Sled Push", muscleGroup = "Legs", isCustom = true)
        val result = SimilarExercises.suggest(custom, library)
        assertTrue(result.isNotEmpty())
        assertTrue(result.all { it.muscleGroup == "Legs" })
    }
}
