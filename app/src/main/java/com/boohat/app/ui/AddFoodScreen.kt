package com.boohat.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.boohat.app.BooHatApp
import com.boohat.app.data.FoodEntity
import com.boohat.app.data.FoodEntryEntity
import com.boohat.app.data.MealWithItems
import com.boohat.app.data.NutritionMath
import com.boohat.app.ui.theme.Accent
import com.boohat.app.ui.theme.CardShape
import com.boohat.app.ui.theme.Ink
import com.boohat.app.ui.theme.Panel
import com.boohat.app.ui.theme.TextLo
import kotlinx.coroutines.launch

private enum class AddTab(val label: String) { FOODS("Foods"), MEALS("Meals"), QUICK("Quick add") }

/** What the screen shows on top of the list: nothing, or an editor for a food or a meal. */
private sealed interface Editor {
    data object None : Editor
    data class Food(val food: FoodEntity?) : Editor
    data class Meal(val meal: MealWithItems?) : Editor
}

/** Adds a saved food, a saved meal or plain calories to [day]. */
@Composable
fun AddFoodScreen(day: Long, onDone: () -> Unit) {
    val app = rememberApp()
    val scope = rememberCoroutineScope()
    val today = rememberToday()
    val since = remember { System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000 }
    val foods by remember { app.foodDao.observeFoods(since) }.collectAsStateWithLifecycle(emptyList())
    val meals by remember { app.foodDao.observeMeals() }.collectAsStateWithLifecycle(emptyList())

    var tab by rememberSaveable { mutableStateOf(AddTab.FOODS) }
    var query by rememberSaveable { mutableStateOf("") }
    var foodId by rememberSaveable { mutableStateOf<Long?>(null) }
    var mealId by rememberSaveable { mutableStateOf<Long?>(null) }
    // A food just saved goes to the top of the list, so it is in view and ready to add.
    var newFoodId by rememberSaveable { mutableStateOf<Long?>(null) }
    var servings by rememberSaveable { mutableStateOf("1") }
    var quick by remember { mutableStateOf(FoodForm()) }
    var editor by remember { mutableStateOf<Editor>(Editor.None) }

    when (val e = editor) {
        is Editor.Food -> {
            FoodEditor(
                food = e.food,
                onClose = { editor = Editor.None },
                onSave = { food ->
                    editor = Editor.None
                    scope.launch {
                        val id = app.saveFood(food)
                        query = ""
                        foodId = id
                        newFoodId = id
                        servings = "1"
                    }
                },
                onDelete = { food ->
                    editor = Editor.None
                    foodId = null
                    app.writeFood { deleteFood(food.id) }
                },
            )
            return
        }
        is Editor.Meal -> {
            MealEditor(
                meal = e.meal,
                foods = foods,
                onClose = { editor = Editor.None },
                onSave = { name, items ->
                    editor = Editor.None
                    app.writeFood { mealId = saveMeal(e.meal?.meal?.id, name, items) }
                },
                onDelete = { id ->
                    editor = Editor.None
                    mealId = null
                    app.writeFood { deleteMeal(id) }
                },
            )
            return
        }
        Editor.None -> Unit
    }

    val shownFoods = remember(foods, query, newFoodId) {
        foods.filter { it.name.contains(query.trim(), ignoreCase = true) }.sortedByDescending { it.id == newFoodId }
    }
    val shownMeals = remember(meals, query) { meals.filter { it.meal.name.contains(query.trim(), ignoreCase = true) } }
    val food = shownFoods.firstOrNull { it.id == foodId }
    val meal = shownMeals.firstOrNull { it.meal.id == mealId }
    val amount = parseServings(servings)

    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar("Add food · ${formatFoodDay(day, today)}", onBack = onDone) },
        bottomBar = {
            Box(Modifier.background(Ink).padding(16.dp)) {
                when (tab) {
                    AddTab.FOODS -> PrimaryButton(
                        if (food != null && amount != null) addLabel(food.calories * amount, food.protein?.times(amount)) else "CHOOSE A FOOD",
                        enabled = food != null && amount != null,
                        onClick = {
                            if (food != null && amount != null) app.writeFood { addFood(day, food, amount) }
                            onDone()
                        },
                    )
                    AddTab.MEALS -> PrimaryButton(
                        meal?.let { m -> NutritionMath.total(m).let { addLabel(it.calories, it.protein) } } ?: "CHOOSE A MEAL",
                        enabled = meal != null,
                        onClick = {
                            meal?.let { app.writeFood { addMeal(day, it) } }
                            onDone()
                        },
                    )
                    AddTab.QUICK -> {
                        val calories = quick.calories.toDoubleOrNull()?.takeIf { it > 0 }
                        PrimaryButton(
                            calories?.let { addLabel(it, quick.protein.toDoubleOrNull()) } ?: "ENTER CALORIES",
                            enabled = calories != null,
                            onClick = {
                                if (calories != null) {
                                    val entry = FoodEntryEntity(
                                        day = day,
                                        name = quick.name.trim().ifEmpty { "Quick add" },
                                        serving = "",
                                        servings = 1.0,
                                        calories = calories,
                                        protein = quick.protein.toDoubleOrNull(),
                                        carbs = quick.carbs.toDoubleOrNull(),
                                        fat = quick.fat.toDoubleOrNull(),
                                    )
                                    app.writeFood { insertEntry(entry) }
                                }
                                onDone()
                            },
                        )
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { ChoiceRow(AddTab.entries.map { it to it.label }, tab, { tab = it }) }
            if (tab == AddTab.QUICK) {
                item { Text("Just need a number? Only calories are required.", color = TextLo) }
                item { NutritionFields(quick, { quick = it }, nameLabel = "Name (optional)", withServing = false) }
                return@LazyColumn
            }
            val nothingSaved = if (tab == AddTab.FOODS) foods.isEmpty() else meals.isEmpty()
            if (!nothingSaved) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(if (tab == AddTab.FOODS) "Search my foods" else "Search my meals") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        colors = bhTextFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            if (tab == AddTab.FOODS) {
                if (nothingSaved) item { EmptyCard("No saved foods yet", "Type a food once, then add it with a tap from then on.") }
                else item { SectionLabel("Recent and frequent") }
                items(shownFoods, key = { "food-${it.id}" }) { f ->
                    PickCard(selected = f.id == foodId, onClick = {
                        foodId = if (foodId == f.id) null else f.id
                        servings = "1"
                    }) {
                        PickHeader(f.name, foodDetail(f), f.id == foodId, onEdit = { editor = Editor.Food(f) })
                        if (f.id == foodId) {
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Servings", modifier = Modifier.weight(1f))
                                ServingsStepper(servings) { servings = it }
                            }
                        }
                    }
                }
                item { OutlineButton("+ NEW FOOD", onClick = { editor = Editor.Food(null) }) }
            } else {
                if (nothingSaved) item { EmptyCard("No saved meals yet", "Group foods you often eat together, such as your usual breakfast.") }
                items(shownMeals, key = { "meal-${it.meal.id}" }) { m ->
                    val sum = NutritionMath.total(m)
                    PickCard(selected = m.meal.id == mealId, onClick = { mealId = if (mealId == m.meal.id) null else m.meal.id }) {
                        PickHeader(
                            m.meal.name,
                            "${formatCalories(sum.calories)} cal · ${formatGrams(sum.protein)} protein\n" +
                                m.items.sortedBy { it.item.position }.joinToString { it.food.name },
                            m.meal.id == mealId,
                            onEdit = { editor = Editor.Meal(m) },
                        )
                    }
                }
                item {
                    if (foods.isEmpty()) Text("Save a food first, then you can build meals from it.", color = TextLo)
                    else OutlineButton("+ NEW MEAL", onClick = { editor = Editor.Meal(null) })
                }
            }
        }
    }
}

