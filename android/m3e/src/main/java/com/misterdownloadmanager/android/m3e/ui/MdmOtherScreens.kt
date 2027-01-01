package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.mdmTnum
import org.json.JSONArray
import org.json.JSONObject

@Immutable
data class MdmQueue(
    val name: String,
    val running: Boolean,
    val count: Int,
    val items: List<String> = emptyList(),
    val filesAtOnce: Int = 4,
    val sync: Boolean = false,
    val startAt: String? = null,
    val stopAt: String? = null,
    val days: List<Boolean> = List(7) { true },
    val startOnStartup: Boolean = false,
    val retries: Int? = null,
    val exitWhenDone: Boolean = false,
    val builtin: Boolean = false,
    val stateLine: String = "",
    val itemIds: List<Int> = emptyList(),
    val itemStates: List<String> = emptyList(),
    /** Real progress (0..1) of the queue's downloads while it runs, or null when unknown. */
    val progress: Float? = null,
    /** Current total speed in bytes per second of the queue's running downloads. */
    val speed: Long = 0,
)

private fun startAtArray(time: String?): Any {
    if (time.isNullOrBlank()) return JSONObject.NULL
    val parts = time.split(":")
    val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    val s = parts.getOrNull(2)?.toIntOrNull() ?: 0
    return JSONArray().put(h).put(m).put(s)
}

@Composable
private fun queueLine(q: MdmQueue): String {
    val count = tr("{n} downloads").replace("{n}", q.count.toString())
    val base = if (q.stateLine.isNotBlank()) q.stateLine else count
    val sched =
        when {
            q.startAt != null && q.days.all { it } -> " · $base · ${q.startAt}"
            q.startAt != null -> " · $base · ${q.startAt} (${q.days.count { it }} d)"
            else -> " · $base"
        }
    return if (sched.startsWith(" · ")) sched.removePrefix(" · ") else sched
}

@Composable
private fun queueDisplayName(q: MdmQueue): String =
    if (q.builtin || q.name == "Main download queue" || q.name == "Synchronization queue") tr(q.name)
    else q.name

@Composable
private fun queueSpeedText(bytesPerSecond: Long): String {
    if (bytesPerSecond <= 0L) return "0 B/s"
    val locale = LocalMdmStrings.current?.locale ?: MdmStrings.locale
    val units = listOf("B/s", "KB/s", "MB/s", "GB/s")
    var value = bytesPerSecond.toDouble()
    var index = 0
    while (value >= 1024.0 && index < units.lastIndex) {
        value /= 1024.0
        index++
    }
    return if (index == 0) String.format(locale, "%d %s", bytesPerSecond, units[0])
    else String.format(locale, "%.1f %s", value, units[index])
}

