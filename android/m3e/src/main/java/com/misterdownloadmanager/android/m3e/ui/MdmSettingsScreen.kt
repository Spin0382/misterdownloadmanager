package com.misterdownloadmanager.android.m3e.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.theme.mdmTnum
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

enum class MdmSettingsSection(val title: String, @DrawableRes val icon: Int) {
    General("General", R.drawable.glyph_settings_general),
    Downloads("Downloads", R.drawable.glyph_settings_downloads),
    Connection("Connection", R.drawable.glyph_settings_connection),
    Torrents("Torrents", R.drawable.glyph_settings_torrents),
    Videos("Videos", R.drawable.glyph_settings_videos),
    Archives("Archives", R.drawable.glyph_settings_archives),
    Grabber("Link grabber", R.drawable.glyph_settings_grabber),
    Browser("Browser", R.drawable.glyph_settings_browser),
    Notifications("Notifications", R.drawable.glyph_settings_notifications),
    Appearance("Look", R.drawable.glyph_settings_appearance),
    Language("Language", R.drawable.glyph_settings_language),
    Transfer("Export and import", R.drawable.glyph_settings_transfer),
    About("About", R.drawable.glyph_settings_about),
    // Pages reached from Connection (and Logins), not listed in Settings' root.
    Proxy("Proxy / Socks", R.drawable.glyph_settings_proxy),
    Logins("Site logins", R.drawable.glyph_settings_logins),
    Accounts("Accounts", R.drawable.glyph_settings_accounts),
    SiteRules("Site rules", R.drawable.glyph_settings_site_rules),
    Certs("Allowed certificates", R.drawable.glyph_settings_certs),
}

/** The root list, in the original app's order: the same sections the phone's Settings has. */
private val rootSections =
    listOf(
        MdmSettingsSection.General,
        MdmSettingsSection.Downloads,
        MdmSettingsSection.Connection,
        MdmSettingsSection.Torrents,
        MdmSettingsSection.Videos,
        MdmSettingsSection.Archives,
        MdmSettingsSection.Grabber,
        MdmSettingsSection.Browser,
        MdmSettingsSection.Notifications,
        MdmSettingsSection.Appearance,
        MdmSettingsSection.Language,
        MdmSettingsSection.Transfer,
        MdmSettingsSection.About,
    )

private sealed interface SettingSpec {
    val label: String
    val key: String
    /** A switch that must be on for this row to be usable. */
    val enabledBy: String?
    data class Toggle(
        override val label: String,
        override val key: String,
        val supporting: String? = null,
        override val enabledBy: String? = null,
    ) : SettingSpec
    data class Number(
        override val label: String,
        override val key: String,
        val stepper: Boolean = false,
        val min: Int = 0,
        val max: Int = 20,
        val unit: String? = null,
        override val enabledBy: String? = null,
    ) : SettingSpec
    data class Text(
        override val label: String,
        override val key: String,
        /** Shown as dots while typing (a password); the value is stored as typed. */
        val secret: Boolean = false,
        override val enabledBy: String? = null,
    ) : SettingSpec
    data class Choice(
        override val label: String,
        override val key: String,
        val options: List<Pair<Int, String>>,
        override val enabledBy: String? = null,
    ) : SettingSpec

    /** A choice whose values are strings (e.g. `proxy_kind`: "http", "socks5"), not numbers. */
    data class TextChoice(
        override val label: String,
        override val key: String,
        val options: List<Pair<String, String>>,
        override val enabledBy: String? = null,
    ) : SettingSpec
}

private data class SpecGroup(val heading: String?, val specs: List<SettingSpec>)

private val generalSpecs =
    listOf(
        SettingSpec.Toggle("Offer to download links copied to the clipboard", "clipboard_autostart"),
        SettingSpec.Toggle("Confirm before deleting downloads", "confirm_delete"),
        SettingSpec.Toggle("Ask before each download", "show_start_dialog", supporting = "Show its name, size and folder first"),
        SettingSpec.Toggle("Add new downloads without starting them", "only_add_to_queue", supporting = "Start them from the list when you want"),
        SettingSpec.Toggle("Resume even if the file changed on the server", "ignore_mtime", supporting = "Off: a changed file downloads again from the start"),
        SettingSpec.Choice(
            "When a link is already in the list",
            "duplicate_action",
            listOf(
                0 to "Ask each time",
                1 to "Add it with a numbered name",
                2 to "Add it and replace the file",
                3 to "Keep the one in the list, resumed if unfinished",
            ),
        ),
    )

private val connectionGroups =
    listOf(
        SpecGroup(
            null,
            listOf(
                SettingSpec.Number("Connections per download", "max_connections", max = 64),
            ),
        ),
        SpecGroup(
            "Speed limiter",
            listOf(
                SettingSpec.Toggle("Limit the download speed", "speed_limit_on"),
                SettingSpec.Number("Top speed for each download", "speed_limit_kb", unit = "KB/s", enabledBy = "speed_limit_on"),
            ),
        ),
        SpecGroup(
            null,
            listOf(
                SettingSpec.Toggle("Allow more than {n} connections", "many_connections"),
            ),
        ),
        SpecGroup(
            "Download limits",
            listOf(
                SettingSpec.Toggle("Limit how much is downloaded", "limits_on"),
                SettingSpec.Number("Download at most", "limits_mb", unit = "MB", enabledBy = "limits_on"),
                SettingSpec.Number("In every", "limits_hours", unit = "h", enabledBy = "limits_on"),
                SettingSpec.Toggle("Show warning before stopping downloads", "limits_warn", enabledBy = "limits_on"),
            ),
        ),
        SpecGroup(
            "Network",
            listOf(
                SettingSpec.Text("User-Agent for manually added downloads:", "user_agent"),
                SettingSpec.Choice(
                    "DNS:",
                    "dns_mode",
                    listOf(0 to "System", 1 to "Plain DNS", 2 to "DNS over TLS", 3 to "DNS over HTTPS"),
                ),
                SettingSpec.TextChoice(
                    "DNS service",
                    "dns_provider",
                    listOf(
                        "cloudflare" to "Cloudflare",
                        "google" to "Google",
                        "quad9" to "Quad9",
                        "adguard" to "AdGuard",
                        "nextdns" to "NextDNS",
                        "custom" to "Another DNS...",
                    ),
                ),
                SettingSpec.Text("DNS servers", "dns_servers"),
                SettingSpec.Text("DNS over TLS name", "dns_tls_name"),
                SettingSpec.Text("DNS over HTTPS address", "dns_doh_url"),
                SettingSpec.Text("NextDNS configuration ID", "dns_nextdns_id"),
            ),
        ),
    )

private val torrentGroups =
    listOf(
        SpecGroup(
            null,
            listOf(
                SettingSpec.Toggle("Keep sharing torrents after they finish", "torrent_keep_sharing"),
                SettingSpec.Toggle("Stop at a share ratio", "torrent_stop_ratio_on"),
                SettingSpec.Number("Share ratio", "torrent_stop_ratio", unit = "%", enabledBy = "torrent_stop_ratio_on"),
                SettingSpec.Toggle("Stop after a sharing time", "torrent_stop_minutes_on"),
                SettingSpec.Number("Sharing time", "torrent_stop_minutes", unit = "min", enabledBy = "torrent_stop_minutes_on"),
                SettingSpec.Toggle("Stop once enough other seeds share it", "torrent_stop_seeds_on"),
                SettingSpec.Number("Other seeds", "torrent_stop_seeds", enabledBy = "torrent_stop_seeds_on"),
                SettingSpec.Toggle("Share over Wi-Fi only", "torrent_metered_pause"),
                SettingSpec.Toggle("Use at most half of my upload speed", "torrent_upload_auto"),
            ),
        ),
        SpecGroup(
            "Connection",
            listOf(
                SettingSpec.Toggle("Accept incoming connections", "torrent_incoming"),
                SettingSpec.Number("Port", "torrent_port", max = 65535, enabledBy = "torrent_incoming"),
                SettingSpec.Toggle("Map the port on the router (UPnP)", "torrent_upnp"),
                SettingSpec.Toggle("Connect over uTP too", "torrent_utp"),
                SettingSpec.Toggle("Find peers through the DHT", "torrent_dht"),
                SettingSpec.Toggle("Find peers on the local network", "torrent_lsd"),
                SettingSpec.Choice(
                    "Encryption:",
                    "torrent_encryption",
                    listOf(
                        0 to "Prefer encrypted connections",
                        1 to "Require encrypted connections",
                        2 to "Off (plain connections only)",
                    ),
                ),
                SettingSpec.Toggle("Use the proxy", "torrent_proxy"),
            ),
        ),
        SpecGroup(
            "Speed limiter",
            listOf(
                SettingSpec.Toggle("Limit uploading", "torrent_upload_on"),
                SettingSpec.Number("Upload limit", "torrent_upload_kb", unit = "KB/s", enabledBy = "torrent_upload_on"),
            ),
        ),
        SpecGroup(
            null,
            listOf(
                SettingSpec.Toggle("Stop the torrent engine when no torrent is running", "torrent_stop_idle"),
            ),
        ),
    )

private val videosSpecs =
    listOf(
        SettingSpec.Toggle("Embed chapters", "video_chapters"),
        SettingSpec.Toggle("Split into chapters", "video_split_chapters"),
        SettingSpec.Toggle("Put the video's thumbnail in the audio file as its cover", "video_cover"),
    )

