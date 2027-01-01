package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.mdmTnum

enum class MdmDownloadStatus { Active, Queued, Paused, Done, Failed }

@Immutable
data class MdmDownload(
    val id: Int,
    val name: String,
    val status: MdmDownloadStatus,
    val detail: String,
    val progress: Float = 0f,
    /** `video`, `torrent`, `gallery`, or null for a plain file. */
    val kind: String? = null,
    val url: String = "",
    val path: String = "",
    val size: Long = 0,
    val downloaded: Long = 0,
    val speed: Long = 0,
    /** Seconds left while it runs, when the engine knows. */
    val left: Long? = null,
    val added: String = "",
    val category: String = "",
    val exists: Boolean? = null,
    val redownload: Boolean = false,
)

private val MdmFilters = listOf("All", "Downloading", "Unfinished", "Finished", "Failed")

private val MdmSortOptions =
    listOf(
        "added" to "Order added",
        "name_az" to "Name (A to Z)",
        "name_za" to "Name (Z to A)",
        "largest" to "Largest first",
        "smallest" to "Smallest first",
        "fastest" to "Fastest first",
        "status" to "Status",
    )

/**
 * Optical nudge for glyphs whose paths sit off the 24-unit grid center (measured from their
 * stroke bounds at 20dp), so every badge icon shares the same optical axis.
 */
