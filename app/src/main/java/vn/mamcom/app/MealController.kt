package vn.mamcom.app

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek
import java.util.Locale

class MealController(context: Context) {
    val catalog = CatalogReader.read(context)
    private val prefs = context.getSharedPreferences("mamcom.android", Context.MODE_PRIVATE)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    var darkTheme by mutableStateOf(prefs.getBoolean("dark", false)); private set
    var onboarded by mutableStateOf(prefs.getBoolean("onboarded", false)); private set
    var setupStep by mutableStateOf(0)
    var budget by mutableStateOf(prefs.getInt("budget", 1_500_000))
    var mealsPerDay by mutableStateOf(prefs.getInt("meals", 3))
    var targetKcal by mutableStateOf(prefs.getInt("kcal", 2000))
    var selectedDay by mutableStateOf(LocalDate.now().dayOfWeek.value - 1)
    var tab by mutableStateOf("planner")
    var selectedCategory by mutableStateOf("thit")
    var sortMode by mutableStateOf("popular")
    var search by mutableStateOf("")
    var liveStatus by mutableStateOf("idle")
    var liveError by mutableStateOf("")
    var liveTotal by mutableStateOf(0)
    var livePage by mutableStateOf(0)
    var activeBhxCategory by mutableStateOf("")
    var sheetRecipe by mutableStateOf<Recipe?>(null)
    var searchRecipes by mutableStateOf("")

