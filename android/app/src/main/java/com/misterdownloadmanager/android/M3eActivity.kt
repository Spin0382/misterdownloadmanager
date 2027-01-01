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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.toShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.misterdownloadmanager.android.m3e.ui.MdmMorphShape
import androidx.graphics.shapes.Morph
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.animateColorAsState
import com.misterdownloadmanager.android.m3e.R as M3eR
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.theme.mdmTnum
import com.misterdownloadmanager.android.m3e.ui.LocalMdmPersistentNav
import com.misterdownloadmanager.android.m3e.ui.MdmBackGuard
import com.misterdownloadmanager.android.m3e.ui.MdmBackdropVariant
import com.misterdownloadmanager.android.m3e.ui.MdmDialog
import com.misterdownloadmanager.android.m3e.ui.MdmEaseIn
import com.misterdownloadmanager.android.m3e.ui.MdmEaseOut
import com.misterdownloadmanager.android.m3e.ui.MdmDownload
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadStatus
import com.misterdownloadmanager.android.m3e.ui.MdmDownloadsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmFloatingNavBar
import com.misterdownloadmanager.android.m3e.ui.MdmGroupedColumn
import com.misterdownloadmanager.android.m3e.ui.MdmHomeScreen
import com.misterdownloadmanager.android.m3e.ui.MdmNoticeBar
import com.misterdownloadmanager.android.m3e.ui.MdmHomeState
import com.misterdownloadmanager.android.m3e.ui.MdmMorphBox
import com.misterdownloadmanager.android.m3e.ui.MdmQueue
import com.misterdownloadmanager.android.m3e.ui.MdmQueuesScreen
import com.misterdownloadmanager.android.m3e.ui.MdmSettingsScreen
import com.misterdownloadmanager.android.m3e.ui.MdmStrings
import com.misterdownloadmanager.android.m3e.ui.MdmSwitch
import com.misterdownloadmanager.android.m3e.ui.MdmTextField
import com.misterdownloadmanager.android.m3e.ui.tr
import com.misterdownloadmanager.android.m3e.ui.MdmTab
import com.misterdownloadmanager.android.m3e.ui.MdmTextButton
import com.misterdownloadmanager.android.m3e.ui.mdmPressBounce
import com.misterdownloadmanager.android.m3e.ui.mdmShapeBackdrop
import com.misterdownloadmanager.android.m3e.ui.rememberCyclingMorphShape
import com.misterdownloadmanager.android.m3e.ui.mdmFileTypeIcon
import com.misterdownloadmanager.android.m3e.ui.mdmGroupedShape
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

/** One place for the user-visible sizes, speeds, percentages and decimals of the app. */
private object MdmFormats {
    @Volatile
    private var locale: Locale = Locale.getDefault()

    /** Follows the engine's language (so Spanish has comma decimals on any phone locale). */
    fun useLanguage(code: String?) {
        val raw = code?.trim().orEmpty()
        if (raw.isEmpty()) {
            locale = Locale.getDefault()
            return
        }
        val parsed = runCatching { Locale.forLanguageTag(raw.replace('_', '-')) }.getOrNull()
        locale = if (parsed != null && parsed.language.isNotBlank()) parsed else Locale.getDefault()
    }

    fun bytes(bytes: Long): String {
        val l = locale
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(l, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(l, "%.1f MB", mb)
        return String.format(l, "%.1f GB", mb / 1024.0)
    }

    fun rate(bytesPerSecond: Long): String =
        if (bytesPerSecond <= 0) "0 B/s" else "${bytes(bytesPerSecond)}/s"

    fun percent(fraction: Float): String =
        "${(fraction.coerceIn(0f, 1f) * 100f).toInt()}%"

    fun percentNumber(fraction: Float): String =
        (fraction.coerceIn(0f, 1f) * 100f).toInt().toString()

    fun percent(part: Long, whole: Long): String =
        if (whole <= 0L) "0%"
        else "${(part.toDouble() / whole.toDouble() * 100.0).toInt().coerceIn(0, 100)}%"

    fun decimal(value: Double, digits: Int = 2): String =
        String.format(locale, "%.${digits}f", value)
}

/** Strong ease-out shared by the shell's tab transition and the browser-opening motion. */
private val MdmRevealEnter =
    expandVertically(tween(180, easing = MdmEaseOut)) + fadeIn(tween(140, easing = MdmEaseOut))

private val MdmRevealExit =
    shrinkVertically(tween(140, easing = MdmEaseOut)) + fadeOut(tween(90, easing = MdmEaseIn))

/** Only the engine's two default queues are built-ins; user queues may share any other name. */
private fun isBuiltinQueueName(name: String): Boolean =
    name == "Main download queue" || name == "Synchronization queue"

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

        /** Browser "Video found → More qualities": the page JSON for Download video. */
        const val EXTRA_VIDEO_PAGE = "com.misterdownloadmanager.android.M3E_VIDEO_PAGE"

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
    private val videoRequest = mutableStateOf<JSONObject?>(null)
    private val checksumItem = mutableStateOf<MdmDownload?>(null)
    private val categoriesRaw = mutableStateOf<String?>(null)
    private val languagesRaw = mutableStateOf<String?>(null)
    private val accountStatus = mutableStateOf<JSONObject?>(null)
    private val crashReport = mutableStateOf<String?>(null)
    private val signInItem = mutableStateOf<MdmDownload?>(null)
    private val signInUser = mutableStateOf("")
    private val showWelcome = mutableStateOf(false)
    private val trashIds = mutableStateOf<List<Int>?>(null)
    private val trashFiles = mutableStateOf(false)
    private val trashName = mutableStateOf<String?>(null)
    private val offline = mutableStateOf(false)
    private val notifOff = mutableStateOf(false)
    private val noticeDismissed = mutableStateOf(false)
    private val exactAlarms = mutableStateOf(true)
    private val main = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val commands = Executors.newSingleThreadExecutor()

    @Volatile
    private var polling = true

