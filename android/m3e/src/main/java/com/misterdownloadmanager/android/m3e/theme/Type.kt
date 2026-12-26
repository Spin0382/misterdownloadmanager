package com.misterdownloadmanager.android.m3e.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.misterdownloadmanager.android.m3e.R

/**
 * A fixed-axis style from the bundled variable font: weight and optical size are set here because
 * Compose omits optical size by default (android-design-modern, Typography).
 */
private fun TextStyle.voice(
    @FontRes font: Int,
    weight: Int,
    vararg axes: FontVariation.Setting,
): TextStyle =
    copy(
        fontFamily =
            FontFamily(
                Font(
                    resId = font,
                    weight = FontWeight(weight),
                    variationSettings =
                        FontVariation.Settings(
                            FontVariation.weight(weight),
                            FontVariation.opticalSizing(fontSize),
                            *axes,
                        ),
                ),
            ),
        fontWeight = FontWeight(weight),
    )

/** Title voice: rounded Google Sans Flex (ROND 100), as the Expressive type scale asks. */
private fun TextStyle.title(): TextStyle =
    voice(R.font.google_sans_flex, fontWeight?.weight ?: 400, FontVariation.Setting("ROND", 100f))

/** Body voice: Google Sans Flex with a soft ROND 70, never below 70. */
private fun TextStyle.body(): TextStyle =
    voice(R.font.google_sans_flex, fontWeight?.weight ?: 400, FontVariation.Setting("ROND", 70f))

/** Label voice: Google Sans Flex with ROND 90 for buttons, chips and tabs. */
private fun TextStyle.label(): TextStyle =
    voice(R.font.google_sans_flex, fontWeight?.weight ?: 400, FontVariation.Setting("ROND", 90f))

/** Display and headline voice: bold rounded optical weight with a slight negative tracking. */
private fun TextStyle.expressive(weight: Int): TextStyle =
    voice(R.font.google_sans_flex, weight, FontVariation.Setting("ROND", 100f))
        .copy(letterSpacing = (-0.02f).em)

/**
 * A tabular figure voice for the big numbers (speed, counts): weight and width set per use, so
 * changing figures stay on one line.
 */
fun TextStyle.mdmNumeral(weight: Int, width: Float = 50f): TextStyle =
    voice(R.font.google_sans_flex, weight, FontVariation.width(width), FontVariation.Setting("ROND", 100f))
        .copy(fontFeatureSettings = "tnum")

/** Tabular figures for every changing number (speeds, ETAs, sizes, free space, counts). */
fun TextStyle.mdmTnum(): TextStyle = copy(fontFeatureSettings = "tnum")

/** A slightly condensed label voice for tight slots such as the five-item bottom bar. */
fun TextStyle.mdmNarrow(weight: Int = 500, width: Float = 85f): TextStyle =
    voice(R.font.google_sans_flex, weight, FontVariation.width(width), FontVariation.Setting("ROND", 90f))

private val base = Typography()

/**
 * MDM's type: Google Sans Flex for every voice (the app bundles no brand face), keeping Material
 * 3's token sizes and weights, emphasized styles included so flexible app bars never fall back.
 */
val MdmTypography: Typography =
    Typography(
        displayLarge = base.displayLarge.expressive(800),
        displayMedium = base.displayMedium.expressive(800),
        displaySmall = base.displaySmall.expressive(800),
        headlineLarge = base.headlineLarge.expressive(700),
        headlineMedium = base.headlineMedium.expressive(700),
        headlineSmall = base.headlineSmall.expressive(700),
        titleLarge = base.titleLarge.expressive(700),
        titleMedium = base.titleMedium.title(),
        titleSmall = base.titleSmall.title(),
        bodyLarge = base.bodyLarge.body(),
        bodyMedium = base.bodyMedium.body(),
        bodySmall = base.bodySmall.body(),
        labelLarge = base.labelLarge.label(),
        labelMedium = base.labelMedium.label(),
        labelSmall = base.labelSmall.label(),
        displayLargeEmphasized = base.displayLargeEmphasized.expressive(800),
        displayMediumEmphasized = base.displayMediumEmphasized.expressive(800),
        displaySmallEmphasized = base.displaySmallEmphasized.expressive(800),
        headlineLargeEmphasized = base.headlineLargeEmphasized.expressive(700),
        headlineMediumEmphasized = base.headlineMediumEmphasized.expressive(700),
        headlineSmallEmphasized = base.headlineSmallEmphasized.expressive(700),
        titleLargeEmphasized = base.titleLargeEmphasized.expressive(700),
        titleMediumEmphasized = base.titleMediumEmphasized.expressive(700),
        titleSmallEmphasized = base.titleSmallEmphasized.title(),
        bodyLargeEmphasized = base.bodyLargeEmphasized.body(),
        bodyMediumEmphasized = base.bodyMediumEmphasized.body(),
        bodySmallEmphasized = base.bodySmallEmphasized.body(),
        labelLargeEmphasized = base.labelLargeEmphasized.label(),
        labelMediumEmphasized = base.labelMediumEmphasized.label(),
        labelSmallEmphasized = base.labelSmallEmphasized.label(),
    )
