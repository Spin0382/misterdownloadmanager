# Paridad M3E (Compose) frente a la UI egui de teléfono

Revisión de código de la rama `m3e/design` (diciembre 2026). Compara la UI Compose
(`android/m3e/**`, `M3eActivity.kt`) y el puente con el motor
(`crates/app/src/app.rs` `answer_ui` / `answer_in`, `crates/app/src/android.rs`
`run_ui_engine`) contra la UI egui de teléfono (`crates/app/src/phone*.rs`:
`phone.rs`, `phonedl.rs`, `phoneforms.rs`, `phoneoptions.rs`, `phonesettings.rs`,
`phonesystem.rs`, `phonetorrent.rs`, `phonefiletree.rs`, `phonebrowser.rs`) y la
integración Android (`AndroidManifest.xml`, `Platform.kt`, `Alarms.kt`,
`Transfers.kt`, `BrowserActivity.kt`).

**Conclusión:** M3E tiene el armazón (5 pestañas, Home/Downloads/Queues/Settings
básicos, búsqueda, orden, hoja de propiedades), pero **no está cerca del 1:1**.
Faltan áreas completas (torrents, vídeo, Link grabber, lote, categorías,
selección múltiple, detalle/progreso, idioma, Welcome/Help/Updates/Crash) y hay
bloqueantes de motor e integración Android que hacen que varios flujos ya
existentes ni siquiera funcionen en M3E.

## Estado de la implementación

Orden acordado para llegar al 1:1:

- [x] **1. Puente y ciclo de vida** (1.1, 1.2, 1.4).
  - `run_ui_engine` llama a `phone_system_tick` y pasa tiempo real al pase de
    egui; `phone_system_tick` ya procesa el regreso del navegador, el aviso del
    Crash report, el reintento al volver la red y la petición de notificaciones.
  - `remote_add` (altas desde M3E) usa el nombre indicado, la carpeta, el
    tamaño y la fuente como el camino normal de alta; `set_setting` e
    `import_settings` aplican los cambios con `phone_apply` y `follow_look`
    (limitador, sharing, proxy, DNS, categorías, idioma…) y no solo los guardan.
  - `M3eActivity` mantiene el motor vivo si hay descargas/colas al destruirse la
    pantalla (con el job/servicio de `Transfers`), lo desprende, permite
    reengancharse al reabrir y el motor termina solo cuando ya no queda trabajo.
  - Pendiente para los pasos 3–5: reimplementar en Compose las ventanas que
    siguen siendo de egui (Download File Info, Download video, Properties
    editable, checksum, torrents) y añadir los comandos de motor que usan.
- [ ] **2. Integración Android a M3E** (1.3): intent-filters, alarmas,
  notificaciones, `Platform`, `BrowserActivity` y navegador.
- [ ] **3. Downloads y Queues** completos.
- [ ] **4. Settings completo.**
- [ ] **5. Áreas nuevas** (torrents, vídeo, grabber/batch, detalle/checksum,
  Welcome/Help/Updates/Crash).
- [ ] **6. i18n/tema/estado persistente, responsive y pruebas/CI.**
---

## 1. Bloqueantes

### 1.1 El motor de M3E no dibuja ninguna ventana/sheet de egui

`run_ui_engine` (`crates/app/src/android.rs:1043-1125`) solo ejecuta
`guard.tick(ctx)`. No pinta `paint_phone`, así que nunca se llaman:

- `phone_system_tick` (`phone.rs:946`): no pide permiso de notificaciones al
  primer download, no procesa el regreso del navegador (`FROM_BROWSER`, aviso
  "Downloading X" y vuelta a la pestaña), no abre el Crash report, no reintenta
  descargas al volver la red.
- Sheets/diálogos que siguen en egui: **Download File Info** (`dialogs.rs`,
  `file_infos`), **Download video**, Properties, checksum, extracción/test de
  archivo, ventana de progreso, diálogos de torrents, confirmaciones de
  duplicado/borrado/carpeta, etc.

**Caso concreto:** desde el navegador, "Download" de un link/imagen manda
`ask:true` (`phonebrowser.rs:256-280`) → `handle_command` llama a
`open_file_info` (`app.rs:6550-6593`). En M3E nadie pinta esa ventana y la
descarga nunca se añade.