    val selected = mutableStateListOf<String>().apply {
        addAll(prefs.getStringSet("selected", null) ?: listOf("uc-ga", "trung-ga", "thit-nac-dam", "ca-rot", "ca-chua", "bong-cai", "chuoi", "tao", "gao", "toi", "duong", "muoi", "bot-ngot", "dau-an", "tieu", "hat-nem", "nuoc-mam", "nuoc-tuong"))
    }
    val avoid = mutableStateListOf<String>().apply { addAll(prefs.getStringSet("avoid", null).orEmpty()) }
    val favorites = mutableStateListOf<String>().apply { addAll(prefs.getStringSet("favorites", null).orEmpty()) }
    val checkedGroceries = mutableStateListOf<String>().apply { addAll(prefs.getStringSet("checked", null).orEmpty()) }
    val pickedBhx = mutableStateListOf<String>().apply { addAll(prefs.getStringSet("bhx-picks", null).orEmpty()) }
    val liveCategories = mutableStateListOf<BhxCategory>()
    val liveProducts = mutableStateListOf<BhxProduct>()
    val plans = mutableStateMapOf<Int, List<PlannedMeal>>()
    val schedule = mutableStateMapOf<Int, MutableSet<String>>().apply {
        for (day in 0..6) put(day, mutableSetOf("sang", "trua", "toi"))
    }
    val eaten = mutableStateListOf<String>()
    var weekStart by mutableStateOf(LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)))
    private var liveRequestToken = 0
    private var liveProductsLoading = false

    init {
        for (day in 0..6) {
            val mask = prefs.getString("schedule-$day", null)
            if (mask != null) schedule[day] = mask.split(',').filter(String::isNotBlank).toMutableSet()
        }
        if (onboarded) makePlan()
    }

    fun money(value: Int): String = NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value) + " ₫"
    fun themeToggle() { darkTheme = !darkTheme; prefs.edit().putBoolean("dark", darkTheme).apply() }
    fun updateBudget(value: Int) { budget = value.coerceAtLeast(0); persistSetup() }
    fun setMealCount(value: Int) { mealsPerDay = value.coerceIn(2, 3); persistSetup() }
    fun setKcal(value: Int) { targetKcal = value.coerceIn(1200, 4200); persistSetup() }
    fun toggleFood(id: String) { if (!selected.remove(id)) selected.add(id); persistSetup() }
    fun toggleAvoid(id: String) { if (!avoid.remove(id)) avoid.add(id); prefs.edit().putStringSet("avoid", avoid.toSet()).apply() }
    fun toggleFavorite(id: String) { if (!favorites.remove(id)) favorites.add(id); prefs.edit().putStringSet("favorites", favorites.toSet()).apply() }
    fun toggleChecked(id: String) { if (!checkedGroceries.remove(id)) checkedGroceries.add(id); prefs.edit().putStringSet("checked", checkedGroceries.toSet()).apply() }
    fun toggleBhxPick(id: String) { if (!pickedBhx.remove(id)) pickedBhx.add(id); prefs.edit().putStringSet("bhx-picks", pickedBhx.toSet()).apply() }
    fun toggleEaten(day: Int, slot: String) { val key = "$day-$slot"; if (!eaten.remove(key)) eaten.add(key) }
    fun hasMeal(day: Int, slot: String) = schedule[day]?.contains(slot) == true && (mealsPerDay == 3 || slot != "sang")
    fun toggleSchedule(day: Int, slot: String) {
        val items = (schedule[day] ?: mutableSetOf()).toMutableSet()
        if (!items.remove(slot)) items.add(slot)
        schedule[day] = items
        prefs.edit().putString("schedule-$day", items.joinToString(",")).apply()
    }
    fun finishSetup() { onboarded = true; prefs.edit().putBoolean("onboarded", true).apply(); persistSetup(); makePlan() }

    private fun persistSetup() {
        prefs.edit().putInt("budget", budget).putInt("meals", mealsPerDay).putInt("kcal", targetKcal)
            .putStringSet("selected", selected.toSet()).apply()
    }

    fun moveWeek(offset: Long) { weekStart = weekStart.plusWeeks(offset); selectedDay = 0; makePlan() }
    fun dateForDay(index: Int) = weekStart.plusDays(index.toLong())

    fun nutrition(recipe: Recipe): List<Double> {
        val foods = catalog.ingredients.associateBy { it.id }
        var kcal = 0.0; var protein = 0.0; var carbs = 0.0; var fat = 0.0; var cost = 0.0
        recipe.ingredients.forEach { (id, grams) -> foods[id]?.let { food ->
            kcal += food.kcal * grams / 100.0; protein += food.protein * grams / 100.0
            carbs += food.carbs * grams / 100.0; fat += food.fat * grams / 100.0
            cost += food.price * grams / 1000.0
        } }
        return listOf(kcal, protein, carbs, fat, cost)
    }

    fun makePlan() {
        val recipes = catalog.recipes
        val foodMap = catalog.ingredients.associateBy { it.id }
        val usage = mutableMapOf<String, Int>()
        val result = mutableMapOf<Int, List<PlannedMeal>>()
        for (day in 0..6) {
            val meals = mutableListOf<PlannedMeal>()
            val slots = if (mealsPerDay == 3) listOf("sang", "trua", "toi") else listOf("trua", "toi")
            val fractions = mapOf("sang" to .28, "trua" to .38, "toi" to .34)
            for (slot in slots.filter { hasMeal(day, it) }) {
                val pool = recipes.filter { recipe -> recipe.slots.contains(slot) && recipe.ingredients.none { (id, _) ->
                    val food = foodMap[id]
                    avoid.any { group -> id in (catalog.avoidGroups[group] ?: emptyList()) || (food?.name?.contains(group, true) == true) }
                } }
                if (pool.isEmpty()) continue
                val fresh = pool.filter { usage.getOrDefault(it.id, 0) < 2 }.ifEmpty { pool }
                val selectedBest = fresh.maxByOrNull { recipe ->
                    val preference = recipe.ingredients.count { it.first in selected } * 1.2
                    val kcal = nutrition(recipe)[0]
                    val target = targetKcal * (fractions[slot] ?: .34)
                    preference - (kotlin.math.abs(kcal - target) / target.coerceAtLeast(1.0)) - usage.getOrDefault(recipe.id, 0) * 1.8
                } ?: pool.first()
                usage[selectedBest.id] = usage.getOrDefault(selectedBest.id, 0) + 1
                val stats = nutrition(selectedBest)
                meals.add(PlannedMeal(slot, selectedBest, stats[0].toInt(), stats[4].toInt()))
            }
            result[day] = meals
        }
        plans.clear(); plans.putAll(result)
    }

    fun grocery(): Map<Food, Double> {
        val amounts = mutableMapOf<String, Double>()
        plans.values.flatten().forEach { meal -> meal.recipe.ingredients.forEach { (id, grams) -> amounts[id] = amounts.getOrDefault(id, 0.0) + grams } }
        return amounts.mapNotNull { (id, grams) -> catalog.ingredients.find { it.id == id }?.let { it to grams } }.toMap()
    }

    fun loadLiveCategories(force: Boolean = false) {
        if (!force && liveStatus != "idle") return
        liveStatus = "loading"
        scope.launch {
            runCatching { BhxRepository.categories() }
                .onSuccess { categories ->
                    liveCategories.clear(); liveCategories.addAll(categories)
                    activeBhxCategory = categories.firstOrNull()?.id.orEmpty()
                    liveProducts.clear(); livePage = 0; liveTotal = 0
                    liveStatus = "ready"
                    if (activeBhxCategory.isNotEmpty()) loadLiveProducts(activeBhxCategory, true)
                }
                .onFailure { liveStatus = "offline"; liveError = it.message ?: "Không kết nối được Bách Hóa Xanh." }
        }
    }

    fun reloadLiveCategories() {
        liveRequestToken++
        liveProductsLoading = false
        liveProducts.clear(); liveCategories.clear(); livePage = 0; liveTotal = 0
        liveStatus = "idle"; liveError = ""
        loadLiveCategories(true)
    }

    fun selectLiveCategory(id: String) {
        liveRequestToken++
        liveProductsLoading = false
        activeBhxCategory = id; liveProducts.clear(); livePage = 0; liveTotal = 0
        loadLiveProducts(id, true)
    }

    fun loadLiveProducts(categoryId: String = activeBhxCategory, reset: Boolean = false) {
        if (categoryId.isBlank() || liveProductsLoading) return
        val nextPage = if (reset) 0 else livePage + 1
        if (!reset && liveProducts.size >= liveTotal) return
        val requestToken = ++liveRequestToken
        liveProductsLoading = true
        liveStatus = "products-loading"
        scope.launch {
            runCatching { BhxRepository.products(categoryId, nextPage) }
                .onSuccess { (total, products) ->
                    if (requestToken != liveRequestToken || categoryId != activeBhxCategory) return@onSuccess
                    if (reset) liveProducts.clear()
                    val existing = liveProducts.map { it.id }.toSet()
                    liveProducts.addAll(products.filter { it.id !in existing })
                    livePage = nextPage; liveTotal = total; liveStatus = "ready"; liveError = ""; liveProductsLoading = false
                }
                .onFailure {
                    if (requestToken == liveRequestToken) {
                        liveStatus = "ready"; liveError = it.message ?: "Chưa tải thêm được sản phẩm."; liveProductsLoading = false
                    }
                }
        }
    }
}
