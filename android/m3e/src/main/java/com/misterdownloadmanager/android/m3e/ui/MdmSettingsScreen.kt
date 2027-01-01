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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.misterdownloadmanager.android.m3e.R
import com.misterdownloadmanager.android.m3e.theme.DarkColors
import com.misterdownloadmanager.android.m3e.theme.LightColors
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.theme.mdmTnum
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.roundToInt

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
    val supporting: String? get() = null
    data class Toggle(
        override val label: String,
        override val key: String,
        override val supporting: String? = null,
        override val enabledBy: String? = null,
    ) : SettingSpec
    data class Number(
        override val label: String,
        override val key: String,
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
                SettingSpec.Text("User-Agent for manually added downloads", "user_agent"),
                SettingSpec.Choice(
                    "DNS mode",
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
                    "Encryption",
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
            "Where extracted files go",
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

private val proxyGroups =
    listOf(
        SpecGroup(
            null,
            listOf(
                SettingSpec.Choice(
                    "Proxy mode",
                    "proxy_mode",
                    listOf(0 to "None", 1 to "System", 2 to "Automatic script", 3 to "Manual"),
                ),
                SettingSpec.Text("Script address", "proxy_script"),
                SettingSpec.TextChoice(
                    "Proxy type",
                    "proxy_kind",
                    listOf("http" to "HTTP", "https" to "HTTPS", "socks5" to "SOCKS5", "socks4" to "SOCKS4"),
                ),
            ),
        ),
        SpecGroup(
            "Server",
            listOf(
                SettingSpec.Text("Host", "proxy_host"),
                SettingSpec.Text("Port", "proxy_port"),
                SettingSpec.Text("User", "proxy_user"),
                SettingSpec.Text("Proxy password", "proxy_pass", secret = true),
            ),
        ),
        SpecGroup(
            "Use the proxy for",
            listOf(
                SettingSpec.Toggle("HTTP proxy", "proxy_http"),
                SettingSpec.Toggle("HTTPS proxy", "proxy_https"),
                SettingSpec.Toggle("FTP proxy", "proxy_ftp"),
                SettingSpec.Toggle("Resolve DNS through the proxy", "proxy_remote_dns"),
                SettingSpec.Toggle("Use proxy from browser request", "proxy_from_browser"),
            ),
        ),
    )

private val speedBitsSpec = SettingSpec.Toggle("Show download speeds in bits per second (Mbit/s)", "speed_bits")

private val generalGroups =
    listOf(
        SpecGroup(null, generalSpecs),
        SpecGroup("Write dates and times", listOf(speedBitsSpec)),
    )

private val videosGroups = listOf(SpecGroup(null, videosSpecs))
private val archivesGroups = listOf(SpecGroup(null, archivesSpecs))
private val grabberGroups = listOf(SpecGroup(null, grabberSpecs))

private val sectionGroups: Map<MdmSettingsSection, List<SpecGroup>> =
    mapOf(
        MdmSettingsSection.General to generalGroups,
        MdmSettingsSection.Connection to connectionGroups,
        MdmSettingsSection.Torrents to torrentGroups,
        MdmSettingsSection.Videos to videosGroups,
        MdmSettingsSection.Archives to archivesGroups,
        MdmSettingsSection.Grabber to grabberGroups,
        MdmSettingsSection.Proxy to proxyGroups,
    )

private val sectionKeywords: Map<MdmSettingsSection, List<String>> =
    mapOf(
        MdmSettingsSection.General to
            listOf(
                "clipboard", "portapapeles", "delete", "borrar", "eliminar", "confirm", "confirmar", "duplicate", "duplicado",
                "dates", "fechas", "times", "horas", "clock", "reloj", "week", "semana", "bits", "regional", "región", "formato",
            ),
        MdmSettingsSection.Downloads to
            listOf("save to", "guardar", "folder", "carpeta", "categories", "categorías", "category", "categoría", "one folder", "una carpeta"),
        MdmSettingsSection.Connection to
            listOf(
                "speed", "velocidad", "limit", "límite", "limite", "connections", "conexiones", "exceptions", "excepciones", "dns",
                "user-agent", "proxy", "socks", "logins", "inicios", "accounts", "cuentas", "debrid", "rules", "reglas",
                "certificates", "certificados", "certs", "scheduler", "programador", "programar", "red", "network",
            ),
        MdmSettingsSection.Torrents to
            listOf("share", "compartir", "dht", "upnp", "upload", "subida", "magnet", "torrent", "encryption", "cifrado", "seeds", "semillas", "wifi"),
        MdmSettingsSection.Videos to listOf("chapters", "capítulos", "cover", "carátula", "video", "vídeo"),
        MdmSettingsSection.Archives to
            listOf("extract", "extraer", "zip", "rar", "archive", "archivo", "comprimidos", "passwords", "contraseñas", "test", "probar"),
        MdmSettingsSection.Grabber to
            listOf("links", "enlaces", "grabber", "capturador", "pages", "páginas", "folder levels", "niveles", "file types", "tipos de archivo"),
        MdmSettingsSection.Browser to
            listOf("ads", "anuncios", "trackers", "rastreadores", "search engine", "buscador", "motor de búsqueda", "adblock", "bloquear", "navegador"),
        MdmSettingsSection.Notifications to listOf("notifications", "notificaciones", "sound", "sonido", "avisos"),
        MdmSettingsSection.Appearance to
            listOf("theme", "tema", "amoled", "dark", "oscuro", "light", "claro", "black", "negro", "look", "aspecto", "apariencia", "colores"),
        MdmSettingsSection.Language to listOf("language", "idioma", "english", "inglés", "español", "spanish"),
        MdmSettingsSection.Transfer to listOf("export", "exportar", "import", "importar", "backup", "copia", "copiar", "pegar", "paste"),
        MdmSettingsSection.About to listOf("version", "versión", "license", "licencia", "updates", "actualizaciones", "about", "acerca", "help", "ayuda"),
        MdmSettingsSection.Proxy to listOf("proxy", "socks", "red", "network", "servidor", "server", "puerto", "port"),
        MdmSettingsSection.Logins to listOf("logins", "inicios", "sesión", "sesiones", "usuario", "contraseña", "password", "site", "sitio"),
        MdmSettingsSection.Accounts to listOf("accounts", "cuentas", "debrid", "premium", "servicio", "service", "token"),
        MdmSettingsSection.SiteRules to listOf("site rules", "reglas", "sitio", "user-agent", "cabeceras", "headers", "navegador", "browser"),
        MdmSettingsSection.Certs to listOf("certificates", "certificados", "certs", "seguridad", "security"),
    )

private val sectionSubtitles: Map<MdmSettingsSection, String> =
    mapOf(
        MdmSettingsSection.General to "Startup, confirmation and regional formats",
        MdmSettingsSection.Downloads to "Folders and categories",
        MdmSettingsSection.Connection to "Speed, limits, DNS and network",
        MdmSettingsSection.Torrents to "Sharing, peers and upload limits",
        MdmSettingsSection.Videos to "Chapters and covers",
        MdmSettingsSection.Archives to "Extract and test archives",
        MdmSettingsSection.Grabber to "How links are checked",
        MdmSettingsSection.Browser to "Ad blocking and search",
        MdmSettingsSection.Notifications to "How MDM tells you about downloads",
        MdmSettingsSection.Appearance to "Theme and colours",
        MdmSettingsSection.Language to "App language",
        MdmSettingsSection.Transfer to "Backup and move your settings",
        MdmSettingsSection.About to "Version, help and links",
        MdmSettingsSection.Proxy to "Proxy and Socks configuration",
        MdmSettingsSection.Logins to "User names and passwords for servers/sites",
        MdmSettingsSection.Accounts to "Debrid services for file-host links",
        MdmSettingsSection.SiteRules to "User-Agent and headers per site",
        MdmSettingsSection.Certs to "Certificates you allowed",
    )

private data class SettingSearchExtra(
    val section: MdmSettingsSection,
    val key: String,
    val label: String,
    val keywords: List<String> = emptyList(),
)

private val extraSearchEntries =
    listOf(
        SettingSearchExtra(MdmSettingsSection.General, "regional.custom", "As the system's region writes them", listOf("region", "región", "sistema", "system")),
        SettingSearchExtra(MdmSettingsSection.General, "regional.order", "Date order", listOf("date", "fecha", "order", "orden")),
        SettingSearchExtra(MdmSettingsSection.General, "regional.clock24", "Clock", listOf("time", "hora", "reloj", "24")),
        SettingSearchExtra(MdmSettingsSection.General, "regional.week_start", "First day of the week", listOf("week", "semana", "lunes", "domingo")),
        SettingSearchExtra(MdmSettingsSection.Downloads, "one_folder", "Save every download in \"{category}\" category's folder", listOf("folder", "carpeta", "category", "categoría")),
        SettingSearchExtra(MdmSettingsSection.Browser, "adblock", "Block ads and trackers", listOf("ads", "anuncios", "trackers", "rastreadores")),
        SettingSearchExtra(MdmSettingsSection.Browser, "browser_settings", "Browser settings", listOf("browser", "navegador")),
        SettingSearchExtra(MdmSettingsSection.Notifications, "notifications", "Android's notification settings", listOf("notifications", "notificaciones", "avisos")),
        SettingSearchExtra(MdmSettingsSection.Appearance, "theme", "Theme", listOf("theme", "tema", "colores")),
        SettingSearchExtra(MdmSettingsSection.Appearance, "amoled", "Pure black (AMOLED)", listOf("amoled", "negro", "black", "oscuro")),
        SettingSearchExtra(MdmSettingsSection.Transfer, "export_settings", "Export settings", listOf("export", "exportar", "backup")),
        SettingSearchExtra(MdmSettingsSection.Transfer, "copy_settings", "Copy settings as text", listOf("copy", "copiar", "texto")),
        SettingSearchExtra(MdmSettingsSection.Transfer, "import_settings", "Import settings", listOf("import", "importar")),
        SettingSearchExtra(MdmSettingsSection.Transfer, "paste_settings", "Paste settings from text", listOf("paste", "pegar", "texto")),
    )

private data class OptionHit(
    val section: MdmSettingsSection,
    val path: String,
    val key: String,
    val label: String,
    val group: String?,
    val value: String,
)

private data class SettingJump(val path: String, val key: String, val tick: Int)

private class SettingsJumpTracker {
    var highlightKey by mutableStateOf<String?>(null)
    var highlightTick by mutableStateOf(0)

    fun highlight(key: String) {
        highlightKey = key
        highlightTick++
    }

    fun clear(key: String) {
        if (highlightKey == key) highlightKey = null
    }
}

private class SettingsPageScope(
    val path: String,
    val rowCoords: MutableMap<String, LayoutCoordinates>,
    val tracker: SettingsJumpTracker,
)

private val StrongEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

private fun sectionPathFor(section: MdmSettingsSection): String =
    if (section in rootSections) section.name else "Connection/${section.name}"

private fun matchesTokens(text: String, tokens: List<String>): Boolean =
    tokens.isNotEmpty() && tokens.all { text.contains(it, ignoreCase = true) }

@Composable
private fun specLabel(spec: SettingSpec): String =
    when (spec.key) {
        "many_connections" -> tr("Allow more than {n} connections").replace("{n}", "32")
        else -> tr(spec.label)
    }

@Composable
private fun specValueSummary(spec: SettingSpec, settings: JSONObject?): String =
    when (spec) {
        is SettingSpec.Toggle -> tr(if (settings?.optBoolean(spec.key, false) == true) "On" else "Off")
        is SettingSpec.Number -> {
            val current = settings?.opt(spec.key)?.toString().orEmpty()
            when {
                current.isEmpty() -> "—"
                spec.unit != null -> "$current ${spec.unit}"
                else -> current
            }
        }
        is SettingSpec.Text -> {
            val current = settings?.optString(spec.key, "").orEmpty()
            when {
                spec.secret && current.isNotEmpty() -> "••••••••"
                current.isEmpty() -> "—"
                else -> current
            }
        }
        is SettingSpec.Choice -> {
            val current = settings?.optInt(spec.key, spec.options.firstOrNull()?.first ?: 0) ?: 0
            tr(spec.options.firstOrNull { it.first == current }?.second ?: current.toString())
        }
        is SettingSpec.TextChoice -> {
            val fallback = spec.options.firstOrNull()?.first ?: ""
            val current = settings?.optString(spec.key, fallback).orEmpty().ifEmpty { fallback }
            tr(spec.options.firstOrNull { it.first == current }?.second ?: current)
        }
    }

@Composable
private fun extraValueSummary(
    key: String,
    settings: JSONObject?,
    amoled: Boolean,
    browserAdBlock: Boolean,
    notificationsOn: Boolean,
    themeMode: MdmThemeMode,
): String {
    val regional = settings?.optJSONObject("regional")
    return when (key) {
        "regional.custom" -> tr(if (regional?.optBoolean("custom", false) == true) "Off" else "On")
        "regional.order" ->
            tr(
                when (regional?.optString("order", "mdy").orEmpty()) {
                    "dmy" -> "Day, month, year"
                    "ymd" -> "Year, month, day"
                    else -> "Month, day, year"
                }
            )
        "regional.clock24" -> tr(if (regional?.optBoolean("clock24", false) == true) "24-hour (21:41)" else "12-hour (9:41 PM)")
        "regional.week_start" -> tr(weekDayName(regional?.optInt("week_start", 0) ?: 0))
        "one_folder" -> tr(if (settings?.optBoolean("one_folder", false) == true) "On" else "Off")
        "adblock" -> tr(if (browserAdBlock) "On" else "Off")
        "notifications" -> tr(if (notificationsOn) "On" else "Off")
        "theme" ->
            tr(
                when (themeMode) {
                    MdmThemeMode.System -> "Follow the phone"
                    MdmThemeMode.Light -> "Light"
                    MdmThemeMode.Dark -> "Dark"
                }
            )
        "amoled" -> tr(if (amoled) "On" else "Off")
        else -> ""
    }
}

@Composable
private fun settingsSummary(
    item: MdmSettingsSection,
    settings: JSONObject?,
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
        MdmSettingsSection.Proxy -> tr(proxyModeName(settings?.optInt("proxy_mode", 0) ?: 0))
        MdmSettingsSection.Logins -> tr("{n} sites").replace("{n}", (settings?.optJSONArray("site_logins")?.length() ?: 0).toString())
        MdmSettingsSection.SiteRules -> tr("{n} rules").replace("{n}", (settings?.optJSONArray("site_rules")?.length() ?: 0).toString())
        MdmSettingsSection.Accounts -> tr("{n} accounts").replace("{n}", (settings?.optJSONArray("debrid_accounts")?.length() ?: 0).toString())
        MdmSettingsSection.Certs -> {
            val count = settings?.optJSONArray("allowed_certs")?.length() ?: 0
            if (count == 1) tr("{n} certificate").replace("{n}", "1") else tr("{n} certificates").replace("{n}", count.toString())
        }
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
    initialQuery: String = "",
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
    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var searchOpen by rememberSaveable { mutableStateOf(initialSearchOpen || initialQuery.isNotEmpty()) }
    var editCategory by remember { mutableStateOf<JSONObject?>(null) }
    var showAddAccount by remember { mutableStateOf(false) }
    var helpOpen by remember { mutableStateOf(false) }
    var sectionPath by rememberSaveable { mutableStateOf(startSection?.name ?: "") }
    var pendingJump by remember { mutableStateOf<SettingJump?>(null) }
    var jumpTick by remember { mutableStateOf(0) }
    val jumpTracker = remember { SettingsJumpTracker() }
    val rowCoords = remember { mutableMapOf<String, LayoutCoordinates>() }
    val containerCoords = remember { mutableMapOf<String, LayoutCoordinates>() }
    val colors = MaterialTheme.colorScheme
    val sectionBack = rememberNavigationEventState(NavigationEventInfo.None)
    val searchBack = rememberNavigationEventState(NavigationEventInfo.None)
    val pop: () -> Unit = { sectionPath = sectionPath.substringBeforeLast('/', "") }
    NavigationBackHandler(state = sectionBack, isBackEnabled = sectionPath.isNotEmpty(), onBackCompleted = { pop() })
    NavigationBackHandler(
        state = searchBack,
        isBackEnabled = sectionPath.isEmpty() && searchOpen,
        onBackCompleted = {
            searchOpen = false
            query = ""
        },
    )
    val rootScroll = rememberScrollState()
    val sectionScrolls = remember { mutableMapOf<String, ScrollState>() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val generalFolder =
        (0 until categories.length())
            .mapNotNull { categories.optJSONObject(it) }
            .firstOrNull { it.optString("key") == "General" }
            ?.optString("folder")
            .orEmpty()

    LaunchedEffect(pendingJump, sectionPath) {
        val jump = pendingJump ?: return@LaunchedEffect
        if (sectionPath != jump.path) return@LaunchedEffect
        val fullKey = "${jump.path}#${jump.key}"
        var row: LayoutCoordinates? = null
        var container: LayoutCoordinates? = null
        for (frame in 0 until 24) {
            withFrameNanos { }
            val candidateRow = rowCoords[fullKey]
            val candidateBox = containerCoords[jump.path]
            if (candidateRow != null && candidateRow.isAttached && candidateBox != null && candidateBox.isAttached) {
                row = candidateRow
                container = candidateBox
                break
            }
        }
        val targetRow = row
        val targetBox = container
        if (targetRow != null && targetBox != null) {
            val scroll = sectionScrolls.getOrPut(jump.path) { ScrollState(0) }
            val rowY = targetBox.localPositionOf(targetRow, Offset.Zero).y
            val target = (scroll.value + rowY - targetBox.size.height * 0.26f).roundToInt().coerceIn(0, scroll.maxValue)
            scroll.animateScrollTo(target, tween(durationMillis = 240, easing = StrongEaseOut))
            jumpTracker.highlight(jump.key)
        }
        pendingJump = null
    }

    AnimatedContent(
        targetState = sectionPath,
        modifier = Modifier.fillMaxSize(),
        transitionSpec = {
            val forward = targetState.length > initialState.length
            val dir = if (rtl) -1 else 1
            if (forward) {
                (slideInHorizontally(tween(200, easing = StrongEaseOut)) { it / 4 * dir } + fadeIn(tween(160, easing = StrongEaseOut))) togetherWith
                    (slideOutHorizontally(tween(180, easing = StrongEaseOut)) { -it / 8 * dir } + fadeOut(tween(120, easing = StrongEaseOut)))
            } else {
                (slideInHorizontally(tween(200, easing = StrongEaseOut)) { -it / 4 * dir } + fadeIn(tween(160, easing = StrongEaseOut))) togetherWith
                    (slideOutHorizontally(tween(180, easing = StrongEaseOut)) { it / 8 * dir } + fadeOut(tween(120, easing = StrongEaseOut)))
            }
        },
        label = "settingsPage",
    ) { path ->
        val pageSection =
            path.substringAfterLast('/').takeIf { it.isNotEmpty() }?.let { name ->
                MdmSettingsSection.entries.firstOrNull { it.name == name }
            }
        val scroll = if (pageSection == null) rootScroll else sectionScrolls.getOrPut(path) { ScrollState(0) }
        val pageScope = remember(path) { SettingsPageScope(path, rowCoords, jumpTracker) }
        if (pageSection == null) {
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
                Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                    SettingsBackdrop(modifier = Modifier.fillMaxSize(), seed = 0)
                    Column(
                        modifier =
                            Modifier.fillMaxSize()
                                .verticalScroll(scroll)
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
                            if (q.isEmpty()) {
                                MdmGroupedColumn(count = rootSections.size) { index, shape ->
                                    val item = rootSections[index]
                                    val summary =
                                        settingsSummary(
                                            item = item,
                                            settings = settings,
                                            generalFolder = generalFolder,
                                            maxConnections = settings?.optInt("max_connections", 8) ?: 8,
                                            themeMode = themeMode,
                                            versionName = resolvedVersionName,
                                        )
                                    RootSectionCard(
                                        item = item,
                                        summary = summary,
                                        shape = shape,
                                        onClick = {
                                            pendingJump = null
                                            sectionPath = item.name
                                            query = ""
                                            searchOpen = false
                                        },
                                    )
                                }
                            } else {
                                val tokens = q.lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
                                val matchingSections =
                                    MdmSettingsSection.entries.filter { section ->
                                        val hay = section.title + " " + tr(section.title) + " " + sectionKeywords[section].orEmpty().joinToString(" ")
                                        matchesTokens(hay, tokens)
                                    }
                                val optionGroups = ArrayList<Pair<MdmSettingsSection, List<OptionHit>>>()
                                for (section in MdmSettingsSection.entries) {
                                    val hits = ArrayList<OptionHit>()
                                    sectionGroups[section]?.forEach { group ->
                                        group.specs.forEach { spec ->
                                            val label = specLabel(spec)
                                            val groupLabel = group.heading?.let { tr(it) }
                                            val supporting = spec.supporting
                                            val supportingLabel = supporting?.let { tr(it) }
                                            val parts = ArrayList<String>()
                                            parts.add(spec.label)
                                            parts.add(label)
                                            parts.add(spec.key)
                                            if (supporting != null) {
                                                parts.add(supporting)
                                                parts.add(supportingLabel.orEmpty())
                                            }
                                            if (group.heading != null) {
                                                parts.add(group.heading)
                                                parts.add(groupLabel.orEmpty())
                                            }
                                            when (spec) {
                                                is SettingSpec.Choice -> {
                                                    for (option in spec.options) {
                                                        parts.add(option.second)
                                                        parts.add(tr(option.second))
                                                    }
                                                }
                                                is SettingSpec.TextChoice -> {
                                                    for (option in spec.options) {
                                                        parts.add(option.second)
                                                        parts.add(tr(option.second))
                                                    }
                                                }
                                                else -> {}
                                            }
                                            if (matchesTokens(parts.joinToString(" "), tokens)) {
                                                hits.add(
                                                    OptionHit(
                                                        section = section,
                                                        path = sectionPathFor(section),
                                                        key = spec.key,
                                                        label = label,
                                                        group = group.heading,
                                                        value = specValueSummary(spec, settings),
                                                    )
                                                )
                                            }
                                        }
                                    }
                                    extraSearchEntries.filter { it.section == section }.forEach { extra ->
                                        val label = tr(extra.label).replace("{category}", tr("General"))
                                        val hay = extra.label + " " + label + " " + extra.key + " " + extra.keywords.joinToString(" ")
                                        if (matchesTokens(hay, tokens)) {
                                            hits.add(
                                                OptionHit(
                                                    section = section,
                                                    path = sectionPathFor(section),
                                                    key = extra.key,
                                                    label = label,
                                                    group = null,
                                                    value = extraValueSummary(extra.key, settings, amoled, browserAdBlock, notificationsOn, themeMode),
                                                )
                                            )
                                        }
                                    }
                                    if (hits.isNotEmpty()) optionGroups.add(section to hits)
                                }
                                val sectionOnly = matchingSections.filter { section -> optionGroups.none { it.first == section } }
                                val openSection: (MdmSettingsSection) -> Unit = { section ->
                                    pendingJump = null
                                    sectionPath = sectionPathFor(section)
                                    query = ""
                                    searchOpen = false
                                }
                                val openOption: (OptionHit) -> Unit = { hit ->
                                    val targetPath = hit.path
                                    rowCoords.keys.filter { it.startsWith("$targetPath#") }.forEach { rowCoords.remove(it) }
                                    containerCoords.remove(targetPath)
                                    jumpTick += 1
                                    pendingJump = SettingJump(targetPath, hit.key, jumpTick)
                                    sectionPath = targetPath
                                    query = ""
                                    searchOpen = false
                                }
                                if (sectionOnly.isEmpty() && optionGroups.isEmpty()) {
                                    NoMatchesCard()
                                } else {
                                    if (sectionOnly.isNotEmpty()) {
                                        SettingsSubheading("Sections")
                                        MdmGroupedColumn(count = sectionOnly.size) { index, shape ->
                                            val item = sectionOnly[index]
                                            val summary =
                                                settingsSummary(
                                                    item = item,
                                                    settings = settings,
                                                    generalFolder = generalFolder,
                                                    maxConnections = settings?.optInt("max_connections", 8) ?: 8,
                                                    themeMode = themeMode,
                                                    versionName = resolvedVersionName,
                                                )
                                            RootSectionCard(item = item, summary = summary, shape = shape, onClick = { openSection(item) })
                                        }
                                    }
                                    if (optionGroups.isNotEmpty()) {
                                        SettingsSubheading("Options")
                                        optionGroups.forEach { (section, hits) ->
                                            MdmGroupedColumn(count = hits.size + 1) { index, shape ->
                                                if (index == 0) {
                                                    SearchGroupHeader(section = section, shape = shape, onClick = { openSection(section) })
                                                } else {
                                                    val hit = hits[index - 1]
                                                    SearchOptionCard(hit = hit, shape = shape, onClick = { openOption(hit) })
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(LocalMdmFloatingNavInset.current + 16.dp))
                    }
                }
            }
        } else {
            MdmShell(
                tab = MdmTab.Settings,
                onTab = onTab,
                notice = notice,
                back = { sectionPath = path.substringBeforeLast('/', "") },
                screenTitle = tr(pageSection.title),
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
                Box(modifier = Modifier.fillMaxSize().padding(inner)) {
                    SettingsBackdrop(modifier = Modifier.fillMaxSize(), seed = pageSection.ordinal + 1)
                    Box(modifier = Modifier.fillMaxSize().onGloballyPositioned { containerCoords[path] = it }) {
                        Column(
                            modifier =
                                Modifier.fillMaxSize()
                                    .verticalScroll(scroll)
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
                                when (pageSection) {
                                    MdmSettingsSection.General -> GeneralPage(settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Downloads ->
                                        DownloadsPage(
                                            categories = categories,
                                            settings = settings,
                                            onSettingChange = onSettingChange,
                                            onCategorySave = onCategorySave,
                                            onPickFolder = onPickFolder,
                                            onEditCategory = { editCategory = it },
                                            scope = pageScope,
                                        )
                                    MdmSettingsSection.Connection ->
                                        ConnectionPage(
                                            settings = settings,
                                            onSettingChange = onSettingChange,
                                            onOpenSection = { next ->
                                                sectionPath = if (path.isEmpty()) next.name else "$path/${next.name}"
                                            },
                                            onOpenScheduler = { onTab(MdmTab.Queues) },
                                            scope = pageScope,
                                        )
                                    MdmSettingsSection.Torrents -> SpecGroupsPage(MdmSettingsSection.Torrents, torrentGroups, settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Videos -> SpecGroupsPage(MdmSettingsSection.Videos, videosGroups, settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Archives -> ArchivesPage(settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Grabber -> SpecGroupsPage(MdmSettingsSection.Grabber, grabberGroups, settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Browser ->
                                        BrowserPage(
                                            browserAdBlock = browserAdBlock,
                                            onBrowserAdBlockChange = onBrowserAdBlockChange,
                                            onOpenBrowserSettings = onOpenBrowserSettings,
                                            scope = pageScope,
                                        )
                                    MdmSettingsSection.Notifications -> NotificationSettingsPage(notificationsOn, pageScope)
                                    MdmSettingsSection.Appearance -> AppearancePage(themeMode, onThemeModeChange, amoled, onAmoledChange, pageScope)
                                    MdmSettingsSection.Language -> LanguagePage(languages, onSetLanguage)
                                    MdmSettingsSection.Transfer -> {
                                        SettingsHero(MdmSettingsSection.Transfer)
                                        MdmGroupedColumn(count = 4) { index, shape ->
                                            when (index) {
                                                0 -> SettingCard(onClick = { exportSettings.launch("mdm-settings.json") }, shape = shape, rowKey = "export_settings", scope = pageScope) {
                                                    SettingBadge(icon = R.drawable.glyph_share, size = 36.dp)
                                                    Text(tr("Export settings"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                                }
                                                1 -> SettingCard(onClick = {
                                                    val text = settings?.toString(2).orEmpty()
                                                    context.getSystemService(ClipboardManager::class.java)?.setPrimaryClip(ClipData.newPlainText("settings", text))
                                                }, shape = shape, rowKey = "copy_settings", scope = pageScope) {
                                                    SettingBadge(icon = R.drawable.glyph_copy, size = 36.dp)
                                                    Text(tr("Copy settings as text"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                                }
                                                2 -> SettingCard(onClick = { importSettings.launch(arrayOf("application/json", "text/plain", "*/*")) }, shape = shape, rowKey = "import_settings", scope = pageScope) {
                                                    SettingBadge(icon = R.drawable.glyph_folder, size = 36.dp)
                                                    Text(tr("Import settings"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                                }
                                                else -> SettingCard(onClick = {
                                                    val text = context.getSystemService(ClipboardManager::class.java)?.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString()
                                                    if (!text.isNullOrBlank()) pendingImport = text
                                                }, shape = shape, rowKey = "paste_settings", scope = pageScope) {
                                                    SettingBadge(icon = R.drawable.glyph_paste, size = 36.dp)
                                                    Text(tr("Paste settings from text"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                                }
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
                                    MdmSettingsSection.Proxy -> SpecGroupsPage(MdmSettingsSection.Proxy, proxyGroups, settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Logins ->
                                        LoginsPage(
                                            settings = settings,
                                            onSettingChange = onSettingChange,
                                            onOpenCerts = {
                                                sectionPath =
                                                    if (path.isEmpty()) MdmSettingsSection.Certs.name
                                                    else "$path/${MdmSettingsSection.Certs.name}"
                                            },
                                            scope = pageScope,
                                        )
                                    MdmSettingsSection.Accounts ->
                                        AccountsPage(settings, onSettingChange, onAddAccount = { showAddAccount = true }, scope = pageScope)
                                    MdmSettingsSection.SiteRules -> SiteRulesPage(settings, onSettingChange, pageScope)
                                    MdmSettingsSection.Certs -> AllowedCertsPage(settings, onSettingChange, pageScope)
                                }
                            }
                            Spacer(Modifier.height(24.dp))
                        }
                    }
                }
            }
        }
    }
    val imp = pendingImport
    if (imp != null) {
        val valid = runCatching { JSONObject(imp) }.isSuccess
        MdmDialog(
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
        MdmDialog(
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
                            Text(tr(q), style = MaterialTheme.typography.titleSmall)
                            Text(tr(a), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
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
    section: MdmSettingsSection,
    groups: List<SpecGroup>,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    scope: SettingsPageScope,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(section)
        groups.forEach { group ->
            if (group.heading != null) SettingsSubheading(group.heading)
            MdmGroupedColumn(count = group.specs.size) { index, shape ->
                SettingRow(group.specs[index], settings, onSettingChange, shape, scope)
            }
        }
    }
}

@Composable
private fun GeneralPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit, scope: SettingsPageScope) {
    val showStart = settings?.optBoolean("show_start_dialog", false) == true
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.General)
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
                    scope = scope,
                    enabled = !showStart,
                )
            } else {
                SettingRow(spec, settings, onSettingChange, shape, scope)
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
                        rowKey = "regional.custom",
                        scope = scope,
                    )
                1 ->
                    ChoiceRow(
                        label = tr("Date order"),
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
                        rowKey = "regional.order",
                        scope = scope,
                    )
                2 ->
                    ChoiceRow(
                        label = tr("Clock"),
                        value = tr(if (clock24) "24-hour (21:41)" else "12-hour (9:41 PM)"),
                        enabled = custom,
                        shape = shape,
                        options = listOf("true" to "24-hour (21:41)", "false" to "12-hour (9:41 PM)"),
                        onPick = { onSettingChange("regional.clock24", it) },
                        rowKey = "regional.clock24",
                        scope = scope,
                    )
                3 ->
                    ChoiceRow(
                        label = tr("First day of the week"),
                        value = tr(weekDayName(weekStart)),
                        enabled = custom,
                        shape = shape,
                        options = listOf("0" to "Sunday", "1" to "Monday", "6" to "Saturday"),
                        onPick = { onSettingChange("regional.week_start", it) },
                        rowKey = "regional.week_start",
                        scope = scope,
                    )
                else ->
                    ToggleSetting(
                        spec = speedBitsSpec,
                        settings = settings,
                        onSettingChange = onSettingChange,
                        shape = shape,
                        scope = scope,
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
        InfoRow(label = tr("Example"), value = sample, shape = MaterialTheme.shapes.extraLarge)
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
    rowKey: String? = null,
    scope: SettingsPageScope? = null,
) {
    val colors = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    SettingCard(
        onClick = if (enabled) ({ open = true }) else null,
        shape = shape,
        rowKey = rowKey,
        scope = scope,
    ) {
        if (value.length > 16) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Text(
                label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            SettingValueChip(value)
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        MdmChoiceDialog(
            title = label,
            options = options.map { tr(it.second) },
            selected = options.indexOfFirst { tr(it.second) == value },
            onDismiss = { open = false },
            onPick = { i ->
                onPick(options[i].first)
                open = false
            },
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
    scope: SettingsPageScope,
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
        SettingsHero(MdmSettingsSection.Downloads)
        SettingsSubheading("Save to")
        MdmGroupedColumn(count = categories.length()) { index, shape ->
            val c = categories.optJSONObject(index) ?: JSONObject()
            val folder = c.optString("folder")
            SettingCard(
                onClick = {
                    if (onPickFolder != null) {
                        onPickFolder(folder) { picked ->
                            if (!picked.isNullOrBlank()) saveCategoryFolder(c, picked)
                        }
                    }
                },
                shape = shape,
            ) {
                SettingBadge(icon = R.drawable.glyph_folder, size = 36.dp)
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
            shape = MaterialTheme.shapes.extraLarge,
            rowKey = "one_folder",
            scope = scope,
        )
        SettingsSubheading("Categories")
        MdmGroupedColumn(count = categories.length() + 1) { index, shape ->
            if (index == categories.length()) {
                AddRow(label = tr("Add category"), shape = shape, onClick = { onEditCategory(JSONObject()) })
            } else {
                val c = categories.optJSONObject(index) ?: JSONObject()
                SettingCard(onClick = { onEditCategory(c) }, shape = shape) {
                    SettingBadge(icon = R.drawable.glyph_settings_downloads, size = 36.dp)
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
    scope: SettingsPageScope,
) {
    val logins = settings?.optJSONArray("site_logins")?.length() ?: 0
    val rules = settings?.optJSONArray("site_rules")?.length() ?: 0
    val accounts = settings?.optJSONArray("debrid_accounts")?.length() ?: 0
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Connection)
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
                        scope = scope,
                    )
                } else {
                    SettingRow(spec, settings, onSettingChange, shape, scope)
                }
            }
            if (group.heading == "Speed limiter") {
                ExceptionsEditor(settings, onSettingChange)
            }
            if (group.heading == "Network") {
                MdmGroupedColumn(count = 4) { index, shape ->
                    when (index) {
                        0 ->
                            SubPageRow(tr("Proxy / Socks"), tr(proxyModeName(settings?.optInt("proxy_mode", 0) ?: 0)), R.drawable.glyph_settings_proxy, shape) {
                                onOpenSection(MdmSettingsSection.Proxy)
                            }
                        1 ->
                            SubPageRow(tr("Site logins"), tr("{n} sites").replace("{n}", logins.toString()), R.drawable.glyph_settings_logins, shape) {
                                onOpenSection(MdmSettingsSection.Logins)
                            }
                        2 ->
                            SubPageRow(tr("Site rules"), tr("{n} rules").replace("{n}", rules.toString()), R.drawable.glyph_settings_site_rules, shape) {
                                onOpenSection(MdmSettingsSection.SiteRules)
                            }
                        else ->
                            SubPageRow(tr("Accounts"), tr("{n} accounts").replace("{n}", accounts.toString()), R.drawable.glyph_settings_accounts, shape) {
                                onOpenSection(MdmSettingsSection.Accounts)
                            }
                    }
                }
            }
        }
        SettingsSubheading("Scheduler")
        SubPageRow(tr("Scheduler"), "", R.drawable.glyph_clock, MaterialTheme.shapes.extraLarge) {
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
    rowKey: String? = null,
    scope: SettingsPageScope? = null,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    SettingCard(onClick = onClick, shape = shape, rowKey = rowKey, scope = scope) {
        SettingBadge(icon = icon, size = 36.dp)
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
private fun ArchivesPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit, scope: SettingsPageScope) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Archives)
        MdmGroupedColumn(count = archivesSpecs.size) { index, shape ->
            SettingRow(archivesSpecs[index], settings, onSettingChange, shape, scope)
        }
        SettingsSubheading("Archive passwords")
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
                SettingCard(
                    onClick = {
                        editIndex = index
                        value = passwords[index]
                        addOpen = true
                    },
                    shape = shape,
                ) {
                    SettingBadge(icon = R.drawable.glyph_settings_archives, size = 36.dp)
                    Text("••••••••", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
        AddRow(
            label = tr("Add a password"),
            shape = MaterialTheme.shapes.extraLarge,
            onClick = {
                editIndex = -1
                value = ""
                addOpen = true
            },
        )
    }
    if (addOpen) {
        MdmDialog(
            onDismissRequest = { addOpen = false },
            title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_archives, text = if (editIndex >= 0) tr("Archive password") else tr("Add a password")) },
            text = {
                MdmTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = tr("Password"),
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                DialogConfirmButton(
                    label = tr("Save"),
                    enabled = value.isNotBlank(),
                    onClick = {
                        val next = passwords.toMutableList()
                        if (editIndex >= 0 && editIndex < next.size) next[editIndex] = value.trim() else next.add(value.trim())
                        save(next)
                        addOpen = false
                    },
                )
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
    scope: SettingsPageScope,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Appearance)
        ThemeSelectorRow(mode = mode, onModeChange = onModeChange, shape = MaterialTheme.shapes.extraLarge, scope = scope)
        SwitchRow(
            label = tr("Pure black (AMOLED)"),
            checked = amoled,
            onCheckedChange = onAmoledChange,
            shape = MaterialTheme.shapes.extraLarge,
            rowKey = "amoled",
            scope = scope,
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
        SettingCard(
            shape = MaterialTheme.shapes.extraLarge,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SettingBadge(
                    icon = R.drawable.glyph_download_filled,
                    size = 72.dp,
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    container = colors.primaryContainer,
                    content = colors.onPrimaryContainer,
                    iconSize = 36.dp,
                )
                Text(
                    tr("Mister Download Manager"),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                ) {
                    Text(
                        tr("Version {version}").replace("{version}", versionName),
                        style = MaterialTheme.typography.labelLargeEmphasized.mdmTnum(),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    )
                }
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
    SettingCard(onClick = onClick, shape = shape) {
        SettingBadge(icon = icon, size = 36.dp)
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
    scope: SettingsPageScope,
) {
    val enabled = spec.enabledBy?.let { settings?.optBoolean(it, false) ?: false } ?: true
    when (spec) {
        is SettingSpec.Toggle -> ToggleSetting(spec, settings, onSettingChange, shape, scope, enabled)
        is SettingSpec.Number -> NumberSetting(spec, settings, onSettingChange, shape, scope, enabled)
        is SettingSpec.Text ->
            TextSetting(
                spec,
                settings,
                onSettingChange,
                shape,
                scope,
                error = dnsFieldError(spec.key, settings),
                enabled = enabled,
            )
        is SettingSpec.Choice -> ChoiceSetting(spec, settings, onSettingChange, shape, scope, enabled)
        is SettingSpec.TextChoice -> TextChoiceSetting(spec, settings, onSettingChange, shape, scope, enabled)
    }
}

@Composable
private fun ToggleSetting(
    spec: SettingSpec.Toggle,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    scope: SettingsPageScope,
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
        rowKey = spec.key,
        scope = scope,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsSubheading(title: String) {
    Text(
        tr(title),
        style = MaterialTheme.typography.titleMediumEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp).semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NumberSetting(
    spec: SettingSpec.Number,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    scope: SettingsPageScope,
    enabled: Boolean = true,
) {
    val current = settings?.opt(spec.key)?.toString() ?: ""
    var open by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val unit = spec.unit
    val shown =
        when {
            current.isEmpty() -> "—"
            unit != null -> "$current $unit"
            else -> current
        }
    SettingCard(onClick = if (enabled) ({ open = true }) else null, shape = shape, rowKey = spec.key, scope = scope) {
        Text(
            tr(spec.label),
            style = MaterialTheme.typography.bodyLarge,
            color = if (enabled) colors.onSurface else colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        SettingValueChip(shown)
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        var text by remember(spec.key, current) { mutableStateOf(current) }
        fun guardar() {
            if (text.toIntOrNull() != null) {
                onSettingChange(spec.key, text.trim())
                open = false
            }
        }
        MdmDialog(
            onDismissRequest = { open = false },
            title = { SettingsDialogTitle(icon = R.drawable.glyph_sliders, text = tr(spec.label)) },
            text = {
                MdmTextField(
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit) },
                    label = tr("Value"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { guardar() }),
                    trailingIcon =
                        if (unit != null) {
                            { Text(unit.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant) }
                        } else {
                            null
                        },
                )
            },
            confirmButton = {
                DialogConfirmButton(
                    label = tr("Save"),
                    enabled = text.toIntOrNull() != null,
                    onClick = { guardar() },
                )
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(tr("Cancel")) } },
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TextSetting(
    spec: SettingSpec.Text,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    scope: SettingsPageScope,
    error: String? = null,
    enabled: Boolean = true,
) {
    val current = settings?.optString(spec.key, "") ?: ""
    var open by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    val shown =
        when {
            spec.secret && current.isNotEmpty() -> "••••••••"
            current.isEmpty() -> "—"
            else -> current
        }
    SettingCard(onClick = if (enabled) ({ open = true }) else null, shape = shape, rowKey = spec.key, scope = scope) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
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
        Text(
            shown,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 140.dp),
        )
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        var text by remember(spec.key, current) { mutableStateOf(current) }
        fun guardar() {
            onSettingChange(spec.key, text)
            open = false
        }
        MdmDialog(
            onDismissRequest = { open = false },
            title = { SettingsDialogTitle(icon = R.drawable.glyph_sliders, text = tr(spec.label)) },
            text = {
                MdmTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = if (spec.secret) tr("Password") else tr("Value"),
                    visualTransformation =
                        if (spec.secret) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { guardar() }),
                )
            },
            confirmButton = {
                DialogConfirmButton(label = tr("Save"), onClick = { guardar() })
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(tr("Cancel")) } },
        )
    }
}


@Composable
private fun LoginsPage(
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    onOpenCerts: () -> Unit = {},
    scope: SettingsPageScope,
) {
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
        SettingsHero(MdmSettingsSection.Logins)
        MdmGroupedColumn(count = logins.length() + 1) { index, shape ->
            if (index == logins.length()) {
                AddRow(label = tr("Add login"), shape = shape, onClick = { openEntry(-1) })
            } else {
                val entry = logins.optJSONArray(index)
                val host = entry?.optString(0).orEmpty()
                val who = entry?.optString(1).orEmpty()
                SettingCard(onClick = { openEntry(index) }, shape = shape) {
                    SettingBadge(icon = R.drawable.glyph_settings_logins, size = 36.dp)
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
            shape = MaterialTheme.shapes.extraLarge,
            onClick = onOpenCerts,
        )
    }
    if (showDialog) {
        val editing = editIndex in 0 until logins.length()
        MdmDialog(
            onDismissRequest = { showDialog = false },
            title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_logins, text = if (editing) tr("Edit login") else tr("New login")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple(site, "Site", { v: String -> site = v }),
                        Triple(user, "Username", { v: String -> user = v }),
                        Triple(pass, "Password", { v: String -> pass = v }),
                    ).forEach { (value, label, change) ->
                        MdmTextField(
                            value = value,
                            onValueChange = change,
                            label = tr(label),
                            visualTransformation = if (label == "Password") PasswordVisualTransformation() else VisualTransformation.None,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            },
            confirmButton = {
                DialogConfirmButton(
                    label = if (editing) tr("Save") else tr("Add"),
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
                )
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text(tr("Cancel")) } },
        )
    }
}

@Composable
private fun AccountsPage(
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    onAddAccount: () -> Unit = {},
    scope: SettingsPageScope,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val arr = settings?.optJSONArray("debrid_accounts") ?: JSONArray()
    fun save(next: JSONArray) = onSettingChange("debrid_accounts", next.toString())
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Accounts)
        InfoRow(
            label = tr("Debrid service accounts"),
            supporting = tr("Download file-host links through these accounts"),
            value = arr.length().toString(),
            shape = MaterialTheme.shapes.extraLarge,
        )
        MdmGroupedColumn(count = arr.length() + 1) { index, shape ->
            if (index == arr.length()) {
                AddRow(label = tr("Add an account"), shape = shape, onClick = onAddAccount)
            } else {
                val o = arr.optJSONObject(index) ?: JSONObject()
                val service = o.optString("service").ifEmpty { tr("Service") }
                val user = o.optString("user")
                val state = o.optString("state")
                val enabled = o.optBoolean("enabled", true)
                SettingCard(shape = shape) {
                    SettingBadge(icon = R.drawable.glyph_settings_accounts, size = 36.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(service, style = MaterialTheme.typography.bodyLarge)
                        val sub = listOf(user, tr(state)).filter { it.isNotBlank() }.joinToString(" · ")
                        if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    MdmSwitch(
                        checked = enabled,
                        onCheckedChange = { on ->
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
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
                            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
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
}

@Composable
private fun SiteRulesPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit, scope: SettingsPageScope) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("site_rules") ?: JSONArray()
    var editing by remember { mutableStateOf<JSONObject?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.SiteRules)
        MdmGroupedColumn(count = arr.length() + 1) { index, shape ->
            if (index == arr.length()) {
                AddRow(label = tr("Add a rule"), shape = shape, onClick = { editing = JSONObject() })
            } else {
                val o = arr.optJSONObject(index) ?: JSONObject()
                SettingCard(
                    onClick = { editing = JSONObject(o.toString()).put("_index", index) },
                    shape = shape,
                ) {
                    SettingBadge(icon = R.drawable.glyph_settings_site_rules, size = 36.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(o.optString("site").ltrIsolated(), style = MaterialTheme.typography.bodyLarge)
                        val parts = ArrayList<String>()
                        if (o.optString("user_agent").isNotBlank()) parts.add(tr("User-Agent"))
                        if (o.optBoolean("browser_like")) parts.add(tr("Browser-like"))
                        if (o.optJSONArray("headers")?.length() ?: 0 > 0) parts.add(tr("headers"))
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
    MdmDialog(
        onDismissRequest = onDismiss,
        title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_site_rules, text = tr("Site rule")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(site, "Site") { v: String -> site = v },
                    Triple(agent, "User-Agent") { v: String -> agent = v },
                    Triple(headers, "Headers (Name: value, one per line)") { v: String -> headers = v },
                ).forEach { (value, label, change) ->
                    MdmTextField(
                        value = value,
                        onValueChange = change,
                        label = tr(label),
                        singleLine = label != "Headers (Name: value, one per line)",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                SwitchRow(
                    label = tr("Connect as a browser does"),
                    checked = browserLike,
                    onCheckedChange = { browserLike = it },
                    shape = RoundedCornerShape(14.dp),
                )
            }
        },
        confirmButton = {
            DialogConfirmButton(
                label = tr("Save"),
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
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

@Composable
private fun AllowedCertsPage(settings: JSONObject?, onSettingChange: (String, String) -> Unit, scope: SettingsPageScope) {
    val colors = MaterialTheme.colorScheme
    val arr = settings?.optJSONArray("allowed_certs") ?: JSONArray()
    var removing by remember { mutableStateOf<Int?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Certs)
        if (arr.length() == 0) {
            EmptyNoticeCard(icon = R.drawable.glyph_settings_certs, text = tr("No certificates allowed"))
        } else {
            MdmGroupedColumn(count = arr.length()) { index, shape ->
                val o = arr.optJSONObject(index) ?: JSONObject()
                val host = o.optString("host")
                val port = o.optInt("port")
                val problem = o.optString("problem")
                SettingCard(shape = shape) {
                    SettingBadge(icon = R.drawable.glyph_settings_certs, size = 36.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text((if (port > 0) "$host:$port" else host).ltrIsolated(), style = MaterialTheme.typography.bodyLarge)
                        if (problem.isNotBlank()) Text(tr(problem), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    IconButton(onClick = { removing = index }, modifier = Modifier.size(40.dp)) {
                        Icon(painterResource(R.drawable.glyph_trash), contentDescription = tr("Remove certificate"), tint = colors.error, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
    val at = removing
    if (at != null) {
        MdmDialog(
            onDismissRequest = { removing = null },
            title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_certs, text = tr("Remove this certificate?")) },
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
private fun NotificationSettingsPage(notificationsOn: Boolean, scope: SettingsPageScope) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Notifications)
        MdmGroupedColumn(count = 1) { _, shape ->
            SettingCard(
                onClick = {
                    val i = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    runCatching { context.startActivity(i) }
                },
                shape = shape,
                rowKey = "notifications",
                scope = scope,
            ) {
                SettingBadge(icon = R.drawable.glyph_settings_notifications, size = 36.dp)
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
}

@Composable
private fun InfoRow(
    label: String,
    value: String? = null,
    supporting: String? = null,
    shape: Shape,
    rowKey: String? = null,
    scope: SettingsPageScope? = null,
) {
    val colors = MaterialTheme.colorScheme
    SettingCard(shape = shape, rowKey = rowKey, scope = scope) {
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
            SettingValueChip(value)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeSelectorRow(
    mode: MdmThemeMode,
    onModeChange: (MdmThemeMode) -> Unit,
    shape: Shape,
    scope: SettingsPageScope,
) {
    val colors = MaterialTheme.colorScheme
    SettingCard(
        shape = shape,
        rowKey = "theme",
        scope = scope,
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(tr("Theme"), style = MaterialTheme.typography.bodyLargeEmphasized, color = colors.onSurface)
            Row(
                modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MdmThemeMode.entries.forEach { option ->
                    ThemeOptionCard(
                        option = option,
                        selected = option == mode,
                        label =
                            tr(
                                when (option) {
                                    MdmThemeMode.System -> "Follow the phone"
                                    MdmThemeMode.Light -> "Light"
                                    MdmThemeMode.Dark -> "Dark"
                                }
                            ),
                        onClick = { onModeChange(option) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeOptionCard(
    option: MdmThemeMode,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by
        animateFloatAsState(
            targetValue = if (pressed) 0.95f else 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 650f),
            label = "themePress",
        )
    val bg by
        animateColorAsState(
            targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
            animationSpec = tween(durationMillis = 140, easing = StrongEaseOut),
            label = "themeBg",
        )
    val borderColor by
        animateColorAsState(
            targetValue = if (selected) colors.primary else colors.outlineVariant,
            animationSpec = tween(durationMillis = 140, easing = StrongEaseOut),
            label = "themeBorder",
        )
    val borderWidth by
        animateDpAsState(
            targetValue = if (selected) 2.dp else 1.dp,
            animationSpec = tween(durationMillis = 140, easing = StrongEaseOut),
            label = "themeBorderWidth",
        )
    Box(modifier = modifier) {
        Surface(
            onClick = {
                if (!selected) {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onClick()
                }
            },
            modifier = Modifier.fillMaxSize().graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
            shape = RoundedCornerShape(20.dp),
            color = bg,
            border = BorderStroke(borderWidth, borderColor),
            interactionSource = interaction,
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
        AnimatedVisibility(
            visible = selected,
            modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
            enter = fadeIn(tween(120, easing = StrongEaseOut)) + scaleIn(initialScale = 0.8f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f)),
            exit = fadeOut(tween(80)) + scaleOut(targetScale = 0.8f),
        ) {
            Surface(
                modifier = Modifier.size(20.dp),
                shape = CircleShape,
                color = colors.primary,
                contentColor = colors.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.glyph_check), contentDescription = null, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ThemePreview(option: MdmThemeMode) {
    val radius = RoundedCornerShape(10.dp)
    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(62.dp)
                .clip(radius)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, radius),
    ) {
        when (option) {
            MdmThemeMode.Light ->
                ThemePreviewPage(
                    bg = LightColors.surface,
                    line = LightColors.onSurfaceVariant,
                    soft = LightColors.outlineVariant,
                    accent = LightColors.primary,
                    modifier = Modifier.fillMaxSize(),
                )
            MdmThemeMode.Dark ->
                ThemePreviewPage(
                    bg = DarkColors.surface,
                    line = DarkColors.onSurfaceVariant,
                    soft = DarkColors.outlineVariant,
                    accent = DarkColors.primary,
                    modifier = Modifier.fillMaxSize(),
                )
            MdmThemeMode.System ->
                Row(modifier = Modifier.fillMaxSize()) {
                    ThemePreviewPage(
                        bg = LightColors.surface,
                        line = LightColors.onSurfaceVariant,
                        soft = LightColors.outlineVariant,
                        accent = LightColors.primary,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    ThemePreviewPage(
                        bg = DarkColors.surface,
                        line = DarkColors.onSurfaceVariant,
                        soft = DarkColors.outlineVariant,
                        accent = DarkColors.primary,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
        }
    }
}

@Composable
private fun ThemePreviewPage(
    bg: Color,
    line: Color,
    soft: Color,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val radius = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier.background(bg, radius).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(Modifier.size(8.dp).background(accent, CircleShape))
            Box(Modifier.height(3.dp).weight(1f).background(line, RoundedCornerShape(2.dp)))
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(soft, RoundedCornerShape(2.dp)))
        Box(Modifier.fillMaxWidth(0.7f).height(3.dp).background(soft, RoundedCornerShape(2.dp)))
        Box(Modifier.width(22.dp).height(7.dp).background(accent, RoundedCornerShape(4.dp)))
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape,
    supporting: String? = null,
    enabled: Boolean = true,
    rowKey: String? = null,
    scope: SettingsPageScope? = null,
) {
    val colors = MaterialTheme.colorScheme
    SettingCard(
        onClick = if (enabled) ({ onCheckedChange(!checked) }) else null,
        modifier =
            Modifier.semantics {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                if (!enabled) disabled()
            },
        shape = shape,
        enabled = enabled,
        rowKey = rowKey,
        scope = scope,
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
private fun SelectedCheckBadge() {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.size(22.dp),
        shape = CircleShape,
        color = colors.primary,
        contentColor = colors.onPrimary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(R.drawable.glyph_check), contentDescription = null, modifier = Modifier.size(13.dp))
        }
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
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SettingsHero(MdmSettingsSection.Language)
        MdmSearchPill(
            query = query,
            onQueryChange = { query = it },
            placeholder = tr("Find"),
            modifier = Modifier.fillMaxWidth(),
        )
        if (needle.isEmpty()) {
            SettingCard(
                onClick = { onSetLanguage("") },
                shape = MaterialTheme.shapes.extraLarge,
                color = if (current.isBlank()) colors.secondaryContainer else colors.surfaceContainer,
            ) {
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
                if (current.isBlank()) SelectedCheckBadge()
            }
        }
        if (items.isEmpty()) {
            EmptyNoticeCard(icon = R.drawable.glyph_globe, text = tr("No language matches the search"))
        }
        MdmGroupedColumn(count = items.size) { index, shape ->
            val o = items[index]
            val code = o.optString("code")
            val on = current.equals(code, ignoreCase = true)
            SettingCard(
                onClick = { onSetLanguage(code) },
                shape = shape,
                color = if (on) colors.secondaryContainer else colors.surfaceContainer,
            ) {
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
                if (on) SelectedCheckBadge()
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
    MdmDialog(
        onDismissRequest = onDismiss,
        title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_downloads, text = tr(if (key.isBlank()) "Add category" else "Category properties")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(name, "Name") { v: String -> name = v },
                    Triple(types, "File types (MP4 MKV ...)") { v: String -> types = v },
                    Triple(sites, "Sites (a.com *.a.com)") { v: String -> sites = v },
                    Triple(folder, "Folder") { v: String -> folder = v },
                ).forEachIndexed { i, (value, label, change) ->
                    MdmTextField(
                        value = value,
                        onValueChange = change,
                        label = tr(label),
                        enabled = editable || i == 3,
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
            DialogConfirmButton(
                label = tr("Save"),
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
            )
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    MdmDialog(
        onDismissRequest = onDismiss,
        title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_accounts, text = tr("Add an account")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Service"), style = MaterialTheme.typography.labelLargeEmphasized, color = colors.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    services.forEachIndexed { i, name ->
                        ChoiceChip(
                            label = name,
                            selected = service == i,
                            enabled = !busy,
                            onClick = { service = i },
                        )
                    }
                }
                if (byPassword) {
                    MdmTextField(value = user, onValueChange = { user = it }, label = tr("User name"), modifier = Modifier.fillMaxWidth())
                    MdmTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = tr("Password"),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    DialogConfirmButton(
                        label = tr("Sign in"),
                        enabled = !busy && user.isNotBlank() && password.isNotEmpty(),
                        onClick = {
                            onSignin(JSONObject().put("service", service).put("mode", "password").put("user", user).put("password", password).toString())
                        },
                    )
                } else if (byCode) {
                    DialogConfirmButton(
                        label = tr("Sign in in the browser"),
                        enabled = !busy,
                        onClick = { onSignin(JSONObject().put("service", service).put("mode", "code").toString()) },
                    )
                }
                if (!byPassword) {
                    MdmTextField(value = token, onValueChange = { token = it }, label = tr("API token"), modifier = Modifier.fillMaxWidth())
                    TextButton(
                        enabled = !busy && token.isNotBlank(),
                        onClick = { onSignin(JSONObject().put("service", service).put("mode", "token").put("token", token).toString()) },
                    ) { Text(tr("Sign in with token"), style = MaterialTheme.typography.labelLargeEmphasized) }
                }
                when (state) {
                    "busy" -> Text(tr("Asking the service..."), style = MaterialTheme.typography.bodyMedium)
                    "waiting" -> {
                        val code = status?.optString("code").orEmpty()
                        val page = status?.optString("page").orEmpty()
                        val left = status?.optLong("left") ?: 0
                        Text(code, style = MaterialTheme.typography.headlineMedium.mdmTnum(), color = colors.primary)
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
    SettingsSubheading("Server exceptions")
    MdmGroupedColumn(count = arr.length() + 1) { index, shape ->
        if (index == arr.length()) {
            AddRow(
                label = tr("Add an exception"),
                shape = shape,
                onClick = { editingIndex = -1; editing = JSONObject().put("host", "").put("count", 8) },
            )
        } else {
            val pair = arr.optJSONArray(index)
            val host = pair?.optString(0).orEmpty()
            val count = pair?.optInt(1) ?: 8
            SettingCard(onClick = {
                editingIndex = index
                editing = JSONObject().put("host", host).put("count", count)
            }, shape = shape) {
                SettingBadge(icon = R.drawable.glyph_settings_connection, size = 36.dp)
                Text(host.ltrIsolated(), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                SettingValueChip(count.toString())
            }
        }
    }
    editing?.let { edit ->
        var host by remember(edit) { mutableStateOf(edit.optString("host")) }
        var count by remember(edit) { mutableStateOf(edit.optInt("count", 8).toString()) }
        MdmDialog(
            onDismissRequest = { editing = null },
            title = { SettingsDialogTitle(icon = R.drawable.glyph_settings_connection, text = tr("Connections to a server")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MdmTextField(value = host, onValueChange = { host = it }, label = tr("Server (e.g. *.example.com)"), modifier = Modifier.fillMaxWidth())
                    MdmTextField(value = count, onValueChange = { count = it.filter(Char::isDigit) }, label = tr("Number of connections"), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                DialogConfirmButton(
                    label = tr("Save"),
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
                )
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
    scope: SettingsPageScope,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val current = settings?.optInt(spec.key, spec.options.firstOrNull()?.first ?: 0)
    var open by remember { mutableStateOf(false) }
    val label = tr(spec.options.firstOrNull { it.first == current }?.second ?: current.toString())
    SettingCard(onClick = if (enabled) ({ open = true }) else null, shape = shape, rowKey = spec.key, scope = scope) {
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
            SettingValueChip(label)
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        MdmChoiceDialog(
            title = tr(spec.label),
            options = spec.options.map { tr(it.second) },
            selected = spec.options.indexOfFirst { it.first == current },
            onDismiss = { open = false },
            onPick = { i ->
                onSettingChange(spec.key, spec.options[i].first.toString())
                open = false
            },
        )
    }
}

@Composable
private fun TextChoiceSetting(
    spec: SettingSpec.TextChoice,
    settings: JSONObject?,
    onSettingChange: (String, String) -> Unit,
    shape: Shape,
    scope: SettingsPageScope,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val fallback = spec.options.firstOrNull()?.first ?: ""
    val current = settings?.optString(spec.key, fallback).orEmpty().ifEmpty { fallback }
    var open by remember { mutableStateOf(false) }
    val label = spec.options.firstOrNull { it.first == current }?.second ?: current
    val display = tr(label)
    SettingCard(onClick = if (enabled) ({ open = true }) else null, shape = shape, rowKey = spec.key, scope = scope) {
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
            SettingValueChip(display)
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
    if (open) {
        MdmChoiceDialog(
            title = tr(spec.label),
            options = spec.options.map { tr(it.second) },
            selected = spec.options.indexOfFirst { it.first == current },
            onDismiss = { open = false },
            onPick = { i ->
                onSettingChange(spec.key, spec.options[i].first)
                open = false
            },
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun sectionShape(index: Int): Shape =
    when (index % 4) {
        0 -> MaterialShapes.Cookie9Sided.toShape()
        1 -> MaterialShapes.Clover4Leaf.toShape()
        2 -> MaterialShapes.Cookie12Sided.toShape()
        else -> MaterialShapes.Cookie4Sided.toShape()
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingBadge(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    shape: Shape? = null,
    container: Color = MaterialTheme.colorScheme.secondaryContainer,
    content: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    iconSize: Dp = 20.dp,
) {
    val badgeShape =
        if (shape != null) {
            shape
        } else {
            MaterialShapes.Cookie12Sided.toShape()
        }
    Surface(modifier = modifier.size(size), shape = badgeShape, color = container, contentColor = content) {
        Box(contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun SettingsHero(section: MdmSettingsSection, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = sectionShape(section.ordinal)
    val subtitle = tr(sectionSubtitles[section] ?: "")
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingBadge(
            icon = section.icon,
            size = 60.dp,
            shape = shape,
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            iconSize = 30.dp,
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsBackdrop(modifier: Modifier = Modifier, seed: Int = 0) {
    val colors = MaterialTheme.colorScheme
    val shapes =
        listOf(
            MaterialShapes.Cookie9Sided.toShape(),
            MaterialShapes.Clover4Leaf.toShape(),
            MaterialShapes.Cookie12Sided.toShape(),
        )
    val dir = LocalLayoutDirection.current
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val big = 260.dp.toPx()
        val medium = 180.dp.toPx()
        val small = 88.dp.toPx()
        val topShape = shapes[seed % shapes.size]
        val bottomShape = shapes[(seed + 1) % shapes.size]
        val accentShape = shapes[(seed + 2) % shapes.size]
        translate(left = w - big * 0.60f, top = -big * 0.30f) {
            drawOutline(topShape.createOutline(Size(big, big), dir, this), colors.surfaceContainerLow)
        }
        translate(left = -medium * 0.42f, top = h - medium * 0.55f) {
            drawOutline(bottomShape.createOutline(Size(medium, medium), dir, this), colors.surfaceContainer)
        }
        translate(left = w - small * 0.55f, top = h * 0.42f) {
            drawOutline(accentShape.createOutline(Size(small, small), dir, this), colors.primaryContainer)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingCard(
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.extraLarge,
    enabled: Boolean = true,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    horizontalSpacing: Dp = 12.dp,
    rowKey: String? = null,
    scope: SettingsPageScope? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press = remember { Animatable(1f) }
    LaunchedEffect(pressed) {
        if (pressed) {
            press.animateTo(0.965f, tween(durationMillis = 90, easing = StrongEaseOut))
        } else {
            press.animateTo(1f, spring(dampingRatio = 0.58f, stiffness = 620f))
        }
    }
    val pulse = remember { Animatable(0f) }
    val active = rowKey != null && scope?.tracker?.highlightKey == rowKey
    val highlightTick = scope?.tracker?.highlightTick ?: 0
    LaunchedEffect(active, highlightTick) {
        if (active) {
            pulse.snapTo(1f)
            pulse.animateTo(0f, tween(durationMillis = 1200, easing = FastOutSlowInEasing))
            if (rowKey != null) {
                scope?.tracker?.clear(rowKey)
            }
        } else if (pulse.value > 0f) {
            pulse.animateTo(0f, tween(durationMillis = 160, easing = StrongEaseOut))
        }
    }
    val pulseValue = pulse.value
    val baseColor = if (enabled) color else colors.surfaceContainerLow
    val fill = if (pulseValue > 0f) lerp(baseColor, colors.secondaryContainer, pulseValue.coerceIn(0f, 1f)) else baseColor
    val trackKey = rowKey
    val trackScope = scope
    val tracking =
        if (trackKey != null && trackScope != null) {
            Modifier.onGloballyPositioned { coords -> trackScope.rowCoords["${trackScope.path}#$trackKey"] = coords }
        } else {
            Modifier
        }
    val animatedModifier =
        modifier
            .then(tracking)
            .graphicsLayer {
                val s = press.value * (1f + 0.014f * pulseValue)
                scaleX = s
                scaleY = s
            }
    val row: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            content = content,
        )
    }
    if (onClick != null) {
        Surface(
            onClick = {
                if (enabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    onClick()
                }
            },
            modifier = animatedModifier,
            enabled = enabled,
            shape = shape,
            color = fill,
            contentColor = colors.onSurface,
            interactionSource = interaction,
        ) { row() }
    } else {
        Surface(modifier = animatedModifier, shape = shape, color = fill, contentColor = colors.onSurface) { row() }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingValueChip(text: String, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(percent = 50),
        color = colors.surfaceContainerHigh,
        contentColor = colors.onSurface,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLargeEmphasized.mdmTnum(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsDialogTitle(@DrawableRes icon: Int, text: String) {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialShapes.Cookie9Sided.toShape()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SettingBadge(
            icon = icon,
            size = 40.dp,
            shape = shape,
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            iconSize = 20.dp,
        )
        Text(text, style = MaterialTheme.typography.titleLargeEmphasized, color = colors.onSurface, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DialogConfirmButton(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    val haptics = LocalHapticFeedback.current
    Button(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
            onClick()
        },
        enabled = enabled,
        shapes = ButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
        contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MinHeight),
    ) {
        Text(label, style = MaterialTheme.typography.labelLargeEmphasized)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AddRow(
    label: String,
    shape: Shape,
    onClick: () -> Unit,
    icon: Int = R.drawable.glyph_add,
    rowKey: String? = null,
    scope: SettingsPageScope? = null,
) {
    val colors = MaterialTheme.colorScheme
    val badgeShape = MaterialShapes.Cookie12Sided.toShape()
    SettingCard(onClick = onClick, shape = shape, rowKey = rowKey, scope = scope) {
        SettingBadge(
            icon = icon,
            size = 34.dp,
            shape = badgeShape,
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            iconSize = 18.dp,
        )
        Text(label, style = MaterialTheme.typography.bodyLargeEmphasized, color = colors.primary, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RootSectionCard(item: MdmSettingsSection, summary: String, shape: Shape, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val badgeShape = sectionShape(item.ordinal)
    SettingCard(onClick = onClick, shape = shape) {
        SettingBadge(icon = item.icon, size = 38.dp, shape = badgeShape)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(tr(item.title), style = MaterialTheme.typography.titleMediumEmphasized, color = colors.onSurface)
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
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchGroupHeader(section: MdmSettingsSection, shape: Shape, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val badgeShape = sectionShape(section.ordinal)
    SettingCard(
        onClick = onClick,
        shape = shape,
        color = colors.surfaceContainerHigh,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        SettingBadge(
            icon = section.icon,
            size = 34.dp,
            shape = badgeShape,
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            iconSize = 18.dp,
        )
        Text(tr(section.title), style = MaterialTheme.typography.titleSmallEmphasized, color = colors.onSurface, modifier = Modifier.weight(1f))
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchOptionCard(hit: OptionHit, shape: Shape, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val badgeShape = sectionShape(hit.section.ordinal)
    SettingCard(onClick = onClick, shape = shape) {
        SettingBadge(icon = hit.section.icon, size = 36.dp, shape = badgeShape)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val context =
                if (hit.group != null) tr(hit.section.title) + " · " + tr(hit.group) else tr(hit.section.title)
            Text(context, style = MaterialTheme.typography.labelSmall, color = colors.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(hit.label, style = MaterialTheme.typography.bodyLargeEmphasized, color = colors.onSurface, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (hit.value.isNotBlank()) {
                Text(
                    hit.value.ltrIsolated(),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NoMatchesCard() {
    val colors = MaterialTheme.colorScheme
    val shape = MaterialShapes.Clover4Leaf.toShape()
    SettingCard(
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
    ) {
        SettingBadge(
            icon = R.drawable.glyph_search,
            size = 40.dp,
            shape = shape,
            container = colors.surfaceContainerHigh,
            content = colors.onSurfaceVariant,
            iconSize = 20.dp,
        )
        Text(tr("No matches"), style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun EmptyNoticeCard(@DrawableRes icon: Int, text: String) {
    val colors = MaterialTheme.colorScheme
    SettingCard(
        shape = MaterialTheme.shapes.extraLarge,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 18.dp),
    ) {
        SettingBadge(icon = icon, size = 40.dp, container = colors.surfaceContainerHigh, content = colors.onSurfaceVariant, iconSize = 20.dp)
        Text(text, style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun BrowserPage(
    browserAdBlock: Boolean,
    onBrowserAdBlockChange: (Boolean) -> Unit,
    onOpenBrowserSettings: () -> Unit,
    scope: SettingsPageScope,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SettingsHero(MdmSettingsSection.Browser)
        MdmGroupedColumn(count = 3) { index, shape ->
            when (index) {
                0 ->
                    SwitchRow(
                        label = tr("Block ads and trackers"),
                        checked = browserAdBlock,
                        onCheckedChange = onBrowserAdBlockChange,
                        shape = shape,
                        rowKey = "adblock",
                        scope = scope,
                    )
                1 ->
                    InfoRow(
                        label = tr("Search engine"),
                        value = "Google",
                        shape = shape,
                    )
                else ->
                    SettingCard(onClick = onOpenBrowserSettings, shape = shape, rowKey = "browser_settings", scope = scope) {
                        SettingBadge(icon = R.drawable.glyph_globe, size = 36.dp)
                        Text(tr("Browser settings"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Icon(painterResource(R.drawable.glyph_chevron), contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ChoiceChip(label: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (pressed) 0.94f else 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = 650f),
            label = "chipPress",
        )
    val bg by
        animateColorAsState(
            targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainerHigh,
            animationSpec = tween(durationMillis = 140, easing = StrongEaseOut),
            label = "chipBg",
        )
    val fg by
        animateColorAsState(
            targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
            animationSpec = tween(durationMillis = 140, easing = StrongEaseOut),
            label = "chipFg",
        )
    Surface(
        onClick = {
            if (!selected && enabled) {
                haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                onClick()
            }
        },
        modifier = Modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        enabled = enabled,
        shape = RoundedCornerShape(percent = 50),
        color = bg,
        contentColor = fg,
        interactionSource = interaction,
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

