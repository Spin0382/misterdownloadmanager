package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R

@Immutable
data class MdmQueue(
    val name: String,
    val running: Boolean,
    val count: Int,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmQueuesScreen(
    queues: List<MdmQueue>,
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onStart: (MdmQueue) -> Unit = {},
    onStop: (MdmQueue) -> Unit = {},
) {
    MdmShell(
        tab = MdmTab.Queues,
        onTab = onTab,
        title = "Queues",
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
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                if (queues.isEmpty()) {
                    EmptyQueues()
                } else {
                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                    ) {
                        queues.forEachIndexed { index, queue ->
                            QueueRow(
                                queue = queue,
                                index = index,
                                count = queues.size,
                                onStart = { onStart(queue) },
                                onStop = { onStop(queue) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(112.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun EmptyQueues() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = MdmBadgeShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.glyph_queues),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Text(
                "No queues yet",
                style = MaterialTheme.typography.titleMediumEmphasized,
                modifier = Modifier.semantics { heading() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueRow(
    queue: MdmQueue,
    index: Int,
    count: Int,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors =
            ListItemDefaults.segmentedColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        leadingContent = {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = MdmBadgeShape,
                color =
                    if (queue.running) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor =
                    if (queue.running) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.glyph_queues),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        },
        supportingContent = {
            Text(
                (if (queue.running) "Running" else "Stopped") +
                    ", ${queue.count} " +
                    (if (queue.count == 1) "download" else "downloads"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingContent = {
            if (queue.running) {
                FilledTonalButton(
                    onClick = onStop,
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                ) {
                    Text("Stop")
                }
            } else {
                Button(
                    onClick = onStart,
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                ) {
                    Text("Start")
                }
            }
        },
    ) {
        Text(queue.name, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun MdmPlaceholderScreen(
    tab: MdmTab,
    title: String,
    message: String,
    onTab: (MdmTab) -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    MdmShell(tab = tab, onTab = onTab, title = title) { inner ->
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
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = MdmBadgeShape,
                            color = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painterResource(R.drawable.glyph_sliders),
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                        Text(
                            message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(112.dp))
            }
        }
    }
}