    /** Sends the app to the background only when Compose has nothing open to close first. */
    private val exitBack =
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                moveTaskToBack(true)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Platform.init(this)
        Browser.init(this)
        Notices.clearRunning(this)
        Transfers.showPersistent(this)
        if (!UiEngine.start(this)) Log.e("mdm", "the Compose UI's engine didn't start") else UiEngine.attached()
        command(JSONObject().put("action", "set_commit").put("url", BuildConfig.MDM_COMMIT).toString())
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q &&
            checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1)
        }
        onBackPressedDispatcher.addCallback(exitBack)
        val prefs = getSharedPreferences("m3e", MODE_PRIVATE)
        showWelcome.value = !prefs.getBoolean("welcome_seen", false)
        amoled.value = prefs.getBoolean("amoled", false)
        themeMode.value =
            when (prefs.getString("theme", "system")) {
                "light" -> MdmThemeMode.Light
                "dark" -> MdmThemeMode.Dark
                else -> MdmThemeMode.System
            }
        startPolling()
        runCatching {
            val f = File(File(filesDir, "mdm"), "crash.log")
            if (f.isFile) {
                val report = f.readText()
                if (report.isNotBlank()) crashReport.value = report
            }
        }
        setContent {
            val mode = themeMode.value
            val black = amoled.value
            val dark =
                when (mode) {
                    MdmThemeMode.System -> isSystemInDarkTheme()
                    MdmThemeMode.Light -> false
                    MdmThemeMode.Dark -> true
                }
            CompositionLocalProvider(
                LocalLayoutDirection provides if (MdmStrings.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
            ) {
            MdmTheme(dark = dark, amoled = black) {
                SideEffect { barsFor(dark) }
                if (showWelcome.value) {
                    WelcomeScreen(
                        onDone = {
                            getSharedPreferences("m3e", MODE_PRIVATE).edit().putBoolean("welcome_seen", true).apply()
                            showWelcome.value = false
                        },
                        onLanguage = {
                            getSharedPreferences("m3e", MODE_PRIVATE).edit().putBoolean("welcome_seen", true).apply()
                            showWelcome.value = false
                            selectedTab.value = MdmTab.Settings
                        },
                    )
                    return@MdmTheme
                }
                M3eContent(
                    amoled = black,
                    onAmoledChange = { saveLook(mode, it) },
                    themeMode = mode,
                    onThemeModeChange = { saveLook(it, black) },
                )
            }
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
        UiEngine.leaving()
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
        val videoJson = intent.getStringExtra(EXTRA_VIDEO_PAGE)
        if (!videoJson.isNullOrBlank()) {
            runCatching { JSONObject(videoJson) }.getOrNull()?.let { videoRequest.value = it }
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
                Toast.makeText(this, uiText("The torrent couldn't be read"), Toast.LENGTH_SHORT).show()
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
        commands.shutdownNow()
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
            var lastLang: String? = null
            while (polling) {
                val json = UiEngine.ask("""{"query":"list"}""")
                val next = parseSnapshot(json)
                if (next != null) main.post { state.value = next }
                val notice = UiEngine.ask("""{"query":"ui_notice"}""")
                if (notice.isNotBlank() && notice != "null") {
                    runCatching { JSONObject(notice) }.getOrNull()?.let { n ->
                        val text = n.optString("text").ifBlank { n.optString("title") }
                        if (text.isNotBlank()) main.post { Toast.makeText(this, text, Toast.LENGTH_LONG).show() }
                    }
                }
                if (ticks++ % 5 == 0) {
                    val sj = UiEngine.ask("""{"query":"settings"}""")
                    runCatching { JSONObject(sj) }.getOrNull()?.let { s ->
                        main.post { settings.value = s }
                        val lang = s.optString("language")
                        if (lang != lastLang) {
                            lastLang = lang
                            MdmFormats.useLanguage(lang)
                            val trj = UiEngine.ask("""{"query":"ui_translations"}""")
                            runCatching { JSONObject(trj) }.getOrNull()?.let { t ->
                                main.post { MdmStrings.load(t.optString("tsv"), t.optBoolean("rtl"), lang) }
                            }
                        }
                    }
                    val qj = UiEngine.ask("""{"query":"ui_queues"}""")
                    main.post { uiQueuesRaw.value = qj }
                    val cj = UiEngine.ask("""{"query":"ui_categories"}""")
                    main.post { categoriesRaw.value = cj }
                    val lj = UiEngine.ask("""{"query":"ui_languages"}""")
                    main.post { languagesRaw.value = lj }
                    val ac = UiEngine.ask("""{"query":"ui_account_signin"}""")
                    val ao = runCatching { JSONObject(ac) }.getOrNull()
                    main.post { accountStatus.value = ao }
                    if (ao?.optString("state") == "done") {
                        val sj2 = UiEngine.ask("""{"query":"settings"}""")
                        runCatching { JSONObject(sj2) }.getOrNull()?.let { s2 -> main.post { settings.value = s2 } }
                    }
                    val on = Notify.online(this)
                    val ns = Notify.state(this)
                    val exact = Alarms.exactAllowed(this)
                    main.post {
                        offline.value = !on
                        notifOff.value = ns == "off"
                        exactAlarms.value = exact
                    }
                }
                torrentId.value?.let { id ->
                    val tj = UiEngine.ask(JSONObject().put("query", "ui_torrent").put("ids", JSONArray().put(id)).toString())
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
        commands.execute {
            UiEngine.ask(JSONObject().put("action", "set_setting").put("name", "dark_mode_support").put("url", support.toString()).toString())
            UiEngine.ask(JSONObject().put("action", "set_setting").put("name", "always_dark").put("url", always.toString()).toString())
        }
    }

    private fun setSetting(key: String, value: String) {
        commands.execute {
            UiEngine.ask(JSONObject().put("action", "set_setting").put("name", key).put("url", value).toString())
            val sj = UiEngine.ask("""{"query":"settings"}""")
            runCatching { JSONObject(sj) }.getOrNull()?.let { s -> main.post { settings.value = s } }
        }
    }

    private fun openBrowser(show: String? = null): Boolean =
        try {
            val intent = Intent(this, BrowserActivity::class.java)
            if (show != null) intent.putExtra(Browser.EXTRA_SHOW, show)
            startActivity(intent)
            true
        } catch (t: Throwable) {
            Log.w("mdm", "the browser didn't open", t)
            false
        }

    private fun idsJson(ids: List<Int>): JSONArray {
        val a = JSONArray()
        for (id in ids) a.put(id)
        return a
    }

    private fun command(json: String) {
        commands.execute { UiEngine.ask(json) }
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
            Toast.makeText(this, uiText("Nothing to open"), Toast.LENGTH_SHORT).show()
            return
        }
        runCatching { Opener.open(this, kind, path) }
            .onFailure { Toast.makeText(this, it.message ?: uiText("Can't open"), Toast.LENGTH_SHORT).show() }
    }

    /** Opens Android's real storage settings (or Files/Downloads as a fallback) so space can be freed. */
    private fun openFreeUpSpace() {
        val attempts = ArrayList<Intent>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            attempts.add(Intent(android.provider.Settings.ACTION_INTERNAL_STORAGE_SETTINGS))
        }
        val root =
            android.provider.DocumentsContract.buildDocumentUri(
                "com.android.externalstorage.documents",
                "primary:",
            )
        attempts.add(
            Intent(Intent.ACTION_VIEW)
                .setDataAndType(root, android.provider.DocumentsContract.Document.MIME_TYPE_DIR)
                .addCategory(Intent.CATEGORY_DEFAULT),
        )
        attempts.add(Intent(android.app.DownloadManager.ACTION_VIEW_DOWNLOADS))
        for (intent in attempts) {
            try {
                startActivity(intent)
                return
            } catch (_: Exception) {
                // Try the next real system action.
            }
        }
        Toast.makeText(this, uiText("No storage app found"), Toast.LENGTH_SHORT).show()
    }

    /** Saves [folder] on the category that owns the failed download, falling back to General. */
    private fun saveCategoryFolder(categoryKey: String, folder: String) {
        val arr = runCatching { JSONArray(categoriesRaw.value ?: "[]") }.getOrNull() ?: return
        var target: JSONObject? = null
        var general: JSONObject? = null
        for (i in 0 until arr.length()) {
            val c = arr.optJSONObject(i) ?: continue
            val key = c.optString("key")
            if (key == "General") general = c
            if (categoryKey.isNotBlank() && key == categoryKey) target = c
        }
        val picked = target ?: general ?: arr.optJSONObject(0) ?: return
        val patch = JSONObject(picked.toString())
        patch.put("folder", folder)
        patch.put("key", picked.optString("key"))
        patch.put("name", picked.optString("name"))
        patch.put("types", picked.optString("types"))
        patch.put("sites", picked.optString("sites"))
        commands.execute {
            UiEngine.ask(JSONObject().put("action", "category_save").put("url", patch.toString()).toString())
            val cj = UiEngine.ask("""{"query":"ui_categories"}""")
            main.post { categoriesRaw.value = cj }
            val json = UiEngine.ask("""{"query":"list"}""")
            val next = parseSnapshot(json)
            if (next != null) main.post { state.value = next }
        }
    }

    private fun isVideoPage(url: String): Boolean {
        val answer = UiEngine.ask(JSONObject().put("query", "ui_video_page").put("url", url).toString())
        return runCatching { JSONObject(answer).optBoolean("video") }.getOrDefault(false)
    }

    private fun runAddLink(patch: JSONObject): JSONObject {
        val answer = UiEngine.ask(JSONObject().put("action", "add_link").put("url", patch.toString()).toString())
        return runCatching { JSONObject(answer) }.getOrNull() ?: JSONObject().put("error", "No answer from the engine")
    }

    private fun addLink(
        url: String,
        name: String = "",
        later: Boolean = false,
        queue: String? = null,
    ): String? {
        val patch = JSONObject().put("url", url).put("later", later).put("duplicate", "add")
        if (name.isNotBlank()) patch.put("name", name.trim())
        if (later && !queue.isNullOrBlank()) patch.put("queue", queue)
        val root = runAddLink(patch)
        val err = root.optString("error")
        return if (err.isNotEmpty()) err else null
    }

    private fun addPageFiles(patch: JSONObject) {
        val page = patch.optString("url")
        commands.execute {
            val links = readPageLinks(page)
            if (links.isEmpty()) {
                main.post { Toast.makeText(this, uiText("No files found on the page(s)"), Toast.LENGTH_SHORT).show() }
                return@execute
            }
            var added = 0
            var error: String? = null
            for (u in links) {
                val p = JSONObject(patch.toString())
                p.put("url", u)
                p.put("page_files", false)
                p.put("duplicate", "add")
                val r = runAddLink(p)
                val err = r.optString("error")
                if (err.isEmpty()) added++ else error = err
            }
            main.post {
                val msg =
                    if (added > 0) uiText("Added {n} link(s)").replace("{n}", added.toString())
                    else error ?: uiText("Nothing added")
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                refreshNow()
            }
        }
    }

    private fun linkFromText(text: String): String? {
        val trimmed = text.trim()
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("ftp://") || trimmed.startsWith("magnet:?")) return trimmed
        val m = Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""").find(text) ?: return null
        return m.value.trimEnd('.', ',', ';', ')', ']')
    }

    private fun importLinks(uri: Uri) {
        commands.execute {
            val text = runCatching { contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty() }.getOrDefault("")
            val links = Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""").findAll(text).map { it.value.trimEnd('.', ',', ';', ')', ']') }.toList()
            if (links.isEmpty()) {
                main.post { Toast.makeText(this, uiText("No links found in the file"), Toast.LENGTH_SHORT).show() }
                return@execute
            }
            var added = 0
            var error: String? = null
            for (link in links) {
                val why = addLink(link)
                if (why == null) added++ else error = why
            }
            main.post {
                val msg =
                    if (added > 0) uiText("Added {n} link(s)").replace("{n}", added.toString())
                    else error ?: uiText("Nothing added")
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                refreshNow()
            }
        }
    }

    private fun refreshNow() {
        commands.execute {
            val json = UiEngine.ask("""{"query":"list"}""")
            val next = parseSnapshot(json)
            if (next != null) main.post { state.value = next }
        }
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
        var showBatch by rememberSaveable { mutableStateOf(false) }
        var showGrabber by rememberSaveable { mutableStateOf(false) }
        var browserOpening by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        DisposableEffect(Unit) {
            val observer =
                LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_START) browserOpening = false
                }
            lifecycle.addObserver(observer)
            onDispose { lifecycle.removeObserver(observer) }
        }
        fun openBrowserWithMotion(show: String? = null) {
            if (browserOpening) return
            browserOpening = true
            scope.launch {
                delay(210)
                if (!lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                    browserOpening = false
                    return@launch
                }
                if (!openBrowser(show)) browserOpening = false
            }
        }

        fun addUrls(urls: List<String>) {
            commands.execute {
                for (u in urls) {
                    UiEngine.ask(
                        JSONObject()
                            .put("action", "add_link")
                            .put("url", JSONObject().put("url", u).put("duplicate", "add").toString())
                            .toString(),
                    )
                }
                main.post { refreshNow() }
            }
        }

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

        val noLinkMessage = tr("The clipboard does not hold a valid download link.")
        fun addFromClipboard() {
            val cm = getSystemService(ClipboardManager::class.java)
            val text = cm?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this@M3eActivity)?.toString().orEmpty()
            val link = linkFromText(text)
            if (link == null) {
                Toast.makeText(this@M3eActivity, noLinkMessage, Toast.LENGTH_SHORT).show()
            } else {
                openAdd(link)
            }
        }

        LaunchedEffect(pendingLinks.value) {
            val next = pendingLinks.value.firstOrNull()
            if (next != null && !showAdd) openAdd(next)
        }
        val filePicker =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) importLinks(uri)
            }
        val torrentPicker =
            rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) sharedTorrent(uri)
            }
        val ui = state.value
        val queues = parseUiQueues(uiQueuesRaw.value, ui.downloads).ifEmpty { ui.queues }
        val addCategories = ArrayList<Pair<String, String>>()
        var addDefaultDir = ""
        runCatching { JSONArray(categoriesRaw.value ?: "[]") }.getOrNull()?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val key = o.optString("key")
                if (key.isEmpty()) continue
                addCategories.add(key to o.optString("name").ifEmpty { key })
                if (key == "General") addDefaultDir = o.optString("folder")
            }
        }

        fun handleTab(next: MdmTab) {
            if (next == MdmTab.Browser) {
                openBrowserWithMotion()
            } else if (!browserOpening) {
                selectedTab.value = next
            }
        }

        fun pauseOrResumeAll() {
            if (ui.home.running > 0) {
                val ids = ui.downloads.filter { it.status == MdmDownloadStatus.Active }.map { it.id }
                command(JSONObject().put("action", "pause").put("ids", idsJson(ids)).toString())
            } else {
                val ids = ui.downloads.filter { it.status == MdmDownloadStatus.Paused }.map { it.id }
                if (ids.isNotEmpty()) {
                    command(JSONObject().put("action", "start").put("ids", idsJson(ids)).toString())
                }
            }
            refreshNow()
        }

        fun onDownloadAction(item: MdmDownload) {
            if (item.status == MdmDownloadStatus.Failed) {
                val q = UiEngine.ask(JSONObject().put("query", "ui_download").put("ids", JSONArray().put(item.id)).toString())
                val o = runCatching { JSONObject(q) }.getOrNull()
                if (o?.optBoolean("needs_login") == true) {
                    signInUser.value = o.optString("login")
                    signInItem.value = item
                    return
                }
            }
            val action =
                when (item.status) {
                    MdmDownloadStatus.Active -> "pause"
                    MdmDownloadStatus.Queued, MdmDownloadStatus.Paused, MdmDownloadStatus.Failed -> "start"
                    MdmDownloadStatus.Done -> "remove"
                }
            command(
                JSONObject()
                    .put("action", action)
                    .put("ids", JSONArray().put(item.id))
                    .toString()
            )
            refreshNow()
        }

        fun batch(action: String, ids: List<Int>) {
            if (action == "delete" || action == "remove") {
                val files = action == "delete"
                command(
                    JSONObject()
                        .put("action", "delete_undoable")
                        .put("ids", idsJson(ids))
                        .put("url", if (files) "files" else "keep")
                        .toString(),
                )
                trashFiles.value = files
                trashIds.value = ids
                trashName.value = ui.downloads.firstOrNull { it.id == ids.firstOrNull() }?.name
                refreshNow()
                return
            }
            command(JSONObject().put("action", action).put("ids", idsJson(ids)).toString())
            refreshNow()
        }

        val notice: (@Composable () -> Unit)? =
            when {
                offline.value ->
                    {
                        {
                            MdmNoticeBar(
                                text = tr("You're offline. Downloads wait, and go on by themselves when you're connected again."),
                                icon = M3eR.drawable.glyph_globe,
                            )
                        }
                    }
                notifOff.value && !noticeDismissed.value ->
                    {
                        {
                            MdmNoticeBar(
                                text = tr("Notifications are off. You won't see how downloads go, and Android may stop them when you leave the app."),
                                icon = M3eR.drawable.glyph_warn,
                                action = tr("Allow"),
                                onAction = { Opener.open(this@M3eActivity, "notifications", "") },
                                onDismiss = { noticeDismissed.value = true },
                            )
                        }
                    }
                else -> null
            }
        fun finishTrash(undo: Boolean) {
            command(JSONObject().put("action", if (undo) "undo_delete" else "finalize_delete").toString())
            trashIds.value = null
            refreshNow()
        }
        val trash = trashIds.value
        var lastTrash by remember { mutableStateOf<List<Int>?>(null) }
        LaunchedEffect(trash) {
            if (trash != null) {
                lastTrash = trash
                delay(6000)
                if (trashIds.value == trash) finishTrash(false)
            }
        }
        val canExit = MdmBackGuard.depth == 0
        SideEffect { exitBack.isEnabled = canExit }
        val configuration = LocalConfiguration.current
        val wide = configuration.screenWidthDp >= 720 && configuration.screenWidthDp > configuration.screenHeightDp
        val showNavBar = !wide && MdmBackGuard.subpages == 0 && !browserOpening
        val navHidden = remember { Animatable(0f) }
        LaunchedEffect(showNavBar) {
            if (showNavBar) {
                navHidden.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 440f, visibilityThreshold = 0.001f),
                )
            } else {
                navHidden.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 180, easing = MdmEaseIn),
                )
            }
        }
        Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                (fadeIn(tween(160, easing = MdmEaseOut)) +
                    scaleIn(
                        animationSpec = tween(200, easing = MdmEaseOut),
                        initialScale = 0.98f,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                    )) togetherWith
                    (fadeOut(tween(110, easing = MdmEaseOut)) +
                        scaleOut(
                            animationSpec = tween(150, easing = MdmEaseOut),
                            targetScale = 0.99f,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                        ))
            },
            label = "tab",
        ) { currentTab ->
            CompositionLocalProvider(LocalMdmPersistentNav provides true) {
            when (currentTab) {
            MdmTab.Home ->
                MdmHomeScreen(
                    notice = notice,
                    state = ui.home,
                    onTab = { next -> handleTab(next) },
                    onOpenDownloads = { nextFilter ->
                        filter = nextFilter
                        handleTab(MdmTab.Downloads)
                    },
                    onAddLink = { openAdd() },
                    onAddClipboard = { addFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("*/*")) },
                    onAddTorrent = { torrentPicker.launch(arrayOf("*/*")) },
                    onPauseAll = { pauseOrResumeAll() },
                )
            MdmTab.Downloads ->
                MdmDownloadsScreen(
                    notice = notice,
                    items = ui.downloads,
                    categories = ui.categories,
                    queues = queues,
                    selectedFilter = filter,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { addFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("*/*")) },
                    onBatchDownload = { showBatch = true },
                    onLinkGrabber = { showGrabber = true },
                    onAddTorrent = { torrentPicker.launch(arrayOf("*/*")) },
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
                    onChangeFolder = { item ->
                        val start = item.path.substringBeforeLast('/', "").ifBlank { addDefaultDir }
                        pickFolder(start) { picked ->
                            if (!picked.isNullOrBlank()) {
                                saveCategoryFolder(item.category.ifBlank { "General" }, picked)
                            }
                        }
                    },
                    onFreeUpSpace = { openFreeUpSpace() },
                    onBatch = { action, ids -> batch(action, ids) },
                    onMoveRename = { ids -> moveIds = ids },
                    onAddToQueue = { ids, queue ->
                        command(JSONObject().put("action", "add_to_queue").put("ids", idsJson(ids)).put("queue", queue).toString())
                        refreshNow()
                    },
                    onRedownload = { ids ->
                        command(JSONObject().put("action", "redownload").put("ids", idsJson(ids)).toString())
                        refreshNow()
                    },
                    onVerifyChecksum = { checksumItem.value = it },
                    onProperties = { item -> detailId = item.id },
                )
            MdmTab.Queues ->
                MdmQueuesScreen(
                    notice = notice,
                    queues = queues,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { addFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("*/*")) },
                    onAddTorrent = { torrentPicker.launch(arrayOf("*/*")) },
                    onStart = { command(JSONObject().put("action", "start_queue").put("queue", it.name).toString()); refreshNow() },
                    onStop = { command(JSONObject().put("action", "stop_queue").put("queue", it.name).toString()); refreshNow() },
                    onNewQueue = { name -> command(JSONObject().put("action", "new_queue").put("queue", name).toString()); refreshNow() },
                    onDeleteQueue = { queue -> command(JSONObject().put("action", "delete_queue").put("queue", queue.name).toString()); refreshNow() },
                    onUpdateQueue = { name, patch ->
                        command(JSONObject().put("action", "queue_update").put("queue", name).put("url", patch).toString())
                        refreshNow()
                    },
                    onRemoveMember = { name, id ->
                        command(JSONObject().put("action", "queue_remove_member").put("queue", name).put("ids", JSONArray().put(id)).toString())
                        refreshNow()
                    },
                    exactAlarmsAllowed = exactAlarms.value,
                    onAllowExactAlarms = {
                        runCatching {
                            startActivity(
                                Intent(
                                    android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                    Uri.parse("package:$packageName"),
                                ),
                            )
                        }
                    },
                )
            MdmTab.Settings ->
                MdmSettingsScreen(
                    notice = notice,
                    onTab = { next -> handleTab(next) },
                    amoled = amoled,
                    onAmoledChange = onAmoledChange,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    settings = settings.value,
                    onSettingChange = { key, value -> setSetting(key, value) },
                    onImportSettings = { raw ->
                        commands.execute {
                            UiEngine.ask(JSONObject().put("action", "import_settings").put("url", raw).toString())
                            val sj = UiEngine.ask("""{"query":"settings"}""")
                            runCatching { JSONObject(sj) }.getOrNull()?.let { s -> main.post { settings.value = s } }
                        }
                    },
                    browserAdBlock = Browser.adBlock,
                    onBrowserAdBlockChange = {
                        Browser.set("adblock", if (it) "1" else "0")
                    },
                    categories = runCatching { JSONArray(categoriesRaw.value ?: "[]") }.getOrDefault(JSONArray()),
                    languages = runCatching { JSONObject(languagesRaw.value ?: "{}") }.getOrDefault(JSONObject()),
                    accountStatus = accountStatus.value,
                    notificationsOn = !notifOff.value,
                    onCategorySave = { patch ->
                        command(JSONObject().put("action", "category_save").put("url", patch).toString())
                        refreshNow()
                    },
                    onCategoryDelete = { key ->
                        command(JSONObject().put("action", "category_delete").put("url", key).toString())
                        refreshNow()
                    },
                    onSetLanguage = { code ->
                        command(JSONObject().put("action", "set_language").put("url", code).toString())
                        refreshNow()
                    },
                    onAccountSignin = { patch ->
                        command(JSONObject().put("action", "debrid_signin").put("url", patch).toString())
                    },
                    onAccountReset = { command(JSONObject().put("action", "debrid_signin_reset").toString()) },
                    onOpenBrowserSettings = {
                        openBrowserWithMotion("settings")
                    },
                    onPickFolder = { start, cb -> pickFolder(start, cb) },
                )
            MdmTab.Browser ->
                MdmHomeScreen(
                    state = ui.home,
                    onTab = { next -> handleTab(next) },
                    onAddLink = { openAdd() },
                    onAddClipboard = { addFromClipboard() },
                    onImportFile = { filePicker.launch(arrayOf("*/*")) },
                    onAddTorrent = { torrentPicker.launch(arrayOf("*/*")) },
                    onPauseAll = { pauseOrResumeAll() },
                )
            }
            }
        }
        if (!wide) {
            Box(
                modifier =
                    Modifier.align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .graphicsLayer {
                            translationY = navHidden.value * (size.height + 24.dp.toPx())
                        }
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                MdmFloatingNavBar(
                    selected = tab,
                    onTab = { next -> handleTab(next) },
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                )
            }
        }
            AnimatedVisibility(
                visible = trash != null,
                enter =
                    slideInVertically(tween(200, easing = MdmEaseOut)) { it } +
                        fadeIn(tween(140, easing = MdmEaseOut)),
                exit =
                    slideOutVertically(tween(150, easing = MdmEaseIn)) { it } +
                        fadeOut(tween(100, easing = MdmEaseIn)),
                modifier =
                    Modifier.align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 96.dp),
            ) {
                val snackColors = MaterialTheme.colorScheme
                val shown = trash ?: lastTrash
                val name = trashName.value
                Surface(
                    modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = snackColors.inverseSurface,
                    contentColor = snackColors.inverseOnSurface,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = MaterialShapes.Cookie9Sided.toShape(),
                            color = snackColors.inversePrimary,
                            contentColor = snackColors.inverseSurface,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painterResource(M3eR.drawable.glyph_trash),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Text(
                            when {
                                shown == null -> ""
                                shown.size == 1 && !name.isNullOrBlank() ->
                                    tr(if (trashFiles.value) "Deleted \"{name}\" and its file" else "Removed \"{name}\"")
                                        .replace("{name}", name)
                                else ->
                                    tr(if (trashFiles.value) "{n} download and its file deleted" else "{n} download removed")
                                        .replace("{n}", shown.size.toString())
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = snackColors.inverseOnSurface,
                            modifier = Modifier.weight(1f),
                        )
                        MdmTextButton(onClick = { finishTrash(true) }) {
                            Text(
                                tr("Undo"),
                                color = snackColors.inversePrimary,
                                style = MaterialTheme.typography.labelLargeEmphasized,
                            )
                        }
                    }
                }
            }
        }

        if (detailId != null) {
            val item = ui.downloads.firstOrNull { it.id == detailId }
            if (item == null) {
                detailId = null
            } else {
                val detailJson = remember(item.id) { mutableStateOf<JSONObject?>(null) }
                LaunchedEffect(item.id) {
                    while (true) {
                        val q = UiEngine.ask(JSONObject().put("query", "ui_download").put("ids", JSONArray().put(item.id)).toString())
                        runCatching { JSONObject(q) }.getOrNull()?.takeIf { !it.has("error") }?.let { detailJson.value = it }
                        delay(1000)
                    }
                }
                DownloadPropertiesSheet(
                    item = item,
                    json = detailJson.value,
                    onDismiss = { detailId = null },
                    onAction = { onDownloadAction(item) },
                    onMoveRename = { moveIds = listOf(item.id) },
                    onVerifyChecksum = { checksumItem.value = item },
                    onPickFolder = { start, cb -> pickFolder(start, cb) },
                    onSave = { patch ->
                        command(
                            JSONObject()
                                .put("action", "apply_properties")
                                .put("url", patch.put("id", item.id).toString())
                                .toString(),
                        )
                        refreshNow()
                    },
                    onRefreshAddress = { newUrl ->
                        command(
                            JSONObject()
                                .put("action", "refresh_address")
                                .put("ids", JSONArray().put(item.id))
                                .put("url", newUrl)
                                .toString(),
                        )
                        refreshNow()
                    },
                )
            }
        }

        if (showBatch) {
            BatchDownloadDialog(
                onDismiss = { showBatch = false },
                onAdd = { urls ->
                    addUrls(urls)
                    showBatch = false
                },
            )
        }
        if (showGrabber) {
            LinkGrabberDialog(
                onDismiss = { showGrabber = false },
                onAdd = { urls ->
                    addUrls(urls)
                    showGrabber = false
                },
            )
        }

        val chk = checksumItem.value
        if (chk != null) {
            ChecksumDialog(
                item = chk,
                onDismiss = { checksumItem.value = null },
                onExpectedSaved = { expected, id ->
                    command(JSONObject().put("action", "set_checksum").put("ids", JSONArray().put(id)).put("checksum", expected).toString())
                },
            )
        }

        crashReport.value?.let { report ->
            CrashReportDialog(
                report = report,
                onDismiss = {
                    crashReport.value = null
                    runCatching {
                        val f = File(File(filesDir, "mdm"), "crash.log")
                        if (f.isFile) f.renameTo(File(f.parentFile, "crash-seen.log"))
                    }
                },
            )
        }

        signInItem.value?.let { item ->
            SignInDialog(
                item = item,
                initialUser = signInUser.value,
                onDismiss = { signInItem.value = null },
                onSignIn = { user, password ->
                    val patch = JSONObject().put("user", user).put("password", password)
                    command(JSONObject().put("action", "sign_in").put("ids", JSONArray().put(item.id)).put("url", patch.toString()).toString())
                    signInItem.value = null
                    refreshNow()
                },
            )
        }

        val vid = videoRequest.value
        if (vid != null) {
            VideoDownloadDialog(
                request = vid,
                onDismiss = { videoRequest.value = null },
                onAdded = {
                    videoRequest.value = null
                    refreshNow()
                },
            )
        }

        val tid = torrentId.value
        if (tid != null) {
            TorrentSheet(
                json = torrentJson.value,
                onDismiss = { torrentId.value = null; torrentJson.value = null },
                onPatch = { action, patch ->
                    val cmd = JSONObject().put("action", action).put("ids", JSONArray().put(tid))
                    if (patch != null) cmd.put("url", patch)
                    command(cmd.toString())
                    refreshNow()
                },
                onCopy = { text ->
                    getSystemService(ClipboardManager::class.java)?.setPrimaryClip(android.content.ClipData.newPlainText("magnet", text))
                    Toast.makeText(this, uiText("Copied"), Toast.LENGTH_SHORT).show()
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
                            .put("ids", idsJson(moving.map { it.id }))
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
                categories = addCategories,
                initialUrl = addPrefill,
                initialDir = addDefaultDir,
                onPickFolder = { start, cb -> pickFolder(start, cb) },
                onDismiss = { closeAdd() },
                onSubmit = { patch ->
                    val link = patch.optString("url")
                    val name = patch.optString("name")
                    val later = patch.optBoolean("later")
                    if (name.isBlank() && !later && isVideoPage(link)) {
                        videoRequest.value = JSONObject().put("page", link)
                        JSONObject()
                    } else if (patch.optBoolean("page_files")) {
                        addPageFiles(patch)
                        JSONObject()
                    } else {
                        val r = runAddLink(patch)
                        if (r.optString("error").isEmpty() && !r.has("duplicate") && !r.has("skipped")) refreshNow()
                        r
                    }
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
                nextRun = MdmStrings.map["None"] ?: "None",
                upload = MdmStrings.map["None"] ?: "None",
            ),
        val downloads: List<MdmDownload> = emptyList(),
        val queues: List<MdmQueue> = emptyList(),
        val categories: List<Pair<String, String>> = emptyList(),
    )

    private fun queueProgressAndSpeed(ids: List<Int>, downloads: List<MdmDownload>, running: Boolean): Pair<Float?, Long> {
        var size = 0L
        var done = 0L
        var speed = 0L
        for (id in ids) {
            val item = downloads.firstOrNull { it.id == id } ?: continue
            if (item.status == MdmDownloadStatus.Active) speed += item.speed
            if (item.size > 0) {
                size += item.size
                done +=
                    if (item.status == MdmDownloadStatus.Done) item.size
                    else item.downloaded.coerceIn(0L, item.size)
            }
        }
        val progress =
            when {
                size > 0L -> (done.toDouble() / size.toDouble()).toFloat().coerceIn(0f, 1f)
                running -> 0f
                else -> null
            }
        return progress to speed
    }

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
                            uiText("Downloading {percent}%").replace("{percent}", MdmFormats.percentNumber(item.progress))
                        }
                        MdmDownloadStatus.Done -> uiText("Done")
                        MdmDownloadStatus.Failed -> item.detail
                        else -> {
                            waiting++
                            uiText(if (running) "Waiting for its turn" else "Waiting for the queue to start")
                        }
                    },
                )
            }
            val (progress, speed) = queueProgressAndSpeed(ids, downloads, running)
            val sched = q.optJSONObject("schedule")
            fun timeOf(key: String): String? {
                val a = sched?.optJSONArray(key) ?: return null
                if (a.length() < 2) return null
                val secs = if (a.length() >= 3) a.optInt(2) else 0
                return if (secs != 0) {
                    String.format(Locale.US, "%02d:%02d:%02d", a.optInt(0), a.optInt(1), secs)
                } else {
                    String.format(Locale.US, "%02d:%02d", a.optInt(0), a.optInt(1))
                }
            }
            val days = ArrayList<Boolean>(7)
            val d = sched?.optJSONArray("days")
            for (k in 0 until 7) days.add(d?.optBoolean(k, true) ?: true)
            val retries = if (sched != null && sched.has("retries") && !sched.isNull("retries")) sched.optInt("retries") else null
            val stateLine =
                buildString {
                    append(uiText("{n} downloads").replace("{n}", ids.size.toString()))
                    if (downloading > 0) append(" · " + uiText("{n} downloading").replace("{n}", downloading.toString()))
                    else if (waiting > 0) append(" · " + uiText("{n} waiting").replace("{n}", waiting.toString()))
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
                    builtin = q.optBoolean("builtin", false) || isBuiltinQueueName(q.optString("name")),
                    stateLine = stateLine,
                    itemIds = ids,
                    itemStates = states,
                    progress = progress,
                    speed = speed,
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
                            MdmFormats.rate(speed).takeIf { speed > 0 },
                            left?.let(::formatLeft),
                        ).joinToString(", ").ifEmpty { uiText("Downloading") }
                    MdmDownloadStatus.Queued -> uiText("Waiting in queue")
                    MdmDownloadStatus.Paused -> uiText("Paused")
                    MdmDownloadStatus.Done -> if (size > 0) MdmFormats.bytes(size) else uiText("Finished")
                    MdmDownloadStatus.Failed -> error ?: uiText("Failed")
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
                    left = left,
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
                val queueIds = ArrayList<Int>()
                if (ids != null) {
                    for (j in 0 until ids.length()) {
                        val id = ids.optLong(j).toInt()
                        queueIds.add(id)
                        downloads.firstOrNull { it.id == id }?.let { names.add(it.name) }
                    }
                }
                val queueRunning = q.optBoolean("running")
                val (queueProgress, queueSpeed) = queueProgressAndSpeed(queueIds, downloads, queueRunning)
                val queueName = q.optString("name")
                queues.add(
                    MdmQueue(
                        name = queueName,
                        running = queueRunning,
                        count = ids?.length() ?: 0,
                        items = names,
                        builtin = q.optBoolean("builtin", false) || isBuiltinQueueName(queueName),
                        progress = queueProgress,
                        speed = queueSpeed,
                    )
                )
            }
        }
        val unfinished = active + queued + paused + failed
        val free =
            if (root.has("free") && !root.isNull("free")) MdmFormats.bytes(root.optLong("free"))
            else uiText("Unknown")
        val home =
            MdmHomeState(
                allDone = downloads.isEmpty() || downloads.all { it.status == MdmDownloadStatus.Done },
                rate = MdmFormats.rate(root.optLong("speed")),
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
                nextRun = uiText("None"),
                upload = uiText("None"),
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

    private fun uiText(source: String): String = MdmStrings.map[source] ?: source

    private fun connectionLabel(): String {
        if (!Notify.online(this)) return uiText("Offline")
        val metered = Notify.metered(this)
        return when {
            metered.endsWith(",wifi") -> "Wi-Fi"
            metered.startsWith("1") -> uiText("Mobile data")
            else -> uiText("Connected")
        }
    }

    private fun formatLeft(seconds: Long): String =
        when {
            seconds >= 3600 -> uiText("{n} h left").replace("{n}", (seconds / 3600).toString())
            seconds >= 60 -> uiText("{n} min left").replace("{n}", (seconds / 60).toString())
            else -> uiText("{n} s left").replace("{n}", seconds.toString())
        }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmPrimaryButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tall: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val height = if (tall) 56.dp else ButtonDefaults.MinHeight
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, pressedScale = 0.96f),
        enabled = enabled,
        interactionSource = interaction,
        shapes = ButtonDefaults.shapesFor(height),
        contentPadding = ButtonDefaults.contentPaddingFor(height),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tall: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val height = if (tall) 56.dp else ButtonDefaults.MinHeight
    OutlinedButton(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, pressedScale = 0.96f),
        enabled = enabled,
        interactionSource = interaction,
        shapes = ButtonDefaults.shapesFor(height),
        contentPadding = ButtonDefaults.contentPaddingFor(height),
        content = content,
    )
}

