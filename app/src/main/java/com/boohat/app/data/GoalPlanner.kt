package com.boohat.app.data

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class Sex(val label: String) { MALE("Male"), FEMALE("Female") }

/** Activity levels and the usual multipliers on resting calories. */
enum class Activity(val label: String, val detail: String, val factor: Double) {
    SEDENTARY("Low", "Little or no exercise", 1.2),
    LIGHT("Light", "1–2 workouts a week", 1.375),
    MODERATE("Moderate", "3–5 workouts a week", 1.55),
    HIGH("High", "6–7 workouts a week", 1.725),
    VERY_HIGH("Very high", "Hard training plus a physical job", 1.9),
}

/** What the user is after. [proteinPerKg] is grams of protein per kg of body weight. */
enum class Aim(val label: String, val percents: List<Int>, val proteinPerKg: Double) {
    LOSE("Lose weight", listOf(-10, -15, -20), 2.0),
    GAIN("Gain weight", listOf(10, 15, 20), 1.6),
    MUSCLE("Gain muscle", listOf(5, 10, 15), 1.8),
}

enum class Pace(val label: String) { GENTLE("Gentle"), STANDARD("Standard"), FASTER("Faster") }

data class BodyDetails(
    val sex: Sex,
    val age: Int,
    val heightCm: Double,
    val weightKg: Double,
    val activity: Activity,
    val aim: Aim,
    val pace: Pace,
    val targetKg: Double? = null,
)

data class GoalPlan(
    val goal: DailyGoal,
    /** Calories that would keep the weight about the same. */
    val maintenance: Int,
    /** How far the goal is from maintenance, in percent (negative = below). */
    val percent: Int,
    /** Estimated change per week in kg, without sign. */
    val kgPerWeek: Double,
    /** Estimated weeks to the target weight, if there is one. */
    val weeksToTarget: Int?,
    /** True when the goal was raised to the lowest amount the planner suggests. */
    val atMinimum: Boolean,
)

sealed interface PlanResult {
    data class Ready(val plan: GoalPlan) : PlanResult
    /** Can't suggest anything; [message] can be shown to the user as is. */
    data class Problem(val message: String) : PlanResult
}

/**
 * Suggests daily calories and macros: resting calories from the Mifflin-St Jeor formula, times
 * activity, then a percentage up or down for the aim and pace. An estimate, for adults only.
 */
object GoalPlanner {
    const val MIN_AGE = 18
    const val MIN_HEALTHY_BMI = 18.5
    private const val KCAL_PER_KG = 7700.0
    private const val FAT_SHARE = 0.25
    private const val MAX_PROTEIN_SHARE = 0.35

    fun minimumCalories(sex: Sex): Int = if (sex == Sex.MALE) 1500 else 1200

    fun restingCalories(sex: Sex, age: Int, heightCm: Double, weightKg: Double): Double =
        10 * weightKg + 6.25 * heightCm - 5 * age + if (sex == Sex.MALE) 5 else -161

    /** The lightest weight still in the healthy range for this height. */
    fun lowestHealthyKg(heightCm: Double): Double = MIN_HEALTHY_BMI * heightCm * heightCm / 10_000

    /** [minimumWeight] formats the lowest target allowed; it has to round up, or that target would be refused. */
    fun plan(d: BodyDetails, minimumWeight: (Double) -> String = { "${ceil(it).toInt()} kg" }): PlanResult {
        if (d.age < MIN_AGE) return PlanResult.Problem("The planner is only for adults, 18 and over.")
        if (d.age > 100) return PlanResult.Problem("Check your birth year.")
        if (d.heightCm !in 120.0..230.0) return PlanResult.Problem("Check your height.")
        if (d.weightKg !in 30.0..300.0) return PlanResult.Problem("Check your weight.")
        val lowest = lowestHealthyKg(d.heightCm)
        if (d.aim == Aim.LOSE) {
            if (d.weightKg <= lowest) {
                return PlanResult.Problem("Your weight is already at or below the healthy range for your height, so the planner won't suggest losing more.")
            }
            if (d.targetKg != null && d.targetKg < lowest) {
                return PlanResult.Problem("That target is below the healthy range for your height. Choose ${minimumWeight(lowest)} or more.")
            }
        }
        if (d.targetKg != null) {
            if (d.aim == Aim.LOSE && d.targetKg >= d.weightKg) return PlanResult.Problem("To lose weight, the target needs to be below your current weight.")
            if (d.aim != Aim.LOSE && d.targetKg <= d.weightKg) return PlanResult.Problem("To gain, the target needs to be above your current weight.")
        }

        val maintenance = restingCalories(d.sex, d.age, d.heightCm, d.weightKg) * d.activity.factor
        val wanted = maintenance * (1 + d.aim.percents[d.pace.ordinal] / 100.0)
        // Never below the minimum, but a low minimum never turns "lose" into eating above maintenance.
        val floor = minOf(minimumCalories(d.sex).toDouble(), maintenance)
        val calories = roundTo10(maxOf(wanted, floor))

        // Very high body weights would give an unrealistic amount of protein, so cap what counts.
        val proteinWeight = minOf(d.weightKg, 30 * d.heightCm * d.heightCm / 10_000)
        val protein = minOf(proteinWeight * d.aim.proteinPerKg, calories * MAX_PROTEIN_SHARE / 4).roundToInt()
        val fat = (calories * FAT_SHARE / 9).roundToInt()
        val carbs = ((calories - protein * 4 - fat * 9) / 4.0).roundToInt().coerceAtLeast(0)

        val perWeek = abs(calories - maintenance) * 7 / KCAL_PER_KG
        val weeks = d.targetKg?.takeIf { perWeek >= 0.05 }?.let { (abs(it - d.weightKg) / perWeek).roundToInt().coerceAtLeast(1) }
        return PlanResult.Ready(
            GoalPlan(
                goal = DailyGoal(calories, protein, carbs, fat),
                maintenance = roundTo10(maintenance),
                percent = ((calories / maintenance - 1) * 100).roundToInt(),
                kgPerWeek = perWeek,
                weeksToTarget = weeks,
                atMinimum = wanted < floor,
            )
        )
    }

    /** The activity level that matches how often someone has trained lately. */
    fun activityFor(workoutsPerWeek: Double): Activity = when {
        workoutsPerWeek < 0.75 -> Activity.SEDENTARY
        workoutsPerWeek < 2.5 -> Activity.LIGHT
        workoutsPerWeek < 5.5 -> Activity.MODERATE
        else -> Activity.HIGH
    }

    /** Average workouts a week over the last four weeks, or since the first workout if that's more recent. */
    fun workoutsPerWeek(countLast28Days: Int, daysSinceFirst: Long): Double =
        countLast28Days / (daysSinceFirst / 7.0).coerceIn(1.0, 4.0)

    private fun roundTo10(v: Double): Int = (v / 10).roundToInt() * 10
}
