package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MuscleMapTest {

    private val library = DefaultExercises.all.mapIndexed { i, (name, group) ->
        ExerciseEntity(id = i + 1L, name = name, muscleGroup = group)
    }

    private fun ex(name: String) = library.first { it.name == name }

    @Test
    fun everyBuiltInExerciseWorksSomeMuscle() {
        val missing = library.filter { MuscleMap.targetsOf(it).main.isEmpty() }.map { it.name }
        assertEquals(emptyList<String>(), missing)
    }

    @Test
    fun mainMusclesGetOnePointPerSetAndHelpersHalf() {
        val points = MuscleMap.points(listOf(ex("Bench Press (Barbell)") to 3))
        assertEquals(mapOf(Muscle.CHEST to 3.0, Muscle.FRONT_DELTS to 1.5, Muscle.TRICEPS to 1.5), points)
    }

    @Test
    fun pointsAddUpAcrossExercises() {
        val points = MuscleMap.points(
            listOf(
                ex("Bench Press (Barbell)") to 3,
                ex("Overhead Press (Barbell)") to 2,
                ex("Lat Pulldown") to 4,
            )
        )
        assertEquals(3.0, points.getValue(Muscle.CHEST), 1e-9)
        assertEquals(1.5 + 2.0, points.getValue(Muscle.FRONT_DELTS), 1e-9)
        assertEquals(1.5 + 1.0, points.getValue(Muscle.TRICEPS), 1e-9)
        assertEquals(4.0, points.getValue(Muscle.LATS), 1e-9)
        assertEquals(2.0, points.getValue(Muscle.BICEPS), 1e-9)
    }

    @Test
    fun namesThatShareAMovementCanWorkDifferentMuscles() {
        assertEquals(listOf(Muscle.FRONT_DELTS), MuscleMap.targetsOf(ExerciseEntity(name = "Front Raise (Cable)", muscleGroup = "Shoulders")).main)
        assertEquals(listOf(Muscle.SIDE_DELTS), MuscleMap.targetsOf(ExerciseEntity(name = "Lateral Raise", muscleGroup = "Shoulders")).main)
        assertTrue(Muscle.TRAPS in MuscleMap.targetsOf(ExerciseEntity(name = "Deadlift (Barbell)", muscleGroup = "Back")).helpers)
        assertTrue(Muscle.TRAPS !in MuscleMap.targetsOf(ExerciseEntity(name = "Romanian Deadlift", muscleGroup = "Legs")).helpers)
    }

    @Test
    fun newerExercisesWorkTheRightMuscles() {
        val expected = mapOf(
            "Decline Push-up" to listOf(Muscle.CHEST),
            "Pullover (Dumbbell)" to listOf(Muscle.CHEST, Muscle.LATS),
            "Close-Grip Lat Pulldown" to listOf(Muscle.LATS),
            "Trap Bar Deadlift" to listOf(Muscle.QUADS, Muscle.GLUTES),
            "Good Morning (Barbell)" to listOf(Muscle.HAMSTRINGS, Muscle.GLUTES),
            "Push Press (Barbell)" to listOf(Muscle.FRONT_DELTS),
            "Lateral Raise (Machine)" to listOf(Muscle.SIDE_DELTS),
            "Rear Delt Fly (Cable)" to listOf(Muscle.REAR_DELTS),
            "Diamond Push-up" to listOf(Muscle.TRICEPS),
            "Overhead Tricep Extension (Cable)" to listOf(Muscle.TRICEPS),
            "Preacher Curl (Machine)" to listOf(Muscle.BICEPS),
            "Spider Curl" to listOf(Muscle.BICEPS),
            "Bodyweight Squat" to listOf(Muscle.QUADS, Muscle.GLUTES),
            "Box Squat (Barbell)" to listOf(Muscle.QUADS, Muscle.GLUTES),
            "Single-Leg Romanian Deadlift (Dumbbell)" to listOf(Muscle.HAMSTRINGS, Muscle.GLUTES),
            "Kettlebell Swing" to listOf(Muscle.HAMSTRINGS, Muscle.GLUTES),
            "Cable Pull-Through" to listOf(Muscle.HAMSTRINGS, Muscle.GLUTES),
            "Leg Press Calf Raise" to listOf(Muscle.CALVES),
            "Hip Adduction (Machine)" to listOf(Muscle.ADDUCTORS),
            "V-up" to listOf(Muscle.ABS),
        )
        // No muscle group, so a name the rules don't know can't pass by falling back to its group.
        assertEquals(expected, expected.keys.associateWith { MuscleMap.targetsOf(ExerciseEntity(name = it, muscleGroup = "")).main })
        expected.keys.forEach { ex(it) }
        assertEquals(listOf(Muscle.GLUTES), MuscleMap.targetsOf(ex("Hip Abduction (Machine)")).main)
        assertEquals(emptyList<String>(), DefaultExercises.repsOnly.filter { name -> library.none { it.name == name } })
    }

    @Test
    fun unknownNamesFallBackToTheMuscleGroup() {
        val custom = ExerciseEntity(name = "Mystery machine", muscleGroup = "Back")
        assertEquals(mapOf(Muscle.LATS to 2.0, Muscle.UPPER_BACK to 2.0), MuscleMap.points(listOf(custom to 2)))
        assertEquals(emptyMap<Muscle, Double>(), MuscleMap.points(listOf(ExerciseEntity(name = "Sled", muscleGroup = "Other") to 3)))
    }

    @Test
    fun zeroSetsGiveNoPoints() {
        assertEquals(emptyMap<Muscle, Double>(), MuscleMap.points(listOf(ex("Bench Press (Barbell)") to 0)))
    }
}
