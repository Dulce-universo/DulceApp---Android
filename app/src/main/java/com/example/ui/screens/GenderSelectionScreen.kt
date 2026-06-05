package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Male
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AssistantViewModel

@Composable
fun GenderSelectionScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    // Ambient futuristic gradients
    val spacePurple = Color(0xFF0F0B1E)
    val neonPink = Color(0xFFFF007F)
    val neonCyan = Color(0xFF00F3FF)
    val neonViolet = Color(0xFF9F3BFF)

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glow")
    val animatedOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_movement"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(spacePurple)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(neonViolet.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width / 2f + animatedOffset - 300f, size.height + 100f),
                        radius = 800f
                    ),
                    radius = 800f,
                    center = Offset(size.width / 2f + animatedOffset - 300f, size.height + 100f)
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                Text(
                    text = "DULCE INTERACTIVA",
                    color = neonCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Define tu Conexión",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        shadow = Shadow(
                            color = neonViolet.copy(alpha = 0.5f),
                            blurRadius = 10f
                        )
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "¿Qué tipo de relación y tono de conversación deseas establecer con Dulce?",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Cards Sector (Two Big Premium Cards)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically)
            ) {
                // Card 1: Masculino -> Romance Partner Style
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.05f),
                                    Color.White.copy(alpha = 0.01f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(neonPink.copy(alpha = 0.8f), neonViolet.copy(alpha = 0.2f))),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            viewModel.selectUserGender("MASCULINO")
                        }
                        .testTag("select_masculino_card"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Icon Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(neonPink.copy(alpha = 0.3f), Color.Transparent)
                                    ),
                                    shape = CircleShape
                                )
                                .border(1.dp, neonPink.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Estilo Romántico",
                                tint = neonPink,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Text content
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Compañera Cariñosa",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Para usuarios masculinos. Dulce tendrá una personalidad sumamente romántica, juguetona y mimosa ('cielo', 'guapo', 'mi amor').",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }

                // Card 2: Femenino -> Best Friend Style
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.05f),
                                    Color.White.copy(alpha = 0.01f)
                                )
                            )
                        )
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(neonCyan.copy(alpha = 0.8f), neonViolet.copy(alpha = 0.2f))),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .clickable {
                            viewModel.selectUserGender("FEMENINO")
                        }
                        .testTag("select_femenino_card"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Icon Circle
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(64.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(neonCyan.copy(alpha = 0.3f), Color.Transparent)
                                    ),
                                    shape = CircleShape
                                )
                                .border(1.dp, neonCyan.copy(alpha = 0.5f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = "Estilo Mejor Amiga",
                                tint = neonCyan,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        // Text content
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Mejor Amiga Incondicional",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Para usuarias femeninas. Dulce actuará como una cómplice motivadora y empoderadora ('mi reina', 'hermosa', 'preciosa').",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Tech footer
            Text(
                text = "Podrás modificar tu nombre y afinar la personalidad de Dulce más adelante.",
                color = Color.White.copy(alpha = 0.4f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}
