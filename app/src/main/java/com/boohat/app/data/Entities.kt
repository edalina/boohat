package com.boohat.app.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

// ---------- Tables ----------

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val muscleGroup: String,
    val isCustom: Boolean = false,
    /** False for reps-only exercises (e.g. push-ups): no weight box when logging. */
    @ColumnInfo(defaultValue = "1") val tracksWeight: Boolean = true,
    /** Progressive overload rep range (double progression). */
    @ColumnInfo(defaultValue = "8") val repMin: Int = 8,
    @ColumnInfo(defaultValue = "12") val repMax: Int = 12,
    /** Weight added when it's time to go up, in kg. null = 2.5 kg, or 5 lb for exercises logged in lb. */
    val incrementKg: Double? = null,
)

@Entity(tableName = "routines")
data class RoutineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "routine_exercises",
    foreignKeys = [
        ForeignKey(
            entity = RoutineEntity::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("routineId"), Index("exerciseId")],
)
data class RoutineExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val routineId: Long,
    val exerciseId: Long,
    val position: Int,
    val targetSets: Int = 3,
    /** Warm-up sets added above the working sets when the routine starts. */
    @ColumnInfo(defaultValue = "0") val warmupSets: Int = 0,
    /** Rest after each set: null = app default, 0 = no timer, otherwise seconds. */
    val restSeconds: Int? = null,
    /** Weights for this exercise are shown and entered in lb (stored in kg either way). */
    @ColumnInfo(defaultValue = "0") val useLbs: Boolean = false,
)

/** One exercise in a routine as the editor saves it. */
data class RoutinePlanItem(
    val exerciseId: Long,
    val sets: Int,
    val warmupSets: Int,
    val restSeconds: Int? = null,
    val useLbs: Boolean = false,
)

/** A workout session. [endedAt] is null while the workout is in progress. */
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val routineId: Long? = null,
)

@Entity(
    tableName = "workout_exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["exerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workoutId"), Index("exerciseId")],
)
data class WorkoutExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutId: Long,
    val exerciseId: Long,
    val position: Int,
    /** Rest after each set: null = app default, 0 = no timer, otherwise seconds. */
    val restSeconds: Int? = null,
    /** Weights for this exercise are shown and entered in lb (stored in kg either way). */
    @ColumnInfo(defaultValue = "0") val useLbs: Boolean = false,
)

@Entity(
    tableName = "workout_sets",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutExerciseEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutExerciseId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workoutExerciseId")],
)
data class WorkoutSetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val workoutExerciseId: Long,
    val position: Int,
    val weight: Double? = null,
    val reps: Int? = null,
    val done: Boolean = false,
    /** Warm-up sets are logged but left out of volume, set counts and records. */
    @ColumnInfo(defaultValue = "0") val isWarmup: Boolean = false,
)

// ---------- Query results ----------

data class RoutineExerciseWithExercise(
    @Embedded val item: RoutineExerciseEntity,
    @Relation(parentColumn = "exerciseId", entityColumn = "id")
    val exercise: ExerciseEntity,
)

data class RoutineWithExercises(
    @Embedded val routine: RoutineEntity,
    @Relation(
        entity = RoutineExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "routineId",
    )
    val exercises: List<RoutineExerciseWithExercise>,
)

data class WorkoutExerciseWithSets(
    @Embedded val item: WorkoutExerciseEntity,
    @Relation(parentColumn = "exerciseId", entityColumn = "id")
    val exercise: ExerciseEntity,
    @Relation(parentColumn = "id", entityColumn = "workoutExerciseId")
    val sets: List<WorkoutSetEntity>,
)

data class WorkoutWithExercises(
    @Embedded val workout: WorkoutEntity,
    @Relation(
        entity = WorkoutExerciseEntity::class,
        parentColumn = "id",
        entityColumn = "workoutId",
    )
    val exercises: List<WorkoutExerciseWithSets>,
)

data class WorkoutSummary(
    val id: Long,
    val name: String,
    val startedAt: Long,
    val endedAt: Long?,
    val exerciseCount: Int,
    val setCount: Int,
    val volume: Double,
)

data class ExerciseSetRecord(
    val workoutId: Long,
    val startedAt: Long,
    val weight: Double?,
    val reps: Int?,
    val useLbs: Boolean = false,
)

data class ExerciseWithCount(
    @Embedded val exercise: ExerciseEntity,
    val sessionCount: Int,
)

/** How many working sets of an exercise were ticked in finished workouts over some period. */
data class ExerciseSetCount(
    @Embedded val exercise: ExerciseEntity,
    val sets: Int,
)