private val archivesSpecs =
    listOf(
        SettingSpec.Toggle("Extract archives when their download completes", "extract_auto"),
        SettingSpec.Choice(
            "What an archive holds goes:",
            "extract_subfolder",
            listOf(
                0 to "Into a folder named after it, when it holds several things",
                1 to "Always into a folder named after it",
                2 to "Straight into the archive's folder",
            ),
        ),
        SettingSpec.Toggle("Test archives when their download completes", "test_archives"),
        SettingSpec.Number("Test archives up to", "test_archives_gb", unit = "GB", enabledBy = "test_archives"),
    )

private val grabberSpecs =
    listOf(
        SettingSpec.Toggle("Look links up when they arrive (name, size, online)", "grabber_check"),
        SettingSpec.Toggle("Hide web pages", "grabber_hide_pages"),
        SettingSpec.Number("Folder levels read", "grabber_depth", max = 10),
        SettingSpec.Text("Only these file types", "grabber_types"),
    )

private val proxySpecs =
    listOf(
        SettingSpec.Choice(
            "Proxy mode",
            "proxy_mode",
            listOf(0 to "None", 1 to "System", 2 to "Automatic script", 3 to "Manual"),
        ),
        SettingSpec.Text("Script address", "proxy_script"),
        SettingSpec.Text("Host", "proxy_host"),
        SettingSpec.Text("Port", "proxy_port"),
        SettingSpec.Text("User", "proxy_user"),
        SettingSpec.Text("Proxy password", "proxy_pass", secret = true),
        SettingSpec.TextChoice(
            "Proxy type",
            "proxy_kind",
            listOf("http" to "HTTP", "https" to "HTTPS", "socks5" to "SOCKS5", "socks4" to "SOCKS4"),
        ),
        SettingSpec.Toggle("HTTP proxy", "proxy_http"),
        SettingSpec.Toggle("HTTPS proxy", "proxy_https"),
        SettingSpec.Toggle("FTP proxy", "proxy_ftp"),
        SettingSpec.Toggle("Resolve DNS through the proxy", "proxy_remote_dns"),
        SettingSpec.Toggle("Use proxy from browser request", "proxy_from_browser"),
    )

private val sectionSpecs: Map<MdmSettingsSection, List<SettingSpec>> =
    mapOf(
        MdmSettingsSection.General to generalSpecs + SettingSpec.Toggle("Show download speeds in bits per second (Mbit/s)", "speed_bits"),
        MdmSettingsSection.Connection to connectionGroups.flatMap { it.specs },
        MdmSettingsSection.Torrents to torrentGroups.flatMap { it.specs },
        MdmSettingsSection.Videos to videosSpecs,
        MdmSettingsSection.Archives to archivesSpecs,
        MdmSettingsSection.Grabber to grabberSpecs,
        MdmSettingsSection.Proxy to proxySpecs,
    )

private val sectionKeywords: Map<MdmSettingsSection, List<String>> =
    mapOf(
        MdmSettingsSection.General to listOf("clipboard", "delete", "confirm", "duplicate", "dates", "times", "clock", "week", "bits", "regional"),
        MdmSettingsSection.Downloads to listOf("save to", "folder", "categories", "category", "one folder"),
        MdmSettingsSection.Connection to listOf("speed", "limit", "connections", "exceptions", "dns", "user-agent", "proxy", "socks", "logins", "accounts", "debrid", "rules", "certificates", "certs", "scheduler"),
        MdmSettingsSection.Torrents to listOf("share", "dht", "upnp", "upload", "magnet", "torrent", "encryption", "seeds", "wifi"),
        MdmSettingsSection.Videos to listOf("chapters", "cover", "video"),
        MdmSettingsSection.Archives to listOf("extract", "zip", "rar", "archive", "passwords", "test"),
        MdmSettingsSection.Grabber to listOf("links", "grabber", "pages", "folder levels", "file types"),
        MdmSettingsSection.Browser to listOf("ads", "trackers", "search engine", "adblock"),
        MdmSettingsSection.Notifications to listOf("notifications", "sound"),
        MdmSettingsSection.Appearance to listOf("theme", "amoled", "dark", "light", "black", "look"),
        MdmSettingsSection.Language to listOf("language", "idioma", "english"),
        MdmSettingsSection.Transfer to listOf("export", "import", "backup"),
        MdmSettingsSection.About to listOf("version", "license", "updates", "about", "help"),
    )