private fun glyphNudge(@DrawableRes icon: Int): DpOffset =
    when (icon) {
        R.drawable.glyph_file,
        R.drawable.glyph_file_doc,
        R.drawable.glyph_file_pdf -> DpOffset(0.42.dp, 0.dp)
        R.drawable.glyph_file_archive -> DpOffset(0.dp, (-0.42).dp)
        R.drawable.glyph_file_torrent -> DpOffset(0.dp, 0.62.dp)
        R.drawable.glyph_file_music -> DpOffset((-1.25).dp, 1.25.dp)
        else -> DpOffset.Zero
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun MdmDownloadsScreen(
    items: List<MdmDownload>,
    categories: List<Pair<String, String>> = emptyList(),
    queues: List<MdmQueue> = emptyList(),
    selectedFilter: String = "All",
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onBatchDownload: (() -> Unit)? = null,
    onLinkGrabber: (() -> Unit)? = null,
    onAddTorrent: (() -> Unit)? = null,
    onFilterChange: (String) -> Unit = {},
    onItemClick: (MdmDownload) -> Unit = {},
    onItemAction: (MdmDownload) -> Unit = {},
    onOpen: (MdmDownload) -> Unit = onItemClick,
    onShare: (MdmDownload) -> Unit = {},
    onOpenFolder: (MdmDownload) -> Unit = {},
    onChangeFolder: ((MdmDownload) -> Unit)? = null,
    onFreeUpSpace: ((MdmDownload) -> Unit)? = null,
    onBatch: (String, List<Int>) -> Unit = { _, _ -> },
    onMoveRename: (List<Int>) -> Unit = {},
    onRedownload: (List<Int>) -> Unit = {},
    onAddToQueue: (List<Int>, String) -> Unit = { _, _ -> },
    onVerifyChecksum: (MdmDownload) -> Unit = {},
    onProperties: (MdmDownload) -> Unit = {},
    notice: (@Composable () -> Unit)? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var sort by rememberSaveable { mutableStateOf("added") }
    var sortOpen by remember { mutableStateOf(false) }
    var moreOpen by remember { mutableStateOf(false) }
    var selecting by remember { mutableStateOf(false) }
    var picked by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var deleteAsk by remember { mutableStateOf<List<MdmDownload>?>(null) }
    LaunchedEffect(items) {
        val ids = items.map { it.id }.toSet()
        if (picked.any { it !in ids }) picked = picked.filter { it in ids }.toSet()
        if (picked.isEmpty()) selecting = false
    }
    val shown =
        remember(items, selectedFilter, query, sort) {
            val filtered =
                when {
                    selectedFilter == "All" -> items
                    selectedFilter == "Downloading" -> items.filter { it.status == MdmDownloadStatus.Active }
                    selectedFilter == "Unfinished" -> items.filter { it.status != MdmDownloadStatus.Done }
                    selectedFilter == "Finished" -> items.filter { it.status == MdmDownloadStatus.Done }
                    selectedFilter == "Failed" -> items.filter { it.status == MdmDownloadStatus.Failed }
                    selectedFilter.startsWith("cat:") -> items.filter { it.category == selectedFilter.removePrefix("cat:") }
                    else -> items
                }
            filtered
                .filter {
                    query.isBlank() ||
                        it.name.contains(query.trim(), ignoreCase = true) ||
                        it.detail.contains(query.trim(), ignoreCase = true)
                }
                .let { list ->
                    when (sort) {
                        "name_az" -> list.sortedBy { it.name.lowercase() }
                        "name_za" -> list.sortedByDescending { it.name.lowercase() }
                        "largest" -> list.sortedByDescending { it.size }
                        "smallest" -> list.sortedBy { it.size }
                        "fastest" -> list.sortedByDescending { it.speed }
                        "status" -> list.sortedBy { it.status.ordinal }
                        else -> list
                    }
                }
        }
    val pickedIds = remember(picked) { picked.toList() }
    val pickedItems = remember(items, picked) { items.filter { it.id in picked } }
    val chipFilters: List<Triple<String, String, Int>> =
        remember(items, categories, selectedFilter) {
            buildList {
                addAll(
                    MdmFilters.map { f ->
                        val n =
                            when (f) {
                                "All" -> items.size
                                "Downloading" -> items.count { it.status == MdmDownloadStatus.Active }
                                "Unfinished" -> items.count { it.status != MdmDownloadStatus.Done }
                                "Finished" -> items.count { it.status == MdmDownloadStatus.Done }
                                else -> items.count { it.status == MdmDownloadStatus.Failed }
                            }
                        Triple(f, f, n)
                    },
                )
                categories.forEach { (key, name) ->
                    val n = items.count { it.category == key }
                    if (n > 0 || selectedFilter == "cat:$key") add(Triple("cat:$key", name, n))
                }
            }
        }
    MdmShell(
        tab = MdmTab.Downloads,
        onTab = onTab,
        notice = notice,
        onAddLink = if (items.isEmpty() || selecting) null else onAddLink,
        onAddClipboard = if (items.isEmpty() || selecting) null else onAddClipboard,
        onImportFile = if (items.isEmpty() || selecting) null else onImportFile,
        onAddTorrent = if (items.isEmpty() || selecting) null else onAddTorrent,
        back = if (selecting) { { picked = emptySet(); selecting = false } } else null,
        handleBack = selecting,
        screenTitle =
            if (selecting) {
                if (picked.size == 1) tr("1 selected")
                else tr("{n} selected").replace("{n}", picked.size.toString())
            } else {
                null
            },
        searchOpen = searchOpen,
        onSearchOpenChange = {
            searchOpen = it
            if (!it) moreOpen = false
        },
        searchQuery = query,
        onSearchQueryChange = { query = it },
        searchPlaceholder = tr("Search"),
        searchLabel = tr("Search downloads"),
        searchMenu =
            if (!selecting && items.isNotEmpty()) {
                {
                    val batchAction = onBatchDownload
                    val grabberAction = onLinkGrabber
                    val moreCount =
                        (if (batchAction != null) 1 else 0) +
                            (if (grabberAction != null) 1 else 0)
                    if (moreCount > 0) {
                        Box {
                            val moreInteraction = remember { MutableInteractionSource() }
                            val menuHaptics = LocalHapticFeedback.current
                            IconButton(
                                onClick = {
                                    menuHaptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                    moreOpen = true
                                },
                                modifier = Modifier.size(48.dp).mdmPressBounce(moreInteraction, pressedScale = 0.9f),
                                interactionSource = moreInteraction,
                            ) {
                                Icon(
                                    painterResource(R.drawable.glyph_more),
                                    contentDescription = tr("More options"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            DropdownMenuPopup(expanded = moreOpen, onDismissRequest = { moreOpen = false }) {
                                DropdownMenuGroup(
                                    shapes =
                                        MenuDefaults.groupShape(0, 1).copy(
                                            shape = RoundedCornerShape(16.dp),
                                            inactiveShape = RoundedCornerShape(16.dp),
                                        )
                                ) {
                                    if (batchAction != null) {
                                        DropdownMenuItem(
                                            onClick = { moreOpen = false; batchAction() },
                                            text = { Text(tr("Batch download")) },
                                            leadingIcon = {
                                                Icon(
                                                    painterResource(R.drawable.glyph_download),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                            shape = MenuDefaults.itemShape(0, moreCount).shape,
                                        )
                                    }
                                    if (grabberAction != null) {
                                        DropdownMenuItem(
                                            onClick = { moreOpen = false; grabberAction() },
                                            text = { Text(tr("Link grabber")) },
                                            leadingIcon = {
                                                Icon(
                                                    painterResource(R.drawable.glyph_globe),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                            shape =
                                                MenuDefaults.itemShape(
                                                    if (batchAction != null) 1 else 0,
                                                    moreCount,
                                                ).shape,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                null
            },
        topBarAction =
            if (!selecting && items.isNotEmpty()) {
                {
                    Box {
                        val sortInteraction = remember { MutableInteractionSource() }
                        val sortHaptics = LocalHapticFeedback.current
                        Surface(
                            onClick = {
                                sortHaptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                sortOpen = true
                            },
                            modifier = Modifier.size(48.dp).mdmPressBounce(sortInteraction, pressedScale = 0.9f),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            interactionSource = sortInteraction,
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    painterResource(R.drawable.glyph_sort),
                                    contentDescription = tr("Sort downloads"),
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        DropdownMenuPopup(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                            DropdownMenuGroup(
                                shapes =
                                    MenuDefaults.groupShape(0, 1).copy(
                                        shape = RoundedCornerShape(16.dp),
                                        inactiveShape = RoundedCornerShape(16.dp),
                                    )
                            ) {
                                MdmSortOptions.forEachIndexed { i, (key, label) ->
                                    val chosen = sort == key
                                    DropdownMenuItem(
                                        onClick = { sort = key; sortOpen = false },
                                        text = { Text(tr(label)) },
                                        leadingIcon = {
                                            Box(
                                                modifier = Modifier.size(20.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (chosen) {
                                                    Icon(
                                                        painterResource(R.drawable.glyph_check),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            }
                                        },
                                        shape = MenuDefaults.itemShape(i, MdmSortOptions.size).shape,
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                null
            },
        bottomBar =
            if (selecting) {
                {
                    SelectionBar(
                        picked = pickedItems,
                        allIds = shown.map { it.id },
                        queues = queues,
                        onSelectAll = { picked = shown.map { it.id }.toSet() },
                        onPause = { onBatch("pause", pickedIds) },
                        onResume = { onBatch("start", pickedIds) },
                        onDelete = { deleteAsk = pickedItems },
                        onMoveRename = { onMoveRename(pickedIds) },
                        onRedownload = { onRedownload(pickedIds) },
                        onAddToQueue = { q -> onAddToQueue(pickedIds, q) },
                        onRemoveFromQueue = { onBatch("remove_from_queue", pickedIds) },
                        onExtract = { onBatch("extract", pickedIds) },
                        onTestArchive = { onBatch("test_archive", pickedIds) },
                        onVerifyChecksum = { pickedItems.firstOrNull()?.let(onVerifyChecksum) },
                    )
                }
            } else {
                null
            },
    ) { inner ->
        if (items.isEmpty()) {
            Box(
                modifier =
                    Modifier.fillMaxSize()
                        .mdmShapeBackdrop(MdmBackdropVariant.Empty, topInset = inner.calculateTopPadding())
                        .padding(inner)
                        .padding(bottom = LocalMdmFloatingNavInset.current)
                        .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(modifier = Modifier.widthIn(max = 560.dp)) {
                    MdmEmptyState(
                        icon = R.drawable.glyph_download_filled,
                        title = tr("No downloads yet"),
                        subtitle = tr("Add a link or share one to start downloading."),
                        buttonLabel = tr("Add link"),
                        onButtonClick = onAddLink,
                    )
                }
            }
        } else {
            Column(
                modifier =
                    Modifier.fillMaxSize()
                        .mdmShapeBackdrop(MdmBackdropVariant.Downloads, topInset = inner.calculateTopPadding())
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
                    val colors = MaterialTheme.colorScheme
                    val haptics = LocalHapticFeedback.current
                    val filterScroll = rememberScrollState()
                    val chipFade = 36.dp
                    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                    Box(
                        modifier =
                            Modifier.fillMaxWidth()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    if (filterScroll.canScrollForward) {
                                        val fadeWidth = chipFade.toPx()
                                        if (rtl) {
                                            drawRect(
                                                brush =
                                                    Brush.horizontalGradient(
                                                        0f to colors.surface,
                                                        1f to Color.Transparent,
                                                        startX = 0f,
                                                        endX = fadeWidth,
                                                    ),
                                                topLeft = Offset(0f, 0f),
                                                size = Size(fadeWidth, size.height),
                                                blendMode = BlendMode.DstOut,
                                            )
                                        } else {
                                            drawRect(
                                                brush =
                                                    Brush.horizontalGradient(
                                                        0f to Color.Transparent,
                                                        1f to colors.surface,
                                                        startX = size.width - fadeWidth,
                                                        endX = size.width,
                                                    ),
                                                topLeft = Offset(size.width - fadeWidth, 0f),
                                                size = Size(fadeWidth, size.height),
                                                blendMode = BlendMode.DstOut,
                                            )
                                        }
                                    }
                                }
                    ) {
                        Row(
                            modifier =
                                Modifier.fillMaxWidth()
                                    .horizontalScroll(filterScroll),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            chipFilters.forEach { (key, name, count) ->
                                val selected = key == selectedFilter
                                val chipInteraction = remember(key) { MutableInteractionSource() }
                                val bringIntoView = remember(key) { BringIntoViewRequester() }
                                LaunchedEffect(selected) {
                                    if (selected) bringIntoView.bringIntoView()
                                }
                                val chipContainer by
                                    animateColorAsState(
                                        targetValue = if (selected) colors.primary else colors.surfaceContainer,
                                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                        label = "chipContainer",
                                    )
                                val chipContent by
                                    animateColorAsState(
                                        targetValue = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                                        label = "chipContent",
                                    )
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                        onFilterChange(key)
                                    },
                                    modifier =
                                        Modifier.bringIntoViewRequester(bringIntoView)
                                            .mdmPressBounce(chipInteraction, pressedScale = 0.94f),
                                    interactionSource = chipInteraction,
                                    label = {
                                        Text(
                                            "${tr(name)} ($count)",
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    },
                                    shapes =
                                        FilterChipDefaults.shapes(
                                            shape = MaterialTheme.shapes.medium,
                                            selectedShape = CircleShape,
                                            pressedShape = MaterialTheme.shapes.small,
                                        ),
                                    colors =
                                        FilterChipDefaults.filterChipColors(
                                            containerColor = chipContainer,
                                            labelColor = chipContent,
                                            selectedContainerColor = chipContainer,
                                            selectedLabelColor = chipContent,
                                        ),
                                    border = null,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (shown.isEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (query.isNotBlank()) "${tr("No downloads match")} \"${query.trim()}\"" else tr("No downloads match"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                            )
                            if (query.isNotBlank()) {
                                MdmTextButton(onClick = { query = "" }) { Text(tr("Clear search")) }
                            }
                        }
                    } else {
                        MdmGroupedColumn(count = shown.size) { index, shape ->
                            val item = shown[index]
                            val selected = item.id in picked
                            DownloadRow(
                                item = item,
                                shape = shape,
                                selected = selected,
                                onClick = {
                                    if (selecting) {
                                        picked = if (selected) picked - item.id else picked + item.id
                                    } else {
                                        onItemClick(item)
                                    }
                                },
                                onLongClick = {
                                    selecting = true
                                    picked = if (selected) picked - item.id else picked + item.id
                                },
                                onAction = { if (selecting) picked = picked + item.id else onItemAction(item) },
                                onOpen = { onOpen(item) },
                                onShare = { onShare(item) },
                                onOpenFolder = { onOpenFolder(item) },
                                onChangeFolder = onChangeFolder,
                                onFreeUpSpace = onFreeUpSpace,
                                onDelete = { deleteAsk = listOf(item) },
                                onVerifyChecksum = { onVerifyChecksum(item) },
                                onProperties = { onProperties(item) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(if (selecting) 16.dp else MdmFabClearance))
            }
        }
    }
    val ask = deleteAsk
    if (ask != null) {
        DeleteDownloadsDialog(
            items = ask,
            onDismiss = { deleteAsk = null },
            onConfirm = { files ->
                onBatch(if (files) "delete" else "remove", ask.map { it.id })
                picked = emptySet()
                selecting = false
                deleteAsk = null
            },
        )
    }
}

@Composable
private fun RowTextButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    TextButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, pressedScale = 0.94f),
        interactionSource = interaction,
        contentPadding = contentPadding,
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun SelectionAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color? = null,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    TextButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, pressedScale = 0.94f),
        enabled = enabled,
        colors =
            if (contentColor != null) ButtonDefaults.textButtonColors(contentColor = contentColor)
            else ButtonDefaults.textButtonColors(),
        interactionSource = interaction,
    ) {
        Text(label)
    }
}

@Composable
private fun SelectionBar(
    picked: List<MdmDownload>,
    allIds: List<Int>,
    queues: List<MdmQueue>,
    onSelectAll: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onDelete: () -> Unit,
    onMoveRename: () -> Unit,
    onRedownload: () -> Unit,
    onAddToQueue: (String) -> Unit,
    onRemoveFromQueue: () -> Unit,
    onExtract: () -> Unit,
    onTestArchive: () -> Unit,
    onVerifyChecksum: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var more by remember { mutableStateOf(false) }
    val appear = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        appear.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 480f, visibilityThreshold = 0.001f))
    }
    Surface(
        color = colors.surfaceContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier =
            Modifier.fillMaxWidth().graphicsLayer {
                val v = appear.value
                translationY = (1f - v) * size.height
                alpha = v.coerceIn(0f, 1f)
            },
    ) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .navigationBarsPadding()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (picked.size < allIds.size) {
                SelectionAction(label = tr("Select all"), onClick = onSelectAll)
            }
            if (picked.any { it.status == MdmDownloadStatus.Active }) {
                SelectionAction(label = tr("Pause"), onClick = onPause)
            }
            if (picked.any { it.status != MdmDownloadStatus.Active && it.status != MdmDownloadStatus.Done }) {
                SelectionAction(label = tr("Resume"), onClick = onResume)
            }
            SelectionAction(
                label = tr("Delete"),
                onClick = onDelete,
                enabled = picked.any { it.status != MdmDownloadStatus.Active },
                contentColor = colors.error,
            )
            Box {
                val moreInteraction = remember { MutableInteractionSource() }
                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        more = true
                    },
                    modifier = Modifier.mdmPressBounce(moreInteraction, pressedScale = 0.9f),
                    interactionSource = moreInteraction,
                ) {
                    Icon(painterResource(R.drawable.glyph_more), contentDescription = tr("More options"))
                }
                DropdownMenuPopup(expanded = more, onDismissRequest = { more = false }) {
                    DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                        if (picked.size == 1) {
                            DropdownMenuItem(
                                onClick = { more = false; onMoveRename() },
                                text = { Text(tr("Move or rename")) },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                            )
                        }
                        if (picked.any { it.redownload }) {
                            DropdownMenuItem(
                                onClick = { more = false; onRedownload() },
                                text = { Text(tr("Download again")) },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                            )
                        }
                        if (picked.size == 1) {
                            DropdownMenuItem(
                                onClick = { more = false; onVerifyChecksum() },
                                text = { Text(tr("Verify checksum")) },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                            )
                        }
                        if (picked.any { it.status == MdmDownloadStatus.Done }) {
                            DropdownMenuItem(
                                onClick = { more = false; onExtract() },
                                text = { Text(tr("Extract")) },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                            )
                            DropdownMenuItem(
                                onClick = { more = false; onTestArchive() },
                                text = { Text(tr("Test archive")) },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                            )
                        }
                        queues.forEach { q ->
                            DropdownMenuItem(
                                onClick = { more = false; onAddToQueue(q.name) },
                                text = { Text(tr("Move to {queue}").replace("{queue}", q.name)) },
                                shape = MenuDefaults.itemShape(0, 1).shape,
                            )
                        }
                        DropdownMenuItem(
                            onClick = { more = false; onRemoveFromQueue() },
                            text = { Text(tr("Remove from its queue")) },
                            shape = MenuDefaults.itemShape(0, 1).shape,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DeleteDownloadsDialog(
    items: List<MdmDownload>,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    var files by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val n = items.size
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(R.drawable.glyph_trash),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        if (n == 1) tr("Delete this download?")
                        else tr("Delete {n} downloads?").replace("{n}", n.toString()),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = colors.onSurface,
                    )
                    if (n == 1) {
                        Text(
                            items[0].name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            val options =
                listOf(
                    false to tr("Remove from the list only"),
                    true to tr("Delete the file too"),
                )
            MdmGroupedColumn(count = options.size) { index, shape ->
                val (value, label) = options[index]
                val chosen = files == value
                val optionInteraction = remember { MutableInteractionSource() }
                val optionContainer by
                    animateColorAsState(
                        targetValue = if (chosen) colors.secondaryContainer else colors.surfaceContainerHigh,
                        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                        label = "deleteOptionContainer",
                    )
                val check by
                    animateFloatAsState(
                        targetValue = if (chosen) 1f else 0f,
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                        label = "deleteOptionCheck",
                    )
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        files = value
                    },
                    modifier =
                        Modifier.fillMaxWidth()
                            .mdmPressBounce(optionInteraction, pressedScale = 0.97f)
                            .semantics {
                                role = Role.RadioButton
                                selected = chosen
                            },
                    shape = shape,
                    color = optionContainer,
                    border = if (chosen) BorderStroke(1.dp, colors.primary) else null,
                    interactionSource = optionInteraction,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            painterResource(if (value) R.drawable.glyph_trash else R.drawable.glyph_close),
                            contentDescription = null,
                            tint = if (value) colors.error else colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Icon(
                            painterResource(R.drawable.glyph_check),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .graphicsLayer {
                                    val t = check
                                    alpha = t.coerceIn(0f, 1f)
                                    val s = 0.6f + 0.4f * t
                                    scaleX = s
                                    scaleY = s
                                },
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val cancelInteraction = remember { MutableInteractionSource() }
                val deleteInteraction = remember { MutableInteractionSource() }
                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f).mdmPressBounce(cancelInteraction, pressedScale = 0.96f),
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                    interactionSource = cancelInteraction,
                ) { Text(tr("Cancel")) }
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onConfirm(files)
                    },
                    modifier = Modifier.weight(1f).mdmPressBounce(deleteInteraction, pressedScale = 0.96f),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = colors.error,
                            contentColor = colors.onError,
                        ),
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                    interactionSource = deleteInteraction,
                ) { Text(tr("Delete")) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
private fun compactDetail(text: String): String =
    text
        .replace(", ", " · ")
        .replace(" min restantes", " min")
        .replace(" min left", " min")

private fun isLowSpaceError(detail: String): Boolean {
    val text = detail.lowercase()
    return listOf(
        "not enough disk space",
        "disk is full",
        "disk full",
        "not enough free space",
        "not enough space",
        "insufficient disk space",
        "no space left",
        "no hay suficiente espacio",
        "el disco está lleno",
        "el disco esta lleno",
        "espacio en disco",
        "espacio insuficiente",
        "espacio libre",
        "disco lleno",
        "sin espacio",
    ).any { text.contains(it) }
}

private const val FRIENDLY_DNS_ERROR =
    "Couldn't find the server. Check the link or your connection."

private fun isDnsLookupError(detail: String): Boolean {
    val text = detail.lowercase()
    val technical =
        listOf(
            "failed to lookup address information",
            "lookup address information",
            "no address associated with hostname",
            "temporary failure in name resolution",
            "name or service not known",
            "nodename nor servname provided",
            "could not resolve host",
            "couldn't resolve host",
            "cannot resolve host",
            "unknown host",
            "no such host",
            "host not found",
            "could not find host",
            "couldn't find host",
            "dns error",
            "dns lookup",
            "getaddrinfo",
            "gaierror",
            "failed to resolve",
            "couldn't resolve",
            "could not resolve",
            "unable to resolve",
            "error resolving",
            "no se pudo resolver",
            "nombre o servicio desconocido",
            "no se conoce el nombre",
            "error de dns",
            "servidor no encontrado",
        ).any { text.contains(it) }
    if (technical) return true
    // Some localized errors keep the friendly-looking "{host} could not be found" wording.
    // Don't turn a missing file or folder into a server error, though.
    val localized =
        listOf(
            "no se pudo encontrar",
            "no se encontró el servidor",
            "no se encontro el servidor",
        ).any { text.contains(it) }
    val fileError =
        listOf(
            "archivo",
            "fichero",
            "carpeta",
            "directorio",
            "elemento",
            "lista",
        ).any { text.contains(it) }
    return localized && !fileError
}

private fun isEllipsisSeparator(c: Char): Boolean =
    c == '-' || c == '_' || c == '.' || c.isWhitespace() || c == '/' || c == '\\'

private fun isEllipsisBoundary(text: String, index: Int): Boolean =
    index <= 0 ||
        index >= text.length ||
        isEllipsisSeparator(text[index - 1]) ||
        isEllipsisSeparator(text[index])

/** Multi-part extensions that must stay together when a filename is shortened. */
private val CompoundExtensionSuffixes =
    listOf(
        ".tar.gz",
        ".tar.bz2",
        ".tar.xz",
        ".tar.zst",
        ".tar.lz",
        ".tar.lzma",
        ".tar.7z",
        ".tar.z",
    )

/**
 * Where the filename's extension starts, keeping compound extensions such as `.tar.gz` whole.
 * Returns the text length when there is no extension.
 */
private fun extensionStartIndex(text: String): Int {
    if (text.isEmpty()) return 0
    val baseStart = text.indexOfLast { it == '/' || it == '\\' }.let { if (it >= 0) it + 1 else 0 }
    val fileName = text.substring(baseStart).lowercase()
    CompoundExtensionSuffixes.firstOrNull { fileName.endsWith(it) && fileName.length > it.length }?.let {
        return text.length - it.length
    }
    val dot = text.lastIndexOf('.', text.length - 1)
    if (dot > baseStart) {
        val ext = text.substring(dot + 1)
        if (ext.isNotEmpty() && ext.length <= 12 && ext.none { it.isWhitespace() } && ext.any { it.isLetter() }) {
            return dot
        }
    }
    return text.length
}

private fun middleEllipsisCandidate(text: String, end: Int, start: Int): String {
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

/**
 * Inserts zero-width-space break opportunities at filename separators and just before the final
 * extension dot (keeping compound extensions such as `.tar.gz` together), so a wrapped filename
 * never breaks in the middle of a word.
 */
private fun withFilenameBreaks(text: String): String {
    if (text.isEmpty()) return text
    val extensionStart = extensionStartIndex(text)
    val out = StringBuilder(text.length + 8)
    for (i in text.indices) {
        val c = text[i]
        if (i == extensionStart && c == '.') out.append('\u200B')
        out.append(c)
        if ((c == '-' || c == '_' || c == '/' || c == '\\') && i + 1 < text.length) {
            out.append('\u200B')
        }
    }
    return out.toString()
}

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
    val visualText = remember(text) { withFilenameBreaks(text) }
    BoxWithConstraints(modifier = modifier.clearAndSetSemantics { contentDescription = text }) {
        val maxWidth = constraints.maxWidth
        if (maxWidth == Constraints.Infinity) {
            Text(visualText, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
        } else {
            val display =
                remember(text, style, maxWidth, maxLines, layoutDirection, measurer) {
                    middleEllipsis(text, style, maxWidth, maxLines, layoutDirection, measurer)
                }
            Text(display, style = style, color = color, maxLines = maxLines, overflow = TextOverflow.Clip)
        }
    }
}

/** The filename shortened in the middle with "…" so it fits [maxWidth], keeping its extension. */
private fun middleEllipsis(
    text: String,
    style: TextStyle,
    maxWidth: Int,
    maxLines: Int,
    layoutDirection: LayoutDirection,
    measurer: TextMeasurer,
): String {
    val visualText = withFilenameBreaks(text)
    val maxWidthConstraints = Constraints(maxWidth = maxWidth)
    val full =
        measurer.measure(
            text = visualText,
            style = style,
            maxLines = maxLines,
            softWrap = true,
            constraints = maxWidthConstraints,
            layoutDirection = layoutDirection,
        )
    if (!full.didOverflowHeight && !full.didOverflowWidth) return visualText
    fun fits(candidate: String): Boolean {
        val layout =
            measurer.measure(
                text = withFilenameBreaks(candidate),
                style = style,
                maxLines = maxLines,
                softWrap = true,
                constraints = maxWidthConstraints,
                layoutDirection = layoutDirection,
            )
        return !layout.didOverflowHeight && !layout.didOverflowWidth
    }

    val n = text.length
    var result: String? = null
    if (n > 0) {
        val extensionStart = extensionStartIndex(text)
        // Try boundary-aligned cuts only, keeping the extension suffix whole.
        // Prefer cuts that keep the most text, then the most balanced split.
        val boundaries =
            (0..extensionStart)
                .filter { isEllipsisBoundary(text, it) }
                .distinct()
        val cuts =
            buildList {
                for (end in boundaries) {
                    for (start in boundaries) {
                        if (end > start) continue
                        val prefix =
                            text.substring(0, end)
                                .replace("…", "")
                                .trimEnd { isEllipsisSeparator(it) }
                        val suffix =
                            text.substring(start)
                                .replace("…", "")
                                .trimStart { isEllipsisSeparator(it) }
                        if (prefix.isEmpty() && suffix.isEmpty()) continue
                        add(Triple(end, start, prefix.length + suffix.length))
                    }
                }
            }.sortedWith(
                compareByDescending<Triple<Int, Int, Int>> { it.third }
                    .thenBy { kotlin.math.abs(it.first - (n - it.second)) },
            )
        val seen = HashSet<String>()
        for ((end, start, _) in cuts) {
            val candidate = middleEllipsisCandidate(text, end, start)
            if (candidate == "…" || !seen.add(candidate)) continue
            if (fits(candidate)) {
                result = candidate
                break
            }
        }
    }
    if (result == null && n > 0) {
        // No separator boundary leaves a readable part (a single very long word):
        // fall back to a balanced character cut, still keeping the extension whole.
        val extensionStart = extensionStartIndex(text)
        var head = (n - 1) / 2
        var tail = n - 1 - head
        var guard = 0
        while (head + tail > 4 && guard < n * 2 + 4) {
            guard++
            val end = minOf(head, extensionStart)
            val start = minOf(n - tail, extensionStart)
            if (end <= start) {
                val candidate = middleEllipsisCandidate(text, end, start)
                if (candidate != "…" && fits(candidate)) {
                    result = candidate
                    break
                }
            }
            if (head >= tail && head > 0) head-- else if (tail > 0) tail-- else break
        }
    }
    return withFilenameBreaks(result ?: "…")
}

/** The download's figures in the 1DM style: "49.6 MB / 62.6 MB · 435 KB/s · 31 s". */
@Composable
private fun downloadInfoLine(item: MdmDownload): String {
    val parts = ArrayList<String>()
    val size = item.size
    val done = item.downloaded
    if (size > 0) {
        parts.add("${MdmFormat.bytes(done)} / ${MdmFormat.bytes(size)}")
    } else if (done > 0) {
        parts.add(MdmFormat.bytes(done))
    }
    when (item.status) {
        MdmDownloadStatus.Active -> {
            if (item.speed > 0) parts.add(MdmFormat.rate(item.speed))
            item.left?.takeIf { it > 0 }?.let { parts.add(MdmFormat.left(it)) }
        }
        MdmDownloadStatus.Paused -> parts.add(tr("Paused"))
        MdmDownloadStatus.Queued -> parts.add(tr("Waiting in queue"))
        MdmDownloadStatus.Done ->
            if (size <= 0) {
                val detail = tr(item.detail).trim()
                if (detail.isNotEmpty()) parts.add(detail) else parts.add(tr("Finished"))
            }
        MdmDownloadStatus.Failed -> Unit
    }
    if (parts.isEmpty()) return tr(item.detail)
    return parts.joinToString(" · ")
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
private fun DownloadRow(
    item: MdmDownload,
    shape: Shape,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAction: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onOpenFolder: () -> Unit,
    onChangeFolder: ((MdmDownload) -> Unit)? = null,
    onFreeUpSpace: ((MdmDownload) -> Unit)? = null,
    onDelete: () -> Unit,
    onVerifyChecksum: () -> Unit,
    onProperties: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var showErrorDetail by remember(item.id) { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    val failed = item.status == MdmDownloadStatus.Failed
    val lowSpace = failed && isLowSpaceError(item.detail)
    val hasSpaceAction = lowSpace && (onChangeFolder != null || onFreeUpSpace != null)
    val tileColors =
        when (item.status) {
            MdmDownloadStatus.Active -> colors.primaryContainer to colors.onPrimaryContainer
            MdmDownloadStatus.Queued, MdmDownloadStatus.Paused ->
                colors.secondaryContainer to colors.onSecondaryContainer
            MdmDownloadStatus.Done -> colors.surfaceContainerHigh to colors.primary
            MdmDownloadStatus.Failed -> colors.errorContainer to colors.onErrorContainer
        }
    val tileColor by
        animateColorAsState(
            targetValue = tileColors.first,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "downloadTile",
        )
    val tileContent by
        animateColorAsState(
            targetValue = tileColors.second,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "downloadTileContent",
        )
    val icon = if (selected) R.drawable.glyph_check_filled else mdmFileTypeIcon(item)
    val badgeShape =
        rememberMorphShape(
            when (item.status) {
                MdmDownloadStatus.Active -> MaterialShapes.Cookie9Sided
                MdmDownloadStatus.Queued, MdmDownloadStatus.Paused -> MaterialShapes.Cookie12Sided
                MdmDownloadStatus.Done -> MaterialShapes.Clover4Leaf
                MdmDownloadStatus.Failed -> MaterialShapes.Cookie6Sided
            }
        )
    val interaction = remember { MutableInteractionSource() }
    val contentPadding = PaddingValues(start = 8.dp, top = 2.dp, bottom = 12.dp, end = 4.dp)
    Surface(
        modifier =
            Modifier.fillMaxWidth()
                .mdmPressBounce(interaction, pressedScale = 0.96f)
                .animateContentSize(animationSpec = tween(180, easing = MdmEaseOut))
                .combinedClickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onClick()
                    },
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (item.status == MdmDownloadStatus.Done) onLongClick() else menuOpen = true
                    },
                ),
        shape = shape,
        color = if (selected) colors.secondaryContainer else colors.surfaceContainer,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(contentPadding)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    MdmMorphBox(
                        shape = badgeShape,
                        color = tileColor,
                        modifier = Modifier.size(40.dp),
                    ) {
                        val nudge = glyphNudge(icon)
                        Icon(
                            painterResource(icon),
                            contentDescription = null,
                            tint = tileContent,
                            modifier = Modifier.size(20.dp).offset(x = nudge.x, y = nudge.y),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                MiddleEllipsisText(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                )
                Spacer(Modifier.width(12.dp))
                if (item.status != MdmDownloadStatus.Done) {
                    val actionInteraction = remember { MutableInteractionSource() }
                    FilledTonalIconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onAction()
                        },
                        modifier = Modifier.size(40.dp).mdmPressBounce(actionInteraction, pressedScale = 0.9f),
                        shapes = IconButtonDefaults.shapes(),
                        interactionSource = actionInteraction,
                    ) {
                        val iconModifier =
                            Modifier.size(20.dp).offset(y = if (failed) 0.5.dp else 0.dp)
                        when (item.status) {
                            MdmDownloadStatus.Active ->
                                Icon(
                                    painterResource(R.drawable.glyph_pause),
                                    contentDescription = tr("Pause {name}").replace("{name}", item.name),
                                    modifier = iconModifier,
                                )
                            MdmDownloadStatus.Queued,
                            MdmDownloadStatus.Paused ->
                                Icon(
                                    painterResource(R.drawable.glyph_play),
                                    contentDescription = tr("Start {name}").replace("{name}", item.name),
                                    modifier = iconModifier,
                                )
                            MdmDownloadStatus.Failed ->
                                Icon(
                                    painterResource(R.drawable.glyph_retry),
                                    contentDescription = tr("Retry {name}").replace("{name}", item.name),
                                    modifier = iconModifier,
                                )
                            MdmDownloadStatus.Done -> Unit
                        }
                    }
                }
                DownloadMoreMenu(
                    item = item,
                    showButton = item.status == MdmDownloadStatus.Done,
                    menuOpen = menuOpen,
                    onMenuOpenChange = { menuOpen = it },
                    onAction = onAction,
                    onOpen = onOpen,
                    onShare = onShare,
                    onOpenFolder = onOpenFolder,
                    onDelete = onDelete,
                    onVerifyChecksum = onVerifyChecksum,
                    onProperties = onProperties,
                )
            }
            Spacer(Modifier.height(if (failed) 1.dp else 2.dp))
            Column(
                modifier = Modifier.fillMaxWidth().padding(start = 60.dp),
                verticalArrangement = Arrangement.spacedBy(if (failed) 1.dp else 2.dp),
            ) {
                if (failed) {
                    val dnsError = isDnsLookupError(item.detail)
                    val primary = if (dnsError) tr(FRIENDLY_DNS_ERROR) else tr(item.detail)
                    Text(
                        primary,
                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                        color = colors.error,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val hasRawDetail =
                        dnsError &&
                            item.detail.isNotBlank() &&
                            item.detail != primary &&
                            item.detail != FRIENDLY_DNS_ERROR
                    if (hasRawDetail) {
                        RowTextButton(
                            label = if (showErrorDetail) tr("Hide details") else tr("Show details"),
                            onClick = { showErrorDetail = !showErrorDetail },
                            modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
                        )
                        AnimatedVisibility(
                            visible = showErrorDetail,
                            enter = fadeIn(tween(140, easing = MdmEaseOut)),
                            exit = fadeOut(tween(90, easing = MdmEaseIn)),
                        ) {
                            Text(
                                item.detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 4,
                                softWrap = true,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    Text(
                        downloadInfoLine(item),
                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                        color = if (item.status == MdmDownloadStatus.Done) colors.primary else colors.onSurfaceVariant,
                        maxLines = 2,
                        softWrap = true,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                val showProgress =
                    item.status == MdmDownloadStatus.Active ||
                        ((item.status == MdmDownloadStatus.Paused || item.status == MdmDownloadStatus.Queued) &&
                            item.progress > 0f)
                if (showProgress) {
                    LinearWavyProgressIndicator(
                        progress = { item.progress },
                        modifier =
                            Modifier.fillMaxWidth().semantics {
                                progressBarRangeInfo = ProgressBarRangeInfo(item.progress, 0f..1f)
                            },
                        color = if (item.status == MdmDownloadStatus.Active) colors.primary else colors.secondary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
            }
            if (lowSpace && hasSpaceAction) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(start = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    if (onChangeFolder != null) {
                        RowTextButton(
                            label = tr("Change folder"),
                            onClick = { onChangeFolder(item) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                    if (onFreeUpSpace != null) {
                        RowTextButton(
                            label = tr("Free up space"),
                            onClick = { onFreeUpSpace(item) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadMoreMenu(
    item: MdmDownload,
    showButton: Boolean,
    menuOpen: Boolean,
    onMenuOpenChange: (Boolean) -> Unit,
    onAction: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onOpenFolder: () -> Unit,
    onDelete: () -> Unit,
    onVerifyChecksum: () -> Unit,
    onProperties: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Box {
        if (showButton) {
            val interaction = remember { MutableInteractionSource() }
            FilledTonalIconButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onMenuOpenChange(true)
                },
                modifier = Modifier.size(40.dp).mdmPressBounce(interaction, pressedScale = 0.9f),
                shapes = IconButtonDefaults.shapes(),
                interactionSource = interaction,
            ) {
                Icon(
                    painterResource(R.drawable.glyph_more),
                    contentDescription = tr("More actions for {name}").replace("{name}", item.name),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        DropdownMenuPopup(
            expanded = menuOpen,
            onDismissRequest = { onMenuOpenChange(false) },
        ) {
            val actions: List<Triple<Int, String, () -> Unit>> =
                buildList {
                    when (item.status) {
                        MdmDownloadStatus.Done -> {
                            add(
                                Triple(R.drawable.glyph_open, tr("Open")) {
                                    onMenuOpenChange(false)
                                    onOpen()
                                },
                            )
                            add(
                                Triple(R.drawable.glyph_share, tr("Share")) {
                                    onMenuOpenChange(false)
                                    onShare()
                                },
                            )
                            add(
                                Triple(R.drawable.glyph_folder, tr("Open folder")) {
                                    onMenuOpenChange(false)
                                    onOpenFolder()
                                },
                            )
                            add(
                                Triple(R.drawable.glyph_check, tr("Verify checksum")) {
                                    onMenuOpenChange(false)
                                    onVerifyChecksum()
                                },
                            )
                        }
                        MdmDownloadStatus.Failed ->
                            add(
                                Triple(R.drawable.glyph_retry, tr("Retry")) {
                                    onMenuOpenChange(false)
                                    onAction()
                                },
                            )
                        MdmDownloadStatus.Active ->
                            add(
                                Triple(R.drawable.glyph_pause, tr("Pause")) {
                                    onMenuOpenChange(false)
                                    onAction()
                                },
                            )
                        MdmDownloadStatus.Queued,
                        MdmDownloadStatus.Paused ->
                            add(
                                Triple(R.drawable.glyph_play, tr("Resume")) {
                                    onMenuOpenChange(false)
                                    onAction()
                                },
                            )
                    }
                    add(
                        Triple(R.drawable.glyph_info, tr("Properties")) {
                            onMenuOpenChange(false)
                            onProperties()
                        },
                    )
                }
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 2)) {
                actions.forEachIndexed { i, (icon, label, action) ->
                    DropdownMenuItem(
                        onClick = action,
                        text = { Text(label) },
                        leadingIcon = {
                            Icon(
                                painterResource(icon),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        shape = MenuDefaults.itemShape(i, actions.size).shape,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            DropdownMenuGroup(shapes = MenuDefaults.groupShape(1, 2)) {
                DropdownMenuItem(
                    onClick = {
                        onMenuOpenChange(false)
                        onDelete()
                    },
                    text = { Text(tr("Delete")) },
                    leadingIcon = {
                        Icon(
                            painterResource(R.drawable.glyph_trash),
                            contentDescription = null,
                            tint = colors.error,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    shape = MenuDefaults.itemShape(0, 1).shape,
                )
            }
        }
    }
}
