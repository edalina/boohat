package com.boohat.app.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.util.Locale
import kotlin.math.roundToInt

// Reads workout history exported as CSV by other apps.
// Hevy's export ("one row per set") is the reference format, but columns are matched by name,
// so similar exports (Strong-style "Date / Exercise Name / Weight / Reps") work too.
// Pure Kotlin with no Android code, so it can be unit-tested on the PC.

data class ImportedSet(val weightKg: Double?, val reps: Int, val isWarmup: Boolean)

data class ImportedExercise(val name: String, val sets: List<ImportedSet>)

data class ImportedWorkout(
    val name: String,
    val startedAt: Long,
    val endedAt: Long,
    val exercises: List<ImportedExercise>,
)

data class ImportPlan(
    val workouts: List<ImportedWorkout>,
    /** Rows that couldn't become a set, e.g. cardio/timed rows without reps. */
    val skippedRows: Int,
    /** The file gave weights in lb (e.g. a Hevy export set to lbs), so imported exercises show lb. */
    val weightsInLbs: Boolean = false,
    /** The file has weights but never says kg or lb. They're read as kg until [readAsLbs]. */
    val unitUnknown: Boolean = false,
) {
    /** The same plan with its unlabelled numbers taken as lb instead of kg. */
    fun readAsLbs(): ImportPlan = if (!unitUnknown) this else copy(
        weightsInLbs = true,
        unitUnknown = false,
        workouts = workouts.map { w ->
            w.copy(exercises = w.exercises.map { ex ->
                ex.copy(sets = ex.sets.map { it.copy(weightKg = it.weightKg?.let(CsvImport::lbsToKg)) })
            })
        },
    )

    val setCount: Int get() = workouts.sumOf { w -> w.exercises.sumOf { it.sets.size } }

    /** Distinct exercise names in the file, first spelling wins. */
    val exerciseNames: List<String>
        get() = workouts.flatMap { w -> w.exercises.map { it.name } }.distinctBy { it.lowercase() }
}

data class ImportResult(val imported: Int, val duplicates: Int, val newExercises: Int, val sets: Int)

/** A problem with the file itself, with a message that can be shown to the user as is. */
class CsvImportException(message: String) : Exception(message)

object CsvImport {

    private const val LBS_TO_KG = 0.45359237

    internal fun lbsToKg(lbs: Double): Double = round4(lbs * LBS_TO_KG)

    private fun round4(value: Double): Double = Math.round(value * 10_000) / 10_000.0

    fun parse(text: String, zone: ZoneId = ZoneId.systemDefault()): ImportPlan {
        val rows = readCsv(text)
        if (rows.size < 2) throw CsvImportException("This file is empty or has no rows after the header.")

        val header = rows.first().map(::normalise)
        val columns = header.withIndex().associate { it.value to it.index }
        fun col(vararg names: String): Int? = names.firstNotNullOfOrNull { columns[it] }

        val exerciseCol = col("exercise_title", "exercise_name", "exercise")
            ?: throw CsvImportException("No exercise column found. Expected a column such as \"exercise_title\".")
        val startCol = col("start_time", "date", "workout_date", "started_at", "start")
            ?: throw CsvImportException("No date column found. Expected a column such as \"start_time\".")
        val repsCol = col("reps", "repetitions", "rep")
            ?: throw CsvImportException("No reps column found.")
        val titleCol = col("title", "workout_name", "workout_title")
        val endCol = col("end_time", "ended_at", "end")
        val typeCol = col("set_type", "set_order", "type")
        val kgCol = col("weight_kg", "weight_kgs", "kg")
        val lbsCol = col("weight_lbs", "weight_lb", "lbs")
        val weightCol = col("weight")
        val unitCol = col("weight_unit")

        val workouts = LinkedHashMap<Pair<String, Long>, WorkoutBuilder>()
        var skipped = 0
        var badDate: String? = null
        var kgWeights = 0
        var lbsWeights = 0
        var unlabelledWeights = 0

        for (row in rows.drop(1)) {
            fun cell(index: Int?): String = index?.let { row.getOrNull(it) }?.trim().orEmpty()

            val exerciseName = cell(exerciseCol)
            val startText = cell(startCol)
            if (exerciseName.isEmpty() || startText.isEmpty()) {
                skipped++
                continue
            }
            val start = parseDateTime(startText, zone)
            if (start == null) {
                badDate = badDate ?: startText
                skipped++
                continue
            }
            val reps = number(cell(repsCol))?.roundToInt()
            if (reps == null || reps <= 0) {
                skipped++
                continue
            }
            // Which unit this row's weight is in: null when the file doesn't say.
            val (weightText, inLbs) = when {
                cell(kgCol).isNotEmpty() -> cell(kgCol) to false
                cell(lbsCol).isNotEmpty() -> cell(lbsCol) to true
                else -> cell(weightCol) to when (cell(unitCol).lowercase()) {
                    "kg", "kgs" -> false
                    "lb", "lbs" -> true
                    else -> null
                }
            }
            val weight = number(weightText)
                ?.let { if (inLbs == true) lbsToKg(it) else round4(it) }
                ?.takeIf { it > 0.0 }
            if (weight != null) when (inLbs) {
                true -> lbsWeights++
                false -> kgWeights++
                null -> unlabelledWeights++
            }

            val type = cell(typeCol).lowercase()
            val isWarmup = type == "warmup" || type == "warm_up" || type == "warm-up" || type == "w"

            val title = cell(titleCol).ifEmpty { "Imported workout" }
            val workout = workouts.getOrPut(title to start) {
                val end = parseDateTime(cell(endCol), zone)?.takeIf { it >= start } ?: start
                WorkoutBuilder(title, start, end)
            }
            // Consecutive rows of the same exercise form one block; a later repeat starts a new block.
            val last = workout.exercises.lastOrNull()
            val exercise = if (last != null && last.name.equals(exerciseName, ignoreCase = true)) {
                last
            } else {
                ExerciseBuilder(exerciseName).also { workout.exercises += it }
            }
            exercise.sets += ImportedSet(weight, reps, isWarmup)
        }

        if (workouts.isEmpty() && badDate != null) {
            throw CsvImportException("Couldn't understand dates like \"$badDate\".")
        }

        return ImportPlan(
            workouts = workouts.values
                .map { it.build() }
                .sortedBy { it.startedAt },
            skippedRows = skipped,
            weightsInLbs = lbsWeights > 0 && kgWeights == 0,
            unitUnknown = unlabelledWeights > 0 && kgWeights == 0 && lbsWeights == 0,
        )
    }

