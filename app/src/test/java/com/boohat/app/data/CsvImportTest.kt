package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneOffset

class CsvImportTest {

    private val utc = ZoneOffset.UTC

    private fun millis(y: Int, mo: Int, d: Int, h: Int, mi: Int) =
        LocalDateTime.of(y, mo, d, h, mi).toInstant(utc).toEpochMilli()

    // Shaped like a Hevy "Export workouts" CSV: one row per set.
    private val hevyKg = """
        "title","start_time","end_time","description","exercise_title","superset_id","exercise_notes","set_index","set_type","weight_kg","reps","distance_km","duration_seconds","rpe"
        "Push Day","4 Jan 2024, 18:05","4 Jan 2024, 19:10","","Bench Press (Barbell)",,"",0,"warmup",40,10,,,
        "Push Day","4 Jan 2024, 18:05","4 Jan 2024, 19:10","","Bench Press (Barbell)",,"",1,"normal",80,8,,,8
        "Push Day","4 Jan 2024, 18:05","4 Jan 2024, 19:10","","Bench Press (Barbell)",,"",2,"failure",80,7,,,
        "Push Day","4 Jan 2024, 18:05","4 Jan 2024, 19:10","","Treadmill",,"",0,"normal",,,1.5,600,
        "Push Day","4 Jan 2024, 18:05","4 Jan 2024, 19:10","","Cable Fly",,"Felt good, ""slow"" reps
        second line of the note",0,"normal",15.5,12,,,
        "Legs","6 Jan 2024, 9:30","6 Jan 2024, 10:20","","Squat (Barbell)",,"",0,"normal",100,5,,,
        "Legs","6 Jan 2024, 9:30","6 Jan 2024, 10:20","","Pull Up",,"",0,"normal",,12,,,
    """.trimIndent()

    @Test
    fun hevyExport_groupsWorkoutsExercisesAndSets() {
        val plan = CsvImport.parse(hevyKg, utc)

        assertEquals(false, plan.weightsInLbs)
        assertEquals(2, plan.workouts.size)
        val push = plan.workouts[0]
        assertEquals("Push Day", push.name)
        assertEquals(millis(2024, 1, 4, 18, 5), push.startedAt)
        assertEquals(millis(2024, 1, 4, 19, 10), push.endedAt)
        assertEquals(listOf("Bench Press (Barbell)", "Cable Fly"), push.exercises.map { it.name })

        val bench = push.exercises[0].sets
        assertEquals(3, bench.size)
        assertTrue(bench[0].isWarmup)
        assertFalse(bench[1].isWarmup)
        assertFalse("failure sets count as working sets", bench[2].isWarmup)
        assertEquals(80.0, bench[1].weightKg!!, 0.001)
        assertEquals(8, bench[1].reps)

        assertEquals(15.5, push.exercises[1].sets[0].weightKg!!, 0.001)

        val legs = plan.workouts[1]
        assertEquals(millis(2024, 1, 6, 9, 30), legs.startedAt)
        assertNull("bodyweight set has no weight", legs.exercises[1].sets[0].weightKg)

        assertEquals("treadmill row has no reps", 1, plan.skippedRows)
        assertEquals(6, plan.setCount)
    }

    @Test
    fun poundsAreConvertedToKilograms() {
        val csv = """
            title,start_time,end_time,exercise_title,set_index,set_type,weight_lbs,reps
            Upper,12 Mar 2025 07:00,12 Mar 2025 08:00,Bench Press (Barbell),0,normal,225,5
        """.trimIndent()
        val plan = CsvImport.parse(csv, utc)
        val set = plan.workouts.single().exercises.single().sets.single()
        assertEquals(102.06, set.weightKg!!, 0.01)
        assertEquals(true, plan.weightsInLbs) // imported exercises will show lb
    }

