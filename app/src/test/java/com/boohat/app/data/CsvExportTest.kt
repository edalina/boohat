package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class CsvExportTest {

    private val zone = ZoneId.of("Asia/Manila")

    private fun ms(text: String) = LocalDateTime.parse(text).atZone(zone).toInstant().toEpochMilli()

    private fun set(id: Long, exId: Long, pos: Int, weight: Double?, reps: Int?, warmup: Boolean = false) =
        WorkoutSetEntity(id = id, workoutExerciseId = exId, position = pos, weight = weight, reps = reps, done = true, isWarmup = warmup)

    private val bench = ExerciseEntity(id = 1, name = "Bench Press", muscleGroup = "Chest")
    private val curl = ExerciseEntity(id = 2, name = "Curl, \"EZ\" bar", muscleGroup = "Arms", isCustom = true)

    private val workout = WorkoutWithExercises(
        workout = WorkoutEntity(id = 7, name = "Push, heavy", startedAt = ms("2026-12-01T18:05:37"), endedAt = ms("2026-12-01T19:10:02")),
        exercises = listOf(
            // Stored out of order on purpose: export must follow position.
            WorkoutExerciseWithSets(
                item = WorkoutExerciseEntity(id = 11, workoutId = 7, exerciseId = 2, position = 1),
                exercise = curl,
                sets = listOf(set(5, 11, 0, null, 12)),
            ),
            WorkoutExerciseWithSets(
                item = WorkoutExerciseEntity(id = 10, workoutId = 7, exerciseId = 1, position = 0),
                exercise = bench,
                sets = listOf(
                    set(3, 10, 2, 102.0582, 5), // 225 lb entered in lb mode
                    set(1, 10, 0, 40.0, 10, warmup = true),
                    set(2, 10, 1, 100.0, 5),
                ),
            ),
        ),
    )

    @Test
    fun headerMatchesHevyLayout() {
        val firstLine = CsvExport.write(emptyList(), zone).lineSequence().first()
        assertEquals(
            "title,start_time,end_time,description,exercise_title,superset_id,exercise_notes,set_index,set_type,weight_kg,reps,distance_km,duration_seconds,rpe",
            firstLine,
        )
    }

    @Test
    fun writesHevyStyleRows() {
        val lines = CsvExport.write(listOf(workout), zone).trimEnd().lines()
        assertEquals(5, lines.size)
        assertEquals("\"Push, heavy\",\"1 Dec 2026, 18:05\",\"1 Dec 2026, 19:10\",,Bench Press,,,0,warmup,40,10,,,", lines[1])
        assertTrue(lines[3].contains(",2,normal,102.0582,5,"))
        assertTrue(lines[4].contains(",\"Curl, \"\"EZ\"\" bar\",,,0,normal,,12,"))
    }

    @Test
    fun roundTripsThroughImport() {
        val plan = CsvImport.parse(CsvExport.write(listOf(workout), zone), zone)
        assertEquals(1, plan.workouts.size)
        val w = plan.workouts.single()
        assertEquals("Push, heavy", w.name)
        assertEquals(ms("2026-12-01T18:05:00"), w.startedAt) // CSV keeps minutes, not seconds
        assertEquals(listOf("Bench Press", "Curl, \"EZ\" bar"), w.exercises.map { it.name })

        val benchSets = w.exercises[0].sets
        assertEquals(listOf(true, false, false), benchSets.map { it.isWarmup })
        assertEquals(listOf(40.0, 100.0, 102.0582), benchSets.map { it.weightKg })
        assertEquals(listOf(10, 5, 5), benchSets.map { it.reps })

        val curlSet = w.exercises[1].sets.single()
        assertNull(curlSet.weightKg)
        assertEquals(12, curlSet.reps)
        assertEquals(0, plan.skippedRows)
    }
}
