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
    primary = PolishPrimary,
    secondary = PolishSecondary,
    tertiary = PolishTertiary,
    background = PolishDarkBackground,
    surface = PolishDarkSurface,
    surfaceVariant = PolishDarkSurfaceVariant,
    onPrimary = PolishOnDarkPrimary,
    onBackground = PolishOnDarkSurface,
    onSurface = PolishOnDarkSurface,
    onSurfaceVariant = PolishOnDarkMuted,
    outline = PolishBorderLight,
    outlineVariant = PolishBorderGreen,
    tertiaryContainer = Color(0xFF2E4D14),
    onTertiaryContainer = Color(0xFFE6F3D1),
    primaryContainer = Color(0xFF2E312B),
    onPrimaryContainer = Color(0xFFDDE6CD)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PolishPrimary,
    secondary = PolishSecondary,
    tertiary = PolishTertiary,
    background = PolishLightBackground,
    surface = PolishLightSurface,
    surfaceVariant = PolishLightSurfaceVariant,
    onPrimary = PolishOnLightPrimary,
    onBackground = PolishOnLightSurface,
    onSurface = PolishOnLightSurface,
    onSurfaceVariant = PolishOnLightMuted,
    outline = PolishBorderLight,
    outlineVariant = PolishBorderGreen,
    tertiaryContainer = PolishTertiary,
    onTertiaryContainer = Color(0xFF143B00),
    primaryContainer = PolishSecondary,
    onPrimaryContainer = Color(0xFF143B00)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+, disabled by default to preserve custom branding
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