private suspend fun BooHatApp.saveFood(food: FoodEntity): Long {
    var id = food.id
    writeFood { if (food.id == 0L) id = insertFood(food) else updateFood(food) }.join()
    return id
}

private fun addLabel(calories: Double, protein: Double?): String =
    "ADD ${formatCalories(calories)} CAL" + if (protein != null) " · ${formatGrams(protein).uppercase()} PROTEIN" else ""

private fun foodDetail(f: FoodEntity): String =
    "${f.serving} · ${formatCalories(f.calories)} cal" + (f.protein?.let { " · ${formatGrams(it)} protein" } ?: "")

@Composable
private fun PickCard(selected: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        color = Panel,
        shape = CardShape,
        border = if (selected) BorderStroke(1.dp, Accent) else null,
        modifier = Modifier.fillMaxWidth().clip(CardShape).clickable(onClick = onClick),
    ) { Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)) { content() } }
}

@Composable
private fun PickHeader(name: String, detail: String, selected: Boolean, onEdit: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, style = MaterialTheme.typography.titleSmall)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = TextLo)
        }
        IconButton(onClick = onEdit) {
            Icon(Icons.Rounded.Edit, contentDescription = "Edit $name", tint = TextLo, modifier = Modifier.size(18.dp))
        }
        Icon(if (selected) Icons.Rounded.Check else Icons.Rounded.Add, contentDescription = null, tint = Accent)
        Spacer(Modifier.width(8.dp))
    }
}

