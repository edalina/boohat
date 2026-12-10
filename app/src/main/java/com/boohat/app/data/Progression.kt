package com.boohat.app.data

import kotlin.math.floor

/** One logged working set, as the progression rules see it. Weight is in kg; null = bodyweight. */
data class LoggedSet(val weightKg: Double?, val reps: Int)

/** What to aim for on one working set today. */
data class SetTarget(val weightKg: Double?, val reps: Int)

enum class ProgressionStep {
    /** Same weight, one more rep per set (up to the top of the range). */
    ADD_REPS,

    /** Every set hit the top of the range last time: more weight, back to the bottom of the range. */
    ADD_WEIGHT,

    /** Stuck at the same weight for [Progression.STALL_SESSIONS] sessions: drop about 10% and build back up. */
    DELOAD,
}

data class Suggestion(
    val step: ProgressionStep,
    /** Targets for working sets 1, 2, 3… in the order they were done last time. */
    val targets: List<SetTarget>,
) {
    /** Target for the [index]-th working set (0-based). Extra sets beyond last time copy the last target. */
    fun forSet(index: Int): SetTarget = targets.getOrElse(index) { targets.last() }
}

/**
 * Double progression: each exercise has a rep range (e.g. 8–12).
 * - Add reps at the same weight until every working set at that weight reaches the top of the range,
 *   then add weight and go back to the bottom of the range.
 * - A missed target is simply repeated (the next target is again last time's reps + 1).
 * - If the top weight hasn't changed for [STALL_SESSIONS] sessions and total reps at it haven't
 *   gone up over that span, suggest a deload to about 90%, rounded down to the increment.
 * - Reps-only exercises (and sets logged without weight) just add a rep.
 */
object Progression {

    const val STALL_SESSIONS = 3
    const val DELOAD_FACTOR = 0.9

    /**
     * @param sessions working sets from previous workouts, most recent first.
     * @param incrementKg weight added when it's time to go up.
     * @return null when there's no history to build on yet.
     */
    fun suggest(
        sessions: List<List<LoggedSet>>,
        tracksWeight: Boolean,
        repMin: Int,
        repMax: Int,
        incrementKg: Double,
    ): Suggestion? {
        val history = sessions.map { s -> s.filter { it.reps > 0 } }.filter { it.isNotEmpty() }
        val last = history.firstOrNull() ?: return null
        val low = repMin.coerceAtLeast(1)
        val high = repMax.coerceAtLeast(low)

        val top = if (tracksWeight) last.mapNotNull { it.weightKg }.filter { it > 0 }.maxOrNull() else null
        if (top == null) {
            // Reps only: beat last time by one rep per set.
            return Suggestion(ProgressionStep.ADD_REPS, last.map { SetTarget(null, it.reps + 1) })
        }

        fun nextReps(reps: Int) = (reps + 1).coerceIn(low, high)

        if (isStalled(history, top)) {
            val lighter = floorToStep(top * DELOAD_FACTOR, incrementKg).takeIf { it > 0 } ?: top
            return Suggestion(
                ProgressionStep.DELOAD,
                last.map { set ->
                    val w = set.weightKg
                    if (w != null && sameWeight(w, top)) SetTarget(lighter, set.reps.coerceIn(low, high))
                    else SetTarget(w, set.reps.coerceIn(low, high))
                },
            )
        }

        val atTop = last.filter { it.weightKg != null && sameWeight(it.weightKg, top) }
        if (atTop.all { it.reps >= high }) {
            val heavier = top + incrementKg
            return Suggestion(
                ProgressionStep.ADD_WEIGHT,
                last.map { set ->
                    val w = set.weightKg
                    if (w != null && sameWeight(w, top)) SetTarget(heavier, low) else SetTarget(w, nextReps(set.reps))
                },
            )
        }

        return Suggestion(ProgressionStep.ADD_REPS, last.map { SetTarget(it.weightKg, nextReps(it.reps)) })
    }

    /** Same top weight for the last [STALL_SESSIONS] sessions, with no more total reps at it than at the start. */
    private fun isStalled(history: List<List<LoggedSet>>, top: Double): Boolean {
        if (history.size < STALL_SESSIONS) return false
        val window = history.take(STALL_SESSIONS)
        val sameTop = window.all { session ->
            session.mapNotNull { it.weightKg }.maxOrNull()?.let { sameWeight(it, top) } == true
        }
        if (!sameTop) return false
        fun repsAtTop(session: List<LoggedSet>) =
            session.filter { it.weightKg != null && sameWeight(it.weightKg, top) }.sumOf { it.reps }
        return repsAtTop(window.first()) <= repsAtTop(window.last())
    }

    private fun sameWeight(a: Double, b: Double) = kotlin.math.abs(a - b) < 0.01

    /** Rounds down to a whole number of increments, e.g. 81 kg with 2.5 kg steps → 80 kg. */
    fun floorToStep(value: Double, step: Double): Double =
        if (step <= 0) value else floor(value / step + 1e-6) * step
}
