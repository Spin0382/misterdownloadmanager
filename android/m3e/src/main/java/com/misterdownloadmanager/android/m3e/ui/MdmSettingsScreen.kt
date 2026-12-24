package com.misterdownloadmanager.android.m3e.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
    Helpers("Helpers", R.drawable.glyph_settings_helpers),
    Archives("Archives", R.drawable.glyph_settings_archives),
    Grabber("Link grabber", R.drawable.glyph_settings_grabber),
    Browser("Browser", R.drawable.glyph_settings_browser),
    Notifications("Notifications", R.drawable.glyph_settings_notifications),
    Appearance("Appearance", R.drawable.glyph_settings_appearance),
    Language("Language", R.drawable.glyph_settings_language),
    Proxy("Proxy / Socks", R.drawable.glyph_settings_proxy),
    Logins("Site logins", R.drawable.glyph_settings_logins),
    Accounts("Accounts", R.drawable.glyph_settings_accounts),
    SiteRules("Site rules", R.drawable.glyph_settings_site_rules),
    Certs("Allowed certificates", R.drawable.glyph_settings_certs),
    Transfer("Export and import", R.drawable.glyph_settings_transfer),
    About("About", R.drawable.glyph_settings_about),
}

private data class SettingsGroup(val title: String, val sections: List<MdmSettingsSection>)

private val settingsGroups =
    listOf(
        SettingsGroup(
            "Application",
            listOf(
                MdmSettingsSection.General,
                MdmSettingsSection.Downloads,
                MdmSettingsSection.Torrents,
                MdmSettingsSection.Videos,
                MdmSettingsSection.Archives,
                MdmSettingsSection.Grabber,
                MdmSettingsSection.Helpers,
                MdmSettingsSection.Appearance,
                MdmSettingsSection.Language,
            ),
        ),
        SettingsGroup(
            "Browser & network",
            listOf(
                MdmSettingsSection.Browser,
                MdmSettingsSection.Connection,
                MdmSettingsSection.Proxy,
            ),
        ),
        SettingsGroup(
            "Privacy & accounts",
            listOf(
                MdmSettingsSection.Notifications,
                MdmSettingsSection.Logins,
                MdmSettingsSection.Accounts,
                MdmSettingsSection.SiteRules,
                MdmSettingsSection.Certs,
            ),
        ),
        SettingsGroup(
            "Data & app",
            listOf(MdmSettingsSection.Transfer, MdmSettingsSection.About),
        ),
    )

private val desktopGeneralKeys =
    setOf(
        "hold_popups",
        "double_click_open",
        "exit_when_all_done",
        "launch_on_startup",
        "minimize_to_tray",
        "close_to_tray",
        "tray_panel",
        "advanced_integration",
    )

private val desktopDownloadKeys =
    setOf(
        "show_progress",
        "show_progress_minimized",
        "stack_download_windows",
        "progress_details",
    )

private sealed interface SettingSpec {
    val label: String
    val key: String
    data class Toggle(
        override val label: String,
        override val key: String,
        val supporting: String? = null,
    ) : SettingSpec
    data class Number(
        override val label: String,
        override val key: String,
        val stepper: Boolean = false,
        val min: Int = 0,
        val max: Int = 20,
    ) : SettingSpec
    data class Text(
        override val label: String,
        override val key: String,
        /** Shown as dots while typing (a password); the value is stored as typed. */
        val secret: Boolean = false,
    ) : SettingSpec
    data class Choice(
        override val label: String,
        override val key: String,
        val options: List<Pair<Int, String>>,
    ) : SettingSpec

    /** A choice whose values are strings (e.g. `proxy_kind`: "http", "socks5"), not numbers. */
    data class TextChoice(
        override val label: String,
        override val key: String,
        val options: List<Pair<String, String>>,
    ) : SettingSpec
}

