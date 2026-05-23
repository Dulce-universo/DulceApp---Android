package com.example.data.repository

import com.example.data.database.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AssistantRepository(
    private val messageDao: MessageDao,
    private val memoryDao: MemoryDao,
    private val settingDao: SettingDao
) {
    val allMessages: Flow<List<MessageEntity>> = messageDao.getAllMessages()
    val allMemories: Flow<List<MemoryEntity>> = memoryDao.getAllMemories()
    val settingsFlow: Flow<SettingEntity> = settingDao.getSettingsFlow()
        .map { it ?: SettingEntity() }

    suspend fun insertMessage(message: MessageEntity) {
        messageDao.insertMessage(message)
        if (message.sender == "user") {
            // Reward 5 XP for every message sent by the user
            rewardXp(5)
        }
    }

    suspend fun clearHistory() {
        messageDao.clearHistory()
    }

    suspend fun insertMemory(memory: MemoryEntity) {
        memoryDao.insertMemory(memory)
        rewardXp(15) // Reward 15 XP for making a memory entry
    }

    suspend fun deleteMemory(id: Long) {
        memoryDao.deleteMemory(id)
    }

    fun searchMemories(query: String): Flow<List<MemoryEntity>> {
        return memoryDao.searchMemories("%$query%")
    }

    suspend fun updateSettings(updater: (SettingEntity) -> SettingEntity) {
        val current = settingDao.getSettings() ?: SettingEntity()
        val updated = updater(current)
        settingDao.saveSettings(updated)
    }

    suspend fun getSettingsDirect(): SettingEntity {
        return settingDao.getSettings() ?: SettingEntity()
    }

    private suspend fun rewardXp(points: Int) {
        val current = settingDao.getSettings() ?: SettingEntity()
        val newXp = current.xpPoints + points
        val newLevel = when {
            newXp < 50 -> "Conocidos"
            newXp < 150 -> "Amigos"
            newXp < 350 -> "Cómplices"
            else -> "Almas Gemelas"
        }
        val updated = current.copy(xpPoints = newXp, relationLevel = newLevel)
        settingDao.saveSettings(updated)
    }
}
