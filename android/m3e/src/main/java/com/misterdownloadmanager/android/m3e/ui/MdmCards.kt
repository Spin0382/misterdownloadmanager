package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R

/** Clearance under scrollable content so the round FAB never covers the last card. */
internal val MdmFabClearance = 152.dp

/** Left-to-right isolate for numbers with units in RTL text ("24.1 GB" stays "24.1 GB"). */
internal fun String.ltrIsolated(): String = "\u2066$this\u2069"

/**
 * The grouped-list shape: 20dp on the outer corners of the block, 4dp elsewhere. Rows sit 2dp
 * apart on `surface`, with no dividers or borders.
 */
fun mdmGroupedShape(index: Int, count: Int): Shape =
    when {
        count <= 1 -> RoundedCornerShape(20.dp)
        index == 0 ->
            RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 4.dp,
                bottomEnd = 4.dp,
            )
        index == count - 1 ->
            RoundedCornerShape(
                topStart = 4.dp,
                topEnd = 4.dp,
                bottomStart = 20.dp,
                bottomEnd = 20.dp,
            )
        else -> RoundedCornerShape(4.dp)
    }

/** A vertical group of rows with the grouped-list shapes and 2dp gaps between them. */
@Composable
fun MdmGroupedColumn(
    count: Int,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(index: Int, shape: Shape) -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(count) { index -> content(index, mdmGroupedShape(index, count)) }
    }
}

/** The compact tonal card the redesigned lists use: one row, tight padding, one 20dp shape. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalFoundationApi::class)
@Composable
internal fun MdmCompactCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    shape: Shape = MaterialTheme.shapes.largeIncreased,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    horizontalSpacing: androidx.compose.ui.unit.Dp = 12.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val row: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            content = content,
        )
    }
    if (onClick != null && onLongClick != null) {
        Surface(
            modifier = modifier.combinedClickable(onClick = onClick, onLongClick = onLongClick),
            shape = shape,
            color = color,
        ) { row() }
    } else if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = shape, color = color) { row() }
    } else {
        Surface(modifier = modifier, shape = shape, color = color) { row() }
    }
}

/** Centred empty state: a big icon in a soft diamond, bold title, short subtitle and action. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MdmEmptyState(
    @DrawableRes icon: Int,
    title: String,
    subtitle: String,
    buttonLabel: String,
    onButtonClick: () -> Unit,
    modifier: Modifier = Modifier,
    secondaryButtonLabel: String? = null,
    onSecondaryButtonClick: (() -> Unit)? = null,
    emphasizedAction: Boolean = false,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(
            modifier = Modifier.size(70.dp),
            shape = MaterialShapes.Cookie4Sided.toShape(),
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = colors.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(2.dp))
        Button(
            onClick = onButtonClick,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
        ) {
            Text(buttonLabel, style = MaterialTheme.typography.labelLargeEmphasized)
        }
        if (secondaryButtonLabel != null && onSecondaryButtonClick != null) {
            OutlinedButton(
                onClick = onSecondaryButtonClick,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                border = BorderStroke(1.dp, colors.primary),
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
            ) {
                Text(secondaryButtonLabel, style = MaterialTheme.typography.labelLargeEmphasized)
            }
        }
    }
}

/** The shared switch look: primary track with a check thumb when on, outlined pill when off. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MdmSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors =
            SwitchDefaults.colors(
                checkedThumbColor = colors.onPrimary,
                checkedTrackColor = colors.primary,
                checkedBorderColor = colors.primary,
                checkedIconColor = colors.primary,
                uncheckedThumbColor = colors.outline,
                uncheckedTrackColor = colors.surfaceContainerHighest,
                uncheckedBorderColor = colors.outline,
                uncheckedIconColor = colors.onSurfaceVariant,
                disabledCheckedThumbColor = colors.onSurface.copy(alpha = 0.5f),
                disabledCheckedTrackColor = colors.onSurface.copy(alpha = 0.12f),
                disabledUncheckedThumbColor = colors.onSurface.copy(alpha = 0.4f),
                disabledUncheckedTrackColor = colors.onSurface.copy(alpha = 0.12f),
                disabledUncheckedBorderColor = colors.onSurface.copy(alpha = 0.2f),
            ),
        thumbContent =
            if (checked) {
                {
                    Icon(
                        painterResource(R.drawable.glyph_check),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            } else {
                null
            },
    )
}
