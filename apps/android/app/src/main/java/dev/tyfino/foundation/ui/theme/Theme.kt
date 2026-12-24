package dev.tyfino.foundation.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp

// TYFINO Light Glass: airy mint-white surfaces, deep ink text and turquoise accents.
// Kept as a single Material colour scheme so every screen and TV focus target stays consistent.
private val TyfinoColors = lightColorScheme(
    primary = Color(0xFF0B7A70),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3F4EE),
    onPrimaryContainer = Color(0xFF053F3A),
    secondary = Color(0xFF3E5FD8),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E9FF),
    onSecondaryContainer = Color(0xFF15265C),
    tertiary = Color(0xFF0E7490),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFF7FF),
    onTertiaryContainer = Color(0xFF003B4A),
    background = Color(0xFFF4FAF9),
    onBackground = Color(0xFF102427),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF102427),
    surfaceVariant = Color(0xFFE6F2F0),
    onSurfaceVariant = Color(0xFF4C6665),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FDFC),
    surfaceContainer = Color(0xFFF7FCFB),
    surfaceContainerHigh = Color(0xFFEEF8F6),
    surfaceContainerHighest = Color(0xFFE2F1EE),
    surfaceTint = Color(0xFF0B7A70),
    outline = Color(0xFF7C9B98),
    outlineVariant = Color(0xFFD3E5E1),
    inverseSurface = Color(0xFF173335),
    inverseOnSurface = Color(0xFFEAF7F4),
    inversePrimary = Color(0xFF7AD9CB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DefaultTypography = Typography()
private val TyfinoTypography = Typography(
    headlineLarge = DefaultTypography.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
    titleLarge = DefaultTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = DefaultTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = DefaultTypography.bodyLarge.copy(
        // Material text-field label transitions interpolate with sp-based styles.
        lineHeight = DefaultTypography.bodyLarge.fontSize * 1.55f,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    ),
    bodyMedium = DefaultTypography.bodyMedium.copy(
        lineHeight = DefaultTypography.bodyMedium.fontSize * 1.55f,
        lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None),
    ),
)

private val TyfinoShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
internal fun TyfinoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TyfinoColors,
        typography = TyfinoTypography,
        shapes = TyfinoShapes,
        content = content,
    )
}
