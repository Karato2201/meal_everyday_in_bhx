package vn.mamcom.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class FoodCategory(val id: String, val name: String, val icon: String)
data class MeatGroup(val id: String, val name: String, val children: List<String>)
data class Food(
    val id: String, val name: String, val category: String, val price: Double,
    val kcal: Double, val protein: Double, val carbs: Double, val fat: Double,
    val unit: String = "", val unitGrams: Double = 0.0
)
data class Recipe(
    val id: String, val name: String, val slots: List<String>, val minutes: Int,
    val tags: List<String>, val ingredients: List<Pair<String, Double>>, val steps: List<String>
)
data class FoodCatalog(
    val categories: List<FoodCategory>, val groups: List<MeatGroup>,
    val popular: Map<String, List<String>>, val avoidGroups: Map<String, List<String>>,
    val ingredients: List<Food>, val recipes: List<Recipe>
)
data class PlannedMeal(val slot: String, val recipe: Recipe, val kcal: Int, val cost: Int)
data class BhxCategory(val id: String, val name: String, val url: String = "")
data class BhxProduct(
    val id: String, val name: String, val image: String, val url: String,
    val price: Int, val unit: String, val category: String
)

object CatalogReader {
    fun read(context: Context): FoodCatalog {
        val json = context.assets.open("meal-data.json").bufferedReader().use { JSONObject(it.readText()) }
        fun strings(array: JSONArray?): List<String> = if (array == null) emptyList() else
            (0 until array.length()).map { array.optString(it) }

        val categories = json.getJSONArray("CATEGORIES").let { arr ->
            (0 until arr.length()).map { i -> arr.getJSONObject(i).let { FoodCategory(it.getString("id"), it.getString("name"), it.optString("icon")) } }
        }
        val groups = json.getJSONArray("MEAT_GROUPS").let { arr ->
            (0 until arr.length()).map { i -> arr.getJSONObject(i).let { MeatGroup(it.getString("id"), it.getString("name"), strings(it.optJSONArray("children"))) } }
        }
        val popularObject = json.getJSONObject("POPULAR")
        val popular = popularObject.keys().asSequence().associateWith { strings(popularObject.optJSONArray(it)) }
        val avoidObject = json.getJSONObject("AVOID_GROUPS")
        val avoids = avoidObject.keys().asSequence().associateWith { strings(avoidObject.optJSONArray(it)) }
        val ingredients = json.getJSONArray("INGREDIENTS").let { arr ->
            (0 until arr.length()).map { i -> arr.getJSONObject(i).let {
                Food(it.getString("id"), it.getString("name"), it.getString("cat"), it.optDouble("price"),
                    it.optDouble("kcal"), it.optDouble("p"), it.optDouble("c"), it.optDouble("f"),
                    it.optString("unit"), it.optDouble("unitGrams"))
            } }
        }
        val recipes = json.getJSONArray("RECIPES").let { arr ->
            (0 until arr.length()).map { i -> arr.getJSONObject(i).let { r ->
                val parts = r.getJSONArray("ingredients")
                val ingredientsList = (0 until parts.length()).map { n ->
                    val pair = parts.getJSONArray(n)
                    pair.getString(0) to pair.getDouble(1)
                }
                Recipe(r.getString("id"), r.getString("name"), strings(r.optJSONArray("slots")),
                    r.optInt("time"), strings(r.optJSONArray("tags")), ingredientsList, strings(r.optJSONArray("steps")))
            } }
        }
        return FoodCatalog(categories, groups, popular, avoids, ingredients, recipes)
    }
}
