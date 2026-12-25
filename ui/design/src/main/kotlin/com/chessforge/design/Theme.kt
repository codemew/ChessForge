package com.chessforge.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * The interface is cool, quiet and nearly colourless so that the board, the only large warm surface, holds
 * the eye. Verdigris marks what can be acted on; boxwood marks where you are in a game. The other themes in
 * [ColorTheme] are derived from these two schemes.
 */
internal val DarkColors = darkColorScheme(
    primary = Color(0xFF8FC7B5),
    onPrimary = Color(0xFF0B2C24),
    primaryContainer = Color(0xFF24483E),
    onPrimaryContainer = Color(0xFFC6E8DC),
    secondary = Color(0xFFB4C0C4),
    onSecondary = Color(0xFF1F282C),
    secondaryContainer = Color(0xFF2D373C),
    onSecondaryContainer = Color(0xFFD5DEE1),
    tertiary = Color(0xFFE0C08C),
    onTertiary = Color(0xFF38290B),
    tertiaryContainer = Color(0xFF4A3A1C),
    onTertiaryContainer = Color(0xFFF4DFB8),
    error = Color(0xFFF0A092),
    onError = Color(0xFF4A120A),
    errorContainer = Color(0xFF67271D),
    onErrorContainer = Color(0xFFFFDAD3),
    background = Color(0xFF14181B),
    onBackground = Color(0xFFE7EAEA),
    surface = Color(0xFF14181B),
    onSurface = Color(0xFFE7EAEA),
    onSurfaceVariant = Color(0xFFA7B0B4),
    outline = Color(0xFF7A868B),
    outlineVariant = Color(0xFF353E43),
    surfaceContainerLowest = Color(0xFF0F1215),
    surfaceContainerLow = Color(0xFF191E22),
    surfaceContainer = Color(0xFF1E2428),
    surfaceContainerHigh = Color(0xFF262D32),
    surfaceContainerHighest = Color(0xFF30383E),
    inverseSurface = Color(0xFFE7EAEA),
    inverseOnSurface = Color(0xFF1E2428),
    inversePrimary = Color(0xFF1F6A59),
    surfaceTint = Color.Transparent,
)

internal val LightColors = lightColorScheme(
    primary = Color(0xFF1F6A59),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC4E7DB),
    onPrimaryContainer = Color(0xFF06291F),
    secondary = Color(0xFF4A565B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9E1E3),
    onSecondaryContainer = Color(0xFF1C262A),
    tertiary = Color(0xFF765720),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF1DDB6),
    onTertiaryContainer = Color(0xFF2C1F05),
    error = Color(0xFFA63A28),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFBDAD3),
    onErrorContainer = Color(0xFF410C04),
    background = Color(0xFFF4F6F6),
    onBackground = Color(0xFF1A2023),
    surface = Color(0xFFF4F6F6),
    onSurface = Color(0xFF1A2023),
    onSurfaceVariant = Color(0xFF515B60),
    outline = Color(0xFF717D82),
    outlineVariant = Color(0xFFCAD2D4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF1F1),
    surfaceContainer = Color(0xFFE8ECEC),
    surfaceContainerHigh = Color(0xFFE1E6E6),
    surfaceContainerHighest = Color(0xFFDAE0E0),
    inverseSurface = Color(0xFF2B3236),
    inverseOnSurface = Color(0xFFEEF1F1),
    inversePrimary = Color(0xFF8FC7B5),
    surfaceTint = Color.Transparent,
)

/**
 * Atkinson Hyperlegible, drawn by the Braille Institute to keep look-alike characters apart. Chess notation
 * depends on exactly those pairs: `B` and `8`, `b` and `6`, `1` and `l`.
 */
val Atkinson = FontFamily(
    Font(R.font.atkinson_next_regular, FontWeight.Normal),
    Font(R.font.atkinson_next_medium, FontWeight.Medium),
    Font(R.font.atkinson_next_semibold, FontWeight.SemiBold),
    Font(R.font.atkinson_next_bold, FontWeight.Bold),
)

private fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, spacing: Double = 0.0) =
    TextStyle(fontFamily = Atkinson, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

private val ForgeTypography = Typography(
    displayLarge = style(48, 52, FontWeight.SemiBold, -0.8),
    displayMedium = style(40, 44, FontWeight.SemiBold, -0.6),
    displaySmall = style(34, 38, FontWeight.SemiBold, -0.5),
    headlineLarge = style(30, 36, FontWeight.SemiBold, -0.4),
    headlineMedium = style(26, 32, FontWeight.SemiBold, -0.3),
    headlineSmall = style(22, 28, FontWeight.SemiBold, -0.2),
    titleLarge = style(20, 26, FontWeight.SemiBold, -0.1),
    titleMedium = style(17, 24, FontWeight.SemiBold),
    titleSmall = style(15, 20, FontWeight.SemiBold),
    bodyLarge = style(17, 25),
    bodyMedium = style(15, 22),
    bodySmall = style(13, 18),
    labelLarge = style(15, 20, FontWeight.SemiBold),
    labelMedium = style(13, 16, FontWeight.Medium),
    labelSmall = style(12, 16, FontWeight.Medium),
)

private val ForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

/** @param textScale multiplies the font size the player chose in Android's own settings. */
@Composable
fun ChessForgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    textScale: Float = 1f,
    colors: ColorTheme = ColorTheme.VERDIGRIS,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, density.fontScale * textScale)) {
        MaterialTheme(
            colorScheme = remember(colors, darkTheme) { colors.colors(darkTheme) },
            typography = ForgeTypography,
            shapes = ForgeShapes,
            content = content,
        )
    }
}