    // ---------- CSV reading ----------

    /** Splits CSV text into rows of fields. Handles quotes, "" escapes, line breaks in quotes, BOM and CRLF. */
    internal fun readCsv(text: String): List<List<String>> {
        val src = text.removePrefix("\uFEFF")
        val delimiter = detectDelimiter(src)
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < src.length) {
            val c = src[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < src.length && src[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    delimiter -> {
                        row += field.toString()
                        field.clear()
                    }
                    '\r' -> Unit
                    '\n' -> {
                        row += field.toString()
                        field.clear()
                        rows += row.toList()
                        row.clear()
                    }
                    else -> field.append(c)
                }
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row += field.toString()
            rows += row.toList()
        }
        return rows.filter { r -> r.any { it.isNotBlank() } }
    }

    private fun detectDelimiter(src: String): Char {
        val firstLine = src.lineSequence().firstOrNull().orEmpty()
        return listOf(',', ';', '\t').maxBy { d -> firstLine.count { it == d } }
    }

    private fun normalise(header: String): String =
        header.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    /** "60", "60.5" or "60,5" (semicolon-separated files often use a decimal comma). */
    private fun number(text: String): Double? = text.trim().replace(',', '.').toDoubleOrNull()

    // ---------- Dates ----------

    private val dateTimeFormats: List<DateTimeFormatter> = listOf(
        "d MMM yyyy, H:mm", // Hevy: "4 Jan 2024, 18:05"
        "d MMM yyyy H:mm",
        "MMM d, yyyy, H:mm",
        "MMM d, yyyy, h:mm a",
        "yyyy-MM-dd H:mm:ss", // Strong: "2024-01-04 18:05:00"
        "yyyy-MM-dd H:mm",
        "yyyy-MM-dd'T'H:mm:ss",
        "yyyy-MM-dd'T'H:mm",
        "d/M/yyyy H:mm",
        "d.M.yyyy H:mm",
    ).map { pattern ->
        DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(pattern).toFormatter(Locale.ENGLISH)
    }

    private val dateOnlyFormats: List<DateTimeFormatter> = listOf("yyyy-MM-dd", "d MMM yyyy", "d/M/yyyy").map {
        DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(it).toFormatter(Locale.ENGLISH)
    }

    internal fun parseDateTime(text: String, zone: ZoneId): Long? {
        val t = text.trim()
        if (t.isEmpty()) return null
        runCatching { return OffsetDateTime.parse(t).toInstant().toEpochMilli() }
        runCatching { return Instant.parse(t).toEpochMilli() }
        for (format in dateTimeFormats) {
            runCatching { return LocalDateTime.parse(t, format).atZone(zone).toInstant().toEpochMilli() }
        }
        for (format in dateOnlyFormats) {
            runCatching { return LocalDate.parse(t, format).atStartOfDay(zone).toInstant().toEpochMilli() }
        }
        return null
    }

    // ---------- Builders ----------

    private class ExerciseBuilder(val name: String) {
        val sets = mutableListOf<ImportedSet>()
    }

    private class WorkoutBuilder(val name: String, val startedAt: Long, val endedAt: Long) {
        val exercises = mutableListOf<ExerciseBuilder>()
        fun build() = ImportedWorkout(name, startedAt, endedAt, exercises.map { ImportedExercise(it.name, it.sets.toList()) })
    }
}
