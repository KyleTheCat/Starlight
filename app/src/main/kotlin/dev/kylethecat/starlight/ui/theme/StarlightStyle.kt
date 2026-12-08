package dev.kylethecat.starlight.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kylethecat.starlight.R

/** Palette sentinel for the built-in Starlight! look: black, white and one gold accent. */
val StarlightThemeColor = Color(0xFFF2D16B)

private val Gold = Color(0xFFF2D16B)
private val GoldDeep = Color(0xFF8A6A00)

/** Dark: true black surfaces, a gray ladder for cards, and the gold accent. */
val StarlightDarkColors =
    darkColorScheme(
        primary = Gold,
        onPrimary = Color(0xFF241C00),
        primaryContainer = Color(0xFF2E2711),
        onPrimaryContainer = Gold,
        inversePrimary = GoldDeep,
        secondary = Color(0xFFD4D4D4),
        onSecondary = Color(0xFF111111),
        secondaryContainer = Color(0xFF262626),
        onSecondaryContainer = Color(0xFFF5F5F5),
        tertiary = Color(0xFFBDBDBD),
        onTertiary = Color(0xFF111111),
        tertiaryContainer = Color(0xFF2B2B2B),
        onTertiaryContainer = Color(0xFFF5F5F5),
        background = Color(0xFF000000),
        onBackground = Color(0xFFF5F5F5),
        surface = Color(0xFF000000),
        onSurface = Color(0xFFF5F5F5),
        surfaceVariant = Color(0xFF1F1F1F),
        onSurfaceVariant = Color(0xFFA0A0A0),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFFF5F5F5),
        inverseOnSurface = Color(0xFF111111),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        outline = Color(0xFF6B6B6B),
        outlineVariant = Color(0xFF3A3A3A),
        scrim = Color(0xFF000000),
        surfaceBright = Color(0xFF2A2A2A),
        surfaceDim = Color(0xFF000000),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF111111),
        surfaceContainer = Color(0xFF161616),
        surfaceContainerHigh = Color(0xFF1C1C1C),
        surfaceContainerHighest = Color(0xFF242424),
    )

/** Light: white surfaces, near-black text, a deeper gold so the accent keeps its contrast. */
val StarlightLightColors =
    lightColorScheme(
        primary = GoldDeep,
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF6E7B0),
        onPrimaryContainer = Color(0xFF3A2C00),
        inversePrimary = Gold,
        secondary = Color(0xFF3A3A3A),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE8E8E8),
        onSecondaryContainer = Color(0xFF111111),
        tertiary = Color(0xFF555555),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFEDEDED),
        onTertiaryContainer = Color(0xFF111111),
        background = Color(0xFFFFFFFF),
        onBackground = Color(0xFF111111),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111111),
        surfaceVariant = Color(0xFFEFEFEF),
        onSurfaceVariant = Color(0xFF5A5A5A),
        surfaceTint = Color.Transparent,
        inverseSurface = Color(0xFF111111),
        inverseOnSurface = Color(0xFFF5F5F5),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        outline = Color(0xFF8E8E8E),
        outlineVariant = Color(0xFFD9D9D9),
        scrim = Color(0xFF000000),
        surfaceBright = Color(0xFFFFFFFF),
        surfaceDim = Color(0xFFE2E2E2),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF7F7F7),
        surfaceContainer = Color(0xFFF2F2F2),
        surfaceContainerHigh = Color(0xFFECECEC),
        surfaceContainerHighest = Color(0xFFE6E6E6),
    )

/** One corner radius for every surface. Pills (buttons, chips, switches) stay fully round. */
private val Corner = RoundedCornerShape(16.dp)

val StarlightShapes =
    Shapes(
        extraSmall = Corner,
        small = Corner,
        medium = Corner,
        large = Corner,
        extraLarge = Corner,
    )

/** Manrope (SIL OFL 1.1). Characters it does not cover fall back to the system font. */
val Manrope =
    FontFamily(
        Font(R.font.manrope_regular, FontWeight.Normal),
        Font(R.font.manrope_medium, FontWeight.Medium),
        Font(R.font.manrope_semibold, FontWeight.SemiBold),
        Font(R.font.manrope_bold, FontWeight.Bold),
    )

private fun TextStyle.manrope() = copy(fontFamily = Manrope)

/** Manrope everywhere, with firmer titles and slightly tighter headlines. */
val StarlightTypography: Typography =
    Typography().let { base ->
        base.copy(
            displayLarge = base.displayLarge.manrope(),
            displayMedium = base.displayMedium.manrope(),
            displaySmall = base.displaySmall.manrope(),
            headlineLarge = base.headlineLarge.manrope().copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
            headlineMedium = base.headlineMedium.manrope().copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
            headlineSmall = base.headlineSmall.manrope().copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
            titleLarge = base.titleLarge.manrope().copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
            titleMedium = base.titleMedium.manrope().copy(fontWeight = FontWeight.SemiBold),
            titleSmall = base.titleSmall.manrope().copy(fontWeight = FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.manrope(),
            bodyMedium = base.bodyMedium.manrope(),
            bodySmall = base.bodySmall.manrope(),
            labelLarge = base.labelLarge.manrope().copy(fontWeight = FontWeight.SemiBold),
            labelMedium = base.labelMedium.manrope(),
            labelSmall = base.labelSmall.manrope(),
        )
    }