private val sectionSpecs: Map<MdmSettingsSection, List<SettingSpec>> =
    mapOf(
        MdmSettingsSection.General to
            listOf(
                SettingSpec.Toggle("Clipboard links", "clipboard_autostart", supporting = "Offer to download copied links"),
                SettingSpec.Toggle("Show Download complete dialog", "show_complete"),
                SettingSpec.Toggle("Hold pop-ups while full-screen", "hold_popups"),
                SettingSpec.Toggle("Double-click opens the download", "double_click_open"),
                SettingSpec.Toggle("Keep private downloads", "keep_private_downloads", supporting = "Keep private-window downloads in the list after the app closes. When off, they stay in memory only and are gone after the app closes."),
                SettingSpec.Toggle("Record download statistics", "stats_record"),
                SettingSpec.Toggle("Exit when all downloads finish", "exit_when_all_done"),
                SettingSpec.Toggle("Start with the system", "launch_on_startup"),
                SettingSpec.Toggle("Minimize to the notification area", "minimize_to_tray"),
                SettingSpec.Toggle("Close to the notification area", "close_to_tray"),
                SettingSpec.Toggle("Tray panel on click", "tray_panel"),
                SettingSpec.Toggle("Advanced integration", "advanced_integration"),
            ),
        MdmSettingsSection.Connection to
            listOf(
                SettingSpec.Number("Connections per download", "max_connections"),
                SettingSpec.Toggle("Limit the download speed", "speed_limit_on"),
                SettingSpec.Number("Speed limit (KB/s)", "speed_limit_kb"),
                SettingSpec.Toggle("Limit all downloads together", "global_limit_on"),
                SettingSpec.Number("Total speed limit (KB/s)", "global_limit_kb"),
                SettingSpec.Toggle("Download limits", "limits_on"),
                SettingSpec.Number("Download limit (MB)", "limits_mb"),
                SettingSpec.Number("Every (hours)", "limits_hours"),
                SettingSpec.Toggle("Passive FTP", "ftp_passive"),
                SettingSpec.Toggle("Allow more than 32 connections", "many_connections"),
                SettingSpec.Toggle("Limit only while active", "global_only_active"),
                SettingSpec.Toggle("Turn on limiter at startup", "limiter_on_startup"),
                SettingSpec.Toggle("DNS fallback", "dns_fallback"),
                SettingSpec.Choice(
                    "DNS",
                    "dns_mode",
                    listOf(0 to "System", 1 to "Plain DNS", 2 to "DNS over TLS", 3 to "DNS over HTTPS"),
                ),
                // The engine's DNS presets (mdm_engine::dns::PRESETS) plus "custom" for another DNS.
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
                SettingSpec.Text("User-Agent", "user_agent"),
            ),
        MdmSettingsSection.Torrents to
            listOf(
                SettingSpec.Toggle("Keep sharing after downloads finish", "torrent_keep_sharing"),
                SettingSpec.Toggle("Accept incoming connections", "torrent_incoming"),
                SettingSpec.Toggle("Map the port on the router (UPnP)", "torrent_upnp"),
                SettingSpec.Toggle("Find peers through the DHT", "torrent_dht"),
                SettingSpec.Toggle("Local peer discovery", "torrent_lsd"),
                SettingSpec.Toggle("uTP connections", "torrent_utp"),
                SettingSpec.Toggle("Limit upload speed", "torrent_upload_on"),
                SettingSpec.Number("Upload limit (KB/s)", "torrent_upload_kb"),
                SettingSpec.Toggle("Stop at share ratio", "torrent_stop_ratio_on"),
                SettingSpec.Number("Share ratio (%)", "torrent_stop_ratio"),
                SettingSpec.Toggle("Pause on metered networks", "torrent_metered_pause"),
                SettingSpec.Toggle("Add public trackers", "torrent_public_trackers"),
                SettingSpec.Toggle("Stop after a time", "torrent_stop_minutes_on"),
                SettingSpec.Number("Stop after (minutes)", "torrent_stop_minutes"),
                SettingSpec.Toggle("Stop after seeds", "torrent_stop_seeds_on"),
                SettingSpec.Number("Stop after (seeds)", "torrent_stop_seeds"),
                SettingSpec.Toggle("Create a folder per torrent", "torrent_create_folder"),
                SettingSpec.Toggle("Stop idle torrents", "torrent_stop_idle"),
                SettingSpec.Toggle("Use proxy for torrents", "torrent_proxy"),
                SettingSpec.Text("Watched folder for .torrent files", "torrent_watch_dir"),
                SettingSpec.Toggle("Quiet torrent watch folder", "torrent_watch_quiet"),
            ),
        MdmSettingsSection.Videos to
            listOf(
                SettingSpec.Toggle("Embed chapters", "video_chapters"),
                SettingSpec.Toggle("Split into chapters", "video_split_chapters"),
                SettingSpec.Toggle("Thumbnail as audio cover", "video_cover"),
                SettingSpec.Toggle("Video download panel", "video_panel"),
                SettingSpec.Toggle("Use yt-dlp config", "ytdlp_config"),
                SettingSpec.Text("Audio language", "video_sound_language"),
            ),
        MdmSettingsSection.Archives to
            listOf(
                SettingSpec.Toggle("Extract archives when downloads complete", "extract_auto"),
                SettingSpec.Toggle("Delete archive after extraction", "extract_delete"),
                SettingSpec.Toggle("Extract in place", "extract_in_place"),
                SettingSpec.Toggle("Test archives after download", "test_archives"),
                SettingSpec.Number("Test archives larger than (GB)", "test_archives_gb"),
                SettingSpec.Text("Archive passwords", "archive_passwords"),
                SettingSpec.Text("7-Zip path", "seven_zip_path"),
            ),
        MdmSettingsSection.Grabber to
            listOf(
                SettingSpec.Toggle("Check links when they arrive", "grabber_check"),
                SettingSpec.Toggle("Hide web pages", "grabber_hide_pages"),
                SettingSpec.Toggle("Add files of a page", "add_url_page_files"),
                SettingSpec.Number("Subfolder depth", "grabber_depth"),
                SettingSpec.Text("Only these file types", "grabber_types"),
            ),
        MdmSettingsSection.Proxy to
            listOf(
                SettingSpec.Toggle("Use proxy from browser request", "proxy_from_browser"),
                SettingSpec.Toggle("HTTP proxy", "proxy_http"),
                SettingSpec.Toggle("HTTPS proxy", "proxy_https"),
                SettingSpec.Toggle("FTP proxy", "proxy_ftp"),
                SettingSpec.Toggle("Resolve DNS through the proxy", "proxy_remote_dns"),
                SettingSpec.Text("Host", "proxy_host"),
                SettingSpec.Text("Port", "proxy_port"),
                SettingSpec.Text("User", "proxy_user"),
                SettingSpec.Choice(
                    "Proxy mode",
                    "proxy_mode",
                    listOf(0 to "None", 1 to "System", 2 to "Automatic script", 3 to "Manual"),
                ),
                // ProxyKind serializes as a lowercase string (settings.rs); set_setting stores a
                // string setting as typed, so these values parse straight back into the enum.
                SettingSpec.TextChoice(
                    "Proxy type",
                    "proxy_kind",
                    listOf("http" to "HTTP", "https" to "HTTPS", "socks5" to "SOCKS5", "socks4" to "SOCKS4"),
                ),
                SettingSpec.Text("Script address", "proxy_script"),
                SettingSpec.Text("Proxy password", "proxy_pass", secret = true),
            ),
    )

