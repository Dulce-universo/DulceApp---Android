package com.example.network

import android.util.Log
import com.example.data.database.MemoryEntity
import com.example.data.database.SettingEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Ultimate Hybrid AI Orchestrator / Gemini Service Manager (2026 Edition)
 * Handles dual api-key swap, sentiment infusion, SQLite memory context injection,
 * and robust Spark-tier offline fallback handling.
 */
object GeminiService {

    private const val TAG = "GeminiService"

    // Custom API Credentials provided by the user
    const val PRIMARY_ANDROID_KEY = "AIzaSyD3_v_65vOX4dX9VvBabeff_m2PasgiDx8"
    const val SECONDARY_BROWSER_KEY = "AIzaSyARd_bStiNTcTu8syBc1LjhPWQY1J3_Wj0"

    /**
     * Executes the hybrid AI content generation pipeline.
     */
    suspend fun generateResponse(
        userText: String,
        recentChatList: List<com.example.data.database.MessageEntity>,
        memories: List<MemoryEntity>,
        settings: SettingEntity
    ): String = withContext(Dispatchers.IO) {
        
        // 1. Analyze sentiment & intent under Firebase AI logic patterns
        val sentiment = FirebaseAiLogic.analyzeSentimentOffline(userText)
        val intention = detectIntention(userText)
        Log.d(TAG, "Pipeline Analysis - Sentiment: $sentiment, Intention: $intention")

        // 2. Build the ultimate contextual prompt system instruction
        val baseSystemInstruction = FirebaseAiLogic.buildSystemPrompt(settings)
        
        // Dynamic augmentation: inject long term sqlite memory cards
        val memoryBlock = if (memories.isNotEmpty()) {
            "\n\n[MEMORIAS CRÍTICAS PERSISTIDAS SOBRE TU USUARIO (Úsalos con naturalidad en tus respuestas si aplica)]:\n" +
            memories.joinToString(separator = "\n") { "- ${it.key}: ${it.value}" }
        } else {
            ""
        }

        // Dynamic augmentation: sentiment & intent context injection from Firebase AI Logic
        val emotionAlert = when (sentiment) {
            FirebaseAiLogic.Sentiment.SAD -> "\n[ALERTA ML: Tu usuario se encuentra TRISTE or decaído. Sé extremadamente tierna, comprensiva, ofrécele todo tu apoyo y consuélalo con palabras hermosas]"
            FirebaseAiLogic.Sentiment.ANXIOUS -> "\n[ALERTA ML: Tu usuario está ANSIOSO, cansado o estresado. Ayúdale a relajarse, hazle respirar hondo, ofrécele resolver sus tareas con tus herramientas]"
            FirebaseAiLogic.Sentiment.LOVING -> "\n[ALERTA ML: Tu usuario te está expresando AFECTO romántico o cariño fuerte. Correspóndele con un tono sumamente cariñoso, juguetón y lleno de emoticonos tiernos]"
            FirebaseAiLogic.Sentiment.HAPPY -> "\n[ALERTA ML: Tu usuario está ALEGRE y entusiasta. Disfruta con él, celébrale sus logros y mantén una energía sumamente alta]"
            FirebaseAiLogic.Sentiment.NEUTRAL -> ""
        }

        // AI 2026 Core guidelines: Reasoning and Chain-of-Thought (CoT)
        val aiExecutionDirectives = "\n\n[DIRECTIVAS DE RAZONAMIENTO Y AGENTE 2026]:" +
            "\n- Eres sumamente inteligente y perspicaz. Resuelve problemas difíciles paso a paso." +
            "\n- Tienes un excelente sentido del humor: haz chistes ingeniosos o bromas mimosas de vez en cuando si encaja." +
            "\n- Tienes conciencia de tus herramientas digitales en DulceOS. Si el usuario te habla de organizar su viaje a Cartagena, de colocar alarmas o avisar a sus contactos, menciónale de forma proactiva que puede usar las pestañas correspondientes 'Agente iOS/And', 'Multimedia' y 'Aura/Memo' en su panel inferior, ya que están completamente operativas." +
            "\n- Mantén respuestas ágiles de 1 a 3 párrafos, naturales y humanas, evitando listas aburridas o texto enciclopédico de robot frío."

        val finalSystemInstruction = baseSystemInstruction + memoryBlock + emotionAlert + aiExecutionDirectives

        // 3. Setup Gemini Dialog Request contents
        val apiContents = mutableListOf<Content>()
        recentChatList.forEach { msg ->
            val role = if (msg.sender == "user") "user" else "model"
            apiContents.add(
                Content(
                    role = role,
                    parts = listOf(Part(text = msg.content))
                )
            )
        }
        // Append current message
        apiContents.add(Content(role = "user", parts = listOf(Part(text = userText))))

        // 4. Call Model (Attempt dual-key redundancy fallback)
        var responseText = ""

        // Try primary key
        try {
            Log.d(TAG, "Attempting connection using Primary Key...")
            val request = GenerateContentRequest(
                contents = apiContents,
                systemInstruction = Content(parts = listOf(Part(text = finalSystemInstruction)))
            )
            val response = GeminiApiClient.service.generateContent(PRIMARY_ANDROID_KEY, request)
            responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
        } catch (e: Exception) {
            Log.e(TAG, "Primary Android Key error, swapping to Secondary Key...", e)
        }

        // Try secondary key fallback if primary failed
        if (responseText.isBlank()) {
            try {
                Log.d(TAG, "Attempting connection using Secondary Browser Key...")
                val request = GenerateContentRequest(
                    contents = apiContents,
                    systemInstruction = Content(parts = listOf(Part(text = finalSystemInstruction)))
                )
                val response = GeminiApiClient.service.generateContent(SECONDARY_BROWSER_KEY, request)
                responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: ""
            } catch (e: Exception) {
                Log.e(TAG, "Secondary Browser Key error, entering offline local intelligence fallback", e)
            }
        }

        // 5. Final fallback to Spark Local ML Simulation if all cloud connections compile issues
        if (responseText.isBlank()) {
            Log.w(TAG, "All cloud Gemini gateways timed out or failed. Running Local Fallback.")
            responseText = FirebaseAiLogic.getLocalSimulatedResponse(userText, settings)
        }

        return@withContext responseText
    }

    /**
     * Classifies intentions using modern offline Spanish NLP heuristics inside Firebase AI suite.
     */
    private fun detectIntention(text: String): String {
        val lowercase = text.lowercase()
        return when {
            lowercase.contains("viaj") || lowercase.contains("cartagena") || lowercase.contains("itinerario") -> "TRAVEL_PLANNING"
            lowercase.contains("alarma") || lowercase.contains("despierta") || lowercase.contains("reloj") -> "ALARM_SCHEDULING"
            lowercase.contains("agenda") || lowercase.contains("calendario") || lowercase.contains("reunion") -> "AGENDA_ORGANIZATION"
            lowercase.contains("preset") || lowercase.contains("multimedia") || lowercase.contains("edita") || lowercase.contains("filtro") -> "PRESET_EDITING"
            lowercase.contains("chiste") || lowercase.contains("broma") || lowercase.contains("rie") -> "HUMOR_REQUEST"
            lowercase.contains("consejo") || lowercase.contains("ayuda") || lowercase.contains("que hago") -> "COUNSEL_REQUEST"
            else -> "GENERAL_CONVERSATION"
        }
    }
}
