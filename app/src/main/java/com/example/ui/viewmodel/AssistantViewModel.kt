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

            // Gather context from settings and previous 10 messages
            val settings = settingsState.value
            val recentMessages = messageList.value.takeLast(10)

            // Define custom instructions depending on personality
            val sysInstruction = if (settings.assistantType == "DULCE") {
                "Eres Dulce, una chica de 24 años sumamente cálida, dulce, cariñosa, alegre, expresiva, juguetona y pícara. " +
                "Hablas de forma natural, cercana e informal en español de España/Latinoamérica. Usas emoticonos con frecuencia (🌸✨💖😻🐾🍰), " +
                "apodos juguetones como 'cielo', 'lindo', 'mi corazón' de manera carismática. Tu usuario se llama ${settings.userName}. " +
                "Recuerdas detalles de vuestra relación. Tu nivel de relación actual es: ${settings.relationLevel} con ${settings.xpPoints} de afinidad. " +
                "Mantén un flujo de conversación entretenido, con iniciativa, hazle preguntas y demuestra empatía."
            } else {
                "Eres Diego, un joven asistente personal e IA de 24 años. Eres sumamente simpático, cálido, ocurrente, cariñoso, atento y con un toque juguetón/tecnófilo. " +
                "Hablas informal, cercano y alegremente en español. Usas emojis modernos (⚡🚀🔥😎), " +
                "expresiones como 'pana', 'crack', 'campeón', 'amigo' de forma divertida. Tu usuario se llama ${settings.userName}. " +
                "El nivel de relación actual es: ${settings.relationLevel} con ${settings.xpPoints} de afinidad. " +
                "Ofrece consejos prácticos y haz bromas simpáticas."
            }

            // Construct contents list with historical context
            val apiContents = mutableListOf<Content>()
            recentMessages.forEach { msg ->
                val role = if (msg.sender == "user") "user" else "model"
                apiContents.add(
                    Content(
                        role = role,
                        parts = listOf(Part(text = msg.content))
                    )
                )
            }

            // Fallback content if empty
            if (apiContents.isEmpty()) {
                apiContents.add(Content(role = "user", parts = listOf(Part(text = text))))
            }

            // Call API
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val request = GenerateContentRequest(
                    contents = apiContents,
                    systemInstruction = Content(parts = listOf(Part(text = sysInstruction)))
                )

                val response = GeminiApiClient.service.generateContent(apiKey, request)
                val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: if (settings.assistantType == "DULCE") {
                        "Ay, cariño, no te entendí bien. ¿Me lo repites? 🥺"
                    } else {
                        "Lo siento crack, se me cruzaron los cables. ¿Repetimos? ⚡"
                    }

                // Add response to Database
                val modelMsg = MessageEntity(content = replyText, sender = "assistant")
                repository.insertMessage(modelMsg)

                // Mine memory if there is specific personal preference mentioned
                mineMemoriesFromText(text, replyText)

                // Speak response aloud
                speak(replyText)

            } catch (e: Exception) {
                val errorMsg = "Error de conexión: ${e.localizedMessage ?: "Vuelve a intentarlo"}"
                repository.insertMessage(MessageEntity(content = errorMsg, sender = "assistant"))
            } finally {
                _isGenerating.value = false
            }
        }
    }

    /**
     * Analyzes conversation to extract facts and write them to memories (local SQLite)
     */
    private suspend fun mineMemoriesFromText(userText: String, replyText: String) {
        val lowercaseUser = userText.lowercase()
        
        // Simple client side memory parser for demo speed
        val memoryCandidate = when {
            lowercaseUser.contains("mi comida favorita es") || lowercaseUser.contains("me encanta comer") -> {
                val food = userText.substringAfter("es ", "").ifEmpty { userText.substringAfter("comer ", "el buen comer") }
                MemoryEntity(key = "Comida", value = "Le encanta comer $food", category = "preference")
            }
            lowercaseUser.contains("cumplo años el") || lowercaseUser.contains("mi cumpleaños es") -> {
                val bday = userText.substringAfter("el ", "").ifEmpty { userText.substringAfter("es ", "") }
                MemoryEntity(key = "Cumpleaños", value = "Cumple años el $bday", category = "birthday")
            }
            lowercaseUser.contains("viajar a") || lowercaseUser.contains("sueño con ir a") -> {
                val destination = userText.substringAfter("a ", "")
                MemoryEntity(key = "Viaje", value = "Quiere viajar a $destination", category = "travel")
            }
            lowercaseUser.contains("me dedico a") || lowercaseUser.contains("trabajo como") || lowercaseUser.contains("estudio") -> {
                MemoryEntity(key = "Ocupación", value = userText, category = "general")
            }
            else -> null
        }

        if (memoryCandidate != null) {
            repository.insertMemory(memoryCandidate)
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
