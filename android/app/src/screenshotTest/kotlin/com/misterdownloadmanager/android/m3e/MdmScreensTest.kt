package com.misterdownloadmanager.android.m3e

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.tools.screenshot.PreviewTest
import com.misterdownloadmanager.android.WelcomeScreen
import com.misterdownloadmanager.android.m3e.theme.MdmTheme
import com.misterdownloadmanager.android.m3e.theme.MdmThemeMode
import com.misterdownloadmanager.android.m3e.ui.LocalMdmStrings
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
import org.json.JSONArray
import org.json.JSONObject

private const val BREAKPOINT_MOBILE_WIDTH = 360
private const val BREAKPOINT_MOBILE_HEIGHT = 800

private fun sampleHome(): MdmHomeState = MdmHomeState()

@Composable
private fun sampleCategories(): JSONArray {
    val map = LocalMdmStrings.current?.map ?: MdmStrings.map
    fun name(source: String) = map[source] ?: source
    return JSONArray()
        .put(JSONObject().put("key", "General").put("name", name("General")).put("folder", "Download/MisterDownloadManager").put("types", ""))
        .put(JSONObject().put("key", "Videos").put("name", name("Videos")).put("folder", "Download/Videos").put("types", "mp4 mkv avi"))
        .put(JSONObject().put("key", "Music").put("name", name("Music")).put("folder", "Download/Music").put("types", "mp3 flac ogg"))
        .put(JSONObject().put("key", "Programs").put("name", name("Programs")).put("folder", "Download/Programs").put("types", "apk exe msi"))
}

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


