package com.boohat.app.data

import com.boohat.app.data.SimilarExercises.Movement

/** The muscles drawn on the body map. Finer than an exercise's muscle group ("Arms" is biceps, triceps, forearms). */
enum class Muscle(val label: String) {
    CHEST("Chest"),
    FRONT_DELTS("Front delts"),
    SIDE_DELTS("Side delts"),
    REAR_DELTS("Rear delts"),
    TRAPS("Traps"),
    UPPER_BACK("Upper back"),
    LATS("Lats"),
    LOWER_BACK("Lower back"),
    BICEPS("Biceps"),
    TRICEPS("Triceps"),
    FOREARMS("Forearms"),
    ABS("Abs"),
    OBLIQUES("Obliques"),
    GLUTES("Glutes"),
    QUADS("Quads"),
    HAMSTRINGS("Hamstrings"),
    CALVES("Calves"),
    ADDUCTORS("Inner thighs"),
}

/**
 * Points per muscle: every working set gives [MAIN] point to each muscle an exercise mainly works and
 * [HELPER] to each muscle that helps (bench press: chest 1, front delts and triceps 0.5). Warm-ups don't count.
 *
 * The muscles come from the movement in the exercise's name (see [SimilarExercises.movementOf]),
 * so custom exercises work too; if the name says nothing, its muscle group is used instead.
 */
object MuscleMap {
    const val MAIN = 1.0
    const val HELPER = 0.5

    data class Targets(val main: List<Muscle>, val helpers: List<Muscle> = emptyList())

    private fun t(vararg main: Muscle, helpers: List<Muscle> = emptyList()) = Targets(main.toList(), helpers)

    private val byMovement: Map<Movement, Targets> = mapOf(
        Movement.CHEST_PRESS to t(Muscle.CHEST, helpers = listOf(Muscle.FRONT_DELTS, Muscle.TRICEPS)),
        Movement.INCLINE_PRESS to t(Muscle.CHEST, helpers = listOf(Muscle.FRONT_DELTS, Muscle.TRICEPS)),
        Movement.CHEST_FLY to t(Muscle.CHEST, helpers = listOf(Muscle.FRONT_DELTS)),
        Movement.DIP to t(Muscle.CHEST, Muscle.TRICEPS, helpers = listOf(Muscle.FRONT_DELTS)),
        Movement.VERTICAL_PULL to t(Muscle.LATS, helpers = listOf(Muscle.BICEPS, Muscle.UPPER_BACK)),
        Movement.ROW to t(Muscle.UPPER_BACK, Muscle.LATS, helpers = listOf(Muscle.BICEPS, Muscle.REAR_DELTS)),
        Movement.REAR_DELT to t(Muscle.REAR_DELTS, helpers = listOf(Muscle.UPPER_BACK, Muscle.TRAPS)),
        Movement.HINGE to t(Muscle.HAMSTRINGS, Muscle.GLUTES, helpers = listOf(Muscle.LOWER_BACK)),
        Movement.HIP_THRUST to t(Muscle.GLUTES, helpers = listOf(Muscle.HAMSTRINGS)),
        Movement.OVERHEAD_PRESS to t(Muscle.FRONT_DELTS, helpers = listOf(Muscle.SIDE_DELTS, Muscle.TRICEPS)),
        Movement.RAISE to t(Muscle.SIDE_DELTS),
        Movement.SHRUG to t(Muscle.TRAPS),
        Movement.CURL to t(Muscle.BICEPS, helpers = listOf(Muscle.FOREARMS)),
        Movement.TRICEP to t(Muscle.TRICEPS),
        Movement.SQUAT to t(Muscle.QUADS, Muscle.GLUTES, helpers = listOf(Muscle.HAMSTRINGS)),
        Movement.LUNGE to t(Muscle.QUADS, Muscle.GLUTES, helpers = listOf(Muscle.HAMSTRINGS)),
        Movement.KNEE_EXTENSION to t(Muscle.QUADS),
        Movement.KNEE_FLEXION to t(Muscle.HAMSTRINGS),
        Movement.CALF to t(Muscle.CALVES),
        Movement.ADDUCTION to t(Muscle.ADDUCTORS),
        Movement.CRUNCH to t(Muscle.ABS, helpers = listOf(Muscle.OBLIQUES)),
        Movement.LEG_RAISE to t(Muscle.ABS),
        Movement.ROTATION to t(Muscle.OBLIQUES, helpers = listOf(Muscle.ABS)),
    )

