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

private val DarkColorScheme =
  darkColorScheme(
    primary = ProfPolishPrimary,
    onPrimary = ProfPolishOnPrimary,
    primaryContainer = ProfPolishPrimaryContainer,
    onPrimaryContainer = ProfPolishOnPrimaryContainer,
    secondary = ProfPolishSecondary,
    onSecondary = ProfPolishOnSecondary,
    secondaryContainer = ProfPolishSecondaryContainer,
    onSecondaryContainer = ProfPolishOnSecondaryContainer,
    background = ProfPolishBackground,
    surface = ProfPolishSurface,
    onBackground = ProfPolishOnSurface,
    onSurface = ProfPolishOnSurface,
    surfaceVariant = ProfPolishSurfaceVariant,
    onSurfaceVariant = ProfPolishOnSurfaceVariant,
    outline = ProfPolishOutline,
    error = ProfPolishError,
    errorContainer = ProfPolishErrorContainer,
    onErrorContainer = ProfPolishOnErrorContainer
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ProfPolishPrimary,
    onPrimary = ProfPolishOnPrimary,
    primaryContainer = ProfPolishPrimaryContainer,
    onPrimaryContainer = ProfPolishOnPrimaryContainer,
    secondary = ProfPolishSecondary,
    onSecondary = ProfPolishOnSecondary,
    secondaryContainer = ProfPolishSecondaryContainer,
    onSecondaryContainer = ProfPolishOnSecondaryContainer,
    background = ProfPolishBackground,
    surface = ProfPolishSurface,
    onBackground = ProfPolishOnSurface,
    onSurface = ProfPolishOnSurface,
    surfaceVariant = ProfPolishSurfaceVariant,
    onSurfaceVariant = ProfPolishOnSurfaceVariant,
    outline = ProfPolishOutline,
    error = ProfPolishError,
    errorContainer = ProfPolishErrorContainer,
    onErrorContainer = ProfPolishOnErrorContainer
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set to false by default so the highly polished custom palette is systematically applied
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