private fun longDownloads(): List<MdmDownload> =
    (1..10).map { i ->
        val base = sampleDownloads()[(i - 1) % 4]
        base.copy(id = i, name = "${i}. ${base.name}")
    }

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
    "\tFailed\tCon errores\n" +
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
    "\tHelpers\tHerramientas\n" +
    "\tArchives\tComprimidos\n" +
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
    "\tAll\tTodas\n" +
    "\tDownloading\tDescargando\n" +
    "\tSearch downloads\tBuscar descargas\n" +
    "\tNo downloads yet\tAún no hay descargas\n" +
    "\tAdd link\tAñadir enlace\n" +
    "\tSort downloads\tOrdenar descargas\n" +
    "\t3 min left\t3 min restantes\n" +
    "\tToday, 22:00\tHoy, 22:00\n" +
    "\t1 paused\t1 pausada\n" +
    "\tOffer to download links copied to the clipboard\tOfrecer la descarga de los enlaces copiados al portapapeles\n" +
    "\tConfirm before deleting downloads\tConfirmar antes de eliminar descargas\n" +
    "\tShow Download complete dialog\tMostrar diálogo de descarga completada\n" +
    "\tDelete finished files permanently\tEliminar archivos terminados definitivamente\n" +
    "\tKeep private downloads\tConservar descargas privadas\n" +
    "\tKeep private-window downloads in the list\tConservar descargas privadas\n" +
    "\tKeep private-window downloads in the list after MDM closes; when off, they stay in memory only\tConservar las descargas de ventanas privadas en la lista aunque se cierre MDM; si está desactivado, solo se guardan en memoria\n" +
    "\tKeep private-window downloads in the list after the app closes. When off, they stay in memory only and are gone after the app closes.\tSi se desactiva, desaparecen al cerrar la app\n" +
    "\tOne folder for all downloads overrides this setting, so the last folder per category is not remembered.\tUna carpeta para todas las descargas anula este ajuste, así que no se recuerda la última carpeta por categoría.\n" +
    "\tUse the date the server reports as the file's creation date\tUsar la fecha que indica el servidor como fecha de creación del archivo\n" +
    "\tAdd the system's mark that the file came from the internet\tAñadir la marca del sistema que indica que el archivo procede de Internet\n" +
    "\tSet file creation date as provided by the server\tEstablecer la fecha de creación del archivo según lo proporcionado por el servidor\n" +
    "\tMark downloaded files as coming from the internet\tMarcar los archivos descargados como procedentes de Internet\n" +
    "\tRecord download statistics\tRegistrar estadísticas de descargas\n" +
    "\tMain download queue\tCola de descarga principal\n" +
    "\tSynchronization queue\tCola de sincronización\n" +
    "\tMain\tPrincipal\n" +
    "\tMusic\tMúsica\n" +
    "\tPrograms\tProgramas\n" +
    "\tBuilt-in queue\tCola integrada\n" +
    "\tA queue downloads its files a few at a time, now or on a schedule. Add a download to one with Download later.\tUna cola descarga sus archivos de pocos en pocos, ahora o en un horario. Añade una descarga a una con Descargar más tarde.\n" +
    "\tDownloads added to this queue show here.\tLas descargas añadidas a esta cola se muestran aquí.\n" +
    "\tWaiting for its turn\tEsperando su turno\n" +
    "\tWaiting for the queue to start\tEsperando a que la cola se inicie\n" +
    "\tDone\tHecho\n" +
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
    "\tOpen queue\tAbrir cola\n" +
    "\tStart queue\tIniciar cola\n" +
    "\tStop queue\tDetener cola\n" +
    "\tSearch\tBuscar\n" +
    "\tNo queues yet\tAún no hay colas\n" +
    "\tAdd a link or create a queue to organize your downloads.\tAñade un enlace o crea una cola para organizar tus descargas.\n" +
    "\tAdd link\tAñadir enlace\n" +
    "\tWaiting in queue\tEn cola\n" +
    "\tNot enough free space\tNo hay suficiente espacio libre\n" +
    "\t4.2 MB/s, 3 min left\t4,2 MB/s, 3 min restantes\n" +
    "\t1 selected\t1 seleccionada\n" +
    "\t12.4 MB/s\t12,4 MB/s\n" +
    "\t24.1 GB\t24,1 GB\n" +
    "\tShow details\tVer detalles\n" +
    "\tHide details\tOcultar detalles\n" +
    "\t7-Zip path\tRuta de 7-Zip\n" +
    "\tA NextDNS configuration ID is six letters and digits (0-9, a-f).\tUn ID de configuración de NextDNS consta de seis letras y dígitos (0-9, a-f).\n" +
    "\tA time as HH:MM or HH:MM:SS\tUna hora como HH:MM o HH:MM:SS\n" +
    "\tAPI token\tToken de API\n" +
    "\tAccept incoming connections\tAceptar conexiones entrantes\n" +
    "\tAdGuard\tAdGuard\n" +
    "\tAdd\tAñadir\n" +
    "\tAdd a link or share one to start downloading.\tAñade un enlace o comparte uno para empezar a descargar.\n" +
    "\tAdd a link to start another download.\tAñade un enlace para iniciar otra descarga.\n" +
    "\tAdd a rule\tAñadir una regla\n" +
    "\tAdd an account\tAñadir una cuenta\n" +
    "\tAdd an exception\tAñadir una excepción\n" +
    "\tAdd category\tAñadir categoría\n" +
    "\tAdd downloads with Download later, then in Queues open the queue and set its start time.\tAñade descargas con Descargar más tarde, luego en Colas abre la cola y establece su hora de inicio.\n" +
    "\tAdd files of a page\tAñadir archivos de una página\n" +
    "\tAdd login\tAñadir inicio de sesión\n" +
    "\tAdd public trackers\tAñadir rastreadores públicos\n" +
    "\tAdvanced integration\tIntegración avanzada\n" +
    "\tAllow\tPermitir\n" +
    "\tAllow more than 32 connections\tPermitir más de 32 conexiones\n" +
    "\tAndroid notification settings\tAjustes de notificaciones de Android\n" +
    "\tAnother DNS...\tOtro DNS...\n" +
    "\tApply\tAplicar\n" +
    "\tArchive passwords\tContraseñas de archivo\n" +
    "\tAsk before each download\tPreguntar antes de cada descarga\n" +
    "\tAsking the service...\tConectando con el servicio...\n" +
    "\tAudio language\tIdioma del audio\n" +
    "\tAutomatic script\tScript automático\n" +
    "\tBack\tAtrás\n" +
    "\tBatch download\tDescarga por lotes\n" +
    "\tBlock ads and trackers\tBloquear anuncios y rastreadores\n" +
    "\tBrowser settings\tConfiguración del navegador\n" +
    "\tBrowser-like\tComo navegador\n" +
    "\tCategory properties\tPropiedades de la categoría\n" +
    "\tChange folder\tCambiar carpeta\n" +
    "\tChange folder on the last download\tCambiar carpeta en la última descarga\n" +
    "\tCheck for updates\tBuscar actualizaciones\n" +
    "\tCheck for updates weekly\tBuscar actualizaciones semanalmente\n" +
    "\tCheck links when they arrive\tComprobar enlaces al llegar\n" +
    "\tChoose a folder\tElegir carpeta\n" +
    "\tClear search\tBorrar búsqueda\n" +
    "\tClose\tCerrar\n" +
    "\tClose menu\tCerrar menú\n" +
    "\tClose search\tCerrar búsqueda\n" +
    "\tClose the app\tCerrar la aplicación\n" +
    "\tClose to the notification area\tCerrar al área de notificación\n" +
    "\tCloudflare\tCloudflare\n" +
    "\tConnect as a browser does\tConectar como lo hace un navegador\n" +
    "\tConnections per download\tConexiones por descarga\n" +
    "\tConnections to a server\tConexiones a un servidor\n" +
    "\tCopy code\tCopiar código\n" +
    "\tCopy settings as text\tCopiar ajustes como texto\n" +
    "\tCreate\tCrear\n" +
    "\tCreate a folder per torrent\tCrear una carpeta por torrent\n" +
    "\tDNS fallback\tReserva de DNS\n" +
    "\tDNS over HTTPS\tDNS sobre HTTPS\n" +
    "\tDNS over HTTPS address\tDirección DNS sobre HTTPS\n" +
    "\tDNS over TLS\tDNS sobre TLS\n" +
    "\tDNS over TLS name\tNombre DNS sobre TLS\n" +
    "\tDNS servers\tServidores DNS\n" +
    "\tDark\tOscuro\n" +
    "\tDays\tDías\n" +
    "\tDebrid service accounts\tCuentas de servicios de descarga premium\n" +
    "\tDelete archive after extraction\tEliminar archivo tras extraer\n" +
    "\tDelete files on the phone too\tEliminar también los archivos del teléfono\n" +
    "\tDelete login\tEliminar inicio de sesión\n" +
    "\tDelete rule\tEliminar regla\n" +
    "\tDelete the file too\tEliminar el archivo también\n" +
    "\tDelete the queue \"{queue}\"? Its downloads stay in the list.\t¿Quieres eliminar la cola «{queue}»? Sus descargas permanecerán en la lista.\n" +
    "\tDelete this download?\t¿Quieres eliminar esta descarga?\n" +
    "\tDelete unfinished files with the download\tEliminar archivos sin terminar con la descarga\n" +
    "\tDelete {n} downloads?\t¿Eliminar {n} descargas?\n" +
    "\tDetailed progress\tProgreso detallado\n" +
    "\tDismiss\tDescartar\n" +
    "\tDouble-click opens the download\tDoble clic abre la descarga\n" +
    "\tDownload again\tDescargar de nuevo\n" +
    "\tDownload file-host links through these accounts\tDescargar enlaces de servidores de archivos con estas cuentas\n" +
    "\tDownload limit (MB)\tLímite de descarga (MB)\n" +
    "\tDownload limits\tLímites de descarga\n" +
    "\tDownloads at the same time\tDescargas simultáneas\n" +
    "\tEdit login\tEditar inicio de sesión\n" +
    "\tEmbed chapters\tInsertar capítulos\n" +
    "\tEvery (hours)\tCada (horas)\n" +
    "\tEverything is downloaded\tTodo descargado\n" +
    "\tExact alarms aren't allowed: the queue may start late.\tLas alarmas exactas no están permitidas: la cola puede iniciarse tarde.\n" +
    "\tExit when all downloads finish\tSalir cuando terminen todas las descargas\n" +
    "\tExport settings\tExportar configuración\n" +
    "\tExtract\tExtraer\n" +
    "\tExtract archives when downloads complete\tExtraer archivos al completar las descargas\n" +
    "\tExtract in place\tExtraer en el mismo lugar\n" +
    "\tFTP proxy\tProxy FTP\n" +
    "\tFile types (MP4 MKV ...)\tTipos de archivo (MP4 MKV ...)\n" +
    "\tFind\tBuscar\n" +
    "\tFind peers through the DHT\tBuscar pares a través de la DHT\n" +
    "\tFolder\tCarpeta\n" +
    "\tFree up space\tLiberar espacio\n" +
    "\tFrom clipboard\tDesde el portapapeles\n" +
    "\tGoogle\tGoogle\n" +
    "\tHH:MM or HH:MM:SS\tHH:MM o HH:MM:SS\n" +
    "\tHTTP\tHTTP\n" +
    "\tHTTP proxy\tProxy HTTP\n" +
    "\tHTTPS\tHTTPS\n" +
    "\tHTTPS proxy\tProxy HTTPS\n" +
    "\tHeaders (one Name: value a line)\tCabeceras (una línea Nombre: valor)\n" +
    "\tHelp\tAyuda\n" +
    "\tHide web pages\tOcultar páginas web\n" +
    "\tHold pop-ups while full-screen\tRetener ventanas emergentes en pantalla completa\n" +
    "\tHome page\tPágina de inicio\n" +
    "\tHost\tHost\n" +
    "\tHow do I download a video?\t¿Cómo descargo un vídeo?\n" +
    "\tHow do I download at night?\t¿Cómo descargo por la noche?\n" +
    "\tHow do I download from another app?\t¿Cómo descargo desde otra aplicación?\n" +
    "\tImport settings\tImportar configuración\n" +
    "\tImport text file\tImportar archivo de texto\n" +
    "\tIn this queue\tEn esta cola\n" +
    "\tInstall\tInstalar\n" +
    "\tInstalled\tInstalado\n" +
    "\tInstalling…\tInstalando…\n" +
    "\tIts row says why. Tap Resume to go on from where it stopped. Keep notifications on, so Android lets downloads run when you leave the app.\tLa fila indica el motivo. Toca Reanudar para continuar desde donde se detuvo. Mantén las notificaciones activadas para que Android permita que las descargas se ejecuten cuando salgas de la aplicación.\n" +
    "\tKeep sharing after downloads finish\tSeguir compartiendo al terminar las descargas\n" +
    "\tLicense\tLicencia\n" +
    "\tLicenses and credits\tLicencias y créditos\n" +
    "\tLight\tClaro\n" +
    "\tLimit all downloads together\tLimitar todas las descargas juntas\n" +
    "\tLimit only while active\tLimitar solo mientras está activo\n" +
    "\tLimit the download speed\tLimitar la velocidad de descarga\n" +
    "\tLimit upload speed\tLimitar velocidad de subida\n" +
    "\tLocal peer discovery\tDescubrimiento local de pares\n" +
    "\tManual\tManual\n" +
    "\tMap the port on the router (UPnP)\tAsignar el puerto en el router (UPnP)\n" +
    "\tMark downloaded files\tMarcar archivos descargados\n" +
    "\tMinimize to the notification area\tMinimizar en el área de notificación\n" +
    "\tMinimized progress window\tVentana de progreso minimizada\n" +
    "\tMore actions for {name}\tMás acciones para {name}\n" +
    "\tMore options\tMás opciones\n" +
    "\tMove or rename\tMover o cambiar nombre\n" +
    "\tMove to {queue}\tMover a {queue}\n" +
    "\tName\tNombre\n" +
    "\tNew login\tNuevo inicio de sesión\n" +
    "\tNextDNS\tNextDNS\n" +
    "\tNextDNS configuration ID\tID de configuración de NextDNS\n" +
    "\tNo certificates allowed\tNo hay certificados permitidos\n" +
    "\tNo downloads in this queue. In Add link, choose Download later and this queue.\tNo hay descargas en esta cola. En Añadir enlace, elige Descargar más tarde y esta cola.\n" +
    "\tNo downloads match\tNinguna descarga coincide\n" +
    "\tNo settings found\tNo se encontraron ajustes\n" +
    "\tNot installed\tNo instalado\n" +
    "\tNot running\tNo está en ejecución\n" +
    "\tNothing\tNada\n" +
    "\tNumber of connections\tNúmero de conexiones\n" +
    "\tOne folder for all downloads\tUna carpeta para todas las descargas\n" +
    "\tOnly add new downloads to a queue\tAñadir solo descargas nuevas a una cola\n" +
    "\tOnly these file types\tSolo estos tipos de archivo\n" +
    "\tOpen\tAbrir\n" +
    "\tOpen .torrent file\tAbrir archivo .torrent\n" +
    "\tOpen folder\tAbrir carpeta\n" +
    "\tOpen its page in the Browser tab. When a video is found, tap Video found and choose its quality.\tAbre su página en la pestaña Navegador. Cuando se encuentre un vídeo, toca Vídeo encontrado y elige su calidad.\n" +
    "\tPassive FTP\tFTP pasivo\n" +
    "\tPassword\tContraseña\n" +
    "\tPaste settings from text\tPegar ajustes desde texto\n" +
    "\tPause\tPausar\n" +
    "\tPause on metered networks\tPausar en redes de datos móviles\n" +
    "\tPause {name}\tPausar {name}\n" +
    "\tPlain DNS\tDNS estándar\n" +
    "\tPort\tPuerto\n" +
    "\tPrivacy policy\tPolítica de privacidad\n" +
    "\tProperties\tPropiedades\n" +
    "\tProxy password\tContraseña del proxy\n" +
    "\tPure black (AMOLED)\tNegro puro (AMOLED)\n" +
    "\tQuad9\tQuad9\n" +
    "\tQueue name\tNombre de la cola\n" +
    "\tQuiet torrent watch folder\tSilenciar carpeta de vigilancia de torrents\n" +
    "\tRemove\tQuitar\n" +
    "\tRemove account\tEliminar cuenta\n" +
    "\tRemove certificate\tEliminar certificado\n" +
    "\tRemove from its queue\tQuitar de su cola\n" +
    "\tRemove from queue\tQuitar de la cola\n" +
    "\tRemove from the list only\tEliminar solo de la lista\n" +
    "\tRemove this certificate?\t¿Eliminar este certificado?\n" +
    "\tRename\tCambiar nombre\n" +
    "\tReport a problem\tInformar de un problema\n" +
    "\tResolve DNS through the proxy\tResolver DNS a través del proxy\n" +
    "\tResume\tReanudar\n" +
    "\tResume all\tReanudar todas\n" +
    "\tResume even if the file changed on the server\tReanudar aunque el archivo haya cambiado en el servidor\n" +
    "\tRetries for failed downloads\tReintentos para descargas fallidas\n" +
    "\tRetry\tReintentar\n" +
    "\tRetry {name}\tReintentar {name}\n" +
    "\tRunning\tEn curso\n" +
    "\tSOCKS4\tSOCKS4\n" +
    "\tSOCKS5\tSOCKS5\n" +
    "\tSave\tGuardar\n" +
    "\tSave to\tGuardar en\n" +
    "\tSchedule\tProgramación\n" +
    "\tScript address\tDirección del script\n" +
    "\tSearch engine\tMotor de búsqueda\n" +
    "\tSelect all\tSeleccionar todo\n" +
    "\tServer (e.g. *.example.com)\tServidor (p. ej. *.example.com)\n" +
    "\tServer exceptions\tExcepciones de servidor\n" +
    "\tService\tServicio\n" +
    "\tSet creation date\tEstablecer fecha de creación\n" +
    "\tShare\tCompartir\n" +
    "\tShare ratio (%)\tProporción de compartición (%)\n" +
    "\tShare the link (or the page) and choose Mister Download Manager. Or copy it, open the app and tap Add link.\tComparte el enlace (o la página) y elige Mister Download Manager. O cópialo, abre la aplicación y pulsa Añadir enlace.\n" +
    "\tShow download progress window\tMostrar ventana de progreso de descargas\n" +
    "\tSign in\tIniciar sesión\n" +
    "\tSign in in the browser\tIniciar sesión en el navegador\n" +
    "\tSign in with token\tIniciar sesión con token\n" +
    "\tSigned in as {user} ({state})\tSesión iniciada como {user} ({state})\n" +
    "\tSite\tSitio\n" +
    "\tSite rule\tRegla del sitio\n" +
    "\tSites (a.com *.a.com)\tSitios (a.com *.a.com)\n" +
    "\tSource code\tCódigo fuente\n" +
    "\tSpeed limit (KB/s)\tLímite de velocidad (KB/s)\n" +
    "\tSplit into chapters\tDividir en capítulos\n" +
    "\tStack download windows\tApilar ventanas de descarga\n" +
    "\tStart at a set time\tIniciar a una hora establecida\n" +
    "\tStart now\tIniciar ahora\n" +
    "\tStart time\tHora de inicio\n" +
    "\tStart when the app starts\tIniciar al arrancar la aplicación\n" +
    "\tStart with the system\tIniciar con el sistema\n" +
    "\tStart {name}\tIniciar {name}\n" +
    "\tStop after (minutes)\tDetener después de (minutos)\n" +
    "\tStop after (seeds)\tDetener después de (semillas)\n" +
    "\tStop after a time\tDetener después de un tiempo\n" +
    "\tStop after seeds\tDetener después de semillas\n" +
    "\tStop at a set time\tDetener a una hora establecida\n" +
    "\tStop at share ratio\tDetener en proporción de compartición\n" +
    "\tStop idle torrents\tDetener torrents inactivos\n" +
    "\tStop time\tHora de detención\n" +
    "\tStop waiting in this queue?\t¿Dejar de esperar en esta cola?\n" +
    "\tSubfolder depth\tProfundidad de subcarpetas\n" +
    "\tSystem\tSistema\n" +
    "\tSystem default\tPredeterminado del sistema\n" +
    "\tTest archive\tProbar archivo\n" +
    "\tTest archives after download\tProbar archivos tras descargar\n" +
    "\tTest archives larger than (GB)\tProbar archivos mayores de (GB)\n" +
    "\tThe site will be asked about its certificate again.\tSe volverá a preguntar al sitio por su certificado.\n" +
    "\tTheme\tTema\n" +
    "\tThis isn't a settings file.\tEste no es un archivo de ajustes.\n" +
    "\tThis replaces the app's current settings with the imported ones.\tEsto reemplaza los ajustes actuales de la aplicación por los importados.\n" +
    "\tThumbnail as audio cover\tMiniatura como carátula de audio\n" +
    "\tTotal speed limit (KB/s)\tLímite de velocidad total (KB/s)\n" +
    "\tTray panel on click\tPanel de bandeja al hacer clic\n" +
    "\tTries for a failed download\tIntentos para una descarga fallida\n" +
    "\tTurn on limiter at startup\tActivar limitador al iniciar\n" +
    "\tType at least one server address.\tIntroduce al menos una dirección de servidor.\n" +
    "\tType the NextDNS configuration ID.\tEscribe el ID de configuración de NextDNS.\n" +
    "\tType the server's https:// address.\tEscribe la dirección https:// del servidor.\n" +
    "\tType this code at {page} and allow MDM; waiting for you (the code expires in {time}).\tEscribe este código en {page} y autoriza MDM; esperando a que lo hagas (el código caduca en {time}).\n" +
    "\tUntil it works\tHasta que funcione\n" +
    "\tUpdate\tActualizar\n" +
    "\tUpload limit (KB/s)\tLímite de subida (KB/s)\n" +
    "\tUse proxy for torrents\tUsar proxy para torrents\n" +
    "\tUse proxy from browser request\tUsar proxy de la petición del navegador\n" +
    "\tUse yt-dlp config\tUsar configuración de yt-dlp\n" +
    "\tUser\tUsuario\n" +
    "\tUser name\tNombre de usuario\n" +
    "\tUser-Agent\tUser-Agent\n" +
    "\tUsername\tNombre de usuario\n" +
    "\tVerify checksum\tVerificar suma de comprobación\n" +
    "\tVersion\tVersión\n" +
    "\tVideo download panel\tPanel de descarga de vídeo\n" +
    "\tWatched folder for .torrent files\tCarpeta supervisada para archivos .torrent\n" +
    "\tWhen the queue is done\tCuando la cola termine\n" +
    "\tWhy did a download stop?\t¿Por qué se detuvo una descarga?\n" +
    "\tWi-Fi\tWi-Fi\n" +
    "\theaders\tcabeceras\n" +
    "\tuTP connections\tConexiones uTP\n" +
    "\t{name} leaves this queue. It stays in Downloads, where you can start it yourself.\t{name} sale de esta cola. Se queda en Descargas, donde puedes iniciarla.\n" +
    "\t{n} selected\t{n} seleccionado\n" +
    "\tWhen adding\tAl añadir\n" +
    "\tWhen resuming\tAl reanudar\n" +
    "\tDeletion\tEliminación\n" +
    "\tFiles\tArchivos\n" +
    "\tApplication\tAplicación\n" +
    "\tAdd to the queue without starting\tAñadir a la cola sin iniciar\n" +
    "\tErrors and resuming\tErrores y reanudación\n" +
    "\tCouldn't find the server. Check the link or your connection.\tNo se encontró el servidor. Revisa el enlace o tu conexión\n" +
    "\tRemember the last folder per category\tRecordar la última carpeta por categoría\n" +
    "\t\"\$bad\" isn't an IP address.\t«\$bad» no es una dirección IP.\n" +
    "\tClock\tReloj\n" +
    "\tDate order\tOrden de la fecha\n" +
    "\tExample\tEjemplo\n" +
    "\tFirst day of the week\tPrimer día de la semana\n" +
    "\t{n} accounts\t{n} cuentas\n" +
    "\t{n} rules\t{n} reglas\n" +
    "\t{n} sites\t{n} sitios\n" +
    "\tDNS mode\tModo DNS\n" +
    "\tEncryption\tCifrado\n" +
    "\tWhere extracted files go\tDónde se guardan los archivos extraídos\n" +
    "\tExtract archives when their download completes\tExtraer archivos cuando finalice su descarga\n" +
    "\tTest archives when their download completes\tComprobar archivos al finalizar la descarga\n" +
    "\tTest archives up to\tComprobar archivos hasta\n" +
    "\tInto a folder named after it, when it holds several things\tEn una carpeta con su nombre, si contiene varias cosas\n" +
    "\tUser-Agent for manually added downloads\tUser-Agent para descargas añadidas manualmente\n" +
    "\tUse the proxy for\tUsar el proxy para\n" +
    "\tSections\tSecciones\n" +
    "\tOptions\tOpciones\n" +
    "\tOn\tActivado\n" +
    "\tOff\tDesactivado\n" +
    "\tValue\tValor\n" +
    "\tStartup, confirmation and regional formats\tInicio, confirmación y formatos regionales\n" +
    "\tFolders and categories\tCarpetas y categorías\n" +
    "\tSpeed, limits, DNS and network\tVelocidad, límites, DNS y red\n" +
    "\tSharing, peers and upload limits\tCompartición, pares y límites de subida\n" +
    "\tChapters and covers\tCapítulos y carátulas\n" +
    "\tExtract and test archives\tExtraer y probar comprimidos\n" +
    "\tHow links are checked\tCómo se comprueban los enlaces\n" +
    "\tAd blocking and search\tBloqueo de anuncios y búsqueda\n" +
    "\tHow MDM tells you about downloads\tCómo te avisa MDM de las descargas\n" +
    "\tTheme and colours\tTema y colores\n" +
    "\tApp language\tIdioma de la aplicación\n" +
    "\tBackup and move your settings\tCopia y traslada tus ajustes\n" +
    "\tVersion, help and links\tVersión, ayuda y enlaces\n" +
    "\tProxy and Socks configuration\tConfiguración de proxy y Socks\n" +
    "\tDebrid services for file-host links\tServicios premium para enlaces de archivos\n" +
    "\tUser-Agent and headers per site\tUser-Agent y cabeceras por sitio\n" +
    "\tCertificates you allowed\tCertificados que has permitido\n" +
    "\tUser names and passwords for servers/sites\tNombres de usuario y contraseñas para servidores/sitios\n" +
    "\tNot signed in\tSin iniciar sesión\n" +
    "\tSelf-signed certificate\tCertificado autofirmado\n" +
    "\t\"{what}\" isn't an IP address.\t\"{what}\" no es una dirección IP.\n" +
    "\t12-hour (9:41 PM)\t12 horas (9:41 PM)\n" +
    "\t24-hour (21:41)\t24 horas (21:41)\n" +
    "\tAM\ta. m.\n" +
    "\tAccount\tCuenta\n" +
    "\tActions\tAcciones\n" +
    "\tAd blocking is off in Settings.\tEl bloqueo de anuncios está desactivado en la configuración.\n" +
    "\tAd blocking starts once its lists have downloaded.\tEl bloqueo de anuncios se activa cuando se descargan las listas.\n" +
    "\tAd blocking starts soon\tEl bloqueo de anuncios estará disponible pronto\n" +
    "\tAdd .torrent\tAñadir .torrent\n" +
    "\tAdd a password\tAñadir una contraseña\n" +
    "\tAdd it and replace the file\tAñadir y reemplazar el archivo\n" +
    "\tAdd it with a numbered name\tAñadir con un nombre numerado\n" +
    "\tAdd new downloads without starting them\tAñadir descargas nuevas sin iniciarlas\n" +
    "\tAdd peers\tAñadir pares\n" +
    "\tAdd the page's files instead of the page\tAñadir los archivos de la página en lugar de la página\n" +
    "\tAdd to MDM\tAñadir a MDM\n" +
    "\tAdd trackers\tAñadir rastreadores\n" +
    "\tAdded\tAñadido\n" +
    "\tAdded {n} link(s)\tAñadidos {n} enlace(s)\n" +
    "\tAddress\tDirección\n" +
    "\tAddress pattern\tPatrón de dirección\n" +
    "\tAddress with * (e.g. https://site/file*.zip)\tDirección con * (p. ej. https://site/file*.zip)\n" +
    "\tAds and trackers blocked: {ads}\tAnuncios y rastreadores bloqueados: {ads}\n" +
    "\tAllow more than {n} connections\tPermitir más de {n} conexiones\n" +
    "\tAlready in your list\tYa está en tu lista\n" +
    "\tAlways into a folder named after it\tSiempre en una carpeta con su nombre\n" +
    "\tAn address\tUna dirección\n" +
    "\tAndroid's notification settings\tConfiguración de notificaciones de Android\n" +
    "\tApply chosen files\tAplicar archivos elegidos\n" +
    "\tArchive password\tContraseña del archivo\n" +
    "\tAs the system's region writes them\tComo los escribe la región del sistema\n" +
    "\tAs {host} sent it just now, the site's own certificate first.\tTal como lo envió {host} hace un momento, primero el certificado del propio sitio.\n" +
    "\tAsk each time\tPreguntar cada vez\n" +
    "\tAverage speed\tVelocidad media\n" +
    "\tBack to MDM\tVolver a MDM\n" +
    "\tBad header: {line} (Name: value)\tCabecera incorrecta: {line} (Nombre: valor)\n" +
    "\tBan\tBloquear\n" +
    "\tBlock ads and trackers on this site\tBloquear anuncios y rastreadores en este sitio\n" +
    "\tBrowse with the built-in browser\tNavegar con el navegador integrado\n" +
    "\tBy kind\tPor tipo\n" +
    "\tCan't open\tNo se puede abrir\n" +
    "\tCategories\tCategorías\n" +
    "\tCategory\tCategoría\n" +
    "\tCertificate\tCertificado\n" +
    "\tCertificate chain\tCadena de certificados\n" +
    "\tCertificates: {n}\tCertificados: {n}\n" +
    "\tChecking…\tComprobando…\n" +
    "\tChecksum\tSuma de comprobación\n" +
    "\tClear\tBorrar\n" +
    "\tClear cookies and site data\tBorrar cookies y datos del sitio\n" +
    "\tClear history\tBorrar historial\n" +
    "\tCleared\tBorrado\n" +
    "\tClose all\tCerrar todo\n" +
    "\tClose private tabs\tCerrar pestañas privadas\n" +
    "\tClose tab\tCerrar pestaña\n" +
    "\tComplete\tCompletada\n" +
    "\tConnect over uTP too\tConectar también por uTP\n" +
    "\tConnected\tConectado\n" +
    "\tConnection is not secure\tLa conexión no es segura\n" +
    "\tConnection is secure\tLa conexión es segura\n" +
    "\tConnections\tConexiones\n" +
    "\tConnections: 1 to 64\tConexiones: de 1 a 64\n" +
    "\tCopied\tCopiado\n" +
    "\tCopy a link, tap Add link\tCopia un enlace, pulsa Añadir enlace\n" +
    "\tCopy address\tCopiar dirección\n" +
    "\tCopy link\tCopiar enlace\n" +
    "\tCopy magnet\tCopiar enlace magnet\n" +
    "\tCrash report\tInforme de errores\n" +
    "\tDNS service\tServicio DNS\n" +
    "\tDay, month, year\tDía, mes, año\n" +
    "\tDefault folder\tCarpeta predeterminada\n" +
    "\tDeleted \"{name}\" and its file\tSe eliminó «{name}» y su archivo\n" +
    "\tDescription\tDescripción\n" +
    "\tDesktop site\tSitio de escritorio\n" +
    "\tDigits\tDígitos\n" +
    "\tDirect\tDirecta\n" +
    "\tDoes NOT match. The file's {algo} is {got}\tNo coincide. El {algo} del archivo es {got}\n" +
    "\tDon't send\tNo enviar\n" +
    "\tDownload\tDescargar\n" +
    "\tDownload at most\tDescargar como máximo\n" +
    "\tDownload complete\tDescarga completa\n" +
    "\tDownload image\tDescargar imagen\n" +
    "\tDownload it again over the file\tDescargar de nuevo sobre el archivo\n" +
    "\tDownload it again with a new name\tDescargar de nuevo con un nombre nuevo\n" +
    "\tDownload later\tDescargar más tarde\n" +
    "\tDownload later, a few at a time, on a schedule.\tDescargar más tarde, de a pocos, en un horario.\n" +
    "\tDownload link\tDescargar enlace\n" +
    "\tDownload progress\tProgreso de descarga\n" +
    "\tDownload this file\tDescargar este archivo\n" +
    "\tDownload video\tDescargar vídeo\n" +
    "\tDownloaded\tDescargado\n" +
    "\tDownloading {name}\tDescargando {name}\n" +
    "\tDownloading {percent}%\tDescargando {percent}%\n" +
    "\tEdit\tEditar\n" +
    "\tEdit tracker\tEditar tracker\n" +
    "\tEmpty removes the tracker\tVacío quita el rastreador\n" +
    "\tEnter a link\tEscribe un enlace\n" +
    "\tError\tError\n" +
    "\tEvent log\tRegistro de eventos\n" +
    "\tExit\tSalir\n" +
    "\tFast downloads that keep going, from any app or the web.\tDescargas rápidas y continuas, desde cualquier aplicación o la web.\n" +
    "\tFastest first\tMás rápidas primero\n" +
    "\tFile\tArchivo\n" +
    "\tFile exists\tEl archivo existe\n" +
    "\tFile name\tNombre de archivo\n" +
    "\tFile priority\tPrioridad del archivo\n" +
    "\tFile: {path}\tArchivo: {path}\n" +
    "\tFind in page\tBuscar en la página\n" +
    "\tFind peers on the local network\tBuscar pares en la red local\n" +
    "\tFolder levels read\tNiveles de carpetas leídos\n" +
    "\tFollow the phone\tSeguir la configuración del teléfono\n" +
    "\tForward\tAvanzar\n" +
    "\tFr\tVi\n" +
    "\tFrom\tDesde\n" +
    "\tFrom any app, Share a link and choose Mister Download Manager.\tDesde cualquier aplicación, comparte un enlace y elige Mister Download Manager.\n" +
    "\tGet started\tEmpezar\n" +
    "\tGrid\tCuadrícula\n" +
    "\tHeaders\tEncabezados\n" +
    "\tHeaders (Name: value, one per line)\tCabeceras (Nombre: valor, una por línea)\n" +
    "\tHigh\tAlta\n" +
    "\tHistory\tHistorial\n" +
    "\tImport from a text file\tImportar desde un archivo de texto\n" +
    "\tIn every\tEn cada\n" +
    "\tInactive\tInactivo\n" +
    "\tInfo hash\tHash de información\n" +
    "\tIssued by\tEmitido por\n" +
    "\tIssued to\tEmitido para\n" +
    "\tIts downloads and videos come straight here, with ads blocked.\tSus descargas y vídeos llegan directamente aquí, con los anuncios bloqueados.\n" +
    "\tKB/s\tKB/s\n" +
    "\tKB/s (empty: none)\tKB/s (vacío: sin límite)\n" +
    "\tKeep sharing torrents after they finish\tSeguir compartiendo torrents después de que terminen\n" +
    "\tKeep the one in the list, resumed if unfinished\tMantener el de la lista, reanudado si no está terminado\n" +
    "\tLargest first\tArchivos más grandes primero\n" +
    "\tLetters A–Z instead of numbers\tLetras A–Z en lugar de números\n" +
    "\tLimit\tLímite\n" +
    "\tLimit how much is downloaded\tLimitar la cantidad descargada\n" +
    "\tLimit uploading\tLimitar subida\n" +
    "\tLink\tEnlace\n" +
    "\tList\tLista\n" +
    "\tLists not downloaded yet\tListas aún no descargadas\n" +
    "\tLoading…\tCargando…\n" +
    "\tLogin\tNombre de usuario\n" +
    "\tLook\tAspecto\n" +
    "\tLook links up when they arrive (name, size, online)\tBuscar enlaces cuando lleguen (nombre, tamaño, en línea)\n" +
    "\tLooking up the video…\tBuscando el vídeo…\n" +
    "\tManual proxy/socks configuration\tConfiguración manual de proxy/socks\n" +
    "\tMatches ({algo})\tCoincide ({algo})\n" +
    "\tMax\tMáx.\n" +
    "\tMaximum\tMáxima\n" +
    "\tMenu\tMenú\n" +
    "\tMinutes idle\tMinutos inactivo\n" +
    "\tMinutes sharing\tMinutos compartiendo\n" +
    "\tMister Download Manager\tMister Download Manager\n" +
    "\tMister Download Manager closed unexpectedly last time. Sending the report helps fix it: it opens GitHub's form, filled in, and you send it there.\tMister Download Manager se cerró inesperadamente la última vez. Enviar el informe ayuda a solucionarlo: abre el formulario de GitHub, ya rellenado, para que lo envíes allí.\n" +
    "\tMo\tLu\n" +
    "\tMobile data\tDatos móviles\n" +
    "\tMonday\tLunes\n" +
    "\tMonth, day, year\tMes, día, año\n" +
    "\tMore\tMás\n" +
    "\tMore qualities and formats\tMás calidades y formatos\n" +
    "\tMove\tMover\n" +
    "\tMove refused\tMovimiento rechazado\n" +
    "\tMove to folder (optional)\tMover a carpeta (opcional)\n" +
    "\tMove {n} downloads\tMover {n} descargas\n" +
    "\tMove/Rename\tMover/Cambiar nombre\n" +
    "\tName (A to Z)\tNombre (A a Z)\n" +
    "\tName (Z to A)\tNombre (Z a A)\n" +
    "\tNetwork\tRed\n" +
    "\tNew address\tNueva dirección\n" +
    "\tNew private tab\tNueva pestaña privada\n" +
    "\tNew tab\tNueva pestaña\n" +
    "\tNext\tSiguiente\n" +
    "\tNo\tNo\n" +
    "\tNo addresses match\tNinguna dirección coincide\n" +
    "\tNo files found on the page(s)\tNo se encontraron archivos en la(s) página(s)\n" +
    "\tNo language matches the search\tNingún idioma coincide con la búsqueda\n" +
    "\tNo links found in the file\tNo se encontraron enlaces en el archivo\n" +
    "\tNo matches\tSin coincidencias\n" +
    "\tNo pages yet\tAún no hay páginas\n" +
    "\tNo peers yet\tAún no hay pares\n" +
    "\tNo proxy\tSin proxy\n" +
    "\tNo proxy/socks\tSin proxy/socks\n" +
    "\tNo storage app found\tNo se encontró ninguna aplicación de almacenamiento\n" +
    "\tNo tabs\tSin pestañas\n" +
    "\tNone: peers come from the DHT and other peers\tNinguno: los pares provienen de la DHT y de otros pares\n" +
    "\tNormal\tNormal\n" +
    "\tNot a checksum this can read\tNo es una suma de comprobación que se pueda leer\n" +
    "\tNot downloaded yet\tAún no descargado\n" +
    "\tNothing added\tNo se añadió nada\n" +
    "\tNothing to open\tNo hay nada que abrir\n" +
    "\tNotifications are off. You won't see how downloads go, and Android may stop them when you leave the app.\tLas notificaciones están desactivadas. No verás cómo van las descargas y Android puede detenerlas cuando salgas de la aplicación.\n" +
    "\tOK\tAceptar\n" +
    "\tOff (plain connections only)\tDesactivado (solo conexiones sin cifrar)\n" +
    "\tOff: a changed file downloads again from the start\tDesactivado: un archivo modificado se descarga de nuevo desde el principio\n" +
    "\tOff: you won't see how downloads go, and Android may stop them when you leave the app\tDesactivadas: no verás cómo van las descargas y Android puede detenerlas cuando salgas de la aplicación\n" +
    "\tOffline\tSin conexión\n" +
    "\tOn: how downloads go, and when they finish or fail\tActivadas: cómo van las descargas y cuándo finalizan o fallan\n" +
    "\tOne per line, as Name: value\tUna por línea, como Nombre: valor\n" +
    "\tOpen in another app\tAbrir en otra aplicación\n" +
    "\tOpen in new tab\tAbrir en una pestaña nueva\n" +
    "\tOpen in private tab\tAbrir en pestaña privada\n" +
    "\tOpens it if it's finished, resumes it if not\tLo abre si está terminado, lo reanuda si no\n" +
    "\tOrder added\tOrden de adición\n" +
    "\tOther seeds\tOtras semillas\n" +
    "\tPM\tp. m.\n" +
    "\tPaste\tPegar\n" +
    "\tPaste text or a link here\tPega texto o un enlace aquí\n" +
    "\tPaste the checksum the site publishes (MD5, SHA-1, SHA-256, SHA-512 or CRC32). If it doesn't name the algorithm, its length tells it.\tPega la suma de comprobación que publica el sitio (MD5, SHA-1, SHA-256, SHA-512 o CRC32). Si no indica el algoritmo, se deduce por su longitud.\n" +
    "\tPath\tRuta\n" +
    "\tPaused\tPausada\n" +
    "\tPeers\tPares\n" +
    "\tPieces\tPiezas\n" +
    "\tPlan with queues\tPlanificar con colas\n" +
    "\tPrefer encrypted connections\tPreferir conexiones cifradas\n" +
    "\tPrevious\tAnterior\n" +
    "\tPrivate\tPrivado\n" +
    "\tPrivate tab: what you see here isn't kept in the history, and its cookies are forgotten when the last private tab closes.\tPestaña privada: lo que ves aquí no se guarda en el historial y las cookies se olvidan cuando se cierra la última pestaña privada.\n" +
    "\tPrivate tabs closed\tPestañas privadas cerradas\n" +
    "\tProxy\tProxy\n" +
    "\tProxy (empty: global)\tProxy (vacío: el global)\n" +
    "\tProxy mode\tModo de proxy\n" +
    "\tProxy type\tTipo de proxy\n" +
    "\tPut a * in the address where the numbers go\tPon un * en la dirección donde van los números\n" +
    "\tPut the video's thumbnail in the audio file as its cover\tPoner la miniatura del vídeo en el archivo de audio como portada\n" +
    "\tQueue\tCola\n" +
    "\tQueue schedule\tProgramación\n" +
    "\tQueued\tEn cola\n" +
    "\tRatio\tRelación\n" +
    "\tRead page's files\tLeer los archivos de la página\n" +
    "\tReading {n} page(s)…\tLeyendo {n} página(s)…\n" +
    "\tReannounce\tVolver a anunciar\n" +
    "\tRecheck\tComprobar de nuevo\n" +
    "\tReferer\tReferente\n" +
    "\tRefresh the address\tActualizar la dirección\n" +
    "\tReload\tVolver a cargar\n" +
    "\tRemove from list\tQuitar de la lista\n" +
    "\tRemove with files\tQuitar con archivos\n" +
    "\tRemoved \"{name}\"\tSe eliminó «{name}»\n" +
    "\tRename file\tCambiar nombre del archivo\n" +
    "\tRequest\tSolicitud\n" +
    "\tRequests on this page: {n}\tSolicitudes en esta página: {n}\n" +
    "\tRequire encrypted connections\tRequerir conexiones cifradas\n" +
    "\tResumable\tReanudable\n" +
    "\tRoute\tRuta\n" +
    "\tSHA-256 fingerprint\tHuella digital SHA-256\n" +
    "\tSa\tSá\n" +
    "\tSaturday\tSábado\n" +
    "\tSave every download in \"{category}\" category's folder\tGuardar todas las descargas en la carpeta de la categoría «{category}»\n" +
    "\tSaved: checked when the download ends\tGuardada: se comprobará al terminar la descarga\n" +
    "\tScheduler\tProgramador\n" +
    "\tSearch or type an address\tBuscar o escribir una dirección\n" +
    "\tSearch:\tBuscar:\n" +
    "\tSegments\tSegmentos\n" +
    "\tSend on GitHub\tEnviar a GitHub\n" +
    "\tServer\tServidor\n" +
    "\tShare a link to it\tCompartir un enlace\n" +
    "\tShare limits\tLímites de compartición\n" +
    "\tShare link\tCompartir enlace\n" +
    "\tShare over Wi-Fi only\tCompartir solo por Wi-Fi\n" +
    "\tShare ratio\tRelación de compartición\n" +
    "\tShare ratio (e.g. 1.50)\tRelación de compartición (p. ej. 1,50)\n" +
    "\tSharing time\tTiempo de compartición\n" +
    "\tShield down for this site\tEscudo desactivado para este sitio\n" +
    "\tShield up: {n} blocked on this page\tEscudo activado: {n} bloqueados en esta página\n" +
    "\tShow download speeds in bits per second (Mbit/s)\tMostrar velocidades de descarga en bits por segundo (Mbit/s)\n" +
    "\tShow its name, size and folder first\tMostrar primero su nombre, tamaño y carpeta\n" +
    "\tShow warning before stopping downloads\tMostrar advertencia antes de detener las descargas\n" +
    "\tShown while the torrent is downloading.\tSe muestra mientras se descarga el torrent.\n" +
    "\tSigned in, try again\tSesión iniciada, reintentar\n" +
    "\tSigns you out of sites, and forgets the history and the open tabs' pages.\tCierra tu sesión en los sitios y olvida el historial y las páginas de las pestañas abiertas.\n" +
    "\tSize\tTamaño\n" +
    "\tSmallest first\tArchivos más pequeños primero\n" +
    "\tSource page\tPágina de origen\n" +
    "\tSpeed limiter\tLimitador de velocidad\n" +
    "\tStart all\tIniciar todo\n" +
    "\tStart sharing\tIniciar compartición\n" +
    "\tStart them from the list when you want\tIniciarlas desde la lista cuando quieras\n" +
    "\tStatus\tEstado\n" +
    "\tStop All\tDetener todo\n" +
    "\tStop after a sharing time\tDetener después de un tiempo de compartición\n" +
    "\tStop all\tDetener todo\n" +
    "\tStop at a share ratio\tDetener al alcanzar una proporción de intercambio\n" +
    "\tStop download\tParar\n" +
    "\tStop once enough other seeds share it\tDetener cuando haya suficientes semillas compartiéndolo\n" +
    "\tStop sharing\tDetener compartición\n" +
    "\tStop the torrent engine when no torrent is running\tDetener el motor de torrents cuando no haya ningún torrent en ejecución\n" +
    "\tStopped\tDetenido\n" +
    "\tStraight into the archive's folder\tDirectamente en la carpeta del archivo\n" +
    "\tSu\tDo\n" +
    "\tSubtitles\tSubtítulos\n" +
    "\tSummary\tResumen\n" +
    "\tSunday\tDomingo\n" +
    "\tTabs\tPestañas\n" +
    "\tTap to start it now\tToca para iniciarla ahora\n" +
    "\tTell a friend\tRecomendar a un amigo\n" +
    "\tTh\tJu\n" +
    "\tThe address you copied is filled in for you.\tLa dirección que has copiado se rellena automáticamente.\n" +
    "\tThe block lists are EasyList and EasyPrivacy (easylist.to), downloaded by the app; the blocker is Brave's adblock-rust (MPL-2.0).\tLas listas de bloqueo son EasyList y EasyPrivacy (easylist.to), descargadas por la aplicación; el bloqueador es adblock-rust de Brave (MPL-2.0).\n" +
    "\tThe block lists couldn't be downloaded. They are tried again later.\tNo se pudieron descargar las listas de bloqueo. Se intentará de nuevo más tarde.\n" +
    "\tThe certificate has expired.\tEl certificado ha caducado.\n" +
    "\tThe certificate is for another site.\tEl certificado es para otro sitio.\n" +
    "\tThe certificate isn't from an authority this phone trusts.\tEl certificado no proviene de una entidad emisora en la que este teléfono confíe.\n" +
    "\tThe certificate isn't valid yet.\tEl certificado aún no es válido.\n" +
    "\tThe certificate isn't valid.\tEl certificado no es válido.\n" +
    "\tThe certificate's dates aren't valid.\tLas fechas del certificado no son válidas.\n" +
    "\tThe chain couldn't be read.\tNo se pudo leer la cadena.\n" +
    "\tThe clipboard does not hold a valid download link.\tEl portapapeles no contiene un enlace de descarga válido.\n" +
    "\tThe download continues from the new address; its size and checks must match.\tLa descarga continúa desde la nueva dirección; su tamaño y su suma de comprobación deben coincidir.\n" +
    "\tThe download manager you already know, rebuilt to be faster. Free and open source under the GNU GPL, version 3 or later. Videos are found by yt-dlp; torrents run on librqbit.\tEl gestor de descargas que ya conoces, reconstruido para ser más rápido. Gratuito y de código abierto bajo la GNU GPL, versión 3 o posterior. yt-dlp encuentra los vídeos; librqbit gestiona los torrents.\n" +
    "\tThe file couldn't be read\tNo se pudo leer el archivo\n" +
    "\tThe file isn't finished; the checksum is kept for when it ends.\tEl archivo aún no está terminado; la suma de comprobación se guarda para cuando termine.\n" +
    "\tThe file that's there is replaced\tEl archivo que está ahí se reemplaza\n" +
    "\tThe file's own checksum\tSuma de comprobación del propio archivo\n" +
    "\tThe new file gets a number: name (1)\tEl archivo nuevo obtiene un número: nombre (1)\n" +
    "\tThe search engine's page\tPágina del motor de búsqueda\n" +
    "\tThe server asks for a user name and password.\tEl servidor pide un nombre de usuario y una contraseña.\n" +
    "\tThe site answered this check with another certificate than the page's: sites with several certificates do.\tEl sitio respondió a esta comprobación con un certificado distinto al de la página; suele ocurrir en sitios con varios certificados.\n" +
    "\tThe torrent couldn't be read\tNo se pudo leer el torrent\n" +
    "\tThe video couldn't be looked up.\tNo se pudo buscar el vídeo.\n" +
    "\tThe video couldn't be started\tNo se pudo iniciar el vídeo\n" +
    "\tThe video wasn't found\tNo se encontró el vídeo\n" +
    "\tThis address is already in the list of downloads:\tEsta dirección ya está en la lista de descargas:\n" +
    "\tThis page couldn't be loaded: {error}\tNo se pudo cargar esta página: {error}\n" +
    "\tThis site's certificate isn't valid. The page wasn't loaded.\tEl certificado de este sitio no es válido. La página no se cargó.\n" +
    "\tThrough account\tA través de la cuenta\n" +
    "\tTime taken\tTiempo de descarga\n" +
    "\tTo\tA\n" +
    "\tTop speed for each download\tVelocidad máxima para cada descarga\n" +
    "\tTorrent\tTorrent\n" +
    "\tTracker address\tDirección del rastreador\n" +
    "\tTrackers\tRastreadores\n" +
    "\tTry again\tVolver a intentar\n" +
    "\tTu\tMa\n" +
    "\tType\tTipo\n" +
    "\tUndo\tDeshacer\n" +
    "\tUnknown\tDesconocido\n" +
    "\tUpdate block lists\tActualizar listas de bloqueo\n" +
    "\tUpdate now\tActualizar ahora\n" +
    "\tUpdated {when}, {n} rules\tActualizado: {when}, {n} reglas\n" +
    "\tUpdating…\tActualizando…\n" +
    "\tUpload limit\tLímite de subida\n" +
    "\tUploaded\tSubido\n" +
    "\tUse Torrent settings\tUsar ajustes de torrents\n" +
    "\tUse at most half of my upload speed\tUsar como máximo la mitad de mi velocidad de subida\n" +
    "\tUse automatic configuration script\tUsar script de configuración automática\n" +
    "\tUse system settings\tUsar configuración del sistema\n" +
    "\tUse the one in the list\tUsar el de la lista\n" +
    "\tUse the proxy\tUsar el proxy\n" +
    "\tValid from\tVálido desde\n" +
    "\tValid until\tVálido hasta\n" +
    "\tVerify\tVerificar\n" +
    "\tVersion {version}\tVersión {version}\n" +
    "\tVideo\tVídeo\n" +
    "\tVideo found\tVídeo encontrado\n" +
    "\tView\tVer\n" +
    "\tWe\tMi\n" +
    "\tWelcome to Mister Download Manager\tTe damos la bienvenida a Mister Download Manager\n" +
    "\tWhat were you doing? (optional)\t¿Qué estabas haciendo? (opcional)\n" +
    "\tWhat you send and see here can be read or changed on its way: don't type a password or a card number on this site.\tLo que envías y ves aquí puede leerse o modificarse durante la transferencia: no introduzcas contraseñas ni números de tarjeta en este sitio.\n" +
    "\tWhat you send and see here is encrypted on its way to and from this site.\tLo que envías y ves aquí se cifra durante la transferencia hacia y desde este sitio.\n" +
    "\tWhen \"Ask before each download\" is off\tCuando «Preguntar antes de cada descarga» está desactivado\n" +
    "\tWhen a limit is reached\tCuando se alcance un límite\n" +
    "\tWhen a link is already in the list\tCuando un enlace ya está en la lista\n" +
    "\tWith the EasyList and EasyPrivacy lists. Each site's shield turns it off for that site.\tCon las listas EasyList y EasyPrivacy. El escudo de cada sitio lo desactiva para ese sitio.\n" +
    "\tWrite dates and times\tEscribir fechas y horas\n" +
    "\tYear, month, day\tAño, mes, día\n" +
    "\tYes\tSí\n" +
    "\tYou're offline. Downloads wait, and go on by themselves when you're connected again.\tNo tienes conexión. Las descargas esperan y se reanudan solas cuando vuelvas a conectarte.\n" +
    "\taddress:port, one per line\tdirección:puerto, uno por línea\n" +
    "\thttp\thttp\n" +
    "\thttps\thttps\n" +
    "\tminutes\tminutos\n" +
    "\tno app on this phone opens it\tninguna aplicación de este teléfono lo abre\n" +
    "\tnone\tninguno\n" +
    "\tnot a web page\tno es una página web\n" +
    "\tpremium\tpremium\n" +
    "\ttracker address, one per line\tdirección del rastreador, una por línea\n" +
    "\t{ext} File\tArchivo {ext}\n" +
    "\t{host} could not be found\tNo se pudo encontrar {host}\n" +
    "\t{i} of {n}\t{i} de {n}\n" +
    "\t{n} address(es)\t{n} dirección(es)\n" +
    "\t{n} certificate\t{n} certificado\n" +
    "\t{n} certificates\t{n} certificados\n" +
    "\t{n} connected, {m} known\t{n} conectados, {m} conocidos\n" +
    "\t{n} connections per download\t{n} conexiones por descarga\n" +
    "\t{n} download and its file deleted\t{n} descargas y sus archivos eliminados\n" +
    "\t{n} download removed\t{n} descargas eliminadas\n" +
    "\t{n} downloading\t{n} descargando\n" +
    "\t{n} h left\t{n} h restantes\n" +
    "\t{n} link(s) found\t{n} enlace(s) encontrado(s)\n" +
    "\t{n} min left\t{n} min restantes\n" +
    "\t{n} of {m} picked\t{n} de {m} seleccionados\n" +
    "\t{n} s left\t{n} s restantes\n" +
    "\t{n} waiting\t{n} en espera\n" +
    "\t{size} each\t{size} cada una\n"

