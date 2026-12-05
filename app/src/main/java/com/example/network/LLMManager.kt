package com.example.network

import android.util.Log
import com.example.data.database.MemoryEntity
import com.example.data.database.SettingEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// ──────────────────────────────────────────────────────
// API Models
// ──────────────────────────────────────────────────────

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    @Json(name = "system_instruction") val systemInstruction: GeminiContent? = null,
    @Json(name = "generationConfig") val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val role: String? = null,
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    @Json(name = "topP") val topP: Float? = null,
    @Json(name = "topK") val topK: Int? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?,
    val error: GeminiError? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent?)

@JsonClass(generateAdapter = true)
data class GeminiError(
    val code: Int? = null,
    val message: String? = null,
    val status: String? = null
)

// ──────────────────────────────────────────────────────
// Retrofit Service
// ──────────────────────────────────────────────────────

interface GeminiRestService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @retrofit2.http.Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// ──────────────────────────────────────────────────────
// LLMManager - Hybrid AI Orchestrator
// ──────────────────────────────────────────────────────

object LLMManager {

    private const val TAG = "LLMManager"

    // Model identifiers
    const val MODEL_FLASH_LITE = "gemini-2.0-flash-lite"
    const val MODEL_FLASH = "gemini-2.0-flash"
    const val MODEL_PRO = "gemini-2.5-pro-preview-05-06"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val service: GeminiRestService by lazy {
        retrofit.create(GeminiRestService::class.java)
    }

    /**
     * Main entry point: generates a response using the hybrid system.
     *
     * Flow:
     *   1. If aiMode == "CLOUD" or user has API key → try cloud Gemini
     *   2. If cloud fails or no key → try local offline fallback
     *   3. Always returns something (never crashes)
     */
    suspend fun generateResponse(
        userText: String,
        recentMessages: List<com.example.data.database.MessageEntity>,
        memories: List<MemoryEntity>,
        settings: SettingEntity,
        apiKey: String
    ): String = withContext(Dispatchers.IO) {

        val sentiment = FirebaseAiLogic.analyzeSentimentOffline(userText)
        val intention = detectIntention(userText)
        Log.d(TAG, "Pipeline - Sentiment: $sentiment, Intention: $intention, Mode: ${settings.aiMode}")

        val systemPrompt = DulcePrompt.build(settings, sentiment, memories)
        val apiContents = buildConversationContents(recentMessages, userText)

        // Determine which models to try based on mode
        val modelSequence = when (settings.aiMode) {
            "CLOUD" -> listOf(MODEL_FLASH, MODEL_FLASH_LITE)
            "LOCAL" -> emptyList()
            else -> {
                if (apiKey.isNotBlank()) {
                    listOf(MODEL_FLASH_LITE, MODEL_FLASH)
                } else {
                    emptyList()
                }
            }
        }

        // Try cloud models in sequence
        for (model in modelSequence) {
            if (apiKey.isBlank()) continue
            try {
                Log.d(TAG, "Trying cloud model: $model")
                val response = callGeminiApi(
                    model = model,
                    apiKey = apiKey,
                    contents = apiContents,
                    systemPrompt = systemPrompt
                )
                if (response.isNotBlank()) {
                    Log.d(TAG, "Success with model: $model")
                    return@withContext response
                }
            } catch (e: Exception) {
                Log.e(TAG, "Model $model failed (${e.javaClass.simpleName})")
            }
        }

        // Fallback: local offline intelligence
        Log.w(TAG, "All cloud models failed or unavailable. Using local fallback.")
        FirebaseAiLogic.getLocalSimulatedResponse(userText, settings)
    }

    /**
     * Calls the Gemini REST API directly.
     */
    private suspend fun callGeminiApi(
        model: String,
        apiKey: String,
        contents: List<GeminiContent>,
        systemPrompt: String
    ): String {
        val request = GeminiRequest(
            contents = contents,
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                temperature = 0.85f,
                topP = 0.95f,
                topK = 40,
                maxOutputTokens = 2048
            )
        )

        val response = service.generateContent(model, apiKey, request)

        if (response.error != null) {
            throw Exception("API Error ${response.error.code}: ${response.error.message}")
        }

        return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
    }

    /**
     * Builds the conversation contents array for the API.
     */
    private fun buildConversationContents(
        recentMessages: List<com.example.data.database.MessageEntity>,
        currentMessage: String
    ): List<GeminiContent> {
        val contents = mutableListOf<GeminiContent>()

        // Include recent conversation history (last 10 messages for context window)
        recentMessages.takeLast(10).forEach { msg ->
            contents.add(
                GeminiContent(
                    role = if (msg.sender == "user") "user" else "model",
                    parts = listOf(GeminiPart(text = msg.content))
                )
            )
        }

        // Append current user message
        contents.add(
            GeminiContent(
                role = "user",
                parts = listOf(GeminiPart(text = currentMessage))
            )
        )

        return contents
    }

    /**
     * Detects user intention from text using offline NLP heuristics.
     */
    private fun detectIntention(text: String): String {
        val lower = text.lowercase()
        return when {
            lower.contains("viaj") || lower.contains("cartagena") || lower.contains("itinerario") -> "TRAVEL_PLANNING"
            lower.contains("alarma") || lower.contains("despierta") || lower.contains("reloj") -> "ALARM_SCHEDULING"
            lower.contains("agenda") || lower.contains("calendario") || lower.contains("reunion") -> "AGENDA_ORGANIZATION"
            lower.contains("preset") || lower.contains("multimedia") || lower.contains("edita") || lower.contains("filtro") -> "PRESET_EDITING"
            lower.contains("chiste") || lower.contains("broma") || lower.contains("rie") -> "HUMOR_REQUEST"
            lower.contains("consejo") || lower.contains("ayuda") || lower.contains("que hago") -> "COUNSEL_REQUEST"
            else -> "GENERAL_CONVERSATION"
        }
    }

    /**
     * Tests if the API key is valid by making a minimal request.
     */
    suspend fun testApiKey(apiKey: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val testContents = listOf(
                GeminiContent(role = "user", parts = listOf(GeminiPart(text = "Hi")))
            )
            val response = callGeminiApi(MODEL_FLASH_LITE, apiKey, testContents, "Reply with OK")
            response.isNotBlank()
        } catch (e: Exception) {
            Log.e(TAG, "API key test failed (${e.javaClass.simpleName})")
            false
        }
    }
}
