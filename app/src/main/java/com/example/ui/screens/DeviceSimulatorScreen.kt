package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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

@Composable
fun DeviceSimulatorScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.agentSimulationLogs.collectAsStateWithLifecycle()
    val isSimulating by viewModel.isSimulatingAgent.collectAsStateWithLifecycle()
    val currentTask by viewModel.currentSimulatedTask.collectAsStateWithLifecycle()
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()

    val isDulce = settings.assistantType == "DULCE"
    val accentColor = if (isDulce) Color(0xFFFF8A9F) else Color(0xFF00ADB5)

    Column(
        modifier = modifier
            .fillMaxSize()
            .liquidGlassBackground(accentColor)
            .padding(16.dp)
    ) {
        // Dashboard Title
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            border = null,
            modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 18.dp, 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Transform,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "DulceAgent Engine v3.1",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Simulador Autónomo de Servicios de Accesibilidad",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Actions Presets
        Text(
            text = "Acciones Autónomas Disponibles",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { viewModel.startAgentSimulation("MESSAGING") },
                enabled = !isSimulating,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("agent_whatsapp_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.ChatBubble, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("WhatsApp", fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = { viewModel.startAgentSimulation("NOTIFICATIONS") },
                enabled = !isSimulating,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("agent_notify_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Historial Notis", fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = { viewModel.startAgentSimulation("ALARM") },
                enabled = !isSimulating,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("agent_alarm_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Crear Alarma", fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = { viewModel.startAgentSimulation("COMMUNITY") },
                enabled = !isSimulating,
                colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .testTag("agent_travel_btn"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Plan Cartagena", fontSize = 10.sp, lineHeight = 12.sp, maxLines = 2, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // System Log Terminal Panel
        Text(
            text = "Terminal de Ejecución del Agente",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E1E1E))
                .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp))
                .padding(12.dp)
        ) {
            if (logs.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Listo para iniciar proceso",
                        color = Color.LightGray,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Selecciona una acción autónoma arriba para ver el bucle de razonamiento de accesibilidad.",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isSimulating) Color.Green else Color.Yellow)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Proceso: $currentTask - " + (if (isSimulating) "EJECUTANDO ACCESIBILIDAD" else "TERMINADO"),
                                color = if (isSimulating) Color(0xFF4CAF50) else Color(0xFFFFC107),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    items(logs) { log ->
                        Row(verticalAlignment = Alignment.Top) {
                            Text(
                                text = "> ",
                                color = accentColor,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = log,
                                color = if (log.contains("✅") || log.contains("ÉXITO")) Color(0xFF8BC34A) else if (log.contains("🤖") || log.contains("🔑")) Color(0xFF00BCD4) else Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