@Composable
private fun SpanishStrings(content: @Composable () -> Unit) {
    val state = remember { MdmStrings.parse(SPANISH_PREVIEW_TSV, false, "es") }
    CompositionLocalProvider(LocalMdmStrings provides state) { content() }
}

private const val ARABIC_PREVIEW_TSV =
    "\tEverything is downloaded\tتم تنزيل كل شيء\n" +
    "\tAdd a link to start another download.\tأضف رابطا لبدء تنزيل آخر.\n" +
    "\tAdd link\tإضافة رابط\n" +
    "\tUnfinished\tغير مكتمل\n" +
    "\tFinished\tمكتمل\n" +
    "\tFailed\tفشل\n" +
    "\tDownloads\tالتنزيلات\n" +
    "\tNone\tلا شيء\n" +
    "\tFree space\tالمساحة الخالية\n" +
    "\tConnection\tالاتصال\n" +
    "\tNext run\tالتشغيل التالي\n" +
    "\tUpload\tالرفع\n" +
    "\tSearch downloads\tالبحث في التنزيلات\n" +
    "\tMore options\tالمزيد من الخيارات\n" +
    "\tBatch download\tتنزيل جماعي\n" +
    "\tLink grabber\tملتقط الروابط\n" +
    "\tNo downloads yet\tلا توجد تنزيلات بعد\n" +
    "\tClear search\tمسح البحث\n" +
    "\tSelect all\tتحديد الكل\n" +
    "\tPause\tإيقاف مؤقت\n" +
    "\tResume\tمتابعة\n" +
    "\tDelete\tحذف\n" +
    "\tMove or rename\tنقل أو إعادة تسمية\n" +
    "\tDownload again\tإعادة التنزيل\n" +
    "\tVerify checksum\tالتحقق من بصمة الملف\n" +
    "\tExtract\tاستخراج\n" +
    "\tTest archive\tاختبار الأرشيف\n" +
    "\tRemove from its queue\tإزالة من قائمة الانتظار\n" +
    "\tDelete this download?\tحذف هذا التنزيل؟\n" +
    "\tRemove from the list only\tإزالة من القائمة فقط\n" +
    "\tDelete the file too\tحذف الملف أيضا\n" +
    "\tCancel\tإلغاء\n" +
    "\tPaused\tمتوقف مؤقتا\n" +
    "\tPause {name}\tإيقاف {name} مؤقتا\n" +
    "\tRetry {name}\tإعادة محاولة {name}\n" +
    "\tOpen\tفتح\n" +
    "\tShare\tمشاركة\n" +
    "\tOpen folder\tفتح المجلد\n" +
    "\tRetry\tأعد المحاولة\n" +
    "\tProperties\tخصائص\n" +
    "\tBack\tالسابق\n" +
    "\tDismiss\tتجاهل\n"