### 1.2 El puente de comandos es mínimo y salta el camino normal de "Add"

`answer_in` (`crates/app/src/app.rs:12280-12470`) solo soporta:

- `query: settings`, `set_setting`, `import_settings`
- `new_queue`, `delete_queue`, `start_queue`, `stop_queue`
- añadir URL/torrent vía `remote_add`
- `act` con `pause | start | remove | delete`
- `query: list`

Problemas:

- `remote_add` (`app.rs:12673-12771`) **ignora `cmd.name`**: el campo "File name
  (optional)" del Add link de M3E no hace nada.
- No pasa por `duplicate_gate`, ni `show_start_dialog`, ni
  `only_add_to_queue`, ni el diálogo de duplicado; "Ask each time" se convierte
  en numerado.
- No hay comandos para: redownload, refresh address, move/rename, checksum,
  extract/test, torrents (recheck/reannounce/trackers/files/share limits /
  metadatos), editar cola u horario, categorías, propiedades editables, vídeo,
  batch, link grabber, idioma, cuentas debrid/sign-in, reglas de sitio,
  certificados, alarmas.
- `set_setting` (`app.rs:12291-12325`) guarda el JSON, pero **no ejecuta**
  `apply_options`, `follow_running` ni `follow_look`: limitador de velocidad,
  proxy, DNS, sharing de torrents, carpetas por categoría, idioma o formato
  regional no se aplican en caliente. Tampoco valida rangos ni muestra el error
  del motor en la UI.

### 1.3 La integración Android sigue apuntando a `MainActivity` (egui)

- `AndroidManifest.xml`: los intent-filters de **compartir texto/URL, abrir
  enlaces, magnet y .torrent** están solo en `MainActivity` (líneas 61-118).
  `M3eActivity` (línea 123) solo tiene `MAIN/LAUNCHER`. Compartir un link a MDM
  abre la UI egui, no M3E.
- `Alarms.kt` usa `Intent(context, MainActivity::class.java)` (líneas 79, 252) y
  comprueba `MainActivity.inFront` / `MainActivity.nativeStarted` (164, 349).
  Las colas programadas despiertan la UI egui.
- La notificación de descarga abre `MainActivity` (`Transfers.kt:354`).
- `BrowserActivity.toMdm()` y la recuperación de proceso nuevo abren
  `MainActivity` (`BrowserActivity.kt:142, 1512`).
- `Platform.kt` hace `as? MainActivity` para `notifyAsk` (permiso
  POST_NOTIFICATIONS), `bars` (iconos de barra de estado), `haptic` y
  `selectionBar`: bajo M3E todo eso devuelve `err:no activity`. Por eso M3E no
  pide permiso de notificaciones, no sincroniza el color de las barras con el
  tema y no hay háptica desde el motor.

### 1.4 M3E cierra el motor al destruirse la Activity

`M3eActivity.onDestroy()` llama `UiEngine.stop()` siempre. A diferencia de
`MainActivity.onDestroy()` (`MainActivity.kt:582-616`), que si hay descargas
activas deja el motor en segundo plano con el servicio/job y solo lo detiene
cuando ya no queda nada. En M3E, cerrar desde Recientes o que Android
recrea/destruye la Activity corta descargas y colas.

### 1.5 El estado en M3E es local y no refleja al motor

- Tema (`themeMode`, `amoled`) y filtros/orden viven solo en `rememberSaveable`
  de Compose; no se guardan ni leen de `settings` (`dark_mode_support`,
  `always_dark`, etc.).
- M3E no aplica el idioma del motor (`settings.language`): casi todos los textos
  están hardcodeados en inglés; `values-ar` solo cubre migajas. La UI egui pasa
  todo por `crate::i18n` y soporta RTL completo.

---

## 2. Paridad por pantalla

### 2.1 Shell / navegación

- Egui usa **rail lateral** en landscape/tablet (`phone.rs:906-940`) y limita a
  840dp; M3E siempre usa barra flotante inferior y máx. 560dp.
