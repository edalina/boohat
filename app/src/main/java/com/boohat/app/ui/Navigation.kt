package com.boohat.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.boohat.app.data.WorkoutEntity
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo

object Routes {
    const val HOME = "home"
    const val HISTORY = "history"
    const val PROGRESS = "progress"
    const val WORKOUT = "workout"
    const val ROUTINE = "routine/{id}"
    const val WORKOUT_DETAIL = "workoutDetail/{id}?finished={finished}"
    const val EXERCISE = "exercise/{id}"
    const val SETTINGS = "settings"
    const val SHARE = "share/{id}"
    const val FOOD = "food"
    const val ADD_FOOD = "addFood/{day}"
    const val GOAL_PLANNER = "goalPlanner"
    const val TRENDS = "trends"

    fun routine(id: Long) = "routine/$id"
    fun workoutDetail(id: Long, finished: Boolean = false) = "workoutDetail/$id?finished=$finished"
    fun share(id: Long) = "share/$id"
    fun exercise(id: Long) = "exercise/$id"
    fun addFood(day: Long) = "addFood/$day"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val allTabs = listOf(
    Tab(Routes.HOME, "Train", Icons.Rounded.FitnessCenter),
    Tab(Routes.FOOD, "Food", Icons.Rounded.Restaurant),
    Tab(Routes.HISTORY, "History", Icons.Rounded.History),
    Tab(Routes.PROGRESS, "Progress", Icons.AutoMirrored.Rounded.ShowChart),
)

@Composable
fun BooHatRoot() {
    val app = rememberApp()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    // The Food tab is optional (Settings).
    val tabs = allTabs.filter { it.route != Routes.FOOD || app.settings.foodTab }
    val showBottomBar = tabs.any { it.route == route }
    val active by remember { app.dao.observeActiveWorkout() }.collectAsStateWithLifecycle(null)

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                Column {
                    active?.let { workout ->
                        ActiveWorkoutBanner(workout) { nav.navigate(Routes.WORKOUT) }
                    }
                    NavigationBar(containerColor = Panel) {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = route == tab.route,
                                onClick = {
                                    nav.navigate(tab.route) {
                                        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(tab.icon, contentDescription = null) },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Ink,
                                    selectedTextColor = Accent,
                                    indicatorColor = Accent,
                                    unselectedIconColor = TextLo,
                                    unselectedTextColor = TextLo,
                                ),
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = Routes.HOME,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
                .then(if (showBottomBar) Modifier else Modifier.navigationBarsPadding())
                .imePadding(),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenWorkout = { nav.navigate(Routes.WORKOUT) },
                    onEditRoutine = { id -> nav.navigate(Routes.routine(id)) },
                    onOpenSettings = { nav.navigate(Routes.SETTINGS) },
                )
            }
            composable(Routes.HISTORY) {
                HistoryScreen(onOpen = { id -> nav.navigate(Routes.workoutDetail(id)) })
            }
            composable(Routes.PROGRESS) {
                ProgressScreen(onOpen = { id -> nav.navigate(Routes.exercise(id)) })
            }
            composable(Routes.WORKOUT) {
                ActiveWorkoutScreen(
                    onClose = { nav.popBackStack() },
                    onFinished = { id ->
                        nav.navigate(Routes.workoutDetail(id, finished = true)) {
                            popUpTo(Routes.WORKOUT) { inclusive = true }
                        }
                    },
                )
            }
            composable(
                Routes.ROUTINE,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { backStackEntry ->
                RoutineEditorScreen(
                    routineId = backStackEntry.arguments?.getLong("id") ?: -1L,
                    onDone = { nav.popBackStack() },
                )
            }
            composable(
                Routes.WORKOUT_DETAIL,
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType },
                    navArgument("finished") { type = NavType.BoolType; defaultValue = false },
                ),
            ) { backStackEntry ->
                WorkoutDetailScreen(
                    workoutId = backStackEntry.arguments?.getLong("id") ?: -1L,
                    onBack = { nav.popBackStack() },
                    onOpenExercise = { id -> nav.navigate(Routes.exercise(id)) },
                    justFinished = backStackEntry.arguments?.getBoolean("finished") ?: false,
                    onShare = { id -> nav.navigate(Routes.share(id)) },
                )
            }
            composable(
                Routes.SHARE,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { backStackEntry ->
                ShareCardScreen(
                    workoutId = backStackEntry.arguments?.getLong("id") ?: -1L,
                    onBack = { nav.popBackStack() },
                )
            }
            composable(Routes.FOOD) {
                FoodScreen(
                    onAdd = { day -> nav.navigate(Routes.addFood(day)) },
                    onOpenGoal = { nav.navigate(Routes.GOAL_PLANNER) },
                    onOpenTrends = { nav.navigate(Routes.TRENDS) },
                )
            }
            composable(
                Routes.ADD_FOOD,
                arguments = listOf(navArgument("day") { type = NavType.LongType }),
            ) { backStackEntry ->
                AddFoodScreen(
                    day = backStackEntry.arguments?.getLong("day") ?: 0L,
                    onDone = { nav.popBackStack(Routes.FOOD, inclusive = false) },
                )
            }
            composable(Routes.GOAL_PLANNER) {
                GoalPlannerScreen(onDone = { nav.popBackStack(Routes.FOOD, inclusive = false) })
            }
            composable(Routes.TRENDS) {
                TrendsScreen(onBack = { nav.popBackStack() })
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = { nav.popBackStack() })
            }
            composable(
                Routes.EXERCISE,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) { backStackEntry ->
                ExerciseDetailScreen(
                    exerciseId = backStackEntry.arguments?.getLong("id") ?: -1L,
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}

@Composable
private fun ActiveWorkoutBanner(workout: WorkoutEntity, onClick: () -> Unit) {
    val now = rememberNow()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Accent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Timer, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${workout.name} · ${formatElapsed(now - workout.startedAt)}",
            color = Ink,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text("RESUME", color = Ink, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black)
    }
}