@Composable
private fun ArabicStrings(content: @Composable () -> Unit) {
    val state = remember { MdmStrings.parse(ARABIC_PREVIEW_TSV, true, "ar") }
    CompositionLocalProvider(
        LocalMdmStrings provides state,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) { content() }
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
@Preview(name = "Home AMOLED", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeAmoledPreview() {
    MdmTheme(dark = true, amoled = true) { MdmHomeScreen(state = sampleHome()) }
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
    ArabicStrings { MdmTheme(dark = false) { MdmHomeScreen(state = sampleHome()) } }
}

@PreviewTest
@Preview(name = "Downloads light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsLightPreview() {
    MdmTheme(dark = false) {
        MdmDownloadsScreen(
            items = sampleDownloads(),
            onChangeFolder = {},
            onFreeUpSpace = {},
        )
    }
}

@PreviewTest
@Preview(name = "Downloads dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsDarkPreview() {
    MdmTheme(dark = true) {
        MdmDownloadsScreen(
            items = sampleDownloads(),
            onChangeFolder = {},
            onFreeUpSpace = {},
        )
    }
}

@PreviewTest
@Preview(name = "Downloads AMOLED", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsAmoledPreview() {
    MdmTheme(dark = true, amoled = true) {
        MdmDownloadsScreen(
            items = sampleDownloads(),
            onChangeFolder = {},
            onFreeUpSpace = {},
        )
    }
}

@PreviewTest
@Preview(name = "Downloads Arabic", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, locale = "ar", showBackground = true)
@Composable
fun DownloadsArabicPreview() {
    ArabicStrings {
        MdmTheme(dark = false) {
            MdmDownloadsScreen(
                items = sampleDownloads(),
                onChangeFolder = {},
                onFreeUpSpace = {},
            )
        }
    }
}

@PreviewTest
@Preview(name = "Queues light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuesLightPreview() {
    MdmTheme(dark = false) {
        MdmQueuesScreen(
            queues =
                listOf(
                    MdmQueue(
                        "Main download queue",
                        running = true,
                        count = 3,
                        progress = 0.62f,
                        speed = 4_400_000L,
                        builtin = true,
                    ),
                    MdmQueue("Synchronization queue", running = false, count = 2, builtin = true),
                )
        )
    }
}

@PreviewTest
@Preview(name = "Downloads empty", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsEmptyPreview() {
    MdmTheme(dark = false) {
        MdmDownloadsScreen(
            items = emptyList(),
            onChangeFolder = {},
            onFreeUpSpace = {},
        )
    }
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
            settings = JSONObject().put("one_folder", false),
            categories = sampleCategories(),
        )
    }
}

@PreviewTest
@Preview(name = "Home Spanish", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun HomeSpanishPreview() {
    SpanishStrings {
        MdmTheme(dark = true) {
            MdmHomeScreen(state = sampleHome().copy(rate = "12,4 MB/s", freeSpace = "24,1 GB"))
        }
    }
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
        MdmTheme(dark = false) {
            MdmSettingsScreen(
                startSection = MdmSettingsSection.General,
                settings =
                    JSONObject()
                        .put("clipboard_autostart", true)
                        .put("confirm_delete", true)
                        .put("regional", JSONObject().put("custom", true).put("order", "dmy").put("clock24", true).put("week_start", 1)),
            )
        }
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
                            detail = "4,2 MB/s, 3 min restantes",
                            progress = 0.62f,
                        ),
                        MdmDownload(
                            id = 3,
                            name = "project-archive.tar.gz",
                            status = MdmDownloadStatus.Failed,
                            detail = "Not enough free space",
                        ),
                    ),
                onItemAction = {},
                onChangeFolder = {},
                onFreeUpSpace = {},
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
                        MdmQueue(
                            "Synchronization queue",
                            running = true,
                            count = 2,
                            progress = 0.62f,
                            speed = 2_100_000L,
                            builtin = true,
                        ),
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
    SpanishStrings {
        MdmTheme(dark = false) {
            MdmDownloadsScreen(
                items = sampleDownloads(),
                onChangeFolder = {},
                onFreeUpSpace = {},
            )
        }
    }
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
                settings = JSONObject().put("one_folder", true),
                categories = sampleCategories(),
            )
        }
    }
}

