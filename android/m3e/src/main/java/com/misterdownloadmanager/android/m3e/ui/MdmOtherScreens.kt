package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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
    val running = queues.count { it.running }
    MdmShell(
        tab = MdmTab.Queues,
        onTab = onTab,
        title = "Queues",
        subtitle = "$running running · ${queues.size} queues",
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
            if (queues.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Text(
                        "No queues yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
                    queues.forEachIndexed { index, queue ->
                        SegmentedListItem(
                            shapes = ListItemDefaults.segmentedShapes(index, queues.size),
                            colors =
                                ListItemDefaults.segmentedColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                ),
                            supportingContent = {
                                Text(
                                    if (queue.running) "Running" else "Stopped",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            },
                            trailingContent = {
                                Button(
                                    onClick = { if (queue.running) onStop(queue) else onStart(queue) },
                                    shapes = androidx.compose.material3.ButtonDefaults.shapesFor(
                                        androidx.compose.material3.ButtonDefaults.MinHeight
                                    ),
                                ) {
                                    Text(if (queue.running) "Stop" else "Start")
                                }
                            },
                        ) {
                            Text(
                                "${queue.name} · ${queue.count}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(88.dp))
        }
    }
}

@Composable
fun MdmPlaceholderScreen(
    tab: MdmTab,
    title: String,
    subtitle: String,
    message: String,
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
) {
    MdmShell(
        tab = tab,
        onTab = onTab,
        title = title,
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
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
            ) {
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            Spacer(Modifier.height(88.dp))
        }
    }
}