- Egui tiene pila de páginas real (`PhonePage`: Settings, Language, Torrent,
  System/Queue/Welcome/Help/Updates/Crash) con animación y Back propio. M3E solo
  cambia `sectionName` dentro de Settings; no hay pila de detalle para nada más.
- No hay banners de aviso (sin red / notificaciones apagadas) en ninguna pantalla
  M3E.

### 2.2 Home

- `nextRun` y `upload` fijos a `"None"`; `summary` vacío
  (`M3eActivity.parseSnapshot`).
- `Connection` se calcula en local con `Notify` en vez del `metered` del motor.
- Los counts no están cableados a su filtro: `CountsSection` tiene un solo
  callback `onOpenDownloads`, y además faltan "Downloading" y el diseño 2x2 de
  egui; tocar "Finished" abre Downloads con el filtro que estuviera puesto.
- "Resume all" solo reanuda `status == Paused` y no Failed/Queued como hace
  `Cmd::ResumeAll`; no hay snackbar Undo de Pause all.

### 2.3 Downloads

- Faltan chips **Downloading** y chips de **categorías con conteo** (egui
  `chips()`), y los chips no muestran conteos.
- Sin **selección múltiple**: long-press, "N selected", Select all, barra
  contextual (Open/Share/Pause/Resume/Delete) y menú overflow con todos los
  comandos (`phonesel`, `phonedl.rs:735+`).
- Sin menú ⋮ de la pantalla: Sort con 8 opciones (falta "Newest first"), Open
  torrent file, Add magnet, Batch, Download video from page, Link grabber, Pause
  all, Delete all completed, Delete missing, Scheduler.
- Filas: sin chip Web/Torrent, sin estado/porcentaje junto a la barra, sin botón
  de carpeta/acción rápida, sin "missing file"/exists; el tap abre propiedades en
  vez de: torrent→página del torrent, sin terminar→detalle/progreso,
  terminado→abrir archivo.
- Búsqueda: sin contador "N found", sin estado vacío con "Clear search", y no
  cubre categorías.
- Sin tarjeta resumen de velocidad/Pause all en Downloads (solo Home).
- Hoja de propiedades actual: solo lectura y mínima; egui tiene Properties con
  edición y detalle de progreso/torrent.
- Sin hoja de borrado con elección de archivo + snackbar Undo; sin hoja de
  Move/Rename; sin diálogo de Sign in (401); sin
  redownload/refresh address/checksum/extract/test; sin "Delete all
  completed/missing".
- Sin categoría visible ni gestión de categorías.

### 2.4 Queues

- Las tarjetas muestran nombre, 2 items y Start/Stop; faltan contadores
  "n downloading / n waiting", línea de horario, avisos y FAB "New queue" que
  abra la página.
- Sin **página de cola**: renombrar, Start now/Stop, horario (inicio/fin por
  hora, días, exact alarms, start on startup), "Downloads at the same time",
  reintentos, "When the queue is done", lista de miembros con estado y quitar de
  la cola, borrar con confirmación.
- `canDelete = index >= 2` está hardcodeado en UI; el motor además rechaza si
  está running, sin confirmación ni explicación.
- Sin comando de motor para editar/renombrar cola ni su horario; `query:list`
  solo devuelve nombre/running/ids.

### 2.5 Settings

- **Estructura:** egui tiene 12 categorías y anida Proxy, Site logins, Accounts,
  Site rules y Certs dentro de Connection/Logins (`phonesettings.rs:47-62`). M3E
  las pone como 17 secciones de primer nivel y le falta la entrada **Language**.
- **General:** M3E muestra ajustes de escritorio irrelevantes (tray, minimize,
  close, advanced integration) y le faltan: elección de duplicados, fechas/horas
  regionales, ejemplo, velocidad en bits.
- **Downloads:** las filas "Ask where to save" y "Download only on Wi-Fi" son
  `rememberSaveable` local, no del motor; faltan carpetas por categoría con
  selector, `one_folder` real, lista de categorías con propiedades/borrar y "Add
  category".
