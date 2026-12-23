package com.lumel.app.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFB9D7C7),
    onPrimary = Color(0xFF173B2B),
    secondary = Color(0xFFE4C37A),
    onSecondary = Color(0xFF3D2E0B),
    tertiary = Color(0xFFD9B7CE),
    background = Color(0xFF151C18),
    onBackground = Color(0xFFE9E5D9),
    surface = Color(0xFF202923),
    onSurface = Color(0xFFE9E5D9),
    surfaceVariant = Color(0xFF303B33),
    onSurfaceVariant = Color(0xFFC2C9C0)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF315A48),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5E9DA),
    onPrimaryContainer = Color(0xFF153B2A),
    secondary = Color(0xFF9B7227),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2E2B8),
    onSecondaryContainer = Color(0xFF37280A),
    tertiary = Color(0xFF80566F),
    background = Color(0xFFF5F2E9),
    onBackground = Color(0xFF252A25),
    surface = Color(0xFFFFFDF8),
    onSurface = Color(0xFF252A25),
    surfaceVariant = Color(0xFFE9E7DC),
    onSurfaceVariant = Color(0xFF5C625B),
    outline = Color(0xFF858B81)
)

@Composable
fun LuMeLTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
