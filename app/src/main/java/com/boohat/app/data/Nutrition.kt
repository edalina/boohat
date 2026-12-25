package com.boohat.app.data

/** Calories and macros added up. A macro is only as complete as the entries: see [entriesWithoutMacros]. */
data class Nutrition(
    val calories: Double = 0.0,
    val protein: Double = 0.0,
    val carbs: Double = 0.0,
    val fat: Double = 0.0,
    val entriesWithoutMacros: Int = 0,
)

/** Daily targets. [calories] 0 means no goal is set; a macro of 0 means no target for it. */
data class DailyGoal(val calories: Int = 0, val protein: Int = 0, val carbs: Int = 0, val fat: Int = 0) {
    val isSet: Boolean get() = calories > 0
}

/** Averages over the days that have something logged. */
data class DailyAverage(val calories: Double, val protein: Double, val daysLogged: Int)

object NutritionMath {
    fun total(entries: List<FoodEntryEntity>) = Nutrition(
        calories = entries.sumOf { it.calories * it.servings },
        protein = entries.sumOf { (it.protein ?: 0.0) * it.servings },
        carbs = entries.sumOf { (it.carbs ?: 0.0) * it.servings },
        fat = entries.sumOf { (it.fat ?: 0.0) * it.servings },
        entriesWithoutMacros = entries.count { it.protein == null || it.carbs == null || it.fat == null },
    )

    fun total(meal: MealWithItems) = Nutrition(
        calories = meal.items.sumOf { it.food.calories * it.item.servings },
        protein = meal.items.sumOf { (it.food.protein ?: 0.0) * it.item.servings },
        carbs = meal.items.sumOf { (it.food.carbs ?: 0.0) * it.item.servings },
        fat = meal.items.sumOf { (it.food.fat ?: 0.0) * it.item.servings },
    )

    /**
     * Average of the [days] days before [today]. Today isn't counted, because it's usually only half
     * logged, and neither are days with nothing logged. Null when there's nothing to average.
     */
    fun average(totals: List<DayTotal>, today: Long, days: Int): DailyAverage? {
        val counted = totals.filter { it.day in (today - days)..(today - 1) }
        if (counted.isEmpty()) return null
        return DailyAverage(counted.sumOf { it.calories } / counted.size, counted.sumOf { it.protein } / counted.size, counted.size)
    }

    /** How much of the bar is filled, 0–1. */
    fun filled(eaten: Double, goal: Int): Float = if (goal <= 0) 0f else (eaten / goal).coerceIn(0.0, 1.0).toFloat()

    /** How much of the full bar the red "over" part covers: 10% over the goal covers 10% of the bar. */
    fun overlay(eaten: Double, goal: Int): Float =
        if (goal <= 0 || eaten <= goal) 0f else ((eaten - goal) / goal).coerceIn(0.02, 1.0).toFloat()
}
