package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DeviceSimulatorScreen
import com.example.ui.screens.MultimediaScreen
import com.example.ui.screens.RelationshipMemoryScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.GenderSelectionScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.liquidGlassBackground
import com.example.ui.theme.liquidGlassSurface
import com.example.ui.viewmodel.AssistantViewModel

class MainActivity : ComponentActivity() {

    private val assistantViewModel: AssistantViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppContainer(viewModel = assistantViewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppContainer(viewModel: AssistantViewModel) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf("chat") }

    // Onboarding Router Flow
    if (!settings.isLoggedIn) {
        LoginScreen(viewModel = viewModel)
    } else if (settings.userGender.isEmpty()) {
        GenderSelectionScreen(viewModel = viewModel)
    } else {
        val isRomantic = settings.userGender == "MASCULINO"
        val accentColor = if (isRomantic) Color(0xFFFF007F) else Color(0xFF00F3FF)
        val subtitleMode = if (isRomantic) "Tu Dulce Compañera 💖" else "Tu Mejor Amiga 🎀"

        Scaffold(
            bottomBar = {
                Surface(
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp,
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, cornerRadius = 30.dp, elevation = 18.dp)
                ) {
                    NavigationBar(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_navigation_bar"),
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = Color.Transparent
                    ) {
                        NavigationBarItem(
                            selected = currentTab == "chat",
                            onClick = { currentTab = "chat" },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "chat") Icons.Filled.Chat else Icons.Outlined.Chat,
                                    contentDescription = "Pantalla de chat y voz"
                                )
                            },
                            label = { Text("Voz/Chat", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            modifier = Modifier.testTag("nav_chat_tab"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = com.example.ui.theme.ArtisticWhite,
                                selectedTextColor = com.example.ui.theme.ArtisticAccentPlum,
                                indicatorColor = com.example.ui.theme.ArtisticAccentPlum
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == "simulator",
                            onClick = { currentTab = "simulator" },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "simulator") Icons.Filled.Terminal else Icons.Outlined.Terminal,
                                    contentDescription = "Pantalla de simulaciones de accesibilidad"
                                )
                            },
                            label = { Text("Agente iOS/And", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            modifier = Modifier.testTag("nav_simulator_tab"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = com.example.ui.theme.ArtisticWhite,
                                selectedTextColor = com.example.ui.theme.ArtisticAccentPlum,
                                indicatorColor = com.example.ui.theme.ArtisticAccentPlum
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == "multimedia",
                            onClick = { currentTab = "multimedia" },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "multimedia") Icons.Filled.VideoLibrary else Icons.Outlined.VideoLibrary,
                                    contentDescription = "Laboratorio multimedia y FFmpeg"
                                )
                            },
                            label = { Text("Multimedia", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            modifier = Modifier.testTag("nav_multimedia_tab"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = com.example.ui.theme.ArtisticWhite,
                                selectedTextColor = com.example.ui.theme.ArtisticAccentPlum,
                                indicatorColor = com.example.ui.theme.ArtisticAccentPlum
                            )
                        )

                        NavigationBarItem(
                            selected = currentTab == "memories",
                            onClick = { currentTab = "memories" },
                            icon = {
                                Icon(
                                    imageVector = if (currentTab == "memories") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Perfiles, memorias y afinidad"
                                )
                            },
                            label = { Text("Aura/Memo", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                            modifier = Modifier.testTag("nav_memories_tab"),
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = com.example.ui.theme.ArtisticWhite,
                                selectedTextColor = com.example.ui.theme.ArtisticAccentPlum,
                                indicatorColor = com.example.ui.theme.ArtisticAccentPlum
                            )
                        )
                    }
                }
            },
            containerColor = Color.Transparent,
            modifier = Modifier.fillMaxSize().liquidGlassBackground(accentColor)
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // PREMIUM RETRO-FUTURISTIC HEADER
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.Transparent
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                val userName = if (settings.userName.isNotBlank()) settings.userName else "Sebas"
                                Text(
                                    text = "CONECTADO COMO $userName".uppercase(),
                                    modifier = Modifier.testTag("user_greeting_tag"),
                                    style = com.example.ui.theme.ArtisticLabelStyle.copy(color = accentColor),
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "DulceApp",
                                        style = com.example.ui.theme.ArtisticTitleStyle.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Light,
                                            fontFamily = FontFamily.SansSerif
                                        ),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(accentColor.copy(alpha = 0.15f))
                                            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (isRomantic) "Romantic ❤️" else "Amistad ⚡",
                                            color = accentColor,
                                            fontSize = 9.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            
                            // Logout button styled as an elegant Glass Circle
                            Surface(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clickable { viewModel.performLogout() }
                                    .liquidGlassSurface(accentColor, cornerRadius = 24.dp, elevation = 8.dp)
                                    .testTag("logout_button_tag"),
                                shape = CircleShape,
                                color = Color.Transparent,
                                border = null,
                                shadowElevation = 0.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Logout,
                                        contentDescription = "Cerrar sesión",
                                        tint = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Futuristic Status Bar showing Level & XP points
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .liquidGlassSurface(accentColor, cornerRadius = 18.dp, elevation = 8.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "NIVEL DE AFINIDAD: ${settings.relationLevel.uppercase()}",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = subtitleMode,
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 10.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${settings.xpPoints} XP",
                                    color = accentColor,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // PRIMARY ACTIVE TAB DISPATCHER
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    when (currentTab) {
                        "chat" -> ChatScreen(viewModel = viewModel)
                        "simulator" -> DeviceSimulatorScreen(viewModel = viewModel)
                        "multimedia" -> MultimediaScreen(viewModel = viewModel)
                        "memories" -> RelationshipMemoryScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
