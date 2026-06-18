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
    primary = MinimalBluePrimaryDark,
    secondary = MinimalGoldSecondaryDark,
    tertiary = MinimalDeepBlueTertiaryDark,
    background = MinimalCleanBackgroundDark,
    surface = MinimalSurfaceDark,
    onPrimary = MinimalCleanBackgroundDark,
    onSecondary = MinimalCleanBackgroundDark,
    onTertiary = MinimalCleanBackgroundDark,
    onBackground = Color(0xFFE2E8F0),
    onSurface = Color(0xFFE2E8F0)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = MinimalBluePrimary,
    secondary = MinimalGoldSecondary,
    tertiary = MinimalDeepBlueTertiary,
    background = MinimalCleanBackground,
    surface = MinimalSurfaceWhite,
    onPrimary = MinimalSurfaceWhite,
    onSecondary = MinimalSurfaceWhite,
    onTertiary = MinimalSurfaceWhite,
    onBackground = MinimalDeepBlueTertiary,
    onSurface = MinimalDeepBlueTertiary
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disabling dynamic colors by default to preserve our customized Christian Blue & Gold brand identity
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
