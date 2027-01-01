package com.misterdownloadmanager.android.m3e.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.mdmNumeral
import com.misterdownloadmanager.android.m3e.theme.mdmTnum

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
    val alt: RoundedPolygon,
    val filter: String,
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
    onOpenDownloads: (String) -> Unit = { onTab(MdmTab.Downloads) },
    onAddLink: () -> Unit = {},
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onAddTorrent: (() -> Unit)? = null,
    onPauseAll: () -> Unit = {},
    notice: (@Composable () -> Unit)? = null,
) {
    MdmShell(
        tab = MdmTab.Home,
        onTab = onTab,
        notice = notice,
        onAddLink = if (state.allDone) null else onAddLink,
        onAddClipboard = if (state.allDone) null else onAddClipboard,
        onImportFile = if (state.allDone) null else onImportFile,
        onAddTorrent = if (state.allDone) null else onAddTorrent,
    ) { inner ->
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .mdmShapeBackdrop(MdmBackdropVariant.Home, topInset = inner.calculateTopPadding())
                    .padding(inner)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .align(Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AnimatedContent(
                    targetState = state.allDone,
                    transitionSpec = {
                        fadeIn(tween(180, easing = MdmEaseOut)) togetherWith
                            fadeOut(tween(120, easing = MdmEaseOut))
                    },
                    label = "homeCard",
                ) { done ->
                    if (done) {
                        IdleCard(onAddLink = onAddLink)
                    } else {
                        DownloadingCard(state = state, onPauseAll = onPauseAll)
                    }
                }
                CountsSection(state = state, onOpenDownloads = onOpenDownloads)
                FactsSection(state = state)
            }
            Spacer(Modifier.height(MdmFabClearance))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DownloadingCard(state: MdmHomeState, onPauseAll: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val pauseInteraction = remember { MutableInteractionSource() }
    val (figure, unit) = splitRate(tr(state.rate))
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                tr("Downloading now"),
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.semantics { heading() },
            )
            // The speed figure and its unit always read left to right ("12.4 MB/s"), even in RTL.
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row {
                    Text(
                        figure.ltrIsolated(),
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
                            unit.ltrIsolated(),
                            style = MaterialTheme.typography.titleLarge.mdmTnum(),
                            modifier = Modifier.alignByBaseline(),
                        )
                    }
                }
            }
            LinearWavyProgressIndicator(
                progress = { state.progress },
                modifier =
                    Modifier.fillMaxWidth().semantics {
                        progressBarRangeInfo = ProgressBarRangeInfo(state.progress, 0f..1f)
                    },
                color = colors.primary,
                trackColor = colors.surfaceContainerHighest,
            )
            val runningText = tr("{n} running").replace("{n}", state.running.toString())
            val pausedText =
                if (state.paused == 1) tr("1 paused")
                else tr("{n} paused").replace("{n}", state.paused.toString())
            val queuedText = tr("{n} queued").replace("{n}", state.waitingInQueue.toString())
            val summaryText = if (state.summary.isNotBlank()) tr(state.summary) else ""
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        runningText,
                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        pausedText,
                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        queuedText,
                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        summaryText,
                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Button(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onPauseAll()
                },
                modifier = Modifier.fillMaxWidth().mdmPressBounce(pauseInteraction, pressedScale = 0.97f),
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                interactionSource = pauseInteraction,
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
                Text(tr(if (state.running > 0) "Pause all" else "Resume all"))
            }
        }
    }
}

@Composable
private fun IdleCard(onAddLink: () -> Unit) {
    MdmEmptyState(
        icon = R.drawable.glyph_check_filled,
        title = tr("Everything is downloaded"),
        subtitle = tr("Add a link to start another download."),
        buttonLabel = tr("Add link"),
        onButtonClick = onAddLink,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CountsSection(state: MdmHomeState, onOpenDownloads: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val rows =
        listOf(
            MdmCount(
                R.drawable.glyph_clock_filled,
                tr("Unfinished"),
                state.unfinished,
                colors.tertiary,
                MaterialShapes.Cookie9Sided,
                MaterialShapes.Cookie12Sided,
                "Unfinished",
            ),
            MdmCount(
                R.drawable.glyph_check_filled,
                tr("Finished"),
                state.finished,
                colors.primary,
                MaterialShapes.Clover4Leaf,
                MaterialShapes.Cookie4Sided,
                "Finished",
            ),
            MdmCount(
                R.drawable.glyph_warn_filled,
                tr("Failed"),
                state.failed,
                colors.error,
                MaterialShapes.Cookie6Sided,
                MaterialShapes.Cookie9Sided,
                "Failed",
            ),
        )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(tr("Downloads"),
            style = MaterialTheme.typography.titleLargeEmphasized,
            modifier = Modifier.padding(horizontal = 4.dp).semantics { heading() },
        )
        MdmGroupedColumn(count = rows.size) { index, shape ->
            val row = rows[index]
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onOpenDownloads(row.filter)
                },
                modifier = Modifier.fillMaxWidth().mdmPressBounce(interaction, pressedScale = 0.97f),
                shape = shape,
                color = colors.surfaceContainer,
                interactionSource = interaction,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StatBadge(icon = row.icon, tint = row.accent, polygon = row.shape, alt = row.alt)
                    Text(
                        row.label,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        row.value.toString(),
                        style =
                            MaterialTheme.typography.titleLargeEmphasized.mdmNumeral(weight = 700),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatBadge(@DrawableRes icon: Int, tint: Color, polygon: RoundedPolygon, alt: RoundedPolygon) {
    val colors = MaterialTheme.colorScheme
    val shape = rememberCyclingMorphShape(remember(polygon, alt) { listOf(polygon, alt) })
    MdmMorphBox(
        shape = shape,
        color = colors.surfaceContainerHighest,
        modifier = Modifier.size(38.dp),
    ) {
        Icon(
            painterResource(icon),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun FactsSection(state: MdmHomeState) {
    val colors = MaterialTheme.colorScheme
    val noneText = tr("None")
    fun isNone(value: String): Boolean = value.isBlank() || value == "None" || value == noneText
    val facts =
        buildList {
            add(MdmFact(tr("Free space"), tr(state.freeSpace)))
            add(MdmFact(tr("Connection"), tr(state.connection)))
            if (!isNone(state.nextRun)) {
                add(MdmFact(tr("Next run"), tr(state.nextRun)))
            }
            if (!isNone(state.upload)) {
                add(MdmFact(tr("Upload"), tr(state.upload)))
            }
        }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            for (pair in facts.chunked(2)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                                style = MaterialTheme.typography.titleSmall.mdmTnum(),
                            )
                        }
                    }
                }
            }
        }
    }
}
