package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.AssistantViewModel
import com.example.ui.theme.liquidGlassBackground
import com.example.ui.theme.liquidGlassSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RelationshipMemoryScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    val memories by viewModel.memoryList.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val hasApiKey by viewModel.hasGeminiApiKey.collectAsStateWithLifecycle()

    val isRomantic = settings.userGender == "MASCULINO"
    val accentColor = if (isRomantic) Color(0xFFFF007F) else Color(0xFF00F3FF)
    val assistantName = "Dulce"

    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showApiKeyDialog by remember { mutableStateOf(false) }
    var newKey by remember { mutableStateOf("") }
    var newValue by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("preference") }

    val filteredMemories = remember(memories, searchQuery) {
        if (searchQuery.isBlank()) memories
        else memories.filter {
            it.key.contains(searchQuery, ignoreCase = true) ||
                    it.value.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .liquidGlassBackground(accentColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ─── RELATIONSHIP XP CARD ───
        item {
            RelationshipCard(settings, accentColor, assistantName)
        }

        // ─── AI CONFIGURATION CARD ───
        item {
            AiConfigurationCard(
                settings = settings,
                hasApiKey = hasApiKey,
                accentColor = accentColor,
                onSetApiKey = { showApiKeyDialog = true },
                onModeChange = { viewModel.updateAiMode(it) }
            )
        }

        // ─── VOICE SETTINGS ───
        item {
            VoiceSettingsCard(settings, accentColor, viewModel)
        }

        // ─── MEMORIES HEADER ───
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Memorias (${filteredMemories.size})",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("add_memory_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Añadir", fontSize = 12.sp)
                    }
                }
            }
        }

        // ─── SEARCH BAR ───
        item {
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar recuerdos...", color = Color.White.copy(alpha = 0.4f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = accentColor) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.05f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.05f),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedLeadingIconColor = accentColor,
                    unfocusedLeadingIconColor = Color.White.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("memory_search_input")
            )
        }

        // ─── MEMORY LIST ───
        if (filteredMemories.isEmpty()) {
            item {
                EmptyMemoryCard(accentColor)
            }
        } else {
            items(filteredMemories) { memory ->
                MemoryCard(memory, accentColor, onDelete = { viewModel.deleteMemory(memory.id) })
            }
        }
    }

    // ─── API KEY DIALOG ───
    if (showApiKeyDialog) {
        ApiKeyDialog(
            currentKey = "",
            accentColor = accentColor,
            onDismiss = { showApiKeyDialog = false },
            onConfirm = { key ->
                viewModel.updateGeminiApiKey(key)
                showApiKeyDialog = false
            },
            onTest = { key, onResult -> viewModel.testApiKey(key, onResult) }
        )
    }

    // ─── ADD MEMORY DIALOG ───
    if (showAddDialog) {
        AddMemoryDialog(
            accentColor = accentColor,
            onDismiss = { showAddDialog = false },
            onConfirm = { key, value, category ->
                viewModel.addMemory(key, value, category)
                showAddDialog = false
            }
        )
    }
}

// ──────────────────────────────────────────────────────
// RELATIONSHIP CARD
// ──────────────────────────────────────────────────────

