package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import com.misterdownloadmanager.android.m3e.R

/** Clearance under scrollable content so the round FAB never covers the last card. */
internal val MdmFabClearance = 152.dp

/** Left-to-right isolate for numbers with units in RTL text ("24.1 GB" stays "24.1 GB"). */
internal fun String.ltrIsolated(): String = "\u2066$this\u2069"

/**
 * The grouped-list shape: 28dp on the outer corners of the block, 4dp elsewhere. Rows sit 2dp
 * apart on `surface`, with no dividers or borders.
 */
fun mdmGroupedShape(index: Int, count: Int): Shape =
    when {
        count <= 1 -> RoundedCornerShape(28.dp)
        index == 0 ->
            RoundedCornerShape(
                topStart = 28.dp,
                topEnd = 28.dp,
                bottomStart = 4.dp,
                bottomEnd = 4.dp,
            )
        index == count - 1 ->
            RoundedCornerShape(
                topStart = 4.dp,
                topEnd = 4.dp,
                bottomStart = 28.dp,
                bottomEnd = 28.dp,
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
    shape: Shape = MaterialTheme.shapes.extraLarge,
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
    if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val pressScale by
            animateFloatAsState(
                targetValue = if (pressed) 0.98f else 1f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                label = "cardPress",
            )
        val pressModifier =
            modifier.graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
        if (onLongClick != null) {
            Surface(
                modifier =
                    pressModifier.combinedClickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        onClick = onClick,
                        onLongClick = onLongClick,
                    ),
                shape = shape,
                color = color,
            ) { row() }
        } else {
            Surface(
                onClick = onClick,
                modifier = pressModifier,
                shape = shape,
                color = color,
                interactionSource = interaction,
            ) { row() }
        }
    } else {
        Surface(modifier = modifier, shape = shape, color = color) { row() }
    }
}

/**
 * A shape that morphs between two Material shapes as [progress] goes from 0 to 1. [progress] is
 * read in the draw phase, so an animation driving it never recomposes the caller.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class MdmMorphShape(private val morph: Morph, private val progress: () -> Float) : Shape {
    private val matrix = Matrix()
    private val path = Path()

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        morphOutline(morph, progress(), size, matrix, path)
}

/** A shape that keeps flowing from one Material shape to the next, settling on each one. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private class MdmCyclingMorphShape(
    private val morphs: List<Morph>,
    private val progress: () -> Float,
) : Shape {
    private val matrix = Matrix()
    private val path = Path()

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (morphs.isEmpty()) return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        val count = morphs.size
        val raw = progress()
        val value = if (raw >= count) raw - count * kotlin.math.floor(raw / count) else raw
        val index = value.toInt().coerceIn(0, count - 1)
        val local = (value - index).coerceIn(0f, 1f)
        val t = ((local - 0.18f) / 0.64f).coerceIn(0f, 1f)
        return morphOutline(morphs[index], FastOutSlowInEasing.transform(t), size, matrix, path)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun morphOutline(morph: Morph, progress: Float, size: Size, matrix: Matrix, path: Path): Outline {
    morph.toPath(progress = progress, path = path)
    matrix.reset()
    matrix.scale(size.width, size.height)
    path.transform(matrix)
    return Outline.Generic(path)
}

/**
 * A box whose background is a morphing Material shape, drawn in the draw phase.
 * shortcut: the content is not clipped to the shape, clip it if a child can reach the edge.
 */
@Composable
fun MdmMorphBox(
    shape: Shape,
    color: Color,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier.drawBehind {
                drawOutline(shape.createOutline(size, layoutDirection, this), color)
            },
        contentAlignment = contentAlignment,
        content = content,
    )
}

