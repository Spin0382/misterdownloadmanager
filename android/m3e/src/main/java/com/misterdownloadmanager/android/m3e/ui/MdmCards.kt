package com.misterdownloadmanager.android.m3e.ui

import android.animation.ValueAnimator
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
import androidx.compose.material3.ColorScheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.MutableCubic
import androidx.graphics.shapes.RoundedPolygon
import com.misterdownloadmanager.android.m3e.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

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

/** Which screen composition [mdmShapeBackdrop] draws: same shape family, a pose per screen. */
enum class MdmBackdropVariant {
    Home,
    Downloads,
    Empty,
    Queues,
    QueuePage,
    Settings,
    SettingsSection,
    Welcome,
}

/**
 * Expressive Material shapes floating behind a screen's content, composed per [variant]: large
 * organic shapes partly off the window in layered theme tones (`surfaceContainer` to
 * `surfaceContainerLow` for depth, `surfaceContainerHigh` fading to `surfaceContainerLow` for a
 * closer glow, and one contained `primaryContainer` to `secondaryContainer` accent that keeps
 * flowing between Material shapes). Everything is drawn in the draw phase with cached paths and
 * brushes; the shapes turn and drift slowly, mirror in RTL and hold still when the system turns
 * animations off, so nothing recomposes or allocates per frame and screens add no raw colors.
 *
 * Apply [mdmShapeBackdrop] before padding or scrolling on the root container (or wrap it with
 * [MdmShapeBackdrop]) so the shapes stay pinned to the window; keep dialogs and bottom sheets on
 * their own surfaces.
 */
@Composable
fun MdmShapeBackdrop(
    modifier: Modifier = Modifier,
    variant: MdmBackdropVariant = MdmBackdropVariant.Home,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.mdmShapeBackdrop(variant), content = content)
}

