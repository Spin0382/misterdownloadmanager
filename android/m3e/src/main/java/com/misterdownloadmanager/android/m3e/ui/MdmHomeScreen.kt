package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.mdmNumeral

/** What the Home dashboard shows, all passed in: previews render it with no clock or device. */
@Immutable
data class MdmHomeState(
    val allDone: Boolean = false,
    val rate: String = "12.4 MB/s",
    val running: Int = 2,
    val paused: Int = 1,
    val progress: Float = 0.62f,
    val summary: String = "3 min left",
    val unfinished: Int = 4,
    val finished: Int = 18,
    val failed: Int = 1,
    val waitingInQueue: Int = 1,
    val freeSpace: String = "24.1 GB",
    val connection: String = "Wi-Fi",
    val nextRun: String = "Today, 22:00",
    val upload: String = "None",
)

@Immutable
private data class MdmFact(
    val label: String,
    val value: String,
)

@Immutable
private data class MdmCount(
    @DrawableRes val icon: Int,
    val label: String,
    val value: Int,
    val accent: Color,
    val shape: RoundedPolygon,
)

/** Splits "12.4 MB/s" into the figure and its unit, so the numeral can carry the size. */
private fun splitRate(rate: String): Pair<String, String> {
    val at = rate.indexOf(' ')
    return if (at <= 0) rate to "" else rate.substring(0, at) to rate.substring(at + 1)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmHomeScreen(
    state: MdmHomeState = MdmHomeState(),
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onPauseAll: () -> Unit = {},
) {
    MdmShell(
        tab = MdmTab.Home,
        onTab = onTab,
        onAddLink = onAddLink,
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
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                if (state.allDone) {
                    IdleCard()
                } else {
                    DownloadingCard(state = state, onPauseAll = onPauseAll)
                }
                CountsSection(state = state, onOpenDownloads = { onTab(MdmTab.Downloads) })
                FactsSection(state = state)
                Spacer(Modifier.height(96.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun DownloadingCard(state: MdmHomeState, onPauseAll: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val (figure, unit) = splitRate(state.rate)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Downloading now",
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.semantics { heading() },
            )
            Row {
                Text(
                    figure,
                    style =
                        MaterialTheme.typography.displayLargeEmphasized.mdmNumeral(
                            weight = 800,
                            width = 55f,
                        ),
                    modifier = Modifier.alignByBaseline(),
                )
                if (unit.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        unit,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
            LinearWavyProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth(),
                color = colors.primary,
                trackColor = MdmTheme.extraColors.progressTrack,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("${state.running} running", style = MaterialTheme.typography.bodyMedium)
                    if (state.paused > 0) {
                        Text("${state.paused} paused", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (state.waitingInQueue > 0) {
                        Text(
                            "${state.waitingInQueue} queued",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (state.summary.isNotBlank()) {
                        Text(state.summary, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Button(
                    onClick = onPauseAll,
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                ) {
                    Icon(
                        painterResource(
                            if (state.running > 0) R.drawable.glyph_pause
                            else R.drawable.glyph_download
                        ),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(if (state.running > 0) "Pause all" else "Resume all")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun IdleCard() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = colors.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MaterialShapes.Clover4Leaf.toShape(),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.glyph_check),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "Everything is downloaded",
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    "Add a link to start another download.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CountsSection(state: MdmHomeState, onOpenDownloads: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val rows =
        listOf(
            MdmCount(
                R.drawable.glyph_clock,
                "Unfinished",
                state.unfinished,
                MdmTheme.extraColors.warning,
                MaterialShapes.Cookie9Sided,
            ),
            MdmCount(
                R.drawable.glyph_check,
                "Finished",
                state.finished,
                MdmTheme.extraColors.success,
                MaterialShapes.Cookie12Sided,
            ),
            MdmCount(
                R.drawable.glyph_warn,
                "Failed",
                state.failed,
                colors.error,
                MaterialShapes.Cookie4Sided,
            ),
        )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "Downloads",
            style = MaterialTheme.typography.titleMediumEmphasized,
            modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() },
        )
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            rows.forEachIndexed { index, row ->
                SegmentedListItem(
                    onClick = onOpenDownloads,
                    shapes = ListItemDefaults.segmentedShapes(index, rows.size),
                    colors =
                        ListItemDefaults.segmentedColors(
                            containerColor = colors.surfaceContainerHigh,
                        ),
                    leadingContent = {
                        StatBadge(icon = row.icon, tint = row.accent, polygon = row.shape)
                    },
                    trailingContent = {
                        Text(
                            row.value.toString(),
                            style =
                                MaterialTheme.typography.titleLargeEmphasized.mdmNumeral(
                                    weight = 700
                                ),
                        )
                    },
                ) {
                    Text(row.label, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatBadge(@DrawableRes icon: Int, tint: Color, polygon: RoundedPolygon) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.size(44.dp),
        shape = polygon.toShape(),
        color = colors.surfaceContainerHighest,
        contentColor = tint,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}

@Composable
private fun FactsSection(state: MdmHomeState) {
    val colors = MaterialTheme.colorScheme
    val facts =
        listOf(
            MdmFact("Free space", state.freeSpace),
            MdmFact("Connection", state.connection),
            MdmFact("Next run", state.nextRun),
            MdmFact("Upload", state.upload),
        )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            for (pair in facts.chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    pair.forEach { fact ->
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                fact.label,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                fact.value,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                    }
                }
            }
        }
    }
}