    /** Names that share a movement but work different muscles. Checked first. */
    private val byName: List<Pair<Regex, Targets>> = listOf(
        "front raise" to t(Muscle.FRONT_DELTS),
        "back extension|hyperextension" to t(Muscle.LOWER_BACK, helpers = listOf(Muscle.GLUTES, Muscle.HAMSTRINGS)),
        "rack pull" to t(Muscle.LOWER_BACK, Muscle.GLUTES, helpers = listOf(Muscle.TRAPS, Muscle.HAMSTRINGS)),
        "abduct" to t(Muscle.GLUTES),
        "pull-?over" to t(Muscle.CHEST, Muscle.LATS, helpers = listOf(Muscle.TRICEPS)),
        "diamond" to t(Muscle.TRICEPS, helpers = listOf(Muscle.CHEST, Muscle.FRONT_DELTS)),
        "(trap|hex)[- ]?bar deadlift" to t(Muscle.QUADS, Muscle.GLUTES, helpers = listOf(Muscle.HAMSTRINGS, Muscle.LOWER_BACK, Muscle.TRAPS)),
        "close-?grip bench|close grip bench" to t(Muscle.TRICEPS, helpers = listOf(Muscle.CHEST, Muscle.FRONT_DELTS)),
        "pike" to t(Muscle.FRONT_DELTS, helpers = listOf(Muscle.TRICEPS)),
        "upright row" to t(Muscle.SIDE_DELTS, Muscle.TRAPS),
        "hammer curl|reverse curl|wrist curl" to t(Muscle.FOREARMS, helpers = listOf(Muscle.BICEPS)),
        "^(?!.*(romanian|stiff|single)).*deadlift" to t(Muscle.HAMSTRINGS, Muscle.GLUTES, helpers = listOf(Muscle.LOWER_BACK, Muscle.TRAPS)),
    ).map { (pattern, targets) -> Regex(pattern, RegexOption.IGNORE_CASE) to targets }

    private val byGroup: Map<String, Targets> = mapOf(
        "Chest" to t(Muscle.CHEST),
        "Back" to t(Muscle.LATS, Muscle.UPPER_BACK),
        "Shoulders" to t(Muscle.FRONT_DELTS, Muscle.SIDE_DELTS),
        "Arms" to t(Muscle.BICEPS, Muscle.TRICEPS),
        "Legs" to t(Muscle.QUADS, Muscle.GLUTES),
        "Core" to t(Muscle.ABS),
    )

    fun targetsOf(exercise: ExerciseEntity): Targets {
        byName.firstOrNull { (regex, _) -> regex.containsMatchIn(exercise.name) }?.let { return it.second }
        SimilarExercises.movementOf(exercise.name)?.let { movement -> byMovement[movement]?.let { return it } }
        return byGroup[exercise.muscleGroup] ?: Targets(emptyList())
    }

    /** Points per muscle for exercises paired with their number of working sets. Muscles with no points are left out. */
    fun points(workingSets: List<Pair<ExerciseEntity, Int>>): Map<Muscle, Double> {
        val out = mutableMapOf<Muscle, Double>()
        for ((exercise, sets) in workingSets) {
            if (sets <= 0) continue
            val targets = targetsOf(exercise)
            targets.main.forEach { out.merge(it, sets * MAIN, Double::plus) }
            targets.helpers.filter { it !in targets.main }.forEach { out.merge(it, sets * HELPER, Double::plus) }
        }
        return out
    }
}
