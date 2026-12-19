package com.misterdownloadmanager.android

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.ui.MdmDownload
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadStatus
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeState
import com.misterdownloadmanager.android.m3e.ui.MdmQueue
import com.misterdownloadmanager.android.m3e.ui.MdmQueuesScreen
import com.misterdownloadmanager.android.m3e.ui.MdmSettingsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmTab
import com.misterdownloadmanager.android.m3e.ui.mdmGroupedShape
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.Executors

/**
 * The M3E prototype on the real engine: the same list, settings and downloads as [MainActivity],
 * with the engine running without a window ([UiEngine]) and drawn in Jetpack Compose (:m3e).
 * Not the launcher yet; open it with `adb shell am start -n <package>/.M3eActivity`.
 */
class M3eActivity : ComponentActivity() {
    private val state = mutableStateOf(M3eUiState())
    private val main = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()

    @Volatile
    private var polling = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Platform.init(this)
        Browser.init(this)
        Notices.clearRunning(this)
        if (!UiEngine.start(this)) Log.e("mdm", "the Compose UI's engine didn't start")
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    moveTaskToBack(true)
                }
            },
        )
        startPolling()
        setContent {
            var amoled by rememberSaveable { mutableStateOf(false) }
            MdmTheme(dark = isSystemInDarkTheme(), amoled = amoled) {
                M3eContent(amoled = amoled, onAmoledChange = { amoled = it })
            }
        }
    }

    override fun onDestroy() {
        polling = false
        executor.shutdownNow()
        UiEngine.stop()
        super.onDestroy()
    }

    private fun startPolling() {
        executor.execute {
            while (polling) {
                val json = UiEngine.ask("""{"query":"list"}""")
                val next = parseSnapshot(json)
                if (next != null) main.post { state.value = next }
                try {
                    Thread.sleep(400)
                } catch (_: InterruptedException) {
                    return@execute
                }
            }
        }
    }

    private fun openBrowser() {
        try {
            startActivity(Intent(this, BrowserActivity::class.java))
        } catch (t: Throwable) {
            Log.w("mdm", "the browser didn't open", t)
        }
    }

    private fun command(json: String) {
        executor.execute { UiEngine.ask(json) }
    }

    private fun addLink(url: String): String? {
        val cmd = JSONObject().put("url", url).toString()
        val answer = UiEngine.ask(cmd)
        val root = runCatching { JSONObject(answer) }.getOrNull() ?: return "No answer from the engine"
        return if (root.has("error")) root.optString("error") else null
    }

    private fun refreshNow() {
        executor.execute {
            val json = UiEngine.ask("""{"query":"list"}""")
            val next = parseSnapshot(json)
            if (next != null) main.post { state.value = next }
        }
    }

    @Composable
    private fun M3eContent(amoled: Boolean, onAmoledChange: (Boolean) -> Unit) {
        var tab by rememberSaveable { mutableStateOf(MdmTab.Home) }
        var filter by rememberSaveable { mutableStateOf("All") }
        var showAdd by rememberSaveable { mutableStateOf(false) }
        val ui = state.value

        fun handleTab(next: MdmTab) {
            if (next == MdmTab.Browser) {
                openBrowser()
            } else {
                tab = next
            }
        }

        fun pauseOrResumeAll() {
            if (ui.home.running > 0) {
                val ids = ui.downloads.filter { it.status == MdmDownloadStatus.Active }.map { it.id }
                command(JSONObject().put("action", "pause").put("ids", ids).toString())
            } else {
                val ids = ui.downloads.filter { it.status == MdmDownloadStatus.Paused }.map { it.id }
                if (ids.isNotEmpty()) {
                    command(JSONObject().put("action", "start").put("ids", ids).toString())
                }
            }
            refreshNow()
        }

        fun onDownloadAction(item: MdmDownload) {
            val action =
                when (item.status) {
                    MdmDownloadStatus.Active -> "pause"
                    MdmDownloadStatus.Queued, MdmDownloadStatus.Paused, MdmDownloadStatus.Failed -> "start"
                    MdmDownloadStatus.Done -> "remove"
                }
            command(
                JSONObject()
                    .put("action", action)
                    .put("ids", listOf(item.id))
                    .toString()
            )
            refreshNow()
        }

        val visible =
            when (filter) {
                "Unfinished" -> ui.downloads.filter { it.status != MdmDownloadStatus.Done }
                "Finished" -> ui.downloads.filter { it.status == MdmDownloadStatus.Done }
                "Failed" -> ui.downloads.filter { it.status == MdmDownloadStatus.Failed }
                else -> ui.downloads
            }

        when (tab) {
            MdmTab.Home ->
                MdmHomeScreen(
                    state = ui.home,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { showAdd = true },
                    onPauseAll = { pauseOrResumeAll() },
                )
            MdmTab.Downloads ->
                MdmDownloadsScreen(
                    items = visible,
                    selectedFilter = filter,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { showAdd = true },
                    onFilterChange = { filter = it },
                    onItemAction = { item -> onDownloadAction(item) },
                )
            MdmTab.Queues ->
                MdmQueuesScreen(
                    queues = ui.queues,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { showAdd = true },
                    onStart = { command(JSONObject().put("action", "start_queue").put("queue", it.name).toString()); refreshNow() },
                    onStop = { command(JSONObject().put("action", "stop_queue").put("queue", it.name).toString()); refreshNow() },
                )
            MdmTab.Settings ->
                MdmSettingsScreen(
                    onTab = { next -> handleTab(next) },
                    amoled = amoled,
                    onAmoledChange = onAmoledChange,
                )
            MdmTab.Browser ->
                MdmHomeScreen(
                    state = ui.home,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { showAdd = true },
                    onPauseAll = { pauseOrResumeAll() },
                )
        }

        if (showAdd) {
            AddLinkDialog(
                onDismiss = { showAdd = false },
                onAdd = { url ->
                    val why = addLink(url)
                    if (why == null) {
                        refreshNow()
                        showAdd = false
                    }
                    why
                },
            )
        }
    }

    private data class M3eUiState(
        val home: MdmHomeState =
            MdmHomeState(
                allDone = true,
                rate = "0 B/s",
                running = 0,
                paused = 0,
                progress = 0f,
                unfinished = 0,
                finished = 0,
                failed = 0,
                waitingInQueue = 0,
                freeSpace = "…",
                connection = "…",
                nextRun = "None",
                upload = "None",
            ),
        val downloads: List<MdmDownload> = emptyList(),
        val queues: List<MdmQueue> = emptyList(),
    )

    private fun parseSnapshot(json: String): M3eUiState? {
        val root = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val array = root.optJSONArray("downloads") ?: return null
        val downloads = ArrayList<MdmDownload>(array.length())
        var active = 0
        var paused = 0
        var queued = 0
        var finished = 0
        var failed = 0
        var sumDownloaded = 0L
        var sumSize = 0L
        for (i in 0 until array.length()) {
            val o = array.optJSONObject(i) ?: continue
            val rawStatus = o.optString("status")
            val status =
                when (rawStatus) {
                    "Downloading" -> MdmDownloadStatus.Active
                    "Queued" -> MdmDownloadStatus.Queued
                    "Stopped" -> MdmDownloadStatus.Paused
                    "Complete" -> MdmDownloadStatus.Done
                    "Error" -> MdmDownloadStatus.Failed
                    else -> MdmDownloadStatus.Queued
                }
            when (status) {
                MdmDownloadStatus.Active -> active++
                MdmDownloadStatus.Queued -> queued++
                MdmDownloadStatus.Paused -> paused++
                MdmDownloadStatus.Done -> finished++
                MdmDownloadStatus.Failed -> failed++
            }
            val size = o.optLong("size")
            val downloaded = o.optLong("downloaded")
            if (status != MdmDownloadStatus.Done) {
                sumDownloaded += downloaded
                if (size > 0) sumSize += size
            }
            val progress =
                if (size > 0) (downloaded.toDouble() / size.toDouble()).toFloat().coerceIn(0f, 1f)
                else 0f
            val speed = o.optLong("speed")
            val error = o.optString("error").takeIf { it.isNotEmpty() }
            val kind = o.optString("kind").takeIf { it.isNotEmpty() }
            val left = if (o.has("left") && !o.isNull("left")) o.optLong("left") else null
            val detail =
                when (status) {
                    MdmDownloadStatus.Active ->
                        listOfNotNull(
                            formatRate(speed).takeIf { speed > 0 },
                            left?.let(::formatLeft),
                        ).joinToString(", ").ifEmpty { "Downloading" }
                    MdmDownloadStatus.Queued -> "Waiting in queue"
                    MdmDownloadStatus.Paused -> "Paused"
                    MdmDownloadStatus.Done -> if (size > 0) formatBytes(size) else "Finished"
                    MdmDownloadStatus.Failed -> error ?: "Failed"
                }
            downloads.add(
                MdmDownload(
                    id = o.optLong("id").toInt(),
                    name = o.optString("file").ifEmpty { o.optString("url") },
                    status = status,
                    detail = detail,
                    progress = progress,
                    kind = kind,
                )
            )
        }
        val queues = ArrayList<MdmQueue>()
        root.optJSONArray("queues")?.let { qa ->
            for (i in 0 until qa.length()) {
                val q = qa.optJSONObject(i) ?: continue
                queues.add(
                    MdmQueue(
                        name = q.optString("name"),
                        running = q.optBoolean("running"),
                        count = q.optJSONArray("ids")?.length() ?: 0,
                    )
                )
            }
        }
        val unfinished = active + queued + paused + failed
        val free =
            if (root.has("free") && !root.isNull("free")) formatBytes(root.optLong("free"))
            else "Unknown"
        val home =
            MdmHomeState(
                allDone = downloads.isEmpty() || downloads.all { it.status == MdmDownloadStatus.Done },
                rate = formatRate(root.optLong("speed")),
                running = active,
                paused = paused,
                progress = if (sumSize > 0) (sumDownloaded.toDouble() / sumSize).toFloat().coerceIn(0f, 1f) else 0f,
                summary = "",
                unfinished = unfinished,
                finished = finished,
                failed = failed,
                waitingInQueue = queued,
                freeSpace = free,
                connection = connectionLabel(),
                nextRun = "None",
                upload = "None",
            )
        return M3eUiState(home = home, downloads = downloads, queues = queues)
    }

    private fun connectionLabel(): String {
        if (!Notify.online(this)) return "Offline"
        val metered = Notify.metered(this)
        return when {
            metered.endsWith(",wifi") -> "Wi-Fi"
            metered.startsWith("1") -> "Mobile data"
            else -> "Connected"
        }
    }

    private fun formatRate(bytesPerSecond: Long): String =
        if (bytesPerSecond <= 0) "0 B/s" else "${formatBytes(bytesPerSecond)}/s"

    private fun formatBytes(bytes: Long): String {
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
        return String.format(Locale.US, "%.1f GB", mb / 1024.0)
    }

    private fun formatLeft(seconds: Long): String =
        when {
            seconds >= 3600 -> "${seconds / 3600} h left"
            seconds >= 60 -> "${seconds / 60} min left"
            else -> "$seconds s left"
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLinkDialog(onDismiss: () -> Unit, onAdd: (String) -> String?) {
    var url by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier =
                Modifier.fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "Add link",
                style = MaterialTheme.typography.titleLarge,
                color = colors.primary,
            )
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("Link") },
                singleLine = true,
                isError = error != null,
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Surface(
                    onClick = {
                        val link = url.trim()
                        if (link.isEmpty()) {
                            error = "Enter a link"
                        } else {
                            val why = onAdd(link)
                            if (why == null) onDismiss() else error = why
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = mdmGroupedShape(0, 2),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Text(
                        "Add",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = mdmGroupedShape(1, 2),
                    color = colors.surfaceContainer,
                    contentColor = colors.onSurface,
                ) {
                    Text(
                        "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    )
                }
            }
        }
    }
}
