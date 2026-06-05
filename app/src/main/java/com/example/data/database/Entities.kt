package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val sender: String, // "user" or "assistant"
    val timestamp: Long = System.currentTimeMillis(),
    val isVoice: Boolean = false
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val key: String,
    val value: String,
    val category: String = "general", // "preference", "hobby", "birthday", "travel", "general"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val id: Int = 1,
    val userName: String = "Sebas",
    val assistantType: String = "DULCE", // "DULCE" (Female 24) or "DIEGO" (Male 24)
    val xpPoints: Int = 10,
    val relationLevel: String = "Conocidos", // "Conocidos", "Amigos", "Cómplices", "Almas Gemelas"
    val voiceSpeed: Float = 1.0f,
    val voicePitch: Float = 1.0f,
    val voiceEnabled: Boolean = true,
    val isLoggedIn: Boolean = false,
    val userGender: String = "" // "MASCULINO" (romantic tone) or "FEMENINO" (best friend tone)
)
