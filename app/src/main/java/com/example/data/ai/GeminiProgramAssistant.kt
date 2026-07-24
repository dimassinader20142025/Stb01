package com.example.data.ai

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiProgramAssistant {

    private const val MODEL_NAME = "gemini-3.1-pro-preview"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getProgramInsights(
        programTitle: String,
        channelName: String,
        description: String,
        userQuery: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig::class.java.getField("GEMINI_API_KEY").get(null) as? String ?: ""
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext Result.failure(
                Exception("Veuillez configurer votre clé API Gemini dans le panneau Secrets de Google AI Studio pour activer l'assistant de programmes IA.")
            )
        }

        val promptText = if (userQuery.isNullOrBlank()) {
            """
            Tu es l'assistant IA intelligent de l'application STB IPTV Emulator.
            Analyse et fournis une fiche détaillée en français pour l'émission télévisée suivante :
            - Chaîne : $channelName
            - Titre du programme : $programTitle
            - Description brute : $description

            Merci de fournir :
            1. Un résumé concis et attrayant (2-3 phrases).
            2. Le genre principal et le public cible.
            3. Pourquoi ce programme vaut la peine d'être regardé ou enregistré.
            4. 3 recommandations d'émissions similaires.
            """.trimIndent()
        } else {
            """
            Tu es l'assistant IA intelligent de l'application STB IPTV Emulator.
            L'utilisateur regarde actuellement : $programTitle sur la chaîne $channelName.
            Question de l'utilisateur : $userQuery
            
            Description du programme : $description
            
            Réponds de façon précise, amicale et experte en français.
            """.trimIndent()
        }

        try {
            // Build Request JSON with Thinking Mode HIGH
            val requestJson = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", promptText)
                            })
                        })
                    })
                })
                put("generationConfig", JSONObject().apply {
                    put("thinkingConfig", JSONObject().apply {
                        put("thinkingLevel", "HIGH")
                    })
                })
            }

            val body = requestJson.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val responseBodyStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("Erreur API Gemini (${response.code})"))
                }

                val jsonResponse = JSONObject(responseBodyStr)
                val candidates = jsonResponse.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val contentObj = firstCandidate.optJSONObject("content")
                    val parts = contentObj?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        var textResult = ""
                        for (i in 0 until parts.length()) {
                            val part = parts.getJSONObject(i)
                            if (part.has("text")) {
                                textResult += part.getString("text")
                            }
                        }
                        if (textResult.isNotBlank()) {
                            return@withContext Result.success(textResult)
                        }
                    }
                }
                Result.failure(Exception("Aucune réponse générée par Gemini."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