@Composable
private fun settingsSummary(
    item: MdmSettingsSection,
    generalFolder: String,
    maxConnections: Int,
    themeMode: MdmThemeMode,
    versionName: String,
): String =
    when (item) {
        MdmSettingsSection.Downloads -> generalFolder.ifBlank { "Download/MisterDownloadManager" }
        MdmSettingsSection.Connection -> tr("{n} connections per download").replace("{n}", maxConnections.toString())
        MdmSettingsSection.Appearance ->
            tr(
                when (themeMode) {
                    MdmThemeMode.System -> "Follow the phone"
                    MdmThemeMode.Light -> "Light"
                    MdmThemeMode.Dark -> "Dark"
                }
            )
        MdmSettingsSection.About -> tr("Version {version}").replace("{version}", versionName)
        else -> ""
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmSettingsScreen(
    onTab: (MdmTab) -> Unit = {},
    startSection: MdmSettingsSection? = null,
    initialSearchOpen: Boolean = false,
    amoled: Boolean = false,
    onAmoledChange: (Boolean) -> Unit = {},
    themeMode: MdmThemeMode = MdmThemeMode.System,
    onThemeModeChange: (MdmThemeMode) -> Unit = {},
    settings: JSONObject? = null,
    onSettingChange: (String, String) -> Unit = { _, _ -> },
    browserAdBlock: Boolean = true,
    onBrowserAdBlockChange: (Boolean) -> Unit = {},
    onImportSettings: (String) -> Unit = {},
    categories: JSONArray = JSONArray(),
    languages: JSONObject = JSONObject(),
    accountStatus: JSONObject? = null,
    notificationsOn: Boolean = true,
    onCategorySave: (String) -> Unit = {},
    onCategoryDelete: (String) -> Unit = {},
    onSetLanguage: (String) -> Unit = {},
    onAccountSignin: (String) -> Unit = {},
    onAccountReset: () -> Unit = {},
    onOpenBrowserSettings: () -> Unit = {},
    onPickFolder: ((String, (String?) -> Unit) -> Unit)? = null,
    versionName: String? = null,
    notice: (@Composable () -> Unit)? = null,
) {
    val context = LocalContext.current
    var pendingImport by remember { mutableStateOf<String?>(null) }
    val exportSettings =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null && settings != null) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(settings.toString(2))
                    }
                }
            }
        }
    val importSettings =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val text = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                }.getOrNull()
                if (!text.isNullOrBlank()) pendingImport = text
            }
        }
    val resolvedVersionName =
        versionName ?: remember {
            runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
                .getOrNull() ?: "—"
        }
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(initialSearchOpen) }
    var editCategory by remember { mutableStateOf<JSONObject?>(null) }
    var showAddAccount by remember { mutableStateOf(false) }
    var helpOpen by remember { mutableStateOf(false) }
    var sectionName by rememberSaveable { mutableStateOf(startSection?.name) }
    val section = sectionName?.let { name -> MdmSettingsSection.entries.firstOrNull { it.name == name } }
    val colors = MaterialTheme.colorScheme
    val sectionBack = rememberNavigationEventState(NavigationEventInfo.None)
    val searchBack = rememberNavigationEventState(NavigationEventInfo.None)
    NavigationBackHandler(state = sectionBack, isBackEnabled = section != null, onBackCompleted = { sectionName = null })
    NavigationBackHandler(
        state = searchBack,
        isBackEnabled = section == null && searchOpen,
        onBackCompleted = {
            searchOpen = false
            query = ""
        },
    )
    val generalFolder =
        (0 until categories.length())
            .mapNotNull { categories.optJSONObject(it) }
            .firstOrNull { it.optString("key") == "General" }
            ?.optString("folder")
            .orEmpty()

    if (section == null) {
        MdmShell(
            tab = MdmTab.Settings,
            onTab = onTab,
            notice = notice,
            topBarAction = {
                Surface(
                    onClick = {
                        if (searchOpen) query = ""
                        searchOpen = !searchOpen
                    },
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(R.drawable.glyph_search),
                            contentDescription = if (searchOpen) tr("Close") else tr("Search:"),
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            },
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
                    AnimatedVisibility(
                        visible = searchOpen,
                        enter =
                            fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        exit =
                            fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()),
                    ) {
                        Column {
                            MdmSearchPill(
                                query = query,
                                onQueryChange = { query = it },
                                placeholder = tr("Find"),
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                    }
                    val q = query.trim()
                    val visible =
                        rootSections.filter { section ->
                            q.isEmpty() ||
                                section.title.contains(q, ignoreCase = true) ||
                                tr(section.title).contains(q, ignoreCase = true) ||
                                sectionKeywords[section].orEmpty().any { it.contains(q, ignoreCase = true) } ||
                                sectionSpecs[section].orEmpty().any {
                                    it.label.contains(q, ignoreCase = true) ||
                                        tr(it.label).contains(q, ignoreCase = true) ||
                                        it.key.contains(q, ignoreCase = true)
                                }
                        }
                    if (visible.isEmpty()) {
                        Text(
                            tr("No matches"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                        )
                    } else {
                        MdmGroupedColumn(count = visible.size) { index, shape ->
                            val item = visible[index]
                            val summary =
                                settingsSummary(
                                    item = item,
                                    generalFolder = generalFolder,
                                    maxConnections = settings?.optInt("max_connections", 8) ?: 8,
                                    themeMode = themeMode,
                                    versionName = resolvedVersionName,
                                )
                            MdmCompactCard(
                                onClick = {
                                    sectionName = item.name
                                    query = ""
                                    searchOpen = false
                                },
                                shape = shape,
                            ) {
                                Surface(
                                    modifier = Modifier.size(36.dp),
                                    shape = MaterialShapes.Cookie12Sided.toShape(),
                                    color = colors.secondaryContainer,
                                    contentColor = colors.onSecondaryContainer,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painterResource(item.icon),
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        tr(item.title),
                                        style = MaterialTheme.typography.titleMediumEmphasized,
                                        color = colors.onSurface,
                                    )
                                    if (summary.isNotBlank()) {
                                        Text(
                                            summary.ltrIsolated(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                Icon(
                                    painterResource(R.drawable.glyph_chevron),
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(MdmFabClearance + 24.dp))
            }
        }
        return
    }

    MdmShell(
        tab = MdmTab.Settings,
        onTab = onTab,
        back = { sectionName = null },
        screenTitle = tr(section.title),
        modifier =
            Modifier.graphicsLayer {
                val transition = sectionBack.transitionState
                val progress =
                    (transition as? NavigationEventTransitionState.InProgress)?.latestEvent?.progress ?: 0f
                val scale = 1f - progress * 0.06f
                scaleX = scale
                scaleY = scale
                alpha = 1f - progress * 0.35f
            },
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
                when (section) {
                    MdmSettingsSection.General -> GeneralPage(settings, onSettingChange)
                    MdmSettingsSection.Downloads ->
                        DownloadsPage(
                            categories = categories,
                            settings = settings,
                            onSettingChange = onSettingChange,
                            onCategorySave = onCategorySave,
                            onPickFolder = onPickFolder,
                            onEditCategory = { editCategory = it },
                        )
                    MdmSettingsSection.Connection ->
                        ConnectionPage(
                            settings = settings,
                            onSettingChange = onSettingChange,
                            onOpenSection = { sectionName = it.name },
                            onOpenScheduler = { onTab(MdmTab.Queues) },
                        )
                    MdmSettingsSection.Torrents -> SpecGroupsPage(torrentGroups, settings, onSettingChange)
                    MdmSettingsSection.Videos -> SpecGroupsPage(listOf(SpecGroup(null, videosSpecs)), settings, onSettingChange)
                    MdmSettingsSection.Archives -> ArchivesPage(settings, onSettingChange)
                    MdmSettingsSection.Grabber -> SpecGroupsPage(listOf(SpecGroup(null, grabberSpecs)), settings, onSettingChange)
                    MdmSettingsSection.Browser ->
                        MdmGroupedColumn(count = 3) { index, shape ->
                            when (index) {
                                0 ->
                                    SwitchRow(
                                        label = tr("Block ads and trackers"),
                                        checked = browserAdBlock,
                                        onCheckedChange = onBrowserAdBlockChange,
                                        shape = shape,
                                    )
                                1 ->
                                    InfoRow(
                                        label = tr("Search engine"),
                                        value = "Google",
                                        shape = shape,
                                    )
                                else ->
                                    MdmCompactCard(onClick = onOpenBrowserSettings, shape = shape) {
                                        Icon(painterResource(R.drawable.glyph_globe), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                        Text(tr("Browser settings"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                            }
                        }
                    MdmSettingsSection.Notifications -> NotificationSettingsPage(notificationsOn)
                    MdmSettingsSection.Appearance -> AppearancePage(themeMode, onThemeModeChange, amoled, onAmoledChange)
                    MdmSettingsSection.Language -> LanguagePage(languages, onSetLanguage)
                    MdmSettingsSection.Transfer ->
                        MdmGroupedColumn(count = 4) { index, shape ->
                            when (index) {
                                0 -> MdmCompactCard(onClick = { exportSettings.launch("mdm-settings.json") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_share), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Export settings"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                1 -> MdmCompactCard(onClick = {
                                    val text = settings?.toString(2).orEmpty()
                                    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("settings", text))
                                }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_copy), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Copy settings as text"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                2 -> MdmCompactCard(onClick = { importSettings.launch(arrayOf("application/json", "text/plain", "*/*")) }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_folder), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Import settings"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                else -> MdmCompactCard(onClick = {
                                    val text = context.getSystemService(ClipboardManager::class.java)?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
                                    if (!text.isNullOrBlank()) pendingImport = text
                                }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_paste), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Paste settings from text"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    MdmSettingsSection.About ->
                        AboutPage(
                            versionName = resolvedVersionName,
                            onHelp = { helpOpen = true },
                            onOpenUrl = { url ->
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            },
                        )
                    MdmSettingsSection.Proxy -> SpecGroupsPage(listOf(SpecGroup(null, proxySpecs)), settings, onSettingChange)
                    MdmSettingsSection.Logins ->
                        LoginsPage(
                            settings = settings,
                            onSettingChange = onSettingChange,
                            onOpenCerts = { sectionName = MdmSettingsSection.Certs.name },
                        )
                    MdmSettingsSection.Accounts ->
                        AccountsPage(settings, onSettingChange, onAddAccount = { showAddAccount = true })
                    MdmSettingsSection.SiteRules -> SiteRulesPage(settings, onSettingChange)
                    MdmSettingsSection.Certs -> AllowedCertsPage(settings, onSettingChange)
                }
            }
            Spacer(Modifier.height(MdmFabClearance + 24.dp))
        }
    }
    val imp = pendingImport
    if (imp != null) {
        val valid = runCatching { JSONObject(imp) }.isSuccess
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(tr("Import settings")) },
            text = {
                Text(
                    if (!valid) tr("This isn't a settings file.")
                    else tr("This replaces the app's current settings with the imported ones."),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    enabled = valid,
                    onClick = {
                        onImportSettings(imp)
                        pendingImport = null
                    },
                ) { Text(tr("Apply")) }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text(tr("Cancel")) } },
        )
    }
    val editCat = editCategory
    if (editCat != null) {
        CategoryDialog(
            initial = editCat,
            onPickFolder = onPickFolder,
            onDismiss = { editCategory = null },
            onSave = { patch ->
                onCategorySave(patch.toString())
                editCategory = null
            },
            onDelete = { key ->
                onCategoryDelete(key)
                editCategory = null
            },
        )
    }
    if (showAddAccount) {
        LaunchedEffect(accountStatus) {
            if (accountStatus?.optString("state") == "done") showAddAccount = false
        }
        AccountAddDialog(
            status = accountStatus,
            onSignin = onAccountSignin,
            onDismiss = {
                onAccountReset()
                showAddAccount = false
            },
        )
    }
    if (helpOpen) {
        AlertDialog(
            onDismissRequest = { helpOpen = false },
            title = { Text(tr("Help")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                        "How do I download from another app?" to "Share the link (or the page) and choose Mister Download Manager. Or copy it, open the app and tap Add link.",
                        "How do I download a video?" to "Open its page in the Browser tab. When a video is found, tap Video found and choose its quality.",
                        "Why did a download stop?" to "Its row says why. Tap Resume to go on from where it stopped. Keep notifications on, so Android lets downloads run when you leave the app.",
                        "How do I download at night?" to "Add downloads with Download later, then in Queues open the queue and set its start time.",
                    ).forEach { (q, a) ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(q, style = MaterialTheme.typography.titleSmall)
                            Text(a, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { helpOpen = false }) { Text(tr("Close")) } },
        )
    }
}

@Composable
private fun SpecGroupsPage(
    groups: List<SpecGroup>,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        groups.forEach { group ->
            if (group.heading != null) SettingsSubheading(group.heading)
            MdmGroupedColumn(count = group.specs.size) { index, shape ->
                SettingRow(group.specs[index], settings, onSettingChange, shape)
            }
        }
    }
}

@Composable
private fun GeneralPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val showStart = settings?.optBoolean("show_start_dialog", false) == true
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MdmGroupedColumn(count = generalSpecs.size) { index, shape ->
            val spec = generalSpecs[index]
            if (spec is SettingSpec.Toggle && spec.key == "only_add_to_queue") {
                ToggleSetting(
                    spec =
                        spec.copy(
                            supporting =
                                if (showStart) "When \"Ask before each download\" is off"
                                else "Start them from the list when you want",
                        ),
                    settings = settings,
                    onSettingChange = onSettingChange,
                    shape = shape,
                    enabled = !showStart,
                )
            } else {
                SettingRow(spec, settings, onSettingChange, shape)
            }
        }
        SettingsSubheading("Write dates and times")
        val regional = settings?.optJSONObject("regional")
        val custom = regional?.optBoolean("custom", false) == true
        val order = regional?.optString("order", "mdy").orEmpty()
        val clock24 = regional?.optBoolean("clock24", false) == true
        val weekStart = regional?.optInt("week_start", 0) ?: 0
        MdmGroupedColumn(count = 5) { index, shape ->
            when (index) {
                0 ->
                    SwitchRow(
                        label = tr("As the system's region writes them"),
                        checked = !custom,
                        onCheckedChange = { onSettingChange("regional.custom", (!it).toString()) },
                        shape = shape,
                    )
                1 ->
                    ChoiceRow(
                        label = tr("Date order:"),
                        value = tr(
                            when (order) {
                                "dmy" -> "Day, month, year"
                                "ymd" -> "Year, month, day"
                                else -> "Month, day, year"
                            }
                        ),
                        enabled = custom,
                        shape = shape,
                        options =
                            listOf(
                                "dmy" to "Day, month, year",
                                "mdy" to "Month, day, year",
                                "ymd" to "Year, month, day",
                            ),
                        onPick = { onSettingChange("regional.order", it) },
                    )
                2 ->
                    ChoiceRow(
                        label = tr("Clock:"),
                        value = tr(if (clock24) "24-hour (21:41)" else "12-hour (9:41 PM)"),
                        enabled = custom,
                        shape = shape,
                        options = listOf("true" to "24-hour (21:41)", "false" to "12-hour (9:41 PM)"),
                        onPick = { onSettingChange("regional.clock24", it) },
                    )
                3 ->
                    ChoiceRow(
                        label = tr("First day of the week:"),
                        value = tr(weekDayName(weekStart)),
                        enabled = custom,
                        shape = shape,
                        options = listOf("0" to "Sunday", "1" to "Monday", "6" to "Saturday"),
                        onPick = { onSettingChange("regional.week_start", it) },
                    )
                else ->
                    SwitchRow(
                        label = tr("Show download speeds in bits per second (Mbit/s)"),
                        checked = settings?.optBoolean("speed_bits", false) == true,
                        onCheckedChange = { onSettingChange("speed_bits", it.toString()) },
                        shape = shape,
                    )
            }
        }
        val sample =
            remember(order, clock24) {
                val now = java.util.Calendar.getInstance()
                val day = now.get(java.util.Calendar.DAY_OF_MONTH)
                val month = now.get(java.util.Calendar.MONTH) + 1
                val year = now.get(java.util.Calendar.YEAR)
                val date =
                    when (order) {
                        "dmy" -> "%02d/%02d/%d".format(day, month, year)
                        "ymd" -> "%d-%02d-%02d".format(year, month, day)
                        else -> "%02d/%02d/%d".format(month, day, year)
                    }
                val hour = now.get(java.util.Calendar.HOUR_OF_DAY)
                val minute = now.get(java.util.Calendar.MINUTE)
                val time =
                    if (clock24) "%02d:%02d".format(hour, minute)
                    else {
                        val h = if (hour % 12 == 0) 12 else hour % 12
                        "%d:%02d %s".format(h, minute, if (hour < 12) "AM" else "PM")
                    }
                "$date $time"
            }
        InfoRow(label = tr("Example:"), value = sample, shape = RoundedCornerShape(20.dp))
    }
}

private fun weekDayName(day: Int): String =
    when (day) {
        1 -> "Monday"
        6 -> "Saturday"
        else -> "Sunday"
    }

@Composable
private fun ChoiceRow(
    label: String,
    value: String,
    enabled: Boolean,
    shape: Shape,
    options: List<Pair<String, String>>,
    onPick: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    MdmCompactCard(onClick = if (enabled) ({ open = true }) else null, shape = shape) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(label) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.forEach { (raw, name) ->
                        Surface(
                            onClick = {
                                onPick(raw)
                                open = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (name == value) colors.secondaryContainer else colors.surfaceContainerHigh,
                        ) {
                            Text(
                                tr(name),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text(tr("Cancel")) } },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DownloadsPage(
    categories: JSONArray,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    onCategorySave: (String) -> Unit,
    onPickFolder: ((String, (String?) -> Unit) -> Unit)?,
    onEditCategory: (JSONObject) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    fun saveCategoryFolder(c: JSONObject, folder: String) {
        val patch = JSONObject(c.toString())
        patch.put("folder", folder)
        patch.put("key", c.optString("key"))
        patch.put("name", c.optString("name"))
        patch.put("types", c.optString("types"))
        patch.put("sites", c.optString("sites"))
        onCategorySave(patch.toString())
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsSubheading("Save to")
        MdmGroupedColumn(count = categories.length()) { index, shape ->
            val c = categories.optJSONObject(index) ?: JSONObject()
            val folder = c.optString("folder")
            MdmCompactCard(
                onClick = {
                    if (onPickFolder != null) {
                        onPickFolder(folder) { picked ->
                            if (!picked.isNullOrBlank()) saveCategoryFolder(c, picked)
                        }
                    }
                },
                shape = shape,
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = MaterialShapes.Cookie12Sided.toShape(),
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.glyph_folder), contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(c.optString("name").ifBlank { c.optString("key") }, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        folder.ifBlank { "Download/MisterDownloadManager" }.ltrIsolated(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
        SwitchRow(
            label = tr("Save every download in \"{category}\" category's folder").replace("{category}", tr("General")),
            checked = settings?.optBoolean("one_folder", false) == true,
            onCheckedChange = { onSettingChange("one_folder", it.toString()) },
            shape = RoundedCornerShape(20.dp),
        )
        SettingsSubheading("Categories")
        MdmGroupedColumn(count = categories.length() + 1) { index, shape ->
            if (index == categories.length()) {
                MdmCompactCard(onClick = { onEditCategory(JSONObject()) }, shape = shape) {
                    Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                    Text(tr("Add category"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
            } else {
                val c = categories.optJSONObject(index) ?: JSONObject()
                MdmCompactCard(onClick = { onEditCategory(c) }, shape = shape) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(c.optString("name"), style = MaterialTheme.typography.bodyLarge)
                        val types = c.optString("types")
                        if (types.isNotBlank()) {
                            Text(types, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ConnectionPage(
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    onOpenSection: (MdmSettingsSection) -> Unit,
    onOpenScheduler: () -> Unit = {},
) {
    val logins = settings?.optJSONArray("site_logins")?.length() ?: 0
    val rules = settings?.optJSONArray("site_rules")?.length() ?: 0
    val accounts = settings?.optJSONArray("debrid_accounts")?.length() ?: 0
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        connectionGroups.forEach { group ->
            if (group.heading != null) SettingsSubheading(group.heading)
            MdmGroupedColumn(count = group.specs.size) { index, shape ->
                val spec = group.specs[index]
                if (spec is SettingSpec.Toggle && spec.key == "many_connections") {
                    ToggleSetting(
                        spec = spec.copy(label = tr("Allow more than {n} connections").replace("{n}", "32")),
                        settings = settings,
                        onSettingChange = onSettingChange,
                        shape = shape,
                    )
                } else {
                    SettingRow(spec, settings, onSettingChange, shape)
                }
            }
            if (group.heading == "Speed limiter") {
                ExceptionsEditor(settings, onSettingChange)
            }
            if (group.heading == "Network") {
                SubPageRow(tr("Proxy / Socks"), tr(proxyModeName(settings?.optInt("proxy_mode", 0) ?: 0)), R.drawable.glyph_settings_proxy, shape = RoundedCornerShape(20.dp)) {
                    onOpenSection(MdmSettingsSection.Proxy)
                }
                SubPageRow(tr("Site logins"), tr("{n} sites").replace("{n}", logins.toString()), R.drawable.glyph_settings_logins, shape = RoundedCornerShape(20.dp)) {
                    onOpenSection(MdmSettingsSection.Logins)
                }
                SubPageRow(tr("Site rules..."), tr("{n} rules").replace("{n}", rules.toString()), R.drawable.glyph_settings_site_rules, shape = RoundedCornerShape(20.dp)) {
                    onOpenSection(MdmSettingsSection.SiteRules)
                }
                SubPageRow(tr("Accounts"), tr("{n} accounts").replace("{n}", accounts.toString()), R.drawable.glyph_settings_accounts, shape = RoundedCornerShape(20.dp)) {
                    onOpenSection(MdmSettingsSection.Accounts)
                }
            }
        }
        SubPageRow(tr("Scheduler"), "", R.drawable.glyph_clock, shape = RoundedCornerShape(20.dp)) {
            onOpenScheduler()
        }
    }
}

private fun proxyModeName(mode: Int): String =
    when (mode) {
        1 -> "Use system settings"
        2 -> "Use automatic configuration script"
        3 -> "Manual proxy/socks configuration"
        else -> "No proxy/socks"
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SubPageRow(
    label: String,
    summary: String,
    @DrawableRes icon: Int,
    shape: Shape,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(onClick = onClick, shape = shape) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = MaterialShapes.Cookie12Sided.toShape(),
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (summary.isNotBlank()) {
                Text(summary, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun ArchivesPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MdmGroupedColumn(count = archivesSpecs.size) { index, shape ->
            SettingRow(archivesSpecs[index], settings, onSettingChange, shape)
        }
        SettingsSubheading("Archive passwords...")
        ArchivePasswordsEditor(settings, onSettingChange)
    }
}

@Composable
private fun ArchivePasswordsEditor(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val raw = settings?.optString("archive_passwords", "").orEmpty()
    val passwords = raw.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
    var addOpen by remember { mutableStateOf(false) }
    var editIndex by remember { mutableStateOf(-1) }
    var value by remember { mutableStateOf("") }
    fun save(list: List<String>) = onSettingChange("archive_passwords", list.joinToString("\n"))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (passwords.isNotEmpty()) {
            MdmGroupedColumn(count = passwords.size) { index, shape ->
                MdmCompactCard(
                    onClick = {
                        editIndex = index
                        value = passwords[index]
                        addOpen = true
                    },
                    shape = shape,
                ) {
                    Icon(painterResource(R.drawable.glyph_settings_certs), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    Text("••••••••", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
        MdmCompactCard(
            onClick = {
                editIndex = -1
                value = ""
                addOpen = true
            },
            shape = RoundedCornerShape(20.dp),
        ) {
            Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            Text(tr("Add a password"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        }
    }
    if (addOpen) {
        AlertDialog(
            onDismissRequest = { addOpen = false },
            title = { Text(if (editIndex >= 0) tr("Archive password") else tr("Add a password")) },
            text = {
                TextField(
                    value = value,
                    onValueChange = { value = it },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = value.isNotBlank(),
                    onClick = {
                        val next = passwords.toMutableList()
                        if (editIndex >= 0 && editIndex < next.size) next[editIndex] = value.trim() else next.add(value.trim())
                        save(next)
                        addOpen = false
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (editIndex >= 0 && editIndex < passwords.size) {
                        TextButton(onClick = {
                            val next = passwords.toMutableList()
                            next.removeAt(editIndex)
                            save(next)
                            addOpen = false
                        }) { Text(tr("Delete"), color = colors.error) }
                    }
                    TextButton(onClick = { addOpen = false }) { Text(tr("Cancel")) }
                }
            },
        )
    }
}

@Composable
private fun AppearancePage(
    mode: MdmThemeMode,
    onModeChange: (MdmThemeMode) -> Unit,
    amoled: Boolean,
    onAmoledChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ThemeSelectorRow(mode = mode, onModeChange = onModeChange, shape = RoundedCornerShape(20.dp))
        SwitchRow(
            label = tr("Pure black (AMOLED)"),
            checked = amoled,
            onCheckedChange = onAmoledChange,
            shape = RoundedCornerShape(20.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AboutPage(
    versionName: String,
    onHelp: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val tellFriend = tr("Tell a friend")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = colors.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    modifier = Modifier.size(64.dp),
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(painterResource(R.drawable.glyph_download_filled), contentDescription = null, modifier = Modifier.size(32.dp))
                    }
                }
                Text(tr("Mister Download Manager"), style = MaterialTheme.typography.titleLargeEmphasized, color = colors.onSurface)
                Text(
                    tr("Version {version}").replace("{version}", versionName),
                    style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                    color = colors.onSurfaceVariant,
                )
                Text(
                    tr("The download manager you already know, rebuilt to be faster. Free and open source under the GNU GPL, version 3 or later. Videos are found by yt-dlp; torrents run on librqbit."),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
        MdmGroupedColumn(count = 8) { index, shape ->
            when (index) {
                0 -> AboutRow(tr("Check for updates"), R.drawable.glyph_download, shape) { onOpenUrl("https://github.com/anefzaoui/misterdownloadmanager/releases") }
                1 -> AboutRow(tr("Help"), R.drawable.glyph_info, shape, onHelp)
                2 ->
                    AboutRow(tr("Tell a friend"), R.drawable.glyph_share, shape) {
                        val share =
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "https://github.com/anefzaoui/misterdownloadmanager")
                            }
                        runCatching { context.startActivity(Intent.createChooser(share, tellFriend)) }
                    }
                3 -> AboutRow(tr("Home page"), R.drawable.glyph_globe, shape) { onOpenUrl("https://misterdownloadmanager.com/") }
                4 -> AboutRow(tr("Source code"), R.drawable.glyph_open, shape) { onOpenUrl("https://github.com/anefzaoui/misterdownloadmanager") }
                5 -> AboutRow(tr("Licenses and credits"), R.drawable.glyph_info, shape) { onOpenUrl("https://github.com/anefzaoui/misterdownloadmanager/blob/main/ATTRIBUTION.md") }
                6 -> AboutRow(tr("Privacy policy"), R.drawable.glyph_open, shape) { onOpenUrl("https://misterdownloadmanager.com/privacy.html") }
                else -> AboutRow(tr("Report a problem"), R.drawable.glyph_warn, shape) { onOpenUrl("https://github.com/anefzaoui/misterdownloadmanager/issues/new?template=bug.yml") }
            }
        }
    }
}

@Composable
private fun AboutRow(label: String, @DrawableRes icon: Int, shape: Shape, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(onClick = onClick, shape = shape) {
        Icon(painterResource(icon), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingRow(
    spec: SettingSpec,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
) {
    val enabled = spec.enabledBy?.let { settings?.optBoolean(it, false) ?: false } ?: true
    when (spec) {
        is SettingSpec.Toggle -> ToggleSetting(spec, settings, onSettingChange, shape, enabled)
        is SettingSpec.Number -> NumberSetting(spec, settings, onSettingChange, shape, enabled)
        is SettingSpec.Text -> TextSetting(spec, settings, onSettingChange, shape, enabled = enabled)
        is SettingSpec.Choice -> ChoiceSetting(spec, settings, onSettingChange, shape, enabled)
        is SettingSpec.TextChoice -> TextChoiceSetting(spec, settings, onSettingChange, shape, enabled)
    }
}

@Composable
private fun ToggleSetting(
    spec: SettingSpec.Toggle,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    enabled: Boolean = true,
) {
    val checked = settings?.optBoolean(spec.key, false) ?: false
    SwitchRow(
        label = tr(spec.label),
        checked = checked,
        onCheckedChange = { onSettingChange(spec.key, it.toString()) },
        shape = shape,
        supporting = spec.supporting?.let { tr(it) },
        enabled = enabled,
    )
}

@Composable
private fun SettingsSubheading(title: String) {
    Text(
        tr(title),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun NumberSetting(
    spec: SettingSpec.Number,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    enabled: Boolean = true,
) {
    if (spec.stepper) {
        NumberStepperSetting(spec, settings, onSettingChange, shape, enabled)
        return
    }
    val current = settings?.opt(spec.key)?.toString() ?: ""
    var text by remember(spec.key, current) { mutableStateOf(current) }
    var saved by remember(spec.key, current) { mutableStateOf(current) }
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    fun commit() {
        if (text != saved) {
            saved = text
            onSettingChange(spec.key, text)
        }
    }
    LaunchedEffect(focused) {
        if (!focused) commit()
    }
    MdmCompactCard(shape = shape) {
        Text(
            tr(spec.label),
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        if (spec.unit != null) {
            Text(
                spec.unit,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }
        TextField(
            value = text,
            onValueChange = { v -> text = v.filter { it.isDigit() } },
            enabled = enabled,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.mdmTnum().copy(color = colors.onSurface),
            placeholder = {
                Text(
                    "0",
                    style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                    color = colors.onSurfaceVariant,
                )
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { commit(); focus.clearFocus() }),
            shape = RoundedCornerShape(10.dp),
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedContainerColor = colors.surfaceContainerHigh,
                    disabledContainerColor = colors.surfaceContainerHigh,
                    errorContainerColor = colors.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    disabledIndicatorColor = Color.Transparent,
                    errorIndicatorColor = Color.Transparent,
                    cursorColor = colors.primary,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                    disabledTextColor = colors.onSurfaceVariant,
                    errorTextColor = colors.onSurface,
                    focusedPlaceholderColor = colors.onSurfaceVariant,
                    unfocusedPlaceholderColor = colors.onSurfaceVariant,
                ),
            modifier = Modifier.width(96.dp).onFocusChanged { focused = it.isFocused },
        )
    }
}

@Composable
private fun NumberStepperSetting(
    spec: SettingSpec.Number,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    enabled: Boolean = true,
) {
    val current =
        (settings?.opt(spec.key)?.toString()?.toIntOrNull() ?: spec.min)
            .coerceIn(spec.min, spec.max)
    var value by remember(spec.key, current) { mutableStateOf(current) }
    val colors = MaterialTheme.colorScheme
    fun update(next: Int) {
        val clamped = next.coerceIn(spec.min, spec.max)
        if (clamped != value) {
            value = clamped
            onSettingChange(spec.key, clamped.toString())
        }
    }
    MdmCompactCard(shape = shape) {
        Text(
            tr(spec.label),
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StepperButton(label = "−", enabled = enabled && value > spec.min, onClick = { update(value - 1) })
            Text(
                value.toString(),
                style = MaterialTheme.typography.bodyMedium.mdmTnum().copy(color = if (enabled) colors.onSurface else colors.onSurfaceVariant),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 24.dp),
            )
            if (spec.unit != null) {
                Text(spec.unit, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
            StepperButton(label = "+", enabled = enabled && value < spec.max, onClick = { update(value + 1) })
        }
    }
}

@Composable
private fun StepperButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = if (enabled) colors.secondaryContainer else colors.surfaceContainerHigh,
        contentColor =
            if (enabled) colors.onSecondaryContainer
            else colors.onSurfaceVariant.copy(alpha = 0.48f),
        border = if (enabled) null else BorderStroke(1.dp, colors.outlineVariant),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TextSetting(
    spec: SettingSpec.Text,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    error: String? = null,
    enabled: Boolean = true,
) {
    val current = settings?.optString(spec.key, "") ?: ""
    var text by remember(spec.key, current) { mutableStateOf(current) }
    var saved by remember(spec.key, current) { mutableStateOf(current) }
    var focused by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    fun commit() {
        if (text != saved) {
            saved = text
            onSettingChange(spec.key, text)
        }
    }
    LaunchedEffect(focused) {
        if (!focused) commit()
    }
    MdmCompactCard(shape = shape) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    tr(spec.label),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                )
                if (error != null) {
                    Text(
                        error,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error,
                        maxLines = 3,
                    )
                }
            }
            TextField(
                value = text,
                onValueChange = { text = it },
                enabled = enabled,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
                visualTransformation =
                    if (spec.secret) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { commit(); focus.clearFocus() }),
                shape = RoundedCornerShape(10.dp),
                colors =
                    TextFieldDefaults.colors(
                        focusedContainerColor = colors.surfaceContainerHigh,
                        unfocusedContainerColor = colors.surfaceContainerHigh,
                        disabledContainerColor = colors.surfaceContainerHigh,
                        errorContainerColor = colors.surfaceContainerHigh,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent,
                        errorIndicatorColor = Color.Transparent,
                        cursorColor = colors.primary,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface,
                        disabledTextColor = colors.onSurfaceVariant,
                        errorTextColor = colors.onSurface,
                    ),
                modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            )
        }
    }
}


@Composable
private fun LoginsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit, onOpenCerts: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    val logins = settings?.optJSONArray("site_logins") ?: JSONArray()
    var showDialog by remember { mutableStateOf(false) }
    var editIndex by remember { mutableStateOf(-1) }
    var site by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    fun openEntry(index: Int) {
        val entry = if (index in 0 until logins.length()) logins.optJSONArray(index) else null
        site = entry?.optString(0).orEmpty()
        user = entry?.optString(1).orEmpty()
        pass = entry?.optString(2).orEmpty()
        editIndex = index
        showDialog = true
    }
    fun save(arr: JSONArray) = onSettingChange("site_logins", arr.toString())
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            tr("User names and passwords for servers/sites"),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        MdmGroupedColumn(count = logins.length() + 1) { index, shape ->
        if (index == logins.length()) {
            MdmCompactCard(onClick = { openEntry(-1) }, shape = shape) {
                Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(tr("Add login"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        } else {
            val entry = logins.optJSONArray(index)
            val host = entry?.optString(0).orEmpty()
            val who = entry?.optString(1).orEmpty()
            MdmCompactCard(onClick = { openEntry(index) }, shape = shape) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(host.ltrIsolated(), style = MaterialTheme.typography.bodyLarge)
                    if (who.isNotBlank()) Text(who, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                IconButton(
                    onClick = {
                        val next = JSONArray()
                        for (j in 0 until logins.length()) if (j != index) next.put(logins.get(j))
                        save(next)
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = tr("Delete login"), tint = colors.error, modifier = Modifier.size(18.dp))
                }
            }
        }
        }
        val certCount = settings?.optJSONArray("allowed_certs")?.length() ?: 0
        SubPageRow(
            label = tr("Allowed certificates"),
            summary =
                if (certCount == 1) tr("{n} certificate").replace("{n}", "1")
                else tr("{n} certificates").replace("{n}", certCount.toString()),
            icon = R.drawable.glyph_settings_certs,
            shape = RoundedCornerShape(20.dp),
            onClick = onOpenCerts,
        )
    }
    if (showDialog) {
        val editing = editIndex in 0 until logins.length()
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (editing) tr("Edit login") else tr("New login")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(site, "Site", { v: String -> site = v }),
                        Triple(user, "Username", { v: String -> user = v }),
                        Triple(pass, "Password", { v: String -> pass = v }),
                    ).forEach { (value, label, change) ->
                        TextField(
                            value = value,
                            onValueChange = change,
                            placeholder = { Text(tr(label)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.colors(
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
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = site.isNotBlank(),
                    onClick = {
                        val next = JSONArray()
                        for (j in 0 until logins.length()) {
                            if (j == editIndex) {
                                next.put(JSONArray().put(site.trim()).put(user).put(pass))
                            } else {
                                next.put(logins.get(j))
                            }
                        }
                        if (!editing) next.put(JSONArray().put(site.trim()).put(user).put(pass))
                        save(next)
                        showDialog = false
                    },
                ) { Text(if (editing) tr("Save") else tr("Add")) }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text(tr("Cancel")) } },
        )
    }
}

@Composable
private fun AccountsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit, onAddAccount: () -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("debrid_accounts") ?: JSONArray()
    fun save(next: JSONArray) = onSettingChange("debrid_accounts", next.toString())
    MdmGroupedColumn(count = arr.length() + 2) { index, shape ->
        if (index == arr.length()) {
            MdmCompactCard(onClick = onAddAccount, shape = shape) {
                Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(tr("Add an account"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        } else if (index == arr.length() + 1) {
            InfoRow(
                label = tr("Debrid service accounts"),
                supporting = tr("Download file-host links through these accounts"),
                value = arr.length().toString(),
                shape = shape,
            )
        } else {
            val o = arr.optJSONObject(index) ?: JSONObject()
            val service = o.optString("service").ifEmpty { "Service" }
            val user = o.optString("user")
            val state = o.optString("state")
            val enabled = o.optBoolean("enabled", true)
            MdmCompactCard(shape = shape) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(service, style = MaterialTheme.typography.bodyLarge)
                    val sub = listOf(user, state).filter { it.isNotBlank() }.joinToString(" · ")
                    if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                MdmSwitch(
                    checked = enabled,
                    onCheckedChange = { on ->
                        val next = JSONArray()
                        for (j in 0 until arr.length()) {
                            val item = arr.optJSONObject(j) ?: continue
                            if (j == index) next.put(JSONObject(item.toString()).put("enabled", on)) else next.put(item)
                        }
                        save(next)
                    },
                )
                IconButton(
                    onClick = {
                        val next = JSONArray()
                        for (j in 0 until arr.length()) if (j != index) next.put(arr.get(j))
                        save(next)
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = tr("Remove account"), tint = colors.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun SiteRulesPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("site_rules") ?: JSONArray()
    var editing by remember { mutableStateOf<JSONObject?>(null) }
    MdmGroupedColumn(count = arr.length() + 1) { index, shape ->
        if (index == arr.length()) {
            MdmCompactCard(onClick = { editing = JSONObject() }, shape = shape) {
                Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(tr("Add a rule"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        } else {
            val o = arr.optJSONObject(index) ?: JSONObject()
            MdmCompactCard(
                onClick = { editing = JSONObject(o.toString()).put("_index", index) },
                shape = shape,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(o.optString("site").ltrIsolated(), style = MaterialTheme.typography.bodyLarge)
                    val parts = ArrayList<String>()
                    if (o.optString("user_agent").isNotBlank()) parts.add("User-Agent")
                    if (o.optBoolean("browser_like")) parts.add("Browser-like")
                    if (o.optJSONArray("headers")?.length() ?: 0 > 0) parts.add("headers")
                    if (parts.isNotEmpty()) Text(parts.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                IconButton(
                    onClick = {
                        val next = JSONArray()
                        for (j in 0 until arr.length()) if (j != index) next.put(arr.get(j))
                        onSettingChange("site_rules", next.toString())
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = tr("Delete rule"), tint = colors.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
    val edit = editing
    if (edit != null) {
        SiteRuleDialog(
            initial = edit,
            onDismiss = { editing = null },
            onSave = { rule ->
                val idx = edit.optInt("_index", -1)
                rule.remove("_index")
                val next = JSONArray()
                if (idx >= 0 && idx < arr.length()) {
                    for (j in 0 until arr.length()) next.put(if (j == idx) rule else arr.get(j))
                } else {
                    for (j in 0 until arr.length()) next.put(arr.get(j))
                    next.put(rule)
                }
                onSettingChange("site_rules", next.toString())
                editing = null
            },
        )
    }
}

@Composable
private fun SiteRuleDialog(initial: JSONObject, onDismiss: () -> Unit, onSave: (JSONObject) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var site by remember { mutableStateOf(initial.optString("site")) }
    var agent by remember { mutableStateOf(initial.optString("user_agent")) }
    var browserLike by remember { mutableStateOf(initial.optBoolean("browser_like")) }
    var headers by remember {
        val lines = ArrayList<String>()
        val arr = initial.optJSONArray("headers")
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val pair = arr.optJSONArray(i) ?: continue
                lines.add(pair.optString(0) + ": " + pair.optString(1))
            }
        }
        mutableStateOf(lines.joinToString("\n"))
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Site rule")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(site, "Site") { v: String -> site = v },
                    Triple(agent, "User-Agent") { v: String -> agent = v },
                    Triple(headers, "Headers (one Name: value a line)") { v: String -> headers = v },
                ).forEach { (value, label, change) ->
                    TextField(
                        value = value,
                        onValueChange = change,
                        placeholder = { Text(label) },
                        singleLine = label != "Headers (one Name: value a line)",
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = colors.surfaceContainerHigh,
                            unfocusedContainerColor = colors.surfaceContainerHigh,
                            disabledContainerColor = colors.surfaceContainerHigh,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            disabledIndicatorColor = Color.Transparent,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                SwitchRow("Connect as a browser does", browserLike, { browserLike = it }, RoundedCornerShape(14.dp))
            }
        },
        confirmButton = {
            TextButton(
                enabled = site.isNotBlank(),
                onClick = {
                    val rule = JSONObject(initial.toString())
                    rule.put("site", site.trim())
                    rule.put("user_agent", agent)
                    rule.put("browser_like", browserLike)
                    val arr = JSONArray()
                    headers.lines().forEach { line ->
                        val at = line.indexOf(':')
                        if (at > 0) {
                            arr.put(JSONArray().put(line.substring(0, at).trim()).put(line.substring(at + 1).trim()))
                        }
                    }
                    rule.put("headers", arr)
                    onSave(rule)
                },
            ) { Text(tr("Save")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@Composable
private fun AllowedCertsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("allowed_certs") ?: JSONArray()
    var removing by remember { mutableStateOf<Int?>(null) }
    if (arr.length() == 0) {
        InfoRow(label = tr("No certificates allowed"), shape = RoundedCornerShape(20.dp))
    } else {
        MdmGroupedColumn(count = arr.length()) { index, shape ->
            val o = arr.optJSONObject(index) ?: JSONObject()
            val host = o.optString("host")
            val port = o.optInt("port")
            val problem = o.optString("problem")
            MdmCompactCard(shape = shape) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text((if (port > 0) "$host:$port" else host).ltrIsolated(), style = MaterialTheme.typography.bodyLarge)
                    if (problem.isNotBlank()) Text(problem, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                IconButton(onClick = { removing = index }, modifier = Modifier.size(40.dp)) {
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = tr("Remove certificate"), tint = colors.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
    val at = removing
    if (at != null) {
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(tr("Remove this certificate?")) },
            text = { Text(tr("The site will be asked about its certificate again.")) },
            confirmButton = {
                TextButton(onClick = {
                    val next = JSONArray()
                    for (j in 0 until arr.length()) if (j != at) next.put(arr.get(j))
                    onSettingChange("allowed_certs", next.toString())
                    removing = null
                }) { Text(tr("Remove"), color = colors.error) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(tr("Cancel")) } },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NotificationSettingsPage(notificationsOn: Boolean) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    MdmGroupedColumn(count = 1) { _, shape ->
        MdmCompactCard(
            onClick = {
                val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                runCatching { context.startActivity(i) }
            },
            shape = shape,
        ) {
            Surface(
                modifier = Modifier.size(36.dp),
                shape = MaterialShapes.Cookie12Sided.toShape(),
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painterResource(R.drawable.glyph_settings_notifications),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    tr("Android's notification settings"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface,
                )
                Text(
                    if (notificationsOn) tr("On: how downloads go, and when they finish or fail")
                    else tr("Off: you won't see how downloads go, and Android may stop them when you leave the app"),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (notificationsOn) colors.onSurfaceVariant else colors.error,
                )
            }
            Icon(
                painterResource(R.drawable.glyph_chevron),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String? = null,
    supporting: String? = null,
    shape: Shape,
) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(shape = shape) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (supporting != null) {
                Text(
                    supporting.ltrIsolated(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        if (value != null) {
            Text(
                value.ltrIsolated(),
                style = MaterialTheme.typography.bodyMedium.mdmTnum(),
                color = colors.onSurfaceVariant,
                maxLines = 2,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeSelectorRow(
    mode: MdmThemeMode,
    onModeChange: (MdmThemeMode) -> Unit,
    shape: Shape,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shape,
        color = colors.surfaceContainer,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(tr("Theme"), style = MaterialTheme.typography.bodyLarge, color = colors.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MdmThemeMode.entries.forEach { option ->
                    val selected = option == mode
                    val label =
                        tr(
                            when (option) {
                                MdmThemeMode.System -> "Follow the phone"
                                MdmThemeMode.Light -> "Light"
                                MdmThemeMode.Dark -> "Dark"
                            }
                        )
                    Surface(
                        onClick = { onModeChange(option) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
                        border =
                            BorderStroke(
                                if (selected) 2.dp else 1.dp,
                                if (selected) colors.primary else colors.outlineVariant,
                            ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ThemePreview(option)
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMediumEmphasized,
                                color = if (selected) colors.primary else colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemePreview(option: MdmThemeMode) {
    val lightBg = Color(0xFFF7F5FA)
    val lightLine = Color(0xFF49454F)
    val darkBg = Color(0xFF1B1B1F)
    val darkLine = Color(0xFFE6E1E5)
    val accent = MaterialTheme.colorScheme.primary
    val radius = RoundedCornerShape(10.dp)
    val page: @Composable (Color, Color, Modifier) -> Unit = { bg, line, modifier ->
        Column(
            modifier = modifier.background(bg, radius).padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.size(8.dp).background(accent, CircleShape))
                Box(Modifier.height(3.dp).weight(1f).background(line.copy(alpha = 0.55f), RoundedCornerShape(2.dp)))
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(line.copy(alpha = 0.35f), RoundedCornerShape(2.dp)))
            Box(Modifier.fillMaxWidth(0.7f).height(3.dp).background(line.copy(alpha = 0.35f), RoundedCornerShape(2.dp)))
            Box(Modifier.width(22.dp).height(7.dp).background(accent, RoundedCornerShape(4.dp)))
        }
    }
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(62.dp)
                .clip(radius)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), radius),
    ) {
        when (option) {
            MdmThemeMode.Light -> page(lightBg, lightLine, Modifier.fillMaxSize())
            MdmThemeMode.Dark -> page(darkBg, darkLine, Modifier.fillMaxSize())
            MdmThemeMode.System ->
                Row(modifier = Modifier.fillMaxSize()) {
                    page(lightBg, lightLine, Modifier.weight(1f).fillMaxHeight())
                    page(darkBg, darkLine, Modifier.weight(1f).fillMaxHeight())
                }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape,
    supporting: String? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(
        onClick = if (enabled) ({ onCheckedChange(!checked) }) else null,
        modifier =
            Modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                if (!enabled) disabled()
            },
        shape = shape,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (supporting != null) {
                Text(
                    supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        MdmSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}


@Composable
private fun LanguagePage(languages: JSONObject, onSetLanguage: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val current = languages.optString("current")
    val system = languages.optString("system")
    val arr = languages.optJSONArray("languages") ?: JSONArray()
    val needle = query.trim().lowercase()
    val items = ArrayList<JSONObject>()
    for (i in 0 until arr.length()) {
        val o = arr.optJSONObject(i) ?: continue
        if (needle.isEmpty() ||
            o.optString("native").lowercase().contains(needle) ||
            o.optString("english").lowercase().contains(needle) ||
            o.optString("code").lowercase().contains(needle)
        ) items.add(o)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(tr("Find"), color = colors.onSurfaceVariant) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedContainerColor = colors.surfaceContainerHigh,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = colors.primary,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                ),
            modifier = Modifier.fillMaxWidth(),
        )
        if (needle.isEmpty()) {
            MdmCompactCard(onClick = { onSetLanguage("") }, shape = RoundedCornerShape(14.dp)) {
                Surface(
                    modifier = Modifier.size(width = 28.dp, height = 21.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(R.drawable.glyph_globe),
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("System default"), style = MaterialTheme.typography.bodyLarge)
                    Text(system, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                if (current.isBlank()) Icon(painterResource(R.drawable.glyph_check), contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
            }
        }
        if (items.isEmpty()) {
            Text(
                tr("No language matches the search"),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }
        MdmGroupedColumn(count = items.size) { index, shape ->
            val o = items[index]
            val code = o.optString("code")
            val on = current.equals(code, ignoreCase = true)
            MdmCompactCard(onClick = { onSetLanguage(code) }, shape = shape) {
                val flag = mdmLanguageFlag(code)
                if (flag != null) {
                    Image(
                        painterResource(flag),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(width = 28.dp, height = 21.dp).clip(RoundedCornerShape(4.dp)),
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(width = 28.dp, height = 21.dp),
                        shape = RoundedCornerShape(4.dp),
                        color = colors.surfaceContainerHigh,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painterResource(R.drawable.glyph_globe),
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(o.optString("native").ifBlank { code }, style = MaterialTheme.typography.bodyLarge)
                    if (o.optString("english").isNotBlank()) {
                        Text(o.optString("english"), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
                if (on) Icon(painterResource(R.drawable.glyph_check), contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CategoryDialog(initial: JSONObject, onPickFolder: ((String, (String?) -> Unit) -> Unit)?, onDismiss: () -> Unit, onSave: (JSONObject) -> Unit, onDelete: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val key = initial.optString("key")
    val editable = initial.optBoolean("editable", true)
    var name by remember(initial) { mutableStateOf(initial.optString("name")) }
    var types by remember(initial) { mutableStateOf(initial.optString("types")) }
    var sites by remember(initial) { mutableStateOf(initial.optString("sites")) }
    var folder by remember(initial) { mutableStateOf(initial.optString("folder")) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(if (key.isBlank()) "Add category" else "Category properties")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(name, "Name") { v: String -> name = v },
                    Triple(types, "File types (MP4 MKV ...)") { v: String -> types = v },
                    Triple(sites, "Sites (a.com *.a.com)") { v: String -> sites = v },
                    Triple(folder, "Folder") { v: String -> folder = v },
                ).forEachIndexed { i, (value, label, change) ->
                    TextField(
                        value = value,
                        onValueChange = change,
                        enabled = editable || i == 3,
                        placeholder = { Text(label) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (i == 3 && onPickFolder != null) {
                        TextButton(onClick = { onPickFolder(folder) { picked -> if (!picked.isNullOrBlank()) folder = picked } }) {
                            Text(tr("Choose a folder"))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = key.isNotBlank() || name.isNotBlank(),
                onClick = {
                    val obj = JSONObject()
                    if (key.isNotBlank()) obj.put("key", key)
                    obj.put("name", name.trim())
                    obj.put("types", types.trim())
                    obj.put("sites", sites.trim())
                    obj.put("folder", folder.trim())
                    onSave(obj)
                },
            ) { Text(tr("Save")) }
        },
        dismissButton = {
            Row {
                if (key.isNotBlank() && editable) {
                    TextButton(onClick = { onDelete(key) }) { Text(tr("Delete"), color = colors.error) }
                }
                TextButton(onClick = onDismiss) { Text(tr("Cancel")) }
            }
        },
    )
}

@Composable
private fun AccountAddDialog(status: JSONObject?, onSignin: (String) -> Unit, onDismiss: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val services = listOf("TorBox", "Real-Debrid", "AllDebrid", "Premiumize", "Mega-Debrid")
    var service by remember { mutableStateOf(0) }
    var token by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val state = status?.optString("state").orEmpty()
    val busy = state == "busy" || state == "waiting"
    val byCode = service in 0..2
    val byPassword = service == 4
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Add an account")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Service"), style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    services.forEachIndexed { i, name ->
                        Surface(
                            onClick = { if (!busy) service = i },
                            shape = RoundedCornerShape(percent = 50),
                            color = if (service == i) colors.secondaryContainer else colors.surfaceContainerHigh,
                        ) { Text(name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) }
                    }
                }
                if (byPassword) {
                    TextField(user, { user = it }, singleLine = true, placeholder = { Text(tr("User name")) }, modifier = Modifier.fillMaxWidth())
                    TextField(password, { password = it }, singleLine = true, placeholder = { Text(tr("Password")) }, modifier = Modifier.fillMaxWidth())
                    TextButton(
                        enabled = !busy && user.isNotBlank() && password.isNotEmpty(),
                        onClick = {
                            onSignin(JSONObject().put("service", service).put("mode", "password").put("user", user).put("password", password).toString())
                        },
                    ) { Text(tr("Sign in")) }
                } else if (byCode) {
                    TextButton(
                        enabled = !busy,
                        onClick = { onSignin(JSONObject().put("service", service).put("mode", "code").toString()) },
                    ) { Text(tr("Sign in in the browser")) }
                }
                if (!byPassword) {
                    TextField(token, { token = it }, singleLine = true, placeholder = { Text(tr("API token")) }, modifier = Modifier.fillMaxWidth())
                    TextButton(
                        enabled = !busy && token.isNotBlank(),
                        onClick = { onSignin(JSONObject().put("service", service).put("mode", "token").put("token", token).toString()) },
                    ) { Text(tr("Sign in with token")) }
                }
                when (state) {
                    "busy" -> Text(tr("Asking the service..."), style = MaterialTheme.typography.bodyMedium)
                    "waiting" -> {
                        val code = status?.optString("code").orEmpty()
                        val page = status?.optString("page").orEmpty()
                        val left = status?.optLong("left") ?: 0
                        Text(code, style = MaterialTheme.typography.headlineMedium)
                        Text(
                            tr("Type this code at {page} and allow MDM; waiting for you (the code expires in {time}).")
                                .replace("{page}", page)
                                .replace("{time}", "${left / 60}:${String.format(Locale.US, "%02d", left % 60)}"),
                            style = MaterialTheme.typography.bodySmall,
                        )
                        TextButton(onClick = {
                            context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("code", code))
                        }) { Text(tr("Copy code")) }
                    }
                    "failed" -> Text(status?.optString("error").orEmpty(), style = MaterialTheme.typography.bodyMedium, color = colors.error)
                    "done" -> Text(tr("Signed in as {user} ({state})").replace("{user}", status?.optString("user").orEmpty()).replace("{state}", status?.optString("state_text").orEmpty()), style = MaterialTheme.typography.bodyMedium, color = colors.primary)
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(tr("Close")) } },
    )
}


@Composable
private fun ExceptionsEditor(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("conn_exceptions") ?: JSONArray()
    var editing by remember { mutableStateOf<JSONObject?>(null) }
    var editingIndex by remember { mutableStateOf(-1) }
    Text(tr("Server exceptions"), style = MaterialTheme.typography.titleSmall, color = colors.primary, modifier = Modifier.padding(horizontal = 4.dp))
    MdmGroupedColumn(count = arr.length() + 1) { index, shape ->
        if (index == arr.length()) {
            MdmCompactCard(onClick = { editingIndex = -1; editing = JSONObject().put("host", "").put("count", 8) }, shape = shape) {
                Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text(tr("Add an exception"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        } else {
            val pair = arr.optJSONArray(index)
            val host = pair?.optString(0).orEmpty()
            val count = pair?.optInt(1) ?: 8
            MdmCompactCard(onClick = {
                editingIndex = index
                editing = JSONObject().put("host", host).put("count", count)
            }, shape = shape) {
                Text(host.ltrIsolated(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text(count.toString(), style = MaterialTheme.typography.bodyMedium.mdmTnum(), color = colors.onSurfaceVariant)
            }
        }
    }
    editing?.let { edit ->
        var host by remember(edit) { mutableStateOf(edit.optString("host")) }
        var count by remember(edit) { mutableStateOf(edit.optInt("count", 8).toString()) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(tr("Connections to a server")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(host, { host = it }, singleLine = true, placeholder = { Text(tr("Server (e.g. *.example.com)")) }, modifier = Modifier.fillMaxWidth())
                    TextField(count, { count = it.filter(Char::isDigit) }, singleLine = true, placeholder = { Text(tr("Number of connections")) }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    enabled = host.isNotBlank() && count.toIntOrNull() != null,
                    onClick = {
                        val next = JSONArray()
                        for (j in 0 until arr.length()) {
                            if (j == editingIndex) {
                                next.put(JSONArray().put(host.trim()).put(count.toInt()))
                            } else {
                                next.put(arr.get(j))
                            }
                        }
                        if (editingIndex < 0 || editingIndex >= arr.length()) {
                            next.put(JSONArray().put(host.trim()).put(count.toInt()))
                        }
                        onSettingChange("conn_exceptions", next.toString())
                        editing = null
                    },
                ) { Text(tr("Save")) }
            },
            dismissButton = {
                Row {
                    if (editingIndex >= 0 && editingIndex < arr.length()) {
                        TextButton(onClick = {
                            val next = JSONArray()
                            for (j in 0 until arr.length()) if (j != editingIndex) next.put(arr.get(j))
                            onSettingChange("conn_exceptions", next.toString())
                            editing = null
                        }) { Text(tr("Delete"), color = colors.error) }
                    }
                    TextButton(onClick = { editing = null }) { Text(tr("Cancel")) }
                }
            },
        )
    }
}


@Composable
private fun ChoiceSetting(
    spec: SettingSpec.Choice,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val current = settings?.optInt(spec.key, spec.options.firstOrNull()?.first ?: 0)
    var open by remember { mutableStateOf(false) }
    val label = tr(spec.options.firstOrNull { it.first == current }?.second ?: current.toString())
    MdmCompactCard(onClick = if (enabled) ({ open = true }) else null, shape = shape) {
        if (label.length > 16) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    tr(spec.label),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                )
                Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        } else {
            Text(
                tr(spec.label),
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(tr(spec.label)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    spec.options.forEach { (value, name) ->
                        Surface(
                            onClick = {
                                onSettingChange(spec.key, value.toString())
                                open = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (value == current) colors.secondaryContainer else colors.surfaceContainerHigh,
                        ) {
                            Text(
                                tr(name),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text(tr("Cancel")) } },
        )
    }
}

@Composable
private fun TextChoiceSetting(
    spec: SettingSpec.TextChoice,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val fallback = spec.options.firstOrNull()?.first ?: ""
    val current = settings?.optString(spec.key, fallback).orEmpty().ifEmpty { fallback }
    var open by remember { mutableStateOf(false) }
    val label = spec.options.firstOrNull { it.first == current }?.second ?: current
    val display = tr(label)
    MdmCompactCard(onClick = if (enabled) ({ open = true }) else null, shape = shape) {
        if (display.length > 16) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    tr(spec.label),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                )
                Text(display, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
            }
        } else {
            Text(
                tr(spec.label),
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(display, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(tr(spec.label)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    spec.options.forEach { (value, name) ->
                        Surface(
                            onClick = {
                                onSettingChange(spec.key, value)
                                open = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (value == current) colors.secondaryContainer else colors.surfaceContainerHigh,
                        ) {
                            Text(
                                tr(name),
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { open = false }) { Text(tr("Cancel")) } },
        )
    }
}

/** An IPv4 address as typed (four numbers 0-255). */
private fun looksLikeIpv4(s: String): Boolean {
    val parts = s.split('.')
    if (parts.size != 4) return false
    return parts.all { p -> p.isNotEmpty() && p.length <= 3 && p.all { it.isDigit() } && (p.toIntOrNull() ?: 256) in 0..255 }
}

/** An IPv6 address as typed (hex digits, colons, and possibly a dotted IPv4 tail). */
private fun looksLikeIpv6(s: String): Boolean {
    if (!s.contains(':')) return false
    return s.all { it.isDigit() || it in 'a'..'f' || it in 'A'..'F' || it == ':' || it == '.' }
}

/** An IP address with an optional port, as `parse_servers` in the engine reads them. */
private fun looksLikeIpAddress(token: String): Boolean {
    val t = token.trim()
    if (t.isEmpty()) return false
    if (t.startsWith("[")) {
        val close = t.indexOf(']')
        if (close <= 1) return false
        val host = t.substring(1, close)
        val rest = t.substring(close + 1)
        if (rest.isNotEmpty() && !(rest.startsWith(":") && rest.drop(1).isNotEmpty() && rest.drop(1).all { it.isDigit() })) return false
        return looksLikeIpv6(host)
    }
    if (looksLikeIpv4(t) || looksLikeIpv6(t)) return true
    val at = t.lastIndexOf(':')
    if (at > 0 && t.count { it == ':' } == 1) {
        val port = t.substring(at + 1)
        return looksLikeIpv4(t.substring(0, at)) && port.isNotEmpty() && port.all { it.isDigit() }
    }
    return false
}

/** A short hint under a DNS field when what is typed can't work; null when it can. */
@Composable
private fun dnsFieldError(key: String, settings: JSONObject?): String? {
    if (settings == null) return null
    val provider = settings.optString("dns_provider", "cloudflare").trim().ifEmpty { "cloudflare" }
    val mode = settings.optInt("dns_mode", 0)
    val custom = provider == "custom"
    return when (key) {
        "dns_nextdns_id" -> {
            if (provider != "nextdns") {
                null
            } else {
                val id = settings.optString("dns_nextdns_id").trim()
                when {
                    id.isEmpty() -> tr("Type the NextDNS configuration ID.")
                    id.length != 6 || !id.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' } ->
                        tr("A NextDNS configuration ID is six letters and digits (0-9, a-f).")
                    else -> null
                }
            }
        }
        "dns_servers" -> {
            // A preset service brings its own servers; only "custom" reads this field.
            if (!custom) {
                null
            } else {
                val raw = settings.optString("dns_servers").trim()
                if (raw.isEmpty()) {
                    if (mode == 1 || mode == 2) tr("Type at least one server address.") else null
                } else {
                    val bad =
                        raw.split(' ', ',', ';', '\n', '\t')
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .firstOrNull { !looksLikeIpAddress(it) }
                    if (bad != null) "\"$bad\" isn't an IP address." else null
                }
            }
        }
        "dns_doh_url" -> {
            // A preset service brings its own address; only "custom" reads this field.
            if (!custom) {
                null
            } else {
                val url = settings.optString("dns_doh_url").trim()
                when {
                    url.isEmpty() -> if (mode == 3) tr("Type the server's https:// address.") else null
                    !url.startsWith("https://", ignoreCase = true) -> tr("Type the server's https:// address.")
                    else -> null
                }
            }
        }
        else -> null
    }
}