private val GLYPH_GALLERY =
    listOf(
        "add" to R.drawable.glyph_add,
        "back" to R.drawable.glyph_back,
        "check" to R.drawable.glyph_check,
        "check_filled" to R.drawable.glyph_check_filled,
        "chevron" to R.drawable.glyph_chevron,
        "clock" to R.drawable.glyph_clock,
        "clock_filled" to R.drawable.glyph_clock_filled,
        "close" to R.drawable.glyph_close,
        "copy" to R.drawable.glyph_copy,
        "download" to R.drawable.glyph_download,
        "download_filled" to R.drawable.glyph_download_filled,
        "folder" to R.drawable.glyph_folder,
        "globe" to R.drawable.glyph_globe,
        "globe_filled" to R.drawable.glyph_globe_filled,
        "home" to R.drawable.glyph_home,
        "info" to R.drawable.glyph_info,
        "more" to R.drawable.glyph_more,
        "open" to R.drawable.glyph_open,
        "paste" to R.drawable.glyph_paste,
        "pause" to R.drawable.glyph_pause,
        "play" to R.drawable.glyph_play,
        "queues" to R.drawable.glyph_queues,
        "queues_filled" to R.drawable.glyph_queues_filled,
        "retry" to R.drawable.glyph_retry,
        "search" to R.drawable.glyph_search,
        "share" to R.drawable.glyph_share,
        "sliders" to R.drawable.glyph_sliders,
        "sliders_filled" to R.drawable.glyph_sliders_filled,
        "sort" to R.drawable.glyph_sort,
        "sun" to R.drawable.glyph_sun,
        "trash" to R.drawable.glyph_trash,
        "video" to R.drawable.glyph_video,
        "video_filled" to R.drawable.glyph_video_filled,
        "warn" to R.drawable.glyph_warn,
        "warn_filled" to R.drawable.glyph_warn_filled,
        "wifi" to R.drawable.glyph_wifi,
        "settings" to R.drawable.glyph_settings,
        "settings_about" to R.drawable.glyph_settings_about,
        "settings_accounts" to R.drawable.glyph_settings_accounts,
        "settings_appearance" to R.drawable.glyph_settings_appearance,
        "settings_archives" to R.drawable.glyph_settings_archives,
        "settings_browser" to R.drawable.glyph_settings_browser,
        "settings_certs" to R.drawable.glyph_settings_certs,
        "settings_connection" to R.drawable.glyph_settings_connection,
        "settings_downloads" to R.drawable.glyph_settings_downloads,
        "settings_general" to R.drawable.glyph_settings_general,
        "settings_grabber" to R.drawable.glyph_settings_grabber,
        "settings_helpers" to R.drawable.glyph_settings_helpers,
        "settings_language" to R.drawable.glyph_settings_language,
        "settings_logins" to R.drawable.glyph_settings_logins,
        "settings_notifications" to R.drawable.glyph_settings_notifications,
        "settings_proxy" to R.drawable.glyph_settings_proxy,
        "settings_site_rules" to R.drawable.glyph_settings_site_rules,
        "settings_torrents" to R.drawable.glyph_settings_torrents,
        "settings_transfer" to R.drawable.glyph_settings_transfer,
        "settings_videos" to R.drawable.glyph_settings_videos,
    )