private val sectionKeywords: Map<MdmSettingsSection, List<String>> =
    mapOf(
        MdmSettingsSection.General to listOf("clipboard", "delete", "confirm", "popup", "statistics", "exit"),
        MdmSettingsSection.Downloads to listOf("save to", "folder", "wifi", "save", "retry", "download", "delete", "deletion"),
        MdmSettingsSection.Connection to listOf("speed", "limit", "connections", "ftp", "proxy"),
        MdmSettingsSection.Torrents to listOf("share", "dht", "upnp", "upload", "magnet", "torrent"),
        MdmSettingsSection.Videos to listOf("chapters", "cover", "video"),
        MdmSettingsSection.Helpers to listOf("helpers", "yt-dlp", "ffmpeg", "gallery-dl", "node"),
        MdmSettingsSection.Archives to listOf("extract", "zip", "rar", "archive"),
        MdmSettingsSection.Grabber to listOf("links", "grabber", "pages"),
        MdmSettingsSection.Browser to listOf("ads", "trackers", "search engine", "adblock"),
        MdmSettingsSection.Notifications to listOf("notifications", "sound"),
        MdmSettingsSection.Appearance to listOf("theme", "amoled", "dark", "light", "black", "look"),
        MdmSettingsSection.Language to listOf("language", "idioma", "english"),
        MdmSettingsSection.Proxy to listOf("proxy", "socks", "dns", "host", "port"),
        MdmSettingsSection.Logins to listOf("logins", "password", "site"),
        MdmSettingsSection.Accounts to listOf("accounts", "debrid"),
        MdmSettingsSection.SiteRules to listOf("rules", "site"),
        MdmSettingsSection.Certs to listOf("certificates", "certs", "https"),
        MdmSettingsSection.Transfer to listOf("export", "import", "backup"),
        MdmSettingsSection.About to listOf("version", "license", "updates", "about"),
    )