    @Test
    fun strongStyleSemicolonFileWithDecimalCommas() {
        val csv = """
            Date;Workout Name;Exercise Name;Set Order;Weight;Reps
            2024-02-01 18:00:00;Pull;Deadlift (Barbell);W;60;5
            2024-02-01 18:00:00;Pull;Deadlift (Barbell);1;142,5;3
        """.trimIndent()
        val workout = CsvImport.parse(csv, utc).workouts.single()
        assertEquals("Pull", workout.name)
        assertEquals(millis(2024, 2, 1, 18, 0), workout.startedAt)
        val sets = workout.exercises.single().sets
        assertTrue(sets[0].isWarmup)
        assertEquals(142.5, sets[1].weightKg!!, 0.001)
    }

    private val unlabelled = """
        Date,Workout Name,Exercise Name,Weight,Reps
        2024-02-01 18:00:00,Push,Bench Press (Barbell),135,5
        2024-02-01 18:00:00,Push,Push-up,,20
    """.trimIndent()

    @Test
    fun weightsWithoutAUnitAreFlaggedAndCanBeReadAsPounds() {
        val asKg = CsvImport.parse(unlabelled, utc)
        assertTrue(asKg.unitUnknown)
        assertFalse(asKg.weightsInLbs)
        assertEquals(135.0, asKg.workouts.single().exercises[0].sets.single().weightKg!!, 0.001)

        val asLbs = asKg.readAsLbs()
        assertTrue(asLbs.weightsInLbs)
        assertEquals(61.235, asLbs.workouts.single().exercises[0].sets.single().weightKg!!, 0.001)
        assertNull(asLbs.workouts.single().exercises[1].sets.single().weightKg)
        assertEquals("converting twice changes nothing", asLbs, asLbs.readAsLbs())
    }

    @Test
    fun labelledOrMissingWeightsDontAskForAUnit() {
        assertFalse(CsvImport.parse(hevyKg, utc).unitUnknown)
        val repsOnly = "date,exercise,weight,reps\n2024-01-01,Push-up,,20"
        assertFalse(CsvImport.parse(repsOnly, utc).unitUnknown)
    }

    @Test
    fun weightUnitColumnIsUsed() {
        val csv = "date,exercise,weight,weight unit,reps\n2024-01-01,Squat,225,lbs,5"
        val plan = CsvImport.parse(csv, utc)
        assertFalse(plan.unitUnknown)
        assertTrue(plan.weightsInLbs)
        assertEquals(102.06, plan.workouts.single().exercises.single().sets.single().weightKg!!, 0.01)
    }

    @Test
    fun sameExerciseLaterInWorkoutStartsNewBlock() {
        val csv = """
            title,start_time,exercise_title,weight_kg,reps
            A,1 Jan 2024 10:00,Squat,100,5
            A,1 Jan 2024 10:00,Lunge,20,10
            A,1 Jan 2024 10:00,Squat,80,8
        """.trimIndent()
        val names = CsvImport.parse(csv, utc).workouts.single().exercises.map { it.name }
        assertEquals(listOf("Squat", "Lunge", "Squat"), names)
    }

    @Test
    fun exerciseNamesAreDistinctIgnoringCase() {
        val csv = """
            title,start_time,exercise_title,weight_kg,reps
            A,1 Jan 2024 10:00,Squat,100,5
            B,2 Jan 2024 10:00,squat,100,5
        """.trimIndent()
        assertEquals(listOf("Squat"), CsvImport.parse(csv, utc).exerciseNames)
    }

    @Test
    fun missingExerciseColumnGivesReadableError() {
        expectError("No exercise column") {
            CsvImport.parse("date,weight,reps\n2024-01-01,10,5", utc)
        }
    }

    @Test
    fun unreadableDatesGiveReadableError() {
        expectError("Couldn't understand dates") {
            CsvImport.parse("start_time,exercise_title,reps\nyesterday-ish,Squat,5", utc)
        }
    }

    @Test
    fun byteOrderMarkAndWindowsLineEndingsAreHandled() {
        val csv = "﻿title,start_time,exercise_title,weight_kg,reps\r\nA,1 Jan 2024 10:00,Squat,100,5\r\n"
        assertEquals(1, CsvImport.parse(csv, utc).setCount)
    }

    private fun expectError(messagePart: String, block: () -> Unit) {
        try {
            block()
            fail("Expected CsvImportException")
        } catch (e: CsvImportException) {
            assertTrue("message was: ${e.message}", e.message!!.contains(messagePart))
        }
    }
}
