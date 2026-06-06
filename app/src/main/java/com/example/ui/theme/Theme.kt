package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = AppleBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5F1FF),
    onPrimaryContainer = Color(0xFF001A33),
    secondary = ApplePurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0EFFF),
    onSecondaryContainer = Color(0xFF1B194B),
    tertiary = AppleGreen,
    onTertiary = Color.White,
    background = SoftBackground,
    onBackground = Color(0xFF1C1C1E),
    surface = SoftSurface,
    onSurface = Color(0xFF1C1C1E),
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = Color(0xFF3A3A3C)
)

private val DarkColorScheme = darkColorScheme(
    primary = AppleBlueDark,
    onPrimary = Color(0xFF001A33),
    primaryContainer = Color(0xFF1C2C3E),
    onPrimaryContainer = Color(0xFFE5F1FF),
    secondary = ApplePurpleDark,
    onSecondary = Color(0xFF1B194B),
    secondaryContainer = Color(0xFF27213E),
    onSecondaryContainer = Color(0xFFF0EFFF),
    tertiary = AppleGreenDark,
    onTertiary = Color(0xFF0E3A1A),
    background = VelvetBackground,
    onBackground = Color(0xFFF2F2F7),
    surface = VelvetSurface,
    onSurface = Color(0xFFF2F2F7),
    surfaceVariant = VelvetSurfaceVariant,
    onSurfaceVariant = Color(0xFF8E8E93)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disabling dynamic colors by default so our elegant hand-crafted palette is displayed
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
