package com.example.data

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

/**
 * Fetches real landmark, hospital, and food spot photography from the free
 * Wikipedia REST Summary API and Wikimedia Commons Search API.
 */
object WikimediaPhotoService {
    private val summaryCache = ConcurrentHashMap<String, String>()
    private val galleryCache = ConcurrentHashMap<String, List<SpotPhotoItem>>()

    suspend fun fetchThumbnailUrl(query: String): String? = withContext(Dispatchers.IO) {
        val key = query.trim()
        if (key.isBlank()) return@withContext null
        summaryCache[key]?.let { return@withContext it.ifBlank { null } }

        // 1. Try Wikipedia REST Page Summary API first (fast, reliable, crisp thumbnails)
        val slug = Uri.encode(key.replace(" ", "_"))
        val summaryUrl = "https://en.wikipedia.org/api/rest_v1/page/summary/$slug"
        val thumbFromSummary = fetchJson(summaryUrl)?.let { json ->
            json.optJSONObject("thumbnail")?.optString("source")
                ?.takeIf { it.startsWith("http") }
                ?: json.optJSONObject("originalimage")?.optString("source")
                    ?.takeIf { it.startsWith("http") }
        }
        if (thumbFromSummary != null) {
            summaryCache[key] = thumbFromSummary
            return@withContext thumbFromSummary
        }

        // 2. Fallback: Wikimedia Commons Search API
        val commonsFirst = searchCommonsPhotos(key, limit = 1).firstOrNull()?.imageUrl
        summaryCache[key] = commonsFirst.orEmpty()
        commonsFirst
    }

    suspend fun fetchSpotGallery(spotName: String, queries: List<String>): List<SpotPhotoItem> =
        withContext(Dispatchers.IO) {
            val cacheKey = "$spotName|${queries.joinToString(",")}"
            galleryCache[cacheKey]?.let { return@withContext it }

            val results = mutableListOf<SpotPhotoItem>()
            // Pull Wikipedia REST Summary items for each highlight
            for (q in queries.take(4)) {
                val slug = Uri.encode(q.replace(" ", "_"))
                val json = fetchJson("https://en.wikipedia.org/api/rest_v1/page/summary/$slug")
                val img = json?.optJSONObject("thumbnail")?.optString("source")
                    ?.takeIf { it.startsWith("http") }
                if (img != null) {
                    val desc = json.optString("extract", "").take(160)
                    results.add(
                        SpotPhotoItem(
                            title = json.optString("title", q),
                            imageUrl = img,
                            description = desc.ifBlank { "Featured landmark in $spotName." },
                            mapQuery = "$q, $spotName"
                        )
                    )
                }
            }
            // Supplement with Wikimedia Commons Search photos for rich visual gallery
            if (results.size < 4) {
                val commons = searchCommonsPhotos(spotName, limit = 5)
                commons.forEach { item ->
                    if (results.none { it.imageUrl == item.imageUrl }) {
                        results.add(item)
                    }
                }
            }
            val finalList = results.take(6)
            if (finalList.isNotEmpty()) {
                galleryCache[cacheKey] = finalList
            }
            finalList
        }

    private fun searchCommonsPhotos(query: String, limit: Int): List<SpotPhotoItem> {
        val encoded = Uri.encode(query)
        val apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrnamespace=6&gsrlimit=$limit&prop=imageinfo&iiprop=url|extmetadata&iiurlwidth=720&format=json&gsrsearch=$encoded"
        val json = fetchJson(apiUrl) ?: return emptyList()
        val pages = json.optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
        val list = mutableListOf<SpotPhotoItem>()
        val keys = pages.keys()
        while (keys.hasNext()) {
            val page = pages.optJSONObject(keys.next()) ?: continue
            val rawTitle = page.optString("title", "").removePrefix("File:").substringBeforeLast(".")
            val infoArr = page.optJSONArray("imageinfo") ?: continue
            val info = infoArr.optJSONObject(0) ?: continue
            val thumb = info.optString("thumburl", "").ifBlank { info.optString("url", "") }
            if (thumb.startsWith("http") && !thumb.endsWith(".svg", ignoreCase = true) && !thumb.endsWith(".pdf", ignoreCase = true)) {
                val descRaw = info.optJSONObject("extmetadata")
                    ?.optJSONObject("ImageDescription")
                    ?.optString("value", "")
                    .orEmpty()
                    .replace(Regex("<[^>]*>"), "")
                    .trim()
                    .take(140)
                list.add(
                    SpotPhotoItem(
                        title = rawTitle.ifBlank { query },
                        imageUrl = thumb,
                        description = descRaw.ifBlank { "Wikimedia Commons photo of $query" },
                        mapQuery = query
                    )
                )
            }
        }
        return list
    }

    private fun fetchJson(urlStr: String): JSONObject? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("User-Agent", "CivicTriageLSG-Android/2.0 (https://github.com/tyrpwisdomarj/civictriage-v2-0.98)")
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text)
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }
}
