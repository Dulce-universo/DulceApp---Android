package com.example

import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseMigrationTest {
    private var database: AppDatabase? = null

    @After
    fun closeDatabase() {
        database?.close()
    }

    @Test
    fun migratesVersion2WithoutLosingMessagesMemoriesOrSettings() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val name = "migration-${System.nanoTime()}.db"
        val file = File(context.getDatabasePath(name).also { it.parentFile?.mkdirs() }.absolutePath)
        seedVersion2Database(file)

        database = AppDatabase.newInstance(context, name)
        val db = database!!
        assertEquals("Hola, Dulce", db.messageDao().getAllMessages().first().single().content)
        assertEquals("Café", db.memoryDao().getAllMemories().first().single().key)
        val settings = db.settingDao().getSettings()!!
        assertEquals("Sebas", settings.userName)
        assertEquals(42, settings.xpPoints)
        assertEquals("Amigos", settings.relationLevel)
        assertEquals("AUTO", settings.aiMode)
        assertNull(db.openHelper.readableDatabase.query("PRAGMA table_info(settings)").use { cursor ->
            val keyColumn = (0 until cursor.columnCount).firstOrNull {
                cursor.moveToPosition(it) && cursor.getString(cursor.getColumnIndexOrThrow("name")) == "geminiApiKey"
            }
            keyColumn
        })
    }

    private fun seedVersion2Database(file: File) {
        file.delete()
        val db = SQLiteDatabase.openOrCreateDatabase(file, null)
        db.execSQL("CREATE TABLE messages (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, content TEXT NOT NULL, sender TEXT NOT NULL, timestamp INTEGER NOT NULL, isVoice INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE memories (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `key` TEXT NOT NULL, value TEXT NOT NULL, category TEXT NOT NULL, timestamp INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE settings (id INTEGER NOT NULL PRIMARY KEY, userName TEXT NOT NULL, assistantType TEXT NOT NULL, xpPoints INTEGER NOT NULL, relationLevel TEXT NOT NULL, voiceSpeed REAL NOT NULL, voicePitch REAL NOT NULL, voiceEnabled INTEGER NOT NULL, isLoggedIn INTEGER NOT NULL, userGender TEXT NOT NULL)")
        db.execSQL("INSERT INTO messages VALUES (1, 'Hola, Dulce', 'user', 1000, 0)")
        db.execSQL("INSERT INTO memories VALUES (1, 'Café', 'Le gusta con leche', 'preference', 1000)")
        db.execSQL("INSERT INTO settings VALUES (1, 'Sebas', 'DULCE', 42, 'Amigos', 1.0, 1.0, 1, 1, 'MASCULINO')")
        db.version = 2
        db.close()
    }
}