// ---------- Editors ----------

/** The text boxes for a food or quick add, as typed. */
data class FoodForm(
    val name: String = "",
    val serving: String = "",
    val calories: String = "",
    val protein: String = "",
    val carbs: String = "",
    val fat: String = "",
)

@Composable
private fun NutritionFields(form: FoodForm, onChange: (FoodForm) -> Unit, nameLabel: String, withServing: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = form.name,
            onValueChange = { if (it.length <= 60) onChange(form.copy(name = it)) },
            label = { Text(nameLabel) },
            singleLine = true,
            colors = bhTextFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (withServing) {
                OutlinedTextField(
                    value = form.serving,
                    onValueChange = { if (it.length <= 30) onChange(form.copy(serving = it)) },
                    label = { Text("One serving") },
                    placeholder = { Text("e.g. 1 cup") },
                    singleLine = true,
                    colors = bhTextFieldColors(),
                    modifier = Modifier.weight(1f),
                )
            }
            AmountField("Calories", form.calories, { onChange(form.copy(calories = it)) }, Modifier.weight(1f))
        }
        SectionLabel("Macros (optional)", Modifier.padding(top = 6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AmountField("Protein g", form.protein, { onChange(form.copy(protein = it)) }, Modifier.weight(1f))
            AmountField("Carbs g", form.carbs, { onChange(form.copy(carbs = it)) }, Modifier.weight(1f))
            AmountField("Fat g", form.fat, { onChange(form.copy(fat = it)) }, Modifier.weight(1f), last = true)
        }
    }
}

