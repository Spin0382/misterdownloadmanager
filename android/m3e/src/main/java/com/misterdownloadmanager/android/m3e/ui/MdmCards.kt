package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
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

/** Strong ease-out for UI entrances and press feedback: immediate movement, soft landing. */
val MdmEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** Quick ease-in for UI exits: starts at once and leaves. */
val MdmEaseIn = CubicBezierEasing(0.32f, 0f, 0.67f, 0f)

/** Strong ease-out for press contraction: immediate movement, soft landing. */
private val MdmPressEase = MdmEaseOut

/** Release spring for press feedback: a small visible overshoot, never past ~1.02. */
private val MdmReleaseSpring: FiniteAnimationSpec<Float> =
    spring<Float>(dampingRatio = 0.48f, stiffness = 620f)

/**
 * Press scale shared by every expressive control: contracts fast (100ms strong ease-out) while
 * held and springs back with a small bounce on release.
 *
 * Read the returned state only in the draw phase (`Modifier.graphicsLayer { ... }`, `drawBehind`)
 * so the animation never recomposes per frame. Prefer [mdmPressBounce] on clickable components.
 *
 * ```kotlin
 * val interaction = remember { MutableInteractionSource() }
 * Button(
 *     onClick = onClick,
 *     interactionSource = interaction,
 *     modifier = Modifier.mdmPressBounce(interaction),
 * ) { Text(tr("Add link")) }
 * ```
 */
@Composable
fun rememberPressScale(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    hapticFeedback: Boolean = false,
): State<Float> {
    val pressed by interactionSource.collectIsPressedAsState()
    val haptics = LocalHapticFeedback.current
    val active = pressed && enabled
    val pressSpec: FiniteAnimationSpec<Float> = tween<Float>(durationMillis = 100, easing = MdmPressEase)
    val transition = updateTransition(targetState = active, label = "pressBounce")
    if (hapticFeedback) {
        LaunchedEffect(active) {
            if (active) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
        }
    }
    return transition.animateFloat(
        transitionSpec = { if (targetState) pressSpec else MdmReleaseSpring },
        label = "pressScale",
    ) { down ->
        if (down) pressedScale else 1f
    }
}

/**
 * Applies the shared press feedback (fast contraction, spring bounce on release) to any clickable
 * component that accepts an `interactionSource` (Material buttons, `Surface(onClick)`,
 * `IconButton`, `FloatingActionButton`, `Switch`, or `Modifier.clickable(interactionSource = ...)`).
 * The scale is applied in the draw phase, so holding or releasing never recomposes the content.
 *
 * Pass [hapticFeedback] = true only where the click does not already fire its own haptic.
 */
@Composable
fun Modifier.mdmPressBounce(
    interactionSource: InteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.94f,
    hapticFeedback: Boolean = false,
): Modifier {
    val scale = rememberPressScale(interactionSource, enabled, pressedScale, hapticFeedback)
    return graphicsLayer {
        val s = scale.value
        scaleX = s
        scaleY = s
    }
}

/** The app's text button: the shared press bounce, a light tick and the theme's text button look. */
@Composable
fun MdmTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    TextButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, enabled = enabled, pressedScale = 0.94f),
        enabled = enabled,
        interactionSource = interaction,
        content = content,
    )
}

/** The compact tonal card the redesigned lists use: one row, tight padding, one 28dp shape. */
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
        val pressModifier = modifier.mdmPressBounce(interaction, pressedScale = 0.95f)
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

/** Eased in the middle but never stopped at the ends, so one shape flows straight into the next. */
private val MdmMorphEase = CubicBezierEasing(0.4f, 0.2f, 0.6f, 0.8f)

