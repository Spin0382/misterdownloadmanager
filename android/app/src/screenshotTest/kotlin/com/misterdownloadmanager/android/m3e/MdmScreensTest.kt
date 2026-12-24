package com.misterdownloadmanager.android.m3e

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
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
import com.misterdownloadmanager.android.m3e.ui.MdmSettingsSection
import com.misterdownloadmanager.android.m3e.ui.MdmStrings
import org.json.JSONObject

private const val BREAKPOINT_MOBILE_WIDTH = 360
private const val BREAKPOINT_MOBILE_HEIGHT = 800

private fun sampleHome(): MdmHomeState = MdmHomeState()

private fun sampleDownloads(): List<MdmDownload> =
    listOf(
        MdmDownload(
            id = 1,
            name = "sintel-4k.mp4",
            status = MdmDownloadStatus.Active,
            detail = "4.2 MB/s, 3 min left",
            progress = 0.62f,
            kind = "video",
        ),
        MdmDownload(
            id = 2,
            name = "ubuntu-24.04.2-desktop-amd64.iso",
            status = MdmDownloadStatus.Queued,
            detail = "Waiting in queue",
        ),
        MdmDownload(
            id = 3,
            name = "debian-12.5.0-amd64-netinst.iso",
            status = MdmDownloadStatus.Done,
            detail = "642 MB",
        ),
        MdmDownload(
            id = 4,
            name = "project-archive.tar.gz",
            status = MdmDownloadStatus.Failed,
            detail = "Not enough free space",
        ),
    )


private const val SPANISH_PREVIEW_TSV =
    "\tHome\tInicio\n" +
        "\tDownloads\tDescargas\n" +
        "\tBrowser\tNavegador\n" +
        "\tQueues\tColas\n" +
        "\tSettings\tAjustes\n" +
        "\tDownloading now\tDescargando ahora\n" +
        "\t{n} running\t{n} en ejecución\n" +
        "\t{n} paused\t{n} pausadas\n" +
        "\t{n} queued\t{n} en cola\n" +
        "\tPause all\tPausar todo\n" +
        "\tUnfinished\tIncompletas\n" +
        "\tFinished\tCompletadas\n" +
        "\tFailed\tError\n" +
        "\tFree space\tEspacio libre\n" +
        "\tConnection\tConexión\n" +
        "\tNext run\tPróxima ejecución\n" +
        "\tUpload\tSubida\n" +
        "\tNone\tNinguno\n" +
        "\tNo upload\tNinguna\n" +
        "\tPrincipal\tPrincipal\n" +
        "\tGeneral\tGeneral\n" +
        "\tBrowser & network\tNavegador y red\n" +
        "\tPrivacy & accounts\tPrivacidad y cuentas\n" +
        "\tData & app\tDatos y app\n" +
        "\tConnection\tConexión\n" +
        "\tTorrents\tTorrents\n" +
        "\tVideos\tVídeos\n" +
        "\tHelpers\tAyudantes\n" +
        "\tArchives\tArchivos\n" +
        "\tLink grabber\tCapturador de enlaces\n" +
        "\tBrowser\tNavegador\n" +
        "\tNotifications\tNotificaciones\n" +
        "\tAppearance\tApariencia\n" +
        "\tLanguage\tIdioma\n" +
        "\tProxy / Socks\tProxy/Socks\n" +
        "\tSite logins\tInicios de sesión de sitios\n" +
        "\tAccounts\tCuentas\n" +
        "\tSite rules\tReglas de sitio\n" +
        "\tAllowed certificates\tCertificados permitidos\n" +
        "\tExport and import\tExportar e importar\n" +
        "\tAbout\tAcerca de\n" +
        "\tSearch settings\tBuscar ajustes\n" +
        "\tShow desktop settings\tMostrar ajustes de escritorio\n" +
        "\tAll\tTodo\n" +
        "\tDownloading\tDescargando\n" +
        "\tSearch downloads\tBuscar descargas\n" +
        "\tNo downloads yet\tAún no hay descargas\n" +
        "\tAdd link\tAñadir vínculo\n" +
        "\tSort downloads\tOrdenar descargas\n" +
        "\t3 min left\t3 min restantes\n" +
        "\tToday, 22:00\tHoy, 22:00\n" +
        "\t1 paused\t1 pausada\n" +
        "\tOffer to download links copied to the clipboard\tOfrecer la descarga de los enlaces copiados al portapapeles\n" +
        "\tConfirm before deleting downloads\tConfirmar antes de eliminar descargas\n" +
        "\tShow Download complete dialog\tMostrar diálogo de descarga completada\n" +
        "\tDelete finished files permanently\tEliminar archivos terminados definitivamente\n" +
        "\tKeep private-window downloads in the list\tMantener en la lista las descargas de ventanas privadas\n" +
        "\tRecord download statistics\tRegistrar estadísticas de descargas\n" +
        "\tMain download queue\tCola de descarga principal\n" +
        "\tSynchronization queue\tCola de sincronización\n" +
        "\t{n} downloads\t{n} descargas\n" +
        "\tStart\tIniciar\n" +
        "\tStop\tDetener\n" +
        "\tNew queue\tNueva cola\n" +
        "\tQueue options\tOpciones de la cola\n" +
        "\tDelete queue\tEliminar cola\n" +
        "\tDelete\tEliminar\n" +
        "\tCancel\tCancelar\n" +
        "\tClipboard links\tEnlaces del portapapeles\n" +
        "\tOffer to download copied links\tOfrecer descargar los enlaces copiados\n" +
        "\tPrivate downloads\tDescargas privadas\n" +
        "\tKeep private-window downloads in the list\tMantener la lista de descargas privadas\n" +
        "\tSearch\tBuscar\n" +
        "\tNo queues yet\tAún no hay colas\n" +
        "\tAdd a link or create a queue to organize your downloads.\tAñade un vínculo o crea una cola para organizar tus descargas.\n" +
        "\tAdd link\tAñadir vínculo\n" +
        "\tWaiting in queue\tEn cola de espera\n" +
        "\tNot enough free space\tNo hay suficiente espacio libre\n" +
        "\t4.2 MB/s, 3 min left\t4.2 MB/s, 3 min restantes\n"

