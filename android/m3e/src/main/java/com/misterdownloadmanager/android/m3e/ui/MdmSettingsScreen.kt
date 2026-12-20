package com.misterdownloadmanager.android.m3e.ui

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.theme.mdmTnum
import org.json.JSONArray
import org.json.JSONObject

enum class MdmSettingsSection(val title: String, @DrawableRes val icon: Int) {
    General("General", R.drawable.glyph_sliders),
    Downloads("Downloads", R.drawable.glyph_download),
    Connection("Connection", R.drawable.glyph_wifi),
    Torrents("Torrents", R.drawable.glyph_share),
    Videos("Videos", R.drawable.glyph_video),
    Archives("Archives", R.drawable.glyph_folder),
    Grabber("Link grabber", R.drawable.glyph_search),
    Browser("Browser", R.drawable.glyph_globe),
    Notifications("Notifications", R.drawable.glyph_info),
    Appearance("Appearance", R.drawable.glyph_sun),
    Proxy("Proxy / Socks", R.drawable.glyph_wifi),
    Logins("Site logins", R.drawable.glyph_share),
    Accounts("Accounts", R.drawable.glyph_info),
    SiteRules("Site rules", R.drawable.glyph_globe),
    Certs("Allowed certificates", R.drawable.glyph_check),
    Transfer("Export and import", R.drawable.glyph_folder),
    About("About", R.drawable.glyph_info),
}

private sealed interface SettingSpec {
    val label: String
    val key: String
    data class Toggle(override val label: String, override val key: String) : SettingSpec
    data class Number(override val label: String, override val key: String) : SettingSpec
    data class Text(override val label: String, override val key: String) : SettingSpec
}

private val sectionSpecs: Map<MdmSettingsSection, List<SettingSpec>> =
    mapOf(
        MdmSettingsSection.General to
            listOf(
                SettingSpec.Toggle("Offer to download links copied to the clipboard", "clipboard_autostart"),
                SettingSpec.Toggle("Confirm before deleting downloads", "confirm_delete"),
                SettingSpec.Toggle("Show Download complete dialog", "show_complete"),
                SettingSpec.Toggle("Hold pop-ups while full-screen", "hold_popups"),
                SettingSpec.Toggle("Double-click opens the download", "double_click_open"),
                SettingSpec.Toggle("Delete finished files permanently", "delete_for_good"),
                SettingSpec.Toggle("Keep private-window downloads in the list", "keep_private_downloads"),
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
                SettingSpec.Number("Proxy mode (0 none, 1 system, 2 script, 3 manual)", "proxy_mode"),
                SettingSpec.Text("Script address", "proxy_script"),
            ),
    )

