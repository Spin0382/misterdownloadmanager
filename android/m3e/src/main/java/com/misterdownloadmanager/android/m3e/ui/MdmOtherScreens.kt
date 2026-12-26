package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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

private fun queueSpeedText(bytesPerSecond: Long): String {
    if (bytesPerSecond <= 0L) return "0 B/s"
    val units = listOf("B/s", "KB/s", "MB/s", "GB/s")
    var value = bytesPerSecond.toDouble()
    var index = 0
    while (value >= 1024.0 && index < units.lastIndex) {
        value /= 1024.0
        index++
    }
    return if (index == 0) String.format(MdmStrings.locale, "%d %s", bytesPerSecond, units[0])
    else String.format(MdmStrings.locale, "%.1f %s", value, units[index])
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmQueuesScreen(
    queues: List<MdmQueue>,
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onBatchDownload: (() -> Unit)? = null,
    onLinkGrabber: (() -> Unit)? = null,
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
) {
    var showNewQueue by remember { mutableStateOf(false) }
    var newQueueName by remember { mutableStateOf("") }
    var openName by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteAsk by remember { mutableStateOf<MdmQueue?>(null) }
    fun openNewQueue() {
        newQueueName = ""
        showNewQueue = true
    }
    val actionWidth = queueActionWidth()
    val open = openName?.let { n -> queues.firstOrNull { it.name == n } }
    if (open != null) {
        QueuePage(
            queue = open,
            actionWidth = actionWidth,
            onBack = { openName = null },
            onTab = onTab,
            onStart = { onStart(open) },
            onStop = { onStop(open) },
            onUpdate = { patch -> onUpdateQueue(open.name, patch) },
            onRemoveMember = { id -> onRemoveMember(open.name, id) },
            onDelete = {
                deleteAsk = open
            },
        )
    } else {
        MdmShell(
            tab = MdmTab.Queues,
            onTab = onTab,
            notice = notice,
        ) { inner ->
            if (queues.isEmpty()) {
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .padding(inner)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                ) {
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .widthIn(max = 560.dp)
                                .align(Alignment.CenterHorizontally),
                    ) {
                        Spacer(Modifier.height(4.dp))
                        EmptyQueues(onAddLink = onAddLink, onNewQueue = { openNewQueue() })
                        Spacer(Modifier.height(MdmFabClearance + 24.dp))
                    }
                }
            } else {
                Column(
                    modifier =
                        Modifier.fillMaxSize()
                            .padding(inner)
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
                        MdmGroupedColumn(count = queues.size) { index, shape ->
                            val queue = queues[index]
                            QueueCard(
                                queue = queue,
                                shape = shape,
                                actionWidth = actionWidth,
                                onOpen = { openName = queue.name },
                                onStart = { onStart(queue) },
                                onStop = { onStop(queue) },
                                onDelete = { deleteAsk = queue },
                            )
                        }
                        FilledTonalButton(
                            onClick = { openNewQueue() },
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                            contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                        ) {
                            Icon(painterResource(R.drawable.glyph_add), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr("New queue"))
                        }
                        Spacer(Modifier.height(MdmFabClearance + 24.dp))
                    }
                }
            }
        }
    }
    if (showNewQueue) {
        val colors = MaterialTheme.colorScheme
        AlertDialog(
            onDismissRequest = { showNewQueue = false },
            title = { Text(tr("New queue")) },
            text = {
                TextField(
                    value = newQueueName,
                    onValueChange = { newQueueName = it },
                    placeholder = { Text(tr("Queue name")) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors =
                        TextFieldDefaults.colors(
                            focusedContainerColor = colors.surfaceContainerHigh,
                            unfocusedContainerColor = colors.surfaceContainerHigh,
                            disabledContainerColor = colors.surfaceContainerHigh,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                            cursorColor = colors.primary,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface,
                            focusedPlaceholderColor = colors.onSurfaceVariant,
                            unfocusedPlaceholderColor = colors.onSurfaceVariant,
                        ),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = newQueueName.isNotBlank(),
                    onClick = {
                        val name = newQueueName.trim()
                        onNewQueue(name)
                        openName = name
                        showNewQueue = false
                    },
                ) { Text(tr("Create")) }
            },
            dismissButton = {
                TextButton(onClick = { showNewQueue = false }) { Text(tr("Cancel")) }
            },
        )
    }
    deleteAsk?.let { q ->
        AlertDialog(
            onDismissRequest = { deleteAsk = null },
            title = { Text(tr("Delete queue")) },
            text = { Text(tr("Delete the queue \"{queue}\"? Its downloads stay in the list.").replace("{queue}", q.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteQueue(q)
                        deleteAsk = null
                        if (openName == q.name) openName = null
                    },
                ) { Text(tr("Delete"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteAsk = null }) { Text(tr("Cancel")) } },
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

@Composable
private fun queueStartColors(): ButtonColors {
    val colors = MaterialTheme.colorScheme
    return ButtonDefaults.buttonColors(
        containerColor = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
        disabledContainerColor = colors.surfaceContainerHighest,
        disabledContentColor = colors.onSurfaceVariant,
    )
}

private fun isEllipsisSeparator(c: Char): Boolean =
    c == '-' || c == '_' || c == '.' || c.isWhitespace() || c == '/' || c == '\\'

private fun isEllipsisBoundary(text: String, index: Int): Boolean =
    index <= 0 ||
        index >= text.length ||
        isEllipsisSeparator(text[index - 1]) ||
        isEllipsisSeparator(text[index])

private fun middleEllipsisCandidate(text: String, prefixEnd: Int, suffixStart: Int): String {
    val end = prefixEnd.coerceIn(0, text.length)
    val start = suffixStart.coerceIn(end, text.length)
    val prefix =
        text.substring(0, end)
            .replace("…", "")
            .trimEnd { isEllipsisSeparator(it) }
    val suffix =
        text.substring(start)
            .replace("…", "")
            .trimStart { isEllipsisSeparator(it) }
    return "$prefix…$suffix"
}

/** Middle-ellipsis text that keeps its visual label tidy and exposes the full text to a11y. */
@Composable
private fun MiddleEllipsisText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    maxLines: Int = 2,
) {
    val measurer = rememberTextMeasurer()
    val layoutDirection = LocalLayoutDirection.current
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier.clearAndSetSemantics { contentDescription = text },
    ) {
        val maxWidth = constraints.maxWidth
        if (maxWidth == Constraints.Infinity) {
            Text(text, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
        } else {
            val maxWidthConstraints = Constraints(maxWidth = maxWidth)
            val full =
                measurer.measure(
                    text = text,
                    style = style,
                    maxLines = maxLines,
                    softWrap = true,
                    constraints = maxWidthConstraints,
                    layoutDirection = layoutDirection,
                )
            if (!full.didOverflowHeight && !full.didOverflowWidth) {
                Text(text, style = style, color = color, maxLines = maxLines)
            } else {
                val displayed =
                    remember(text, style, maxLines, maxWidth, layoutDirection, density) {
                        fun fits(candidate: String): Boolean {
                            val layout =
                                measurer.measure(
                                    text = candidate,
                                    style = style,
                                    maxLines = maxLines,
                                    softWrap = true,
                                    constraints = maxWidthConstraints,
                                    layoutDirection = layoutDirection,
                                )
                            return !layout.didOverflowHeight && !layout.didOverflowWidth
                        }

                        val n = text.length
                        if (n == 0) {
                            "…"
                        } else {
                            val boundaries = BooleanArray(n + 1) { index ->
                                index == 0 || index == n || isEllipsisBoundary(text, index)
                            }
                            // Keep as much of the original name as fits, preferring cuts at word
                            // or separator boundaries instead of dropping a whole middle word.
                            var result: String? = null
                            var total = n - 1
                            while (total >= 1 && result == null) {
                                var best: String? = null
                                var bestScore = -1
                                var bestBalance = Int.MAX_VALUE
                                var bestLength = -1
                                for (head in 0..total) {
                                    val tail = total - head
                                    val suffixStart = n - tail
                                    val score =
                                        (if (boundaries[head]) 2 else 0) +
                                            (if (boundaries[suffixStart]) 2 else 0)
                                    val candidate = middleEllipsisCandidate(text, head, suffixStart)
                                    if (candidate == "…" || !fits(candidate)) continue
                                    val balance = if (head >= tail) head - tail else tail - head
                                    val length = candidate.length
                                    if (score > bestScore ||
                                        (score == bestScore && balance < bestBalance) ||
                                        (score == bestScore && balance == bestBalance && length > bestLength)
                                    ) {
                                        best = candidate
                                        bestScore = score
                                        bestBalance = balance
                                        bestLength = length
                                    }
                                }
                                if (best != null) result = best
                                total--
                            }
                            result ?: "…"
                        }
                    }
                Text(displayed, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Clip)
            }
        }
    }
}

@Composable
private fun queueActionWidth(): Dp {
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.labelLarge
    val labels = listOf(tr("Start"), tr("Stop"))
    val widest =
        remember(labels, style, density, measurer) {
            labels.maxOf { label ->
                with(density) {
                    measurer
                        .measure(
                            text = label,
                            style = style,
                            maxLines = 1,
                            softWrap = false,
                        )
                        .size.width
                        .toDp()
                }
            }
        }
    return maxOf(80.dp, widest + 32.dp)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueCard(
    queue: MdmQueue,
    shape: Shape,
    actionWidth: Dp,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val builtin = queue.builtin || queue.name == "Main download queue" || queue.name == "Synchronization queue"
    var menuOpen by remember { mutableStateOf(false) }
    MdmCompactCard(
        onClick = onOpen,
        shape = shape,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalSpacing = 12.dp,
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape =
                if (queue.running) MaterialShapes.Cookie9Sided.toShape()
                else MaterialShapes.Cookie12Sided.toShape(),
            color = if (queue.running) colors.primaryContainer else colors.surfaceContainerHighest,
            contentColor =
                if (queue.running) colors.onPrimaryContainer else colors.onSurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(R.drawable.glyph_queues_filled),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            MiddleEllipsisText(
                text = queueDisplayName(queue),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth(),
                maxLines = 2,
            )
            Text(
                queueLine(queue).ltrIsolated(),
                style = MaterialTheme.typography.bodySmall.mdmTnum(),
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            if (queue.running) {
                QueueProgressLine(
                    q = queue,
                    style = MaterialTheme.typography.labelSmall.mdmTnum(),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (queue.running) {
                OutlinedButton(
                    onClick = onStop,
                    modifier = Modifier.width(actionWidth),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                    border = BorderStroke(1.dp, colors.primary),
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                ) {
                    Text(tr("Stop"), maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
                }
            } else {
                Button(
                    onClick = onStart,
                    enabled = queue.count > 0,
                    modifier = Modifier.width(actionWidth),
                    colors = queueStartColors(),
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                ) {
                    Text(tr("Start"), maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
                }
            }
            Box {
                IconButton(onClick = { menuOpen = true }, modifier = Modifier.size(48.dp)) {
                    Icon(
                        painterResource(R.drawable.glyph_more),
                        contentDescription = tr("Queue options"),
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                DropdownMenuPopup(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    val itemCount = if (builtin) 2 else 3
                    DropdownMenuGroup(
                        shapes =
                            MenuDefaults.groupShape(0, 1).copy(
                                shape = RoundedCornerShape(16.dp),
                                inactiveShape = RoundedCornerShape(16.dp),
                            )
                    ) {
                        DropdownMenuItem(
                            onClick = {
                                menuOpen = false
                                onOpen()
                            },
                            text = { Text(tr("Open queue")) },
                            shape = MenuDefaults.itemShape(0, itemCount).shape,
                        )
                        DropdownMenuItem(
                            onClick = {
                                menuOpen = false
                                if (queue.running) onStop() else onStart()
                            },
                            enabled = queue.running || queue.count > 0,
                            text = { Text(tr(if (queue.running) "Stop queue" else "Start queue")) },
                            shape = MenuDefaults.itemShape(1, itemCount).shape,
                        )
                        if (!builtin) {
                            DropdownMenuItem(
                                onClick = {
                                    menuOpen = false
                                    onDelete()
                                },
                                text = { Text(tr("Delete queue"), color = colors.error) },
                                leadingIcon = {
                                    Icon(
                                        painterResource(R.drawable.glyph_trash),
                                        contentDescription = null,
                                        tint = colors.error,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                shape = MenuDefaults.itemShape(2, itemCount).shape,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueuePage(
    queue: MdmQueue,
    actionWidth: Dp,
    onBack: () -> Unit,
    onTab: (MdmTab) -> Unit,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onUpdate: (String) -> Unit,
    onRemoveMember: (Int) -> Unit,
    onDelete: () -> Unit,
    exactAlarmsAllowed: Boolean = true,
    onAllowExactAlarms: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val builtin = queue.builtin || queue.name == "Main download queue" || queue.name == "Synchronization queue"
    var renameOpen by remember { mutableStateOf(false) }
    var timeAsk by remember { mutableStateOf<Triple<Boolean, String, Boolean>?>(null) }
    var atOnceOpen by remember { mutableStateOf(false) }
    var retriesOpen by remember { mutableStateOf(false) }
    var doneOpen by remember { mutableStateOf(false) }
    var removeAsk by remember { mutableStateOf<Pair<Int, String>?>(null) }
    MdmShell(tab = MdmTab.Queues, onTab = onTab, back = onBack, screenTitle = queueDisplayName(queue)) { inner ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                MdmCompactCard {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(tr(if (queue.running) "Running" else "Not running"), style = MaterialTheme.typography.titleMedium)
                        if (queue.stateLine.isNotBlank()) {
                            Text(queue.stateLine, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        if (queue.running) {
                            QueueProgressLine(
                                q = queue,
                                style = MaterialTheme.typography.labelMedium.mdmTnum(),
                            )
                        }
                    }
                    if (queue.running) {
                        OutlinedButton(
                            onClick = onStop,
                            modifier = Modifier.widthIn(min = maxOf(actionWidth, 96.dp)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                            border = BorderStroke(1.dp, colors.primary),
                        ) {
                            Text(tr("Stop"), maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
                        }
                    } else {
                        Button(
                            onClick = onStart,
                            enabled = queue.count > 0,
                            modifier = Modifier.widthIn(min = maxOf(actionWidth, 96.dp)),
                            colors = queueStartColors(),
                        ) {
                            Text(tr("Start now"), maxLines = 1, softWrap = false, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (!builtin) {
                    QueueRow(tr("Rename"), onClick = { renameOpen = true })
                }
                QueueSwitchRow(tr("Synchronization queue"), queue.sync) { on ->
                    onUpdate(JSONObject().put("sync", on).toString())
                }
                SectionLabel(tr("Schedule"))
                QueueSwitchRow(tr("Start at a set time"), queue.startAt != null) { on ->
                    if (on) timeAsk = Triple(true, "23:00", false) else onUpdate(JSONObject().put("schedule", JSONObject().put("start_at", JSONObject.NULL)).toString())
                }
                queue.startAt?.let { at ->
                    QueueRow(tr("Start time"), value = at, onClick = { timeAsk = Triple(true, at, false) })
                    val order = listOf(1, 2, 3, 4, 5, 6, 0)
                    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").map { tr(it) }
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        order.forEachIndexed { k, day ->
                            val on = queue.days.getOrElse(day) { true }
                            Surface(
                                onClick = {
                                    val arr = JSONArray()
                                    for (i in 0..6) arr.put(if (i == day) !on else queue.days.getOrElse(i) { true })
                                    onUpdate(JSONObject().put("schedule", JSONObject().put("days", arr)).toString())
                                },
                                shape = RoundedCornerShape(percent = 50),
                                color = if (on) colors.secondaryContainer else colors.surfaceContainerHigh,
                            ) {
                                Text(labels[k], style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                QueueSwitchRow(tr("Stop at a set time"), queue.stopAt != null) { on ->
                    if (on) timeAsk = Triple(false, "07:30", false) else onUpdate(JSONObject().put("schedule", JSONObject().put("stop_at", JSONObject.NULL)).toString())
                }
                queue.stopAt?.let { at ->
                    QueueRow(tr("Stop time"), value = at, onClick = { timeAsk = Triple(false, at, false) })
                }
                QueueSwitchRow(tr("Start when the app starts"), queue.startOnStartup) { on ->
                    onUpdate(JSONObject().put("schedule", JSONObject().put("start_on_startup", on)).toString())
                }
                if (!exactAlarmsAllowed && (queue.startAt != null || queue.stopAt != null)) {
                    MdmCompactCard(shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("Exact alarms aren't allowed: the queue may start late."),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.error,
                            )
                        }
                        TextButton(onClick = onAllowExactAlarms) { Text(tr("Allow")) }
                    }
                }
                SectionLabel(tr("Downloading"))
                QueueRow(tr("Downloads at the same time"), value = queue.filesAtOnce.toString(), onClick = { atOnceOpen = true })
                QueueRow(
                    tr("Tries for a failed download"),
                    value = queue.retries?.toString() ?: tr("Until it works"),
                    onClick = { retriesOpen = true },
                )
                QueueRow(
                    tr("When the queue is done"),
                    value = tr(if (queue.exitWhenDone) "Close the app" else "Nothing"),
                    onClick = { doneOpen = true },
                )
                SectionLabel("${tr("In this queue")} (${queue.count})")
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
                        MdmCompactCard(shape = shape, onClick = { if (id != null) removeAsk = id to name }) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(name, style = MaterialTheme.typography.bodyLarge)
                                if (state.isNotBlank()) Text(state, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                            Icon(painterResource(R.drawable.glyph_close), contentDescription = tr("Remove from queue"), tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (!builtin) {
                    Spacer(Modifier.height(8.dp))
                    QueueRow(tr("Delete queue"), danger = true, onClick = onDelete)
                }
                Spacer(Modifier.height(MdmFabClearance))
            }
        }
    }
    if (renameOpen) {
        var text by remember { mutableStateOf(queue.name) }
        AlertDialog(
            onDismissRequest = { renameOpen = false },
            title = { Text(tr("Rename")) },
            text = { TextField(text, { text = it }, singleLine = true) },
            confirmButton = {
                TextButton(
                    enabled = text.isNotBlank(),
                    onClick = {
                        onUpdate(JSONObject().put("new_name", text.trim()).toString())
                        renameOpen = false
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = { TextButton(onClick = { renameOpen = false }) { Text(tr("Cancel")) } },
        )
    }
    timeAsk?.let { (start, current, _) ->
        var text by remember(current) { mutableStateOf(current) }
        var bad by remember { mutableStateOf(false) }
        val ok = Regex("^([01]?\\d|2[0-3]):[0-5]\\d(?::[0-5]\\d)?$").matches(text.trim())
        AlertDialog(
            onDismissRequest = { timeAsk = null },
            title = { Text(tr(if (start) "Start time" else "Stop time")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextField(text, { text = it; bad = false }, singleLine = true, placeholder = { Text(tr("HH:MM or HH:MM:SS")) })
                    if (bad) Text(tr("A time as HH:MM or HH:MM:SS"), color = colors.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (!ok) bad = true else {
                        val p = text.trim().split(":")
                        val secs = p.getOrNull(2)?.toIntOrNull() ?: 0
                        val normalized = "%02d:%02d:%02d".format(p[0].toInt(), p[1].toInt(), secs)
                        val arr = startAtArray(normalized)
                        val sched = JSONObject().put(if (start) "start_at" else "stop_at", arr)
                        onUpdate(JSONObject().put("schedule", sched).toString())
                        timeAsk = null
                    }
                }) { Text(tr("Save")) }
            },
            dismissButton = { TextButton(onClick = { timeAsk = null }) { Text(tr("Cancel")) } },
        )
    }
    if (atOnceOpen) {
        var text by remember { mutableStateOf(queue.filesAtOnce.toString()) }
        AlertDialog(
            onDismissRequest = { atOnceOpen = false },
            title = { Text(tr("Downloads at the same time")) },
            text = { TextField(text, { text = it.filter(Char::isDigit) }, singleLine = true) },
            confirmButton = {
                TextButton(
                    enabled = text.toIntOrNull()?.let { it in 1..99 } == true,
                    onClick = {
                        onUpdate(JSONObject().put("files_at_once", text.toInt()).toString())
                        atOnceOpen = false
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = { TextButton(onClick = { atOnceOpen = false }) { Text(tr("Cancel")) } },
        )
    }
    if (retriesOpen) {
        val options = listOf<Int?>(null, 1, 3, 5, 10)
        ChoiceDialog(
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
        ChoiceDialog(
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
        AlertDialog(
            onDismissRequest = { removeAsk = null },
            title = { Text(tr("Stop waiting in this queue?")) },
            text = { Text(tr("{name} leaves this queue. It stays in Downloads, where you can start it yourself.").replace("{name}", name)) },
            confirmButton = {
                TextButton(onClick = { onRemoveMember(id); removeAsk = null }) { Text(tr("Remove from queue")) }
            },
            dismissButton = { TextButton(onClick = { removeAsk = null }) { Text(tr("Cancel")) } },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
    )
}

@Composable
private fun QueueRow(title: String, value: String? = null, danger: Boolean = false, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(onClick = onClick) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = if (danger) colors.error else colors.onSurface, modifier = Modifier.weight(1f))
        if (value != null) Text(value.ltrIsolated(), style = MaterialTheme.typography.bodyMedium.mdmTnum(), color = colors.onSurfaceVariant)
    }
}

@Composable
private fun QueueSwitchRow(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(onClick = { onChange(!checked) }) {
        Text(title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
        )
    }
}

@Composable
private fun ChoiceDialog(title: String, options: List<String>, selected: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEachIndexed { i, label ->
                    Surface(
                        onClick = { onPick(i) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (i == selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            if (i == selected) Icon(painterResource(R.drawable.glyph_check), contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}