@Composable
private fun MdmClickSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
    color: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, pressedScale = 0.97f),
        enabled = enabled,
        shape = shape,
        color = color,
        contentColor = contentColor,
        interactionSource = interaction,
        content = content,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmBadge(
    icon: Int,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 44.dp,
    shape: Shape = MaterialShapes.Cookie9Sided.toShape(),
) {
    Surface(modifier = modifier.size(size), shape = shape, color = container, contentColor = content) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(size * 0.5f))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmSheetBadge(
    icon: Int,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    halo: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val haloShape =
        rememberCyclingMorphShape(
            remember {
                listOf(
                    MaterialShapes.Cookie9Sided,
                    MaterialShapes.Clover4Leaf,
                    MaterialShapes.Cookie12Sided,
                    MaterialShapes.Cookie4Sided,
                )
            }
        )
    Box(modifier = Modifier.size(58.dp), contentAlignment = Alignment.Center) {
        MdmMorphBox(shape = haloShape, color = halo, modifier = Modifier.size(58.dp)) {}
        MdmBadge(icon = icon, container = container, content = content, size = 42.dp)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmDialogHeader(
    icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val blobShape = MaterialShapes.Cookie12Sided.toShape()
    val blobColor = colors.surfaceContainerLow
    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .drawBehind {
                    val blob = 96.dp.toPx()
                    translate(left = size.width - blob * 0.78f, top = -blob * 0.38f) {
                        drawOutline(blobShape.createOutline(Size(blob, blob), layoutDirection, this), blobColor)
                    }
                },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MdmBadge(icon = icon, container = container, content = content, size = 44.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
            }
            if (trailing != null) trailing()
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmSheetHeader(
    icon: Int,
    title: String,
    onClose: () -> Unit,
    subtitle: String? = null,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MdmSheetBadge(icon = icon, container = container, content = content)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        }
        if (trailing != null) trailing()
        val haptics = LocalHapticFeedback.current
        val closeInteraction = remember { MutableInteractionSource() }
        IconButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClose()
            },
            modifier = Modifier.mdmPressBounce(closeInteraction, pressedScale = 0.88f),
            interactionSource = closeInteraction,
        ) {
            Icon(
                painterResource(M3eR.drawable.glyph_close),
                contentDescription = tr("Close"),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmSectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(horizontal = 4.dp).semantics { heading() },
    )
}

@Composable
private fun MdmPickerField(
    icon: Int,
    label: String,
    value: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    MdmClickSurface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(12.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                Text(
                    value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (value.isBlank()) colors.onSurfaceVariant else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                painterResource(M3eR.drawable.glyph_chevron),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun rememberChipShape(selected: Boolean): Shape {
    val morph = remember { Morph(MaterialShapes.Cookie12Sided, MaterialShapes.Cookie9Sided) }
    val progress = remember { Animatable(if (selected) 1f else 0f) }
    val spec: AnimationSpec<Float> = MaterialTheme.motionScheme.fastSpatialSpec()
    LaunchedEffect(selected) {
        progress.animateTo(if (selected) 1f else 0f, spec)
    }
    return remember(morph) { MdmMorphShape(morph) { progress.value } }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MdmChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedContainer: Color = MaterialTheme.colorScheme.secondaryContainer,
    selectedContent: Color = MaterialTheme.colorScheme.onSecondaryContainer,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val container by
        animateColorAsState(
            targetValue = if (selected) selectedContainer else colors.surfaceContainerHigh,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "chipContainer",
        )
    val contentColor by
        animateColorAsState(
            targetValue = if (selected) selectedContent else colors.onSurfaceVariant,
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "chipContent",
        )
    val shape = rememberChipShape(selected)
    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        modifier = modifier.mdmPressBounce(interaction, pressedScale = 0.94f),
        shape = shape,
        color = container,
        contentColor = contentColor,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = selected,
                enter =
                    fadeIn(tween(120, easing = MdmEaseOut)) +
                        expandHorizontally(tween(160, easing = MdmEaseOut)),
                exit =
                    fadeOut(tween(80)) +
                        shrinkHorizontally(tween(120, easing = MdmEaseOut)),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painterResource(M3eR.drawable.glyph_check),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                }
            }
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Modifier.mdmCornerShapes(color: Color): Modifier {
    val topShape = MaterialShapes.Cookie9Sided.toShape()
    val bottomShape = MaterialShapes.Cookie12Sided.toShape()
    return drawBehind {
        val blob = 132.dp.toPx()
        val blobSize = Size(blob, blob)
        translate(left = size.width - blob * 0.58f, top = -blob * 0.34f) {
            drawOutline(topShape.createOutline(blobSize, layoutDirection, this), color)
        }
        translate(left = -blob * 0.52f, top = size.height - blob * 0.62f) {
            drawOutline(bottomShape.createOutline(blobSize, layoutDirection, this), color)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PropRow(label: String, value: String) {
    if (value.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PropGridRow(first: Pair<String, String>, second: Pair<String, String>) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf(first, second).forEach { (label, value) ->
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    value.ifBlank { "—" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PropSection(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.semantics { heading() },
    )
}

private class PropAction(
    val label: String,
    val icon: Int,
    val onClick: (() -> Unit)? = null,
    val active: Boolean = true,
)

@Composable
private fun PropActionRow(action: PropAction, shape: Shape) {
    val colors = MaterialTheme.colorScheme
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (action.active) colors.primaryContainer else colors.surfaceContainerHigh,
                contentColor = if (action.active) colors.onPrimaryContainer else colors.onSurfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(action.icon),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                action.label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (action.active) colors.onSurface else colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painterResource(M3eR.drawable.glyph_chevron),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
    val click = action.onClick
    if (click != null) {
        MdmClickSurface(
            onClick = click,
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = colors.surfaceContainer,
            content = content,
        )
    } else {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = colors.surfaceContainer,
        ) { content() }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DownloadPropertiesSheet(
    item: MdmDownload,
    json: JSONObject?,
    onDismiss: () -> Unit,
    onAction: () -> Unit,
    onMoveRename: () -> Unit,
    onVerifyChecksum: () -> Unit,
    onPickFolder: (String, (String?) -> Unit) -> Unit,
    onSave: (JSONObject) -> Unit,
    onRefreshAddress: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var refreshOpen by remember { mutableStateOf(false) }
    var editOpen by remember { mutableStateOf(false) }
    var moreOpen by remember { mutableStateOf(false) }
    val moreRotation by
        animateFloatAsState(
            targetValue = if (moreOpen) 90f else 0f,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "propMore",
        )
    val j = json
    fun str(key: String): String =
        if (j != null && j.has(key) && !j.isNull(key)) j.optString(key) else ""
    fun num(key: String, fallback: Long): Long =
        if (j != null && j.has(key) && !j.isNull(key)) j.optLong(key, fallback) else fallback
    fun has(key: String): Boolean = j != null && j.has(key) && !j.isNull(key)
    val size = item.size.takeIf { it > 0 } ?: num("size", 0)
    val downloaded = num("downloaded", item.downloaded)
    val speed = num("rate", item.speed)
    val left = num("time_left", 0)
    val leftText =
        when {
            left >= 3600 -> tr("{n} h left").replace("{n}", (left / 3600).toString())
            left >= 60 -> tr("{n} min left").replace("{n}", (left / 60).toString())
            else -> tr("{n} s left").replace("{n}", left.toString())
        }
    val name = str("name").ifEmpty { item.name }
    val statusText =
        when (item.status) {
            MdmDownloadStatus.Active -> tr("Downloading")
            MdmDownloadStatus.Queued -> tr("Waiting in queue")
            MdmDownloadStatus.Paused -> tr("Paused")
            MdmDownloadStatus.Done -> tr("Finished")
            MdmDownloadStatus.Failed -> tr("Failed")
        }
    val statusContainer =
        when (item.status) {
            MdmDownloadStatus.Active -> colors.primaryContainer
            MdmDownloadStatus.Failed -> colors.errorContainer
            MdmDownloadStatus.Done -> colors.surfaceContainerHigh
            else -> colors.secondaryContainer
        }
    val statusContent =
        when (item.status) {
            MdmDownloadStatus.Active -> colors.onPrimaryContainer
            MdmDownloadStatus.Failed -> colors.onErrorContainer
            MdmDownloadStatus.Done -> colors.primary
            else -> colors.onSecondaryContainer
        }
    val infoLine =
        buildList {
                if (size > 0) add("${MdmFormats.bytes(downloaded)} / ${MdmFormats.bytes(size)}")
                if (speed > 0) add(MdmFormats.rate(speed))
                if (left > 0) add(leftText)
            }
            .joinToString(" · ")
    val moreRows = ArrayList<Pair<String, String>>()
    fun addMore(label: String, value: String) {
        if (value.isNotBlank()) moreRows.add(label to value)
    }
    val ext = item.name.substringAfterLast('.', "").uppercase(Locale.ROOT)
    val typeText = if (ext.isNotEmpty()) tr("{ext} File").replace("{ext}", ext) else tr("File")
    addMore(tr("Type"), typeText)
    addMore(tr("Average speed"), str("average_speed"))
    addMore(tr("Time taken"), str("time_taken"))
    addMore(tr("Referer"), str("referer"))
    addMore(tr("User-Agent"), str("user_agent"))
    addMore(tr("Proxy"), if (has("proxy") && str("proxy") == "") tr("No proxy") else str("proxy"))
    val conns = if (j != null && j.has("connections") && !j.isNull("connections")) j.optInt("connections").toString() else ""
    addMore(tr("Connections"), conns.ifEmpty { num("max_connections", 0).takeIf { it > 0 }?.let { "$it (${tr("Default")})" }.orEmpty() })
    addMore(tr("Service"), str("service"))
    if (str("service").isNotBlank()) addMore(tr("Route"), if (j?.optBoolean("direct") == true) tr("Direct") else tr("Through account"))
    addMore(tr("Resumable"), if (has("resumable")) if (j?.optBoolean("resumable") == true) tr("Yes") else tr("No") else "")
    addMore(
        tr("File exists"),
        when {
            has("exists") -> if (j?.optBoolean("exists") == true) tr("Yes") else tr("No")
            item.exists == true -> tr("Yes")
            item.exists == false -> tr("No")
            else -> ""
        },
    )
    addMore(tr("Login"), str("login"))
    addMore(tr("Description"), str("description"))
    addMore(tr("Source page"), str("page"))
    addMore(tr("Move refused"), str("move_refused"))
    j?.optJSONArray("headers")?.let { h ->
        val lines = ArrayList<String>()
        for (i in 0 until h.length()) {
            val pair = h.optJSONArray(i) ?: continue
            lines.add("${pair.optString(0)}: ${pair.optString(1)}")
        }
        addMore(tr("Headers"), lines.joinToString("\n"))
    }
    val actions = ArrayList<PropAction>()
    if (item.status != MdmDownloadStatus.Active) {
        actions.add(PropAction(tr("Move/Rename"), M3eR.drawable.glyph_folder, onClick = onMoveRename))
    }
    actions.add(PropAction(tr("Verify checksum"), M3eR.drawable.glyph_check, onClick = onVerifyChecksum))
    actions.add(PropAction(tr("Refresh the address"), R.drawable.glyph_link, onClick = { refreshOpen = true }))
    val openEdit: () -> Unit = { editOpen = true }
    actions.add(
        PropAction(
            tr("Edit"),
            M3eR.drawable.glyph_sliders,
            onClick = if (j != null) openEdit else null,
            active = j != null,
        ),
    )
    if (str("service").isNotBlank()) {
        val direct = j?.optBoolean("direct") == true
        actions.add(
            PropAction(
                tr(if (direct) "Through account" else "Direct"),
                M3eR.drawable.glyph_globe,
                onClick = { onSave(JSONObject().put("direct", !direct)) },
            ),
        )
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
                    .mdmCornerShapes(colors.surfaceContainerLow)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MdmSheetHeader(
                icon = mdmFileTypeIcon(item),
                title = name,
                subtitle = statusText,
                onClose = onDismiss,
                container = statusContainer,
                content = statusContent,
            )
            if (item.status != MdmDownloadStatus.Done) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    color = colors.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tr("Download progress"),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                MdmFormats.percent(item.progress),
                                style = MaterialTheme.typography.titleMediumEmphasized.mdmTnum(),
                                color = colors.onSurface,
                            )
                        }
                        LinearWavyProgressIndicator(
                            progress = { item.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.primary,
                            trackColor = colors.surfaceContainerHighest,
                        )
                        if (infoLine.isNotBlank()) {
                            Text(
                                infoLine,
                                style = MaterialTheme.typography.bodySmall.mdmTnum(),
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (item.status != MdmDownloadStatus.Done) {
                MdmPrimaryButton(
                    onClick = onAction,
                    modifier = Modifier.fillMaxWidth(),
                    tall = true,
                ) {
                    Icon(
                        painterResource(if (item.status == MdmDownloadStatus.Active) M3eR.drawable.glyph_pause else M3eR.drawable.glyph_play),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (item.status == MdmDownloadStatus.Active) tr("Pause") else tr("Resume"),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                    )
                }
            }
            MdmSectionLabel(tr("Actions"))
            MdmGroupedColumn(count = actions.size, modifier = Modifier.fillMaxWidth()) { index, shape ->
                PropActionRow(actions[index], shape)
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            painterResource(M3eR.drawable.glyph_info),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(tr("Properties"), style = MaterialTheme.typography.titleSmallEmphasized, color = colors.primary)
                    }
                    PropSection(tr("Summary"))
                    PropGridRow(
                        tr("Size") to if (size > 0) MdmFormats.bytes(size) else tr("Unknown"),
                        tr("Downloaded") to
                            if (size > 0) "${MdmFormats.bytes(downloaded)} (${MdmFormats.percent(item.progress)})"
                            else MdmFormats.bytes(downloaded),
                    )
                    PropGridRow(
                        tr("Category") to tr(str("category").ifEmpty { item.category }),
                        tr("Added") to str("added").ifEmpty { item.added },
                    )
                    PropSection(tr("File"))
                    PropRow(tr("Save to"), str("path").ifEmpty { item.path })
                    PropRow(tr("Address"), str("url").ifEmpty { item.url })
                    PropRow(tr("The file's own checksum"), str("checksum"))
                    PropRow(tr("Finished"), str("finished"))
                }
            }
            MdmClickSurface(
                onClick = { moreOpen = !moreOpen },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_info),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        tr("More"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painterResource(M3eR.drawable.glyph_chevron),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = moreRotation },
                    )
                }
            }
            AnimatedVisibility(
                visible = moreOpen,
                enter = MdmRevealEnter,
                exit = MdmRevealExit,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (moreRows.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                moreRows.forEach { (label, value) -> PropRow(label, value) }
                            }
                        }
                    }
                    val live = j?.optJSONArray("connections_live")
                    if (live != null && live.length() > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        tr("Connections"),
                                        style = MaterialTheme.typography.titleSmallEmphasized,
                                        color = colors.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = colors.secondaryContainer,
                                        contentColor = colors.onSecondaryContainer,
                                    ) {
                                        Text(
                                            live.length().toString(),
                                            style = MaterialTheme.typography.labelMedium.mdmTnum(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                for (i in 0 until live.length()) {
                                    val c = live.optJSONObject(i) ?: continue
                                    Text(
                                        "#${c.optString("id")} · ${c.optString("status")} · ↓ ${MdmFormats.bytes(c.optLong("downloaded"))}" +
                                            if (c.optLong("speed") > 0) " · ${MdmFormats.rate(c.optLong("speed"))}" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    val segs = j?.optJSONArray("segments")
                    if (segs != null && segs.length() > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        tr("Segments"),
                                        style = MaterialTheme.typography.titleSmallEmphasized,
                                        color = colors.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(percent = 50),
                                        color = colors.secondaryContainer,
                                        contentColor = colors.onSecondaryContainer,
                                    ) {
                                        Text(
                                            segs.length().toString(),
                                            style = MaterialTheme.typography.labelMedium.mdmTnum(),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        )
                                    }
                                }
                                if (segs.length() <= 16) {
                                    for (i in 0 until segs.length()) {
                                        val sg = segs.optJSONObject(i) ?: continue
                                        val startAt = sg.optLong("start")
                                        val cursor = sg.optLong("cursor")
                                        val endAt = sg.optLong("end")
                                        val total = (endAt - startAt).coerceAtLeast(1)
                                        val done = (cursor - startAt).coerceIn(0, total)
                                        Text(
                                            "#${i + 1} · ${MdmFormats.bytes(done)} / ${MdmFormats.bytes(total)}",
                                            style = MaterialTheme.typography.bodySmall.mdmTnum(),
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val log = j?.optJSONArray("log")
                    if (log != null && log.length() > 0) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    tr("Event log"),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = colors.primary,
                                )
                                for (i in 0 until log.length()) {
                                    val e = log.optJSONArray(i) ?: continue
                                    Text(e.optString(1), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (refreshOpen) {
        var newUrl by remember(item.id) { mutableStateOf(str("url").ifEmpty { item.url }) }
        var showInfo by remember(item.id) { mutableStateOf(false) }
        MdmDialog(
            onDismissRequest = { refreshOpen = false },
            title = {
                MdmDialogHeader(
                    icon = R.drawable.glyph_link,
                    title = tr("Refresh the address"),
                    trailing = {
                        val haptics = LocalHapticFeedback.current
                        val infoInteraction = remember { MutableInteractionSource() }
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                                showInfo = !showInfo
                            },
                            modifier = Modifier.mdmPressBounce(infoInteraction, pressedScale = 0.88f),
                            interactionSource = infoInteraction,
                        ) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_info),
                                contentDescription = tr("Help"),
                            )
                        }
                    },
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AnimatedVisibility(
                        visible = showInfo,
                        enter = MdmRevealEnter,
                        exit = MdmRevealExit,
                    ) {
                        Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainerHigh) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    painterResource(M3eR.drawable.glyph_info),
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    tr("The download continues from the new address; its size and checks must match."),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    MdmTextField(
                        value = newUrl,
                        onValueChange = { newUrl = it },
                        label = tr("New address"),
                        leadingIcon = {
                            Icon(
                                painterResource(R.drawable.glyph_link),
                                contentDescription = null,
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                MdmPrimaryButton(
                    enabled = newUrl.isNotBlank(),
                    onClick = {
                        refreshOpen = false
                        onRefreshAddress(newUrl.trim())
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = { MdmTextButton(onClick = { refreshOpen = false }) { Text(tr("Cancel")) } },
        )
    }
    if (editOpen && j != null) {
        PropertiesEditDialog(
            json = j,
            onPickFolder = onPickFolder,
            onDismiss = { editOpen = false },
            onSave = { patch ->
                editOpen = false
                onSave(patch)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PropertiesEditDialog(
    json: JSONObject,
    onPickFolder: (String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (JSONObject) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val badHeaderText = tr("Bad header: {line} (Name: value)")
    val badConnectionsText = tr("Connections: 1 to 64")
    val headersHelpText = tr("One per line, as Name: value")
    fun str(key: String): String =
        if (json.has(key) && !json.isNull(key)) json.optString(key) else ""
    val initialHeaders =
        json.optJSONArray("headers")?.let { h ->
            val lines = ArrayList<String>()
            for (i in 0 until h.length()) {
                val pair = h.optJSONArray(i) ?: continue
                lines.add("${pair.optString(0)}: ${pair.optString(1)}")
            }
            lines.joinToString("\n")
        } ?: ""
    var description by remember { mutableStateOf(str("description")) }
    var referer by remember { mutableStateOf(str("referer")) }
    var userAgent by remember { mutableStateOf(str("user_agent")) }
    var proxy by remember { mutableStateOf(str("proxy")) }
    var directProxy by remember { mutableStateOf(json.has("proxy") && !json.isNull("proxy") && json.optString("proxy").isEmpty()) }
    var connections by remember {
        mutableStateOf(if (json.has("connections") && !json.isNull("connections")) json.optInt("connections").toString() else "")
    }
    var headers by remember { mutableStateOf(initialHeaders) }
    var user by remember { mutableStateOf(str("login")) }
    var password by remember { mutableStateOf("") }
    var loginChanged by remember { mutableStateOf(false) }
    var folder by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_sliders,
                title = tr("Edit"),
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MdmSectionLabel(tr("Request"))
                MdmTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = tr("Description"),
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = referer,
                    onValueChange = { referer = it },
                    label = tr("Referer"),
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = userAgent,
                    onValueChange = { userAgent = it },
                    label = tr("User-Agent"),
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmSectionLabel(tr("Connection"))
                MdmTextField(
                    value = proxy,
                    onValueChange = { proxy = it },
                    label = tr("Proxy (empty: global)"),
                    enabled = !directProxy,
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmClickSurface(
                    onClick = { directProxy = !directProxy },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (directProxy) colors.secondaryContainer else colors.surfaceContainerHigh,
                    contentColor = if (directProxy) colors.onSecondaryContainer else colors.onSurface,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(tr("No proxy"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        MdmSwitch(checked = directProxy, onCheckedChange = null)
                    }
                }
                MdmTextField(
                    value = connections,
                    onValueChange = { connections = it.filter(Char::isDigit) },
                    label = tr("Connections"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = headers,
                    onValueChange = { headers = it },
                    label = tr("Headers"),
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    headersHelpText,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                MdmSectionLabel(tr("Account"))
                MdmTextField(
                    value = user,
                    onValueChange = { user = it; loginChanged = true },
                    label = tr("User name"),
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = password,
                    onValueChange = { password = it; loginChanged = true },
                    label = tr("Password"),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmSectionLabel(tr("Folder"))
                MdmPickerField(
                    icon = M3eR.drawable.glyph_folder,
                    label = tr("Move to folder (optional)"),
                    value = folder,
                    placeholder = tr("Default folder"),
                    onClick = { onPickFolder(folder) { picked -> if (!picked.isNullOrBlank()) folder = picked } },
                )
                if (folder.isNotBlank()) {
                    MdmTextButton(onClick = { folder = "" }) { Text(tr("Clear")) }
                }
                error?.let { err ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_warn),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(err, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            MdmPrimaryButton(
                onClick = {
                    val list = JSONArray()
                    var bad: String? = null
                    for (line in headers.lines()) {
                        val t = line.trim()
                        if (t.isEmpty()) continue
                        val at = t.indexOf(':')
                        if (at <= 0) {
                            bad = line
                            break
                        }
                        list.put(JSONArray().put(t.substring(0, at).trim()).put(t.substring(at + 1).trim()))
                    }
                    var valid = bad == null
                    var connVal: Int? = null
                    if (connections.isNotBlank()) {
                        connVal = connections.trim().toIntOrNull()
                        if (connVal == null || connVal < 1 || connVal > 64) valid = false
                    }
                    if (!valid) {
                        error =
                            if (bad != null) {
                                badHeaderText.replace("{line}", bad.orEmpty())
                            } else {
                                badConnectionsText
                            }
                    } else {
                        val p = JSONObject()
                        p.put("description", description)
                        p.put("referer", if (referer.isBlank()) JSONObject.NULL else referer.trim())
                        p.put("user_agent", if (userAgent.isBlank()) JSONObject.NULL else userAgent.trim())
                        p.put("proxy", if (directProxy) "" else if (proxy.isBlank()) JSONObject.NULL else proxy.trim())
                        p.put("connections", if (connections.isBlank()) JSONObject.NULL else connVal)
                        p.put("headers", list)
                        if (loginChanged) {
                            p.put("login", if (user.isBlank()) JSONObject.NULL else JSONArray().put(user.trim()).put(password))
                        }
                        if (folder.isNotBlank()) p.put("move_to", folder.trim())
                        onSave(p)
                    }
                },
            ) { Text(tr("Save")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SignInDialog(item: MdmDownload, initialUser: String, onDismiss: () -> Unit, onSignIn: (String, String) -> Unit) {
    var user by remember(item.id) { mutableStateOf(initialUser) }
    var password by remember(item.id) { mutableStateOf("") }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = R.drawable.glyph_lock,
                title = tr("Sign in"),
                subtitle = tr("The server asks for a user name and password."),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MdmTextField(
                    value = user,
                    onValueChange = { user = it },
                    label = tr("User name"),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = tr("Password"),
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            MdmPrimaryButton(enabled = user.isNotBlank(), onClick = { onSignIn(user, password) }) { Text(tr("Retry")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddLinkDialog(
    queues: List<String>,
    categories: List<Pair<String, String>> = emptyList(),
    initialUrl: String = "",
    initialDir: String = "",
    onPickFolder: (String, (String?) -> Unit) -> Unit = { _, _ -> },
    onSubmit: (JSONObject) -> JSONObject,
    onDismiss: () -> Unit,
) {
    var url by remember(initialUrl) { mutableStateOf(initialUrl) }
    var name by remember { mutableStateOf("") }
    var later by remember { mutableStateOf(false) }
    var queue by remember { mutableStateOf<String?>(null) }
    var dir by remember(initialDir) { mutableStateOf(initialDir) }
    var category by remember { mutableStateOf<String?>(null) }
    var checksum by remember { mutableStateOf("") }
    var pageFiles by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var duplicate by remember { mutableStateOf<JSONObject?>(null) }
    var moreOpen by remember { mutableStateOf(false) }
    val chevronRotation by
        animateFloatAsState(
            targetValue = if (moreOpen) 90f else 0f,
            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "moreChevron",
        )
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val enterLinkText = tr("Enter a link")
    fun send(dup: String? = null) {
        val link = url.trim()
        if (link.isEmpty()) {
            error = enterLinkText
            return
        }
        val patch = JSONObject().put("url", link).put("later", later).put("duplicate", dup ?: "ask")
        if (name.isNotBlank()) patch.put("name", name.trim())
        if (dir.isNotBlank()) patch.put("dir", dir.trim())
        if (!category.isNullOrBlank()) patch.put("category", category)
        if (checksum.isNotBlank()) patch.put("checksum", checksum.trim())
        if (later && queue != null) patch.put("queue", queue)
        if (pageFiles) patch.put("page_files", true)
        val answer = onSubmit(patch)
        val err = answer.optString("error")
        if (err.isNotEmpty()) {
            error = err
            return
        }
        error = null
        if (answer.has("duplicate")) {
            duplicate = answer
        } else {
            onDismiss()
        }
    }
    fun pasteLink() {
        val cm = context.getSystemService(ClipboardManager::class.java)
        val text = cm?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        val link = Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""").find(text)?.value?.trimEnd('.', ',', ';', ')', ']')
        if (link != null) {
            url = link
            error = null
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
                    .mdmCornerShapes(colors.surfaceContainerLow)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
                    .animateContentSize(animationSpec = tween(200, easing = MdmEaseOut)),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            MdmSheetHeader(
                icon = R.drawable.glyph_link,
                title = tr("Add link"),
                onClose = onDismiss,
            )
            MdmTextField(
                value = url,
                onValueChange = {
                    url = it
                    if (error != null) error = null
                },
                label = tr("Link"),
                leadingIcon = {
                    Icon(
                        painterResource(R.drawable.glyph_link),
                        contentDescription = null,
                    )
                },
                trailingIcon = {
                    val haptics = LocalHapticFeedback.current
                    val pasteInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            pasteLink()
                        },
                        modifier = Modifier.mdmPressBounce(pasteInteraction, pressedScale = 0.88f),
                        interactionSource = pasteInteraction,
                    ) {
                        Icon(
                            painterResource(M3eR.drawable.glyph_paste),
                            contentDescription = tr("Paste"),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                },
                singleLine = true,
                isError = error != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            painterResource(M3eR.drawable.glyph_warn),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            MdmTextField(
                value = name,
                onValueChange = { name = it },
                label = tr("File name"),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            MdmPickerField(
                icon = M3eR.drawable.glyph_folder,
                label = tr("Save to"),
                value = dir,
                placeholder = tr("Default folder"),
                onClick = { onPickFolder(dir) { picked -> if (!picked.isNullOrBlank()) dir = picked } },
            )
            if (categories.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MdmSectionLabel(tr("Category"))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MdmChip(label = tr("By kind"), selected = category == null, onClick = { category = null })
                        categories.forEach { (key, label) ->
                            MdmChip(label = label, selected = category == key, onClick = { category = key })
                        }
                    }
                }
            }
            MdmClickSurface(
                onClick = { moreOpen = !moreOpen },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainerHigh,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_sliders),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        tr("More options"),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painterResource(M3eR.drawable.glyph_chevron),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp).graphicsLayer { rotationZ = chevronRotation },
                    )
                }
            }
            AnimatedVisibility(
                visible = moreOpen,
                enter = MdmRevealEnter,
                exit = MdmRevealExit,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf(false to tr("Start now"), true to tr("Download later")).forEach { (value, label) ->
                            MdmChip(label = label, selected = later == value, onClick = { later = value })
                        }
                    }
                    if (later && queues.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            MdmSectionLabel(tr("Queue"))
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                queues.forEach { q ->
                                    val selected = (queue ?: queues.first()) == q
                                    MdmChip(
                                        label = q,
                                        selected = selected,
                                        onClick = { queue = q },
                                        selectedContainer = colors.primaryContainer,
                                        selectedContent = colors.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                    MdmTextField(
                        value = checksum,
                        onValueChange = { checksum = it },
                        label = tr("Checksum"),
                        leadingIcon = {
                            Icon(
                                painterResource(M3eR.drawable.glyph_check),
                                contentDescription = null,
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    MdmClickSurface(
                        onClick = { pageFiles = !pageFiles },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (pageFiles) colors.secondaryContainer else colors.surfaceContainerHigh,
                        contentColor = if (pageFiles) colors.onSecondaryContainer else colors.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_globe),
                                contentDescription = null,
                                tint = if (pageFiles) colors.primary else colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                tr("Add the page's files instead of the page"),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f),
                            )
                            MdmSwitch(checked = pageFiles, onCheckedChange = null)
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MdmOutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    tall = true,
                ) { Text(tr("Cancel"), style = MaterialTheme.typography.labelLargeEmphasized) }
                MdmPrimaryButton(
                    onClick = { send() },
                    modifier = Modifier.weight(1f),
                    tall = true,
                ) { Text(tr("Add"), style = MaterialTheme.typography.labelLargeEmphasized) }
            }
        }
    }
    duplicate?.let { d ->
        MdmDialog(
            onDismissRequest = { duplicate = null },
            title = {
                MdmDialogHeader(
                    icon = R.drawable.glyph_link,
                    title = tr("Already in your list"),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        tr("This address is already in the list of downloads:"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            val dupName = d.optString("name")
                            val dupUrl = d.optString("url")
                            if (dupName.isNotBlank()) {
                                Text(
                                    dupName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (dupUrl.isNotBlank()) {
                                Text(
                                    dupUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    listOf(
                        Triple("add", tr("Download it again with a new name"), tr("The new file gets a number: name (1)")),
                        Triple("overwrite", tr("Download it again over the file"), tr("The file that's there is replaced")),
                        Triple("skip", tr("Use the one in the list"), tr("Opens it if it's finished, resumes it if not")),
                    ).forEach { (choice, label, supporting) ->
                        MdmClickSurface(
                            onClick = {
                                duplicate = null
                                send(choice)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = colors.surfaceContainerHigh,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(label, style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
                                    Text(supporting, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                }
                                Icon(
                                    painterResource(M3eR.drawable.glyph_chevron),
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { MdmTextButton(onClick = { duplicate = null }) { Text(tr("Cancel")) } },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MoveRenameDialog(
    items: List<MdmDownload>,
    onPickFolder: (String, (String?) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (String?, String?) -> Unit,
) {
    val single = items.size == 1
    val firstDir = items.firstOrNull()?.path?.substringBeforeLast('/', "") ?: ""
    var name by remember { mutableStateOf(if (single) items[0].name else "") }
    var dir by remember { mutableStateOf(firstDir) }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_folder,
                title =
                    if (single) {
                        tr("Move/Rename")
                    } else {
                        tr("Move {n} downloads").replace("{n}", items.size.toString())
                    },
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (single) {
                    MdmTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = tr("File name"),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                MdmPickerField(
                    icon = M3eR.drawable.glyph_folder,
                    label = tr("Folder"),
                    value = dir,
                    placeholder = tr("Choose a folder"),
                    onClick = { onPickFolder(dir) { picked -> if (picked != null) dir = picked } },
                )
            }
        },
        confirmButton = {
            MdmPrimaryButton(
                enabled = if (single) name.isNotBlank() else dir.isNotBlank(),
                onClick = {
                    val nextName = if (single) name.trim().takeIf { it != items[0].name } else null
                    val nextDir = dir.trim().takeIf { it.isNotBlank() && it != firstDir }
                    if (nextName == null && nextDir == null) {
                        onDismiss()
                    } else {
                        onConfirm(nextName, nextDir)
                    }
                },
            ) { Text(tr("Move")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}


private fun fmtTimeLeft(seconds: Long): String =
    when {
        seconds >= 3600 -> "${seconds / 3600} h left"
        seconds >= 60 -> "${seconds / 60} min left"
        else -> "$seconds s left"
    }

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TorrentSheet(
    json: JSONObject?,
    onDismiss: () -> Unit,
    onPatch: (String, String?) -> Unit,
    onCopy: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableStateOf(0) }
    var shareOpen by remember { mutableStateOf(false) }
    var peersOpen by remember { mutableStateOf(false) }
    var trackersOpen by remember { mutableStateOf(false) }
    var editTracker by remember { mutableStateOf<String?>(null) }
    var filesWanted by remember { mutableStateOf<Map<Int, Boolean>>(emptyMap()) }
    var priorityFile by remember { mutableStateOf<JSONObject?>(null) }
    var renameFile by remember { mutableStateOf<JSONObject?>(null) }
    var uploadLimitOpen by remember { mutableStateOf(false) }
    LaunchedEffect(json) {
        val files = json?.optJSONArray("files") ?: JSONArray()
        val map = HashMap<Int, Boolean>()
        for (i in 0 until files.length()) {
            val f = files.optJSONObject(i) ?: continue
            map[f.optInt("index")] = f.optBoolean("wanted")
        }
        filesWanted = map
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
                    .mdmCornerShapes(colors.surfaceContainerLow)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MdmSheetHeader(
                icon = M3eR.drawable.glyph_file_torrent,
                title = tr("Torrent"),
                onClose = onDismiss,
            )
            if (json == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainer,
                ) {
                    Text(
                        tr("Loading…"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                return@Column
            }
            val name = json.optString("name")
            if (name.isNotBlank()) {
                Text(
                    name,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(tr("General"), tr("Files"), tr("Peers"), tr("Trackers")).forEachIndexed { i, label ->
                    MdmChip(
                        label = label,
                        selected = tab == i,
                        onClick = { tab = i },
                        selectedContainer = colors.primaryContainer,
                        selectedContent = colors.onPrimaryContainer,
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val stats = json.optJSONObject("stats")
                when (tab) {
                    0 -> {
                        val done = stats?.optLong("done") ?: json.optLong("downloaded")
                        val total = stats?.optLong("total") ?: json.optLong("size")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(tr("Downloaded"), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        Text(
                                            "${MdmFormats.bytes(done)} / ${MdmFormats.bytes(total)}",
                                            style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                                            color = colors.onSurface,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(tr("Status"), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        Text(
                                            json.optString("status"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (stats != null) {
                                    Text(
                                        "↓ ${MdmFormats.rate(stats.optLong("down_speed"))} · ↑ ${MdmFormats.rate(stats.optLong("up_speed"))}",
                                        style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                                        color = colors.onSurface,
                                    )
                                    Text(
                                        tr("{n} connected, {m} known")
                                            .replace("{n}", stats.optInt("peers_live").toString())
                                            .replace("{m}", stats.optInt("peers_seen").toString()),
                                        style = MaterialTheme.typography.bodySmall.mdmTnum(),
                                        color = colors.onSurfaceVariant,
                                    )
                                    if (!stats.isNull("error") && stats.optString("error").isNotBlank()) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                painterResource(M3eR.drawable.glyph_warn),
                                                contentDescription = null,
                                                tint = colors.error,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Text(
                                                stats.optString("error"),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.error,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        val uploaded = json.optLong("uploaded")
                        val downloaded = json.optLong("downloaded")
                        val ul = json.optLong("upload_limit")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PropGridRow(
                                    tr("Uploaded") to MdmFormats.bytes(uploaded),
                                    tr("Ratio") to
                                        if (downloaded > 0) {
                                            MdmFormats.decimal(uploaded.toDouble() / downloaded.toDouble(), 2)
                                        } else {
                                            "—"
                                        },
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(tr("Upload limit"), style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        Text(
                                            if (ul > 0) MdmFormats.rate(ul) else tr("none"),
                                            style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                                            color = colors.onSurface,
                                        )
                                    }
                                    MdmOutlinedButton(onClick = { uploadLimitOpen = true }) { Text(tr("Limit")) }
                                }
                            }
                        }
                        val pieces = json.optJSONArray("pieces")
                        if (pieces != null && pieces.length() > 0) {
                            val total = pieces.length()
                            var done = 0
                            for (i in 0 until total) if (pieces.optBoolean(i)) done++
                            val pl = json.optLong("piece_length")
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(28.dp),
                                color = colors.surfaceContainer,
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            tr("Pieces"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(
                                            "$done / $total",
                                            style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                                            color = colors.onSurface,
                                        )
                                    }
                                    LinearWavyProgressIndicator(
                                        progress = { if (total > 0) done.toFloat() / total.toFloat() else 0f },
                                        modifier = Modifier.fillMaxWidth(),
                                        color = colors.primary,
                                        trackColor = colors.surfaceContainerHighest,
                                    )
                                    if (pl > 0) {
                                        Text(
                                            tr("{size} each").replace("{size}", MdmFormats.bytes(pl)),
                                            style = MaterialTheme.typography.bodySmall.mdmTnum(),
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainer,
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                PropRow(tr("Path"), json.optString("path"))
                                PropRow(tr("Info hash"), json.optString("hash"))
                            }
                        }
                    }
                    1 -> {
                        val files = json.optJSONArray("files") ?: JSONArray()
                        if (files.length() == 0) {
                            Text(
                                tr("Shown while the torrent is downloading."),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        for (i in 0 until files.length()) {
                            val f = files.optJSONObject(i) ?: continue
                            val idx = f.optInt("index")
                            val on = filesWanted[idx] ?: f.optBoolean("wanted")
                            val priority = f.optInt("priority")
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceContainer,
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                f.optString("path"),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                "${MdmFormats.bytes(f.optLong("size"))} · ${MdmFormats.percent(f.optLong("done"), f.optLong("size"))}",
                                                style = MaterialTheme.typography.bodySmall.mdmTnum(),
                                                color = colors.onSurfaceVariant,
                                            )
                                        }
                                        MdmSwitch(
                                            checked = on,
                                            onCheckedChange = { filesWanted = filesWanted + (idx to it) },
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        MdmChip(
                                            label =
                                                when (priority) {
                                                    1 -> tr("High")
                                                    2 -> tr("Max")
                                                    else -> tr("Normal")
                                                },
                                            selected = priority > 0,
                                            onClick = { priorityFile = f },
                                            selectedContainer = colors.primaryContainer,
                                            selectedContent = colors.onPrimaryContainer,
                                        )
                                        MdmChip(
                                            label = tr("Rename"),
                                            selected = false,
                                            onClick = { renameFile = f },
                                        )
                                    }
                                }
                            }
                        }
                        if (files.length() > 0) {
                            MdmPrimaryButton(
                                onClick = {
                                    val arr = JSONArray()
                                    for (i in 0 until files.length()) {
                                        val f = files.optJSONObject(i) ?: continue
                                        val idx = f.optInt("index")
                                        val on = filesWanted[idx] ?: f.optBoolean("wanted")
                                        if (on) arr.put(idx)
                                    }
                                    onPatch("torrent_choose_files", JSONObject().put("files", arr).toString())
                                },
                                modifier = Modifier.fillMaxWidth(),
                                tall = true,
                            ) { Text(tr("Apply chosen files"), style = MaterialTheme.typography.labelLargeEmphasized) }
                        }
                    }
                    2 -> {
                        val peers = json.optJSONArray("peers") ?: JSONArray()
                        if (peers.length() == 0) {
                            Text(
                                tr("No peers yet"),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        for (i in 0 until peers.length()) {
                            val p = peers.optJSONObject(i) ?: continue
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceContainer,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            p.optString("addr"),
                                            style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            "${p.optString("client")} · ↓ ${MdmFormats.bytes(p.optLong("fetched"))} · ↑ ${MdmFormats.bytes(p.optLong("uploaded"))}",
                                            style = MaterialTheme.typography.bodySmall.mdmTnum(),
                                            color = colors.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    MdmTextButton(
                                        onClick = {
                                            onPatch("torrent_ban_peer", JSONObject().put("addr", p.optString("addr")).toString())
                                        },
                                    ) { Text(tr("Ban")) }
                                }
                            }
                        }
                        MdmOutlinedButton(
                            onClick = { peersOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(tr("Add peers")) }
                    }
                    else -> {
                        val trackers = json.optJSONArray("trackers") ?: JSONArray()
                        if (trackers.length() == 0) {
                            Text(
                                tr("None: peers come from the DHT and other peers"),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                        }
                        for (i in 0 until trackers.length()) {
                            val url = trackers.optString(i)
                            MdmClickSurface(
                                onClick = { editTracker = url },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceContainer,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Text(
                                        url,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        painterResource(M3eR.drawable.glyph_chevron),
                                        contentDescription = null,
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                        MdmOutlinedButton(
                            onClick = { trackersOpen = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) { Text(tr("Add trackers")) }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MdmChip(label = tr("Recheck"), selected = false, onClick = { onPatch("torrent_recheck", null) })
                MdmChip(label = tr("Reannounce"), selected = false, onClick = { onPatch("torrent_reannounce", null) })
                MdmChip(label = tr("Share limits"), selected = false, onClick = { shareOpen = true })
                if (json.optBoolean("finished")) {
                    if (json.optBoolean("sharing")) {
                        MdmChip(label = tr("Stop sharing"), selected = false, onClick = { onPatch("torrent_share_stop", null) })
                    } else {
                        MdmChip(label = tr("Start sharing"), selected = false, onClick = { onPatch("torrent_share_start", null) })
                    }
                }
                MdmChip(label = tr("Copy magnet"), selected = false, onClick = { onCopy(json.optString("magnet")) })
            }
        }
    }
    priorityFile?.let { f ->
        val files = json?.optJSONArray("files") ?: JSONArray()
        val currentPriority = f.optInt("priority")
        MdmDialog(
            onDismissRequest = { priorityFile = null },
            title = {
                MdmDialogHeader(
                    icon = M3eR.drawable.glyph_sliders,
                    title = tr("File priority"),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to tr("Normal"), 1 to tr("High"), 2 to tr("Maximum")).forEach { (level, label) ->
                        val selected = currentPriority == level
                        MdmClickSurface(
                            onClick = {
                                val levels = JSONArray()
                                for (i in 0 until files.length()) {
                                    val row = files.optJSONObject(i) ?: continue
                                    val idx = row.optInt("index")
                                    while (levels.length() <= idx) levels.put(0)
                                    levels.put(idx, if (idx == f.optInt("index")) level else row.optInt("priority"))
                                }
                                onPatch("torrent_priorities", JSONObject().put("levels", levels).toString())
                                priorityFile = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                            contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                if (selected) {
                                    Icon(
                                        painterResource(M3eR.drawable.glyph_check),
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { MdmTextButton(onClick = { priorityFile = null }) { Text(tr("Cancel")) } },
        )
    }
    renameFile?.let { f ->
        val path = f.optString("path")
        val parts = path.split("/")
        var depth by remember(f) { mutableStateOf((parts.size - 1).coerceAtLeast(0)) }
        var name by remember(f) { mutableStateOf(parts.lastOrNull() ?: path) }
        MdmDialog(
            onDismissRequest = { renameFile = null },
            title = {
                MdmDialogHeader(
                    icon = M3eR.drawable.glyph_file_doc,
                    title = tr("Rename file"),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (parts.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            parts.forEachIndexed { i, part ->
                                MdmChip(
                                    label = part,
                                    selected = depth == i,
                                    onClick = { depth = i; name = part },
                                )
                            }
                        }
                    }
                    MdmTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = tr("File name"),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                MdmPrimaryButton(
                    enabled = name.isNotBlank(),
                    onClick = {
                        onPatch(
                            "torrent_rename_file",
                            JSONObject()
                                .put("index", f.optInt("index"))
                                .put("depth", depth)
                                .put("name", name.trim())
                                .toString(),
                        )
                        renameFile = null
                    },
                ) { Text(tr("Rename")) }
            },
            dismissButton = { MdmTextButton(onClick = { renameFile = null }) { Text(tr("Cancel")) } },
        )
    }
    if (uploadLimitOpen) {
        val cur = json?.optLong("upload_limit") ?: 0L
        var text by remember(cur) { mutableStateOf(if (cur > 0) (cur / 1024).toString() else "") }
        MdmDialog(
            onDismissRequest = { uploadLimitOpen = false },
            title = {
                MdmDialogHeader(
                    icon = R.drawable.glyph_up,
                    title = tr("Upload limit"),
                )
            },
            text = {
                MdmTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit) },
                    label = tr("KB/s (empty: none)"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                MdmPrimaryButton(
                    onClick = {
                        val kb = text.toIntOrNull()
                        val limit = if (kb != null && kb > 0) kb.toLong() * 1024L else null
                        onPatch("torrent_upload_limit", JSONObject().put("limit", limit ?: JSONObject.NULL).toString())
                        uploadLimitOpen = false
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = { MdmTextButton(onClick = { uploadLimitOpen = false }) { Text(tr("Cancel")) } },
        )
    }
    if (shareOpen) {
        TorrentShareDialog(
            initial = json?.optJSONObject("share"),
            onDismiss = { shareOpen = false },
            onSave = { share ->
                onPatch("torrent_share_limits", share?.toString() ?: "null")
                shareOpen = false
            },
        )
    }
    if (peersOpen) {
        AddLinesDialog(
            title = tr("Add peers"),
            hint = tr("address:port, one per line"),
            onDismiss = { peersOpen = false },
            onSave = { lines ->
                val arr = JSONArray()
                lines.forEach { arr.put(it) }
                onPatch("torrent_add_peers", JSONObject().put("peers", arr).toString())
                peersOpen = false
            },
        )
    }
    if (trackersOpen) {
        AddLinesDialog(
            title = tr("Add trackers"),
            hint = tr("tracker address, one per line"),
            onDismiss = { trackersOpen = false },
            onSave = { lines ->
                val arr = JSONArray()
                lines.forEach { arr.put(it) }
                onPatch("torrent_add_trackers", JSONObject().put("urls", arr).toString())
                trackersOpen = false
            },
        )
    }
    editTracker?.let { from ->
        var text by remember(from) { mutableStateOf(from) }
        MdmDialog(
            onDismissRequest = { editTracker = null },
            title = {
                MdmDialogHeader(
                    icon = R.drawable.glyph_link,
                    title = tr("Edit tracker"),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MdmTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = tr("Tracker address"),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        tr("Empty removes the tracker"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                MdmPrimaryButton(
                    onClick = {
                        val to = JSONArray()
                        if (text.isNotBlank()) to.put(text.trim())
                        onPatch("torrent_edit_tracker", JSONObject().put("from", from).put("to", to).toString())
                        editTracker = null
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = { MdmTextButton(onClick = { editTracker = null }) { Text(tr("Cancel")) } },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TorrentShareDialog(initial: JSONObject?, onDismiss: () -> Unit, onSave: (JSONObject?) -> Unit) {
    fun value(key: String): String =
        if (initial != null && initial.has(key) && !initial.isNull(key)) initial.optInt(key).takeIf { it > 0 }?.toString().orEmpty() else ""
    var ratio by remember {
        mutableStateOf(
            if (initial != null && initial.has("ratio") && !initial.isNull("ratio") && initial.optInt("ratio") > 0) {
                MdmFormats.decimal(initial.optInt("ratio") / 100.0, 2)
            } else {
                ""
            },
        )
    }
    var minutes by remember { mutableStateOf(value("minutes")) }
    var idle by remember { mutableStateOf(value("idle_minutes")) }
    var then by remember {
        mutableStateOf(
            initial?.optString("then")?.takeIf { it in listOf("Stop", "Remove", "RemoveWithFiles") } ?: "Stop",
        )
    }
    val colors = MaterialTheme.colorScheme
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_clock,
                title = tr("Share limits"),
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MdmTextField(
                    value = ratio,
                    onValueChange = { ratio = it },
                    label = tr("Share ratio (e.g. 1.50)"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = minutes,
                    onValueChange = { minutes = it.filter(Char::isDigit) },
                    label = tr("Minutes sharing"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmTextField(
                    value = idle,
                    onValueChange = { idle = it.filter(Char::isDigit) },
                    label = tr("Minutes idle"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                MdmSectionLabel(tr("When a limit is reached"))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "Stop" to tr("Stop sharing"),
                        "Remove" to tr("Remove from list"),
                        "RemoveWithFiles" to tr("Remove with files"),
                    ).forEach { (key, label) ->
                        MdmChip(label = label, selected = then == key, onClick = { then = key })
                    }
                }
            }
        },
        confirmButton = {
            MdmPrimaryButton(
                onClick = {
                    val obj = JSONObject()
                    ratio.replace(',', '.').toDoubleOrNull()?.let { if (it > 0) obj.put("ratio", Math.round(it * 100).toInt()) }
                    minutes.toIntOrNull()?.let { if (it > 0) obj.put("minutes", it) }
                    idle.toIntOrNull()?.let { if (it > 0) obj.put("idle_minutes", it) }
                    if (then != "Stop") obj.put("then", then)
                    onSave(obj.takeIf { it.length() > 0 })
                },
            ) { Text(tr("Save")) }
        },
        dismissButton = {
            MdmTextButton(onClick = { onSave(null) }) { Text(tr("Use Torrent settings")) }
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddLinesDialog(title: String, hint: String, onDismiss: () -> Unit, onSave: (List<String>) -> Unit) {
    var text by remember { mutableStateOf("") }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_add,
                title = title,
            )
        },
        text = {
            MdmTextField(
                value = text,
                onValueChange = { text = it },
                label = hint,
                singleLine = false,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            MdmPrimaryButton(
                enabled = text.lines().any { it.isNotBlank() },
                onClick = { onSave(text.lines().map { it.trim() }.filter { it.isNotEmpty() }) },
            ) { Text(tr("Add")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VideoDownloadDialog(
    request: JSONObject,
    onDismiss: () -> Unit,
    onAdded: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val page = request.optString("page")
    val stream = request.optString("stream").takeIf { it.isNotBlank() && it != "null" }
    val title = request.optString("title").takeIf { it.isNotBlank() }
    var answer by remember { mutableStateOf<JSONObject?>(null) }
    var token by remember { mutableStateOf<String?>(null) }
    var picked by remember { mutableStateOf(0) }
    var sub by remember { mutableStateOf<String?>(null) }
    var subAuto by remember { mutableStateOf(false) }
    var subsOnly by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val lookingUpText = tr("Looking up the video…")
    val couldNotLookUpText = tr("The video couldn't be looked up.")
    val notFoundText = tr("The video wasn't found")
    val couldNotStartText = tr("The video couldn't be started")
    val videoFallbackTitle = tr("Video")
    LaunchedEffect(page, stream) {
        val cmd = JSONObject()
        val lookup = JSONObject().put("address", stream ?: page)
        if (title != null) lookup.put("title", title)
        cmd.put("video_lookup", lookup)
        if (page.isNotBlank()) {
            cmd.put("referer", page)
            cmd.put("page_url", page)
        }
        request.optString("cookies").takeIf { it.isNotBlank() && it != "null" }?.let { cmd.put("cookies", it) }
        request.optString("user_agent").takeIf { it.isNotBlank() && it != "null" }?.let { cmd.put("user_agent", it) }
        if (request.optBoolean("private")) cmd.put("private", true)
        var res = runCatching { JSONObject(UiEngine.ask(cmd.toString())) }.getOrNull()
        answer = res
        var loops = 0
        while (res != null && res.optString("state") == "pending" && loops++ < 120) {
            token = res.optString("token").takeIf { it.isNotBlank() }
            delay(800)
            val tok = token ?: break
            res = runCatching { JSONObject(UiEngine.ask(JSONObject().put("video_poll", tok).toString())) }.getOrNull()
            answer = res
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
                    .mdmCornerShapes(colors.surfaceContainerLow)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MdmSheetHeader(
                icon = M3eR.drawable.glyph_video,
                title = tr("Download video"),
                onClose = onDismiss,
            )
            val a = answer
            val state = a?.optString("state").orEmpty()
            if (a == null || state == "pending" || state == "busy") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainer,
                ) {
                    Text(
                        lookingUpText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                }
                return@Column
            }
            if (state == "failed" || state == "use-window" || state == "gone" || state == "list" || state == "off") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_warn),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                a.optString("message").ifBlank { a.optString("reason").ifBlank { couldNotLookUpText } },
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        a.optJSONObject("notice")?.let { n ->
                            val nt = n.optString("text")
                            if (nt.isNotBlank()) Text(nt, style = MaterialTheme.typography.bodySmall)
                            val link = n.optString("link")
                            val url = n.optString("url")
                            if (link.isNotBlank() && url.isNotBlank()) Text("$link: $url", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                return@Column
            }
            val name = a.optString("title").ifBlank { title ?: videoFallbackTitle }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainer,
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        name,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    a.optJSONObject("notice")?.let { n ->
                        val nt = n.optString("text")
                        if (nt.isNotBlank()) Text(nt, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        val link = n.optString("link")
                        val url = n.optString("url")
                        if (link.isNotBlank() && url.isNotBlank()) {
                            Text("$link: $url", style = MaterialTheme.typography.bodySmall, color = colors.primary)
                        }
                    }
                }
            }
            val choices = a.optJSONArray("choices") ?: JSONArray()
            if (picked >= choices.length()) picked = 0
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (i in 0 until choices.length()) {
                    val c = choices.optJSONObject(i) ?: continue
                    val label = c.optString("label")
                    val size = if (c.isNull("size")) "" else " · ${MdmFormats.bytes(c.optLong("size"))}"
                    val selected = !subsOnly && picked == i
                    MdmClickSurface(
                        onClick = {
                            picked = i
                            subsOnly = false
                            if (subAuto) {
                                sub = null
                                subAuto = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                label + size,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            if (selected) {
                                Icon(
                                    painterResource(M3eR.drawable.glyph_check),
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
                // #2731: saves the subtitles alone, no video, with a language picked at once
                // when none was chosen (the engine's pick, mirrored in defaultSub).
                if (a.optBoolean("subs_only")) {
                    MdmClickSurface(
                        onClick = {
                            subsOnly = true
                            if (sub == null) {
                                sub = defaultSub(a.optJSONArray("subtitles"), a.optString("default_sub").takeUnless { it == "null" }.orEmpty())
                                subAuto = sub != null
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = if (subsOnly) colors.secondaryContainer else colors.surfaceContainerHigh,
                        contentColor = if (subsOnly) colors.onSecondaryContainer else colors.onSurface,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                tr("Subtitles only"),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            if (subsOnly) {
                                Icon(
                                    painterResource(M3eR.drawable.glyph_check),
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
            val subtitles = a.optJSONArray("subtitles") ?: JSONArray()
            if (subtitles.length() > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MdmSectionLabel(tr("Subtitles"))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MdmChip(
                            label = tr("None"),
                            selected = !subsOnly && sub == null,
                            onClick = {
                                sub = null
                                subAuto = false
                                subsOnly = false
                            },
                        )
                        for (i in 0 until subtitles.length()) {
                            val s = subtitles.optJSONObject(i) ?: continue
                            val code = s.optString("code")
                            MdmChip(
                                label = s.optString("label").ifBlank { code },
                                selected = sub == code,
                                onClick = {
                                    sub = code
                                    subAuto = false
                                },
                            )
                        }
                    }
                }
            }
            message?.let {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            painterResource(M3eR.drawable.glyph_warn),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            MdmPrimaryButton(
                onClick = {
                    val tok = a.optString("token").ifBlank { token.orEmpty() }
                    if (tok.isBlank()) {
                        message = notFoundText
                    } else {
                        val pick = JSONObject().put("token", tok)
                        if (subsOnly) {
                            // SUBS_ONLY_CHOICE (crates/ipc): names no quality; subs_only picks Subtitles only.
                            pick.put("choice", 1 shl 20)
                            pick.put("subs_only", true)
                        } else {
                            pick.put("choice", picked)
                        }
                        if (sub != null) pick.put("sub_lang", sub)
                        val cmd = JSONObject().put("video_pick", pick).put("silent", true)
                        if (request.optBoolean("private")) cmd.put("private", true)
                        val out = runCatching { JSONObject(UiEngine.ask(cmd.toString())) }.getOrNull()
                        val st = out?.optString("state").orEmpty()
                        if (st == "started" || st == "queued" || st == "sent") {
                            onAdded()
                        } else if (out != null && out.has("error")) {
                            message = out.optString("error")
                        } else if (state == "ready") {
                            onAdded()
                        } else {
                            message = couldNotStartText
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                tall = true,
            ) { Text(tr("Download"), style = MaterialTheme.typography.labelLargeEmphasized) }
        }
    }
}


/**
 * The subtitle "Subtitles only" starts with: the saved choice when the video has it
 * ([default_sub]), else MDM's language, else the first listed.
 */
private fun defaultSub(subs: JSONArray?, preferred: String): String? {
    if (subs == null) return null
    val want = MdmStrings.locale.language.lowercase()
    fun base(c: String) = c.substringBefore('-').substringBefore('_').lowercase()
    var first: String? = null
    var autoMatch: String? = null
    for (i in 0 until subs.length()) {
        val s = subs.optJSONObject(i) ?: continue
        val code = s.optString("code")
        if (code.isEmpty()) continue
        if (first == null) first = code
        if (preferred.isNotEmpty() && code.equals(preferred, ignoreCase = true)) return code
        val hit = want.isNotEmpty() && (code.equals(want, ignoreCase = true) || base(code) == base(want))
        if (hit && !s.optBoolean("automatic")) return code
        if (hit && autoMatch == null) autoMatch = code
    }
    return autoMatch ?: first
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChecksumDialog(item: MdmDownload, onDismiss: () -> Unit, onExpectedSaved: (String, Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var expected by remember(item.id) { mutableStateOf("") }
    var result by remember(item.id) { mutableStateOf<String?>(null) }
    var busy by remember(item.id) { mutableStateOf(false) }
    var success by remember(item.id) { mutableStateOf(false) }
    var showInfo by remember(item.id) { mutableStateOf(false) }
    val matchesText = tr("Matches ({algo})")
    val mismatchText = tr("Does NOT match. The file's {algo} is {got}")
    val unreadableText = tr("The file couldn't be read")
    val savedText = tr("Saved: checked when the download ends")
    val notChecksumText = tr("Not a checksum this can read")
    val verifyText = tr("Verify")
    val checkingText = tr("Checking…")
    LaunchedEffect(item.id) {
        val ans = UiEngine.ask(JSONObject().put("query", "ui_download").put("ids", JSONArray().put(item.id)).toString())
        val o = runCatching { JSONObject(ans) }.getOrNull()
        val savedChecksum =
            if (o != null && o.has("checksum") && !o.isNull("checksum")) o.optString("checksum") else ""
        if (savedChecksum.isNotBlank()) expected = savedChecksum
    }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_check,
                title = tr("Verify checksum"),
                trailing = {
                    val haptics = LocalHapticFeedback.current
                    val infoInteraction = remember { MutableInteractionSource() }
                    IconButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            showInfo = !showInfo
                        },
                        modifier = Modifier.mdmPressBounce(infoInteraction, pressedScale = 0.88f),
                        interactionSource = infoInteraction,
                    ) {
                        Icon(
                            painterResource(M3eR.drawable.glyph_info),
                            contentDescription = tr("Help"),
                        )
                    }
                },
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AnimatedVisibility(
                    visible = showInfo,
                    enter = MdmRevealEnter,
                    exit = MdmRevealExit,
                ) {
                    Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainerHigh) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_info),
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                tr("Paste the checksum the site publishes (MD5, SHA-1, SHA-256, SHA-512 or CRC32). If it doesn't name the algorithm, its length tells it."),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
                MdmTextField(
                    value = expected,
                    onValueChange = { expected = it; result = null; success = false },
                    label = tr("Checksum"),
                    leadingIcon = {
                        Icon(
                            painterResource(M3eR.drawable.glyph_check),
                            contentDescription = null,
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                result?.let {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (success) colors.primaryContainer else colors.errorContainer,
                        contentColor = if (success) colors.onPrimaryContainer else colors.onErrorContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                painterResource(if (success) M3eR.drawable.glyph_check else M3eR.drawable.glyph_warn),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (item.path.isNotBlank() && item.status == MdmDownloadStatus.Done) {
                    Surface(shape = RoundedCornerShape(16.dp), color = colors.surfaceContainerHigh) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                painterResource(M3eR.drawable.glyph_file_doc),
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                tr("File: {path}").replace("{path}", item.path),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    Text(
                        tr("The file isn't finished; the checksum is kept for when it ends."),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            MdmPrimaryButton(
                enabled = expected.isNotBlank() && !busy,
                onClick = {
                    val parsed = parseChecksum(expected.trim())
                    if (parsed == null) {
                        success = false
                        result = notChecksumText
                    } else {
                        val (algo, want) = parsed
                        if (item.status != MdmDownloadStatus.Done) {
                            onExpectedSaved(expected.trim(), item.id)
                            success = true
                            result = savedText
                        } else {
                            busy = true
                            Thread {
                                val got = runCatching { digestFile(item.path, algo) }.getOrNull()
                                Handler(Looper.getMainLooper()).post {
                                    busy = false
                                    if (got == null) {
                                        success = false
                                        result = unreadableText
                                    } else if (got.equals(want, ignoreCase = true)) {
                                        success = true
                                        result = matchesText.replace("{algo}", algo)
                                        onExpectedSaved(expected.trim(), item.id)
                                    } else {
                                        success = false
                                        result = mismatchText.replace("{algo}", algo).replace("{got}", got)
                                    }
                                }
                            }.start()
                        }
                    }
                },
            ) { Text(if (busy) checkingText else verifyText) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Close")) } },
    )
}

private fun parseChecksum(text: String): Pair<String, String>? {
    val t = text.trim()
    val parts = t.split(':', limit = 2)
    val algo0 = if (parts.size == 2) parts[0].lowercase().replace("-", "") else ""
    var hex = if (parts.size == 2) parts[1] else t
    hex = hex.trim().lowercase()
    if (!hex.matches(Regex("^[0-9a-f]+$"))) return null
    val algo =
        when {
            algo0 == "md5" || (algo0.isEmpty() && hex.length == 32) -> "MD5"
            algo0 == "sha1" || (algo0.isEmpty() && hex.length == 40) -> "SHA-1"
            algo0 == "sha256" || (algo0.isEmpty() && hex.length == 64) -> "SHA-256"
            algo0 == "sha512" || (algo0.isEmpty() && hex.length == 128) -> "SHA-512"
            algo0 == "crc32" || (algo0.isEmpty() && hex.length == 8) -> "CRC32"
            else -> return null
        }
    return algo to hex
}

private fun digestFile(path: String, algo: String): String {
    if (algo == "CRC32") {
        val crc = java.util.zip.CRC32()
        java.io.FileInputStream(path).use { input ->
            val buf = ByteArray(1 shl 20)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                crc.update(buf, 0, n)
            }
        }
        return String.format(Locale.US, "%08x", crc.value)
    }
    val md = java.security.MessageDigest.getInstance(algo)
    java.io.FileInputStream(path).use { input ->
        val buf = ByteArray(1 shl 20)
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            md.update(buf, 0, n)
        }
    }
    return md.digest().joinToString("") { "%02x".format(it) }
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CrashReportDialog(report: String, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = androidx.compose.ui.platform.LocalContext.current
    var note by remember { mutableStateOf("") }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_warn,
                title = tr("Crash report"),
                container = colors.errorContainer,
                content = colors.onErrorContainer,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    tr("Mister Download Manager closed unexpectedly last time. Sending the report helps fix it: it opens GitHub's form, filled in, and you send it there."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface,
                )
                MdmTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = tr("What were you doing? (optional)"),
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Text(
                        report.lines().take(12).joinToString("\n"),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 14,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        },
        confirmButton = {
            MdmPrimaryButton(
                onClick = {
                    val version =
                        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
                            .getOrNull() ?: ""
                    val url = "https://github.com/anefzaoui/misterdownloadmanager/issues/new?template=crash.yml" +
                        "&kind=Panic&version=" + android.net.Uri.encode(version) +
                        "&os=Android&what=" + android.net.Uri.encode(note) +
                        "&report=" + android.net.Uri.encode("```\n" + report.take(4000) + "\n```")
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    onDismiss()
                },
            ) { Text(tr("Send on GitHub")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Don't send")) } },
    )
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun BatchDownloadDialog(onDismiss: () -> Unit, onAdd: (List<String>) -> Unit) {
    var pattern by remember { mutableStateOf("") }
    var from by remember { mutableStateOf("1") }
    var to by remember { mutableStateOf("10") }
    var width by remember { mutableStateOf("1") }
    var letters by remember { mutableStateOf(false) }
    val urls: List<String> =
        remember(pattern, from, to, width, letters) {
            val star = pattern.indexOf('*')
            if (star < 0 || pattern.indexOf('*', star + 1) >= 0) return@remember emptyList()
            val head = pattern.substring(0, star)
            val tail = pattern.substring(star + 1)
            val parts =
                if (letters) {
                    val a = from.trim().firstOrNull()
                    val b = to.trim().firstOrNull()
                    if (a == null || b == null || !a.isLetter() || !b.isLetter()) return@remember emptyList()
                    val (x, y) = if (a.isUpperCase()) a.uppercaseChar() to b.uppercaseChar() else a.lowercaseChar() to b.lowercaseChar()
                    if (x > y) return@remember emptyList()
                    (x..y).map { it.toString() }
                } else {
                    val a = from.trim().toLongOrNull() ?: return@remember emptyList()
                    val b = to.trim().toLongOrNull() ?: return@remember emptyList()
                    if (a > b || b - a > 100000) return@remember emptyList()
                    val w = width.trim().toIntOrNull()?.coerceIn(1, 10) ?: 1
                    (a..b).map { String.format(Locale.US, "%0${w}d", it) }
                }
            parts.map { head + it + tail }.filter { it.startsWith("http://") || it.startsWith("https://") || it.startsWith("ftp://") }
        }
    val colors = MaterialTheme.colorScheme
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = M3eR.drawable.glyph_queues,
                title = tr("Batch download"),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MdmTextField(
                    value = pattern,
                    onValueChange = { pattern = it },
                    label = tr("Address pattern"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    tr("Address with * (e.g. https://site/file*.zip)"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MdmTextField(
                        value = from,
                        onValueChange = { from = it },
                        label = tr("From"),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    MdmTextField(
                        value = to,
                        onValueChange = { to = it },
                        label = tr("To"),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    if (!letters) {
                        MdmTextField(
                            value = width,
                            onValueChange = { width = it.filter(Char::isDigit) },
                            label = tr("Digits"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                MdmClickSurface(
                    onClick = { letters = !letters },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (letters) colors.secondaryContainer else colors.surfaceContainerHigh,
                    contentColor = if (letters) colors.onSecondaryContainer else colors.onSurface,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            painterResource(M3eR.drawable.glyph_sliders),
                            contentDescription = null,
                            tint = if (letters) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            tr("Letters A–Z instead of numbers"),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f),
                        )
                        MdmSwitch(checked = letters, onCheckedChange = null)
                    }
                }
                Text(
                    when {
                        pattern.isBlank() -> tr("Put a * in the address where the numbers go")
                        urls.isEmpty() -> tr("No addresses match")
                        else -> tr("{n} address(es)").replace("{n}", urls.size.toString())
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            MdmPrimaryButton(enabled = urls.isNotEmpty(), onClick = { onAdd(urls) }) { Text(tr("Add")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LinkGrabberDialog(onDismiss: () -> Unit, onAdd: (List<String>) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var text by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var reading by remember { mutableStateOf(false) }
    var readNote by remember { mutableStateOf("") }
    val readingText = tr("Reading {n} page(s)…")
    val foundText = tr("{n} link(s) found")
    val noFilesText = tr("No files found on the page(s)")
    val links: List<String> =
        remember(text) {
            Regex("""(?:https?|ftp)://[^\s"'<>]+|magnet:\?[^\s"'<>]+""")
                .findAll(text)
                .map { it.value.trimEnd('.', ',', ';', ')', ']') }
                .filter { it.isNotBlank() }
                .distinct()
                .toList()
        }
    LaunchedEffect(links) { picked = links.toSet() }
    MdmDialog(
        onDismissRequest = onDismiss,
        title = {
            MdmDialogHeader(
                icon = R.drawable.glyph_link,
                title = tr("Link grabber"),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MdmTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = tr("Paste text or a link here"),
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth(),
                )
                val pages = links.filter { isWebPage(it) }
                if (pages.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MdmOutlinedButton(
                            enabled = !reading,
                            onClick = {
                                reading = true
                                readNote = readingText.replace("{n}", pages.size.toString())
                                Thread {
                                    val found = pages.take(4).flatMap { readPageLinks(it) }.distinct()
                                    Handler(Looper.getMainLooper()).post {
                                        if (found.isNotEmpty()) {
                                            text = text.trimEnd() + "\n" + found.joinToString("\n")
                                            readNote = foundText.replace("{n}", found.size.toString())
                                        } else {
                                            readNote = noFilesText
                                        }
                                        reading = false
                                    }
                                }.start()
                            },
                        ) { Text(tr("Read page's files")) }
                        if (readNote.isNotBlank()) {
                            Text(readNote, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
                if (links.isNotEmpty()) {
                    Text(
                        tr("{n} of {m} picked")
                            .replace("{n}", picked.size.toString())
                            .replace("{m}", links.size.toString()),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                        links.forEachIndexed { index, u ->
                            val on = u in picked
                            MdmClickSurface(
                                onClick = { picked = if (on) picked - u else picked + u },
                                modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                                shape = mdmGroupedShape(index, links.size),
                                color = if (on) colors.secondaryContainer else colors.surfaceContainerHigh,
                                contentColor = if (on) colors.onSecondaryContainer else colors.onSurface,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (on) {
                                        Icon(
                                            painterResource(M3eR.drawable.glyph_check),
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                    Text(u, style = MaterialTheme.typography.bodySmall, maxLines = 2, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            MdmPrimaryButton(
                enabled = picked.isNotEmpty(),
                onClick = { onAdd(links.filter { it in picked }) },
            ) { Text(tr("Add")) }
        },
        dismissButton = { MdmTextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WelcomeScreen(onDone: () -> Unit, onLanguage: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val languageInteraction = remember { MutableInteractionSource() }
    val startInteraction = remember { MutableInteractionSource() }
    val inspect = LocalInspectionMode.current
    var step by remember { mutableStateOf(if (inspect) 3 else 0) }
    LaunchedEffect(Unit) {
        if (inspect) return@LaunchedEffect
        for (i in 1..3) {
            delay(90)
            step = i
        }
    }
    val heroShape =
        rememberCyclingMorphShape(
            remember {
                listOf(
                    MaterialShapes.Cookie9Sided,
                    MaterialShapes.Clover4Leaf,
                    MaterialShapes.Cookie12Sided,
                    MaterialShapes.Cookie4Sided,
                )
            }
        )
    val features =
        listOf(
            Triple(M3eR.drawable.glyph_share, tr("Share a link to it"), tr("From any app, Share a link and choose Mister Download Manager.")),
            Triple(R.drawable.glyph_link, tr("Copy a link, tap Add link"), tr("The address you copied is filled in for you.")),
            Triple(M3eR.drawable.glyph_globe, tr("Browse with the built-in browser"), tr("Its downloads and videos come straight here, with ads blocked.")),
            Triple(M3eR.drawable.glyph_queues, tr("Plan with queues"), tr("Download later, a few at a time, on a schedule.")),
        )
    Surface(modifier = Modifier.fillMaxSize(), color = colors.surface) {
        Column(
            modifier =
                Modifier.fillMaxSize()
                    .mdmShapeBackdrop(MdmBackdropVariant.Welcome)
                    .padding(horizontal = 24.dp)
                    .padding(top = 28.dp, bottom = 24.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth().height(148.dp), contentAlignment = Alignment.Center) {
                    MdmMorphBox(
                        shape = heroShape,
                        color = colors.primaryContainer,
                        modifier = Modifier.size(116.dp),
                    ) {
                        Image(
                            painterResource(M3eR.drawable.mdm_logo),
                            contentDescription = null,
                            modifier = Modifier.size(76.dp).clip(CircleShape),
                        )
                    }
                }
                Text(
                    tr("Welcome to Mister Download Manager"),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    tr("Fast downloads that keep going, from any app or the web."),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(4.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    features.forEachIndexed { index, (icon, title, body) ->
                        AnimatedVisibility(
                            visible = step >= 1,
                            enter =
                                fadeIn(tween(160, easing = MdmEaseOut, delayMillis = index * 45)) +
                                    slideInVertically(tween(220, easing = MdmEaseOut, delayMillis = index * 45)) { it / 4 },
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = colors.surfaceContainer,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Surface(
                                        modifier = Modifier.size(40.dp),
                                        shape = MaterialShapes.Cookie9Sided.toShape(),
                                        color = colors.secondaryContainer,
                                        contentColor = colors.onSecondaryContainer,
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painterResource(icon),
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(title, style = MaterialTheme.typography.titleMedium)
                                        Text(body, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            AnimatedVisibility(
                visible = step >= 2,
                enter =
                    fadeIn(tween(160, easing = MdmEaseOut)) +
                        slideInVertically(tween(220, easing = MdmEaseOut)) { it / 3 },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onLanguage()
                        },
                        modifier = Modifier.fillMaxWidth().mdmPressBounce(languageInteraction, pressedScale = 0.96f),
                        shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                        interactionSource = languageInteraction,
                    ) {
                        Icon(painterResource(M3eR.drawable.glyph_globe), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Language"))
                    }
                    Button(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            onDone()
                        },
                        modifier = Modifier.fillMaxWidth().mdmPressBounce(startInteraction, pressedScale = 0.96f),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                        shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
                        interactionSource = startInteraction,
                    ) {
                        Text(tr("Get started"), style = MaterialTheme.typography.labelLargeEmphasized, color = colors.onPrimary)
                        Spacer(Modifier.width(8.dp))
                        Icon(painterResource(M3eR.drawable.glyph_chevron), contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}


private fun isWebPage(url: String): Boolean {
    if (!url.startsWith("http://") && !url.startsWith("https://")) return false
    val seg = runCatching { URL(url).path.substringAfterLast('/') }.getOrDefault("")
    if (seg.isBlank() || '.' !in seg) return true
    val ext = seg.substringAfterLast('.').lowercase(Locale.ROOT)
    return ext in setOf("htm", "html", "xhtml", "shtml", "php", "asp", "aspx", "jsp", "cgi", "pl")
}

private fun readPageLinks(page: String): List<String> {
    val out = mutableListOf<String>()
    runCatching {
        val conn = (URL(page).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) MisterDownloadManager")
        }
        if (conn.responseCode !in 200..299) return@runCatching
        val html = conn.inputStream.bufferedReader().use { reader ->
            val b = StringBuilder()
            val buf = CharArray(8192)
            while (b.length < 512_000) {
                val n = reader.read(buf)
                if (n < 0) break
                b.append(buf, 0, n)
            }
            b.toString()
        }
        val base = conn.url.toString()
        val pageExt = setOf("htm", "html", "xhtml", "shtml", "php", "asp", "aspx", "jsp", "cgi", "pl")
        Regex("""(?:href|src)\s*=\s*["']([^"'<>]+)["']""", RegexOption.IGNORE_CASE).findAll(html).forEach { m ->
            val raw = m.groupValues[1].replace("&amp;", "&").trim()
            if (raw.isBlank() || raw.startsWith("#") || raw.startsWith("javascript:") || raw.startsWith("mailto:") || raw.startsWith("data:")) return@forEach
            val abs = runCatching { URL(URL(base), raw).toString() }.getOrNull() ?: return@forEach
            if (!abs.startsWith("http://") && !abs.startsWith("https://") && !abs.startsWith("ftp://") && !abs.startsWith("magnet:")) return@forEach
            if (abs.startsWith("magnet:")) {
                out.add(abs)
                return@forEach
            }
            val path = runCatching { URL(abs).path }.getOrDefault("")
            val name = path.substringAfterLast('/')
            if (name.isBlank() || '.' !in name) return@forEach
            val ext = name.substringAfterLast('.').lowercase(Locale.ROOT)
            if (ext in pageExt) return@forEach
            out.add(abs)
        }
        conn.disconnect()
    }
    return out
}
