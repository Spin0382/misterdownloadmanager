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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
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
    onNewQueue: (String) -> Unit = {},
    onDeleteQueue: (MdmQueue) -> Unit = {},
) {
    var showNewQueue by remember { mutableStateOf(false) }
    var newQueueName by remember { mutableStateOf("") }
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
                            canDelete = index >= 2,
                            onStart = { onStart(queue) },
                            onStop = { onStop(queue) },
                            onDelete = { onDeleteQueue(queue) },
                        )
                    }
                }
                OutlinedButton(
                    onClick = { newQueueName = ""; showNewQueue = true },
                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                    contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                ) {
                    Icon(painterResource(R.drawable.glyph_add), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("New queue")
                }
                Spacer(Modifier.height(MdmFabClearance))
            }
        }
    }
    if (showNewQueue) {
        val colors = MaterialTheme.colorScheme
        AlertDialog(
            onDismissRequest = { showNewQueue = false },
            title = { Text("New queue") },
            text = {
                TextField(
                    value = newQueueName,
                    onValueChange = { newQueueName = it },
                    placeholder = { Text("Queue name") },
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
                        onNewQueue(newQueueName.trim())
                        showNewQueue = false
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewQueue = false }) { Text("Cancel") }
            },
        )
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
    canDelete: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onDelete: () -> Unit,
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
        if (canDelete) {
            IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                Icon(
                    painterResource(R.drawable.glyph_trash),
                    contentDescription = "Delete queue",
                    tint = colors.error,
                    modifier = Modifier.size(18.dp),
                )
            }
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
