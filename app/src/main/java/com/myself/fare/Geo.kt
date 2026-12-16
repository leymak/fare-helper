package com.myself.fare

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class Route(val km: Double, val min: Double)

object Geo {
    var city = "Санкт-Петербург"

    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.setRequestProperty("User-Agent", "MyFareHelper/1.0")
        c.connectTimeout = 5000
        c.readTimeout = 7000
        return c.inputStream.bufferedReader().use { it.readText() }
    }

    private fun cleanAddress(raw: String): String {
        return raw
            .replace(Regex(",\\s*подъезд\\s*\\d+.*", RegexOption.IGNORE_CASE), "")
            .replace(Regex("(\\d+)к(\\d+)", RegexOption.IGNORE_CASE), "$1 к$2")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun geocode(addr: String): Pair<Double, Double>? {
        val cleaned = cleanAddress(addr)
        val hasLocality = Regex(
            "(Санкт-Петербург|СПб|Мурино|Бугры|Кудрово|Парголово|Шушары|Всеволожск|Колпино|Пушкин)",
            RegexOption.IGNORE_CASE
        ).containsMatchIn(cleaned)

        val fullQuery = if (hasLocality || city.isBlank()) cleaned else "$cleaned,$city"
        val q = URLEncoder.encode(fullQuery, "UTF-8")
        val arr = JSONArray(get("https://nominatim.openstreetmap.org/search?format=json&limit=1&q=$q"))
        if (arr.length() == 0) return null
        val o = arr.getJSONObject(0)
        return o.getDouble("lat") to o.getDouble("lon")
    }

    suspend fun route(a: String, b: String): Route? = withContext(Dispatchers.IO) {
        try {
            val p1 = geocode(a) ?: return@withContext null
            val p2 = geocode(b) ?: return@withContext null
            val u = "https://router.project-osrm.org/route/v1/driving/" +
                "${p1.second},${p1.first};${p2.second},${p2.first}?overview=false"
            val r = JSONObject(get(u)).getJSONArray("routes").getJSONObject(0)
            Route(r.getDouble("distance") / 1000.0, r.getDouble("duration") / 60.0)
        } catch (e: Exception) {
            null
        }
    }
}