@Composable
private fun QueueProgressLine(q: MdmQueue, style: TextStyle) {
    val progress = q.progress
    val speed = q.speed
    if (progress == null && speed <= 0L) return
    val colors = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (progress != null) {
            val percent = (progress * 100f).toInt().coerceIn(0, 100)
            Text(
                "$percent%".ltrIsolated(),
                style = style,
                color = colors.primary,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (progress != null && speed > 0L) {
            Text(
                "·",
                style = style,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
            )
        }
        if (speed > 0L) {
            Text(
                queueSpeedText(speed).ltrIsolated(),
                style = style,
                color = colors.primary,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun HapticFeedback.tick() {
    performHapticFeedback(HapticFeedbackType.SegmentTick)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Modifier.pressBounce(interaction: MutableInteractionSource, pressedScale: Float = 0.96f): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) pressedScale else 1f,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "queuePress",
        )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    colors: ButtonColors? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.tick()
            onClick()
        },
        modifier = modifier.pressBounce(interaction),
        enabled = enabled,
        colors = colors ?: ButtonDefaults.buttonColors(),
        shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
        interactionSource = interaction,
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueOutlinedButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    @DrawableRes icon: Int? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
) {
    val colors = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val haptics = LocalHapticFeedback.current
    OutlinedButton(
        onClick = {
            haptics.tick()
            onClick()
        },
        modifier = modifier.pressBounce(interaction),
        enabled = enabled,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor ?: colors.primary),
        border = BorderStroke(1.dp, borderColor ?: colors.outline),
        shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
        interactionSource = interaction,
    ) {
        if (icon != null) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            maxLines = 1,
            softWrap = false,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueBackdrop(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val edge = if (rtl) -1f else 1f
    val cookie = remember { MaterialShapes.Cookie9Sided.toShape() }
    val clover = remember { MaterialShapes.Clover4Leaf.toShape() }
    val burst = remember { MaterialShapes.SoftBurst.toShape() }
    Box(modifier = modifier.clipToBounds()) {
        MdmMorphBox(
            shape = cookie,
            color = colors.surfaceContainer,
            modifier =
                Modifier.size(240.dp)
                    .align(Alignment.TopEnd)
                    .offset(x = 96.dp * edge, y = (-84).dp),
        ) {}
        MdmMorphBox(
            shape = clover,
            color = colors.surfaceContainerLow,
            modifier =
                Modifier.size(200.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-76).dp * edge, y = 84.dp),
        ) {}
        MdmMorphBox(
            shape = burst,
            color = colors.surfaceContainerLow,
            modifier =
                Modifier.size(116.dp)
                    .align(Alignment.TopStart)
                    .offset(x = (-38).dp * edge, y = 188.dp),
        ) {}
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmQueuesScreen(
    queues: List<MdmQueue>,
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onAddTorrent: (() -> Unit)? = null,
    onStart: (MdmQueue) -> Unit = {},
    onStop: (MdmQueue) -> Unit = {},
    onNewQueue: (String) -> Unit = {},
    onDeleteQueue: (MdmQueue) -> Unit = {},
    onUpdateQueue: (String, String) -> Unit = { _, _ -> },
    onRemoveMember: (String, Int) -> Unit = { _, _ -> },
    exactAlarmsAllowed: Boolean = true,
    onAllowExactAlarms: () -> Unit = {},
    notice: (@Composable () -> Unit)? = null,
    initialOpenQueue: String? = null,
) {
    var showNewQueue by remember { mutableStateOf(false) }
    var newQueueName by remember { mutableStateOf("") }
    var openName by rememberSaveable { mutableStateOf(initialOpenQueue) }
    var deleteAsk by remember { mutableStateOf<MdmQueue?>(null) }
    fun openNewQueue() {
        newQueueName = ""
        showNewQueue = true
    }
    fun crear() {
        if (newQueueName.isBlank()) return
        val name = newQueueName.trim()
        onNewQueue(name)
        openName = name
        showNewQueue = false
    }
    val open = openName?.let { n -> queues.firstOrNull { it.name == n } }
    val queueBack = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(
        state = queueBack,
        isBackEnabled = open != null,
        onBackCompleted = { openName = null },
    )
    if (open != null) {
        QueuePage(
            queue = open,
            onBack = { openName = null },
            onTab = onTab,
            onStart = { onStart(open) },
            onStop = { onStop(open) },
            onUpdate = { patch -> onUpdateQueue(open.name, patch) },
            onRemoveMember = { id -> onRemoveMember(open.name, id) },
            onDelete = {
                deleteAsk = open
            },
            exactAlarmsAllowed = exactAlarmsAllowed,
            onAllowExactAlarms = onAllowExactAlarms,
            modifier =
                Modifier.graphicsLayer {
                    val transition = queueBack.transitionState
                    val progress =
                        (transition as? NavigationEventTransitionState.InProgress)?.latestEvent?.progress ?: 0f
                    val scale = 1f - progress * 0.06f
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - progress * 0.35f
                },
        )
    } else {
        MdmShell(
            tab = MdmTab.Queues,
            onTab = onTab,
            notice = notice,
        ) { inner ->
            Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                QueueBackdrop(Modifier.matchParentSize())
                if (queues.isEmpty()) {
                    Box(
                        modifier =
                            Modifier.fillMaxSize()
                                .padding(bottom = LocalMdmFloatingNavInset.current)
                                .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(modifier = Modifier.widthIn(max = 560.dp)) {
                            EmptyQueues(onAddLink = onAddLink, onNewQueue = { openNewQueue() })
                        }
                    }
                } else {
                    Column(
                        modifier =
                            Modifier.fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .widthIn(max = 560.dp)
                                    .align(Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Spacer(Modifier.height(4.dp))
                            queues.forEach { queue ->
                                QueueCard(
                                    queue = queue,
                                    onOpen = { openName = queue.name },
                                    onStart = { onStart(queue) },
                                    onStop = { onStop(queue) },
                                )
                            }
                            QueueButton(
                                label = tr("New queue"),
                                onClick = { openNewQueue() },
                                modifier = Modifier.fillMaxWidth(),
                                icon = R.drawable.glyph_add,
                                colors = ButtonDefaults.filledTonalButtonColors(),
                            )
                            Spacer(Modifier.height(LocalMdmFloatingNavInset.current + 16.dp))
                        }
                    }
                }
            }
        }
    }
    if (showNewQueue) {
        val colors = MaterialTheme.colorScheme
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val haptics = LocalHapticFeedback.current
        val closeInteraction = remember { MutableInteractionSource() }
        ModalBottomSheet(
            onDismissRequest = { showNewQueue = false },
            sheetState = sheetState,
            containerColor = colors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .imePadding()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    MdmMorphBox(
                        shape = remember { MaterialShapes.Cookie9Sided.toShape() },
                        color = colors.primaryContainer,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Icon(
                            painterResource(R.drawable.glyph_queues_filled),
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Text(
                        tr("New queue"),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = {
                            haptics.tick()
                            showNewQueue = false
                        },
                        modifier = Modifier.pressBounce(closeInteraction, 0.9f),
                        interactionSource = closeInteraction,
                    ) {
                        Icon(
                            painterResource(R.drawable.glyph_close),
                            contentDescription = tr("Close"),
                            tint = colors.onSurfaceVariant,
                        )
                    }
                }
                MdmTextField(
                    value = newQueueName,
                    onValueChange = { newQueueName = it },
                    label = tr("Queue name"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { crear() }),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    QueueOutlinedButton(
                        label = tr("Cancel"),
                        onClick = { showNewQueue = false },
                        modifier = Modifier.weight(1f),
                    )
                    QueueButton(
                        label = tr("Create"),
                        onClick = { crear() },
                        modifier = Modifier.weight(1f),
                        enabled = newQueueName.isNotBlank(),
                    )
                }
            }
        }
    }
    deleteAsk?.let { q ->
        val colors = MaterialTheme.colorScheme
        MdmDialog(
            onDismissRequest = { deleteAsk = null },
            title = {
                Text(
                    tr("Delete queue"),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = colors.onSurface,
                )
            },
            text = {
                Text(
                    tr("Delete the queue \"{queue}\"? Its downloads stay in the list.").replace("{queue}", q.name),
                    color = colors.onSurfaceVariant,
                )
            },
            confirmButton = {
                QueueButton(
                    label = tr("Delete"),
                    onClick = {
                        onDeleteQueue(q)
                        deleteAsk = null
                        if (openName == q.name) openName = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.error, contentColor = colors.onError),
                )
            },
            dismissButton = { QueueOutlinedButton(label = tr("Cancel"), onClick = { deleteAsk = null }) },
        )
    }
}

@Composable
private fun EmptyQueues(onAddLink: () -> Unit, onNewQueue: () -> Unit) {
    MdmEmptyState(
        icon = R.drawable.glyph_queues_filled,
        title = tr("No queues yet"),
        subtitle = tr("Add a link or create a queue to organize your downloads."),
        buttonLabel = tr("New queue"),
        onButtonClick = onNewQueue,
        secondaryButtonLabel = tr("Add link"),
        onSecondaryButtonClick = onAddLink,
        emphasizedAction = true,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueBadge(running: Boolean, size: Int, iconSize: Int) {
    val colors = MaterialTheme.colorScheme
    val shape =
        rememberMorphShape(
            if (running) MaterialShapes.Cookie9Sided else MaterialShapes.Cookie12Sided
        )
    val container by
        animateColorAsState(
            targetValue = if (running) colors.primaryContainer else colors.secondaryContainer,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "queueBadge",
        )
    val content by
        animateColorAsState(
            targetValue = if (running) colors.onPrimaryContainer else colors.onSecondaryContainer,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "queueBadgeContent",
        )
    MdmMorphBox(
        shape = shape,
        color = container,
        modifier = Modifier.size(size.dp),
    ) {
        Icon(
            painterResource(R.drawable.glyph_queues_filled),
            contentDescription = null,
            tint = content,
            modifier = Modifier.size(iconSize.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueCard(
    queue: MdmQueue,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val cardColor by
        animateColorAsState(
            targetValue = if (queue.running) colors.surfaceContainerHigh else colors.surfaceContainer,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "queueCardColor",
        )
    val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.fastEffectsSpec()
    val progress = queue.progress
    MdmCompactCard(
        onClick = {
            haptics.tick()
            onOpen()
        },
        shape = MaterialTheme.shapes.extraLarge,
        color = cardColor,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QueueBadge(running = queue.running, size = 52, iconSize = 24)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        queueDisplayName(queue),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        queueLine(queue).ltrIsolated(),
                        style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (queue.running && (progress != null || queue.speed > 0L)) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (progress != null) {
                        val fraction = progress.coerceIn(0f, 1f)
                        LinearWavyProgressIndicator(
                            progress = { fraction },
                            modifier =
                                Modifier.fillMaxWidth().semantics {
                                    progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                                },
                            color = colors.primary,
                            trackColor = colors.surfaceContainerHighest,
                        )
                    }
                    QueueProgressLine(
                        q = queue,
                        style = MaterialTheme.typography.labelMedium.mdmTnum(),
                    )
                }
            }
            AnimatedContent(
                targetState = queue.running,
                transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
                label = "queueAction",
            ) { running ->
                if (running) {
                    QueueOutlinedButton(
                        label = tr("Stop"),
                        onClick = onStop,
                        modifier = Modifier.fillMaxWidth(),
                        icon = R.drawable.glyph_pause,
                        contentColor = colors.primary,
                        borderColor = colors.primary,
                    )
                } else {
                    QueueButton(
                        label = tr("Start"),
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = queue.count > 0,
                        icon = R.drawable.glyph_play,
                        colors = ButtonDefaults.filledTonalButtonColors(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueHeaderCard(queue: MdmQueue, onStart: () -> Unit, onStop: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val effects: FiniteAnimationSpec<Float> = MaterialTheme.motionScheme.fastEffectsSpec()
    val progress = queue.progress
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QueueBadge(running = queue.running, size = 56, iconSize = 26)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        tr(if (queue.running) "Running" else "Not running"),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = colors.onSurface,
                    )
                    if (queue.stateLine.isNotBlank()) {
                        Text(
                            queue.stateLine,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
            }
            if (queue.running) {
                if (progress != null) {
                    val fraction = progress.coerceIn(0f, 1f)
                    LinearWavyProgressIndicator(
                        progress = { fraction },
                        modifier =
                            Modifier.fillMaxWidth().semantics {
                                progressBarRangeInfo = ProgressBarRangeInfo(fraction, 0f..1f)
                            },
                        color = colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
                QueueProgressLine(q = queue, style = MaterialTheme.typography.labelMedium.mdmTnum())
            }
            AnimatedContent(
                targetState = queue.running,
                transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
                label = "queueHeaderAction",
            ) { running ->
                if (running) {
                    QueueOutlinedButton(
                        label = tr("Stop"),
                        onClick = onStop,
                        modifier = Modifier.fillMaxWidth(),
                        icon = R.drawable.glyph_pause,
                        contentColor = colors.primary,
                        borderColor = colors.primary,
                    )
                } else {
                    QueueButton(
                        label = tr("Start now"),
                        onClick = onStart,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = queue.count > 0,
                        icon = R.drawable.glyph_play,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueuePage(
    queue: MdmQueue,
    onBack: () -> Unit,
    onTab: (MdmTab) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onUpdate: (String) -> Unit,
    onRemoveMember: (Int) -> Unit,
    onDelete: () -> Unit,
    exactAlarmsAllowed: Boolean = true,
    onAllowExactAlarms: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val builtin = queue.builtin || queue.name == "Main download queue" || queue.name == "Synchronization queue"
    var renameOpen by remember { mutableStateOf(false) }
    var timeAsk by remember { mutableStateOf<Triple<Boolean, String, Boolean>?>(null) }
    var atOnceOpen by remember { mutableStateOf(false) }
    var retriesOpen by remember { mutableStateOf(false) }
    var doneOpen by remember { mutableStateOf(false) }
    var removeAsk by remember { mutableStateOf<Pair<Int, String>?>(null) }
    MdmShell(
        tab = MdmTab.Queues,
        onTab = onTab,
        back = onBack,
        screenTitle = queueDisplayName(queue),
        modifier = modifier,
    ) { inner ->
        Box(modifier = Modifier.fillMaxSize().padding(inner)) {
            QueueBackdrop(Modifier.matchParentSize())
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier =
                        Modifier.fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .align(Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Spacer(Modifier.height(4.dp))
                    QueueHeaderCard(queue = queue, onStart = onStart, onStop = onStop)
                    if (!builtin) {
                        QueueRow(
                            tr("Rename"),
                            shape = MaterialTheme.shapes.extraLarge,
                            icon = R.drawable.glyph_sliders,
                            onClick = { renameOpen = true },
                        )
                    }
                    SectionLabel(tr("Schedule"))
                    val scheduleRows =
                        buildList {
                            add("sync")
                            add("start")
                            if (queue.startAt != null) {
                                add("start_time")
                                add("days")
                            }
                            add("stop")
                            if (queue.stopAt != null) add("stop_time")
                            add("startup")
                        }
                    MdmGroupedColumn(count = scheduleRows.size) { index, shape ->
                        when (scheduleRows[index]) {
                            "sync" ->
                                QueueSwitchRow(
                                    tr("Synchronization queue"),
                                    queue.sync,
                                    shape,
                                    icon = R.drawable.glyph_queues_filled,
                                ) { on ->
                                    onUpdate(JSONObject().put("sync", on).toString())
                                }
                            "start" ->
                                QueueSwitchRow(
                                    tr("Start at a set time"),
                                    queue.startAt != null,
                                    shape,
                                    icon = R.drawable.glyph_clock,
                                ) { on ->
                                    if (on) timeAsk = Triple(true, "23:00", false)
                                    else onUpdate(JSONObject().put("schedule", JSONObject().put("start_at", JSONObject.NULL)).toString())
                                }
                            "start_time" ->
                                queue.startAt?.let { at ->
                                    QueueRow(
                                        tr("Start time"),
                                        value = at,
                                        shape = shape,
                                        icon = R.drawable.glyph_clock_filled,
                                        onClick = { timeAsk = Triple(true, at, false) },
                                    )
                                }
                            "days" -> {
                                val order = listOf(1, 2, 3, 4, 5, 6, 0)
                                val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").map { tr(it) }
                                MdmCompactCard(
                                    shape = shape,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            tr("Days"),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = colors.onSurface,
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            order.forEachIndexed { k, day ->
                                                val on = queue.days.getOrElse(day) { true }
                                                DayChip(
                                                    label = labels[k],
                                                    checked = on,
                                                    modifier = Modifier.weight(1f),
                                                    onChange = {
                                                        val arr = JSONArray()
                                                        for (i in 0..6) arr.put(if (i == day) !on else queue.days.getOrElse(i) { true })
                                                        onUpdate(JSONObject().put("schedule", JSONObject().put("days", arr)).toString())
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            "stop" ->
                                QueueSwitchRow(
                                    tr("Stop at a set time"),
                                    queue.stopAt != null,
                                    shape,
                                    icon = R.drawable.glyph_clock,
                                ) { on ->
                                    if (on) timeAsk = Triple(false, "07:30", false)
                                    else onUpdate(JSONObject().put("schedule", JSONObject().put("stop_at", JSONObject.NULL)).toString())
                                }
                            "stop_time" ->
                                queue.stopAt?.let { at ->
                                    QueueRow(
                                        tr("Stop time"),
                                        value = at,
                                        shape = shape,
                                        icon = R.drawable.glyph_clock_filled,
                                        onClick = { timeAsk = Triple(false, at, false) },
                                    )
                                }
                            "startup" ->
                                QueueSwitchRow(
                                    tr("Start when the app starts"),
                                    queue.startOnStartup,
                                    shape,
                                    icon = R.drawable.glyph_play,
                                ) { on ->
                                    onUpdate(JSONObject().put("schedule", JSONObject().put("start_on_startup", on)).toString())
                                }
                            else -> Unit
                        }
                    }
                    if (!exactAlarmsAllowed && (queue.startAt != null || queue.stopAt != null)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.extraLarge,
                            color = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    MdmMorphBox(
                                        shape = remember { MaterialShapes.Cookie9Sided.toShape() },
                                        color = colors.error,
                                        modifier = Modifier.size(36.dp),
                                    ) {
                                        Icon(
                                            painterResource(R.drawable.glyph_warn_filled),
                                            contentDescription = null,
                                            tint = colors.onError,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        tr("Exact alarms aren't allowed: the queue may start late."),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onErrorContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                QueueOutlinedButton(
                                    label = tr("Allow"),
                                    onClick = onAllowExactAlarms,
                                    modifier = Modifier.fillMaxWidth(),
                                    contentColor = colors.onErrorContainer,
                                    borderColor = colors.onErrorContainer,
                                )
                            }
                        }
                    }
                    SectionLabel(tr("Downloading"))
                    MdmGroupedColumn(count = 3) { index, shape ->
                        when (index) {
                            0 ->
                                QueueRow(
                                    tr("Downloads at the same time"),
                                    value = queue.filesAtOnce.toString(),
                                    shape = shape,
                                    icon = R.drawable.glyph_sliders,
                                    onClick = { atOnceOpen = true },
                                )
                            1 ->
                                QueueRow(
                                    tr("Tries for a failed download"),
                                    value = queue.retries?.toString() ?: tr("Until it works"),
                                    shape = shape,
                                    icon = R.drawable.glyph_retry,
                                    onClick = { retriesOpen = true },
                                )
                            2 ->
                                QueueRow(
                                    tr("When the queue is done"),
                                    value = tr(if (queue.exitWhenDone) "Close the app" else "Nothing"),
                                    shape = shape,
                                    icon = R.drawable.glyph_check_filled,
                                    onClick = { doneOpen = true },
                                )
                            else -> Unit
                        }
                    }
                    SectionLabel(tr("In this queue") + " (" + queue.count + ")")
                    if (queue.items.isEmpty()) {
                        Text(
                            tr("No downloads in this queue. In Add link, choose Download later and this queue."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                        )
                    } else {
                        MdmGroupedColumn(count = queue.items.size) { index, shape ->
                            val id = queue.itemIds.getOrNull(index)
                            val name = queue.items[index]
                            val state = queue.itemStates.getOrNull(index).orEmpty()
                            QueueMemberRow(
                                name = name,
                                state = state,
                                shape = shape,
                                onClick = { if (id != null) removeAsk = id to name },
                            )
                        }
                    }
                    if (!builtin) {
                        Spacer(Modifier.height(8.dp))
                        QueueRow(
                            tr("Delete queue"),
                            danger = true,
                            shape = MaterialTheme.shapes.extraLarge,
                            icon = R.drawable.glyph_trash,
                            onClick = onDelete,
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
    if (renameOpen) {
        var text by remember { mutableStateOf(queue.name) }
        MdmDialog(
            onDismissRequest = { renameOpen = false },
            title = {
                Text(
                    tr("Rename"),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = colors.onSurface,
                )
            },
            text = {
                MdmTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = tr("Name"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions =
                        KeyboardActions(
                            onDone = {
                                if (text.isNotBlank()) {
                                    onUpdate(JSONObject().put("new_name", text.trim()).toString())
                                    renameOpen = false
                                }
                            }
                        ),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                QueueButton(
                    label = tr("Save"),
                    onClick = {
                        onUpdate(JSONObject().put("new_name", text.trim()).toString())
                        renameOpen = false
                    },
                    enabled = text.isNotBlank(),
                )
            },
            dismissButton = { QueueOutlinedButton(label = tr("Cancel"), onClick = { renameOpen = false }) },
        )
    }
    timeAsk?.let { (start, current, _) ->
        var text by remember(current) { mutableStateOf(current) }
        var bad by remember { mutableStateOf(false) }
        val ok = Regex("^([01]?\\d|2[0-3]):[0-5]\\d(?::[0-5]\\d)?$").matches(text.trim())
        MdmDialog(
            onDismissRequest = { timeAsk = null },
            title = {
                Text(
                    tr(if (start) "Start time" else "Stop time"),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = colors.onSurface,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MdmTextField(
                        value = text,
                        onValueChange = { text = it; bad = false },
                        label = tr(if (start) "Start time" else "Stop time"),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        tr("HH:MM or HH:MM:SS"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    if (bad) {
                        Text(
                            tr("A time as HH:MM or HH:MM:SS"),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.error,
                        )
                    }
                }
            },
            confirmButton = {
                QueueButton(
                    label = tr("Save"),
                    onClick = {
                        if (!ok) bad = true else {
                            val p = text.trim().split(":")
                            val secs = p.getOrNull(2)?.toIntOrNull() ?: 0
                            val normalized = "%02d:%02d:%02d".format(p[0].toInt(), p[1].toInt(), secs)
                            val arr = startAtArray(normalized)
                            val sched = JSONObject().put(if (start) "start_at" else "stop_at", arr)
                            onUpdate(JSONObject().put("schedule", sched).toString())
                            timeAsk = null
                        }
                    },
                )
            },
            dismissButton = { QueueOutlinedButton(label = tr("Cancel"), onClick = { timeAsk = null }) },
        )
    }
    if (atOnceOpen) {
        var text by remember { mutableStateOf(queue.filesAtOnce.toString()) }
        MdmDialog(
            onDismissRequest = { atOnceOpen = false },
            title = {
                Text(
                    tr("Downloads at the same time"),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = colors.onSurface,
                )
            },
            text = {
                MdmTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit) },
                    label = tr("Downloads at the same time"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                QueueButton(
                    label = tr("Save"),
                    onClick = {
                        onUpdate(JSONObject().put("files_at_once", text.toInt()).toString())
                        atOnceOpen = false
                    },
                    enabled = text.toIntOrNull()?.let { it in 1..99 } == true,
                )
            },
            dismissButton = { QueueOutlinedButton(label = tr("Cancel"), onClick = { atOnceOpen = false }) },
        )
    }
    if (retriesOpen) {
        val options = listOf<Int?>(null, 1, 3, 5, 10)
        MdmChoiceDialog(
            title = tr("Tries for a failed download"),
            options = options.map { it?.toString() ?: tr("Until it works") },
            selected = options.indexOf(queue.retries).coerceAtLeast(0),
            onDismiss = { retriesOpen = false },
            onPick = { i ->
                val v = options[i]
                val sched = JSONObject().put("retries", if (v == null) JSONObject.NULL else v)
                onUpdate(JSONObject().put("schedule", sched).toString())
                retriesOpen = false
            },
        )
    }
    if (doneOpen) {
        MdmChoiceDialog(
            title = tr("When the queue is done"),
            options = listOf(tr("Nothing"), tr("Close the app")),
            selected = if (queue.exitWhenDone) 1 else 0,
            onDismiss = { doneOpen = false },
            onPick = { i ->
                onUpdate(JSONObject().put("schedule", JSONObject().put("exit_when_done", i == 1)).toString())
                doneOpen = false
            },
        )
    }
    removeAsk?.let { (id, name) ->
        MdmDialog(
            onDismissRequest = { removeAsk = null },
            title = {
                Text(
                    tr("Stop waiting in this queue?"),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = colors.onSurface,
                )
            },
            text = {
                Text(
                    tr("{name} leaves this queue. It stays in Downloads, where you can start it yourself.").replace("{name}", name),
                    color = colors.onSurfaceVariant,
                )
            },
            confirmButton = {
                QueueButton(
                    label = tr("Remove from queue"),
                    onClick = {
                        onRemoveMember(id)
                        removeAsk = null
                    },
                )
            },
            dismissButton = { QueueOutlinedButton(label = tr("Cancel"), onClick = { removeAsk = null }) },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SectionLabel(text: String) {
    val colors = MaterialTheme.colorScheme
    val marker = remember { MaterialShapes.Cookie4Sided.toShape() }
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .padding(horizontal = 4.dp)
                .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Surface(modifier = Modifier.size(10.dp), shape = marker, color = colors.primary) {}
        Text(
            text,
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = colors.primary,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RowIconTile(@DrawableRes icon: Int, danger: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val shape = remember { MaterialShapes.Cookie12Sided.toShape() }
    MdmMorphBox(
        shape = shape,
        color = if (danger) colors.errorContainer else colors.secondaryContainer,
        modifier = Modifier.size(32.dp),
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = if (danger) colors.onErrorContainer else colors.onSecondaryContainer,
            modifier = Modifier.size(16.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueRow(
    title: String,
    value: String? = null,
    danger: Boolean = false,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    @DrawableRes icon: Int? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    MdmCompactCard(
        onClick = {
            haptics.tick()
            onClick()
        },
        shape = shape,
        horizontalSpacing = 10.dp,
    ) {
        if (icon != null) RowIconTile(icon = icon, danger = danger)
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = if (danger) colors.error else colors.onSurface,
            modifier = Modifier.weight(1f),
        )
        if (value != null) {
            Text(
                value.ltrIsolated(),
                style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                color = colors.onSurfaceVariant,
                maxLines = 2,
                textAlign = TextAlign.End,
                overflow = TextOverflow.Ellipsis,
            )
        } else if (!danger) {
            Icon(
                painterResource(R.drawable.glyph_chevron),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueSwitchRow(
    title: String,
    checked: Boolean,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    @DrawableRes icon: Int? = null,
    onChange: (Boolean) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    MdmCompactCard(
        onClick = {
            haptics.tick()
            onChange(!checked)
        },
        modifier =
            Modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            },
        shape = shape,
        horizontalSpacing = 10.dp,
    ) {
        if (icon != null) RowIconTile(icon = icon)
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        MdmSwitch(checked = checked, onCheckedChange = null)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DayChip(
    label: String,
    checked: Boolean,
    modifier: Modifier = Modifier,
    onChange: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val shape =
        rememberMorphShape(
            target = if (checked) MaterialShapes.Cookie9Sided else MaterialShapes.Cookie12Sided,
            spec = MaterialTheme.motionScheme.fastSpatialSpec(),
        )
    val containerColor by
        animateColorAsState(
            targetValue = if (checked) colors.primary else colors.surfaceContainerHigh,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "dayChipContainer",
        )
    val labelColor by
        animateColorAsState(
            targetValue = if (checked) colors.onPrimary else colors.onSurfaceVariant,
            animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
            label = "dayChipLabel",
        )
    MdmMorphBox(
        shape = shape,
        color = containerColor,
        modifier =
            modifier
                .height(48.dp)
                .pressBounce(interaction, 0.92f)
                .toggleable(
                    value = checked,
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Checkbox,
                    onValueChange = {
                        haptics.tick()
                        onChange()
                    },
                ),
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMediumEmphasized,
            color = labelColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueMemberRow(
    name: String,
    state: String,
    shape: Shape,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val tileShape = remember { MaterialShapes.Cookie12Sided.toShape() }
    MdmCompactCard(
        onClick = {
            haptics.tick()
            onClick()
        },
        shape = shape,
        horizontalSpacing = 10.dp,
    ) {
        RowIconTile(icon = R.drawable.glyph_file)
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (state.isNotBlank()) {
                Text(
                    state,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        MdmMorphBox(
            shape = tileShape,
            color = colors.surfaceContainerHigh,
            modifier = Modifier.size(32.dp),
        ) {
            Icon(
                painterResource(R.drawable.glyph_close),
                contentDescription = tr("Remove from queue"),
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
