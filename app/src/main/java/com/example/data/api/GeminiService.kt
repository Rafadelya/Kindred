package com.example.data.api

import android.util.Log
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

object GeminiService {
    private const val TAG = "GeminiService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Executes raw generateContent call to Gemini API using com.example.BuildConfig.GEMINI_API_KEY
     */
    suspend fun generateText(prompt: String, systemInstruction: String? = null): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "API key is missing or is using placeholder")
            return@withContext "Режим офлайн. Пожалуйста, добавьте рабочий GEMINI_API_KEY в панели секретов AI Studio для активации ИИ-ассистента."
        }

        try {
            // Build the standard JSON request manually using standard system classes
            val root = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            root.put("contents", contentsArray)

            // Add system instructions if provided
            if (systemInstruction != null) {
                val sysInstObj = JSONObject()
                val sysPartsArray = JSONArray()
                val sysPartObj = JSONObject()
                sysPartObj.put("text", systemInstruction)
                sysPartsArray.put(sysPartObj)
                sysInstObj.put("parts", sysPartsArray)
                root.put("systemInstruction", sysInstObj)
            }

            // Set temperature/generation config
            val genConfig = JSONObject()
            genConfig.put("temperature", 0.7)
            root.put("generationConfig", genConfig)

            val requestBodyJson = root.toString()
            val mediaType = "application/json; charset=utf-8".toMediaType()
            val body = requestBodyJson.toRequestBody(mediaType)

            val requestUrl = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(requestUrl)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val code = response.code
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "API Error code: $code, body: $errorBody")
                    return@withContext "Ошибка ИИ: Код $code. Проверьте ваш API-ключ в AI Studio."
                }

                val responseBody = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBody)
                val candidates = responseJson.optJSONArray("candidates")
                val firstCandidate = candidates?.optJSONObject(0)
                val content = firstCandidate?.optJSONObject("content")
                val parts = content?.optJSONArray("parts")
                val firstPart = parts?.optJSONObject(0)
                var result = firstPart?.optString("text") ?: ""

                if (result.isEmpty()) {
                    result = "ИИ временно недоступен или вернул пустой ответ."
                }
                result
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during call", e)
            "Не удалось подключиться к ИИ-ассистенту: ${e.localizedMessage ?: "ошибка сети"}. Пожалуйста, попробуйте позже."
        }
    }

    suspend fun getAdviceForPerson(
        name: String,
        relationshipType: String,
        priority: String,
        lastInteractionDays: Int,
        interests: List<String>,
        topics: List<String>,
        healthScore: String
    ): String {
        val sysInstruction = "You are a thoughtful, empathetic and professional personal relationship assistant. Provide all advice in warm, supportive Russian language."
        val prompt = """
            Дай персонализированные рекомендации для улучшения отношений с человеком по имени ${name}.
            
            Показатели:
            - Категория отношений: $relationshipType
            - Важность (приоритет): $priority
            - Последний контакт был: $lastInteractionDays дней назад
            - Состояние связи (Health): $healthScore
            - Интересы человека: ${interests.joinToString(", ").ifEmpty { "не указаны" }}
            - Важные темы разговоров: ${topics.joinToString("; ").ifEmpty { "не указаны" }}
            
            Напиши ответ в дружелюбном ключе, разделив на 3 кратких пункта:
            1. 💡 **О чём поговорить (темы/интерактив)**: На основе его интересов или прошлых тем.
            2. 🎁 **Что можно подарить или предложить**: Конкретная креативная идея (исходя из интересов).
            3. 🔥 **Рекомендуемое действие**: Одно простое действие прямо сейчас (написать, позвонить, предложить встречу).
            
            Пиши лаконично, поддерживающе и структурировано.
        """.trimIndent()
        return generateText(prompt, sysInstruction)
    }

    suspend fun getGroupActivitySuggestion(
        friends: List<String>,
        sharedInterests: List<String>
    ): String {
        val sysInstruction = "You are a professional social planner and relationship coach. Speak in fluent, inspiring and modern Russian."
        val prompt = """
            Предложи 2 креативные идеи для проведения времени с группой друзей: ${friends.joinToString(", ")}.
            У них есть общие или пересекающиеся интересы: ${sharedInterests.joinToString(", ").ifEmpty { "общение, настольные игры" }}.
            
            Напиши 2 варианта совместной активности:
            - **Вариант 1 (Активный/Выездной)**: Сценарий, где и как провести время, учитывая интересы.
            - **Вариант 2 (Уютный/Интеллектуальный)**: Камерная активность (кафе, настолки, обсуждение).
            
            Добавь теплое напутствие.
        """.trimIndent()
        return generateText(prompt, sysInstruction)
    }
}