/** A shape that springs from the previous [target] to the new one when the target changes. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun rememberMorphShape(
    target: RoundedPolygon,
    spec: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.defaultSpatialSpec(),
): Shape {
    val previous = remember { mutableStateOf(target) }
    val morph = remember(target) { Morph(previous.value, target) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(target) {
        if (previous.value != target) {
            progress.snapTo(0f)
            progress.animateTo(1f, spec)
            previous.value = target
        }
    }
    return remember(morph) { MdmMorphShape(morph) { progress.value } }
}

/** A shape that keeps flowing from one Material shape to the next, settling on each one. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberCyclingMorphShape(shapes: List<RoundedPolygon>): Shape {
    val transition = rememberInfiniteTransition(label = "shapeMorph")
    val progress =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = shapes.size.toFloat(),
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = shapes.size * 3200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "shapeMorphProgress",
        )
    val morphs = remember(shapes) { List(shapes.size) { i -> Morph(shapes[i], shapes[(i + 1) % shapes.size]) } }
    return remember(morphs) { MdmCyclingMorphShape(morphs) { progress.value } }
}

/** Centred empty state: a big icon in a morphing shape, bold title, short subtitle and action. */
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
    val haptics = LocalHapticFeedback.current
    val shape =
        rememberCyclingMorphShape(
            remember {
                listOf(
                    MaterialShapes.Cookie4Sided,
                    MaterialShapes.Clover4Leaf,
                    MaterialShapes.Cookie9Sided,
                    MaterialShapes.Cookie12Sided,
                )
            }
        )
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MdmMorphBox(
            shape = shape,
            color = colors.primaryContainer,
            modifier = Modifier.size(76.dp),
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = colors.onPrimaryContainer,
                modifier = Modifier.size(34.dp),
            )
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
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onButtonClick()
            },
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
        ) {
            Text(buttonLabel, style = MaterialTheme.typography.labelLargeEmphasized, color = colors.onPrimary)
        }
        if (secondaryButtonLabel != null && onSecondaryButtonClick != null) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSecondaryButtonClick()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                border = BorderStroke(1.dp, colors.primary),
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
            ) {
                Text(secondaryButtonLabel, style = MaterialTheme.typography.labelLargeEmphasized, color = colors.primary)
            }
        }
    }
}

/** The shared switch look: primary track with a check thumb when on, outlined pill when off. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmSwitch(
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

/** A filled, rounded field with a floating label: the one text field look every dialog uses. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        singleLine = singleLine,
        isError = isError,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
        shape = RoundedCornerShape(16.dp),
        colors =
            TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerHigh,
                unfocusedContainerColor = colors.surfaceContainerHigh,
                disabledContainerColor = colors.surfaceContainerHigh,
                errorContainerColor = colors.surfaceContainerHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                cursorColor = colors.primary,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                disabledTextColor = colors.onSurfaceVariant,
                errorTextColor = colors.onSurface,
                focusedLabelColor = colors.primary,
                unfocusedLabelColor = colors.onSurfaceVariant,
                disabledLabelColor = colors.onSurfaceVariant,
                errorLabelColor = colors.error,
                focusedLeadingIconColor = colors.onSurfaceVariant,
                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                disabledLeadingIconColor = colors.onSurfaceVariant,
                errorLeadingIconColor = colors.onSurfaceVariant,
                focusedTrailingIconColor = colors.onSurfaceVariant,
                unfocusedTrailingIconColor = colors.onSurfaceVariant,
                disabledTrailingIconColor = colors.onSurfaceVariant,
                errorTrailingIconColor = colors.onSurfaceVariant,
                focusedPlaceholderColor = colors.onSurfaceVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant,
                disabledPlaceholderColor = colors.onSurfaceVariant,
                errorPlaceholderColor = colors.onSurfaceVariant,
            ),
    )
}

/** An alert dialog on the app's own surface, so the filled fields and option rows inside stand out. */
@Composable
fun MdmDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    title: @Composable () -> Unit,
    text: @Composable () -> Unit,
    dismissButton: (@Composable () -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        title = title,
        text = text,
        containerColor = MaterialTheme.colorScheme.surface,
    )
}

/** A short list of choices as a tidy dialog: the picked row is tinted and ticked. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmChoiceDialog(
    title: String,
    options: List<String>,
    selected: Int,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    MdmDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLargeEmphasized, color = colors.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                options.forEachIndexed { i, label ->
                    val on = i == selected
                    Surface(
                        onClick = { onPick(i) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (on) colors.secondaryContainer else colors.surfaceContainerHigh,
                        contentColor = if (on) colors.onSecondaryContainer else colors.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            if (on) {
                                Icon(
                                    painterResource(R.drawable.glyph_check),
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}