@Composable
private fun RelationshipCard(
    settings: com.example.data.database.SettingEntity,
    accentColor: Color,
    assistantName: String
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = null,
        modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 20.dp, 10.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Nivel de Relación", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.6f))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(settings.relationLevel, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("Afinidad con $assistantName", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(12.dp))

            val xpMax = when (settings.relationLevel) {
                "Conocidos" -> 50
                "Amigos" -> 150
                "Cómplices" -> 350
                else -> 1000
            }
            val progressValue = (settings.xpPoints.toFloat() / xpMax).coerceAtMost(1.0f)

            LinearProgressIndicator(
                progress = { progressValue },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).testTag("affinity_progress"),
                color = accentColor,
                trackColor = accentColor.copy(alpha = 0.2f),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${settings.xpPoints} XP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accentColor)
                Text("Siguiente: $xpMax XP", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

// ──────────────────────────────────────────────────────
// AI CONFIGURATION CARD
// ──────────────────────────────────────────────────────

@Composable
private fun AiConfigurationCard(
    settings: com.example.data.database.SettingEntity,
    hasApiKey: Boolean,
    accentColor: Color,
    onSetApiKey: () -> Unit,
    onModeChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = null,
        modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 20.dp, 10.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(accentColor.copy(alpha = 0.2f), accentColor.copy(alpha = 0.05f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Motor de Inteligencia", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                        Text(
                            text = when (settings.aiMode) {
                                "AUTO" -> if (hasApiKey) "Gemini Flash (clave protegida)" else "Modo local (sin API key)"
                                "CLOUD" -> "Gemini Flash + Pro (nube)"
                                "LOCAL" -> "Solo modo local"
                                else -> "Configurado"
                            },
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f)
                )
            }

            // Expanded Configuration
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                    Spacer(modifier = Modifier.height(16.dp))

                    // Mode Selection
                    Text("Modo de Operación", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ModeChip(
                            label = "Automático",
                            description = "Adapta según disponibilidad",
                            isSelected = settings.aiMode == "AUTO",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { onModeChange("AUTO") }
                        )
                        ModeChip(
                            label = "Nube",
                            description = "Máxima inteligencia",
                            isSelected = settings.aiMode == "CLOUD",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { onModeChange("CLOUD") }
                        )
                        ModeChip(
                            label = "Local",
                            description = "Sin internet, básico",
                            isSelected = settings.aiMode == "LOCAL",
                            accentColor = accentColor,
                            modifier = Modifier.weight(1f),
                            onClick = { onModeChange("LOCAL") }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // API Key Section
                    Text("API Key de Gemini", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color.White.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Key status indicator
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (hasApiKey) Color(0xFF4CAF50) else Color(0xFFFF9800))
                        )
                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = if (hasApiKey) "Configurada y protegida" else "No configurada",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = onSetApiKey,
                            colors = ButtonDefaults.textButtonColors(contentColor = accentColor)
                        ) {
                            Text(if (hasApiKey) "Cambiar" else "Configurar", fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Info box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(accentColor.copy(alpha = 0.08f))
                            .border(1.dp, accentColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = accentColor, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("¿Cómo obtener tu API Key?", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "1. Ve a aistudio.google.com\n2. Crea una cuenta gratuita (no requiere tarjeta)\n3. En \"Get API Key\", crea una key\n4. Cópala y pégala aquí",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.5f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    description: String,
    isSelected: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f)
            )
            .border(
                1.dp,
                if (isSelected) accentColor.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.08f),
                RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) accentColor else Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 9.sp,
                color = Color.White.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ──────────────────────────────────────────────────────
// API KEY DIALOG
// ──────────────────────────────────────────────────────

@Composable
private fun ApiKeyDialog(
    currentKey: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    onTest: (String, (Boolean) -> Unit) -> Unit
) {
    var keyInput by remember { mutableStateOf(currentKey) }
    var isTesting by remember { mutableStateOf(false) }
    var testResult by remember { mutableStateOf<Boolean?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1D1433),
        title = {
            Text("API Key de Gemini", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
        },
        text = {
            Column {
                Text(
                    "Ingresa tu API Key de Google AI Studio para activar la inteligencia en la nube.",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it; testResult = null },
                    placeholder = { Text("AIzaSy...", color = Color.White.copy(alpha = 0.3f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = accentColor,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        cursorColor = accentColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Test button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = {
                            isTesting = true
                            onTest(keyInput) { result ->
                                testResult = result
                                isTesting = false
                            }
                        },
                        enabled = keyInput.isNotBlank() && !isTesting
                    ) {
                        if (isTesting) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = accentColor)
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text("Probar conexión", fontSize = 12.sp, color = accentColor)
                    }

                    testResult?.let { result ->
                        Text(
                            text = if (result) "✅ Válida" else "❌ Inválida",
                            fontSize = 12.sp,
                            color = if (result) Color(0xFF4CAF50) else Color(0xFFF44336)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(keyInput) },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Color.White.copy(alpha = 0.6f)) }
        }
    )
}

// ──────────────────────────────────────────────────────
// VOICE SETTINGS CARD
// ──────────────────────────────────────────────────────

@Composable
private fun VoiceSettingsCard(
    settings: com.example.data.database.SettingEntity,
    accentColor: Color,
    viewModel: AssistantViewModel
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = null,
        modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 20.dp, 10.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null, tint = accentColor)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voz de Dulce", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }
                Switch(
                    checked = settings.voiceEnabled,
                    onCheckedChange = { viewModel.updateVoiceConfig(settings.voiceSpeed, settings.voicePitch, it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = Color.White.copy(alpha = 0.1f)
                    ),
                    modifier = Modifier.testTag("voice_enabled_switch")
                )
            }

            if (settings.voiceEnabled) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Velocidad: ${String.format("%.1fx", settings.voiceSpeed)}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                Slider(
                    value = settings.voiceSpeed,
                    onValueChange = { viewModel.updateVoiceConfig(it, settings.voicePitch, settings.voiceEnabled) },
                    valueRange = 0.5f..1.8f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor, inactiveTrackColor = Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.testTag("voice_speed_slider")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Tono: ${String.format("%.1fx", settings.voicePitch)}", fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                Slider(
                    value = settings.voicePitch,
                    onValueChange = { viewModel.updateVoiceConfig(settings.voiceSpeed, it, settings.voiceEnabled) },
                    valueRange = 0.5f..1.8f,
                    colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor, inactiveTrackColor = Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.testTag("voice_pitch_slider")
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Voz desactivada. Solo respuestas escritas.", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}

// ──────────────────────────────────────────────────────
// MEMORY CARDS
// ──────────────────────────────────────────────────────

@Composable
private fun EmptyMemoryCard(accentColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 18.dp, 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = null
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CardMembership, contentDescription = null, tint = accentColor.copy(alpha = 0.4f), modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Aún no hay memorias", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Medium)
            Text("Dile algo como 'Mi cumple es el 15 de marzo' o agrégalo arriba.", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun MemoryCard(
    memory: com.example.data.database.MemoryEntity,
    accentColor: Color,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 18.dp, 8.dp).testTag("memory_card_${memory.id}"),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = null
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(accentColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(memory.category.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = accentColor)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(memory.key, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(memory.value, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
            }
            IconButton(onClick = onDelete, colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Red.copy(alpha = 0.8f))) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar")
            }
        }
    }
}

// ──────────────────────────────────────────────────────
// ADD MEMORY DIALOG
// ──────────────────────────────────────────────────────

@Composable
private fun AddMemoryDialog(
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("preference") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1D1433),
        title = { Text("Nueva Memoria", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("¿Qué recuerda? (ej. Comida)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = accentColor, unfocusedBorderColor = Color.White.copy(alpha = 0.2f), cursorColor = accentColor)
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Detalle (ej. Le encanta el sushi)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = accentColor, unfocusedBorderColor = Color.White.copy(alpha = 0.2f), cursorColor = accentColor)
                )
                Text("Categoría:", fontSize = 12.sp, color = Color.Gray)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("preference" to "Pref", "birthday" to "Cumple", "travel" to "Viaje", "general" to "General").forEach { (cat, label) ->
                        val active = category == cat
                        Button(
                            onClick = { category = cat },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) accentColor else Color.White.copy(alpha = 0.1f),
                                contentColor = if (active) Color.White else Color.White.copy(alpha = 0.6f)
                            ),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) { Text(label, fontSize = 10.sp) }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (key.isNotBlank() && value.isNotBlank()) onConfirm(key, value, category) },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor)
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = Color.White.copy(alpha = 0.6f)) } }
    )
}
