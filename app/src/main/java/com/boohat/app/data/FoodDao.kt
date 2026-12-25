package com.boohat.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class FoodDao {

    // ---------- Foods ----------

    /** Saved foods: the ones logged most since [since] first, then the most recently used or added. */
    @Query(
        """
        SELECT f.* FROM foods f
        ORDER BY (SELECT COUNT(*) FROM food_entries e WHERE e.foodId = f.id AND e.createdAt >= :since) DESC,
            COALESCE((SELECT MAX(e.createdAt) FROM food_entries e WHERE e.foodId = f.id), f.createdAt) DESC,
            f.name COLLATE NOCASE
        """
    )
    abstract fun observeFoods(since: Long): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods ORDER BY name COLLATE NOCASE")
    abstract suspend fun getFoods(): List<FoodEntity>

    @Insert
    abstract suspend fun insertFood(food: FoodEntity): Long

    @Update
    abstract suspend fun updateFood(food: FoodEntity)

    /** Days already logged keep their entries; saved meals lose this item, and a meal left empty goes too. */
    @Transaction
    open suspend fun deleteFood(id: Long) {
        deleteFoodRow(id)
        deleteEmptyMeals()
    }

    @Query("DELETE FROM foods WHERE id = :id")
    protected abstract suspend fun deleteFoodRow(id: Long)

    @Query("DELETE FROM meals WHERE id NOT IN (SELECT mealId FROM meal_items)")
    protected abstract suspend fun deleteEmptyMeals()

    // ---------- Meals ----------

    @Transaction
    @Query("SELECT * FROM meals ORDER BY name COLLATE NOCASE")
    abstract fun observeMeals(): Flow<List<MealWithItems>>

    @Transaction
    @Query("SELECT * FROM meals ORDER BY name COLLATE NOCASE")
    abstract suspend fun getMeals(): List<MealWithItems>

    @Insert
    abstract suspend fun insertMeal(meal: MealEntity): Long

    @Query("UPDATE meals SET name = :name WHERE id = :id")
    abstract suspend fun renameMeal(id: Long, name: String)

    @Query("DELETE FROM meals WHERE id = :id")
    abstract suspend fun deleteMeal(id: Long)

    @Query("DELETE FROM meal_items WHERE mealId = :mealId")
    abstract suspend fun clearMealItems(mealId: Long)

    @Insert
    abstract suspend fun insertMealItems(items: List<MealItemEntity>)

    /** Creates (id == null) or overwrites a meal. [items] are food id to servings, in display order. */
    @Transaction
    open suspend fun saveMeal(id: Long?, name: String, items: List<Pair<Long, Double>>): Long {
        val mealId = id?.also { renameMeal(it, name) } ?: insertMeal(MealEntity(name = name))
        clearMealItems(mealId)
        insertMealItems(
            items.mapIndexed { i, (foodId, servings) ->
                MealItemEntity(mealId = mealId, foodId = foodId, servings = servings, position = i)
            }
        )
        return mealId
    }

    // ---------- Diary ----------

    @Query("SELECT * FROM food_entries WHERE day = :day ORDER BY createdAt, id")
    abstract fun observeEntries(day: Long): Flow<List<FoodEntryEntity>>

    @Query("SELECT * FROM food_entries ORDER BY day, createdAt, id")
    abstract suspend fun getEntries(): List<FoodEntryEntity>

    @Insert
    abstract suspend fun insertEntry(entry: FoodEntryEntity): Long

    @Query("UPDATE food_entries SET servings = :servings WHERE id = :id")
    abstract suspend fun updateEntryServings(id: Long, servings: Double)

    @Query("DELETE FROM food_entries WHERE id = :id")
    abstract suspend fun deleteEntry(id: Long)

    @Query("DELETE FROM food_entries WHERE mealGroup = :group")
    abstract suspend fun deleteMealGroup(group: Long)

    @Query("SELECT COALESCE(MAX(mealGroup), 0) FROM food_entries")
    abstract suspend fun maxMealGroup(): Long

    suspend fun addFood(day: Long, food: FoodEntity, servings: Double) {
        insertEntry(food.toEntry(day, servings))
    }

    @Transaction
    open suspend fun addMeal(day: Long, meal: MealWithItems) {
        val group = maxMealGroup() + 1
        val now = System.currentTimeMillis()
        meal.items.sortedBy { it.item.position }.forEach {
            insertEntry(
                it.food.toEntry(day, it.item.servings)
                    .copy(mealGroup = group, mealName = meal.meal.name, createdAt = now)
            )
        }
    }

    private fun FoodEntity.toEntry(day: Long, servings: Double) = FoodEntryEntity(
        day = day, foodId = id, name = name, serving = serving, servings = servings,
        calories = calories, protein = protein, carbs = carbs, fat = fat,
    )

    /** One row per day with something logged, from [from] to [to] (both included). */
    @Query(
        """
        SELECT day, SUM(calories * servings) AS calories,
            SUM(COALESCE(protein, 0) * servings) AS protein,
            SUM(COALESCE(carbs, 0) * servings) AS carbs,
            SUM(COALESCE(fat, 0) * servings) AS fat
        FROM food_entries WHERE day BETWEEN :from AND :to
        GROUP BY day ORDER BY day
        """
    )
    abstract fun observeDayTotals(from: Long, to: Long): Flow<List<DayTotal>>

    // ---------- Body weight ----------

    @Query("SELECT * FROM body_weights ORDER BY day")
    abstract fun observeWeights(): Flow<List<BodyWeightEntity>>

    @Query("SELECT * FROM body_weights ORDER BY day")
    abstract suspend fun getWeights(): List<BodyWeightEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun saveWeight(weight: BodyWeightEntity)

    @Query("DELETE FROM body_weights WHERE day = :day")
    abstract suspend fun deleteWeight(day: Long)

    // ---------- Backup ----------

    suspend fun backup() = FoodBackup(getFoods(), getMeals().map { it.toBackup() }, getEntries(), getWeights())

    private fun MealWithItems.toBackup() = BackupMeal(
        meal.name,
        items.sortedBy { it.item.position }.map { BackupMealItem(it.food.name, it.food.serving, it.item.servings) },
    )

    /** Adds what's in [backup] and not here yet. Nothing already saved is changed or removed. */
    @Transaction
    open suspend fun restore(backup: FoodBackup): FoodRestoreResult {
        val ids = getFoods().associate { foodKey(it.name, it.serving) to it.id }.toMutableMap()
        var foods = 0
        for (food in backup.foods) {
            val key = foodKey(food.name, food.serving)
            if (key in ids) continue
            ids[key] = insertFood(food.copy(id = 0))
            foods++
        }

        val mealNames = getMeals().map { it.meal.name.lowercase() }.toMutableSet()
        var meals = 0
        for (meal in backup.meals) {
            val items = meal.items.mapNotNull { i -> ids[foodKey(i.foodName, i.serving)]?.let { it to i.servings } }
            if (items.isEmpty() || !mealNames.add(meal.name.lowercase())) continue
            saveMeal(null, meal.name, items)
            meals++
        }

        // The same thing can be eaten twice in a day, so count copies rather than just checking for one.
        val existing = getEntries().groupingBy(::entryKey).eachCount().toMutableMap()
        val groupOffset = maxMealGroup()
        var entries = 0
        for (entry in backup.entries) {
            val key = entryKey(entry)
            val left = existing[key] ?: 0
            if (left > 0) {
                existing[key] = left - 1
                continue
            }
            insertEntry(
                entry.copy(
                    id = 0,
                    foodId = ids[foodKey(entry.name, entry.serving)],
                    mealGroup = entry.mealGroup?.plus(groupOffset),
                )
            )
            entries++
        }

        val days = getWeights().map { it.day }.toSet()
        val weights = backup.weights.filter { it.day !in days }
        weights.forEach { saveWeight(it) }
        return FoodRestoreResult(foods, meals, entries, weights.size)
    }

    private fun foodKey(name: String, serving: String) = name.trim().lowercase() to serving.trim().lowercase()

    private fun entryKey(e: FoodEntryEntity) =
        listOf(e.day, e.name.lowercase(), e.serving.lowercase(), e.servings, e.calories, e.protein, e.carbs, e.fat, e.mealName)
}
