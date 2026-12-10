package com.boohat.app.data

/** A kind of personal record. */
enum class RecordKind {
    /** Heaviest weight lifted for at least one rep. */
    HEAVIEST,

    /** Best estimated one-rep max (Epley formula). */
    BEST_1RM,

    /** Most reps in one set (reps-only exercises). */
    MOST_REPS,

    /** Most total weight moved in one session (weight × reps over all working sets). */
    BEST_VOLUME,
}

/** A new record set in a workout. [value] is kg for weights, reps for [RecordKind.MOST_REPS]. */
data class PersonalRecord(val kind: RecordKind, val value: Double)

/** The records one exercise set in a workout. */
data class ExerciseRecords(
    val exerciseName: String,
    val useLbs: Boolean,
    val records: List<PersonalRecord>,
)

object Achievements {

    /** Epley estimate of a one-rep max; a single rep is the weight itself. */
    fun estimatedOneRepMax(weight: Double, reps: Int): Double =
        if (reps <= 1) weight else weight * (1 + reps / 30.0)

    private const val EPSILON = 1e-6

    /**
     * The records [current] (this session's working sets) beats compared with every earlier session in
     * [previous]. An exercise done for the first time sets no records: otherwise every first workout
     * would be nothing but records.
     */
    fun records(current: List<LoggedSet>, previous: List<List<LoggedSet>>, tracksWeight: Boolean): List<PersonalRecord> {
        val now = current.filter { it.reps > 0 }
        val before = previous.map { session -> session.filter { it.reps > 0 } }.filter { it.isNotEmpty() }
        if (now.isEmpty() || before.isEmpty()) return emptyList()
        val earlier = before.flatten()

        val weighted = tracksWeight && now.any { (it.weightKg ?: 0.0) > 0 }
        if (!weighted) {
            val best = now.maxOf { it.reps }
            return if (best > earlier.maxOf { it.reps }) listOf(PersonalRecord(RecordKind.MOST_REPS, best.toDouble())) else emptyList()
        }

        val result = mutableListOf<PersonalRecord>()
        val heaviest = now.maxOf { it.weightKg ?: 0.0 }
        if (heaviest > earlier.maxOf { it.weightKg ?: 0.0 } + EPSILON) result += PersonalRecord(RecordKind.HEAVIEST, heaviest)

        fun oneRm(set: LoggedSet) = estimatedOneRepMax(set.weightKg ?: 0.0, set.reps)
        val bestOneRm = now.maxOf(::oneRm)
        if (bestOneRm > earlier.maxOf(::oneRm) + EPSILON) result += PersonalRecord(RecordKind.BEST_1RM, bestOneRm)

        fun volume(session: List<LoggedSet>) = session.sumOf { (it.weightKg ?: 0.0) * it.reps }
        val sessionVolume = volume(now)
        if (sessionVolume > before.maxOf(::volume) + EPSILON) result += PersonalRecord(RecordKind.BEST_VOLUME, sessionVolume)
        return result
    }
}