- **Connection:** faltan excepciones por servidor (CRUD + auto aprendidas),
  límites de descarga con diálogos validados, DNS con selector y DoH manual,
  User-Agent con formulario, Scheduler, y enlaces a Proxy/Site logins/Accounts/
  Site rules. Los números de M3E no validan rango ni muestran error.
- **Torrents:** toggles planos, pero faltan diálogos con unidades/validación,
  Wi-Fi only / half upload auto, Encryption choice, Port dialog, "Torrent
  settings" (blocklist, public trackers, own trackers) y todo el bloqueo de
  torrents.
- **Videos:** M3E añade 3 claves extra y no hay flujo de descarga de vídeo por
  página/calidades/audio/subtítulos.
- **Archives:** falta `extract_subfolder` choice, tope de pruebas en GB con
  diálogo, gestión de contraseñas (añadir/editar) y resultados de extracción/test.
- **Grabber:** faltan diálogos con profundidad y tipos, y el propio Link grabber
  (marcar links, archivos de página).
- **Browser:** M3E solo tiene switch de adblock y "Search engine: Google" fijo;
  egui tiene Block ads con estado, Update block lists, Clear browsing data, Home
  page y Search engine reales vía `BrowserSettings`.
- **Notifications:** M3E abre ajustes del sistema; falta el resumen on/off real
  que muestra egui.
- **Appearance:** selector System/Light/Dark + AMOLED local; egui tiene tarjetas
  "Follow phone/Light/Dark" y persiste en settings.
- **Transfer:** M3E solo export/import archivo, sin copiar texto, pegar, revisión
  de cambios con tick/apply/cancel ni avisos de riesgo.
- **About:** M3E muestra versión fija "0.6.0", licencia y un toggle sin sentido;
  egui tiene versión+commit real copiable, créditos con links, Check updates,
  Help, Tell a friend, Home page, Source code, Licenses, Privacy, Report a
  problem.
- **Language:** no existe página buscable de idiomas.
- **Logins:** M3E añade/borra, pero no edita, no valida y no avisa errores.
- **Accounts:** M3E solo muestra un contador; falta todo: activar debrid,
  torrents por debrid, lista con estado/usuario, mover/borrar, y página Add
  account (elegir servicio, sign-in por código con código y cuenta atrás,
  usuario/contraseña, token).
- **Site rules:** M3E solo contador; falta lista, editor completo (site, UA,
  headers multilínea, conexiones, browser-like, proxy) con validación y borrado.
- **Certs:** M3E solo contador; falta lista con motivo y borrado confirmado.
- **Búsqueda:** M3E filtra secciones por títulos/keywords, pero no encuentra
  ajustes individuales ni navega a la página/lenguaje como `SEARCHED` en egui.

### 2.6 Add link y flujos de alta

- Sin **Download File Info** (nombre/tamaño/tipo, renombrar, Save to por
  categoría, Download later).
- Sin resolución de duplicados (preguntar/numerado/reemplazar/mantener).
- Sin pegar desde portapapeles precargando el diálogo (M3E "From clipboard"
  añade directo), sin prellenar enlace compartido.
- Sin entradas para: Add torrent/magnet, Batch download, Download video from
  page, Link grabber.
- El `name` que escribe el usuario se ignora (ver 1.2).

### 2.7 Pantallas completas de egui que faltan

- **Torrents**: añadir magnet/.torrent, página General/Files/Peers/Trackers,
  recheck/reannounce, Force recheck, añadir peers, añadir/editar trackers, share
  limits, copiar magnet, guardar .torrent, selector de archivos con prioridades
  (`phonefiletree.rs`, `phonetorrent.rs`).
- **Vídeo**: ventana "Download video" (calidades, solo audio/MP3, subtítulos,
  desde/hasta, carpeta, cola) y su integración con el navegador.
- **Progreso/detalle**: ventana/página de progreso con cifras, conexiones,
  segmentos, dirección, carpeta, botones Pause/Resume/Cancel.
- **Checksum**: diálogo de verificación y resultado.
- **Extracción/test de archivos**: diálogos y estados.
- **Trash/Undo** de borrado.
- **Sign in** HTTP 401.
- **Move/Rename** (solo existe en egui).
- **Categories**: propiedades y borrado de categorías.
- **Scheduler** de escritorio equivalente para listas/colas (alarmas exactas).
- **Welcome** de primer arranque, **Help** (respuestas + guía en navegador +
  reportar), **Updates**, **Crash report**, **Language picker**.
