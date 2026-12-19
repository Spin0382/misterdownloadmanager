package com.misterdownloadmanager.android.m3e.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/**
 * The "Bosque Profundo + Pistacho" light palette: green-tinted forest neutrals and a forest
 * primary. Every role is set here so no stock expressive hue leaks into a screen.
 */
val LightColors: ColorScheme =
    lightColorScheme(
        primary = Color(0xFF216336),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFC8EFCB),
        onPrimaryContainer = Color(0xFF05210E),
        inversePrimary = Color(0xFF9ADBA5),
        secondary = Color(0xFF4B6350),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFCFE8D3),
        onSecondaryContainer = Color(0xFF0D2112),
        tertiary = Color(0xFF2A647B),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFBFE9FF),
        onTertiaryContainer = Color(0xFF001F2B),
        background = Color(0xFFF4F8F4),
        onBackground = Color(0xFF161E18),
        surface = Color(0xFFF4F8F4),
        onSurface = Color(0xFF161E18),
        surfaceVariant = Color(0xFFDDE7DF),
        onSurfaceVariant = Color(0xFF414F43),
        surfaceTint = Color(0xFF216336),
        inverseSurface = Color(0xFF161E18),
        inverseOnSurface = Color(0xFFF4F8F4),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        outline = Color(0xFF708072),
        outlineVariant = Color(0xFFBECBC0),
        scrim = Color(0xFF000000),
    ).copy(
        surfaceBright = Color(0xFFF4F8F4),
        surfaceDim = Color(0xFFD2DED4),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFEDF3ED),
        surfaceContainer = Color(0xFFE6EEE7),
        surfaceContainerHigh = Color(0xFFDDE7DF),
        surfaceContainerHighest = Color(0xFFD2DED4),
        primaryFixed = Color(0xFFC8EFCB),
        primaryFixedDim = Color(0xFF9CD9A4),
        onPrimaryFixed = Color(0xFF05210E),
        onPrimaryFixedVariant = Color(0xFF216336),
        secondaryFixed = Color(0xFFCFE8D3),
        secondaryFixedDim = Color(0xFFB3D2B8),
        onSecondaryFixed = Color(0xFF0D2112),
        onSecondaryFixedVariant = Color(0xFF4B6350),
        tertiaryFixed = Color(0xFFBFE9FF),
        tertiaryFixedDim = Color(0xFF8FD1F0),
        onTertiaryFixed = Color(0xFF001F2B),
        onTertiaryFixedVariant = Color(0xFF2A647B),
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
