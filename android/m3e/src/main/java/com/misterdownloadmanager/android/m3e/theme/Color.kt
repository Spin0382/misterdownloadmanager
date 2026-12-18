package com.misterdownloadmanager.android.m3e.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * MDM's palette as a complete Material 3 scheme: the brand blue, cool slate neutrals that stay
 * quiet behind content, and an error pair; every role is set here so no stock expressive hue
 * leaks into a screen. MDM keeps green out of the scheme: it only marks the action that starts a
 * download (MdmExtraColors.go).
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

val DarkColors: ColorScheme =
    darkColorScheme(
        primary = Color(0xFF9BBDFF),
        onPrimary = Color(0xFF0A2A5E),
        primaryContainer = Color(0xFF23457F),
        onPrimaryContainer = Color(0xFFD9E5FF),
        inversePrimary = Color(0xFF1F63D6),
        secondary = Color(0xFFB7C7E2),
        onSecondary = Color(0xFF1E3354),
        secondaryContainer = Color(0xFF263B5E),
        onSecondaryContainer = Color(0xFFD8E2F4),
        tertiary = Color(0xFFA9C7F2),
        onTertiary = Color(0xFF0F3059),
        tertiaryContainer = Color(0xFF234A79),
        onTertiaryContainer = Color(0xFFD8E5FA),
        background = Color(0xFF0B1322),
        onBackground = Color(0xFFE4EAF4),
        surface = Color(0xFF0B1322),
        onSurface = Color(0xFFE4EAF4),
        surfaceVariant = Color(0xFF1C2B45),
        onSurfaceVariant = Color(0xFFB7C2D6),
        surfaceTint = Color(0xFF9BBDFF),
        inverseSurface = Color(0xFFE4EAF4),
        inverseOnSurface = Color(0xFF1A2335),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFFFDAD6),
        outline = Color(0xFF8592A9),
        outlineVariant = Color(0xFF2B3B55),
        scrim = Color(0xFF000000),
    ).copy(
        surfaceBright = Color(0xFF2A3A57),
        surfaceDim = Color(0xFF0B1322),
        surfaceContainerLowest = Color(0xFF070D19),
        surfaceContainerLow = Color(0xFF0F192B),
        surfaceContainer = Color(0xFF131F35),
        surfaceContainerHigh = Color(0xFF182740),
        surfaceContainerHighest = Color(0xFF1E3050),
        primaryFixed = Color(0xFFD9E5FF),
        primaryFixedDim = Color(0xFF9BBDFF),
        onPrimaryFixed = Color(0xFF0A2A5E),
        onPrimaryFixedVariant = Color(0xFF23457F),
        secondaryFixed = Color(0xFFD8E2F4),
        secondaryFixedDim = Color(0xFFB7C7E2),
        onSecondaryFixed = Color(0xFF1E3354),
        onSecondaryFixedVariant = Color(0xFF263B5E),
        tertiaryFixed = Color(0xFFD8E5FA),
        tertiaryFixedDim = Color(0xFFA9C7F2),
        onTertiaryFixed = Color(0xFF0F3059),
        onTertiaryFixedVariant = Color(0xFF234A79),
    )

/**
 * The semantic colours the M3 scheme has no role for. Each is a pair with its own ink, used only
 * through [MdmTheme.extraColors] (never raw hex in screen code).
 */
@Immutable
data class MdmExtraColors(
    /** MDM's green: only the action that starts a download (Add link). */
    val go: Color,
    val onGo: Color,
    /** Done and good: Finished, a delivered mark. */
    val success: Color,
    /** Waiting: queued or paused. */
    val warning: Color,
    /** A progress bar's track (the indicator itself is `primary`). */
    val progressTrack: Color,
)

val LightExtraColors =
    MdmExtraColors(
        go = Color(0xFF57CC5A),
        onGo = Color(0xFF06210A),
        success = Color(0xFF1B7A26),
        warning = Color(0xFF8A5300),
        progressTrack = Color(0xFFC5D4EE),
    )

val DarkExtraColors =
    MdmExtraColors(
        go = Color(0xFF57CC5A),
        onGo = Color(0xFF06210A),
        success = Color(0xFF74DC7B),
        warning = Color(0xFFF4C56A),
        progressTrack = Color(0xFF4C6B9C),
    )
