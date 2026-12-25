package com.boohat.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.boohat.app.data.Activity
import com.boohat.app.data.Aim
import com.boohat.app.data.DailyGoal
import com.boohat.app.data.Pace
import com.boohat.app.data.Sex
import com.boohat.app.ui.Units
import com.boohat.app.ui.theme.AccentColor
import com.boohat.app.ui.theme.ThemeMode

/**
 * App-wide preferences, stored on the phone in SharedPreferences.
 * Values are Compose state, so screens update as soon as a setting changes.
 */
class Settings(context: Context) {

    private val prefs = context.getSharedPreferences("boohat_prefs", Context.MODE_PRIVATE)

    /** Default rest after a set, for exercises that don't have their own rest. */
    var restSeconds by mutableIntStateOf(prefs.getInt(KEY_REST, 90))
        private set

    /** Vibrate when a rest finishes. */
    var vibrateOnRestEnd by mutableStateOf(prefs.getBoolean(KEY_VIBRATE, true))
        private set

    /** Play a chime when a rest finishes (at media volume). */
    var chimeOnRestEnd by mutableStateOf(prefs.getBoolean(KEY_CHIME, true))
        private set

    /** Show progressive overload suggestions (double progression) in workouts. */
    var progressiveOverload by mutableStateOf(prefs.getBoolean(KEY_OVERLOAD, true))
        private set

    /** Keep the screen awake while the workout screen is open. */
    var keepScreenOn by mutableStateOf(prefs.getBoolean(KEY_SCREEN_ON, true))
        private set

    /** Scroll to the next set when you tick a set near the bottom of the screen. */
    var autoScroll by mutableStateOf(prefs.getBoolean(KEY_AUTO_SCROLL, true))
        private set

    /** Unit for exercises added from now on, and for totals. Weights are always stored in kg. */
    var useLbs by mutableStateOf(prefs.getBoolean(KEY_LBS, false))
        private set

    /** Light, dark, or follow the phone. Dark is the original look, so it stays the default. */
    var themeMode by mutableStateOf(
        when (prefs.getString(KEY_THEME, null)) {
            "LIGHT", "WHITE" -> ThemeMode.LIGHT // White was a theme in one test build; it maps to Light
            "SYSTEM" -> ThemeMode.SYSTEM
            else -> ThemeMode.DARK // includes the old Black theme
        },
    )
        private set

    /** The accent colour; orange is the original. */
    var accent by mutableStateOf(
        runCatching { AccentColor.valueOf(prefs.getString(KEY_ACCENT, null) ?: "") }.getOrDefault(AccentColor.ORANGE),
    )
        private set

    /** Show the Food tab (calorie tracker). Off until the user asks for it. */
    var foodTab by mutableStateOf(prefs.getBoolean(KEY_FOOD_TAB, false))
        private set

    /** Daily calorie and macro targets. */
    var goal by mutableStateOf(
        DailyGoal(prefs.getInt(KEY_GOAL_CAL, 0), prefs.getInt(KEY_GOAL_PROTEIN, 0), prefs.getInt(KEY_GOAL_CARBS, 0), prefs.getInt(KEY_GOAL_FAT, 0)),
    )
        private set

    /** What was last entered in the goal planner. */
    var planner by mutableStateOf(
        PlannerDetails(
            sex = enumOrNull<Sex>(KEY_SEX),
            birthYear = prefs.getInt(KEY_BIRTH_YEAR, 0).takeIf { it > 0 },
            heightCm = prefs.getFloat(KEY_HEIGHT, 0f).takeIf { it > 0 }?.toDouble(),
            heightInFeet = prefs.getBoolean(KEY_HEIGHT_FEET, false),
            weightKg = prefs.getFloat(KEY_PLAN_WEIGHT, 0f).takeIf { it > 0 }?.toDouble(),
            targetKg = prefs.getFloat(KEY_PLAN_TARGET, 0f).takeIf { it > 0 }?.toDouble(),
            activity = enumOrNull<Activity>(KEY_ACTIVITY),
            aim = enumOrNull<Aim>(KEY_AIM) ?: Aim.LOSE,
            pace = enumOrNull<Pace>(KEY_PACE) ?: Pace.STANDARD,
        ),
    )
        private set

    private inline fun <reified T : Enum<T>> enumOrNull(key: String): T? =
        prefs.getString(key, null)?.let { saved -> enumValues<T>().firstOrNull { it.name == saved } }

    init {
        Units.lbs = useLbs
    }

    fun updateAccent(color: AccentColor) {
        accent = color
        prefs.edit().putString(KEY_ACCENT, color.name).apply()
    }

    fun updateThemeMode(mode: ThemeMode) {
        themeMode = mode
        prefs.edit().putString(KEY_THEME, mode.name).apply()
    }