/**
 * A shape that keeps flowing from one Material shape to the next while turning slowly. The morph
 * and the rotation are read in the draw phase and share one cached [Path] and [Matrix], so the
 * cycle never recomposes and allocates nothing per frame. [MdmMorphBox] turns the canvas instead
 * of the path, which keeps the icon inside upright and the draw cheap.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private class MdmCyclingMorphShape(
    private val morphs: List<Morph>,
    private val progress: () -> Float,
    private val rotation: () -> Float,
) : Shape {
    private val matrix = Matrix()
    private val path = Path()

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        if (morphs.isEmpty()) return Outline.Rectangle(Rect(0f, 0f, size.width, size.height))
        val count = morphs.size
        val raw = progress()
        val value = raw - count * kotlin.math.floor(raw / count)
        val index = value.toInt().coerceIn(0, count - 1)
        val local = (value - index).coerceIn(0f, 1f)
        return morphOutline(morphs[index], MdmMorphEase.transform(local), size, matrix, path)
    }

    fun rotationDegrees(): Float = rotation()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun morphOutline(
    morph: Morph,
    progress: Float,
    size: Size,
    matrix: Matrix,
    path: Path,
): Outline {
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
                val outline = shape.createOutline(size, layoutDirection, this)
                val degrees = (shape as? MdmCyclingMorphShape)?.rotationDegrees() ?: 0f
                if (degrees != 0f) {
                    rotate(degrees = degrees, pivot = center) { drawOutline(outline, color) }
                } else {
                    drawOutline(outline, color)
                }
            },
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Soft Material shapes floating behind a screen's content: a large cookie at the top end, a clover
 * at the bottom start and a small primaryContainer cookie at the end. Paths are cached in
 * [drawWithCache] and use only theme roles ([MaterialTheme.colorScheme.surfaceContainerLow] and
 * [MaterialTheme.colorScheme.primaryContainer]), so nothing recomposes per frame and screens add
 * no raw colors.
 *
 * Apply [mdmShapeBackdrop] before padding or scrolling on the root container (or wrap it with
 * [MdmShapeBackdrop]); keep dialogs and bottom sheets on their own surfaces.
 */
@Composable
fun MdmShapeBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.mdmShapeBackdrop(), content = content)
}

/**
 * Draws the soft [MdmShapeBackdrop] shapes behind this modifier's content. Apply it before
 * padding or scrolling so the shapes stay pinned to the viewport.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.mdmShapeBackdrop(): Modifier {
    val colors = MaterialTheme.colorScheme
    val top = remember { MaterialShapes.Cookie12Sided.toPath() }
    val bottom = remember { MaterialShapes.Clover4Leaf.toPath() }
    val accent = remember { MaterialShapes.Cookie9Sided.toPath() }
    val low = colors.surfaceContainerLow
    val accentColor = colors.primaryContainer
    return drawWithCache {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            onDrawBehind {}
        } else {
            val topSize = 260.dp.toPx()
            val bottomSize = 232.dp.toPx()
            val accentSize = 88.dp.toPx()
            val topBlob = backdropPath(top, w - topSize * 0.58f, -topSize * 0.32f, topSize, topSize)
            val bottomBlob = backdropPath(bottom, -bottomSize * 0.36f, h - bottomSize * 0.58f, bottomSize, bottomSize)
            val accentBlob = backdropPath(accent, w - accentSize * 0.55f, h * 0.42f, accentSize, accentSize)
            onDrawBehind {
                drawPath(topBlob, low)
                drawPath(bottomBlob, low)
                drawPath(accentBlob, accentColor)
            }
        }
    }
}

private fun backdropPath(
    unitPath: Path,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
): Path {
    val matrix = Matrix()
    matrix.translate(left, top)
    matrix.scale(width, height)
    val path = Path()
    path.addPath(unitPath)
    path.transform(matrix)
    return path
}

private class MdmShapeTarget(var value: RoundedPolygon)

/** A shape that springs from the previous [target] to the new one when the target changes. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun rememberMorphShape(
    target: RoundedPolygon,
    spec: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.fastSpatialSpec(),
): Shape {
    val previous = remember { MdmShapeTarget(target) }
    val morph = remember(target) { Morph(previous.value, target) }
    val progress = remember(target) { Animatable(0f) }
    LaunchedEffect(morph) {
        if (previous.value != target) {
            previous.value = target
            progress.animateTo(1f, spec)
        }
    }
    return remember(morph) { MdmMorphShape(morph) { progress.value } }
}

/** Duration of one continuous morph between two consecutive shapes. */
private const val MdmMorphStepMillis = 2400

/** One slow full turn of a cycling shape. */
private const val MdmMorphRotationMillis = 18_000

