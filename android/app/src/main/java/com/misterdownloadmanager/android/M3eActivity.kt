package com.misterdownloadmanager.android

import android.Manifest
import android.content.ClipboardManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.net.Uri
import android.util.Log
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.IntentCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.ui.MdmDownload
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadStatus
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeScreen
import com.misterdownloadmanager.android.m3e.ui.MdmHomeState
import com.misterdownloadmanager.android.m3e.ui.MdmQueue
import com.misterdownloadmanager.android.m3e.ui.MdmQueuesScreen
import com.misterdownloadmanager.android.m3e.ui.MdmSettingsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmTab
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors

/**
 * The app's Compose UI (M3E) on the real engine: the same list, settings and downloads as
 * [MainActivity], with the engine running without a window ([UiEngine]) and drawn in Jetpack
 * Compose (:m3e). It is the launcher (AndroidManifest).
 */
class M3eActivity : ComponentActivity() {
    companion object {
        /** Browser bottom bar: which M3E tab to show when returning to the app. */
        const val EXTRA_TAB = "com.misterdownloadmanager.android.M3E_TAB"

        /** Browser "Add to MDM": the page's address to prefill Add link with. */
        const val EXTRA_ADD_URL = "com.misterdownloadmanager.android.M3E_ADD_URL"

        /** Whether the Compose screen is in front (the Scheduler's alarm lets it start the queue). */
        @Volatile
        var inFront = false
    }

