package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.mdmTnum

@Immutable
data class MdmQueue(
    val name: String,
    val running: Boolean,
    val count: Int,
    val items: List<String> = emptyList(),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmQueuesScreen(
    queues: List<MdmQueue>,
    onTab: (MdmTab) -> Unit = {},
    onAddLink: () -> Unit = {},
    onAddClipboard: (() -> Unit)? = null,
    onImportFile: (() -> Unit)? = null,
    onStart: (MdmQueue) -> Unit = {},
    onStop: (MdmQueue) -> Unit = {},
) {
    MdmShell(
        tab = MdmTab.Queues,
        onTab = onTab,
        onAddLink = if (queues.isEmpty()) null else onAddLink,
        onAddClipboard = if (queues.isEmpty()) null else onAddClipboard,
        onImportFile = if (queues.isEmpty()) null else onImportFile,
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
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(Modifier.height(4.dp))
                if (queues.isEmpty()) {
                    EmptyQueues(onAddLink = onAddLink)
                } else {
                    MdmGroupedColumn(count = queues.size) { index, shape ->
                        val queue = queues[index]
                        QueueRow(
                            queue = queue,
                            shape = shape,
                            onStart = { onStart(queue) },
                            onStop = { onStop(queue) },
                        )
                    }
                }
                Spacer(Modifier.height(MdmFabClearance))
            }
        }
    }
}

@Composable
private fun EmptyQueues(onAddLink: () -> Unit) {
    MdmEmptyState(
        icon = R.drawable.glyph_queues,
        title = "No queues yet",
        subtitle = "Add a link to start a queue.",
        buttonLabel = "Add link",
        onButtonClick = onAddLink,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun QueueRow(
    queue: MdmQueue,
    shape: Shape,
    onStart: () -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(shape = shape) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape =
                if (queue.running) MaterialShapes.Cookie9Sided.toShape()
                else MaterialShapes.Cookie12Sided.toShape(),
            color = if (queue.running) colors.primaryContainer else colors.surfaceContainerHighest,
            contentColor =
                if (queue.running) colors.onPrimaryContainer else colors.onSurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painterResource(R.drawable.glyph_queues),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(queue.name, style = MaterialTheme.typography.titleMedium)
            Text(
                (("${queue.count} " + (if (queue.count == 1) "download" else "downloads")) +
                    if (queue.items.isNotEmpty()) " · " + queue.items.take(2).joinToString(", ") else "")
                    .ltrIsolated(),
                style = MaterialTheme.typography.bodySmall.mdmTnum(),
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
        }
        if (queue.running) {
            OutlinedButton(
                onClick = onStop,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
            ) {
                Text("Stop")
            }
        } else {
            Button(
                onClick = onStart,
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
            ) {
                Text("Start")
            }
        }
    }
}