/**
 * Draws the [variant]'s [MdmShapeBackdrop] layers behind this modifier's content. Apply it before
 * padding or scrolling so the shapes stay pinned to the window instead of scrolling with content.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.mdmShapeBackdrop(variant: MdmBackdropVariant = MdmBackdropVariant.Home): Modifier {
    val colors = MaterialTheme.colorScheme
    val layers = remember(variant) { backdropLayers(variant) }
    val unitPaths = layers.map { layer -> layer.shapes.map { it.toPath() } }
    val morphs =
        remember(variant, layers) {
            layers.map { layer ->
                if (layer.shapes.size > 1) {
                    Array(layer.shapes.size) { index ->
                        Morph(layer.shapes[index], layer.shapes[(index + 1) % layer.shapes.size])
                    }
                } else {
                    null
                }
            }
        }
    val clock = rememberBackdropClock()
    return drawWithCache {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) {
            onDrawBehind {}
        } else {
            val shapes =
                Array(layers.size) { index ->
                    val layer = layers[index]
                    val sizePx = layer.sizeDp.dp.toPx()
                    val layerMorphs = morphs[index]
                    val path = Path()
                    if (layerMorphs == null) {
                        path.addPath(unitPaths[index][0])
                        val matrix = Matrix()
                        matrix.translate(-sizePx / 2f, -sizePx / 2f)
                        matrix.scale(sizePx, sizePx)
                        path.transform(matrix)
                    }
                    val center = layer.center.color(colors)
                    val edge = layer.edge.color(colors)
                    val brush: Brush =
                        if (layer.center == layer.edge) {
                            SolidColor(center)
                        } else {
                            Brush.radialGradient(
                                colors = listOf(center, edge),
                                center = Offset.Zero,
                                radius = sizePx * 0.55f,
                            )
                        }
                    BackdropShape(
                        path = path,
                        morphs = layerMorphs,
                        brush = brush,
                        x = layer.x * w,
                        y = layer.y * h,
                        sizePx = sizePx,
                        matrix = Matrix(),
                        cubic = MutableCubic(),
                        rotation = layer.rotation,
                        spin = if (layer.spinSeconds != 0f) 360f / layer.spinSeconds else 0f,
                        driftPx = layer.driftDp.dp.toPx(),
                        driftRate = if (layer.driftSeconds != 0f) (2.0 * PI / layer.driftSeconds).toFloat() else 0f,
                        phase = layer.phase,
                        morphCycleSeconds =
                            if (layerMorphs != null) layer.shapes.size * layer.morphStepMillis / 1000f else 0f,
                    )
                }
            onDrawBehind {
                val seconds = clock()
                if (layoutDirection == LayoutDirection.Rtl) {
                    scale(scaleX = -1f, scaleY = 1f, pivot = Offset(w / 2f, h / 2f)) {
                        drawBackdropShapes(shapes, seconds)
                    }
                } else {
                    drawBackdropShapes(shapes, seconds)
                }
            }
        }
    }
}

private enum class BackdropTone { Low, Container, High, Primary, Secondary }

private fun BackdropTone.color(colors: ColorScheme): Color =
    when (this) {
        BackdropTone.Low -> colors.surfaceContainerLow
        BackdropTone.Container -> colors.surfaceContainer
        BackdropTone.High -> colors.surfaceContainerHigh
        BackdropTone.Primary -> colors.primaryContainer
        BackdropTone.Secondary -> colors.secondaryContainer
    }

private class BackdropLayer(
    val shapes: List<RoundedPolygon>,
    val x: Float,
    val y: Float,
    val sizeDp: Float,
    val center: BackdropTone,
    val edge: BackdropTone,
    val rotation: Float,
    val spinSeconds: Float,
    val driftDp: Float,
    val driftSeconds: Float,
    val phase: Float,
    val morphStepMillis: Int,
)

private class BackdropShape(
    val path: Path,
    val morphs: Array<Morph>?,
    val brush: Brush,
    val x: Float,
    val y: Float,
    val sizePx: Float,
    val matrix: Matrix,
    val cubic: MutableCubic,
    val rotation: Float,
    val spin: Float,
    val driftPx: Float,
    val driftRate: Float,
    val phase: Float,
    val morphCycleSeconds: Float,
)

/** A soft glow layer: [center] to [edge] radial tones, turning and drifting slowly. */
private fun glow(
    shape: RoundedPolygon,
    x: Float,
    y: Float,
    sizeDp: Float,
    center: BackdropTone,
    edge: BackdropTone = center,
    rotation: Float = 0f,
    spinSeconds: Float = 0f,
    driftDp: Float = 0f,
    driftSeconds: Float = 0f,
    phase: Float = 0f,
): BackdropLayer =
    BackdropLayer(
        shapes = listOf(shape),
        x = x,
        y = y,
        sizeDp = sizeDp,
        center = center,
        edge = edge,
        rotation = rotation,
        spinSeconds = spinSeconds,
        driftDp = driftDp,
        driftSeconds = driftSeconds,
        phase = phase,
        morphStepMillis = 0,
    )

/** The brand-green accent: flows from one Material shape to the next with no stop at each one. */
private fun morph(
    shapes: List<RoundedPolygon>,
    x: Float,
    y: Float,
    sizeDp: Float,
    rotation: Float = 0f,
    spinSeconds: Float = 0f,
    driftDp: Float = 0f,
    driftSeconds: Float = 0f,
    phase: Float = 0f,
): BackdropLayer =
    BackdropLayer(
        shapes = shapes,
        x = x,
        y = y,
        sizeDp = sizeDp,
        center = BackdropTone.Primary,
        edge = BackdropTone.Secondary,
        rotation = rotation,
        spinSeconds = spinSeconds,
        driftDp = driftDp,
        driftSeconds = driftSeconds,
        phase = phase,
        morphStepMillis = MdmBackdropMorphStepMillis,
    )

/** Long enough for the eye to read it as ambient life, never as a playing animation. */
private const val MdmBackdropClockSeconds = 840f

private const val MdmBackdropMorphStepMillis = 14_000

