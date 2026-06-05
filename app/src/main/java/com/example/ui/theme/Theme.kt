package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = ArtisticSoftPink, // Laser neon cyan (#00F3FF)
    secondary = ArtisticAccentPlum, // Electric neon magenta (#FF007F)
    tertiary = ArtisticSoftLavender, // Glowing electric purple (#9F3BFF)
    background = ArtisticBackground, // cosmic space background (#0F0B1E)
    surface = ArtisticSoftVioletBg, // deep space glass (#1D1433)
    onPrimary = Color(0xFF0F0B1E),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
  )

private val LightColorScheme = DarkColorScheme // Always default to the premium dark neon experience



@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+ (disabling by default to preserve premium theme)
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        try {
          if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } catch (t: Throwable) {
          if (darkTheme) DarkColorScheme else LightColorScheme
        }
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
