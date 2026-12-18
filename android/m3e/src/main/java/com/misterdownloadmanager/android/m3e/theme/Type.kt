package com.misterdownloadmanager.android.m3e.theme

import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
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

private fun TextStyle.sans(): TextStyle =
    voice(R.font.google_sans_flex, fontWeight?.weight ?: 400)

/**
 * A tabular figure voice for the big numbers (speed, counts): weight and width set per use, so
 * changing figures stay on one line.
 */
fun TextStyle.mdmNumeral(weight: Int, width: Float = 50f): TextStyle =
    voice(R.font.google_sans_flex, weight, FontVariation.width(width))
        .copy(fontFeatureSettings = "tnum")

/** A slightly condensed label voice for tight slots such as the five-item bottom bar. */
fun TextStyle.mdmNarrow(weight: Int = 500, width: Float = 85f): TextStyle =
    voice(R.font.google_sans_flex, weight, FontVariation.width(width))

private val base = Typography()

/**
 * MDM's type: Google Sans Flex for every voice (the app bundles no brand face), keeping Material
 * 3's token sizes and weights, emphasized styles included so flexible app bars never fall back.
 */
val MdmTypography: Typography =
    Typography(
        displayLarge = base.displayLarge.sans(),
        displayMedium = base.displayMedium.sans(),
        displaySmall = base.displaySmall.sans(),
        headlineLarge = base.headlineLarge.sans(),
        headlineMedium = base.headlineMedium.sans(),
        headlineSmall = base.headlineSmall.sans(),
        titleLarge = base.titleLarge.sans(),
        titleMedium = base.titleMedium.sans(),
        titleSmall = base.titleSmall.sans(),
        bodyLarge = base.bodyLarge.sans(),
        bodyMedium = base.bodyMedium.sans(),
        bodySmall = base.bodySmall.sans(),
        labelLarge = base.labelLarge.sans(),
        labelMedium = base.labelMedium.sans(),
        labelSmall = base.labelSmall.sans(),
        displayLargeEmphasized = base.displayLargeEmphasized.sans(),
        displayMediumEmphasized = base.displayMediumEmphasized.sans(),
        displaySmallEmphasized = base.displaySmallEmphasized.sans(),
        headlineLargeEmphasized = base.headlineLargeEmphasized.sans(),
        headlineMediumEmphasized = base.headlineMediumEmphasized.sans(),
        headlineSmallEmphasized = base.headlineSmallEmphasized.sans(),
        titleLargeEmphasized = base.titleLargeEmphasized.sans(),
        titleMediumEmphasized = base.titleMediumEmphasized.sans(),
        titleSmallEmphasized = base.titleSmallEmphasized.sans(),
        bodyLargeEmphasized = base.bodyLargeEmphasized.sans(),
        bodyMediumEmphasized = base.bodyMediumEmphasized.sans(),
        bodySmallEmphasized = base.bodySmallEmphasized.sans(),
        labelLargeEmphasized = base.labelLargeEmphasized.sans(),
        labelMediumEmphasized = base.labelMediumEmphasized.sans(),
        labelSmallEmphasized = base.labelSmallEmphasized.sans(),
    )
