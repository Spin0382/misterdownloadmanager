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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.tools.screenshot.PreviewTest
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

private fun sampleCategories(): JSONArray =
    JSONArray()
        .put(JSONObject().put("key", "General").put("name", "General").put("folder", "Download/MisterDownloadManager").put("types", ""))
        .put(JSONObject().put("key", "Videos").put("name", "Videos").put("folder", "Download/Videos").put("types", "mp4 mkv avi"))
        .put(JSONObject().put("key", "Music").put("name", "Music").put("folder", "Download/Music").put("types", "mp3 flac ogg"))
        .put(JSONObject().put("key", "Programs").put("name", "Programs").put("folder", "Download/Programs").put("types", "apk exe msi"))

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
    "\tSelf-signed certificate\tCertificado autofirmado\n"

@Composable
private fun SpanishStrings(content: @Composable () -> Unit) {
    val state = remember { MdmStrings.parse(SPANISH_PREVIEW_TSV, false, "es") }
    CompositionLocalProvider(LocalMdmStrings provides state) { content() }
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
    MdmTheme(dark = false) { MdmSettingsScreen(startSection = MdmSettingsSection.About, versionName = "0.6.0") }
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
