package com.boohat.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.boohat.app.Settings

@Database(
    entities = [
        ExerciseEntity::class,
        RoutineEntity::class,
        RoutineExerciseEntity::class,
        WorkoutEntity::class,
        WorkoutExerciseEntity::class,
        WorkoutSetEntity::class,
        FoodEntity::class,
        MealEntity::class,
        MealItemEntity::class,
        FoodEntryEntity::class,
        BodyWeightEntity::class,
    ],
    version = 7,
    exportSchema = true,
)
abstract class BooHatDatabase : RoomDatabase() {
    abstract fun dao(): BooHatDao
    abstract fun foodDao(): FoodDao

    companion object {
        /** v0.2: sets can be flagged as warm-ups. Existing sets become working sets. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workout_sets ADD COLUMN isWarmup INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** v0.3: routines can plan warm-up sets per exercise. Existing routines get none. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routine_exercises ADD COLUMN warmupSets INTEGER NOT NULL DEFAULT 0")
            }
        }

        /** Per-exercise rest times. Everything existing keeps using the app default (null). */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE routine_exercises ADD COLUMN restSeconds INTEGER")
                db.execSQL("ALTER TABLE workout_exercises ADD COLUMN restSeconds INTEGER")
            }
        }

        /**
         * Per-exercise kg/lb and reps-only exercises. Existing routines and workouts keep the unit
         * they were shown in before (the app-wide setting at the time of the update).
         */
        fun migration4to5(existingInLbs: Boolean) = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN tracksWeight INTEGER NOT NULL DEFAULT 1")
                DefaultExercises.repsOnly.forEach { name ->
                    db.execSQL("UPDATE exercises SET tracksWeight = 0 WHERE isCustom = 0 AND name = ?", arrayOf<Any?>(name))
                }
                db.execSQL("ALTER TABLE routine_exercises ADD COLUMN useLbs INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE workout_exercises ADD COLUMN useLbs INTEGER NOT NULL DEFAULT 0")
                if (existingInLbs) {
                    db.execSQL("UPDATE routine_exercises SET useLbs = 1")
                    db.execSQL("UPDATE workout_exercises SET useLbs = 1")
                }
            }
        }

        /** Progressive overload: rep range (default 8–12) and weight increment per exercise. */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exercises ADD COLUMN repMin INTEGER NOT NULL DEFAULT 8")
                db.execSQL("ALTER TABLE exercises ADD COLUMN repMax INTEGER NOT NULL DEFAULT 12")
                db.execSQL("ALTER TABLE exercises ADD COLUMN incrementKg REAL")
            }
        }

        /** Calorie tracker: foods, meals, diary and body weight. Only adds tables; nothing existing changes. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `foods` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `serving` TEXT NOT NULL, `calories` REAL NOT NULL, `protein` REAL, `carbs` REAL, `fat` REAL, `createdAt` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `meals` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `meal_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `mealId` INTEGER NOT NULL, `foodId` INTEGER NOT NULL, `servings` REAL NOT NULL, `position` INTEGER NOT NULL, FOREIGN KEY(`mealId`) REFERENCES `meals`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`foodId`) REFERENCES `foods`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_items_mealId` ON `meal_items` (`mealId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_meal_items_foodId` ON `meal_items` (`foodId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `food_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `day` INTEGER NOT NULL, `foodId` INTEGER, `name` TEXT NOT NULL, `serving` TEXT NOT NULL, `servings` REAL NOT NULL, `calories` REAL NOT NULL, `protein` REAL, `carbs` REAL, `fat` REAL, `mealGroup` INTEGER, `mealName` TEXT, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`foodId`) REFERENCES `foods`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL )")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_entries_day` ON `food_entries` (`day`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_food_entries_foodId` ON `food_entries` (`foodId`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `body_weights` (`day` INTEGER NOT NULL, `weightKg` REAL NOT NULL, PRIMARY KEY(`day`))")
            }
        }

        /** Inserts each built-in exercise unless one with the same name (any case) already exists. */
        fun addMissingDefaults(db: SupportSQLiteDatabase) {
            db.beginTransaction()
            try {
                DefaultExercises.all.forEach { (name, group) ->
                    db.execSQL(
                        "INSERT INTO exercises (name, muscleGroup, isCustom, tracksWeight) " +
                            "SELECT ?, ?, 0, ? WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = ? COLLATE NOCASE)",
                        arrayOf<Any?>(name, group, if (name in DefaultExercises.repsOnly) 0 else 1, name),
                    )
                }
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
            }
        }

        fun build(context: Context): BooHatDatabase =
            Room.databaseBuilder(context, BooHatDatabase::class.java, "boohat.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, migration4to5(Settings.savedUseLbs(context)), MIGRATION_5_6, MIGRATION_6_7)
                .addCallback(object : RoomDatabase.Callback() {
                    // Runs on every start, after any migration: adds built-in exercises this install doesn't
                    // have yet (new ones from an update), skipping names already there, custom ones included.
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        addMissingDefaults(db)
                    }
                })
                .build()
    }
}