    private val state = mutableStateOf(M3eUiState())
    private val settings = mutableStateOf<JSONObject?>(null)
    private val selectedTab = mutableStateOf(MdmTab.Home)
    private val pendingLinks = mutableStateOf<List<String>>(emptyList())
    private val uiQueuesRaw = mutableStateOf<String?>(null)
    private val torrentId = mutableStateOf<Int?>(null)
    private val torrentJson = mutableStateOf<JSONObject?>(null)
    private val themeMode = mutableStateOf(MdmThemeMode.System)
    private val amoled = mutableStateOf(false)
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
        if (!UiEngine.start(this)) Log.e("mdm", "the Compose UI's engine didn't start") else UiEngine.attached()
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q &&
            checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
        }
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    moveTaskToBack(true)
                }
            },
        )
        val prefs = getSharedPreferences("m3e", MODE_PRIVATE)
        amoled.value = prefs.getBoolean("amoled", false)
        themeMode.value =
            when (prefs.getString("theme", "system")) {
                "light" -> MdmThemeMode.Light
                "dark" -> MdmThemeMode.Dark
                else -> MdmThemeMode.System
            }
        startPolling()
        setContent {
            val mode = themeMode.value
            val black = amoled.value
            val dark =
                when (mode) {
                    MdmThemeMode.System -> isSystemInDarkTheme()
                    MdmThemeMode.Light -> false
                    MdmThemeMode.Dark -> true
                }
            MdmTheme(dark = dark, amoled = black) {
                SideEffect { barsFor(dark) }
                M3eContent(
                    amoled = black,
                    onAmoledChange = { saveLook(mode, it) },
                    themeMode = mode,
                    onThemeModeChange = { saveLook(it, black) },
                )
            }
        }
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        inFront = true
    }

    override fun onStop() {
        inFront = false
        super.onStop()
    }

    /** Android's question about the downloads' notifications (Android 13 and later), asked once. */
    fun askNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        runOnUiThread {
            if (Notify.state(this) == "ask") {
                Notify.markAsked(this)
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 2)
            }
        }
    }

    /** The system bars' icons drawn for a dark page (light icons) or a light one (dark icons). */
    fun barsFor(dark: Boolean) {
        runOnUiThread {
            WindowInsetsControllerCompat(window, window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    /** A light tick, as the phone's touch feedback setting allows. */
    fun tick() {
        runOnUiThread { window.decorView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK) }
    }

    fun firstFrame() {}

    /**
     * A link shared or opened with MDM, a queue's due notice, or the browser asking for MDM's
     * screen: each goes where the egui activity sent it, in the Compose UI.
     */
    private fun handleIntent(intent: Intent?) {
        if (intent == null) return
        selectIntentTab(intent)
        var handled = false
        if (intent.action == Alarms.ACTION_START_QUEUE) {
            val queue = intent.getStringExtra(Alarms.EXTRA_QUEUE)
            if (queue != null && Alarms.dueQueue(this, queue)) {
                Alarms.clearNotice(this)
                UiEngine.startQueue(queue)
            } else {
                Log.w("mdm", "a request to start a queue that isn't due: ignored")
            }
            handled = true
        }
        if (intent.getBooleanExtra(Browser.EXTRA_OPEN, false)) {
            intent.removeExtra(Browser.EXTRA_OPEN)
            Browser.open(this, intent.getStringExtra(Browser.EXTRA_URL), Motion.SECTION)
            setIntent(Intent(Intent.ACTION_MAIN))
            return
        }
        val added = intent.getStringExtra(EXTRA_ADD_URL)
        if (!added.isNullOrBlank()) {
            pendingLinks.value = pendingLinks.value + added.trim()
            handled = true
        }
        if (intent.action == Intent.ACTION_VIEW && intent.type == null &&
            (intent.data?.scheme == "http" || intent.data?.scheme == "https")
        ) {
            Browser.open(this, intent.dataString, Motion.PUSH)
            setIntent(Intent(Intent.ACTION_MAIN))
            return
        }
        val file = when (intent.action) {
            Intent.ACTION_VIEW -> intent.data?.takeIf { it.scheme == "content" }
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            else -> null
        }
        if (file != null) {
            sharedTorrent(file)
            handled = true
        } else {
            val text = when (intent.action) {
                Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT)
                Intent.ACTION_VIEW -> intent.dataString
                else -> null
            }
            if (!text.isNullOrBlank()) {
                val links = linksInText(text)
                if (links.isNotEmpty()) {
                    pendingLinks.value = pendingLinks.value + links
                    handled = true
                }
            }
        }
        if (handled) setIntent(Intent(Intent.ACTION_MAIN))
    }

    private fun sharedTorrent(uri: Uri) {
        try {
            val dir = File(cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "shared-${System.currentTimeMillis()}.torrent")
            if (Picker.copyAtMost(this, uri, file, Picker.MAX_COPY)) {
                UiEngine.addTorrent(file.absolutePath)
            } else {
                Toast.makeText(this, "The torrent couldn't be read", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.w("mdm", "shared torrent", e)
        }
    }

    private fun linksInText(text: String): List<String> {
        val trimmed = text.trim()
        val schemes = listOf("http://", "https://", "ftp://", "magnet:?")
        if (!trimmed.contains(' ') && schemes.any { trimmed.startsWith(it) }) return listOf(trimmed)
        return Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""")
            .findAll(text)
            .map { it.value.trimEnd('.', ',', ';', ')', ']') }
            .filter { it.isNotBlank() }
            .distinct()
            .toList()
    }

    private fun selectIntentTab(intent: Intent?) {
        val tab =
            when (intent?.getStringExtra(EXTRA_TAB)?.lowercase()) {
                "home" -> MdmTab.Home
                "downloads" -> MdmTab.Downloads
                "queues" -> MdmTab.Queues
                "settings" -> MdmTab.Settings
                else -> null
            } ?: return
        selectedTab.value = tab
        intent?.removeExtra(EXTRA_TAB)
    }

    override fun onDestroy() {
        polling = false
        executor.shutdownNow()
        if (!isChangingConfigurations && Transfers.wanted) {
            // Downloads run: the screen goes, the engine keeps ticking without it (its ongoing
            // notification and transfer job or service keep the process alive) and ends once
            // nothing runs. Opened again before, it attaches to the same engine.
            Log.i("mdm", "the Compose screen is closed while downloads run: they go on")
            UiEngine.detached()
        } else {
            UiEngine.stop()
            Notices.clearRunning(this)
            Transfers.stop(this)
        }
        super.onDestroy()
    }

    private fun startPolling() {
        executor.execute {
            var ticks = 0
            while (polling) {
                val json = UiEngine.ask("""{"query":"list"}""")
                val next = parseSnapshot(json)
                if (next != null) main.post { state.value = next }
                if (ticks++ % 5 == 0) {
                    val sj = UiEngine.ask("""{"query":"settings"}""")
                    runCatching { JSONObject(sj) }.getOrNull()?.let { s -> main.post { settings.value = s } }
                    val qj = UiEngine.ask("""{"query":"ui_queues"}""")
                    main.post { uiQueuesRaw.value = qj }
                }
                torrentId.value?.let { id ->
                    val tj = UiEngine.ask(JSONObject().put("query", "ui_torrent").put("ids", listOf(id)).toString())
                    runCatching { JSONObject(tj) }.getOrNull()?.let { o -> main.post { torrentJson.value = o } }
                }
                try {
                    Thread.sleep(400)
                } catch (_: InterruptedException) {
                    return@execute
                }
            }
        }
    }

    private fun saveLook(mode: MdmThemeMode, black: Boolean) {
        themeMode.value = mode
        amoled.value = black
        getSharedPreferences("m3e", MODE_PRIVATE)
            .edit()
            .putString(
                "theme",
                when (mode) {
                    MdmThemeMode.System -> "system"
                    MdmThemeMode.Light -> "light"
                    MdmThemeMode.Dark -> "dark"
                },
            )
            .putBoolean("amoled", black)
            .apply()
        val (support, always) =
            when (mode) {
                MdmThemeMode.System -> true to false
                MdmThemeMode.Light -> false to false
                MdmThemeMode.Dark -> true to true
            }
        executor.execute {
            UiEngine.ask(JSONObject().put("action", "set_setting").put("name", "dark_mode_support").put("url", support.toString()).toString())
            UiEngine.ask(JSONObject().put("action", "set_setting").put("name", "always_dark").put("url", always.toString()).toString())
        }
    }

    private fun setSetting(key: String, value: String) {
        executor.execute {
            UiEngine.ask(JSONObject().put("action", "set_setting").put("name", key).put("url", value).toString())
            val sj = UiEngine.ask("""{"query":"settings"}""")
            runCatching { JSONObject(sj) }.getOrNull()?.let { s -> main.post { settings.value = s } }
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

    private fun pickFolder(start: String, onPicked: (String?) -> Unit) {
        Thread {
            val picked = runCatching { Picker.pick(this, "folder", start) }.getOrNull()
            main.post { onPicked(picked) }
        }.start()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (!Picker.result(requestCode, resultCode, data)) {
            @Suppress("DEPRECATION")
            super.onActivityResult(requestCode, resultCode, data)
        }
    }

    private fun openSystem(kind: String, path: String) {
        if (path.isBlank()) {
            Toast.makeText(this, "Nothing to open", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching { Opener.open(this, kind, path) }
            .onFailure { Toast.makeText(this, it.message ?: "Can't open", Toast.LENGTH_SHORT).show() }
    }

    private fun addLink(
        url: String,
        name: String = "",
        later: Boolean = false,
        queue: String? = null,
    ): String? {
        val obj = JSONObject().put("url", url).put("silent", !later)
        if (name.isNotBlank()) obj.put("name", name.trim())
        if (later) {
            obj.put("later", true)
            if (!queue.isNullOrBlank()) obj.put("queue", queue)
        }
        val answer = UiEngine.ask(obj.toString())
        val root = runCatching { JSONObject(answer) }.getOrNull() ?: return "No answer from the engine"
        return if (root.has("error")) root.optString("error") else null
    }

    private fun linkFromText(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("ftp://") || trimmed.startsWith("magnet:?")) return trimmed
        val m = Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""").find(text) ?: return null
        return m.value.trimEnd('.', ',', ';', ')', ']')
    }

    private fun pasteFromClipboard() {
        val cm = getSystemService(ClipboardManager::class.java)
        val text = cm?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()
        val link = linkFromText(text)
        if (link == null) {
            Toast.makeText(this, "No link in the clipboard", Toast.LENGTH_SHORT).show()
            return
        }
        val why = addLink(link)
        if (why != null) Toast.makeText(this, why, Toast.LENGTH_LONG).show() else refreshNow()
    }

    private fun importLinks(uri: Uri) {
        executor.execute {
            val text = runCatching { contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty() }.getOrDefault("")
            val links = Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""").findAll(text).map { it.value.trimEnd('.', ',', ';', ')', ']') }.toList()
            if (links.isEmpty()) {
                main.post { Toast.makeText(this, "No links found in the file", Toast.LENGTH_SHORT).show() }
                return@execute
            }
            var added = 0
            var error: String? = null
            for (link in links) {
                val why = addLink(link)
                if (why == null) added++ else error = why
            }
            main.post {
                val msg = if (added > 0) "Added $added link(s)" else error ?: "Nothing added"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                refreshNow()
            }
        }
    }

    private fun refreshNow() {
        executor.execute {
            val json = UiEngine.ask("""{"query":"list"}""")
            val next = parseSnapshot(json)
            if (next != null) main.post { state.value = next }
        }
    }

    @Composable
    private fun M3eContent(
        amoled: Boolean,
        onAmoledChange: (Boolean) -> Unit,
        themeMode: MdmThemeMode,
        onThemeModeChange: (MdmThemeMode) -> Unit,
    ) {
        val tab = selectedTab.value
        var filter by rememberSaveable { mutableStateOf("All") }
        var showAdd by rememberSaveable { mutableStateOf(false) }
        var addPrefill by rememberSaveable { mutableStateOf("") }
        var detailId by rememberSaveable { mutableStateOf<Int?>(null) }
        var moveIds by remember { mutableStateOf<List<Int>?>(null) }

        fun openAdd(url: String = "") {
            addPrefill = url
            showAdd = true
        }

        fun closeAdd() {
            showAdd = false
            addPrefill = ""
            val left = pendingLinks.value
            if (left.isNotEmpty()) pendingLinks.value = left.drop(1)
        }

        LaunchedEffect(pendingLinks.value) {
            val next = pendingLinks.value.firstOrNull()
            if (next != null && !showAdd) openAdd(next)
        }
        val filePicker =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) importLinks(uri)
            }
        val ui = state.value
        val queues = parseUiQueues(uiQueuesRaw.value, ui.downloads).ifEmpty { ui.queues }

        fun handleTab(next: MdmTab) {
            if (next == MdmTab.Browser) {
                openBrowser()
            } else {
                selectedTab.value = next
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

        fun batch(action: String, ids: List<Int>) {
            command(JSONObject().put("action", action).put("ids", ids).toString())
            refreshNow()
        }

        when (tab) {
            MdmTab.Home ->
                MdmHomeScreen(
                    state = ui.home,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { pasteFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("text/plain", "*/*")) },
                    onPauseAll = { pauseOrResumeAll() },
                )
            MdmTab.Downloads ->
                MdmDownloadsScreen(
                    items = ui.downloads,
                    categories = ui.categories,
                    queues = queues,
                    selectedFilter = filter,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { pasteFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("text/plain", "*/*")) },
                    onFilterChange = { filter = it },
                    onItemClick = { item ->
                        when {
                            item.kind == "torrent" -> {
                                torrentJson.value = null
                                torrentId.value = item.id
                            }
                            item.status == MdmDownloadStatus.Done -> openSystem("view", item.path)
                            else -> detailId = item.id
                        }
                    },
                    onItemAction = { item -> onDownloadAction(item) },
                    onOpen = { item -> openSystem("view", item.path) },
                    onShare = { item -> openSystem("share", item.path) },
                    onOpenFolder = { item -> openSystem("folder", item.path.substringBeforeLast('/', "")) },
                    onBatch = { action, ids -> batch(action, ids) },
                    onMoveRename = { ids -> moveIds = ids },
                    onAddToQueue = { ids, queue ->
                        command(JSONObject().put("action", "add_to_queue").put("ids", ids).put("queue", queue).toString())
                        refreshNow()
                    },
                    onRedownload = { ids ->
                        command(JSONObject().put("action", "redownload").put("ids", ids).toString())
                        refreshNow()
                    },
                )
            MdmTab.Queues ->
                MdmQueuesScreen(
                    queues = queues,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { pasteFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("text/plain", "*/*")) },
                    onStart = { command(JSONObject().put("action", "start_queue").put("queue", it.name).toString()); refreshNow() },
                    onStop = { command(JSONObject().put("action", "stop_queue").put("queue", it.name).toString()); refreshNow() },
                    onNewQueue = { name -> command(JSONObject().put("action", "new_queue").put("queue", name).toString()); refreshNow() },
                    onDeleteQueue = { queue -> command(JSONObject().put("action", "delete_queue").put("queue", queue.name).toString()); refreshNow() },
                    onUpdateQueue = { name, patch ->
                        command(JSONObject().put("action", "queue_update").put("queue", name).put("url", patch).toString())
                        refreshNow()
                    },
                    onRemoveMember = { name, id ->
                        command(JSONObject().put("action", "queue_remove_member").put("queue", name).put("ids", listOf(id)).toString())
                        refreshNow()
                    },
                )
            MdmTab.Settings ->
                MdmSettingsScreen(
                    onTab = { next -> handleTab(next) },
                    amoled = amoled,
                    onAmoledChange = onAmoledChange,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    settings = settings.value,
                    onSettingChange = { key, value -> setSetting(key, value) },
                    onImportSettings = { raw ->
                        executor.execute {
                            UiEngine.ask(JSONObject().put("action", "import_settings").put("url", raw).toString())
                            val sj = UiEngine.ask("""{"query":"settings"}""")
                            runCatching { JSONObject(sj) }.getOrNull()?.let { s -> main.post { settings.value = s } }
                        }
                    },
                    browserAdBlock = Browser.adBlock,
                    onBrowserAdBlockChange = {
                        Browser.set("adblock", if (it) "1" else "0")
                    },
                )
            MdmTab.Browser ->
                MdmHomeScreen(
                    state = ui.home,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { pasteFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("text/plain", "*/*")) },
                    onPauseAll = { pauseOrResumeAll() },
                )
        }

        if (detailId != null) {
            val item = ui.downloads.firstOrNull { it.id == detailId }
            if (item == null) {
                detailId = null
            } else {
                DownloadPropertiesSheet(item = item, onDismiss = { detailId = null })
            }
        }

        val tid = torrentId.value
        if (tid != null) {
            TorrentSheet(
                json = torrentJson.value,
                onDismiss = { torrentId.value = null; torrentJson.value = null },
                onAction = { action ->
                    command(JSONObject().put("action", action).put("ids", listOf(tid)).toString())
                    refreshNow()
                },
                onCopy = { text ->
                    getSystemService(ClipboardManager::class.java)?.setPrimaryClip(android.content.ClipData.newPlainText("magnet", text))
                    Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
                },
            )
        }

        val moving = moveIds?.let { ids -> ui.downloads.filter { it.id in ids } }
        if (moving != null && moving.isNotEmpty()) {
            MoveRenameDialog(
                items = moving,
                onPickFolder = { start, cb -> pickFolder(start, cb) },
                onDismiss = { moveIds = null },
                onConfirm = { name, dir ->
                    val cmd =
                        JSONObject()
                            .put("action", "move_rename")
                            .put("ids", moving.map { it.id })
                    if (name != null) cmd.put("name", name)
                    if (!dir.isNullOrBlank()) cmd.put("dir", dir)
                    command(cmd.toString())
                    moveIds = null
                    refreshNow()
                },
            )
        }

        if (showAdd) {
            AddLinkDialog(
                queues = ui.queues.map { it.name },
                initialUrl = addPrefill,
                onDismiss = { closeAdd() },
                onAdd = { url, name, later, queue ->
                    val why = addLink(url, name, later, queue)
                    if (why == null) refreshNow()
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
        val categories: List<Pair<String, String>> = emptyList(),
    )

    private fun parseUiQueues(json: String?, downloads: List<MdmDownload>): List<MdmQueue> {
        val arr = runCatching { JSONArray(json ?: return emptyList()) }.getOrNull() ?: return emptyList()
        val out = ArrayList<MdmQueue>(arr.length())
        for (i in 0 until arr.length()) {
            val q = arr.optJSONObject(i) ?: continue
            val idArray = q.optJSONArray("items")
            val ids = ArrayList<Int>()
            if (idArray != null) {
                for (j in 0 until idArray.length()) ids.add(idArray.optInt(j))
            }
            val names = ArrayList<String>()
            val states = ArrayList<String>()
            var downloading = 0
            var waiting = 0
            val running = q.optBoolean("running")
            for (id in ids) {
                val item = downloads.firstOrNull { it.id == id }
                if (item == null) {
                    names.add("#$id")
                    states.add("")
                    continue
                }
                names.add(item.name)
                states.add(
                    when (item.status) {
                        MdmDownloadStatus.Active -> {
                            downloading++
                            "Downloading ${(item.progress * 100).toInt()}%"
                        }
                        MdmDownloadStatus.Done -> "Done"
                        MdmDownloadStatus.Failed -> item.detail
                        else -> {
                            waiting++
                            if (running) "Waiting for its turn" else "Waiting for the queue to start"
                        }
                    },
                )
            }
            val sched = q.optJSONObject("schedule")
            fun timeOf(key: String): String? {
                val a = sched?.optJSONArray(key) ?: return null
                if (a.length() < 2) return null
                return String.format(Locale.US, "%02d:%02d", a.optInt(0), a.optInt(1))
            }
            val days = ArrayList<Boolean>(7)
            val d = sched?.optJSONArray("days")
            for (k in 0 until 7) days.add(d?.optBoolean(k, true) ?: true)
            val retries = if (sched != null && sched.has("retries") && !sched.isNull("retries")) sched.optInt("retries") else null
            val stateLine =
                buildString {
                    append("${ids.size} " + if (ids.size == 1) "download" else "downloads")
                    if (downloading > 0) append(" · $downloading downloading")
                    else if (waiting > 0) append(" · $waiting waiting")
                }
            out.add(
                MdmQueue(
                    name = q.optString("name"),
                    running = running,
                    count = ids.size,
                    items = names,
                    filesAtOnce = q.optInt("files_at_once", 4),
                    sync = q.optBoolean("sync"),
                    startAt = timeOf("start_at"),
                    stopAt = timeOf("stop_at"),
                    days = days,
                    startOnStartup = sched?.optBoolean("start_on_startup", false) ?: false,
                    retries = retries,
                    exitWhenDone = sched?.optBoolean("exit_when_done", false) ?: false,
                    builtin = i < 2,
                    stateLine = stateLine,
                    itemIds = ids,
                    itemStates = states,
                )
            )
        }
        return out
    }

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
            val exists = if (o.has("exists") && !o.isNull("exists")) o.optBoolean("exists") else null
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
                    url = o.optString("url"),
                    path = o.optString("path"),
                    size = o.optLong("size"),
                    downloaded = o.optLong("downloaded"),
                    speed = o.optLong("speed"),
                    added = o.optString("added"),
                    category = o.optString("category"),
                    exists = exists,
                    redownload = o.optBoolean("redownload"),
                )
            )
        }
        val queues = ArrayList<MdmQueue>()
        root.optJSONArray("queues")?.let { qa ->
            for (i in 0 until qa.length()) {
                val q = qa.optJSONObject(i) ?: continue
                val ids = q.optJSONArray("ids")
                val names = ArrayList<String>()
                if (ids != null) {
                    for (j in 0 until ids.length()) {
                        val id = ids.optLong(j).toInt()
                        downloads.firstOrNull { it.id == id }?.let { names.add(it.name) }
                    }
                }
                queues.add(
                    MdmQueue(
                        name = q.optString("name"),
                        running = q.optBoolean("running"),
                        count = ids?.length() ?: 0,
                        items = names,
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
        val categories = ArrayList<Pair<String, String>>()
        root.optJSONArray("categories")?.let { ca ->
            for (i in 0 until ca.length()) {
                val c = ca.optJSONObject(i) ?: continue
                val key = c.optString("key")
                if (key.isNotEmpty()) categories.add(key to c.optString("name").ifEmpty { key })
            }
        }
        return M3eUiState(home = home, downloads = downloads, queues = queues, categories = categories)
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
private fun DownloadPropertiesSheet(item: MdmDownload, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val rows =
        listOf(
            "Name" to item.name,
            "Status" to item.status.name,
            "Details" to item.detail,
            "Size" to if (item.size > 0) "${item.size / 1024 / 1024} MB" else "Unknown",
            "Downloaded" to if (item.size > 0) "${(item.progress * 100).toInt()}%" else "",
            "Saved to" to item.path,
            "Address" to item.url,
            "Added" to item.added,
        ).filter { it.second.isNotBlank() }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Properties",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(painterResource(R.drawable.glyph_close), contentDescription = "Close", tint = colors.onSurfaceVariant)
                }
            }
            rows.forEach { (label, value) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                    Text(value, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLinkDialog(
    queues: List<String>,
    initialUrl: String = "",
    onDismiss: () -> Unit,
    onAdd: (String, String, Boolean, String?) -> String?,
) {
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }
    var name by remember { mutableStateOf("") }
    var later by remember { mutableStateOf(false) }
    var queue by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    fun submit() {
        val link = url.trim()
        if (link.isEmpty()) {
            error = "Enter a link"
        } else {
            val why = onAdd(link, name, later, queue)
            if (why == null) onDismiss() else error = why
        }
    }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Add link",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(
                        painterResource(R.drawable.glyph_close),
                        contentDescription = "Close",
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
            TextField(
                value = url,
                onValueChange = {
                    url = it
                    if (error != null) error = null
                },
                placeholder = { Text("Link") },
                leadingIcon = {
                    Icon(
                        painterResource(R.drawable.glyph_link),
                        contentDescription = null,
                    )
                },
                singleLine = true,
                isError = error != null,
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
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("File name (optional)") },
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
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf(false to "Start now", true to "Download later").forEach { (value, label) ->
                    val selected = later == value
                    Surface(
                        onClick = { later = value },
                        shape = RoundedCornerShape(percent = 50),
                        color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
            }
            if (later && queues.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    queues.forEach { q ->
                        val selected = (queue ?: queues.first()) == q
                        Surface(
                            onClick = { queue = q },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
                            contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        ) {
                            Text(
                                q,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }
            error?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = onDismiss,
                    colors =
                        ButtonDefaults.textButtonColors(
                            contentColor = colors.onSurfaceVariant,
                        ),
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = { submit() },
                    shape = RoundedCornerShape(percent = 50),
                ) {
                    Text("Add")
                }
            }
        }
    }
}

@Composable
private fun MoveRenameDialog(
    items: List<MdmDownload>,
    onPickFolder: (String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (String?, String?) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val single = items.size == 1
    val firstDir = items.firstOrNull()?.path?.substringBeforeLast('/', "") ?: ""
    var name by remember { mutableStateOf(if (single) items[0].name else "") }
    var dir by remember { mutableStateOf(firstDir) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (single) "Move/Rename" else "Move ${items.size} downloads") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (single) {
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("File name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                    )
                }
                Surface(
                    onClick = { onPickFolder(dir) { picked -> if (picked != null) dir = picked } },
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text("Folder", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                        Text(dir.ifBlank { "Choose a folder" }, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = if (single) name.isNotBlank() else dir.isNotBlank(),
                onClick = {
                    onConfirm(
                        if (single) name.trim().takeIf { it != items[0].name } else null,
                        dir.trim().takeIf { it.isNotBlank() && it != firstDir },
                    )
                    if (single && name.trim() == items[0].name && dir == firstDir) onDismiss()
                },
            ) { Text("Move") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}


private fun fmtBytes(b: Long): String {
    if (b < 1024) return "$b B"
    val kb = b / 1024.0
    if (kb < 1024) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.1f GB", mb / 1024.0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TorrentSheet(
    json: JSONObject?,
    onDismiss: () -> Unit,
    onAction: (String) -> Unit,
    onCopy: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableStateOf(0) }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Torrent",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(painterResource(R.drawable.glyph_close), contentDescription = "Close", tint = colors.onSurfaceVariant)
                }
            }
            if (json == null) {
                Text("Loading…", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                return@Column
            }
            val name = json.optString("name")
            Text(name, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                listOf("General", "Files", "Peers", "Trackers").forEachIndexed { i, label ->
                    Surface(
                        onClick = { tab = i },
                        shape = RoundedCornerShape(percent = 50),
                        color = if (tab == i) colors.secondaryContainer else colors.surfaceContainerHigh,
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val stats = json.optJSONObject("stats")
                when (tab) {
                    0 -> {
                        val done = stats?.optLong("done") ?: json.optLong("downloaded")
                        val total = stats?.optLong("total") ?: json.optLong("size")
                        Text("Downloaded: ${fmtBytes(done)} of ${fmtBytes(total)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Status: ${json.optString("status")}", style = MaterialTheme.typography.bodyMedium)
                        stats?.let {
                            Text("Down: ${fmtBytes(it.optLong("down_speed").toLong())}/s · Up: ${fmtBytes(it.optLong("up_speed").toLong())}/s", style = MaterialTheme.typography.bodySmall)
                            Text("Peers: ${it.optInt("peers_live")} connected, ${it.optInt("peers_seen")} known", style = MaterialTheme.typography.bodySmall)
                            if (!it.isNull("error") && it.optString("error").isNotBlank()) {
                                Text("Error: ${it.optString("error")}", style = MaterialTheme.typography.bodySmall, color = colors.error)
                            }
                        }
                        Text("Uploaded: ${fmtBytes(json.optLong("uploaded"))}", style = MaterialTheme.typography.bodySmall)
                        Text("Path: ${json.optString("path")}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        Text("Info hash: ${json.optString("hash")}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    1 -> {
                        val files = json.optJSONArray("files") ?: JSONArray()
                        if (files.length() == 0) Text("Shown while the torrent is downloading.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        for (i in 0 until files.length()) {
                            val f = files.optJSONObject(i) ?: continue
                            Text(
                                "${f.optString("path")} · ${fmtBytes(f.optLong("size"))} · ${(f.optLong("done") * 100 / f.optLong("size").coerceAtLeast(1))}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (f.optBoolean("wanted")) colors.onSurface else colors.onSurfaceVariant,
                            )
                        }
                    }
                    2 -> {
                        val peers = json.optJSONArray("peers") ?: JSONArray()
                        if (peers.length() == 0) Text("No peers yet", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        for (i in 0 until peers.length()) {
                            val p = peers.optJSONObject(i) ?: continue
                            Text(
                                "${p.optString("addr")} · ${p.optString("client")} · ↓ ${fmtBytes(p.optLong("fetched"))} · ↑ ${fmtBytes(p.optLong("uploaded"))}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    else -> {
                        val trackers = json.optJSONArray("trackers") ?: JSONArray()
                        if (trackers.length() == 0) Text("None: peers come from the DHT and other peers", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        for (i in 0 until trackers.length()) {
                            Text(trackers.optString(i), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TextButton(onClick = { onAction("torrent_recheck") }) { Text("Recheck") }
                TextButton(onClick = { onAction("torrent_reannounce") }) { Text("Reannounce") }
                if (json.optBoolean("finished")) {
                    if (json.optBoolean("sharing")) {
                        TextButton(onClick = { onAction("torrent_share_stop") }) { Text("Stop sharing") }
                    } else {
                        TextButton(onClick = { onAction("torrent_share_start") }) { Text("Start sharing") }
                    }
                }
                TextButton(onClick = { onCopy(json.optString("magnet")) }) { Text("Copy magnet") }
            }
        }
    }
}