/**
 * Positions are fractions of the window (x from the start edge, mirrored in RTL), so the shapes
 * live in the window rather than in the 560dp content column. Spin, drift and morph periods divide
 * [MdmBackdropClockSeconds] so the loop restarts seamlessly.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private fun backdropLayers(variant: MdmBackdropVariant): List<BackdropLayer> =
    when (variant) {
        MdmBackdropVariant.Home ->
            listOf(
                glow(
                    MaterialShapes.Cookie12Sided, x = 1.02f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = 18f, spinSeconds = 280f, driftDp = 8f, driftSeconds = 70f, phase = 0.6f,
                ),
                glow(
                    MaterialShapes.Clover4Leaf, x = -0.06f, y = 0.92f, sizeDp = 320f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = -12f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 1.7f,
                ),
                morph(
                    listOf(MaterialShapes.Cookie12Sided, MaterialShapes.Clover4Leaf, MaterialShapes.SoftBurst),
                    x = 1.00f, y = 0.96f, sizeDp = 340f,
                    rotation = 8f, spinSeconds = 280f, driftDp = 6f, driftSeconds = 105f, phase = 0.3f,
                ),
                glow(
                    MaterialShapes.Cookie9Sided, x = -0.03f, y = 0.87f, sizeDp = 84f,
                    center = BackdropTone.Secondary,
                    rotation = 15f, spinSeconds = -140f, driftDp = 6f, driftSeconds = 70f, phase = 2.1f,
                ),
            )
        MdmBackdropVariant.Downloads ->
            listOf(
                glow(
                    MaterialShapes.Clover8Leaf, x = 0.02f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = -18f, spinSeconds = 210f, driftDp = 8f, driftSeconds = 70f, phase = 0.5f,
                ),
                glow(
                    MaterialShapes.Cookie12Sided, x = 1.04f, y = 0.92f, sizeDp = 300f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = 30f, spinSeconds = 210f, driftDp = 10f, driftSeconds = 84f, phase = 2.4f,
                ),
                morph(
                    listOf(MaterialShapes.SoftBurst, MaterialShapes.Clover4Leaf, MaterialShapes.Cookie9Sided),
                    x = -0.02f, y = 0.96f, sizeDp = 330f,
                    rotation = -14f, spinSeconds = -280f, driftDp = 6f, driftSeconds = 105f, phase = 1.1f,
                ),
                glow(
                    MaterialShapes.Sunny, x = 1.03f, y = 0.50f, sizeDp = 88f,
                    center = BackdropTone.Secondary,
                    rotation = 12f, spinSeconds = 140f, driftDp = 6f, driftSeconds = 84f, phase = 0.9f,
                ),
            )
        MdmBackdropVariant.Empty ->
            listOf(
                glow(
                    MaterialShapes.Cookie12Sided, x = 0.02f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = -12f, spinSeconds = 280f, driftDp = 8f, driftSeconds = 70f, phase = 0.5f,
                ),
                glow(
                    MaterialShapes.Clover8Leaf, x = 1.04f, y = 0.25f, sizeDp = 260f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = 24f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 1.8f,
                ),
                morph(
                    listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Cookie12Sided, MaterialShapes.Clover4Leaf),
                    x = 0.98f, y = 0.97f, sizeDp = 340f,
                    rotation = 8f, spinSeconds = 280f, driftDp = 6f, driftSeconds = 105f, phase = 0.4f,
                ),
                glow(
                    MaterialShapes.Clover4Leaf, x = -0.04f, y = 0.92f, sizeDp = 280f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = -18f, spinSeconds = 210f, driftDp = 10f, driftSeconds = 84f, phase = 2.6f,
                ),
                glow(
                    MaterialShapes.Sunny, x = -0.02f, y = 0.52f, sizeDp = 88f,
                    center = BackdropTone.Secondary,
                    rotation = 10f, spinSeconds = -140f, driftDp = 6f, driftSeconds = 70f, phase = 1.2f,
                ),
            )
        MdmBackdropVariant.Queues ->
            listOf(
                glow(
                    MaterialShapes.Cookie9Sided, x = -0.04f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = 10f, spinSeconds = 210f, driftDp = 8f, driftSeconds = 70f, phase = 0.2f,
                ),
                glow(
                    MaterialShapes.Clover8Leaf, x = 1.05f, y = 0.25f, sizeDp = 260f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = -24f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 1.4f,
                ),
                morph(
                    listOf(MaterialShapes.Clover4Leaf, MaterialShapes.Cookie12Sided, MaterialShapes.Cookie9Sided),
                    x = 1.00f, y = 0.96f, sizeDp = 320f,
                    rotation = -8f, spinSeconds = 280f, driftDp = 6f, driftSeconds = 105f, phase = 0.7f,
                ),
                glow(
                    MaterialShapes.Cookie6Sided, x = -0.02f, y = 0.75f, sizeDp = 84f,
                    center = BackdropTone.Secondary,
                    rotation = 18f, spinSeconds = -140f, driftDp = 6f, driftSeconds = 70f, phase = 1.9f,
                ),
            )
        MdmBackdropVariant.QueuePage ->
            listOf(
                glow(
                    MaterialShapes.Clover8Leaf, x = 1.06f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = 20f, spinSeconds = 280f, driftDp = 8f, driftSeconds = 70f, phase = 0.8f,
                ),
                glow(
                    MaterialShapes.Cookie12Sided, x = -0.06f, y = 0.34f, sizeDp = 240f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = -15f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 2.0f,
                ),
                morph(
                    listOf(MaterialShapes.Cookie12Sided, MaterialShapes.Cookie9Sided, MaterialShapes.SoftBurst),
                    x = 0.98f, y = 0.98f, sizeDp = 300f,
                    rotation = 12f, spinSeconds = 280f, driftDp = 6f, driftSeconds = 105f, phase = 0.2f,
                ),
                glow(
                    MaterialShapes.Cookie9Sided, x = -0.03f, y = 0.16f, sizeDp = 80f,
                    center = BackdropTone.Secondary,
                    rotation = -10f, spinSeconds = 140f, driftDp = 6f, driftSeconds = 84f, phase = 1.5f,
                ),
            )
        MdmBackdropVariant.Settings ->
            listOf(
                glow(
                    MaterialShapes.Cookie12Sided, x = -0.06f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = -16f, spinSeconds = 280f, driftDp = 8f, driftSeconds = 70f, phase = 0.3f,
                ),
                glow(
                    MaterialShapes.Clover8Leaf, x = 1.06f, y = 0.56f, sizeDp = 240f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = 22f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 1.2f,
                ),
                morph(
                    listOf(MaterialShapes.Cookie9Sided, MaterialShapes.SoftBurst, MaterialShapes.Clover4Leaf),
                    x = 1.00f, y = 0.98f, sizeDp = 320f,
                    rotation = -10f, spinSeconds = 280f, driftDp = 6f, driftSeconds = 105f, phase = 0.6f,
                ),
                glow(
                    MaterialShapes.Cookie6Sided, x = -0.03f, y = 0.86f, sizeDp = 84f,
                    center = BackdropTone.Secondary,
                    rotation = 16f, spinSeconds = 140f, driftDp = 6f, driftSeconds = 70f, phase = 2.2f,
                ),
            )
        MdmBackdropVariant.SettingsSection ->
            listOf(
                glow(
                    MaterialShapes.Cookie9Sided, x = 1.06f, y = 0.26f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = 14f, spinSeconds = 210f, driftDp = 8f, driftSeconds = 70f, phase = 0.9f,
                ),
                glow(
                    MaterialShapes.Clover4Leaf, x = -0.05f, y = 0.42f, sizeDp = 250f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = -16f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 2.3f,
                ),
                morph(
                    listOf(MaterialShapes.SoftBurst, MaterialShapes.Cookie12Sided, MaterialShapes.Cookie9Sided),
                    x = -0.02f, y = 0.97f, sizeDp = 320f,
                    rotation = 10f, spinSeconds = -280f, driftDp = 6f, driftSeconds = 105f, phase = 1.0f,
                ),
                glow(
                    MaterialShapes.Sunny, x = 1.03f, y = 0.72f, sizeDp = 80f,
                    center = BackdropTone.Secondary,
                    rotation = 14f, spinSeconds = 140f, driftDp = 6f, driftSeconds = 70f, phase = 2.0f,
                ),
            )
        MdmBackdropVariant.Welcome ->
            listOf(
                glow(
                    MaterialShapes.Cookie12Sided, x = -0.02f, y = 0.10f, sizeDp = 280f,
                    center = BackdropTone.Container, edge = BackdropTone.Low,
                    rotation = -10f, spinSeconds = 280f, driftDp = 8f, driftSeconds = 70f, phase = 0.6f,
                ),
                glow(
                    MaterialShapes.Clover8Leaf, x = 1.04f, y = 0.94f, sizeDp = 300f,
                    center = BackdropTone.High, edge = BackdropTone.Low,
                    rotation = 20f, spinSeconds = -210f, driftDp = 10f, driftSeconds = 84f, phase = 1.9f,
                ),
                morph(
                    listOf(MaterialShapes.Cookie9Sided, MaterialShapes.Clover4Leaf, MaterialShapes.Cookie12Sided),
                    x = -0.04f, y = 1.03f, sizeDp = 280f,
                    rotation = 6f, spinSeconds = 280f, driftDp = 6f, driftSeconds = 105f, phase = 0.3f,
                ),
                glow(
                    MaterialShapes.Sunny, x = 1.03f, y = 0.36f, sizeDp = 84f,
                    center = BackdropTone.Secondary,
                    rotation = 14f, spinSeconds = 140f, driftDp = 6f, driftSeconds = 70f, phase = 2.0f,
                ),
            )
    }

@Composable
private fun rememberBackdropClock(): () -> Float {
    val inspection = LocalInspectionMode.current
    val animate =
        remember(inspection) {
            !inspection && runCatching { ValueAnimator.areAnimatorsEnabled() }.getOrDefault(true)
        }
    if (!animate) return remember { { 0f } }
    val transition = rememberInfiniteTransition(label = "backdropClock")
    val clock =
        transition.animateFloat(
            initialValue = 0f,
            targetValue = MdmBackdropClockSeconds,
            animationSpec =
                infiniteRepeatable(
                    animation =
                        tween(
                            durationMillis = (MdmBackdropClockSeconds * 1000f).toInt(),
                            easing = LinearEasing,
                        ),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "backdropSeconds",
        )
    return remember(clock) { { clock.value } }
}

private fun DrawScope.drawBackdropShapes(shapes: Array<BackdropShape>, seconds: Float) {
    shapes.forEach { item ->
        val morphs = item.morphs
        if (morphs != null) {
            val count = morphs.size
            val cycle = seconds / item.morphCycleSeconds
            val cyclePhase = cycle - floor(cycle)
            val step = cyclePhase * count
            val stepIndex = step.toInt().coerceIn(0, count - 1)
            val local = (step - stepIndex).coerceIn(0f, 1f)
            val progress = MdmMorphEase.transform(local)
            val path = item.path
            path.rewind()
            var first = true
            morphs[stepIndex].forEachCubic(progress, item.cubic) { cubic ->
                if (first) {
                    path.moveTo(cubic.anchor0X, cubic.anchor0Y)
                    first = false
                }
                path.cubicTo(
                    cubic.control0X,
                    cubic.control0Y,
                    cubic.control1X,
                    cubic.control1Y,
                    cubic.anchor1X,
                    cubic.anchor1Y,
                )
            }
            path.close()
            val matrix = item.matrix
            matrix.reset()
            matrix.translate(-item.sizePx / 2f, -item.sizePx / 2f)
            matrix.scale(item.sizePx, item.sizePx)
            path.transform(matrix)
        }
        val drift = item.phase + seconds * item.driftRate
        val cx = item.x + sin(drift) * item.driftPx
        val cy = item.y + cos(drift) * item.driftPx * 0.7f
        val degrees = item.rotation + seconds * item.spin
        translate(left = cx, top = cy) {
            rotate(degrees = degrees, pivot = Offset.Zero) {
                drawPath(item.path, item.brush)
            }
        }
    }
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
