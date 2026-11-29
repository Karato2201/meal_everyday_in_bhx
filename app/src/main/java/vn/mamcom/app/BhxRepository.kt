package vn.mamcom.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Calls the same BHX gateway used by the web demo; the device's active Wi-Fi/mobile route is used. */
object BhxRepository {
    private const val BASE = "https://api.bachhoaxanh.com/gw"
    private val headers = mapOf(
        "platform" to "webnew",
        "xapikey" to "bhx-api-core-2022",
        "Origin" to "https://www.bachhoaxanh.com",
        "Referer" to "https://www.bachhoaxanh.com/",
        "User-Agent" to "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36"
    )

    private suspend fun request(path: String, body: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        val connection = (URL(BASE + path).openConnection() as HttpURLConnection).apply {
            requestMethod = if (body == null) "GET" else "POST"
            connectTimeout = 12_000
            readTimeout = 15_000
            headers.forEach { (key, value) -> setRequestProperty(key, value) }
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val text = stream.bufferedReader().use { it.readText() }
            val json = JSONObject(text)
            if (connection.responseCode !in 200..299 || json.optInt("code", 0) != 0) {
                error(json.optString("message", "BHX chưa trả dữ liệu. Hãy thử tải lại."))
            }
            json
        } finally { connection.disconnect() }
    }

    suspend fun categories(): List<BhxCategory> {
        val json = request("/Menu/GetMenuV2")
        val menus = json.optJSONObject("data")?.optJSONArray("menus") ?: JSONArray()
        var root: JSONObject? = null
        for (i in 0 until menus.length()) if (menus.optJSONObject(i)?.optString("id") == "8686") root = menus.getJSONObject(i)
        val children = root?.optJSONArray("childrens") ?: JSONArray()
        if (children.length() == 0) return fallbackCategories()
        return (0 until children.length()).map { i -> children.getJSONObject(i).let {
            BhxCategory(it.optString("id"), it.optString("name"), it.optString("url"))
        } }
    }

    private fun fallbackCategories() = listOf(
        BhxCategory("8781", "Thịt heo"), BhxCategory("8139", "Thịt bò"),
        BhxCategory("8790", "Thịt gà, vịt"), BhxCategory("8782", "Cá, hải sản"),
        BhxCategory("8783", "Trứng gà, vịt, cút")
    )

    private suspend fun location(): Pair<Int, Int> {
        return runCatching {
            val json = request("/LocationV3/GetFull")
            val provinces = json.optJSONObject("data")?.optJSONArray("provinces") ?: JSONArray()
            var chosenProvince: JSONObject? = null
            for (i in 0 until provinces.length()) {
                val province = provinces.getJSONObject(i)
                if (province.optString("name").contains("Hồ Chí Minh", ignoreCase = true)) { chosenProvince = province; break }
            }
            val wards = chosenProvince?.optJSONArray("wards") ?: JSONArray()
            var chosenWard: JSONObject? = null
            for (i in 0 until wards.length()) {
                val ward = wards.getJSONObject(i)
                if (ward.optString("name").contains("Bến Thành", ignoreCase = true)) { chosenWard = ward; break }
            }
            val ward = chosenWard ?: wards.optJSONObject(0) ?: error("Không tìm thấy khu vực giao hàng")
            val stores = ward.optJSONArray("storeInfos") ?: JSONArray()
            val store = stores.optJSONObject(0)?.optInt("id") ?: 0
            ward.optInt("id", 100694) to store
        }.getOrDefault(100694 to 13743)
    }

    suspend fun products(categoryId: String, page: Int, size: Int = 24): Pair<Int, List<BhxProduct>> {
        val (wardId, storeId) = location()
        val body = JSONObject().apply {
            put("CategoryId", categoryId.toLongOrNull() ?: 8781)
            put("PriorityProductIds", "")
            put("SortStr", "")
            put("PropertyIdList", "")
            put("SelectedBrandId", "")
            put("pageSize", size.coerceIn(1, 40))
            put("pageIndex", page.coerceAtLeast(0))
            put("PropertySelected", JSONArray())
            put("lastProductId", 0)
            put("wardId", wardId)
            put("storeId", storeId)
        }
        val json = request("/Category/AjaxProduct", body)
        val data = json.optJSONObject("data") ?: JSONObject()
        val items = data.optJSONArray("products") ?: JSONArray()
        val products = (0 until items.length()).mapNotNull { i -> items.optJSONObject(i)?.let { p ->
            val prices = p.optJSONArray("productPrices")?.optJSONObject(0) ?: JSONObject()
            val rawUrl = p.optString("url")
            BhxProduct(p.optString("id"), p.optString("fullName", p.optString("name")),
                p.optString("avatar"), if (rawUrl.startsWith("http")) rawUrl else "https://www.bachhoaxanh.com$rawUrl",
                prices.optInt("price"), p.optString("unit"), p.optJSONObject("category")?.optString("name").orEmpty())
        } }
        return data.optInt("total", products.size) to products
    }
}
