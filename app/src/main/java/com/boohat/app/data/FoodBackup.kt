package com.boohat.app.data

import java.time.LocalDate
import java.util.Locale

data class BackupMealItem(val foodName: String, val serving: String, val servings: Double)

data class BackupMeal(val name: String, val items: List<BackupMealItem>)

/** Everything in the food diary: saved foods and meals, logged days and body weights. */
data class FoodBackup(
    val foods: List<FoodEntity>,
    val meals: List<BackupMeal>,
    val entries: List<FoodEntryEntity>,
    val weights: List<BodyWeightEntity>,
) {
    val isEmpty: Boolean get() = foods.isEmpty() && meals.isEmpty() && entries.isEmpty() && weights.isEmpty()
}

data class FoodRestoreResult(val foods: Int, val meals: Int, val entries: Int, val weights: Int)

/** Reads and writes the food diary as one CSV file; the "record" column says what each row is. */
object FoodCsv {
    private val columns = listOf(
        "record", "date", "name", "serving", "servings", "calories", "protein_g", "carbs_g", "fat_g",
        "meal", "meal_group", "weight_kg",
    )

    fun write(b: FoodBackup): String {
        val out = StringBuilder()
        fun row(vararg cells: Pair<String, Any?>) {
            val map = cells.toMap()
            out.appendCsvRow(columns.map { c -> map[c]?.let { if (it is Double) number(it) else it.toString() } ?: "" })
        }
        out.appendCsvRow(columns)
        b.foods.forEach {
            row("record" to "food", "name" to it.name, "serving" to it.serving, "calories" to it.calories,
                "protein_g" to it.protein, "carbs_g" to it.carbs, "fat_g" to it.fat)
        }
        b.meals.forEach { meal ->
            meal.items.forEach {
                row("record" to "meal_item", "meal" to meal.name, "name" to it.foodName, "serving" to it.serving, "servings" to it.servings)
            }
        }
        b.entries.forEach {
            row("record" to "entry", "date" to LocalDate.ofEpochDay(it.day), "name" to it.name, "serving" to it.serving,
                "servings" to it.servings, "calories" to it.calories, "protein_g" to it.protein, "carbs_g" to it.carbs,
                "fat_g" to it.fat, "meal" to it.mealName, "meal_group" to it.mealGroup)
        }
        b.weights.forEach { row("record" to "weight", "date" to LocalDate.ofEpochDay(it.day), "weight_kg" to it.weightKg) }
        return out.toString()
    }

    /** Rows that don't make sense are skipped. Throws [CsvImportException] if this isn't a Boohat food file. */
    fun parse(text: String): FoodBackup {
        val rows = CsvImport.readCsv(text)
        val header = rows.firstOrNull()?.map { it.trim().lowercase() }.orEmpty()
        if ("record" !in header || "calories" !in header) {
            throw CsvImportException("This isn't a Boohat food export. For workouts, use Import workouts.")
        }
        val foods = mutableListOf<FoodEntity>()
        val meals = LinkedHashMap<String, MutableList<BackupMealItem>>()
        val entries = mutableListOf<FoodEntryEntity>()
        val weights = LinkedHashMap<Long, BodyWeightEntity>()

        rows.drop(1).forEachIndexed { index, row ->
            fun cell(name: String) = row.getOrNull(header.indexOf(name))?.trim().orEmpty()
            fun amount(name: String) = cell(name).toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
            val day = runCatching { LocalDate.parse(cell("date")).toEpochDay() }.getOrNull()
            val name = cell("name")
            val calories = amount("calories")
            val servings = amount("servings")?.takeIf { it > 0 }
            when (cell("record")) {
                "food" -> if (name.isNotEmpty() && calories != null) {
                    foods += FoodEntity(name = name, serving = cell("serving"), calories = calories,
                        protein = amount("protein_g"), carbs = amount("carbs_g"), fat = amount("fat_g"))
                }
                "meal_item" -> if (name.isNotEmpty() && cell("meal").isNotEmpty() && servings != null) {
                    meals.getOrPut(cell("meal")) { mutableListOf() } += BackupMealItem(name, cell("serving"), servings)
                }
                "entry" -> if (name.isNotEmpty() && day != null && calories != null && servings != null) {
                    entries += FoodEntryEntity(day = day, name = name, serving = cell("serving"), servings = servings,
                        calories = calories, protein = amount("protein_g"), carbs = amount("carbs_g"), fat = amount("fat_g"),
                        mealGroup = cell("meal_group").toLongOrNull(), mealName = cell("meal").ifEmpty { null },
                        createdAt = index.toLong()) // keeps the file's order within a day
                }
                "weight" -> {
                    val kg = amount("weight_kg")
                    if (day != null && kg != null && kg > 0) weights[day] = BodyWeightEntity(day, kg)
                }
            }
        }
        return FoodBackup(foods, meals.map { BackupMeal(it.key, it.value) }, entries, weights.values.toList())
    }

    private fun number(v: Double) = "%.4f".format(Locale.US, v).trimEnd('0').trimEnd('.')
}
