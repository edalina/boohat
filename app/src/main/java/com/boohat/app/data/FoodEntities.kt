package com.boohat.app.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

// Days are stored as LocalDate.toEpochDay(), so an entry stays on its day whatever the time zone.
// Macros are null when they weren't filled in, which is different from 0 g.

/** A food the user saved. Numbers are for one [serving]. */
@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** What one serving is, e.g. "1 cup". */
    val serving: String,
    val calories: Double,
    val protein: Double? = null,
    val carbs: Double? = null,
    val fat: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/** A group of foods that can be added in one tap. */
@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "meal_items",
    foreignKeys = [
        ForeignKey(MealEntity::class, parentColumns = ["id"], childColumns = ["mealId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(FoodEntity::class, parentColumns = ["id"], childColumns = ["foodId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("mealId"), Index("foodId")],
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long,
    val foodId: Long,
    val servings: Double,
    val position: Int,
)

/**
 * Something eaten on a day. The name and numbers (per serving) are copied from the food, so editing
 * or deleting a saved food never changes days already logged.
 */
@Entity(
    tableName = "food_entries",
    foreignKeys = [
        ForeignKey(FoodEntity::class, parentColumns = ["id"], childColumns = ["foodId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("day"), Index("foodId")],
)
data class FoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: Long,
    val foodId: Long? = null,
    val name: String,
    /** Empty for a quick add. */
    val serving: String,
    val servings: Double,
    val calories: Double,
    val protein: Double? = null,
    val carbs: Double? = null,
    val fat: Double? = null,
    /** Entries added together as one saved meal share a [mealGroup]. */
    val mealGroup: Long? = null,
    val mealName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

/** One body weight per day, in kg. */
@Entity(tableName = "body_weights")
data class BodyWeightEntity(
    @PrimaryKey val day: Long,
    @ColumnInfo(name = "weightKg") val weightKg: Double,
)

// ---------- Query results ----------

data class MealItemWithFood(
    @Embedded val item: MealItemEntity,
    @Relation(parentColumn = "foodId", entityColumn = "id")
    val food: FoodEntity,
)

data class MealWithItems(
    @Embedded val meal: MealEntity,
    @Relation(entity = MealItemEntity::class, parentColumn = "id", entityColumn = "mealId")
    val items: List<MealItemWithFood>,
)

/** What was eaten on one day, summed. */
data class DayTotal(
    val day: Long,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
)
