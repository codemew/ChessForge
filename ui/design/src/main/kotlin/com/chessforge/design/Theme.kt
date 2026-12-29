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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * A pale lavender room by day and a deep navy one by night. Purple marks what can be pressed, gold where
 * something is learned; both stay away from the board. The other themes in [ColorTheme] are derived from these.
 */
internal val DarkColors = darkColorScheme(
    primary = Color(0xFFBDACFF),
    onPrimary = Color(0xFF24136C),
    primaryContainer = Color(0xFF3F3389),
    onPrimaryContainer = Color(0xFFE8E1FF),
    secondary = Color(0xFFB9C2E2),
    onSecondary = Color(0xFF1E2648),
    secondaryContainer = Color(0xFF333D73),
    onSecondaryContainer = Color(0xFFE0E5FA),
    tertiary = Color(0xFFF4CB63),
    onTertiary = Color(0xFF3A2900),
    tertiaryContainer = Color(0xFF4C3B12),
    onTertiaryContainer = Color(0xFFFFE8B0),
    error = Color(0xFFFF9DA6),
    onError = Color(0xFF5A0712),
    errorContainer = Color(0xFF6A2032),
    onErrorContainer = Color(0xFFFFDBDE),
    background = Color(0xFF121840),
    onBackground = Color(0xFFEFF1FD),
    surface = Color(0xFF121840),
    onSurface = Color(0xFFEFF1FD),
    onSurfaceVariant = Color(0xFFB2BADB),
    outline = Color(0xFF7B87B2),
    outlineVariant = Color(0xFF343E74),
    surfaceContainerLowest = Color(0xFF0D1233),
    surfaceContainerLow = Color(0xFF1D2450),
    surfaceContainer = Color(0xFF212958),
    surfaceContainerHigh = Color(0xFF2A3365),
    surfaceContainerHighest = Color(0xFF333D73),
    inverseSurface = Color(0xFFEFF1FD),
    inverseOnSurface = Color(0xFF1D2450),
    inversePrimary = Color(0xFF5B3DD1),
    surfaceTint = Color.Transparent,
)

internal val LightColors = lightColorScheme(
    primary = Color(0xFF5B3DD1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4DCFD),
    onPrimaryContainer = Color(0xFF25125F),
    secondary = Color(0xFF4A5576),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDE3F6),
    onSecondaryContainer = Color(0xFF1A2241),
    tertiary = Color(0xFF875900),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE9B4),
    onTertiaryContainer = Color(0xFF392500),
    error = Color(0xFFC0283A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDDE0),
    onErrorContainer = Color(0xFF4A0610),
    background = Color(0xFFE9EDFB),
    onBackground = Color(0xFF121A36),
    surface = Color(0xFFE9EDFB),
    onSurface = Color(0xFF121A36),
    onSurfaceVariant = Color(0xFF525C7B),
    outline = Color(0xFF727EA0),
    outlineVariant = Color(0xFFD3DAEE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFCFDFF),
    surfaceContainer = Color(0xFFF4F6FD),
    surfaceContainerHigh = Color(0xFFE7EBF9),
    surfaceContainerHighest = Color(0xFFDEE3F5),
    inverseSurface = Color(0xFF1F2745),
    inverseOnSurface = Color(0xFFEFF1FD),
    inversePrimary = Color(0xFFBDACFF),
    surfaceTint = Color.Transparent,
)

/** Figtree by Erik Kennedy: friendly and round, yet its `1`, `l`, `6` and `b` stay apart in chess notation. */
val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_bold, FontWeight.Bold),
    Font(R.font.figtree_extrabold, FontWeight.ExtraBold),
)

private fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, spacing: Double = 0.0) =
    TextStyle(fontFamily = Figtree, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

private val ForgeTypography = Typography(
    displayLarge = style(52, 56, FontWeight.ExtraBold, -1.2),
    displayMedium = style(44, 48, FontWeight.ExtraBold, -1.0),
    displaySmall = style(36, 40, FontWeight.ExtraBold, -0.8),
    headlineLarge = style(30, 36, FontWeight.ExtraBold, -0.6),
    headlineMedium = style(26, 32, FontWeight.ExtraBold, -0.5),
    headlineSmall = style(22, 28, FontWeight.Bold, -0.3),
    titleLarge = style(20, 25, FontWeight.Bold, -0.2),
    titleMedium = style(17, 22, FontWeight.Bold, -0.1),
    titleSmall = style(15, 20, FontWeight.Bold),
    bodyLarge = style(17, 24),
    bodyMedium = style(15, 21),
    bodySmall = style(13, 18),
    labelLarge = style(16, 20, FontWeight.Bold),
    labelMedium = style(13, 16, FontWeight.SemiBold),
    labelSmall = style(12, 16, FontWeight.Bold, 0.8),
)

/**
 * For scripts with signs above and below the letters, and with letters that hang on one line, such as Bengali. They need more height, and
 * a line that is pulled apart breaks. Figtree does not have them, so Android draws them in its own font.
 */
private val TallTypography = ForgeTypography.run {
    fun TextStyle.tall() = copy(lineHeight = lineHeight * 1.2f, letterSpacing = 0.sp)
    Typography(
        displayLarge.tall(), displayMedium.tall(), displaySmall.tall(), headlineLarge.tall(), headlineMedium.tall(), headlineSmall.tall(),
        titleLarge.tall(), titleMedium.tall(), titleSmall.tall(), bodyLarge.tall(), bodyMedium.tall(), bodySmall.tall(),
        labelLarge.tall(), labelMedium.tall(), labelSmall.tall(),
    )
}

private val ForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** @param textScale multiplies the font size the player chose in Android's own settings. */
@Composable
fun ChessForgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    textScale: Float = 1f,
    colors: ColorTheme = ColorTheme.VIOLET,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val isTall = LocalConfiguration.current.locales[0].language == "bn"
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * textScale),
        LocalForgeColors provides remember(colors, darkTheme) { colors.forge(darkTheme) },
    ) {
        MaterialTheme(
            colorScheme = remember(colors, darkTheme) { colors.colors(darkTheme) },
            typography = if (isTall) TallTypography else ForgeTypography,
            shapes = ForgeShapes,
            content = content,
        )
    }
}