@Composable
private fun FoodEditor(food: FoodEntity?, onClose: () -> Unit, onSave: (FoodEntity) -> Unit, onDelete: (FoodEntity) -> Unit) {
    var form by remember {
        mutableStateOf(
            if (food == null) FoodForm() else FoodForm(
                food.name, food.serving, formatNumber(food.calories),
                food.protein?.let(::formatNumber).orEmpty(), food.carbs?.let(::formatNumber).orEmpty(), food.fat?.let(::formatNumber).orEmpty(),
            )
        )
    }
    var confirmDelete by remember { mutableStateOf(false) }
    val calories = form.calories.toDoubleOrNull()
    BackHandler(onBack = onClose)
    EditorScaffold(if (food == null) "New food" else "Edit food", onClose, "SAVE FOOD", form.name.isNotBlank() && calories != null, onSave = {
        onSave(
            (food ?: FoodEntity(name = "", serving = "", calories = 0.0)).copy(
                name = form.name.trim(),
                serving = form.serving.trim().ifEmpty { "1 serving" },
                calories = calories ?: 0.0,
                protein = form.protein.toDoubleOrNull(),
                carbs = form.carbs.toDoubleOrNull(),
                fat = form.fat.toDoubleOrNull(),
            )
        )
    }) {
        item { NutritionFields(form, { form = it }, nameLabel = "Name", withServing = true) }
        if (food != null) {
            item { Text("Changes apply from now on. Days you've already logged stay the same.", color = TextLo, style = MaterialTheme.typography.bodySmall) }
            item {
                TextButton(onClick = { confirmDelete = true }) { Text("Delete food", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
    if (confirmDelete && food != null) {
        ConfirmDialog(
            title = "Delete ${food.name}?",
            text = "It's also taken out of your saved meals. Days you've already logged stay the same.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = { onDelete(food) },
            onDismiss = { confirmDelete = false },
        )
    }
}

private data class MealDraft(val uid: Int, val food: FoodEntity, val servings: String)

@Composable
private fun MealEditor(
    meal: MealWithItems?,
    foods: List<FoodEntity>,
    onClose: () -> Unit,
    onSave: (String, List<Pair<Long, Double>>) -> Unit,
    onDelete: (Long) -> Unit,
) {
    var name by remember { mutableStateOf(meal?.meal?.name.orEmpty()) }
    var items by remember {
        mutableStateOf(meal?.items.orEmpty().sortedBy { it.item.position }.mapIndexed { i, it -> MealDraft(i, it.food, formatNumber(it.item.servings)) })
    }
    var confirmDelete by remember { mutableStateOf(false) }
    val valid = items.isNotEmpty() && items.all { parseServings(it.servings) != null }
    val total = items.sumOf { it.food.calories * (parseServings(it.servings) ?: 0.0) }
    BackHandler(onBack = onClose)
    EditorScaffold(
        if (meal == null) "New meal" else "Edit meal", onClose, "SAVE MEAL · ${formatCalories(total)} CAL", name.isNotBlank() && valid,
        onSave = { onSave(name.trim(), items.mapNotNull { d -> parseServings(d.servings)?.let { d.food.id to it } }) },
    ) {
        item {
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 60) name = it },
                label = { Text("Meal name") },
                placeholder = { Text("e.g. Usual breakfast") },
                singleLine = true,
                colors = bhTextFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        items(items, key = { "item-${it.uid}" }) { d ->
            Surface(color = Panel, shape = CardShape, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(start = 16.dp, end = 8.dp, bottom = 12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(d.food.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        IconButton(onClick = { items = items - d }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove ${d.food.name}", tint = TextLo)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(d.food.serving, color = TextLo, modifier = Modifier.weight(1f))
                        ServingsStepper(d.servings) { text -> items = items.map { if (it.uid == d.uid) it.copy(servings = text) else it } }
                    }
                }
            }
        }
        item { SectionLabel("Tap foods to add them", Modifier.padding(top = 6.dp)) }
        items(foods, key = { "pick-${it.id}" }) { f ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .clickable { items = items + MealDraft((items.maxOfOrNull { it.uid } ?: -1) + 1, f, "1") }
                    .padding(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(f.name)
                    Text(foodDetail(f), style = MaterialTheme.typography.bodySmall, color = TextLo)
                }
                Icon(Icons.Rounded.Add, contentDescription = null, tint = Accent)
            }
        }
        if (meal != null) {
            item { TextButton(onClick = { confirmDelete = true }) { Text("Delete meal", color = MaterialTheme.colorScheme.error) } }
        }
    }
    if (confirmDelete && meal != null) {
        ConfirmDialog(
            title = "Delete ${meal.meal.name}?",
            text = "The foods in it and days you've already logged stay.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = { onDelete(meal.meal.id) },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun EditorScaffold(
    title: String,
    onClose: () -> Unit,
    saveLabel: String,
    canSave: Boolean,
    onSave: () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    Scaffold(
        containerColor = Ink,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { BhTopBar(title, onBack = onClose) },
        bottomBar = { Box(Modifier.background(Ink).padding(16.dp)) { PrimaryButton(saveLabel, enabled = canSave, onClick = onSave) } },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}
