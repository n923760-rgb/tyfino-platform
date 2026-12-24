package dev.tyfino.foundation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp

// TYFINO Glass: airy mint-white day surfaces and midnight evening surfaces with turquoise accents.
// Both schemes share one Material role set so every screen and TV focus target stays consistent.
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
    outline = Color(0xFF5E7F7B),
    outlineVariant = Color(0xFFD3E5E1),
    inverseSurface = Color(0xFF173335),
    inverseOnSurface = Color(0xFFEAF7F4),
    inversePrimary = Color(0xFF7AD9CB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

// TYFINO Midnight Glass: the same semantic roles re-derived for evening viewing and dark system theme.
private val TyfinoDarkColors = darkColorScheme(
    primary = Color(0xFF7AD9CB),
    onPrimary = Color(0xFF003731),
    primaryContainer = Color(0xFF0B4F49),
    onPrimaryContainer = Color(0xFFC9F6EF),
    secondary = Color(0xFFB9C6FF),
    onSecondary = Color(0xFF0F245E),
    secondaryContainer = Color(0xFF273D7A),
    onSecondaryContainer = Color(0xFFDCE4FF),
    tertiary = Color(0xFF7ED8F2),
    onTertiary = Color(0xFF003544),
    tertiaryContainer = Color(0xFF0B4F60),
    onTertiaryContainer = Color(0xFFC8F4FF),
    background = Color(0xFF071615),
    onBackground = Color(0xFFE6F4F1),
    surface = Color(0xFF0E201E),
    onSurface = Color(0xFFE6F4F1),
    surfaceVariant = Color(0xFF1B3632),
    onSurfaceVariant = Color(0xFFB7CFCC),
    surfaceContainerLowest = Color(0xFF071615),
    surfaceContainerLow = Color(0xFF102422),
    surfaceContainer = Color(0xFF132A27),
    surfaceContainerHigh = Color(0xFF193430),
    surfaceContainerHighest = Color(0xFF203F3A),
    surfaceTint = Color(0xFF7AD9CB),
    outline = Color(0xFF8FB0AC),
    outlineVariant = Color(0xFF2D4A46),
    inverseSurface = Color(0xFFE6F4F1),
    inverseOnSurface = Color(0xFF102427),
    inversePrimary = Color(0xFF0B7A70),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

/** Overlay tokens keep media-over-artwork contrast independent from raw colour literals. */
internal val HeroBadgeContainer = Color(0xB8000000)
internal val HeroBadgeContent = Color.White
internal val HeroBadgeBorder = Color(0x4DFFFFFF)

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
internal fun TyfinoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) TyfinoDarkColors else TyfinoColors,
        typography = TyfinoTypography,
        shapes = TyfinoShapes,
        content = content,
    )
}
