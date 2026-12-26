package com.boohat.app.data

/**
 * Finds exercises similar to one you want to swap out. Exercises only have a name and a muscle group,
 * so the movement is worked out from the name ("Incline Bench Press (Dumbbell)" is a press,
 * "Seated Cable Row" a row). That works for custom exercises too.
 */
object SimilarExercises {

    /** What an exercise does, coarsely. Related movements (e.g. squat and lunge) still count as similar. */
    enum class Movement {
        CHEST_PRESS, INCLINE_PRESS, CHEST_FLY, DIP,
        VERTICAL_PULL, ROW, REAR_DELT, HINGE, HIP_THRUST,
        OVERHEAD_PRESS, RAISE, SHRUG,
        CURL, TRICEP,
        SQUAT, LUNGE, KNEE_EXTENSION, KNEE_FLEXION, CALF, ADDUCTION,
        CRUNCH, LEG_RAISE, ROTATION,
    }

    private val related: Map<Movement, Set<Movement>> = mapOf(
        Movement.CHEST_PRESS to setOf(Movement.INCLINE_PRESS, Movement.DIP),
        Movement.INCLINE_PRESS to setOf(Movement.CHEST_PRESS),
        Movement.CHEST_FLY to setOf(Movement.CHEST_PRESS),
        Movement.DIP to setOf(Movement.CHEST_PRESS, Movement.TRICEP),
        Movement.VERTICAL_PULL to setOf(Movement.ROW),
        Movement.ROW to setOf(Movement.VERTICAL_PULL, Movement.REAR_DELT),
        Movement.REAR_DELT to setOf(Movement.ROW),
        Movement.HINGE to setOf(Movement.HIP_THRUST, Movement.KNEE_FLEXION),
        Movement.HIP_THRUST to setOf(Movement.HINGE),
        Movement.OVERHEAD_PRESS to setOf(Movement.RAISE),
        Movement.RAISE to setOf(Movement.OVERHEAD_PRESS),
        Movement.TRICEP to setOf(Movement.DIP),
        Movement.SQUAT to setOf(Movement.LUNGE, Movement.KNEE_EXTENSION),
        Movement.LUNGE to setOf(Movement.SQUAT),
        Movement.KNEE_EXTENSION to setOf(Movement.SQUAT),
        Movement.KNEE_FLEXION to setOf(Movement.HINGE),
        Movement.CRUNCH to setOf(Movement.LEG_RAISE),
        Movement.LEG_RAISE to setOf(Movement.CRUNCH),
    )

    /** Keyword rules, checked in order: more specific phrases ("leg curl") come before general ones ("curl"). */
    private val rules: List<Pair<Regex, Movement>> = listOf(
        "leg curl|hamstring curl|nordic" to Movement.KNEE_FLEXION,
        "leg extension" to Movement.KNEE_EXTENSION,
        "calf" to Movement.CALF,
        "leg raise|knee raise|rollout|ab wheel|plank|hollow" to Movement.LEG_RAISE,
        "crunch|sit-?up|\\bv-?ups?\\b" to Movement.CRUNCH,
        "twist|woodchop|wood chop|pallof|oblique" to Movement.ROTATION,
        "face pull|rear delt|reverse fly|reverse pec" to Movement.REAR_DELT,
        "lateral raise|front raise|side raise|upright row|y-raise" to Movement.RAISE,
        "shrug" to Movement.SHRUG,
        "hip thrust|glute bridge|glute kickback|abduct" to Movement.HIP_THRUST,
        "adduct|inner thigh" to Movement.ADDUCTION,
        "romanian|rdl|deadlift|good morning|stiff|rack pull|back extension|hyperextension|(kettlebell|kb) swing|pull-?through" to Movement.HINGE,
        "split squat|lunge|step-?up" to Movement.LUNGE,
        "squat|leg press|hack" to Movement.SQUAT,
        "pull-?up|chin-?up|pulldown|pull-?down" to Movement.VERTICAL_PULL,
        "\\brow\\b|rows\\b" to Movement.ROW,
        "overhead press|shoulder press|military|arnold|push press|landmine press|pike" to Movement.OVERHEAD_PRESS,
        "skull|tricep|pushdown|push-down|close-grip|close grip|kickback" to Movement.TRICEP,
        "curl" to Movement.CURL,
        "\\bdips?\\b" to Movement.DIP,
        "fly|flye|crossover|pec deck|pull-?over" to Movement.CHEST_FLY,
        "incline" to Movement.INCLINE_PRESS,
        "bench|chest press|push-?up|floor press" to Movement.CHEST_PRESS,
    ).map { (pattern, movement) -> Regex(pattern, RegexOption.IGNORE_CASE) to movement }

    /** The movement an exercise name describes, or null if the name doesn't say. */
    fun movementOf(name: String): Movement? = rules.firstOrNull { (regex, _) -> regex.containsMatchIn(name) }?.second

    /**
     * How close [candidate] is to [original]: 3 = same movement, 2 = a related movement,
     * 1 = only the same muscle group, 0 = not similar.
     */
    fun score(original: ExerciseEntity, candidate: ExerciseEntity): Int {
        val a = movementOf(original.name)
        val b = movementOf(candidate.name)
        return when {
            a != null && a == b -> 3
            a != null && b != null && b in related[a].orEmpty() -> 2
            original.muscleGroup == candidate.muscleGroup && original.muscleGroup != "Other" -> 1
            else -> 0
        }
    }

    /**
     * The best swaps for [original], best first: closest movement, then the ones you've done most
     * ([timesDone] by exercise id), then by name. Leaves out the exercise itself and anything in [exclude].
     */
    fun suggest(
        original: ExerciseEntity,
        all: List<ExerciseEntity>,
        timesDone: Map<Long, Int> = emptyMap(),
        exclude: Set<Long> = emptySet(),
        limit: Int = 6,
    ): List<ExerciseEntity> =
        all.asSequence()
            .filter { it.id != original.id && it.id !in exclude }
            .map { it to score(original, it) }
            .filter { (_, s) -> s > 0 }
            .sortedWith(
                compareByDescending<Pair<ExerciseEntity, Int>> { it.second }
                    .thenByDescending { timesDone[it.first.id] ?: 0 }
                    .thenBy { it.first.name.lowercase() },
            )
            .take(limit)
            .map { it.first }
            .toList()
}
