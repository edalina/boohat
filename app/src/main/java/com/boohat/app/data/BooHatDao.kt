package com.boohat.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class BooHatDao {

    // ---------- Exercises ----------

    @Query("SELECT * FROM exercises ORDER BY name COLLATE NOCASE")
    abstract fun observeExercises(): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    abstract fun observeExercise(id: Long): Flow<ExerciseEntity?>

    @Insert
    abstract suspend fun insertExercise(exercise: ExerciseEntity): Long

    @Query("UPDATE exercises SET repMin = :repMin, repMax = :repMax, incrementKg = :incrementKg WHERE id = :id")
    abstract suspend fun updateExerciseProgression(id: Long, repMin: Int, repMax: Int, incrementKg: Double?)

    @Query(
        """
        SELECT e.*, (
            SELECT COUNT(DISTINCT we.workoutId) FROM workout_exercises we
            JOIN workouts w ON w.id = we.workoutId
            WHERE we.exerciseId = e.id AND w.endedAt IS NOT NULL
        ) AS sessionCount
        FROM exercises e
        ORDER BY sessionCount DESC, e.name COLLATE NOCASE
        """
    )
    abstract fun observeExercisesWithCounts(): Flow<List<ExerciseWithCount>>

    // ---------- Routines ----------

    @Transaction
    @Query("SELECT * FROM routines ORDER BY createdAt DESC")
    abstract fun observeRoutines(): Flow<List<RoutineWithExercises>>

    @Transaction
    @Query("SELECT * FROM routines WHERE id = :id")
    abstract suspend fun getRoutine(id: Long): RoutineWithExercises?

    @Insert
    abstract suspend fun insertRoutine(routine: RoutineEntity): Long

    @Query("UPDATE routines SET name = :name WHERE id = :id")
    abstract suspend fun renameRoutine(id: Long, name: String)

    @Query("DELETE FROM routines WHERE id = :id")
    abstract suspend fun deleteRoutine(id: Long)

    @Query("DELETE FROM routine_exercises WHERE routineId = :routineId")
    abstract suspend fun clearRoutineExercises(routineId: Long)

    @Insert
    abstract suspend fun insertRoutineExercises(items: List<RoutineExerciseEntity>)

    /** Creates (id == null) or overwrites a routine. [items] are in display order. */
    @Transaction
    open suspend fun saveRoutine(id: Long?, name: String, items: List<RoutinePlanItem>): Long {
        val routineId = if (id == null) {
            insertRoutine(RoutineEntity(name = name))
        } else {
            renameRoutine(id, name)
            id
        }
        clearRoutineExercises(routineId)
        insertRoutineExercises(
            items.mapIndexed { index, item ->
                RoutineExerciseEntity(
                    routineId = routineId,
                    exerciseId = item.exerciseId,
                    position = index,
                    targetSets = item.sets,
                    warmupSets = item.warmupSets,
                    restSeconds = item.restSeconds,
                    useLbs = item.useLbs,
                )
            }
        )
        return routineId
    }

    // ---------- Workouts ----------

    @Query("SELECT * FROM workouts WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    abstract fun observeActiveWorkout(): Flow<WorkoutEntity?>

    @Query("SELECT id FROM workouts WHERE endedAt IS NULL ORDER BY startedAt DESC LIMIT 1")
    abstract fun observeActiveWorkoutId(): Flow<Long?>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    abstract fun observeWorkout(id: Long): Flow<WorkoutWithExercises?>

    @Insert
    abstract suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Insert
    abstract suspend fun insertWorkoutExercise(item: WorkoutExerciseEntity): Long

    @Insert
    abstract suspend fun insertSet(set: WorkoutSetEntity): Long

    @Query("UPDATE workout_sets SET weight = :weight WHERE id = :id")
    abstract suspend fun updateSetWeight(id: Long, weight: Double?)

    @Query("UPDATE workout_sets SET reps = :reps WHERE id = :id")
    abstract suspend fun updateSetReps(id: Long, reps: Int?)

    @Query("UPDATE workout_sets SET done = :done, weight = :weight, reps = :reps WHERE id = :id")
    abstract suspend fun updateSetDone(id: Long, done: Boolean, weight: Double?, reps: Int?)

    @Query("UPDATE workout_sets SET isWarmup = :isWarmup WHERE id = :id")
    abstract suspend fun updateSetWarmup(id: Long, isWarmup: Boolean)

    @Query("DELETE FROM workout_sets WHERE id = :id")
    abstract suspend fun deleteSet(id: Long)

    @Query("DELETE FROM workout_exercises WHERE id = :id")
    abstract suspend fun deleteWorkoutExercise(id: Long)

    @Query("UPDATE workout_exercises SET restSeconds = :restSeconds WHERE id = :id")
    abstract suspend fun updateWorkoutExerciseRest(id: Long, restSeconds: Int?)

    @Query("UPDATE workout_exercises SET useLbs = :useLbs WHERE id = :id")
    abstract suspend fun updateWorkoutExerciseUnit(id: Long, useLbs: Boolean)

    @Query("DELETE FROM workouts WHERE id = :id")
    abstract suspend fun deleteWorkout(id: Long)

    @Query("UPDATE workouts SET endedAt = :endedAt WHERE id = :id")
    abstract suspend fun markWorkoutEnded(id: Long, endedAt: Long)

    @Query("SELECT COALESCE(MAX(position), -1) FROM workout_exercises WHERE workoutId = :workoutId")
    abstract suspend fun maxExercisePosition(workoutId: Long): Int

    @Query("SELECT COALESCE(MAX(position), -1) FROM workout_sets WHERE workoutExerciseId = :workoutExerciseId")
    abstract suspend fun maxSetPosition(workoutExerciseId: Long): Int

    @Query("SELECT COALESCE(MIN(position), 0) FROM workout_sets WHERE workoutExerciseId = :workoutExerciseId")
    abstract suspend fun minSetPosition(workoutExerciseId: Long): Int

    @Query(
        """
        DELETE FROM workout_sets WHERE done = 0 AND workoutExerciseId IN
            (SELECT id FROM workout_exercises WHERE workoutId = :workoutId)
        """
    )
    abstract suspend fun deleteUndoneSets(workoutId: Long)

    @Query(
        """
        DELETE FROM workout_exercises WHERE workoutId = :workoutId
            AND id NOT IN (SELECT workoutExerciseId FROM workout_sets)
        """
    )
    abstract suspend fun deleteEmptyExercises(workoutId: Long)

    /** Completed sets from the most recent finished workout that included this exercise. */
    @Query(
        """
        SELECT s.* FROM workout_sets s
        JOIN workout_exercises we ON we.id = s.workoutExerciseId
        WHERE s.done = 1 AND we.exerciseId = :exerciseId AND we.workoutId = (
            SELECT w.id FROM workouts w
            JOIN workout_exercises we2 ON we2.workoutId = w.id
            WHERE we2.exerciseId = :exerciseId AND w.endedAt IS NOT NULL
            ORDER BY w.startedAt DESC LIMIT 1
        )
        ORDER BY we.position, s.position
        """
    )
    abstract suspend fun previousSets(exerciseId: Long): List<WorkoutSetEntity>

    /** Working sets from the last few finished workouts with this exercise, newest first (for progression). */
    @Query(
        """
        SELECT w.id AS workoutId, w.startedAt AS startedAt, s.weight AS weight, s.reps AS reps, we.useLbs AS useLbs
        FROM workout_sets s
        JOIN workout_exercises we ON we.id = s.workoutExerciseId
        JOIN workouts w ON w.id = we.workoutId
        WHERE we.exerciseId = :exerciseId AND s.done = 1 AND s.isWarmup = 0 AND w.id IN (
            SELECT w2.id FROM workouts w2
            JOIN workout_exercises we2 ON we2.workoutId = w2.id
            WHERE we2.exerciseId = :exerciseId AND w2.endedAt IS NOT NULL
            GROUP BY w2.id
            ORDER BY w2.startedAt DESC LIMIT :sessions
        )
        ORDER BY w.startedAt DESC, we.position, s.position
        """
    )
    abstract suspend fun recentWorkingSets(exerciseId: Long, sessions: Int): List<ExerciseSetRecord>

    /** [recentWorkingSets] grouped into sessions, newest first. */
    suspend fun recentSessions(exerciseId: Long, sessions: Int = Progression.STALL_SESSIONS): List<List<LoggedSet>> =
        recentWorkingSets(exerciseId, sessions)
            .groupBy { it.workoutId }
            .values
            .map { session -> session.mapNotNull { r -> r.reps?.let { LoggedSet(r.weight, it) } } }

    @Transaction
    open suspend fun startWorkout(name: String, routine: RoutineWithExercises?): Long {
        val workoutId = insertWorkout(
            WorkoutEntity(
                name = name,
                startedAt = System.currentTimeMillis(),
                routineId = routine?.routine?.id,
            )
        )
        routine?.exercises
            ?.sortedBy { it.item.position }
            ?.forEachIndexed { index, entry ->
                val workoutExerciseId = insertWorkoutExercise(
                    WorkoutExerciseEntity(
                        workoutId = workoutId,
                        exerciseId = entry.item.exerciseId,
                        position = index,
                        restSeconds = entry.item.restSeconds,
                        useLbs = entry.item.useLbs,
                    )
                )
                // Warm-ups first, then working sets.
                var position = 0
                repeat(entry.item.warmupSets.coerceAtLeast(0)) {
                    insertSet(
                        WorkoutSetEntity(workoutExerciseId = workoutExerciseId, position = position++, isWarmup = true)
                    )
                }
                repeat(entry.item.targetSets.coerceAtLeast(1)) {
                    insertSet(WorkoutSetEntity(workoutExerciseId = workoutExerciseId, position = position++))
                }
            }
        return workoutId
    }

    @Transaction
    open suspend fun addExercisesToWorkout(workoutId: Long, exerciseIds: List<Long>, useLbs: Boolean) {
        var position = maxExercisePosition(workoutId) + 1
        exerciseIds.forEach { exerciseId ->
            val workoutExerciseId = insertWorkoutExercise(
                WorkoutExerciseEntity(workoutId = workoutId, exerciseId = exerciseId, position = position++, useLbs = useLbs)
            )
            insertSet(WorkoutSetEntity(workoutExerciseId = workoutExerciseId, position = 0))
        }
    }

    @Transaction
    open suspend fun addSet(workoutExerciseId: Long) {
        insertSet(
            WorkoutSetEntity(
                workoutExerciseId = workoutExerciseId,
                position = maxSetPosition(workoutExerciseId) + 1,
            )
        )
    }

    /** Warm-ups go above everything already logged for the exercise. */
    @Transaction
    open suspend fun addWarmupSet(workoutExerciseId: Long) {
        insertSet(
            WorkoutSetEntity(
                workoutExerciseId = workoutExerciseId,
                position = minSetPosition(workoutExerciseId) - 1,
                isWarmup = true,
            )
        )
    }

    // ---------- Replacing an exercise ----------

    @Query("SELECT * FROM workout_exercises WHERE id = :id")
    abstract suspend fun getWorkoutExercise(id: Long): WorkoutExerciseEntity?

    @Query("SELECT * FROM workout_sets WHERE workoutExerciseId = :workoutExerciseId ORDER BY position")
    abstract suspend fun getSets(workoutExerciseId: Long): List<WorkoutSetEntity>

    @Query("UPDATE workout_exercises SET exerciseId = :exerciseId WHERE id = :id")
    abstract suspend fun setWorkoutExerciseExercise(id: Long, exerciseId: Long)

    @Query("UPDATE workout_sets SET weight = NULL, reps = NULL WHERE workoutExerciseId = :workoutExerciseId")
    abstract suspend fun clearSetNumbers(workoutExerciseId: Long)

    @Query("UPDATE workout_exercises SET position = position + 1 WHERE workoutId = :workoutId AND position > :after")
    abstract suspend fun shiftExercisesAfter(workoutId: Long, after: Int)

    @Query("UPDATE workout_sets SET workoutExerciseId = :to, weight = NULL, reps = NULL WHERE workoutExerciseId = :from AND done = 0")
    abstract suspend fun moveUndoneSets(from: Long, to: Long)

    /**
     * Swaps the exercise in a live workout for [newExerciseId]. Sets keep their count (and warm-up
     * tags) but lose their numbers, since a different exercise uses different loads. Sets already
     * ticked stay logged under the old exercise; the rest move to the new one, placed right below it.
     */
    @Transaction
    open suspend fun replaceWorkoutExercise(workoutExerciseId: Long, newExerciseId: Long) {
        val item = getWorkoutExercise(workoutExerciseId) ?: return
        val sets = getSets(workoutExerciseId)
        if (sets.none { it.done }) {
            setWorkoutExerciseExercise(workoutExerciseId, newExerciseId)
            clearSetNumbers(workoutExerciseId)
            return
        }
        shiftExercisesAfter(item.workoutId, item.position)
        val newId = insertWorkoutExercise(item.copy(id = 0, exerciseId = newExerciseId, position = item.position + 1))
        if (sets.any { !it.done }) moveUndoneSets(workoutExerciseId, newId)
        else insertSet(WorkoutSetEntity(workoutExerciseId = newId, position = 0))
    }

    /** Drops unticked sets and empty exercises, then marks the workout finished. */
    @Transaction
    open suspend fun finishWorkout(workoutId: Long) {
        deleteUndoneSets(workoutId)
        deleteEmptyExercises(workoutId)
        markWorkoutEnded(workoutId, System.currentTimeMillis())
    }

    // ---------- CSV import ----------

    @Query("SELECT * FROM exercises")
    abstract suspend fun getExercises(): List<ExerciseEntity>

    // CSV dates only go down to the minute, so a workout counts as already there if one with the
    // same name started in the same minute.
    @Query("SELECT COUNT(*) FROM workouts WHERE startedAt >= :from AND startedAt < :to AND name = :name")
    abstract suspend fun countWorkoutsBetween(from: Long, to: Long, name: String): Int

    suspend fun countWorkoutsAt(startedAt: Long, name: String): Int {
        val minute = startedAt - Math.floorMod(startedAt, 60_000L)
        return countWorkoutsBetween(minute, minute + 60_000L, name)
    }

    // ---------- CSV export ----------

    @Transaction
    @Query("SELECT * FROM workouts WHERE endedAt IS NOT NULL ORDER BY startedAt")
    abstract suspend fun getFinishedWorkouts(): List<WorkoutWithExercises>

    /**
     * Saves imported workouts as finished workouts with every set ticked.
     * A workout with the same name and start time as one already saved is skipped, so importing
     * the same file twice doesn't create duplicates. Unknown exercise names become custom exercises.
     */
    @Transaction
    open suspend fun importWorkouts(plan: ImportPlan): ImportResult {
        val byName = getExercises().associateBy { it.name.lowercase() }.toMutableMap()
        // Exercises never logged with a weight in the file (e.g. push-ups) are created as reps-only.
        val weightedNames = plan.workouts
            .flatMap { w -> w.exercises }
            .filter { ex -> ex.sets.any { it.weightKg != null } }
            .map { it.name.trim().lowercase() }
            .toSet()
        var imported = 0
        var duplicates = 0
        var newExercises = 0
        var sets = 0
        for (workout in plan.workouts) {
            if (countWorkoutsAt(workout.startedAt, workout.name) > 0) {
                duplicates++
                continue
            }
            val workoutId = insertWorkout(
                WorkoutEntity(name = workout.name, startedAt = workout.startedAt, endedAt = workout.endedAt)
            )
            workout.exercises.forEachIndexed { position, exercise ->
                val key = exercise.name.trim().lowercase()
                val exerciseId = byName[key]?.id ?: run {
                    val created = ExerciseEntity(
                        name = exercise.name.trim(),
                        muscleGroup = "Other",
                        isCustom = true,
                        tracksWeight = key in weightedNames,
                    )
                    val id = insertExercise(created)
                    byName[key] = created.copy(id = id)
                    newExercises++
                    id
                }
                val workoutExerciseId = insertWorkoutExercise(
                    WorkoutExerciseEntity(workoutId = workoutId, exerciseId = exerciseId, position = position, useLbs = plan.weightsInLbs)
                )
                exercise.sets.forEachIndexed { setIndex, set ->
                    insertSet(
                        WorkoutSetEntity(
                            workoutExerciseId = workoutExerciseId,
                            position = setIndex,
                            weight = set.weightKg,
                            reps = set.reps,
                            done = true,
                            isWarmup = set.isWarmup,
                        )
                    )
                    sets++
                }
            }
            imported++
        }
        return ImportResult(imported, duplicates, newExercises, sets)
    }

    // ---------- History & progress ----------

    @Query(
        """
        SELECT w.id, w.name, w.startedAt, w.endedAt,
            (SELECT COUNT(*) FROM workout_exercises we WHERE we.workoutId = w.id) AS exerciseCount,
            (SELECT COUNT(*) FROM workout_sets s
                JOIN workout_exercises we ON we.id = s.workoutExerciseId
                WHERE we.workoutId = w.id AND s.done = 1 AND s.isWarmup = 0) AS setCount,
            (SELECT COALESCE(SUM(COALESCE(s.weight, 0) * COALESCE(s.reps, 0)), 0) FROM workout_sets s
                JOIN workout_exercises we ON we.id = s.workoutExerciseId
                WHERE we.workoutId = w.id AND s.done = 1 AND s.isWarmup = 0) AS volume
        FROM workouts w
        WHERE w.endedAt IS NOT NULL
        ORDER BY w.startedAt DESC
        """
    )
    abstract fun observeHistory(): Flow<List<WorkoutSummary>>

    @Query(
        """
        SELECT w.id AS workoutId, w.startedAt AS startedAt, s.weight AS weight, s.reps AS reps, we.useLbs AS useLbs
        FROM workout_sets s
        JOIN workout_exercises we ON we.id = s.workoutExerciseId
        JOIN workouts w ON w.id = we.workoutId
        WHERE we.exerciseId = :exerciseId AND w.endedAt IS NOT NULL AND s.done = 1 AND s.isWarmup = 0
        ORDER BY w.startedAt ASC, we.position, s.position
        """
    )
    abstract fun observeExerciseRecords(exerciseId: Long): Flow<List<ExerciseSetRecord>>

    /** Ticked working sets per exercise in finished workouts started at or after [since] (for the muscle report). */
    @Query(
        """
        SELECT e.*, COUNT(s.id) AS sets
        FROM workout_sets s
        JOIN workout_exercises we ON we.id = s.workoutExerciseId
        JOIN workouts w ON w.id = we.workoutId
        JOIN exercises e ON e.id = we.exerciseId
        WHERE w.endedAt IS NOT NULL AND w.startedAt >= :since AND s.done = 1 AND s.isWarmup = 0
        GROUP BY e.id
        """
    )
    abstract fun observeWorkingSetsSince(since: Long): Flow<List<ExerciseSetCount>>

    @Query("SELECT COUNT(*) FROM workouts WHERE endedAt IS NOT NULL AND startedAt >= :since")
    abstract fun observeWorkoutCountSince(since: Long): Flow<Int>

    @Query("SELECT MIN(startedAt) FROM workouts WHERE endedAt IS NOT NULL")
    abstract suspend fun firstWorkoutAt(): Long?

    @Query("SELECT COUNT(*) FROM workouts WHERE endedAt IS NOT NULL AND startedAt >= :since")
    abstract suspend fun workoutCountSince(since: Long): Int

    /** Working sets of this exercise from finished workouts that started before [before], oldest first. */
    @Query(
        """
        SELECT w.id AS workoutId, w.startedAt AS startedAt, s.weight AS weight, s.reps AS reps, we.useLbs AS useLbs
        FROM workout_sets s
        JOIN workout_exercises we ON we.id = s.workoutExerciseId
        JOIN workouts w ON w.id = we.workoutId
        WHERE we.exerciseId = :exerciseId AND w.endedAt IS NOT NULL AND s.done = 1 AND s.isWarmup = 0
            AND w.startedAt < :before
        ORDER BY w.startedAt ASC, we.position, s.position
        """
    )
    abstract suspend fun workingSetsBefore(exerciseId: Long, before: Long): List<ExerciseSetRecord>

    /** The personal records each exercise in [workout] set, compared with everything logged before it. */
    suspend fun recordsFor(workout: WorkoutWithExercises): List<ExerciseRecords> =
        workout.exercises.sortedBy { it.item.position }.mapNotNull { ex ->
            val current = ex.sets.filter { it.done && !it.isWarmup }.mapNotNull { s -> s.reps?.let { LoggedSet(s.weight, it) } }
            val previous = workingSetsBefore(ex.exercise.id, workout.workout.startedAt)
                .groupBy { it.workoutId }
                .values
                .map { session -> session.mapNotNull { r -> r.reps?.let { LoggedSet(r.weight, it) } } }
            val records = Achievements.records(current, previous, ex.exercise.tracksWeight)
            if (records.isEmpty()) null else ExerciseRecords(ex.exercise.name, ex.item.useLbs, records)
        }
}
