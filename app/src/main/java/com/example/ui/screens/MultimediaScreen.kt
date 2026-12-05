package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.AssistantViewModel
import com.example.ui.theme.liquidGlassBackground
import com.example.ui.theme.liquidGlassSurface

@Composable
fun MultimediaScreen(
    viewModel: AssistantViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settingsState.collectAsStateWithLifecycle()
    val isDulce = settings.assistantType == "DULCE"
    val accentColor = if (isDulce) Color(0xFFFF8A9F) else Color(0xFF00ADB5)

    // Filter selection states
    var selectedPhotoPreset by remember { mutableStateOf("NORMAL") }
    var brightnessSlider by remember { mutableStateOf(0.0f) } // -0.5 to 0.5
    var contrastSlider by remember { mutableStateOf(1.0f) } // 0.5 to 2.0

    // Video trimmer states
    var videoStartVal by remember { mutableFloatStateOf(2.0f) }
    var videoEndVal by remember { mutableFloatStateOf(12.0f) }

    // Tab state (0 for Photo, 1 for Video)
    var activeLabTab by remember { mutableIntStateOf(0) }

    // Color Matrix logic to apply custom image tint previews natively
    val previewColorMatrix = remember(selectedPhotoPreset, brightnessSlider) {
        val normalArray = floatArrayOf(
            1f, 0f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f, 0f,
            0f, 0f, 1f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        val bubblegumArray = floatArrayOf(
            1.2f, 0f, 0f, 0f, 20f,
            0f, 0.9f, 0f, 0f, 5f,
            0f, 0f, 1.1f, 0f, 15f,
            0f, 0f, 0f, 1f, 0f
        )
        val sunsetArray = floatArrayOf(
            1.3f, 0f, 0f, 0f, 30f,
            0f, 1.0f, 0f, 0f, 10f,
            0f, 0f, 0.7f, 0f, -10f,
            0f, 0f, 0f, 1f, 0f
        )
        val vintageArray = floatArrayOf(
            0.95f, 0f, 0f, 0f, 15f,
            0f, 0.85f, 0f, 0f, 10f,
            0f, 0f, 0.70f, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
        val cyberpunkArray = floatArrayOf(
            0.8f, 0f, 0.2f, 0f, -50f,
            0f, 1.2f, 0f, 0f, 15f,
            0.3f, 0f, 1.3f, 0f, 40f,
            0f, 0f, 0f, 1f, 0f
        )

        val array = when (selectedPhotoPreset) {
            "BUBBLEGUM" -> bubblegumArray.clone()
            "SUNSET" -> sunsetArray.clone()
            "VINTAGE" -> vintageArray.clone()
            "CYBERPUNK" -> cyberpunkArray.clone()
            else -> normalArray.clone()
        }

        // Apply brightness offset translation
        val brightnessAdd = brightnessSlider * 150f
        array[4] += brightnessAdd
        array[9] += brightnessAdd
        array[14] += brightnessAdd

        ColorMatrix(array)
    }

    // FFmpeg synthetic command calculation
    val ffmpegCommandText = remember(activeLabTab, selectedPhotoPreset, brightnessSlider, contrastSlider, videoStartVal, videoEndVal) {
        if (activeLabTab == 0) {
            // Photo FFmpeg Command construction
            val filtersList = mutableListOf<String>()
            if (brightnessSlider != 0f) filtersList.add("brightness=${"%.2f".format(brightnessSlider)}")
            if (contrastSlider != 1.0f) filtersList.add("contrast=${"%.2f".format(contrastSlider)}")
            
            val presetFilters = when (selectedPhotoPreset) {
                "BUBBLEGUM" -> "eq=saturation=1.40:contrast=1.10:brightness=0.08"
                "SUNSET" -> "eq=saturation=1.10:contrast=1.15,colorchannelmixer=rr=1.3:gg=1.0:bb=0.7"
                "VINTAGE" -> "eq=saturation=0.60:contrast=0.90,colorchannelmixer=rr=0.95:gg=0.85:bb=0.70"
                "CYBERPUNK" -> "eq=saturation=1.50,colormatrix=bt709toycgco"
                else -> ""
            }
            if (presetFilters.isNotEmpty()) filtersList.add(presetFilters)

            val vfArg = if (filtersList.isNotEmpty()) "-vf \"${filtersList.joinToString(",")}\"" else "-vf \"copy\""
            "ffmpeg -i input_photo.jpg $vfArg output_edited.jpg"
        } else {
            // Video FFmpeg Command construction
            val startStr = "00:00:%02d".format(videoStartVal.toInt())
            val endStr = "00:00:%02d".format(videoEndVal.toInt())
            "ffmpeg -ss $startStr -i input_video.mp4 -to $endStr -vf \"scale=1280:720\" -c:v libx264 -crf 22 -c:a copy output_trimmed.mp4"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .liquidGlassBackground(accentColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Lab Selection header
        TabRow(
            selectedTabIndex = activeLabTab,
            containerColor = Color.Transparent,
            contentColor = accentColor,
            modifier = Modifier.fillMaxWidth().testTag("multimedia_tabs")
        ) {
            Tab(
                selected = activeLabTab == 0,
                onClick = { activeLabTab = 0 },
                text = { Text("Laboratorio Foto", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                icon = { Icon(Icons.Default.Photo, contentDescription = null) }
            )
            Tab(
                selected = activeLabTab == 1,
                onClick = { activeLabTab = 1 },
                text = { Text("Recorte Video", fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                icon = { Icon(Icons.Default.VideoCall, contentDescription = null) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (activeLabTab == 0) {
            // PHOTO LAB PANEL
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = null,
                modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 20.dp, 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Previsualización de Imagen Filtros",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    // Unified local avatar image vector (We use standard icon styled nicely inside a box so it represents a lovely mockup view)
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            imageVector = Icons.Default.Face,
                            contentDescription = "Foto Avatar",
                            colorFilter = ColorFilter.colorMatrix(previewColorMatrix),
                            modifier = Modifier.size(110.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Preset buttons
                    Text(
                        text = "Efectos Inteligentes de Dulce",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("NORMAL", "BUBBLEGUM", "SUNSET", "VINTAGE", "CYBERPUNK").forEach { pName ->
                            val selected = selectedPhotoPreset == pName
                            Button(
                                onClick = { selectedPhotoPreset = pName },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (selected) accentColor else MaterialTheme.colorScheme.surface,
                                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).testTag("preset_$pName")
                            ) {
                                Text(
                                    text = when (pName) {
                                        "BUBBLEGUM" -> "Chicle"
                                        "SUNSET" -> "Sunset"
                                        "VINTAGE" -> "Vintage"
                                        "CYBERPUNK" -> "Cyber"
                                        else -> "Original"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Slider settings
                    Text(
                        text = "Brillo: ${"%.2f".format(brightnessSlider)}",
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Slider(
                        value = brightnessSlider,
                        onValueChange = { brightnessSlider = it },
                        valueRange = -0.5f..0.5f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                        modifier = Modifier.testTag("brightness_slider")
                    )

                    Text(
                        text = "Contraste: ${"%.2f".format(contrastSlider)}",
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Slider(
                        value = contrastSlider,
                        onValueChange = { contrastSlider = it },
                        valueRange = 0.5f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                        modifier = Modifier.testTag("contrast_slider")
                    )
                }
            }
        } else {
            // VIDEO LAB PANEL
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = null,
                modifier = Modifier.fillMaxWidth().liquidGlassSurface(accentColor, 20.dp, 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Trímer de Video DulceApp Clip",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    )

                    // Video clip dummy frame list representation
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MovieFilter, contentDescription = null, tint = Color.LightGray)
                            Text(
                                text = "[ Trim: ${videoStartVal.toInt()}s - ${videoEndVal.toInt()}s ]",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color.LightGray)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Segundo Inicio: ${videoStartVal.toInt()} segundos",
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Slider(
                        value = videoStartVal,
                        onValueChange = { videoStartVal = it.coerceAtMost(videoEndVal - 1.0f) },
                        valueRange = 0.0f..30.0f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                        modifier = Modifier.testTag("video_start_slider")
                    )

                    Text(
                        text = "Segundo Fin: ${videoEndVal.toInt()} segundos",
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Slider(
                        value = videoEndVal,
                        onValueChange = { videoEndVal = it.coerceAtLeast(videoStartVal + 1.0f) },
                        valueRange = 0.0f..30.0f,
                        colors = SliderDefaults.colors(thumbColor = accentColor, activeTrackColor = accentColor),
                        modifier = Modifier.testTag("video_end_slider")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // FFmpeg generated compilation output terminal! (Real engineering realism)
        Text(
            text = "Comando FFmpeg Autogenerado",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 8.dp
        ) {
            Box(
                modifier = Modifier
                    .background(Color(0xFF2C2C2C))
                    .padding(14.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CMD TERMINAL",
                            fontSize = 10.sp,
                            color = Color.LightGray,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color.Green)
                        )
                    }

                    Text(
                        text = ffmpegCommandText,
                        color = Color(0xFFA6E22E), // Classic terminal green/yellow text
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
