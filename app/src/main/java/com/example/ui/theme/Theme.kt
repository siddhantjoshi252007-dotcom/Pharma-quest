package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private fun buildColorScheme(accentKey: String) = when (accentKey) {
    "CORAL" -> lightColorScheme(
        primary = CoralSecondary,
        onPrimary = Color.White,
        primaryContainer = SoftPeachSurface,
        onPrimaryContainer = CoralDark,
        secondary = EmeraldPrimary,
        onSecondary = Color.White,
        secondaryContainer = SoftMintSurface,
        onSecondaryContainer = EmeraldDark,
        tertiary = HoneyTertiary,
        onTertiary = Color.White,
        tertiaryContainer = SoftHoneySurface,
        onTertiaryContainer = HoneyDark,
        background = CreamBackground,
        onBackground = ForestInk,
        surface = CreamSurface,
        onSurface = ForestInk,
        surfaceVariant = SoftPeachSurface,
        onSurfaceVariant = SageInk,
        outline = OutlineWarm,
        outlineVariant = OutlineWarm.copy(alpha = 0.6f),
        error = ErrorCrimson,
        onError = Color.White,
        errorContainer = ErrorContainerRose,
        onErrorContainer = ErrorCrimson
    )
    "HONEY" -> lightColorScheme(
        primary = HoneyTertiary,
        onPrimary = ForestInk,
        primaryContainer = SoftHoneySurface,
        onPrimaryContainer = HoneyDark,
        secondary = EmeraldPrimary,
        onSecondary = Color.White,
        secondaryContainer = SoftMintSurface,
        onSecondaryContainer = EmeraldDark,
        tertiary = CoralSecondary,
        onTertiary = Color.White,
        tertiaryContainer = SoftPeachSurface,
        onTertiaryContainer = CoralDark,
        background = CreamBackground,
        onBackground = ForestInk,
        surface = CreamSurface,
        onSurface = ForestInk,
        surfaceVariant = SoftHoneySurface,
        onSurfaceVariant = SageInk,
        outline = OutlineWarm,
        outlineVariant = OutlineWarm.copy(alpha = 0.6f),
        error = ErrorCrimson,
        onError = Color.White,
        errorContainer = ErrorContainerRose,
        onErrorContainer = ErrorCrimson
    )
    "LAVENDER" -> lightColorScheme(
        primary = LavenderAccent,
        onPrimary = Color.White,
        primaryContainer = SoftLavenderSurface,
        onPrimaryContainer = Color(0xFF4C2DC9),
        secondary = CoralSecondary,
        onSecondary = Color.White,
        secondaryContainer = SoftPeachSurface,
        onSecondaryContainer = CoralDark,
        tertiary = HoneyTertiary,
        onTertiary = Color.White,
        tertiaryContainer = SoftHoneySurface,
        onTertiaryContainer = HoneyDark,
        background = CreamBackground,
        onBackground = ForestInk,
        surface = CreamSurface,
        onSurface = ForestInk,
        surfaceVariant = SoftLavenderSurface,
        onSurfaceVariant = SageInk,
        outline = Color(0xFFD9D0F5),
        outlineVariant = Color(0xFFEAE5FA),
        error = ErrorCrimson,
        onError = Color.White,
        errorContainer = ErrorContainerRose,
        onErrorContainer = ErrorCrimson
    )
    "AQUA" -> lightColorScheme(
        primary = AquaAccent,
        onPrimary = Color.White,
        primaryContainer = SoftAquaSurface,
        onPrimaryContainer = Color(0xFF065F73),
        secondary = CoralSecondary,
        onSecondary = Color.White,
        secondaryContainer = SoftPeachSurface,
        onSecondaryContainer = CoralDark,
        tertiary = HoneyTertiary,
        onTertiary = Color.White,
        tertiaryContainer = SoftHoneySurface,
        onTertiaryContainer = HoneyDark,
        background = CreamBackground,
        onBackground = ForestInk,
        surface = CreamSurface,
        onSurface = ForestInk,
        surfaceVariant = SoftAquaSurface,
        onSurfaceVariant = SageInk,
        outline = Color(0xFFBDE6F0),
        outlineVariant = Color(0xFFDCF2F7),
        error = ErrorCrimson,
        onError = Color.White,
        errorContainer = ErrorContainerRose,
        onErrorContainer = ErrorCrimson
    )
    else -> lightColorScheme(
        primary = EmeraldPrimary,
        onPrimary = Color.White,
        primaryContainer = SoftMintSurface,
        onPrimaryContainer = EmeraldDark,
        secondary = CoralSecondary,
        onSecondary = Color.White,
        secondaryContainer = SoftPeachSurface,
        onSecondaryContainer = CoralDark,
        tertiary = HoneyTertiary,
        onTertiary = Color.White,
        tertiaryContainer = SoftHoneySurface,
        onTertiaryContainer = HoneyDark,
        background = CreamBackground,
        onBackground = ForestInk,
        surface = CreamSurface,
        onSurface = ForestInk,
        surfaceVariant = SoftMintSurface,
        onSurfaceVariant = SageInk,
        outline = OutlineMint,
        outlineVariant = OutlineWarm,
        error = ErrorCrimson,
        onError = Color.White,
        errorContainer = ErrorContainerRose,
        onErrorContainer = ErrorCrimson
    )
}

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PharmaQuestTheme(
    accentTheme: String = "EMERALD",
    content: @Composable () -> Unit
) {
    val colorScheme = buildColorScheme(accentTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
