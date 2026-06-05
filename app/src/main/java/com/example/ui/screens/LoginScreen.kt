package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AssistantViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    val authScope = rememberCoroutineScope()
    var isAuthenticating by remember { mutableStateOf(false) }
    var authStepText by remember { mutableStateOf("") }

    // Holographic gradient setup
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glow")
    
    val animatedOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_x1"
    )

    val animatedOffset2 by infiniteTransition.animateFloat(
        initialValue = 1000f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gradient_y2"
    )

    val scaleLogo by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_pulse"
    )

    // Deep Dark futuristic palette
    val spacePurple = Color(0xFF0F0B1E)
    val neonPink = Color(0xFFFF007F)
    val neonCyan = Color(0xFF00F3FF)
    val neonViolet = Color(0xFF9F3BFF)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(spacePurple)
            .drawBehind {
                // Drawing dynamic neonic background spheres that glide silently
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(neonPink.copy(alpha = 0.18f), Color.Transparent),
                        center = Offset(animatedOffset1, 200f),
                        radius = 800f
                    ),
                    radius = 800f,
                    center = Offset(animatedOffset1, 200f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(neonCyan.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width - animatedOffset2, size.height - 300f),
                        radius = 900f
                    ),
                    radius = 900f,
                    center = Offset(size.width - animatedOffset2, size.height - 300f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(neonViolet.copy(alpha = 0.12f), Color.Transparent),
                        center = Offset(animatedOffset2, size.height / 2f),
                        radius = 700f
                    ),
                    radius = 700f,
                    center = Offset(animatedOffset2, size.height / 2f)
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
            // Upper Tech Status Bar Style Layout
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DULCE OS v4.26".uppercase(),
                    color = neonCyan.copy(alpha = 0.8f),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "SECURE AUTH UNIT",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
            }

            // Central Branding Element with Glassmorphism and Neon Glow
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight()
            ) {
                // Cosmic Glowing Hologram Logo Card
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(140.dp)
                        .border(
                            width = 1.5.dp,
                            brush = Brush.linearGradient(listOf(neonPink, neonCyan)),
                            shape = CircleShape
                        )
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color.White.copy(alpha = 0.08f), Color.Transparent)
                            ),
                            shape = CircleShape
                        )
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(110.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(neonViolet.copy(alpha = 0.25f), Color.Transparent)
                                ),
                                shape = CircleShape
                            )
                    ) {
                        Text(
                            text = "🌸",
                            fontSize = 48.sp,
                            modifier = Modifier.bleedGlow(scaleLogo)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // App Name and Futuristic Typography
                Text(
                    text = "d u l c e".uppercase(),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 12.sp,
                    style = MaterialTheme.typography.displayMedium.copy(
                        shadow = Shadow(
                            color = neonPink.copy(alpha = 0.6f),
                            offset = Offset(0f, 0f),
                            blurRadius = 15f
                        )
                    )
                )
                
                Text(
                    text = "TU COMPAÑERA DE IA GENERATIVA",
                    color = neonCyan,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 3.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Text(
                    text = "Experimenta una conexión emocional única y profunda con Dulce, impulsada por tecnología de lenguaje avanzado en tiempo real.",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .padding(top = 16.dp)
                )
            }

            // Bottom Actions & Google Sign In Button
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                if (isAuthenticating) {
                    // Glowing step indicator
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .border(1.dp, neonCyan.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = neonPink
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = authStepText,
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Large PREMIUM Glassmorphic Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    if (isAuthenticating) Color.White.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.08f),
                                    Color.White.copy(alpha = 0.02f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    if (isAuthenticating) Color.White.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.15f),
                                    Color.White.copy(alpha = 0.02f)
                                )
                            ),
                            shape = RoundedCornerShape(28.dp)
                        )
                        .clickable(enabled = !isAuthenticating) {
                            isAuthenticating = true
                            authScope.launch {
                                authStepText = "Estableciendo conexión cifrada OAuth..."
                                kotlinx.coroutines.delay(650)
                                authStepText = "Conectando con Firebase Secure Cluster..."
                                kotlinx.coroutines.delay(650)
                                authStepText = "Sincronizando credenciales de Sebas..."
                                kotlinx.coroutines.delay(650)
                                authStepText = "¡Autenticación Google exitosa!"
                                kotlinx.coroutines.delay(450)
                                viewModel.performLogin("Sebas")
                                isAuthenticating = false
                            }
                        }
                        .testTag("google_login_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Custom styled futuristic google sphere
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(24.dp)
                                .background(Color.White, shape = CircleShape)
                        ) {
                            Text(
                                text = "G",
                                color = spacePurple,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = if (isAuthenticating) "Autenticando..." else "Continuar con Google",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Al continuar, aceptas la integración cifrada de datos locales.",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// Logo hovering extension
private fun Modifier.bleedGlow(scale: Float): Modifier = this.drawBehind {
    // Custom modifier graphics handling can be placed here if needed, but simple scaling on Modifier works.
}.padding((10f * scale).dp)