private val sectionKeywords: Map<MdmSettingsSection, List<String>> =
    mapOf(
        MdmSettingsSection.General to listOf("clipboard", "delete", "confirm", "popup", "statistics", "exit"),
        MdmSettingsSection.Downloads to listOf("save to", "folder", "wifi", "save", "retry", "download"),
        MdmSettingsSection.Connection to listOf("speed", "limit", "connections", "ftp", "proxy"),
        MdmSettingsSection.Torrents to listOf("share", "dht", "upnp", "upload", "magnet", "torrent"),
        MdmSettingsSection.Videos to listOf("chapters", "cover", "video"),
        MdmSettingsSection.Archives to listOf("extract", "zip", "rar", "archive"),
        MdmSettingsSection.Grabber to listOf("links", "grabber", "pages"),
        MdmSettingsSection.Browser to listOf("ads", "trackers", "search engine", "adblock"),
        MdmSettingsSection.Notifications to listOf("notifications", "sound"),
        MdmSettingsSection.Appearance to listOf("theme", "amoled", "dark", "light", "black", "look"),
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
) {
    val context = LocalContext.current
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
                if (!text.isNullOrBlank()) onImportSettings(text)
            }
        }
    val versionName =
        remember {
            runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }
                .getOrNull() ?: "—"
        }
    var query by rememberSaveable { mutableStateOf("") }
    var sectionName by rememberSaveable { mutableStateOf(startSection?.name) }
    val section = sectionName?.let { name -> MdmSettingsSection.entries.firstOrNull { it.name == name } }
    val colors = MaterialTheme.colorScheme
    BackHandler(enabled = section != null) { sectionName = null }
    BackHandler(enabled = section == null && query.isNotEmpty()) { query = "" }

    if (section == null) {
        MdmShell(tab = MdmTab.Settings, onTab = onTab) { inner ->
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
                    Text(
                        stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = colors.primary,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                    TextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Buscar ajustes") },
                        leadingIcon = {
                            Icon(
                                painterResource(R.drawable.glyph_search),
                                contentDescription = null,
                            )
                        },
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
                                focusedLeadingIconColor = colors.onSurfaceVariant,
                                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                            ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    val visibleSections =
                        MdmSettingsSection.entries.filter { sectionMatches(it, query) }
                    if (visibleSections.isEmpty()) {
                        Text(
                            "No settings found",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                        )
                    }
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
                                item.title,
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
                    Spacer(Modifier.height(MdmFabClearance))
                }
            }
        }
        return
    }

    MdmShell(
        tab = MdmTab.Settings,
        onTab = onTab,
        back = { sectionName = null },
        screenTitle = section.title,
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
                    MdmSettingsSection.Downloads ->
                        MdmGroupedColumn(count = 15) { index, shape ->
                            when (index) {
                                0 ->
                                    InfoRow(
                                        label = "Save to",
                                        supporting = "Download/MisterDownloadManager",
                                        shape = shape,
                                    )
                                1 -> ToggleSetting(SettingSpec.Toggle("Ask before each download", "show_start_dialog"), settings, onSettingChange, shape)
                                2 -> ToggleSetting(SettingSpec.Toggle("Only add new downloads to a queue", "only_add_to_queue"), settings, onSettingChange, shape)
                                3 -> ToggleSetting(SettingSpec.Toggle("Resume even if the file changed on the server", "ignore_mtime"), settings, onSettingChange, shape)
                                4 -> ToggleSetting(SettingSpec.Toggle("One folder for all downloads", "one_folder"), settings, onSettingChange, shape)
                                5 -> ToggleSetting(SettingSpec.Toggle("Show download progress window", "show_progress"), settings, onSettingChange, shape)
                                6 -> NumberSetting(SettingSpec.Number("Retries for failed downloads", "retry_failed"), settings, onSettingChange, shape)
                                7 -> ToggleSetting(SettingSpec.Toggle("Minimized progress window", "show_progress_minimized"), settings, onSettingChange, shape)
                                8 -> ToggleSetting(SettingSpec.Toggle("Stack download windows", "stack_download_windows"), settings, onSettingChange, shape)
                                9 -> ToggleSetting(SettingSpec.Toggle("Detailed progress", "progress_details"), settings, onSettingChange, shape)
                                10 -> ToggleSetting(SettingSpec.Toggle("Delete unfinished files with the download", "delete_unfinished_files"), settings, onSettingChange, shape)
                                11 -> ToggleSetting(SettingSpec.Toggle("Delete files on the phone too", "phone_delete_files"), settings, onSettingChange, shape)
                                12 -> ToggleSetting(SettingSpec.Toggle("Change folder on the last download", "change_folder_on_last"), settings, onSettingChange, shape)
                                13 -> ToggleSetting(SettingSpec.Toggle("Set creation date", "set_creation_date"), settings, onSettingChange, shape)
                                else -> ToggleSetting(SettingSpec.Toggle("Mark downloaded files", "mark_downloads"), settings, onSettingChange, shape)
                            }
                        }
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
                                        label = "Pure black (AMOLED)",
                                        checked = amoled,
                                        onCheckedChange = onAmoledChange,
                                        shape = shape,
                                    )
                            }
                        }
                    MdmSettingsSection.Browser ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            when (index) {
                                0 ->
                                    SwitchRow(
                                        label = "Block ads and trackers",
                                        checked = browserAdBlock,
                                        onCheckedChange = onBrowserAdBlockChange,
                                        shape = shape,
                                    )
                                else ->
                                    InfoRow(
                                        label = "Search engine",
                                        value = "Google",
                                        shape = shape,
                                    )
                            }
                        }
                    MdmSettingsSection.About ->
                        MdmGroupedColumn(count = 3) { index, shape ->
                            when (index) {
                                0 -> InfoRow(label = "Version", value = versionName, shape = shape)
                                1 -> InfoRow(label = "License", value = "GPL-3.0", shape = shape)
                                else ->
                                    ToggleSetting(
                                        SettingSpec.Toggle("Check for updates weekly", "update_check"),
                                        settings,
                                        onSettingChange,
                                        shape,
                                    )
                            }
                        }
                    MdmSettingsSection.Notifications -> NotificationSettingsPage()
                    MdmSettingsSection.Logins ->
                        LoginsPage(settings, onSettingChange)
                    MdmSettingsSection.Accounts ->
                        AccountsPage(settings, onSettingChange)
                    MdmSettingsSection.SiteRules ->
                        SiteRulesPage(settings, onSettingChange)
                    MdmSettingsSection.Certs ->
                        AllowedCertsPage(settings, onSettingChange)
                    MdmSettingsSection.Transfer ->
                        MdmGroupedColumn(count = 2) { index, shape ->
                            if (index == 0) {
                                MdmCompactCard(
                                    onClick = { exportSettings.launch("mdm-settings.json") },
                                    shape = shape,
                                ) {
                                    Icon(
                                        painterResource(R.drawable.glyph_share),
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        "Export settings",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            } else {
                                MdmCompactCard(
                                    onClick = { importSettings.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                    shape = shape,
                                ) {
                                    Icon(
                                        painterResource(R.drawable.glyph_folder),
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        "Import settings",
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    else -> {
                        val specs = sectionSpecs[section].orEmpty()
                        MdmGroupedColumn(count = specs.size) { index, shape ->
                            when (val spec = specs[index]) {
                                is SettingSpec.Toggle -> ToggleSetting(spec, settings, onSettingChange, shape)
                                is SettingSpec.Number -> NumberSetting(spec, settings, onSettingChange, shape)
                                is SettingSpec.Text -> TextSetting(spec, settings, onSettingChange, shape)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(MdmFabClearance))
            }
        }
    }
}

@Composable
private fun ToggleSetting(
    spec: SettingSpec.Toggle,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
) {
    val checked = settings?.optBoolean(spec.key, false) ?: false
    SwitchRow(
        label = spec.label,
        checked = checked,
        onCheckedChange = { onSettingChange(spec.key, it.toString()) },
        shape = shape,
    )
}

@Composable
private fun NumberSetting(
    spec: SettingSpec.Number,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
) {
    val current = settings?.opt(spec.key)?.toString() ?: ""
    var text by remember(spec.key, current) { mutableStateOf(current) }
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    MdmCompactCard(shape = shape) {
        Text(spec.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        TextField(
            value = text,
            onValueChange = { v -> text = v.filter { it.isDigit() } },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.mdmTnum(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSettingChange(spec.key, text); focus.clearFocus() }),
            shape = RoundedCornerShape(10.dp),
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
                ),
            modifier = Modifier.width(84.dp),
        )
        IconButton(onClick = { onSettingChange(spec.key, text); focus.clearFocus() }) {
            Icon(
                painterResource(R.drawable.glyph_check),
                contentDescription = "Save",
                tint = colors.primary,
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
) {
    val current = settings?.optString(spec.key, "") ?: ""
    var text by remember(spec.key, current) { mutableStateOf(current) }
    val colors = MaterialTheme.colorScheme
    val focus = LocalFocusManager.current
    MdmCompactCard(shape = shape) {
        Text(spec.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        TextField(
            value = text,
            onValueChange = { text = it },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSettingChange(spec.key, text); focus.clearFocus() }),
            shape = RoundedCornerShape(10.dp),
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
                ),
            modifier = Modifier.width(120.dp),
        )
        IconButton(onClick = { onSettingChange(spec.key, text); focus.clearFocus() }) {
            Icon(
                painterResource(R.drawable.glyph_check),
                contentDescription = "Save",
                tint = colors.primary,
            )
        }
    }
}


@Composable
private fun LoginsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val logins = settings?.optJSONArray("site_logins") ?: JSONArray()
    var showDialog by remember { mutableStateOf(false) }
    var site by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    fun save(arr: JSONArray) = onSettingChange("site_logins", arr.toString())
    MdmGroupedColumn(count = logins.length() + 1) { index, shape ->
        if (index == logins.length()) {
            MdmCompactCard(onClick = { site = ""; user = ""; pass = ""; showDialog = true }, shape = shape) {
                Icon(painterResource(R.drawable.glyph_add), contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                Text("Add login", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            }
        } else {
            val entry = logins.optJSONArray(index)
            val host = entry?.optString(0).orEmpty()
            val who = entry?.optString(1).orEmpty()
            MdmCompactCard(shape = shape) {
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
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = "Delete login", tint = colors.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add login") },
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
                            placeholder = { Text(label) },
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
                        for (j in 0 until logins.length()) next.put(logins.get(j))
                        next.put(JSONArray().put(site.trim()).put(user).put(pass))
                        save(next)
                        showDialog = false
                    },
                ) { Text("Add") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Cancel") } },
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
private fun AccountsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("debrid_accounts") ?: JSONArray()
    fun save(next: JSONArray) = onSettingChange("debrid_accounts", next.toString())
    MdmGroupedColumn(count = arr.length() + 1) { index, shape ->
        if (index == arr.length()) {
            InfoRow(
                label = "Debrid service accounts",
                supporting = "Download file-host links through these accounts",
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
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = "Remove account", tint = colors.error, modifier = Modifier.size(18.dp))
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
                Text("Add a rule", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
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
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = "Delete rule", tint = colors.error, modifier = Modifier.size(18.dp))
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
        title = { Text("Site rule") },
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
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AllowedCertsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("allowed_certs") ?: JSONArray()
    var removing by remember { mutableStateOf<Int?>(null) }
    if (arr.length() == 0) {
        InfoRow(label = "No certificates allowed", shape = RoundedCornerShape(20.dp))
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
                    Icon(painterResource(R.drawable.glyph_trash), contentDescription = "Remove certificate", tint = colors.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
    val at = removing
    if (at != null) {
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text("Remove this certificate?") },
            text = { Text("The site will be asked about its certificate again.") },
            confirmButton = {
                TextButton(onClick = {
                    val next = JSONArray()
                    for (j in 0 until arr.length()) if (j != at) next.put(arr.get(j))
                    onSettingChange("allowed_certs", next.toString())
                    removing = null
                }) { Text("Remove", color = colors.error) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("Cancel") } },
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
                "Android notification settings",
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
            Text("Theme", style = MaterialTheme.typography.bodyLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MdmThemeMode.entries.forEach { option ->
                    val selected = option == mode
                    val label =
                        stringResource(
                            when (option) {
                                MdmThemeMode.System -> R.string.theme_system
                                MdmThemeMode.Light -> R.string.theme_light
                                MdmThemeMode.Dark -> R.string.theme_dark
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
) {
    val colors = MaterialTheme.colorScheme
    MdmCompactCard(
        onClick = { onCheckedChange(!checked) },
        modifier =
            Modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
            },
        shape = shape,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = null,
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