    fun updateRestSeconds(seconds: Int) {
        restSeconds = seconds.coerceIn(MIN_REST, MAX_REST)
        prefs.edit().putInt(KEY_REST, restSeconds).apply()
    }

    fun updateVibrateOnRestEnd(on: Boolean) {
        vibrateOnRestEnd = on
        prefs.edit().putBoolean(KEY_VIBRATE, on).apply()
    }

    fun updateChimeOnRestEnd(on: Boolean) {
        chimeOnRestEnd = on
        prefs.edit().putBoolean(KEY_CHIME, on).apply()
    }

    fun updateProgressiveOverload(on: Boolean) {
        progressiveOverload = on
        prefs.edit().putBoolean(KEY_OVERLOAD, on).apply()
    }

    fun updateKeepScreenOn(on: Boolean) {
        keepScreenOn = on
        prefs.edit().putBoolean(KEY_SCREEN_ON, on).apply()
    }

    fun updateAutoScroll(on: Boolean) {
        autoScroll = on
        prefs.edit().putBoolean(KEY_AUTO_SCROLL, on).apply()
    }

    fun updateUseLbs(on: Boolean) {
        useLbs = on
        Units.lbs = on
        prefs.edit().putBoolean(KEY_LBS, on).apply()
    }

    fun updateFoodTab(on: Boolean) {
        foodTab = on
        prefs.edit().putBoolean(KEY_FOOD_TAB, on).apply()
    }

    fun updateGoal(new: DailyGoal) {
        goal = new
        prefs.edit()
            .putInt(KEY_GOAL_CAL, new.calories)
            .putInt(KEY_GOAL_PROTEIN, new.protein)
            .putInt(KEY_GOAL_CARBS, new.carbs)
            .putInt(KEY_GOAL_FAT, new.fat)
            .apply()
    }

    fun updatePlanner(d: PlannerDetails) {
        planner = d
        prefs.edit()
            .putString(KEY_SEX, d.sex?.name)
            .putInt(KEY_BIRTH_YEAR, d.birthYear ?: 0)
            .putFloat(KEY_HEIGHT, d.heightCm?.toFloat() ?: 0f)
            .putBoolean(KEY_HEIGHT_FEET, d.heightInFeet)
            .putFloat(KEY_PLAN_WEIGHT, d.weightKg?.toFloat() ?: 0f)
            .putFloat(KEY_PLAN_TARGET, d.targetKg?.toFloat() ?: 0f)
            .putString(KEY_ACTIVITY, d.activity?.name)
            .putString(KEY_AIM, d.aim.name)
            .putString(KEY_PACE, d.pace.name)
            .apply()
    }

    companion object {
        /** The saved kg/lb choice, readable before Settings is created (used by a database migration). */
        fun savedUseLbs(context: Context): Boolean =
            context.getSharedPreferences("boohat_prefs", Context.MODE_PRIVATE).getBoolean(KEY_LBS, false)

        const val MIN_REST = 15
        const val MAX_REST = 600

        private const val KEY_REST = "rest_seconds" // same key as before, so the saved rest is kept
        private const val KEY_VIBRATE = "vibrate_rest_end"
        private const val KEY_CHIME = "chime_rest_end"
        private const val KEY_OVERLOAD = "progressive_overload"
        private const val KEY_SCREEN_ON = "keep_screen_on"
        private const val KEY_AUTO_SCROLL = "auto_scroll"
        private const val KEY_LBS = "use_lbs"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_ACCENT = "accent_color"
        private const val KEY_FOOD_TAB = "food_tab"
        private const val KEY_GOAL_CAL = "goal_calories"
        private const val KEY_GOAL_PROTEIN = "goal_protein"
        private const val KEY_GOAL_CARBS = "goal_carbs"
        private const val KEY_GOAL_FAT = "goal_fat"
        private const val KEY_SEX = "planner_sex"
        private const val KEY_BIRTH_YEAR = "planner_birth_year"
        private const val KEY_HEIGHT = "planner_height_cm"
        private const val KEY_HEIGHT_FEET = "planner_height_feet"
        private const val KEY_PLAN_WEIGHT = "planner_weight_kg"
        private const val KEY_PLAN_TARGET = "planner_target_kg"
        private const val KEY_ACTIVITY = "planner_activity"
        private const val KEY_AIM = "planner_aim"
        private const val KEY_PACE = "planner_pace"
    }
}

/** The goal planner's form. Null means not filled in yet. */
data class PlannerDetails(
    val sex: Sex? = null,
    val birthYear: Int? = null,
    val heightCm: Double? = null,
    /** Height is shown and typed in feet and inches (stored in cm either way). */
    val heightInFeet: Boolean = false,
    val weightKg: Double? = null,
    val targetKg: Double? = null,
    val activity: Activity? = null,
    val aim: Aim = Aim.LOSE,
    val pace: Pace = Pace.STANDARD,
)
