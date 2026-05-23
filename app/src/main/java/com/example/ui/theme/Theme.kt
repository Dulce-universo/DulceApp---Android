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
    primary = ArtisticSoftPink,
    secondary = ArtisticAccentPlum,
    tertiary = ArtisticSoftLavender,
    background = Color(0xFF1C1318), // Rich dark slate plum background
    surface = Color(0xFF2E2028),
    onPrimary = Color(0xFF1C1318),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFFF9F0F4),
    onSurface = Color(0xFFF9F0F4),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ArtisticAccentPlum,
    secondary = ArtisticSoftLavender,
    tertiary = ArtisticSoftPink,
    background = ArtisticBackground,
    surface = ArtisticWhite,
    onPrimary = Color.White,
    onSecondary = ArtisticTextPrimary,
    onTertiary = ArtisticTextPrimary,
    onBackground = ArtisticTextPrimary,
    onSurface = ArtisticTextPrimary,
  )


@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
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
