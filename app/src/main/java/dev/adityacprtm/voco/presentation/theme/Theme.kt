package dev.adityacprtm.voco.presentation.theme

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

private val VocoDarkColors = darkColorScheme(
    primary = Color(0xFF6EE7B7),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF0F3D2E),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFFA7C4B8),
    onSecondary = Color(0xFF163228),
    secondaryContainer = Color(0xFF1E2B26),
    onSecondaryContainer = Color(0xFFD7EBE2),
    background = Color(0xFF0B100E),
    onBackground = Color(0xFFE6EEE9),
    surface = Color(0xFF0B100E),
    onSurface = Color(0xFFE6EEE9),
    surfaceVariant = Color(0xFF17201C),
    onSurfaceVariant = Color(0xFF9FB2A9),
    outlineVariant = Color(0xFF283630)
)

private val VocoLightColors = lightColorScheme(
    primary = Color(0xFF006C4C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF002114),
    secondary = Color(0xFF4C6358),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2F1EA),
    onSecondaryContainer = Color(0xFF0E231A),
    background = Color(0xFFF6FBF7),
    onBackground = Color(0xFF141D18),
    surface = Color(0xFFF6FBF7),
    onSurface = Color(0xFF141D18),
    surfaceVariant = Color(0xFFE8F1EC),
    onSurfaceVariant = Color(0xFF42524A),
    outlineVariant = Color(0xFFC9D8D0)
)

@Composable
fun VocoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> VocoDarkColors
        else -> VocoLightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
