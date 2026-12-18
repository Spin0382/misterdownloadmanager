package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmTheme

/** What the Home dashboard shows, all passed in: previews render it with no clock or device. */
@Immutable
data class MdmHomeState(
    val allDone: Boolean = false,
    val rate: String = "12.4 MB/s",
    val running: Int = 2,
    val paused: Int = 1,
    val progress: Float = 0.62f,
    val summary: String = "3 min left",
    val downloading: Int = 2,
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
    @DrawableRes val icon: Int,
    val label: String,
    val value: String,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmHomeScreen(
    state: MdmHomeState = MdmHomeState(),
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onPauseAll: () -> Unit = {},
) {
    val subtitle =
        if (state.allDone) "Everything is downloaded"
        else "${state.downloading} downloading · ${state.freeSpace} free"
    MdmShell(
        tab = MdmTab.Home,
        onTab = onTab,
        title = "Home",
        subtitle = subtitle,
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
            if (state.allDone) {
                IdleCard()
            } else {
                SummaryCard(state = state, onPauseAll = onPauseAll)
            }
            StatsGrid(state = state, onOpenDownloads = { onTab(MdmTab.Downloads) })
            FactsCard(state = state)
            if (state.waitingInQueue > 0) {
                WaitingNote(state.waitingInQueue)
            }
            // Clear of the extended FAB while the list scrolls under it.
            Spacer(Modifier.height(88.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SummaryCard(state: MdmHomeState, onPauseAll: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Downloading now",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                state.rate,
                style =
                    MaterialTheme.typography.displaySmallEmphasized.copy(
                        fontFeatureSettings = "tnum"
                    ),
            )
            LinearWavyProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MdmTheme.extraColors.progressTrack,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "${state.running} running · ${state.paused} paused · ${state.summary}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onPauseAll,
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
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

@Composable
private fun IdleCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                "Everything is downloaded",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                "Add a link to start another download.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatsGrid(state: MdmHomeState, onOpenDownloads: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatTile(
                value = state.downloading,
                label = "Downloading",
                icon = R.drawable.glyph_download,
                accent = MaterialTheme.colorScheme.primary,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                value = state.unfinished,
                label = "Unfinished",
                icon = R.drawable.glyph_clock,
                accent = MdmTheme.extraColors.warning,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatTile(
                value = state.finished,
                label = "Finished",
                icon = R.drawable.glyph_check,
                accent = MdmTheme.extraColors.success,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
            StatTile(
                value = state.failed,
                label = "Failed",
                icon = R.drawable.glyph_warn,
                accent = MaterialTheme.colorScheme.error,
                onClick = onOpenDownloads,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatTile(
    value: Int,
    label: String,
    @DrawableRes icon: Int,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    value.toString(),
                    style =
                        MaterialTheme.typography.headlineMediumEmphasized.copy(
                            fontFeatureSettings = "tnum"
                        ),
                )
                Icon(
                    painterResource(icon),
                    contentDescription = null,
                    tint = if (value > 0) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FactsCard(state: MdmHomeState) {
    val facts =
        listOf(
            MdmFact(R.drawable.glyph_folder, "Free space", state.freeSpace),
            MdmFact(R.drawable.glyph_globe, "Connection", state.connection),
            MdmFact(R.drawable.glyph_clock, "Next run", state.nextRun),
            MdmFact(R.drawable.glyph_queues, "Upload", state.upload),
        )
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            for (pair in facts.chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    pair.forEach { fact ->
                        FactCell(fact = fact, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun FactCell(fact: MdmFact, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(fact.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                fact.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(fact.value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun WaitingNote(count: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(R.drawable.glyph_clock),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
        Text(
            "$count waiting in a queue",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