@Composable
private fun SpanishStrings(content: @Composable () -> Unit) {
    val before = remember { MdmStrings.map to MdmStrings.rtl }
    if (MdmStrings.map["Settings"] != "Ajustes") MdmStrings.load(SPANISH_PREVIEW_TSV, false)
    DisposableEffect(Unit) {
        onDispose {
            MdmStrings.map = before.first
            MdmStrings.rtl = before.second
        }
    }
    content()
}

@PreviewTest
@Preview(name = "Home light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeLightPreview() {
    MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(name = "Home dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeDarkPreview() {
    MdmTheme(dark = true) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(
    name = "Home large font",
    widthDp = BREAKPOINT_MOBILE_WIDTH,
    heightDp = BREAKPOINT_MOBILE_HEIGHT,
    fontScale = 1.3f,
    showBackground = true,
)
@Composable
fun HomeLargeFontPreview() {
    MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(name = "Home idle", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeIdlePreview() {
    MdmTheme(dark = false) {
        MdmHomeScreen(
            state =
                MdmHomeState(
                    allDone = true,
                    rate = "0 B/s",
                    running = 0,
                    paused = 0,
                    progress = 0f,
                    summary = "",
                    unfinished = 0,
                    finished = 18,
                    failed = 0,
                    waitingInQueue = 0,
                    nextRun = "None",
                    upload = "None",
                )
        )
    }
}

@PreviewTest
@Preview(
    name = "Home Arabic",
    widthDp = BREAKPOINT_MOBILE_WIDTH,
    heightDp = BREAKPOINT_MOBILE_HEIGHT,
    locale = "ar",
    showBackground = true,
)
@Composable
fun HomeArabicPreview() {
    MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) }
}

@PreviewTest
@Preview(name = "Downloads light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsLightPreview() {
    MdmTheme(dark = false) { MdmDownloadsScreen(items = sampleDownloads()) }
}

@PreviewTest
@Preview(name = "Downloads dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsDarkPreview() {
    MdmTheme(dark = true) { MdmDownloadsScreen(items = sampleDownloads()) }
}

@PreviewTest
@Preview(name = "Queues light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesLightPreview() {
    MdmTheme(dark = false) {
        MdmQueuesScreen(
            queues =
                listOf(
                    MdmQueue("Main", running = true, count = 3),
                    MdmQueue("Music", running = false, count = 2),
                )
        )
    }
}

@PreviewTest
@Preview(name = "Downloads empty", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsEmptyPreview() {
    MdmTheme(dark = false) { MdmDownloadsScreen(items = emptyList()) }
}

@PreviewTest
@Preview(name = "Queues empty", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesEmptyPreview() {
    MdmTheme(dark = false) { MdmQueuesScreen(queues = emptyList()) }
}

@PreviewTest
@Preview(name = "Settings appearance", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsAppearancePreview() {
    MdmTheme(dark = true, amoled = true) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Appearance,
            amoled = true,
            themeMode = MdmThemeMode.Dark,
        )
    }
}

@PreviewTest
@Preview(name = "Settings light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsLightPreview() {
    MdmTheme(dark = false) { MdmSettingsScreen() }
}

@PreviewTest
@Preview(name = "Settings dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsDarkPreview() {
    MdmTheme(dark = true) { MdmSettingsScreen() }
}

@PreviewTest
@Preview(name = "Settings downloads", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsDownloadsPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Downloads,
            settings = JSONObject().put("retry_failed", 0).put("mark_downloads", true),
        )
    }
}

@PreviewTest
@Preview(name = "Home Spanish", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeSpanishPreview() {
    SpanishStrings { MdmTheme(dark = true) { MdmHomeScreen(state = sampleHome()) } }
}

@PreviewTest
@Preview(name = "Settings Spanish", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsSpanishPreview() {
    SpanishStrings { MdmTheme(dark = true) { MdmSettingsScreen() } }
}

@PreviewTest
@Preview(name = "Settings General", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsGeneralPreview() {
    SpanishStrings {
        MdmTheme(dark = false) { MdmSettingsScreen(startSection = MdmSettingsSection.General) }
    }
}

@PreviewTest
@Preview(name = "Downloads Spanish long error", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsSpanishPreview() {
    SpanishStrings {
        MdmTheme(dark = true) {
            MdmDownloadsScreen(
                items =
                    listOf(
                        MdmDownload(
                            id = 1,
                            name = "a.bin",
                            status = MdmDownloadStatus.Failed,
                            detail =
                                "No se pudo encontrar invalid.invalid (failed to lookup address information: No address associated with hostname)",
                        ),
                        MdmDownload(
                            id = 2,
                            name = "ubuntu-24.04.2-desktop-amd64.iso",
                            status = MdmDownloadStatus.Active,
                            detail = "4.2 MB/s, 3 min left",
                            progress = 0.62f,
                        ),
                    )
            )
        }
    }
}

@PreviewTest
@Preview(name = "Queues Spanish", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesSpanishPreview() {
    SpanishStrings {
        MdmTheme(dark = true) {
            MdmQueuesScreen(
                queues =
                    listOf(
                        MdmQueue("Main download queue", running = false, count = 0, builtin = true),
                        MdmQueue("Synchronization queue", running = true, count = 2, builtin = true),
                        MdmQueue("Música", running = false, count = 2),
                    )
            )
        }
    }
}

@PreviewTest
@Preview(name = "Queues empty Spanish", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesEmptySpanishPreview() {
    SpanishStrings {
        MdmTheme(dark = true) { MdmQueuesScreen(queues = emptyList()) }
    }
}

@PreviewTest
@Preview(
    name = "Downloads large font",
    widthDp = BREAKPOINT_MOBILE_WIDTH,
    heightDp = BREAKPOINT_MOBILE_HEIGHT,
    fontScale = 1.3f,
    showBackground = true,
)
@Composable
fun DownloadsLargeFontPreview() {
    SpanishStrings { MdmTheme(dark = false) { MdmDownloadsScreen(items = sampleDownloads()) } }
}

@PreviewTest
@Preview(
    name = "Settings large font",
    widthDp = BREAKPOINT_MOBILE_WIDTH,
    heightDp = BREAKPOINT_MOBILE_HEIGHT,
    fontScale = 1.3f,
    showBackground = true,
)
@Composable
fun SettingsLargeFontPreview() {
    SpanishStrings { MdmTheme(dark = false) { MdmSettingsScreen() } }
}

@PreviewTest
@Preview(name = "Settings downloads dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsDownloadsDarkPreview() {
    SpanishStrings {
        MdmTheme(dark = true) {
            MdmSettingsScreen(
                startSection = MdmSettingsSection.Downloads,
                settings = JSONObject().put("retry_failed", 3).put("mark_downloads", true),
            )
        }
    }
}
