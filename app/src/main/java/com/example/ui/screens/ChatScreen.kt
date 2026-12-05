package com.example.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.MessageEntity
import com.example.ui.viewmodel.AssistantViewModel
import com.example.ui.theme.liquidGlassBackground
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.voice.createSpeechInputIntent
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messageList.collectAsStateWithLifecycle()
    val isGenerating by viewModel.isGenerating.collectAsStateWithLifecycle()
    val voiceModeActive by viewModel.voiceModeActive.collectAsStateWithLifecycle()
    val isSpeaking by viewModel.isSpeaking.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var voiceCaptureActive by remember { mutableStateOf(false) }
    val speechInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        voiceCaptureActive = false
        if (result.resultCode == Activity.RESULT_OK) {
            val recognizedText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!recognizedText.isNullOrBlank()) {
                viewModel.sendMessage(recognizedText)
            } else {
                Toast.makeText(context, "No alcancé a entenderte. Inténtalo otra vez.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun startVoiceCapture() {
        try {
            voiceCaptureActive = true
            speechInputLauncher.launch(createSpeechInputIntent())
        } catch (_: ActivityNotFoundException) {
            voiceCaptureActive = false
            Toast.makeText(context, "No hay un servicio de reconocimiento de voz disponible.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            voiceCaptureActive = false
            Toast.makeText(context, "Android no autorizó el uso del micrófono.", Toast.LENGTH_LONG).show()
        }
    }

    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Auto-scroll to bottom of chat
    LaunchedEffect(messages.size, isGenerating) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Color definitions based on adaptive romantic vs friendship selections (Always Dulce 24 yo)
    val isRomantic = settings.userGender == "MASCULINO"
    val primaryThemeColor = if (isRomantic) Color(0xFFFF007F) else Color(0xFF00F3FF) // Neon Pink/Magenta vs Neon Cyan
    val assistantBubbleBg = Color(0xFF1D1433) // Space deep glass card
    val assistantName = "Dulce"

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isGenerating || isSpeaking) Color.Green else Color.Gray)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Dulce",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                            )
                            Text(
                                text = if (isSpeaking) "Hablando contigo..." else if (isGenerating) "Pensando..." else "En línea",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.clearChatHistory() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Limpiar conversación", tint = Color.White.copy(alpha = 0.8f))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        modifier = modifier.liquidGlassBackground(primaryThemeColor)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (voiceModeActive) {
                // VOICE MODE VIEW (Ambient glowing Orb canvas)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    // Radial background glow matching tailwind from-[#FFD8E4] to-transparent
                    val color1 = com.example.ui.theme.ArtisticSoftPink.copy(alpha = 0.5f)
                    val color2 = com.example.ui.theme.ArtisticSoftLavender.copy(alpha = 0.3f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(color1, color2, Color.Transparent),
                                radius = size.minDimension * 0.7f
                            )
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(androidx.compose.foundation.rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = when {
                                voiceCaptureActive -> "Escuchando… habla con Dulce"
                                isSpeaking -> "Dulce te está respondiendo…"
                                else -> "Pulsa y habla con DulceApp"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = com.example.ui.theme.ArtisticAccentPlum,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Gorgeous gradient-to-tr from-[#FFD8E4] to-[#E8DEF8] orb border card
                        val infiniteTransition = rememberInfiniteTransition(label = "orb")
                        val scale by infiniteTransition.animateFloat(
                            initialValue = 0.98f,
                            targetValue = if (isSpeaking || isGenerating) 1.05f else 1.01f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(800, easing = LinearOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "scale"
                        )

                        Surface(
                            shape = RoundedCornerShape(60.dp),
                            color = Color.Transparent,
                            border = androidx.compose.foundation.BorderStroke(4.dp, Color.White),
                            shadowElevation = 12.dp,
                            modifier = Modifier
                                .size(170.dp)
                                .clickable(enabled = !voiceCaptureActive && !isGenerating) { startVoiceCapture() }
                                .graphicsLayer(scaleX = scale, scaleY = scale)
                                .testTag("orb_voice_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                com.example.ui.theme.ArtisticSoftPink,
                                                com.example.ui.theme.ArtisticSoftLavender,
                                                com.example.ui.theme.ArtisticSoftPink
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "👱🏻‍♀️",
                                        fontSize = 54.sp
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    // Animated audio tick lines (flex volume layout equivalent)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val tickHeight1 = if (isSpeaking) 24.dp else 12.dp
                                        val tickHeight2 = if (isSpeaking) 12.dp else 18.dp
                                        val tickHeight3 = if (isSpeaking) 20.dp else 8.dp

                                        Box(modifier = Modifier.size(5.dp, tickHeight1).clip(RoundedCornerShape(3.dp)).background(primaryThemeColor))
                                        Box(modifier = Modifier.size(5.dp, tickHeight2).clip(RoundedCornerShape(3.dp)).background(primaryThemeColor))
                                        Box(modifier = Modifier.size(5.dp, tickHeight3).clip(RoundedCornerShape(3.dp)).background(primaryThemeColor))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Toca y habla",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Suggested Quote representation exactly as designed in HTML Mockup!
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.04f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, primaryThemeColor.copy(alpha = 0.3f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                text = if (voiceCaptureActive) {
                                    "Di tu pregunta cuando Android abra el reconocimiento de voz. Tu transcripción se enviará al chat para que Dulce te responda."
                                } else if (isSpeaking) {
                                    "Dulce está respondiendo con voz. Puedes volver a tocar el micrófono cuando termine."
                                } else {
                                    "Toca el círculo y habla. Puedes preguntar o pedir ayuda; Dulce usará la conversación normal para responder."
                                },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = Color.White.copy(alpha = 0.9f),
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 20.sp,
                                        textAlign = TextAlign.Center
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Shortcuts Grid as seen in mockup: Viajes, Editor AI, Agenda, Mensajes
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OpenShortcutButton(
                                    label = "Viajes",
                                    emoji = "✈️",
                                    onClick = { viewModel.sendMessage("Ayúdame con mi viaje a Cartagena") },
                                    themeColor = primaryThemeColor,
                                    modifier = Modifier.weight(1f).testTag("shortcut_btn_viajes")
                                )

                                OpenShortcutButton(
                                    label = "Editor AI",
                                    emoji = "🎬",
                                    onClick = { viewModel.sendMessage("Quiero usar el Editor de presets multimedia") },
                                    themeColor = primaryThemeColor,
                                    modifier = Modifier.weight(1f).testTag("shortcut_btn_editor")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OpenShortcutButton(
                                    label = "Agenda",
                                    emoji = "📅",
                                    onClick = { viewModel.sendMessage("Organiza mi agenda y alarmas") },
                                    themeColor = primaryThemeColor,
                                    modifier = Modifier.weight(1f).testTag("shortcut_btn_agenda")
                                )

                                OpenShortcutButton(
                                    label = "Mensajes",
                                    emoji = "💬",
                                    onClick = { viewModel.sendMessage("Escríbele un lindo mensaje a mis contactos") },
                                    themeColor = primaryThemeColor,
                                    modifier = Modifier.weight(1f).testTag("shortcut_btn_mensajes")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Text switcher button
                        TextButton(
                            onClick = { viewModel.setVoiceMode(false) },
                            colors = ButtonDefaults.textButtonColors(contentColor = primaryThemeColor)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Alternar a Modo Chat Escrito")
                            }
                        }
                    }
                }
            } else {
                // STANDARD CHAT VIEW
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (messages.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (isRomantic) Icons.Default.Favorite else Icons.Default.TagFaces,
                                contentDescription = null,
                                tint = primaryThemeColor.copy(alpha = 0.3f),
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Comienza a charlar con DulceApp!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Como tu asistente emotiva, puedes hablarme por voz o texto de lo que quieras. ¡Pregúntame sobre alarmas, viajes o notas!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(messages) { msg ->
                                MessageBubble(message = msg, primaryColor = primaryThemeColor, bubbleBg = assistantBubbleBg, assistantName = assistantName)
                            }

                            if (isGenerating) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(end = 64.dp)
                                    ) {
                                        Card(
                                            shape = RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp),
                                            colors = CardDefaults.cardColors(containerColor = assistantBubbleBg),
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = primaryThemeColor
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "Escribiendo respuesta dulce...",
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // BOTTOM TEXT INPUT FIELD
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(primaryThemeColor, cornerRadius = 26.dp, elevation = 16.dp),
                    color = Color.Transparent,
                    tonalElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Voice mode toggle quick button
                        IconButton(
                            onClick = { viewModel.setVoiceMode(true) },
                            colors = IconButtonDefaults.iconButtonColors(contentColor = primaryThemeColor)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "Modo con voz")
                        }

                        TextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text("Pregúntale algo a tu asistente...") },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_text_input")
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = {
                                if (textInput.isNotBlank()) {
                                    viewModel.sendMessage(textInput)
                                    textInput = ""
                                    focusManager.clearFocus()
                                }
                            },
                            enabled = textInput.isNotBlank() || isGenerating,
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (textInput.isNotBlank()) primaryThemeColor else Color.Transparent,
                                contentColor = if (textInput.isNotBlank()) Color.White else Color.Gray
                            ),
                            modifier = Modifier.testTag("chat_send_button")
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Enviar mensaje")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: MessageEntity,
    primaryColor: Color,
    bubbleBg: Color,
    assistantName: String
) {
    val isUser = message.sender == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Column(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .align(Alignment.Bottom)
            ) {
                // Assistant Letter avatar
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(primaryColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "D",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
        ) {
            Card(
                shape = if (isUser) {
                    RoundedCornerShape(16.dp, 16.dp, 0.dp, 16.dp)
                } else {
                    RoundedCornerShape(16.dp, 16.dp, 16.dp, 0.dp)
                },
                colors = CardDefaults.cardColors(
                    containerColor = if (isUser) primaryColor else bubbleBg.copy(alpha = 0.58f)
                ),
                border = if (!isUser) androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Brush.linearGradient(listOf(Color.White.copy(alpha = 0.30f), primaryColor.copy(alpha = 0.18f), Color.White.copy(alpha = 0.08f)))
                ) else null
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = message.content,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun OpenShortcutButton(
    label: String,
    emoji: String,
    onClick: () -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.04f),
            contentColor = Color.White
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, themeColor.copy(alpha = 0.3f)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        modifier = modifier
            .height(56.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(emoji, fontSize = 18.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        }
    }
}

