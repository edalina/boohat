package com.boohat.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class NutritionTest {
    private fun entry(cal: Double, servings: Double = 1.0, p: Double? = null, c: Double? = null, f: Double? = null) =
        FoodEntryEntity(day = 100, name = "x", serving = "1", servings = servings, calories = cal, protein = p, carbs = c, fat = f)

    @Test
    fun totalsUseServingsAndCountMissingMacros() {
        val t = NutritionMath.total(listOf(entry(380.0, 1.25, 30.0, 8.0, 25.0), entry(150.0)))
        assertEquals(625.0, t.calories, 0.001)
        assertEquals(37.5, t.protein, 0.001)
        assertEquals(1, t.entriesWithoutMacros)
    }

    @Test
    fun averageSkipsTodayAndUnloggedDays() {
        fun day(d: Long, cal: Double) = DayTotal(d, cal, 100.0, 0.0, 0.0)
        val totals = listOf(day(92, 9000.0), day(93, 2000.0), day(95, 2200.0), day(100, 300.0))
        val avg = NutritionMath.average(totals, today = 100, days = 7)!!
        assertEquals(2100.0, avg.calories, 0.001)
        assertEquals(2, avg.daysLogged)
        assertNull(NutritionMath.average(listOf(day(100, 300.0)), 100, 7))
    }

    @Test
    fun redOverlayGrowsWithTheExcess() {
        assertEquals(0f, NutritionMath.overlay(2130.0, 2130), 0f)
        assertEquals(0.0563f, NutritionMath.overlay(2250.0, 2130), 0.001f)
        assertEquals("tiny excess is still visible", 0.02f, NutritionMath.overlay(2131.0, 2130), 0.0001f)
        assertEquals(1f, NutritionMath.overlay(9000.0, 2130), 0f)
        assertEquals(1f, NutritionMath.filled(2250.0, 2130), 0f)
        assertEquals(0f, NutritionMath.overlay(500.0, 0), 0f)
    }

    @Test
    fun foodCsvRoundTrips() {
        val food = FoodEntity(name = "Adobo, \"special\"", serving = "1 cup", calories = 380.5, protein = 30.0, createdAt = 0)
        val backup = FoodBackup(
            foods = listOf(food),
            meals = listOf(BackupMeal("Lunch", listOf(BackupMealItem(food.name, "1 cup", 1.25)))),
            entries = listOf(
                FoodEntryEntity(day = 20000, name = food.name, serving = "1 cup", servings = 1.25, calories = 380.5,
                    protein = 30.0, carbs = 0.0, mealGroup = 3, mealName = "Lunch", createdAt = 2),
                FoodEntryEntity(day = 20001, name = "Quick add", serving = "", servings = 1.0, calories = 150.0, createdAt = 3),
            ),
            weights = listOf(BodyWeightEntity(20000, 70.25)),
        )
        val back = FoodCsv.parse(FoodCsv.write(backup))
        assertEquals(backup.foods, back.foods.map { it.copy(createdAt = 0) })
        assertEquals(backup.meals, back.meals)
        assertEquals("0 g carbs and unknown fat stay different", backup.entries, back.entries)
        assertEquals(backup.weights, back.weights)
    }

    @Test
    fun workoutFilesAreRefusedAndBadRowsSkipped() {
        try {
            FoodCsv.parse("title,start_time,reps\nA,B,3")
            fail("Expected CsvImportException")
        } catch (e: CsvImportException) {
            assertTrue(e.message!!.contains("Import workouts"))
        }
        val csv = "record,date,name,serving,servings,calories,weight_kg\nentry,not-a-date,Egg,1,1,70,\nentry,2026-01-01,Egg,1,-1,70,\nfood,,Egg,1 large,,NaN,\nweight,2026-01-01,,,,,0"
        assertTrue(FoodCsv.parse(csv).isEmpty)
    }
}
