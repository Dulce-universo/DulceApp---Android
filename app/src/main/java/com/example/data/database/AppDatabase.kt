package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.security.GeminiApiKeyStore

@Database(
    entities = [MessageEntity::class, MemoryEntity::class, SettingEntity::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun memoryDao(): MemoryDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = newInstance(context, "dulce_database")
                INSTANCE = instance
                instance
            }
        }

        internal fun newInstance(context: Context, databaseName: String): AppDatabase {
            val appContext = context.applicationContext
            return Room.databaseBuilder(appContext, AppDatabase::class.java, databaseName)
                .addMigrations(MIGRATION_2_3, migration3To4(appContext))
                .build()
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(CREATE_SETTINGS_WITH_API_KEY)
                db.execSQL("""INSERT INTO settings_v3 (id,userName,assistantType,xpPoints,relationLevel,voiceSpeed,voicePitch,voiceEnabled,isLoggedIn,userGender,geminiApiKey,aiMode)
                    SELECT id,userName,assistantType,xpPoints,relationLevel,voiceSpeed,voicePitch,voiceEnabled,isLoggedIn,userGender,'','AUTO' FROM settings""")
                db.execSQL("DROP TABLE settings")
                db.execSQL("ALTER TABLE settings_v3 RENAME TO settings")
            }
        }

        private fun migration3To4(context: Context) = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                val key = db.query("SELECT geminiApiKey FROM settings WHERE id = 1").use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0).orEmpty() else ""
                }
                if (key.isNotBlank()) GeminiApiKeyStore(context).save(key)
                db.execSQL(CREATE_SETTINGS_V4)
                db.execSQL("""INSERT INTO settings_v4 (id,userName,assistantType,xpPoints,relationLevel,voiceSpeed,voicePitch,voiceEnabled,isLoggedIn,userGender,aiMode)
                    SELECT id,userName,assistantType,xpPoints,relationLevel,voiceSpeed,voicePitch,voiceEnabled,isLoggedIn,userGender,aiMode FROM settings""")
                db.execSQL("DROP TABLE settings")
                db.execSQL("ALTER TABLE settings_v4 RENAME TO settings")
            }
        }

        private const val CREATE_SETTINGS_WITH_API_KEY = """CREATE TABLE settings_v3 (
            id INTEGER NOT NULL, userName TEXT NOT NULL, assistantType TEXT NOT NULL, xpPoints INTEGER NOT NULL,
            relationLevel TEXT NOT NULL, voiceSpeed REAL NOT NULL, voicePitch REAL NOT NULL, voiceEnabled INTEGER NOT NULL,
            isLoggedIn INTEGER NOT NULL, userGender TEXT NOT NULL, geminiApiKey TEXT NOT NULL, aiMode TEXT NOT NULL,
            PRIMARY KEY(id))"""

        private const val CREATE_SETTINGS_V4 = """CREATE TABLE settings_v4 (
            id INTEGER NOT NULL, userName TEXT NOT NULL, assistantType TEXT NOT NULL, xpPoints INTEGER NOT NULL,
            relationLevel TEXT NOT NULL, voiceSpeed REAL NOT NULL, voicePitch REAL NOT NULL, voiceEnabled INTEGER NOT NULL,
            isLoggedIn INTEGER NOT NULL, userGender TEXT NOT NULL, aiMode TEXT NOT NULL, PRIMARY KEY(id))"""
    }
}
