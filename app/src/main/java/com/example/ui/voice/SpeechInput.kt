package com.example.ui.voice

import android.content.Intent
import android.speech.RecognizerIntent

/** Builds a one-shot Spanish (Colombia) speech-to-text request for Android's speech service. */
fun createSpeechInputIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-CO")
    putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-CO")
    putExtra(RecognizerIntent.EXTRA_PROMPT, "Habla con Dulce")
    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
}
