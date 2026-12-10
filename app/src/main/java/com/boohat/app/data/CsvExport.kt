package com.boohat.app.data

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Writes finished workouts as CSV, using the same columns as Hevy's workout export.
 * Boohat's own import reads it back, and so can other tools that understand that layout.
 * Weights are always written in kg.
 */
object CsvExport {

    val columns = listOf(
        "title", "start_time", "end_time", "description", "exercise_title", "superset_id",
        "exercise_notes", "set_index", "set_type", "weight_kg", "reps", "distance_km",
        "duration_seconds", "rpe",
    )

    private val dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy, HH:mm", Locale.ENGLISH)

    fun write(workouts: List<WorkoutWithExercises>, zone: ZoneId = ZoneId.systemDefault()): String {
        val out = StringBuilder()
        out.appendRow(columns)
        for (w in workouts.sortedBy { it.workout.startedAt }) {
            val start = format(w.workout.startedAt, zone)
            val end = format(w.workout.endedAt ?: w.workout.startedAt, zone)
            for (ex in w.exercises.sortedBy { it.item.position }) {
                ex.sets.sortedBy { it.position }.forEachIndexed { index, set ->
                    out.appendRow(
                        listOf(
                            w.workout.name, start, end, "", ex.exercise.name, "", "",
                            index.toString(),
                            if (set.isWarmup) "warmup" else "normal",
                            set.weight?.let(::formatKg) ?: "",
                            set.reps?.toString() ?: "",
                            "", "", "",
                        )
                    )
                }
            }
        }
        return out.toString()
    }

    private fun format(ms: Long, zone: ZoneId): String = dateFormat.format(Instant.ofEpochMilli(ms).atZone(zone))

    /** Up to 4 decimals, so weights entered in lb convert back exactly enough. */
    private fun formatKg(kg: Double): String =
        "%.4f".format(Locale.US, kg).trimEnd('0').trimEnd('.')

    private fun StringBuilder.appendRow(values: List<String>) {
        values.joinTo(this, ",") { escape(it) }
        append("\r\n")
    }

    private fun escape(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }
}