/**
 * A shape that keeps flowing from one Material shape to the next, with no hold at each shape,
 * while turning slowly and continuously (one full turn every [rotationMillis] ms by default).
 * Both the morph and the rotation run in the draw phase, so callers never recompose per frame.
 * The cycle wraps seamlessly: the last shape flows into the first one.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun rememberCyclingMorphShape(
    shapes: List<RoundedPolygon>,
    rotate: Boolean = true,
    rotationMillis: Int = MdmMorphRotationMillis,
): Shape {
    val transition = rememberInfiniteTransition(label = "shapeMorph")
    val count = shapes.size.coerceAtLeast(1)
    val progress =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = count.toFloat(),
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = count * MdmMorphStepMillis, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "shapeMorphProgress",
        )
    val rotation =
        if (rotate) {
            transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec =
                    infiniteRepeatable(
                        animation =
                            tween(
                                durationMillis = rotationMillis.coerceAtLeast(1),
                                easing = LinearEasing,
                            ),
                        repeatMode = RepeatMode.Restart,
                    ),
                label = "shapeRotation",
            )
        } else {
            null
        }
    val morphs = remember(shapes) { List(shapes.size) { i -> Morph(shapes[i], shapes[(i + 1) % shapes.size]) } }
    return remember(morphs, rotation) {
        MdmCyclingMorphShape(
            morphs = morphs,
            progress = { progress.value },
            rotation = { rotation?.value ?: 0f },
        )
    }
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
    val primaryInteraction = remember { MutableInteractionSource() }
    val secondaryInteraction = remember { MutableInteractionSource() }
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
            modifier = Modifier.mdmPressBounce(primaryInteraction),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                ),
            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
            interactionSource = primaryInteraction,
        ) {
            Text(buttonLabel, style = MaterialTheme.typography.labelLargeEmphasized, color = colors.onPrimary)
        }
        if (secondaryButtonLabel != null && onSecondaryButtonClick != null) {
            OutlinedButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onSecondaryButtonClick()
                },
                modifier = Modifier.mdmPressBounce(secondaryInteraction),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                border = BorderStroke(1.dp, colors.primary),
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                interactionSource = secondaryInteraction,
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
    interactionSource: MutableInteractionSource? = null,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = interactionSource ?: remember { MutableInteractionSource() }
    val bounceModifier =
        if (onCheckedChange != null) modifier.mdmPressBounce(interaction, enabled = enabled) else modifier
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = bounceModifier,
        enabled = enabled,
        interactionSource = interaction,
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
                    val pop = remember { Animatable(0.6f) }
                    LaunchedEffect(Unit) {
                        pop.animateTo(1f, MdmReleaseSpring)
                    }
                    Icon(
                        painterResource(R.drawable.glyph_check),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer {
                                val s = pop.value
                                scaleX = s
                                scaleY = s
                            },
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
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val focusProgress by
        animateFloatAsState(
            targetValue = if (focused && enabled) 1f else 0f,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "fieldFocus",
        )
    val outlineColor = if (isError) colors.error else colors.primary
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier =
            modifier.drawWithContent {
                drawContent()
                val progress = focusProgress
                if (progress > 0.01f) {
                    val stroke = 1.5.dp.toPx()
                    val inset = stroke / 2f
                    drawRoundRect(
                        color = outlineColor,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - stroke, size.height - stroke),
                        cornerRadius = CornerRadius(16.dp.toPx()),
                        style = Stroke(width = stroke),
                        alpha = progress,
                    )
                }
            },
        enabled = enabled,
        singleLine = singleLine,
        isError = isError,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interaction,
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
    val haptics = LocalHapticFeedback.current
    MdmDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLargeEmphasized, color = colors.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                options.forEachIndexed { i, label ->
                    val on = i == selected
                    val interaction = remember { MutableInteractionSource() }
                    val container by
                        animateColorAsState(
                            targetValue = if (on) colors.secondaryContainer else colors.surfaceContainerHigh,
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "choiceRow",
                        )
                    val content by
                        animateColorAsState(
                            targetValue = if (on) colors.onSecondaryContainer else colors.onSurface,
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "choiceRowContent",
                        )
                    val tick by
                        animateFloatAsState(
                            targetValue = if (on) 1f else 0f,
                            animationSpec = MdmReleaseSpring,
                            label = "choiceTick",
                        )
                    Surface(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onPick(i)
                        },
                        modifier = Modifier.fillMaxWidth().mdmPressBounce(interaction, pressedScale = 0.97f),
                        shape = RoundedCornerShape(14.dp),
                        color = container,
                        contentColor = content,
                        interactionSource = interaction,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Icon(
                                painterResource(R.drawable.glyph_check),
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        val t = tick
                                        alpha = t.coerceIn(0f, 1f)
                                        val s = 0.6f + 0.4f * t
                                        scaleX = s
                                        scaleY = s
                                    },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}
