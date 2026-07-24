package com.example.data.network

import com.example.data.model.ChannelEntity
import com.example.data.model.EpgProgramEntity
import com.example.data.model.PortalEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class StalkerClient {

    private val cookieStore = mutableMapOf<String, List<Cookie>>()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .cookieJar(object : CookieJar {
            override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
                cookieStore[url.host] = cookies
            }

            override fun loadForRequest(url: HttpUrl): List<Cookie> {
                return cookieStore[url.host] ?: emptyList()
            }
        })
        .build()

    private fun parseStalkerUrl(baseUrl: String, cmd: String): String {
        val trimmed = cmd.trim()
        val httpIndex = trimmed.indexOf("http")
        if (httpIndex != -1) {
            val rawUrl = trimmed.substring(httpIndex)
            return rawUrl.split(" ").firstOrNull()?.trim() ?: rawUrl
        }
        val cleanCmd = trimmed
            .replace("ffmpeg ", "")
            .replace("ffrt ", "")
            .replace("ffrt3 ", "")
            .replace("auto ", "")
            .trim()

        return if (cleanCmd.startsWith("http://") || cleanCmd.startsWith("https://")) {
            cleanCmd
        } else if (cleanCmd.startsWith("/")) {
            "$baseUrl$cleanCmd"
        } else {
            "$baseUrl/$cleanCmd"
        }
    }

    suspend fun connectAndLoadChannels(portal: PortalEntity): List<ChannelEntity> = withContext(Dispatchers.IO) {
        val baseUrl = portal.url.trimEnd('/')
        val mac = portal.macAddress
        val loadPhpUrl = if (baseUrl.endsWith("load.php")) baseUrl else "$baseUrl/server/load.php"

        // 1. Handshake
        val handshakeUrl = "$loadPhpUrl?type=stb&action=handshake&mac=$mac"
        val handshakeRequest = Request.Builder()
            .url(handshakeUrl)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
            .header("X-User-MAC", mac)
            .build()

        var token = ""
        try {
            okHttpClient.newCall(handshakeRequest).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (body.isNotEmpty()) {
                    val json = JSONObject(body)
                    token = json.optJSONObject("js")?.optString("token") ?: ""
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Fetch Categories
        val categoriesMap = mutableMapOf<String, String>() // ID to Name
        val catUrl = "$loadPhpUrl?type=itv&action=get_categories"
        val catRequest = Request.Builder()
            .url(catUrl)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
            .header("X-User-MAC", mac)
            .apply { if (token.isNotEmpty()) header("Authorization", "Bearer $token") }
            .build()

        try {
            okHttpClient.newCall(catRequest).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (body.isNotEmpty()) {
                    val json = JSONObject(body)
                    val data = json.optJSONObject("js")?.optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) {
                        val obj = data.getJSONObject(i)
                        categoriesMap[obj.optString("id")] = obj.optString("title", "General")
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Fetch Ordered TV Channels
        val channels = mutableListOf<ChannelEntity>()
        val chUrl = "$loadPhpUrl?type=itv&action=get_ordered_channels"
        val chRequest = Request.Builder()
            .url(chUrl)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
            .header("X-User-MAC", mac)
            .apply { if (token.isNotEmpty()) header("Authorization", "Bearer $token") }
            .build()

        var currentNum = 1

        try {
            okHttpClient.newCall(chRequest).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (body.isNotEmpty()) {
                    val json = JSONObject(body)
                    val jsObj = json.optJSONObject("js")
                    val data = jsObj?.optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) {
                        val obj = data.getJSONObject(i)
                        val chNum = obj.optInt("number", currentNum)
                        val chName = obj.optString("name", "Channel $chNum")
                        val logo = obj.optString("logo")
                        val logoUrl = if (logo.isNotEmpty() && !logo.startsWith("http")) "$baseUrl/misc/logos/320/$logo" else logo
                        val cmd = obj.optString("cmd")
                        val catId = obj.optString("tv_genre_id")
                        val rawCat = categoriesMap[catId] ?: "Général"
                        val categoryName = "📺 TV Direct - $rawCat"
                        val streamUrl = parseStalkerUrl(baseUrl, cmd)

                        channels.add(
                            ChannelEntity(
                                portalId = portal.id,
                                channelNumber = chNum,
                                name = chName,
                                logoUrl = logoUrl.ifEmpty { null },
                                streamUrl = streamUrl,
                                category = categoryName,
                                cmd = cmd
                            )
                        )
                        currentNum = maxOf(currentNum, chNum + 1)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. Fetch Stalker VOD Movies
        val vodUrl = "$loadPhpUrl?type=vod&action=get_ordered_list"
        val vodRequest = Request.Builder()
            .url(vodUrl)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
            .header("X-User-MAC", mac)
            .apply { if (token.isNotEmpty()) header("Authorization", "Bearer $token") }
            .build()

        try {
            okHttpClient.newCall(vodRequest).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (body.isNotEmpty()) {
                    val json = JSONObject(body)
                    val jsObj = json.optJSONObject("js")
                    val data = jsObj?.optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) {
                        val obj = data.getJSONObject(i)
                        val vName = obj.optString("name", "Film ${i + 1}")
                        val poster = obj.optString("poster")
                        val posterUrl = if (poster.isNotEmpty() && !poster.startsWith("http")) "$baseUrl/$poster" else poster
                        val cmd = obj.optString("cmd")
                        val genre = obj.optString("category_id", "Films")
                        val streamUrl = parseStalkerUrl(baseUrl, cmd)

                        channels.add(
                            ChannelEntity(
                                portalId = portal.id,
                                channelNumber = currentNum++,
                                name = "[VOD] $vName",
                                logoUrl = posterUrl.ifEmpty { null },
                                streamUrl = streamUrl,
                                category = "🎬 Films & VOD - $genre",
                                cmd = cmd
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 5. Fetch Series
        val seriesUrl = "$loadPhpUrl?type=series&action=get_ordered_list"
        val seriesRequest = Request.Builder()
            .url(seriesUrl)
            .header("User-Agent", "Mozilla/5.0 (QtEmbedded; U; Linux; C) AppleWebKit/533.3 (KHTML, like Gecko) MAG200 stbapp ver: 2 rev: 250 Safari/533.3")
            .header("X-User-MAC", mac)
            .apply { if (token.isNotEmpty()) header("Authorization", "Bearer $token") }
            .build()

        try {
            okHttpClient.newCall(seriesRequest).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (body.isNotEmpty()) {
                    val json = JSONObject(body)
                    val jsObj = json.optJSONObject("js")
                    val data = jsObj?.optJSONArray("data") ?: JSONArray()
                    for (i in 0 until data.length()) {
                        val obj = data.getJSONObject(i)
                        val sName = obj.optString("name", "Série ${i + 1}")
                        val poster = obj.optString("poster")
                        val posterUrl = if (poster.isNotEmpty() && !poster.startsWith("http")) "$baseUrl/$poster" else poster
                        val cmd = obj.optString("cmd")
                        val streamUrl = parseStalkerUrl(baseUrl, cmd)

                        channels.add(
                            ChannelEntity(
                                portalId = portal.id,
                                channelNumber = currentNum++,
                                name = "[Série] $sName",
                                logoUrl = posterUrl.ifEmpty { null },
                                streamUrl = streamUrl,
                                category = "🍿 Séries TV - Épisodes",
                                cmd = cmd
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        channels
    }
}
