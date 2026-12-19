package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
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
    val added: String = "",
)

private val MdmFilters = listOf("All", "Unfinished", "Finished", "Failed")

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun MdmDownloadsScreen(
    items: List<MdmDownload>,
    selectedFilter: String = "All",
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onFilterChange: (String) -> Unit = {},
    onItemClick: (MdmDownload) -> Unit = {},
    onItemAction: (MdmDownload) -> Unit = {},
    onOpen: (MdmDownload) -> Unit = onItemClick,
    onShare: (MdmDownload) -> Unit = {},
    onOpenFolder: (MdmDownload) -> Unit = {},
) {
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf("Order added") }
    val shown =
        items
            .filter {
                query.isBlank() ||
                    it.name.contains(query.trim(), ignoreCase = true) ||
                    it.detail.contains(query.trim(), ignoreCase = true)
            }
            .let { list ->
                when (sort) {
                    "Name (A to Z)" -> list.sortedBy { it.name.lowercase() }
                    "Name (Z to A)" -> list.sortedByDescending { it.name.lowercase() }
                    "Largest first" -> list.sortedByDescending { it.size }
                    "Smallest first" -> list.sortedBy { it.size }
                    "Fastest first" -> list.sortedByDescending { it.speed }
                    "Status" -> list.sortedBy { it.status.ordinal }
                    else -> list
                }
            }
    MdmShell(
        tab = MdmTab.Downloads,
        onTab = onTab,
        onAddLink = if (items.isEmpty()) null else onAddLink,
        onAddClipboard = if (items.isEmpty()) null else onAddClipboard,
        onImportFile = if (items.isEmpty()) null else onImportFile,
    ) { inner ->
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
                val colors = MaterialTheme.colorScheme
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MdmFilters.forEach { filter ->
                        FilterChip(
                            selected = filter == selectedFilter,
                            onClick = { onFilterChange(filter) },
                            label = {
                                Text(
                                    filter,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            },
                            shapes =
                                FilterChipDefaults.shapes(
                                    shape = RoundedCornerShape(14.dp),
                                    selectedShape = CircleShape,
                                    pressedShape = RoundedCornerShape(14.dp),
                                ),
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    containerColor = colors.surface,
                                    labelColor = colors.onSurfaceVariant,
                                    iconColor = colors.onSurfaceVariant,
                                    selectedContainerColor = colors.secondaryContainer,
                                    selectedLabelColor = colors.onSecondaryContainer,
                                    selectedLeadingIconColor = colors.onSecondaryContainer,
                                    selectedTrailingIconColor = colors.onSecondaryContainer,
                                ),
                            border =
                                if (filter == selectedFilter) null
                                else BorderStroke(1.dp, colors.outlineVariant),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search downloads") },
                        leadingIcon = {
                            Icon(
                                painterResource(R.drawable.glyph_search),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        },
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
                                focusedLeadingIconColor = colors.onSurfaceVariant,
                                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                            ),
                        modifier = Modifier.weight(1f),
                    )
                    var sortOpen by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { sortOpen = true }) {
                            Icon(
                                painterResource(R.drawable.glyph_sliders),
                                contentDescription = "Sort downloads",
                                tint = colors.onSurfaceVariant,
                            )
                        }
                        DropdownMenuPopup(expanded = sortOpen, onDismissRequest = { sortOpen = false }) {
                            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                                listOf("Order added", "Name (A to Z)", "Name (Z to A)", "Largest first", "Smallest first", "Fastest first", "Status")
                                    .forEachIndexed { i, option ->
                                        DropdownMenuItem(
                                            onClick = { sort = option; sortOpen = false },
                                            text = { Text(option) },
                                            shape = MenuDefaults.itemShape(i, 7).shape,
                                        )
                                    }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (items.isEmpty()) {
                    MdmEmptyState(
                        icon = R.drawable.glyph_download,
                        title = "No downloads",
                        subtitle = "Add a link or share one to start downloading.",
                        buttonLabel = "Add link",
                        onButtonClick = onAddLink,
                    )
                } else if (shown.isEmpty()) {
                    Text(
                        "No downloads match",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                    )
                } else {
                    MdmGroupedColumn(count = shown.size) { index, shape ->
                        val item = shown[index]
                        DownloadRow(
                            item = item,
                            shape = shape,
                            onClick = { onItemClick(item) },
                            onAction = { onItemAction(item) },
                            onOpen = { onOpen(item) },
                            onShare = { onShare(item) },
                            onOpenFolder = { onOpenFolder(item) },
                        )
                    }
                }
                Spacer(Modifier.height(MdmFabClearance))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun DownloadRow(
    item: MdmDownload,
    shape: Shape,
    onClick: () -> Unit,
    onAction: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onOpenFolder: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }
    val tileColors =
        when (item.status) {
            MdmDownloadStatus.Active -> colors.primaryContainer to colors.onPrimaryContainer
            MdmDownloadStatus.Queued, MdmDownloadStatus.Paused ->
                colors.secondaryContainer to colors.onSecondaryContainer
            MdmDownloadStatus.Done -> colors.surfaceContainerHigh to colors.primary
            MdmDownloadStatus.Failed -> colors.errorContainer to colors.onErrorContainer
        }
    val icon =
        when {
            item.status == MdmDownloadStatus.Failed -> R.drawable.glyph_warn
            item.status == MdmDownloadStatus.Done -> R.drawable.glyph_check
            item.kind == "video" -> R.drawable.glyph_video
            else -> R.drawable.glyph_download
        }
    val badgePolygon =
        remember(item.status) {
            when (item.status) {
                MdmDownloadStatus.Active -> MaterialShapes.Cookie9Sided
                MdmDownloadStatus.Queued, MdmDownloadStatus.Paused -> MaterialShapes.Cookie12Sided
                MdmDownloadStatus.Done -> MaterialShapes.Clover4Leaf
                MdmDownloadStatus.Failed -> MaterialShapes.Cookie6Sided
            }
        }
    val badgeShape = badgePolygon.toShape()
    MdmCompactCard(
        onClick = onClick,
        shape = shape,
        contentPadding = PaddingValues(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = badgeShape,
            color = tileColors.first,
            contentColor = tileColors.second,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                item.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
            Text(
                item.detail.ltrIsolated(),
                style = MaterialTheme.typography.bodySmall.mdmTnum(),
                color =
                    when (item.status) {
                        MdmDownloadStatus.Failed -> colors.error
                        MdmDownloadStatus.Done -> colors.primary
                        else -> colors.onSurfaceVariant
                    },
            )
            if (item.status == MdmDownloadStatus.Active) {
                LinearWavyProgressIndicator(
                    progress = { item.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }
        }
        if (item.status == MdmDownloadStatus.Done) {
            Box {
                IconButton(
                    onClick = { menuOpen = true },
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        painterResource(R.drawable.glyph_more),
                        contentDescription = "More actions for ${item.name}",
                    )
                }
                DropdownMenuPopup(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                ) {
                    DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 2)) {
                        val actions =
                            listOf(
                                Triple(R.drawable.glyph_open, "Open") {
                                    menuOpen = false
                                    onOpen()
                                },
                                Triple(R.drawable.glyph_share, "Share") {
                                    menuOpen = false
                                    onShare()
                                },
                                Triple(R.drawable.glyph_folder, "Open folder") {
                                    menuOpen = false
                                    onOpenFolder()
                                },
                            )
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
                                menuOpen = false
                                onAction()
                            },
                            text = { Text("Delete") },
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
        } else {
            IconButton(onClick = onAction, shapes = IconButtonDefaults.shapes()) {
                when (item.status) {
                    MdmDownloadStatus.Active ->
                        Icon(
                            painterResource(R.drawable.glyph_pause),
                            contentDescription = "Pause ${item.name}",
                        )
                    MdmDownloadStatus.Queued,
                    MdmDownloadStatus.Paused,
                    MdmDownloadStatus.Failed ->
                        Icon(
                            painterResource(R.drawable.glyph_play),
                            contentDescription = "Start ${item.name}",
                        )
                    MdmDownloadStatus.Done -> Unit
                }
            }
        }
    }
}
