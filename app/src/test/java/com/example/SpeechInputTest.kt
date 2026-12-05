package com.example

import android.speech.RecognizerIntent
import com.example.ui.voice.createSpeechInputIntent
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SpeechInputTest {
    @Test
    fun `speech intent requests one Spanish Colombia transcription`() {
        val intent = createSpeechInputIntent()

        assertEquals(RecognizerIntent.ACTION_RECOGNIZE_SPEECH, intent.action)
        assertEquals(RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
            intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL))
        assertEquals("es-CO", intent.getStringExtra(RecognizerIntent.EXTRA_LANGUAGE))
        assertEquals(1, intent.getIntExtra(RecognizerIntent.EXTRA_MAX_RESULTS, -1))
        assertEquals("Habla con Dulce", intent.getStringExtra(RecognizerIntent.EXTRA_PROMPT))
    }
}
