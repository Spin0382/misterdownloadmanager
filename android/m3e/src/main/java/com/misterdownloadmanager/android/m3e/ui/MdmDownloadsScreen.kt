package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmTheme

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
)

private val MdmFilters = listOf("All", "Unfinished", "Finished", "Failed")

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
fun MdmDownloadsScreen(
    items: List<MdmDownload>,
    selectedFilter: String = "All",
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onFilterChange: (String) -> Unit = {},
    onItemClick: (MdmDownload) -> Unit = {},
    onItemAction: (MdmDownload) -> Unit = {},
) {
    val active = items.count { it.status == MdmDownloadStatus.Active }
    MdmShell(
        tab = MdmTab.Downloads,
        onTab = onTab,
        title = "Downloads",
        subtitle = "$active downloading · ${items.size} in this view",
        onAddLink = onAddLink,
    ) { inner ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MdmFilters.forEach { filter ->
                    FilterChip(
                        selected = filter == selectedFilter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter) },
                        shapes = FilterChipDefaults.shapes(),
                    )
                }
            }
            Text(
                "Recent downloads",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() },
            )
            Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                items.forEachIndexed { index, item ->
                    DownloadRow(
                        item = item,
                        index = index,
                        count = items.size,
                        onClick = { onItemClick(item) },
                        onAction = { onItemAction(item) },
                    )
                }
            }
            Spacer(Modifier.height(88.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DownloadRow(
    item: MdmDownload,
    index: Int,
    count: Int,
    onClick: () -> Unit,
    onAction: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val tileColors =
        when (item.status) {
            MdmDownloadStatus.Active -> colors.primaryContainer to colors.onPrimaryContainer
            MdmDownloadStatus.Queued, MdmDownloadStatus.Paused ->
                colors.surfaceContainerHighest to colors.onSurfaceVariant
            MdmDownloadStatus.Done -> colors.secondaryContainer to colors.onSecondaryContainer
            MdmDownloadStatus.Failed -> colors.errorContainer to colors.onErrorContainer
        }
    val icon =
        when {
            item.status == MdmDownloadStatus.Failed -> R.drawable.glyph_warn
            item.kind == "video" -> R.drawable.glyph_video
            else -> R.drawable.glyph_download
        }
    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors =
            ListItemDefaults.segmentedColors(
                containerColor = colors.surfaceContainerHigh,
            ),
        leadingContent = {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = MaterialTheme.shapes.medium,
                color = tileColors.first,
                contentColor = tileColors.second,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (item.status == MdmDownloadStatus.Failed) {
                    Text(
                        item.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                    )
                } else {
                    Text(item.detail, style = MaterialTheme.typography.bodySmall)
                }
                if (item.status == MdmDownloadStatus.Active) {
                    LinearWavyProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = colors.primary,
                        trackColor = MdmTheme.extraColors.progressTrack,
                    )
                }
            }
        },
        trailingContent = {
            IconButton(onClick = onAction) {
                when (item.status) {
                    MdmDownloadStatus.Active ->
                        Icon(
                            painterResource(R.drawable.glyph_pause),
                            contentDescription = "Pause ${item.name}",
                        )
                    MdmDownloadStatus.Queued, MdmDownloadStatus.Paused, MdmDownloadStatus.Failed ->
                        Icon(
                            painterResource(R.drawable.glyph_download),
                            contentDescription = "Start ${item.name}",
                        )
                    MdmDownloadStatus.Done ->
                        Icon(
                            painterResource(R.drawable.glyph_close),
                            contentDescription = "Remove ${item.name}",
                        )
                }
            }
        },
    ) {
        Text(
            item.name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
