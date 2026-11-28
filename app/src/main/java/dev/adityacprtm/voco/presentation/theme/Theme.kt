package dev.adityacprtm.voco.presentation.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class VocoExtendedColors(
    val heroStart: Color,
    val heroEnd: Color,
    val heroBorder: Color,
    val heroPillBackground: Color,
    val heroOnSurface: Color,
    val heroOnSurfaceMuted: Color,
    val heroAccent: Color,
    val cardBorder: Color,
    val rowDivider: Color,
    val nextRowHighlight: Color,
    val iconBadgeBackground: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val warningBorder: Color
)

private val VocoDarkExtendedColors = VocoExtendedColors(
    heroStart = Color(0xFF0E3427),
    heroEnd = Color(0xFF091B15),
    heroBorder = Color(0xFF1E4A3A),
    heroPillBackground = Color(0xFF153429),
    heroOnSurface = Color(0xFFEDF5F0),
    heroOnSurfaceMuted = Color(0xFF9BB6A9),
    heroAccent = Color(0xFF6EE7B7),
    cardBorder = Color(0xFF202E28),
    rowDivider = Color(0xFF1B2621),
    nextRowHighlight = Color(0xFF112921),
    iconBadgeBackground = Color(0xFF162721),
    warningContainer = Color(0xFF241B0E),
    onWarningContainer = Color(0xFFFCD34D),
    warningBorder = Color(0xFF563B16)
)

private val VocoLightExtendedColors = VocoExtendedColors(
    heroStart = Color(0xFFE1F5EC),
    heroEnd = Color(0xFFD0ECDF),
    heroBorder = Color(0xFFA7DBC5),
    heroPillBackground = Color(0xFFC2E7D7),
    heroOnSurface = Color(0xFF07251A),
    heroOnSurfaceMuted = Color(0xFF36594B),
    heroAccent = Color(0xFF006C4C),
    cardBorder = Color(0xFFD9E5DF),
    rowDivider = Color(0xFFE6EFEA),
    nextRowHighlight = Color(0xFFE5F6EE),
    iconBadgeBackground = Color(0xFFE5F2EC),
    warningContainer = Color(0xFFFEF3C7),
    onWarningContainer = Color(0xFF78350F),
    warningBorder = Color(0xFFEAB308)
)

val LocalVocoColors = staticCompositionLocalOf { VocoDarkExtendedColors }

object VocoThemeTokens {
    val colors: VocoExtendedColors
        @Composable get() = LocalVocoColors.current
}

private val VocoDarkColors = darkColorScheme(
    primary = Color(0xFF6EE7B7),
    onPrimary = Color(0xFF042419),
    primaryContainer = Color(0xFF0F3D2E),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF9FB9AE),
    onSecondary = Color(0xFF122B22),
    secondaryContainer = Color(0xFF192621),
    onSecondaryContainer = Color(0xFFD8EBE3),
    background = Color(0xFF080D0B),
    onBackground = Color(0xFFEDF5F0),
    surface = Color(0xFF101714),
    onSurface = Color(0xFFEDF5F0),
    surfaceVariant = Color(0xFF16201C),
    onSurfaceVariant = Color(0xFF8FA59B),
    outline = Color(0xFF2B3D35),
    outlineVariant = Color(0xFF1E2B25),
    error = Color(0xFFF87171),
    onError = Color(0xFF3F0D0D),
    errorContainer = Color(0xFF3B1515),
    onErrorContainer = Color(0xFFFECACA)
)

private val VocoLightColors = lightColorScheme(
    primary = Color(0xFF006C4C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF002114),
    secondary = Color(0xFF476054),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2F1EA),
    onSecondaryContainer = Color(0xFF0E231A),
    background = Color(0xFFF4F8F6),
    onBackground = Color(0xFF101C16),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF101C16),
    surfaceVariant = Color(0xFFE9F1ED),
    onSurfaceVariant = Color(0xFF4D6057),
    outline = Color(0xFFBACBC2),
    outlineVariant = Color(0xFFD9E5DF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

private val VocoTypography = Typography(
    displayMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-1.2).sp,
        fontFeatureSettings = "tnum"
    ),
    displaySmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    )
)

// Locked corner-radius scale:
// small = 8dp (badges/chips), medium = 14dp (inputs/status strip), large = 20dp (cards/sheets), extraLarge = 24dp (hero)
private val VocoShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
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
    val extendedColors = if (darkTheme) VocoDarkExtendedColors else VocoLightExtendedColors

    CompositionLocalProvider(LocalVocoColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VocoTypography,
            shapes = VocoShapes,
            content = content
        )
    }
}
