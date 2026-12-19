package com.misterdownloadmanager.android.m3e.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * MDM's light palette as a complete Material 3 scheme: the brand blue, cool slate neutrals that
 * stay quiet behind content, and an error pair; every role is set here so no stock expressive
 * hue leaks into a screen.
 */
val LightColors: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF1F63D6),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDCE7FD),
        onPrimaryContainer = Color(0xFF0A2B66),
        inversePrimary = Color(0xFFA9C6FF),
        secondary = Color(0xFF4A5F87),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFDFE7F5),
        onSecondaryContainer = Color(0xFF152A4D),
        tertiary = Color(0xFF2C6B9E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD8E8F8),
        onTertiaryContainer = Color(0xFF0B2F4F),
        background = Color(0xFFFAFBFD),
        onBackground = Color(0xFF111318),
        surface = Color(0xFFFAFBFD),
        onSurface = Color(0xFF111318),
        surfaceVariant = Color(0xFFE4E9F2),
        onSurfaceVariant = Color(0xFF434A57),
        surfaceTint = Color(0xFF1F63D6),
        inverseSurface = Color(0xFF2C313C),
        inverseOnSurface = Color(0xFFEEF1F6),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFBD9D4),
        onErrorContainer = Color(0xFF5A0A05),
        outline = Color(0xFF737A88),
        outlineVariant = Color(0xFFD0D6E1),
        scrim = Color(0xFF000000),
    ).copy(
        surfaceBright = Color(0xFFFAFBFD),
        surfaceDim = Color(0xFFDDE2EB),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF4F6FA),
        surfaceContainer = Color(0xFFEEF1F7),
        surfaceContainerHigh = Color(0xFFE5EAF2),
        surfaceContainerHighest = Color(0xFFDCE2EC),
        primaryFixed = Color(0xFFDCE7FD),
        primaryFixedDim = Color(0xFFAEC8FF),
        onPrimaryFixed = Color(0xFF0A2B66),
        onPrimaryFixedVariant = Color(0xFF1D4590),
        secondaryFixed = Color(0xFFDFE7F5),
        secondaryFixedDim = Color(0xFFB7C7E2),
        onSecondaryFixed = Color(0xFF152A4D),
        onSecondaryFixedVariant = Color(0xFF34486E),
        tertiaryFixed = Color(0xFFD8E8F8),
        tertiaryFixedDim = Color(0xFFA8C8E8),
        onTertiaryFixed = Color(0xFF0B2F4F),
        onTertiaryFixedVariant = Color(0xFF23547F),
    )

/** The "Bosque Profundo + Pistacho" dark palette: deep green surfaces with pistachio primary. */
val DarkColors: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF9ADBA5),
        onPrimary = Color(0xFF063919),
        primaryContainer = Color(0xFF1E522B),
        onPrimaryContainer = Color(0xFFC2F8CA),
        inversePrimary = Color(0xFF1E522B),
        secondary = Color(0xFFB6CCB9),
        onSecondary = Color(0xFF223526),
        secondaryContainer = Color(0xFF354B39),
        onSecondaryContainer = Color(0xFFD2E8D4),
        tertiary = Color(0xFF97D0EB),
        onTertiary = Color(0xFF003546),
        tertiaryContainer = Color(0xFF144D63),
        onTertiaryContainer = Color(0xFFC5E9FA),
        background = Color(0xFF0B100C),
        onBackground = Color(0xFFE2EBE3),
        surface = Color(0xFF0D130E),
        onSurface = Color(0xFFE2EBE3),
        surfaceVariant = Color(0xFF222E25),
        onSurfaceVariant = Color(0xFFB5C7B8),
        surfaceTint = Color(0xFF9ADBA5),
        inverseSurface = Color(0xFFE2EBE3),
        inverseOnSurface = Color(0xFF19221B),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF8C1D24),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF7F9383),
        outlineVariant = Color(0xFF3B4A3E),
        scrim = Color(0xFF000000),
    ).copy(
        surfaceBright = Color(0xFF2D3C31),
        surfaceDim = Color(0xFF0B100C),
        surfaceContainerLowest = Color(0xFF080C09),
        surfaceContainerLow = Color(0xFF141C16),
        surfaceContainer = Color(0xFF19221B),
        surfaceContainerHigh = Color(0xFF222E25),
        surfaceContainerHighest = Color(0xFF2D3C31),
        primaryFixed = Color(0xFFC2F8CA),
        primaryFixedDim = Color(0xFF9ADBA5),
        onPrimaryFixed = Color(0xFF063919),
        onPrimaryFixedVariant = Color(0xFF1E522B),
        secondaryFixed = Color(0xFFD2E8D4),
        secondaryFixedDim = Color(0xFFB6CCB9),
        onSecondaryFixed = Color(0xFF223526),
        onSecondaryFixedVariant = Color(0xFF354B39),
        tertiaryFixed = Color(0xFFC5E9FA),
        tertiaryFixedDim = Color(0xFF97D0EB),
        onTertiaryFixed = Color(0xFF003546),
        onTertiaryFixedVariant = Color(0xFF144D63),
    )

/** Dark theme with pure black background/surface (AMOLED), keeping the rest of the scale. */
val DarkAmoledColors: ColorScheme =
    DarkColors.copy(
        background = Color(0xFF000000),
        surface = Color(0xFF000000),
    )