@Composable
private fun GlyphGallery() {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier.fillMaxSize().background(colors.surface).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        GLYPH_GALLERY.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { (name, res) ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceContainerHigh,
                            contentColor = colors.onSurface,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painterResource(res),
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Text(
                            name.removePrefix("settings_"),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@PreviewTest
@Preview(name = "Glyphs light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun GlyphsLightPreview() {
    MdmTheme(dark = false) { GlyphGallery() }
}

@PreviewTest
@Preview(name = "Glyphs dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun GlyphsDarkPreview() {
    MdmTheme(dark = true) { GlyphGallery() }
}

@PreviewTest
@Preview(name = "Settings Connection", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsConnectionPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Connection,
            settings =
                JSONObject()
                    .put("max_connections", 8)
                    .put("dns_mode", 2)
                    .put("dns_provider", "cloudflare"),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Torrents", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsTorrentsPreview() {
    MdmTheme(dark = true) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Torrents,
            settings =
                JSONObject()
                    .put("torrent_keep_sharing", true)
                    .put("torrent_dht", true)
                    .put("torrent_upload_kb", 200),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Archives", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsArchivesPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Archives,
            settings = JSONObject().put("extract_auto", true).put("test_archives_gb", 1),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Language", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsLanguagePreview() {
    val languages =
        JSONObject()
            .put("current", "es")
            .put("system", "es-ES")
            .put(
                "languages",
                JSONArray()
                    .put(JSONObject().put("code", "es").put("native", "Español").put("english", "Spanish"))
                    .put(JSONObject().put("code", "en").put("native", "English").put("english", "English"))
                    .put(JSONObject().put("code", "de").put("native", "Deutsch").put("english", "German"))
                    .put(JSONObject().put("code", "ar").put("native", "العربية").put("english", "Arabic")),
            )
    MdmTheme(dark = false) {
        MdmSettingsScreen(startSection = MdmSettingsSection.Language, languages = languages)
    }
}

@PreviewTest
@Preview(name = "Settings About", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsAboutPreview() {
    MdmTheme(dark = false) { MdmSettingsScreen(startSection = MdmSettingsSection.About, versionName = "0.6.1") }
}

@PreviewTest
@Preview(name = "Queue page", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuePagePreview() {
    MdmTheme(dark = false) {
        MdmQueuesScreen(
            queues =
                listOf(
                    MdmQueue(
                        "Main download queue",
                        running = true,
                        count = 3,
                        items =
                            listOf(
                                "sintel-4k.mp4",
                                "ubuntu-24.04.2-desktop-amd64.iso",
                                "debian-12.5.0-amd64-netinst.iso",
                            ),
                        builtin = true,
                        progress = 0.62f,
                        speed = 4_400_000L,
                        stateLine = "Downloading 2 files",
                    )
                ),
            initialOpenQueue = "Main download queue",
        )
    }
}

@PreviewTest
@Preview(name = "Queue page schedule", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuePageSchedulePreview() {
    MdmTheme(dark = true) {
        MdmQueuesScreen(
            queues =
                listOf(
                    MdmQueue(
                        "Main download queue",
                        running = false,
                        count = 3,
                        items =
                            listOf(
                                "sintel-4k.mp4",
                                "ubuntu-24.04.2-desktop-amd64.iso",
                                "debian-12.5.0-amd64-netinst.iso",
                            ),
                        builtin = true,
                        sync = true,
                        startAt = "23:00",
                        stopAt = "07:30",
                        days = listOf(true, true, true, true, true, false, false),
                        startOnStartup = true,
                        retries = 3,
                        exitWhenDone = true,
                        itemStates = listOf("Downloading", "Waiting", "Waiting"),
                    )
                ),
            initialOpenQueue = "Main download queue",
        )
    }
}

@PreviewTest
@Preview(name = "Queue page schedule Spanish", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun QueuePageScheduleSpanishPreview() {
    SpanishStrings {
        MdmTheme(dark = true) {
            MdmQueuesScreen(
                queues =
                    listOf(
                        MdmQueue(
                            "Main download queue",
                            running = false,
                            count = 3,
                            items =
                                listOf(
                                    "sintel-4k.mp4",
                                    "ubuntu-24.04.2-desktop-amd64.iso",
                                    "debian-12.5.0-amd64-netinst.iso",
                                ),
                            builtin = true,
                            sync = true,
                            startAt = "23:00",
                            stopAt = "07:30",
                            days = listOf(true, true, true, true, true, false, false),
                            startOnStartup = true,
                            retries = 3,
                            exitWhenDone = true,
                            itemStates = listOf("Downloading", "Waiting in queue", "Waiting in queue"),
                        )
                    ),
                initialOpenQueue = "Main download queue",
            )
        }
    }
}

@PreviewTest
@Preview(name = "Settings Videos", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsVideosPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Videos,
            settings = JSONObject().put("video_chapters", true).put("video_sound_language", "es"),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Grabber", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsGrabberPreview() {
    MdmTheme(dark = true) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Grabber,
            settings = JSONObject().put("grabber_check", true).put("grabber_depth", 2).put("grabber_types", "mp4, mkv"),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Browser", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsBrowserPreview() {
    MdmTheme(dark = false) { MdmSettingsScreen(startSection = MdmSettingsSection.Browser) }
}

@PreviewTest
@Preview(name = "Settings Notifications", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsNotificationsPreview() {
    MdmTheme(dark = true) { MdmSettingsScreen(startSection = MdmSettingsSection.Notifications) }
}

@PreviewTest
@Preview(name = "Settings Proxy", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsProxyPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Proxy,
            settings =
                JSONObject()
                    .put("proxy_mode", 3)
                    .put("proxy_kind", "http")
                    .put("proxy_host", "proxy.example.com")
                    .put("proxy_port", "8080")
                    .put("proxy_http", true),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Logins", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsLoginsPreview() {
    MdmTheme(dark = true) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Logins,
            settings =
                JSONObject()
                    .put(
                        "site_logins",
                        JSONArray()
                            .put(JSONArray().put("example.com").put("user@example.com").put("secret"))
                            .put(JSONArray().put("files.example.org").put("alice").put("")),
                    ),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Accounts", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsAccountsPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Accounts,
            settings =
                JSONObject()
                    .put(
                        "debrid_accounts",
                        JSONArray()
                            .put(
                                JSONObject()
                                    .put("service", "Real-Debrid")
                                    .put("user", "alice")
                                    .put("state", "Connected")
                                    .put("enabled", true),
                            )
                            .put(
                                JSONObject()
                                    .put("service", "TorBox")
                                    .put("user", "")
                                    .put("state", "Not signed in")
                                    .put("enabled", false),
                            ),
                    ),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Site rules", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsSiteRulesPreview() {
    MdmTheme(dark = true) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.SiteRules,
            settings =
                JSONObject()
                    .put(
                        "site_rules",
                        JSONArray()
                            .put(
                                JSONObject()
                                    .put("site", "example.com")
                                    .put("user_agent", "Mozilla/5.0")
                                    .put("browser_like", true)
                                    .put("headers", JSONArray().put(JSONArray().put("Accept-Language").put("es"))),
                            ),
                    ),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Certs", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsCertsPreview() {
    MdmTheme(dark = false) {
        MdmSettingsScreen(
            startSection = MdmSettingsSection.Certs,
            settings =
                JSONObject()
                    .put(
                        "allowed_certs",
                        JSONArray()
                            .put(
                                JSONObject()
                                    .put("host", "self-signed.example")
                                    .put("port", 443)
                                    .put("problem", "Self-signed certificate"),
                            ),
                    ),
        )
    }
}

@PreviewTest
@Preview(name = "Settings Transfer", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsTransferPreview() {
    MdmTheme(dark = true) { MdmSettingsScreen(startSection = MdmSettingsSection.Transfer) }
}

@PreviewTest
@Preview(name = "Settings search", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsSearchPreview() {
    MdmTheme(dark = false) { MdmSettingsScreen(initialSearchOpen = true) }
}

@PreviewTest
@Preview(name = "Settings search results", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsSearchResultsPreview() {
    SpanishStrings {
        MdmTheme(dark = false) {
            MdmSettingsScreen(
                initialSearchOpen = true,
                initialQuery = "extraer",
                settings = JSONObject().put("extract_auto", true).put("test_archives_gb", 1),
            )
        }
    }
}

@PreviewTest
@Preview(name = "Settings search DNS dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun SettingsSearchDnsPreview() {
    MdmTheme(dark = true) {
        MdmSettingsScreen(
            initialSearchOpen = true,
            initialQuery = "dns",
            settings = JSONObject().put("dns_mode", 2).put("dns_provider", "cloudflare"),
        )
    }
}

@PreviewTest
@Preview(name = "Downloads long list", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun DownloadsLongPreview() {
    MdmTheme(dark = false) {
        MdmDownloadsScreen(
            items = longDownloads(),
            onChangeFolder = {},
            onFreeUpSpace = {},
        )
    }
}

@PreviewTest
@Preview(name = "Welcome light", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun WelcomeLightPreview() {
    MdmTheme(dark = false) { WelcomeScreen(onDone = {}, onLanguage = {}) }
}

@PreviewTest
@Preview(name = "Welcome dark", widthDp = BREAKPOINT_MOBILE_WIDTH, heightDp = BREAKPOINT_MOBILE_HEIGHT, showBackground = true)
@Composable
fun WelcomeDarkPreview() {
    MdmTheme(dark = true) { WelcomeScreen(onDone = {}, onLanguage = {}) }
}