- **Estadísticas** (egui lo lista como pendiente en teléfono, M3E tampoco lo
  tiene; no es paridad con egui phone).
- **Notificaciones in-app** de eventos (offline, notificaciones off, completado
  con Open ya nativo).

### 2.8 Navegador (Browser)

- La barra de M3E integrada en `BrowserActivity` está a medias: el nav para otras
  pestañas usa M3E (`toApp`), pero "Add to MDM", "Video found → More qualities" y
  `toMdm()` abren/esperan `MainActivity` (`BrowserActivity.kt:1204, 1498,
  1508-1512`) y las hojas de handoff dependen de `phone_system_tick`, que no
  corre en M3E.
- Resultado: descargas capturadas con `ask:true` se quedan colgadas, "Download
  video" no aparece, y el aviso de vuelta "Downloading X / View" no llega.

---

## 3. Consultas y estructuras que hay que ampliar en el motor

- `query:list` ya devuelve `category`, `exists`, `finished`, `redownload`, `kind`,
  pero M3E los descarta casi todos (`parseSnapshot`). Falta añadir al
  `DownloadInfo` o a queries nuevas: checksum/estado de verificación,
  conexiones/segmentos, progreso detallado, datos de torrent (stats, files,
  peers, trackers, share limits), datos de cola (schedule, files_at_once,
  retries, exit_when_done), estado de debrid/sign-in, idioma y estado de
  notificaciones.
- Hace falta exponer en el puente acciones que hoy solo son `Cmd` de egui o
  estado interno: `act` extendido (resume all, delete with files/missing/
  completed), `move_rename`, `redownload`, `refresh_address`,
  `verify_checksum`, `extract/test`, `torrent_*`, `queue_update`,
  `category_*`, `properties_update`, `video_lookup/pick`, `add_torrent`,
  `grabber_*`, `language`, `accounts_*`, `site_rules`, `certs`, `alarms`.

---

## 4. Verificación y CI

- `.github/workflows/m3e.yml` solo corre el screenshot test (previews estáticas
  con datos falsos). No compila el APK en push, no ejecuta tests del puente ni de
  `parseSnapshot`, y el filtro de paths **no incluye** `BrowserActivity.kt`,
  `Platform.kt`, `Alarms.kt`, `Transfers.kt`, etc., así que cambios en la
  integración Android no disparan nada.
- No hay ninguna prueba de que un comando M3E llegue a producir el efecto real
  en el motor (add con nombre, cola, settings en caliente, cuentas, cola
  programada).

---

## 5. Orden recomendado para llegar al 1:1

1. **Arreglar el puente y el ciclo de vida** (1.1, 1.2, 1.4): `answer_ui` debe
   usar el camino normal de add / exponer comandos, `set_setting` aplicar
   `apply_options` + `follow_running` + `follow_look`, correr
   `phone_system_tick` (o equivalentes) desde el loop headless, y no parar el
   motor con descargas activas.
2. **Integración Android a M3E** (1.3): mover intent-filters y alarmas/
   notificaciones a M3E/`Platform`, pedir permiso de notificaciones, sincronizar
   barras y háptica, y resolver `BrowserActivity.toMdm()`/handoffs.
3. **Completar Downloads y Queues** con selección múltiple, acciones avanzadas,
   categorías, Delete/Undo/sign-in/move-rename, página de cola y horarios.
4. **Settings completo** con CRUD de cuentas/reglas/certs, pickers y diálogos
   validados, Language, About/Transfer reales.
5. **Áreas nuevas**: torrents, vídeo, grabber/batch, detalles/progreso/checksum/
   extracción, páginas Welcome/Help/Updates/Crash.
6. **i18n/tema/estado persistente y responsive** (rail tablet/landscape), y
   pruebas de puente + CI paths.

**Veredicto:** no se puede llamar todavía paridad 1:1; primero los puntos 1–2,
porque sin ellos muchas pantallas que ya existen no funcionan de verdad en M3E.
