package com.misterdownloadmanager.android.m3e.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * MDM's palette as a Material 3 scheme: the app's own tones (crates/app/src/phonekit.rs LIGHT and
 * DARK), so the prototype wears the app's blue, its navy-tinted neutrals and its error roles.
 * Google Sans Flex's default expressive scheme only fills the roles MDM has no tone for.
 */
val LightColors: ColorScheme =
    expressiveLightColorScheme().copy(
        primary = Color(0xFF1F63D6),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFDAE5FB),
        onPrimaryContainer = Color(0xFF0B2C69),
        inversePrimary = Color(0xFFA9C6FF),
        secondaryContainer = Color(0xFFDDE5F3),
        onSecondaryContainer = Color(0xFF14294D),
        // MDM keeps green out of the scheme: it only marks the action that starts a download
        // (MdmExtraColors.go). Tertiary follows the brand blue so no stock purple leaks in.
        tertiary = Color(0xFF1F63D6),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFDAE5FB),
        onTertiaryContainer = Color(0xFF0B2C69),
        background = Color(0xFFFBFCFE),
        onBackground = Color(0xFF111318),
        surface = Color(0xFFFBFCFE),
        onSurface = Color(0xFF111318),
        surfaceVariant = Color(0xFFE6EAF1),
        onSurfaceVariant = Color(0xFF434956),
        surfaceContainerLowest = Color(0xFFFBFCFE),
        surfaceContainerLow = Color(0xFFF4F6FA),
        surfaceContainer = Color(0xFFEEF1F6),
        surfaceContainerHigh = Color(0xFFE6EAF1),
        surfaceContainerHighest = Color(0xFFDEE3EB),
        outline = Color(0xFF737A89),
        outlineVariant = Color(0xFFD5DAE3),
        inverseSurface = Color(0xFF2B303B),
        inverseOnSurface = Color(0xFFEEF1F6),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFCDAD6),
        onErrorContainer = Color(0xFF5C0A05),
    )

val DarkColors: ColorScheme =
    darkColorScheme().copy(
        primary = Color(0xFF8DB5FF),
        onPrimary = Color(0xFF0A2A63),
        primaryContainer = Color(0xFF1D4590),
        onPrimaryContainer = Color(0xFFDAE5FF),
        inversePrimary = Color(0xFF1957C2),
        secondaryContainer = Color(0xFF253A63),
        onSecondaryContainer = Color(0xFFD9E3F8),
        tertiary = Color(0xFF8DB5FF),
        onTertiary = Color(0xFF0A2A63),
        tertiaryContainer = Color(0xFF1D4590),
        onTertiaryContainer = Color(0xFFDAE5FF),
        background = Color(0xFF0C1A33),
        onBackground = Color(0xFFEEF1F6),
        surface = Color(0xFF0C1A33),
        onSurface = Color(0xFFEEF1F6),
        surfaceVariant = Color(0xFF1A2E52),
        onSurfaceVariant = Color(0xFFC3CAD6),
        surfaceContainerLowest = Color(0xFF0C1A33),
        surfaceContainerLow = Color(0xFF0F1F3C),
        surfaceContainer = Color(0xFF142646),
        surfaceContainerHigh = Color(0xFF1A2E52),
        surfaceContainerHighest = Color(0xFF21375E),
        outline = Color(0xFF8590A4),
        outlineVariant = Color(0xFF2A3D63),
        inverseSurface = Color(0xFFE3E8F1),
        inverseOnSurface = Color(0xFF1A2236),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFFFDAD6),
    )

/**
 * The semantic colours the M3 scheme has no role for. Each is a pair with its own ink, used only
 * through [MdmTheme.extraColors] (never raw hex in screen code).
 */
@Immutable
data class MdmExtraColors(
    /** MDM's green: only the action that starts a download (Add link, Start). */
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
        onGo = Color(0xFF08200B),
        success = Color(0xFF1B7A26),
        warning = Color(0xFF8A5300),
        progressTrack = Color(0xFFD3DDF0),
    )

val DarkExtraColors =
    MdmExtraColors(
        go = Color(0xFF57CC5A),
        onGo = Color(0xFF08200B),
        success = Color(0xFF6BDB6E),
        warning = Color(0xFFF2C46B),
        progressTrack = Color(0xFF2A4270),
    )
