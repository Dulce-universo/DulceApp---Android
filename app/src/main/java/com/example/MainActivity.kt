package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DeviceSimulatorScreen
import com.example.ui.screens.MultimediaScreen
import com.example.ui.screens.RelationshipMemoryScreen
import com.example.ui.theme.MyApplicationTheme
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

    val isDulce = settings.assistantType == "DULCE"
    val accentColor = if (isDulce) Color(0xFFFF8A9F) else Color(0xFF00ADB5)
    val assistantName = if (isDulce) "Dulce" else "Diego"

    Scaffold(
        bottomBar = {
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                tonalElevation = 8.dp,
                shadowElevation = 16.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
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
                            indicatorColor = if (isDulce) com.example.ui.theme.ArtisticAccentPlum else Color(0xFF3F51B5)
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
                            indicatorColor = if (isDulce) com.example.ui.theme.ArtisticAccentPlum else Color(0xFF3F51B5)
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
                            indicatorColor = if (isDulce) com.example.ui.theme.ArtisticAccentPlum else Color(0xFF3F51B5)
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
                            indicatorColor = if (isDulce) com.example.ui.theme.ArtisticAccentPlum else Color(0xFF3F51B5)
                        )
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // BEAUTIFUL ARTISTIC FLAIR HEADER
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.background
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
                            val userName = if (settings.userName.isNotBlank()) settings.userName else "Alex"
                            Text(
                                text = "BUEN DÍA, $userName".uppercase(),
                                modifier = Modifier.testTag("user_greeting_tag"),
                                style = com.example.ui.theme.ArtisticLabelStyle,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isDulce) "DulceApp" else "DiegoApp",
                                style = com.example.ui.theme.ArtisticTitleStyle,
                            )
                        }
                        
                        Surface(
                            modifier = Modifier.size(46.dp),
                            shape = CircleShape,
                            color = com.example.ui.theme.ArtisticSoftPink,
                            border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "✨", 
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(com.example.ui.theme.ArtisticSoftVioletBg)
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDulce) com.example.ui.theme.ArtisticAccentPlum else Color.Transparent)
                                .clickable { viewModel.selectAssistant("DULCE") }
                                .padding(vertical = 8.dp)
                                .testTag("select_dulce_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Female,
                                    contentDescription = null,
                                    tint = if (isDulce) Color.White else com.example.ui.theme.ArtisticTextPrimary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Dulce",
                                    color = if (isDulce) Color.White else com.example.ui.theme.ArtisticTextPrimary.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (!isDulce) Color(0xFF3F51B5) else Color.Transparent)
                                .clickable { viewModel.selectAssistant("DIEGO") }
                                .padding(vertical = 8.dp)
                                .testTag("select_diego_toggle"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Male,
                                    contentDescription = null,
                                    tint = if (!isDulce) Color.White else com.example.ui.theme.ArtisticTextPrimary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Diego",
                                    color = if (!isDulce) Color.White else com.example.ui.theme.ArtisticTextPrimary.copy(alpha = 0.8f),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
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
