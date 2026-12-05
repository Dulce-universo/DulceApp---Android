package com.example.network

import com.example.data.database.MemoryEntity
import com.example.data.database.SettingEntity

/**
 * GeminiService - Legacy compatibility layer.
 * Now delegates to LLMManager for all AI operations.
 * No hardcoded API keys. Everything uses the user's configured settings.
 */
object GeminiService {

    /**
     * Delegates to LLMManager.generateResponse().
     * Kept for backward compatibility with existing ViewModel code.
     */
    suspend fun generateResponse(
        userText: String,
        recentChatList: List<com.example.data.database.MessageEntity>,
        memories: List<MemoryEntity>,
        settings: SettingEntity,
        apiKey: String
    ): String {
        return LLMManager.generateResponse(userText, recentChatList, memories, settings, apiKey)
    }
}