private fun sectionMatches(section: MdmSettingsSection, query: String): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    if (section.title.contains(q, ignoreCase = true)) return true
    if (sectionKeywords[section].orEmpty().any { it.contains(q, ignoreCase = true) }) return true
    return sectionSpecs[section].orEmpty().any {
        it.label.contains(q, ignoreCase = true) || it.key.contains(q, ignoreCase = true)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MdmSettingsScreen(
    onTab: (MdmTab) -> Unit = {},
    startSection: MdmSettingsSection? = null,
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
    helpers: JSONObject = JSONObject(),
    onHelperInstall: (String) -> Unit = {},
    onCategorySave: (String) -> Unit = {},
    onCategoryDelete: (String) -> Unit = {},
    onSetLanguage: (String) -> Unit = {},
    onAccountSignin: (String) -> Unit = {},
    onAccountReset: () -> Unit = {},
    onOpenBrowserSettings: () -> Unit = {},
    onPickFolder: ((String, (String?) -> Unit) -> Unit)? = null,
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
    val versionName =
        remember {
            runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
                .getOrNull() ?: "—"
        }
    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var editCategory by remember { mutableStateOf<JSONObject?>(null) }
    var showAddAccount by remember { mutableStateOf(false) }
    var helpOpen by remember { mutableStateOf(false) }
    var sectionName by rememberSaveable { mutableStateOf(startSection?.name) }
    val section = sectionName?.let { name -> MdmSettingsSection.entries.firstOrNull { it.name == name } }
    val colors = MaterialTheme.colorScheme
    BackHandler(enabled = section != null) { sectionName = null }
    BackHandler(enabled = section == null && (searchOpen || query.isNotEmpty())) {
        searchOpen = false
        query = ""
    }

    if (section == null) {
        MdmShell(
            tab = MdmTab.Settings,
            onTab = onTab,
            notice = notice,
            topBarSearch =
                if (searchOpen) {
                    {
                        MdmSearchPill(
                            query = query,
                            onQueryChange = { query = it },
                            placeholder = tr("Search"),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                } else {
                    null
                },
            topBarAction = {
                Surface(
                    onClick = {
                        if (searchOpen) query = ""
                        searchOpen = !searchOpen
                    },
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            painterResource(R.drawable.glyph_search),
                            contentDescription = if (searchOpen) tr("Close search") else tr("Search settings"),
                            modifier = Modifier.size(22.dp),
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
                    val groups =
                        settingsGroups
                            .map { group ->
                                group to group.sections.filter { sectionMatches(it, query) }
                            }
                            .filter { it.second.isNotEmpty() }
                    if (groups.isEmpty()) {
                        Text(
                            tr("No settings found"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        groups.forEach { (group, visibleSections) ->
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    tr(group.title),
                                    style = MaterialTheme.typography.labelLargeEmphasized,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                )
                                MdmGroupedColumn(count = visibleSections.size) { index, shape ->
                                    val item = visibleSections[index]
                                    MdmCompactCard(onClick = { sectionName = item.name; query = "" }, shape = shape) {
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
                                        Text(
                                            tr(item.title),
                                            style = MaterialTheme.typography.titleMediumEmphasized,
                                            color = colors.onSurface,
                                            modifier = Modifier.weight(1f),
                                        )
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
                    MdmSettingsSection.General -> {
                        val specs =
                            sectionSpecs[MdmSettingsSection.General].orEmpty()
                                .filter { it.key !in desktopGeneralKeys }
                        MdmGroupedColumn(count = specs.size) { index, shape ->
                            SettingRow(specs[index], settings, onSettingChange, shape)
                        }
                    }
                    MdmSettingsSection.Downloads ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // The engine overwrites name/types/sites with what the patch carries, so a
                        // folder-only change sends the whole category as it is now.
                        fun saveCategoryFolder(c: JSONObject, folder: String) {
                            val patch = JSONObject(c.toString())
                            patch.put("folder", folder)
                            patch.put("key", c.optString("key"))
                            patch.put("name", c.optString("name"))
                            patch.put("types", c.optString("types"))
                            patch.put("sites", c.optString("sites"))
                            onCategorySave(patch.toString())
                        }
                        val generalCategory =
                            (0 until categories.length())
                                .mapNotNull { categories.optJSONObject(it) }
                                .firstOrNull { it.optString("key") == "General" }
                                ?: categories.optJSONObject(0)
                        val generalFolder = generalCategory?.optString("folder").orEmpty()
                        val whenAddingSpecs =
                            listOf(
                                SettingSpec.Toggle("Ask before each download", "show_start_dialog"),
                                SettingSpec.Toggle("Add to the queue without starting", "only_add_to_queue"),
                            ).filter { it.key !in desktopDownloadKeys }
                        val whenResumingSpecs =
                            listOf(
                                SettingSpec.Toggle("Resume even if the file changed on the server", "ignore_mtime"),
                                SettingSpec.Number("Retries for failed downloads", "retry_failed", stepper = true, max = 20),
                            ).filter { it.key !in desktopDownloadKeys }
                        val fileSpecs =
                            listOf(
                                SettingSpec.Toggle("One folder for all downloads", "one_folder"),
                                SettingSpec.Toggle("Show download progress window", "show_progress"),
                                SettingSpec.Toggle("Minimized progress window", "show_progress_minimized"),
                                SettingSpec.Toggle("Stack download windows", "stack_download_windows"),
                                SettingSpec.Toggle("Detailed progress", "progress_details"),
                                SettingSpec.Toggle("Remember the last folder per category", "change_folder_on_last"),
                                SettingSpec.Toggle("Set creation date", "set_creation_date", supporting = "Use the date the server reports as the file's creation date"),
                                SettingSpec.Toggle("Mark downloaded files", "mark_downloads", supporting = "Add the system's mark that the file came from the internet"),
                            ).filter { it.key !in desktopDownloadKeys }
                        val deleteSpecs =
                            listOf(
                                SettingSpec.Toggle("Confirm before deleting downloads", "confirm_delete"),
                                SettingSpec.Toggle("Delete unfinished files with the download", "delete_unfinished_files"),
                                SettingSpec.Toggle("Delete files on the phone too", "phone_delete_files"),
                                SettingSpec.Toggle("Delete finished files permanently", "delete_for_good"),
                            ).filter { it.key !in desktopDownloadKeys }
                        SettingsSubheading("When adding")
                        MdmGroupedColumn(count = whenAddingSpecs.size) { index, shape ->
                            SettingRow(whenAddingSpecs[index], settings, onSettingChange, shape)
                        }
                        SettingsSubheading("Errors and resuming")
                        MdmGroupedColumn(count = whenResumingSpecs.size) { index, shape ->
                            SettingRow(whenResumingSpecs[index], settings, onSettingChange, shape)
                        }
                        SettingsSubheading("Files")
                        MdmGroupedColumn(count = 1 + fileSpecs.size) { index, shape ->
                            if (index == 0) {
                                if (onPickFolder != null && generalCategory != null) {
                                    MdmCompactCard(
                                        onClick = {
                                            onPickFolder(generalFolder) { picked ->
                                                if (!picked.isNullOrBlank()) saveCategoryFolder(generalCategory, picked)
                                            }
                                        },
                                        shape = shape,
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(tr("Save to"), style = MaterialTheme.typography.bodyLarge)
                                            Text(
                                                generalFolder.ifBlank { "Download/MisterDownloadManager" }.ltrIsolated(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Icon(painterResource(R.drawable.glyph_folder), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                } else {
                                    MdmCompactCard(shape = shape) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(tr("Save to"), style = MaterialTheme.typography.bodyLarge)
                                            Text(
                                                generalFolder.ifBlank { "Download/MisterDownloadManager" }.ltrIsolated(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Icon(
                                            painterResource(R.drawable.glyph_folder),
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Icon(
                                            painterResource(R.drawable.glyph_chevron),
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            } else {
                                val spec = fileSpecs[index - 1]
                                val oneFolder = settings?.optBoolean("one_folder", false) == true
                                if (spec.key == "change_folder_on_last" && oneFolder) {
                                    ToggleSetting(
                                        spec =
                                            spec.copy(
                                                supporting =
                                                    "One folder for all downloads overrides this setting, so the last folder per category is not remembered.",
                                            ),
                                        settings = settings,
                                        onSettingChange = onSettingChange,
                                        shape = shape,
                                        enabled = false,
                                    )
                                } else {
                                    SettingRow(spec, settings, onSettingChange, shape)
                                }
                            }
                        }
                        SettingsSubheading("Deletion")
                        MdmGroupedColumn(count = deleteSpecs.size) { index, shape ->
                            SettingRow(deleteSpecs[index], settings, onSettingChange, shape)
                        }
                        SettingsSubheading("Categories")
                        MdmGroupedColumn(count = categories.length() + 1) { index, shape ->
                            if (index == categories.length()) {
                                MdmCompactCard(onClick = { editCategory = JSONObject() }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Add category"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                            } else {
                                val c = categories.optJSONObject(index) ?: JSONObject()
                                MdmCompactCard(onClick = { editCategory = c }, shape = shape) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(c.optString("name"), style = MaterialTheme.typography.bodyLarge)
                                        val sub = listOfNotNull(c.optString("folder").takeIf { it.isNotBlank() }, c.optString("types").takeIf { it.isNotBlank() }?.let { "tipos: $it" }).joinToString(" · ")
                                        if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                    }
                                    if (onPickFolder != null && c.optString("key").isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                onPickFolder(c.optString("folder")) { picked ->
                                                    if (!picked.isNullOrBlank()) saveCategoryFolder(c, picked)
                                                }
                                            },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(painterResource(R.drawable.glyph_folder), contentDescription = tr("Change folder"), tint = colors.primary, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        }
                    MdmSettingsSection.Connection ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            val specs = sectionSpecs[MdmSettingsSection.Connection].orEmpty()
                            MdmGroupedColumn(count = specs.size) { index, shape ->
                                when (val spec = specs[index]) {
                                    is SettingSpec.Toggle -> ToggleSetting(spec, settings, onSettingChange, shape)
                                    is SettingSpec.Number -> NumberSetting(spec, settings, onSettingChange, shape)
                                    is SettingSpec.Text ->
                                        TextSetting(
                                            spec,
                                            settings,
                                            onSettingChange,
                                            shape,
                                            error = dnsFieldError(spec.key, settings),
                                        )
                                    is SettingSpec.Choice -> ChoiceSetting(spec, settings, onSettingChange, shape)
                                    is SettingSpec.TextChoice -> TextChoiceSetting(spec, settings, onSettingChange, shape)
                                }
                            }
                            ExceptionsEditor(settings, onSettingChange)
                        }
                    MdmSettingsSection.Helpers ->
                        HelpersPage(helpers, onHelperInstall)
                    MdmSettingsSection.Language ->
                        LanguagePage(languages, onSetLanguage)
                    MdmSettingsSection.Appearance ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            when (index) {
                                0 ->
                                    ThemeSelectorRow(
                                        mode = themeMode,
                                        onModeChange = onThemeModeChange,
                                        shape = shape,
                                    )
                                else ->
                                    SwitchRow(
                                        label = tr("Pure black (AMOLED)"),
                                        checked = amoled,
                                        onCheckedChange = onAmoledChange,
                                        shape = shape,
                                    )
                            }
                        }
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
                    MdmSettingsSection.About ->
                        MdmGroupedColumn(count = 10) { index, shape ->
                            fun open(url: String) {
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                            when (index) {
                                0 -> InfoRow(label = tr("Version"), value = versionName, shape = shape)
                                1 -> InfoRow(label = tr("License"), value = "GPL-3.0", shape = shape)
                                2 -> MdmCompactCard(onClick = { helpOpen = true }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_info), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Help"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                3 -> MdmCompactCard(onClick = { open("https://github.com/anefzaoui/misterdownloadmanager/releases") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_download), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Check for updates"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                4 -> MdmCompactCard(onClick = { open("https://github.com/anefzaoui/misterdownloadmanager") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_globe), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Home page"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                5 -> MdmCompactCard(onClick = { open("https://github.com/anefzaoui/misterdownloadmanager") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_share), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Source code"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                6 -> MdmCompactCard(onClick = { open("https://github.com/anefzaoui/misterdownloadmanager/blob/main/ATTRIBUTION.md") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_info), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Licenses and credits"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                7 -> MdmCompactCard(onClick = { open("https://github.com/anefzaoui/misterdownloadmanager/blob/main/SECURITY.md") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_check), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Privacy policy"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                8 -> MdmCompactCard(onClick = { open("https://github.com/anefzaoui/misterdownloadmanager/issues/new?template=bug.yml") }, shape = shape) {
                                    Icon(painterResource(R.drawable.glyph_warn), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Report a problem"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                                else -> ToggleSetting(SettingSpec.Toggle("Check for updates weekly", "update_check"), settings, onSettingChange, shape)
                            }
                        }
                    MdmSettingsSection.Notifications -> NotificationSettingsPage()
                    MdmSettingsSection.Logins ->
                        LoginsPage(settings, onSettingChange)
                    MdmSettingsSection.Accounts ->
                        AccountsPage(settings, onSettingChange, onAddAccount = { showAddAccount = true })
                    MdmSettingsSection.SiteRules ->
                        SiteRulesPage(settings, onSettingChange)
                    MdmSettingsSection.Certs ->
                        AllowedCertsPage(settings, onSettingChange)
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
                                    Icon(painterResource(R.drawable.glyph_folder), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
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
                                    Icon(painterResource(R.drawable.glyph_share), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(tr("Paste settings from text"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    else -> {
                        val specs = sectionSpecs[section].orEmpty()
                        MdmGroupedColumn(count = specs.size) { index, shape ->
                            SettingRow(specs[index], settings, onSettingChange, shape)
                        }
                    }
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
private fun SettingRow(
    spec: SettingSpec,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
) {
    when (spec) {
        is SettingSpec.Toggle -> ToggleSetting(spec, settings, onSettingChange, shape)
        is SettingSpec.Number -> NumberSetting(spec, settings, onSettingChange, shape)
        is SettingSpec.Text -> TextSetting(spec, settings, onSettingChange, shape)
        is SettingSpec.Choice -> ChoiceSetting(spec, settings, onSettingChange, shape)
        is SettingSpec.TextChoice -> TextChoiceSetting(spec, settings, onSettingChange, shape)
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
private fun TonalCheckButton(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.size(40.dp),
        shape = CircleShape,
        color = colors.secondaryContainer,
        contentColor = colors.onSecondaryContainer,
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painterResource(R.drawable.glyph_check),
                contentDescription = tr("Save"),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun NumberSetting(
    spec: SettingSpec.Number,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
) {
    if (spec.stepper) {
        NumberStepperSetting(spec, settings, onSettingChange, shape)
        return
    }
    val current = settings?.opt(spec.key)?.toString() ?: ""
    var text by remember(spec.key, current) { mutableStateOf(current) }
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    MdmCompactCard(shape = shape) {
        Text(tr(spec.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        TextField(
            value = text,
            onValueChange = { v -> text = v.filter { it.isDigit() } },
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
            keyboardActions = KeyboardActions(onDone = { onSettingChange(spec.key, text); focus.clearFocus() }),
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
            modifier = Modifier.width(84.dp),
        )
        TonalCheckButton(onClick = { onSettingChange(spec.key, text); focus.clearFocus() })
    }
}

@Composable
private fun NumberStepperSetting(
    spec: SettingSpec.Number,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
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
        Text(tr(spec.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StepperButton(label = "−", enabled = value > spec.min, onClick = { update(value - 1) })
            Text(
                value.toString(),
                style = MaterialTheme.typography.bodyMedium.mdmTnum().copy(color = colors.onSurface),
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 24.dp),
            )
            StepperButton(label = "+", enabled = value < spec.max, onClick = { update(value + 1) })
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
        modifier = Modifier.size(36.dp),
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
                style = MaterialTheme.typography.titleMedium,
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
) {
    val current = settings?.optString(spec.key, "") ?: ""
    var text by remember(spec.key, current) { mutableStateOf(current) }
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    MdmCompactCard(shape = shape) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(tr(spec.label), style = MaterialTheme.typography.bodyLarge)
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
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface),
            visualTransformation =
                if (spec.secret) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSettingChange(spec.key, text); focus.clearFocus() }),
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
            modifier = Modifier.width(120.dp),
        )
        TonalCheckButton(onClick = { onSettingChange(spec.key, text); focus.clearFocus() })
    }
}


@Composable
private fun LoginsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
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
private fun CountPage(label: String, key: String, settings: JSONObject?) {
    val count = settings?.optJSONArray(key)?.length() ?: 0
    MdmGroupedColumn(count = 1) { _, shape ->
        InfoRow(label = label, value = count.toString(), shape = shape)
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
                Switch(
                    checked = enabled,
                    onCheckedChange = { on ->
                        val next = JSONArray()
                        for (j in 0 until arr.length()) {
                            val item = arr.optJSONObject(j) ?: continue
                            if (j == index) next.put(JSONObject(item.toString()).put("enabled", on)) else next.put(item)
                        }
                        save(next)
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = colors.onPrimary, checkedTrackColor = colors.primary),
                )
                IconButton(
                    onClick = {
                        val next = JSONArray()
                        for (j in 0 until arr.length()) if (j != index) next.put(arr.get(j))
                        save(next)
                    },
                    modifier = Modifier.size(36.dp),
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
                    modifier = Modifier.size(36.dp),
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
                IconButton(onClick = { removing = index }, modifier = Modifier.size(36.dp)) {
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

@Composable
private fun NotificationSettingsPage() {
    val context = LocalContext.current
    MdmGroupedColumn(count = 1) { _, shape ->
        MdmCompactCard(
            onClick = {
                val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                runCatching { context.startActivity(i) }
            },
            shape = shape,
        ) {
            Text(
                tr("Android notification settings"),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
            )
            Icon(
                painterResource(R.drawable.glyph_chevron),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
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
            Text(tr("Theme"), style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MdmThemeMode.entries.forEach { option ->
                    val selected = option == mode
                    val label =
                        tr(
                            when (option) {
                                MdmThemeMode.System -> "System"
                                MdmThemeMode.Light -> "Light"
                                MdmThemeMode.Dark -> "Dark"
                            }
                        )
                    Surface(
                        onClick = { onModeChange(option) },
                        modifier = Modifier.weight(1f),
                        shape = if (selected) CircleShape else RoundedCornerShape(14.dp),
                        color =
                            if (selected) colors.secondaryContainer
                            else colors.surfaceContainerHigh,
                        contentColor =
                            if (selected) colors.primary else colors.onSurfaceVariant,
                    ) {
                        Text(
                            label,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                        )
                    }
                }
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
                maxLines = 2,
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
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors =
                SwitchDefaults.colors(
                    checkedThumbColor = colors.onPrimary,
                    checkedTrackColor = colors.primary,
                    checkedBorderColor = colors.primary,
                    checkedIconColor = colors.primary,
                    uncheckedThumbColor = colors.outline,
                    uncheckedTrackColor = colors.surfaceContainerHighest,
                    uncheckedBorderColor = colors.outline,
                    uncheckedIconColor = colors.onSurfaceVariant,
                    disabledCheckedThumbColor = colors.onSurface.copy(alpha = 0.5f),
                    disabledCheckedTrackColor = colors.onSurface.copy(alpha = 0.12f),
                    disabledUncheckedThumbColor = colors.onSurface.copy(alpha = 0.4f),
                    disabledUncheckedTrackColor = colors.onSurface.copy(alpha = 0.12f),
                    disabledUncheckedBorderColor = colors.onSurface.copy(alpha = 0.2f),
                ),
            thumbContent =
                if (checked) {
                    {
                        Icon(
                            painterResource(R.drawable.glyph_check),
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                } else {
                    null
                },
        )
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
            placeholder = { Text(tr("Find")) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
        )
        if (needle.isEmpty()) {
            MdmCompactCard(onClick = { onSetLanguage("") }, shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr("System default"), style = MaterialTheme.typography.bodyLarge)
                    Text(system, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                }
                if (current.isBlank()) Icon(painterResource(R.drawable.glyph_check), contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
            }
        }
        MdmGroupedColumn(count = items.size) { index, shape ->
            val o = items[index]
            val code = o.optString("code")
            val on = current.equals(code, ignoreCase = true)
            MdmCompactCard(onClick = { onSetLanguage(code) }, shape = shape) {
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
) {
    val colors = MaterialTheme.colorScheme
    val current = settings?.optInt(spec.key, spec.options.firstOrNull()?.first ?: 0)
    var open by remember { mutableStateOf(false) }
    val label = spec.options.firstOrNull { it.first == current }?.second ?: current.toString()
    MdmCompactCard(onClick = { open = true }, shape = shape) {
        Text(tr(spec.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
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
                                name,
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
) {
    val colors = MaterialTheme.colorScheme
    val fallback = spec.options.firstOrNull()?.first ?: ""
    val current = settings?.optString(spec.key, fallback).orEmpty().ifEmpty { fallback }
    var open by remember { mutableStateOf(false) }
    val label = spec.options.firstOrNull { it.first == current }?.second ?: current
    MdmCompactCard(onClick = { open = true }, shape = shape) {
        Text(tr(spec.label), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(tr(label), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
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


@Composable
private fun HelpersPage(helpers: JSONObject, onInstall: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val tools = helpers.optJSONArray("tools") ?: JSONArray()
    val installing = helpers.optJSONArray("installing") ?: JSONArray()
    val busy = HashSet<String>()
    for (i in 0 until installing.length()) busy.add(installing.optString(i))
    val error = if (helpers.has("error") && !helpers.isNull("error")) helpers.optString("error") else ""
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        error.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = colors.error)
        }
        MdmGroupedColumn(count = tools.length()) { index, shape ->
            val t = tools.optJSONObject(index) ?: return@MdmGroupedColumn
            val id = t.optString("id")
            val installed = t.optBoolean("installed")
            val canInstall = t.optBoolean("can_install")
            val isBusy = id in busy
            MdmCompactCard(shape = shape) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(id, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        when {
                            isBusy -> tr("Installing…")
                            installed && t.optString("version").isNotBlank() -> t.optString("version")
                            installed -> tr("Installed")
                            else -> tr("Not installed")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (installed) colors.primary else colors.onSurfaceVariant,
                    )
                }
                if (canInstall) {
                    TextButton(enabled = !isBusy, onClick = { onInstall(id) }) {
                        Text(if (installed) tr("Update") else tr("Install"))
                    }
                }
            }
        }
        Text(
            helpers.optString("dir"),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
        )
    }
}
