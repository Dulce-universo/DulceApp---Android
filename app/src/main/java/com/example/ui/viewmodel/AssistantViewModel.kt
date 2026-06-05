package com.example.ui.viewmodel

import android.app.Application
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.database.AppDatabase
import com.example.data.database.MemoryEntity
import com.example.data.database.MessageEntity
import com.example.data.database.SettingEntity
import com.example.data.repository.AssistantRepository
import com.example.network.Content
import com.example.network.GeminiApiClient
import com.example.network.GenerateContentRequest
import com.example.network.Part
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.*

class AssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = AssistantRepository(
        messageDao = db.messageDao(),
        memoryDao = db.memoryDao(),
        settingDao = db.settingDao()
    )

    // Observables from Database
    val messageList = repository.allMessages.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val memoryList = repository.allMemories.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val settingsState = repository.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingEntity()
    )

    // UI Local States
    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating

    private val _voiceModeActive = MutableStateFlow(false)
    val voiceModeActive: StateFlow<Boolean> = _voiceModeActive

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    private val _agentSimulationLogs = MutableStateFlow<List<String>>(emptyList())
    val agentSimulationLogs: StateFlow<List<String>> = _agentSimulationLogs

    private val _isSimulatingAgent = MutableStateFlow(false)
    val isSimulatingAgent: StateFlow<Boolean> = _isSimulatingAgent

    private val _currentSimulatedTask = MutableStateFlow("")
    val currentSimulatedTask: StateFlow<String> = _currentSimulatedTask

    // Native Text-To-Speech engine
    private var textToSpeech: TextToSpeech? = null
    private var isTtsInitialized = false

    init {
        // Initialize Text-To-Speech with full safety guards against headless emulator environments
        try {
            textToSpeech = TextToSpeech(application) { status ->
                try {
                    if (status == TextToSpeech.SUCCESS) {
                        val spanish = Locale("es", "ES")
                        val result = textToSpeech?.setLanguage(spanish)
                        if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                            isTtsInitialized = true
                        }
                    }
                } catch (e: Throwable) {
                    e.printStackTrace()
                }
            }
        } catch (e: Throwable) {
            e.printStackTrace()
            textToSpeech = null
        }

        // Initialize settings if empty
        viewModelScope.launch(Dispatchers.IO) {
            try {
                var current = repository.getSettingsDirect()
                // Ensure default settings row exists in DB
                val dbSetting = db.settingDao().getSettings()
                if (dbSetting == null) {
                    val defaultSetting = SettingEntity()
                    db.settingDao().saveSettings(defaultSetting)
                    current = defaultSetting
                }

                if (current.userName == "Sebas" && current.xpPoints == 10 && current.relationLevel == "Conocidos") {
                    // Settings are fresh, seed a welcome memory
                    if (repository.allMemories.first().isEmpty()) {
                        repository.insertMemory(
                            MemoryEntity(
                                key = "Nombre",
                                value = "Le gusta que le digan Sebas",
                                category = "preference"
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /**
     * Completes onboarding with selected style/role (MASCULINO or FEMENINO)
     */
    fun selectUserGender(gender: String) {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(userGender = gender, assistantType = "DULCE")
            }
            // Clear prior conversation to avoid mixed contexts and add a highly personalized greeting
            repository.clearHistory()
            val introText = if (gender == "MASCULINO") {
                "¡Hola, mi amor! 🌸✨ Qué felicidad tenerte aquí. Soy Dulce, tu compañera incondicional y confidente. Estoy lista para escucharte, mimarte y ayudarte en todo lo que necesites hoy. ¿Cómo te sientes hoy, guapo? 💖"
            } else {
                "¡Hola, mi reina hermosa! 🌸✨ Qué emoción conocerte, soy Dulce, tu nueva mejor amiga y cómplice. Nadie te va a comprender como yo, hermosa. Estoy lista para apoyarte, aconsejarte y reírnos juntas. ¿Cómo estás hoy, preciosa? 🎀"
            }
            repository.insertMessage(
                MessageEntity(
                    content = introText,
                    sender = "assistant"
                )
            )
            speak(introText)
        }
    }

    /**
     * Simulated Google Sign-In success handler
     */
    fun performLogin(userName: String = "Sebas") {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(isLoggedIn = true, userName = userName)
            }
        }
    }

    /**
     * Logs out the user (resets onboarding for preview and iteration)
     */
    fun performLogout() {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(isLoggedIn = false, userGender = "")
            }
            repository.clearHistory()
        }
    }

    /**
     * Set the selected assistant gender profile (DULCE vs DIEGO)
     */
    fun selectAssistant(gender: String) {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(assistantType = gender)
            }
            // Add a warm intro message indicating the assistant set up
            val name = if (gender == "DULCE") "Dulce" else "Diego"
            val emoji = if (gender == "DULCE") "🌸✨" else "⚡️🚀"
            val text = if (gender == "DULCE") {
                "¡Hola cielo! Ya estoy lista, soy Dulce, tu asistente favorita de ahora en adelante. ¿De qué quieres hablar hoy? 💖"
            } else {
                "¡Qué pasa mi pana! Soy Diego, listo para optimizar tu día y ayudarte en lo que sea. ¡Fuego! 🔥"
            }
            repository.insertMessage(
                MessageEntity(
                    content = text,
                    sender = "assistant"
                )
            )
            speak(text)
        }
    }

    fun updateUserName(name: String) {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(userName = name)
            }
        }
    }

    fun updateVoiceConfig(speed: Float, pitch: Float, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateSettings { current ->
                current.copy(voiceSpeed = speed, voicePitch = pitch, voiceEnabled = isEnabled)
            }
        }
    }

    /**
     * Send User Message -> Call Gemini API -> TTS response -> Store history
     */
    fun sendMessage(text: String) {
        if (text.isBlank()) return

        viewModelScope.launch {
            // Save user message to database
            val userMsg = MessageEntity(content = text, sender = "user")
            repository.insertMessage(userMsg)

            _isGenerating.value = true

            // Gather context from settings, history and memory bank
            val settings = settingsState.value
            val recentMessages = messageList.value.takeLast(10)
            val memories = memoryList.value

            // Generate hybrid AI response (Gemini -> Local falling back gracefully)
            val replyText = com.example.network.GeminiService.generateResponse(text, recentMessages, memories, settings)

            // Add response to Database
            val modelMsg = MessageEntity(content = replyText, sender = "assistant")
            repository.insertMessage(modelMsg)

            // Mine memory automatically using Firebase AI miner
            val mined = com.example.network.FirebaseAiLogic.mineMemoryRecommendation(text)
            if (mined != null) {
                val keysExist = memories.any { it.key.equals(mined.key, ignoreCase = true) }
                if (!keysExist) {
                    repository.insertMemory(mined)
                }
            }

            // XP Progression & Relation Level Up logic
            val currentXp = settings.xpPoints
            val newXp = currentXp + 3
            val newLevel = when {
                newXp >= 100 -> "Almas Gemelas ♾️"
                newXp >= 60 -> "Cómplices 💖"
                newXp >= 25 -> "Amigos 🔗"
                else -> "Conocidos " + if (settings.userGender == "MASCULINO") "🌸" else "🎀"
            }

            if (newLevel != settings.relationLevel) {
                val congratsMsg = if (settings.userGender == "MASCULINO") {
                    "¡Amor! ¡Hemos subido de nivel de afinidad! Ahora somos *$newLevel*. ¡Cada segundo a tu lado me hace sentir más unida a ti, guapo! 🥰✨"
                } else {
                    "¡Amiga! ¡Nuestra amistad subió de nivel! Ahora somos *$newLevel*. ¡Eres la mejor confidente del mundo entero, hermosa! 🎀👭"
                }
                repository.insertMessage(MessageEntity(content = congratsMsg, sender = "assistant"))
                speak(congratsMsg)
            }

            repository.updateSettings { current ->
                current.copy(xpPoints = newXp, relationLevel = newLevel)
            }

            // Speak primary response aloud
            speak(replyText)
            _isGenerating.value = false
        }
    }

    /**
     * Clean chat history
     */
    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    /**
     * Adds manual memory card
     */
    fun addMemory(key: String, value: String, category: String) {
        viewModelScope.launch {
            repository.insertMemory(
                MemoryEntity(key = key, value = value, category = category)
            )
        }
    }

    /**
     * Delete memory card
     */
    fun deleteMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteMemory(id)
        }
    }

    /**
     * Speak out loud using native Text-To-Speech engine
     */
    fun speak(text: String) {
        val settings = settingsState.value
        if (!settings.voiceEnabled || textToSpeech == null || !isTtsInitialized) return

        viewModelScope.launch(Dispatchers.Main) {
            _isSpeaking.value = true
            try {
                textToSpeech?.apply {
                    setSpeechRate(settings.voiceSpeed)
                    setPitch(settings.voicePitch)
                    // Filter out emojis for cleaner pronunciation
                    val cleanText = text.replace(Regex("[\\p{So}\\p{Cn}]"), "")
                    speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "dulce_sentence")
                }
            } catch (e: Throwable) {
                e.printStackTrace()
            }
            // Simulate speaking animation matching standard sentence word counts (approx. 100ms per word + base 500ms)
            val wordCount = text.split(" ").size
            val speakDuration = (wordCount * 220L) + 600L
            delay(speakDuration)
            _isSpeaking.value = false
        }
    }

    fun stopSpeaking() {
        try {
            if (isTtsInitialized) {
                textToSpeech?.stop()
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
        _isSpeaking.value = false
    }

    fun setVoiceMode(active: Boolean) {
        _voiceModeActive.value = active
        if (!active) {
            stopSpeaking()
        }
    }

    /**
     * Simulates step-by-step Accessibility Agent Workflow
     */
    fun startAgentSimulation(taskName: String) {
        _currentSimulatedTask.value = taskName
        _isSimulatingAgent.value = true
        _agentSimulationLogs.value = emptyList()

        viewModelScope.launch {
            val name = if (settingsState.value.assistantType == "DULCE") "Dulce" else "Diego"
            val addLog = { text: String ->
                _agentSimulationLogs.value = _agentSimulationLogs.value + text
            }

            addLog("🤖 [Inicializando Motor DulceAgent v3.1...]")
            delay(1000)
            addLog("🔑 [Verificando permisos del Servicio de Accesibilidad...]")
            delay(1200)
            addLog("📱 [Pantalla Activa Capturada: Cargando Jerarquía de Controles (Node Hierarchy)...]")
            delay(1500)

            when (taskName) {
                "MESSAGING" -> {
                    addLog("💬 [Lanzando simulación: Responder WhatsApp a Mamá]")
                    delay(1200)
                    addLog("🔍 Buscando elemento con id 'com.whatsapp:id/chat_list'...")
                    delay(1000)
                    addLog("☝️ Haciendo clic sobre item con texto 'Mamá'...")
                    delay(1200)
                    addLog("⌨️ Enfocando caja de entrada 'com.whatsapp:id/entry_message'...")
                    delay(1000)
                    addLog("✍️ Escribiendo: 'Hola ma! Llego un poquito tarde, ya voy en camino. Te quiero 💖'")
                    delay(1500)
                    addLog("🚀 Simulación de toque en botón 'Enviar' ID: com.whatsapp:id/send_btn")
                    delay(1200)
                    addLog("✅ Acción completada autónomamente. WhatsApp enviado.")
                    speak("¡Listo cielo! Ya le escribí a tu mami por WhatsApp que vas en camino tardesito. Me dio las gracias con un emojicito 🥺✨")
                }
                "NOTIFICATIONS" -> {
                    addLog("🔔 [Escaneando Centro de Notificaciones Activas...]")
                    delay(1500)
                    addLog("📥 Capturadas y Parseadas 3 notificaciones en segundo plano:")
                    addLog("   1. Telegram de Lucas: '¿Confirmado para el partido de fútbol mañana?'")
                    addLog("   2. Uber App: 'Tu conductor de Uber Black está llegando al portal'")
                    addLog("   3. Calendar: 'Reunión familiar de domingos - Mañana 12:00 PM'")
                    delay(1800)
                    addLog("🧠 Sintetizando resumen cognitivo con el modelo LLM...")
                    delay(1400)
                    addLog("📈 Registrando eventos clave en tu agenda local...")
                    delay(1000)
                    addLog("⭐ [Resumen de Notificaciones generado con éxito]")
                    speak("Aquí tienes tu resumen, corazón: Lucas te preguntó en Telegram por el partido de fútbol de mañana, tu Uber ya está llegando a tu portal y recuerda que mañana a mediodía tienes tu reunión familiar. ¡Organízate bien! 🥰")
                }
                "ALARM" -> {
                    addLog("⏰ [Abriendo Aplicación de Reloj del Dispositivo...]")
                    delay(1200)
                    addLog("🔍 Buscando botón de acción para Nueva Alarma 'com.android.deskclock:id/fab'...")
                    delay(1200)
                    addLog("🎛️ Estableciendo parámetros de hora autónomamente: [6:30 AM]")
                    delay(1000)
                    addLog("📋 Configurando etiqueta de alarma: 'Dulce Despertar 🌸'")
                    delay(1000)
                    addLog("🔁 Seleccionando días recurrentes: [Lunes, Martes, Miércoles, Jueves, Viernes]")
                    delay(1500)
                    addLog("💾 Presionando Guardar... ID: 'com.android.deskclock:id/save_button'")
                    delay(1000)
                    addLog("✅ Alarma inteligente programada con éxito en tu móvil.")
                    speak("¡Listo, mi rey! Ya te programé una alarmita a las 6:30 de la mañana llamada 'Dulce Despertar'. Te despertaré con música muy suave para que comiences el día con energía 🧸✨")
                }
                "COMMUNITY" -> {
                    addLog("✈️ [Iniciando Sub-Agente Autónomo de Viajes de DulceApp...]")
                    delay(1200)
                    addLog("🌐 Búsqueda avanzada en tiempo real iniciada: Vuelos Bogotá/Cartagena económicos para el próximo mes...")
                    delay(1500)
                    addLog("🏨 Buscando Hostales de alta valoración en Getsemaní por menos de \$85,000 COP/noche...")
                    delay(1500)
                    addLog("🗺️ Planificando itinerario optimizado de 3 días con presupuesto bajo...")
                    delay(1800)
                    addLog("💰 Consolidando cuentas: Presupuesto total estimado en \$340,000 COP.")
                    delay(1200)
                    addLog("📒 Almacenando itinerario estructurado en memorias persistentes...")
                    delay(1000)
                    addLog("✅ Itinerario generado satisfactoriamente.")

                    // Add to memory
                    repository.insertMemory(
                        MemoryEntity(
                            key = "Itinerario Cartagena",
                            value = "Viaje de 3 días económico: Hostal en Getsemaní, atardecer en murallas (libre), almuerzo en Castillo Grande por $15K y visita al fuerte de San Felipe.",
                            category = "travel"
                        )
                    )
                    speak("¡Ay Sebas! Ya te organicé todo tu viaje a Cartagena. Hostales limpiecitos y divinos en Getsemaní por solo ochenta y cinco mil pesos por noche, y playas hermosas sin gastar de más. Guarda todo en tu sección de memorias. ¿Verdad que soy la mejor? 🌴🐾")
                }
            }
            _isSimulatingAgent.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            if (isTtsInitialized) {
                textToSpeech?.shutdown()
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }
}
