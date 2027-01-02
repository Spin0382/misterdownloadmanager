# M3E vs. UI de teléfono egui: paridad y diferencias conocidas

Revisión final (2027-01-01) de la integración de M3E, los shapes y el upstream MDM 0.6.1 en
la rama `m3e/review-final` (base `54746d1`, merge de `m3e/design` con `v0.6.1`). Los flujos
principales de teléfono están implementados y probados en un Redmi 9A (Android 10, armv7),
y los tests de M3E/Android pasan. **No es una paridad 1:1 exhaustiva**: quedan diferencias
funcionales y de acabado, listadas abajo para que no se pierdan.

## Verificado

- Arranque, Welcome, Home, Downloads, Queues, Settings, Browser y planes de
  descarga en el APK armv7 real; añadir URL, descargar, borrar con Undo,
  finalizar borrado, cambiar ajustes e idioma sin crash.
- CI M3E: screenshots y bridge tests en verde en `m3e/design` y `m3e/design-wip`
  sobre `54746d1` (runs 53205556911 y 53205556962) y en `m3e/review-shapes`
  sobre `4634e2f` (run 53202315455); la rama `m3e/review-final` se valida con
  `m3e.yml` en su último commit.
- CI Android (`d7599bb`, run 50683993572): core tests, Debug APK full/play,
  smoke Android 14 y 16, phone screens en/de-ar y `Release build (unsigned)` en
  verde. La run completa terminó en `success` (comprobado el 2026-12-20).
- Probado en el Redmi 9A con el APK final (`c950129` / `328e5b8`):
  - Helpers: sección “Ayudantes” con estado de yt-dlp/ffmpeg/gallery-dl/node y botón
    Install, sin el texto `null`.
  - Add link: carpeta, categorías, checksum y “Add the page's files” visibles;
    alta correcta desde Share.
  - Propiedades: menú “Propiedades” en descarga completada, conexiones/velocidad
    media/tiempo/event log, hoja acotada con botones Pause/Verify/New address/Edit
    visibles, y diálogo “Edit request” completo.
- Correcciones importantes de la recta final:
  - parche local de `crash-handler` para no interponer `pthread_create` en
    Android (causaba `SIGABRT` en el primer hilo);
  - `commands` en su propio executor (el polling bloqueaba los comandos);
  - `ids` enviados como `JSONArray`, no como texto;
  - las queries con URL ya no se tratan como altas de descarga;
  - `Restart` sigue relanzando `MainActivity` para no romper esa actividad.

## Diferencias y pendientes

### Textos, idioma y accesibilidad

- M3E usa `tr()` con el catálogo del motor (`ui_translations`), pero 148 de las
  383 claves `tr()` usadas en `android/m3e` y `M3eActivity.kt` no están en
  `i18n/en.tsv` (p. ej. `Add .torrent`, `Downloading now`), así que quedan en
  inglés en los idiomas que no las tienen; `es`, `ar` y `es-mx` sí llevan
  traducciones para parte de ellas. `tools/i18n/extract.py` solo extrae fuentes
  Rust (#2516).
- El catálogo se carga como mapa `source -> translation`; si una misma fuente
  tiene contextos distintos, gana la última traducción.
- Faltan `contentDescription` traducidos en varios iconos/botones.
- No se ha probado exhaustivamente RTL (árabe) en todas las pantallas, fuentes
  grandes ni accesibilidad; en la barra de selección de Downloads los nodos de
  accesibilidad llegan con bounds 0 en `uiautomator` aunque se ven y pulsan.
- Los textos de navegación usan `tr()`, pero el `stringResource` de Android no
  se usa para el idioma elegido en la app (solo el idioma del sistema).

### Ajustes

- Hecho: **Save to** abre el selector de carpeta y guarda la carpeta de la
  categoría General (también hay botón de carpeta por categoría); `proxy_kind`
  (HTTP/HTTPS/SOCKS5/SOCKS4) y contraseña enmascarada; DNS con servicio de
  presets, campos de servidores/DoT/DoH/NextDNS y validación básica; Logins
  permite editar una entrada existente.
- Siguen sin existir diálogos de prueba de proxy/DNS ni validación de todos los
  rangos numéricos; `dns_provider` no se actualiza solo si se cambia de modo.
- No están las páginas de Remote/aria2/Send to/Integración de escritorio
  (algunas son solo de escritorio; el toggle “Advanced integration” sí aparece,
  pero no hay configuración de servidor remoto).
- `General` expone opciones de escritorio/Windows (`minimize_to_tray`,
  `close_to_tray`, `tray_panel`, `launch_on_startup`, doble clic, etc.) que en
  Android pueden no tener efecto o no corresponderse con la UI de teléfono.
- Números: solo se filtran dígitos; sin mínimos/máximos, validación de rangos ni
  confirmación de cambios que requieren reinicio.
- Browser: “Search engine” es un `InfoRow` fijo “Google”; el resto de ajustes se
  delega en abrir `BrowserActivity`; no están embebidos en Ajustes.
- About: “Check for updates” abre la página de releases; no hay descarga e
  instalación integrada en la app. Help es un diálogo básico.

### Descargas y propiedades

- Hecho: `Add link` tiene URL, nombre, carpeta con selector, categoría, checksum,
  Start now/Download later + cola, “Add the page's files” y pregunta ante
  duplicado (reemplazar / añadir otra vez / cancelar) usando la acción
  `add_link`; las URLs de vídeo siguen abriendo el diálogo de vídeo.
- La hoja de propiedades lee `ui_download` ampliado: nombre, estado, detalle,
  tipo, categoría, tamaño, descargado, velocidad, tiempo restante, media,
  tiempo tomado, ruta, URL, Referer, User-Agent, proxy, conexiones, servicio,
  ruta directa/debrid, resumible, existe, checksum, login, descripción, página,
  añadida, terminada, log de eventos, conexiones vivas, número de segmentos y
  edición de petición (descripción, Referer, User-Agent, proxy/directo,
  conexiones, headers, login y mover a carpeta) con `apply_properties`.
- Hecho: detalle de segmentos en propiedades (hasta 16, inicio/progreso/total),
  aviso de permisos de alarmas exactas en colas programadas y apertura del
  selector de `.torrent` desde el menú FAB.
- Sigue faltando: ventana de progreso independiente, editar más campos
  avanzados de File Properties de escritorio, y opciones de vídeo dentro de
  Add link (se abren en su diálogo).
- `Save to` ya no es fijo, pero `one_folder`/categorías no comparten un único
  picker global más allá del selector de cada categoría.
- No hay acciones rápidas “Delete completed”/“Delete missing” en el menú de
  Downloads (sí selección + borrar).
- El borrado con Undo usa un snackbar no bloqueante en `M3eActivity` que se
  cierra a los 6 s; el resultado funcional (Undo/finalizar) sí está probado.
- `New address` sustituye la URL y lanza la descarga; no implementa el flujo de
  esperar a que el navegador entregue un enlace firmado nuevo (`freshlink` /
  ventana de refresco) ni la comprobación previa de tamaño/validadores más allá
  de lo que haga el motor al reanudar.
- La extracción usa los passwords guardados en Ajustes; no hay prompt de
  contraseña por archivo si falta.
- Verificar checksum calcula el hash local en Kotlin (MD5/SHA/CRC32); no se ha
  probado con archivos grandes ni con todos los algoritmos/formatos aceptados
  por el motor.
- La fila de descarga terminada abre el archivo del sistema; propiedades queda en
  el menú contextual/selección, no en un toque como en algún flujo egui.
- Search/filtros y orden básicos están; no hay todas las opciones de orden/columnas
  de escritorio (esperable en teléfono).

### Torrents

- La hoja de torrent tiene General/Files/Peers/Trackers, elegir archivos,
  prioridades, renombrar archivo, share limits, añadir pares/trackers, editar
  tracker, Recheck, Reannounce, compartir/dejar de compartir, copiar magnet.
- Hecho: el diálogo de share limits precarga ratio/minutos/idle y permite elegir
  qué hacer al alcanzar el límite (`Stop`, `Remove`, `RemoveWithFiles`).
- Hecho: mapa de piezas (barra compacta y recuento), ratio visible, límite de
  subida por torrent, banear pares desde la lista, renombrar cualquier
  componente de la ruta y selector de `.torrent` en la app (menú FAB).
- Faltan: elegir archivos/prioridades/carpeta antes de añadir un `.torrent`,
  estado/niveles de trackers y límites de bajada por torrent.
- Al añadir un `.torrent`/magnet no hay diálogo previo para elegir archivos,
  prioridades o carpeta; se añade directamente (los archivos se eligen después).
- No hay carpeta vigilada/ajustes de watch folder con UI propia (el ajuste
  `torrent_watch_dir` del motor no está expuesto en M3E).
- `Add torrent` por archivo compartido funciona por `ui_add_torrent`; no se probó
  con un `.torrent` real en el dispositivo.

### Vídeo, helpers y Galerías

- El diálogo de vídeo maneja `video_lookup`/`video_poll`, elecciones de calidad
  (incluye audios como opciones si el motor las da), subtítulos, `video_pick` y
  muestra el `notice` del lookup (texto y enlace); no ofrece selección de
  episodios/playlist ni abre el enlace de ayuda como botón.
- **yt-dlp no estaba presente** en el APK armv7 de prueba
  (`helpers: yt-dlp missing, ffmpeg found`), así que las descargas de vídeo que
  lo requieren no se pudieron probar en el dispositivo.
- Hecho: sección Helpers en Ajustes con estado/versión e instalación o
  actualización de yt-dlp, ffmpeg, gallery-dl y Node.js mediante
  `ui_helpers`/`helper_install` (la instalación usa el instalador verificado del
  motor).
- Falta exponer la descarga de galerías desde una página y los ajustes de
  Gallery-dl; el enlace de ayuda del `notice` se muestra como texto, no como
  botón.
- El botón “Video found → More qualities” del navegador está cableado a
  `M3eActivity.EXTRA_VIDEO_PAGE`, pero no se verificó en dispositivo con una
  página de vídeo real.

### Link grabber, batch y Add URL

- El Link grabber de Compose extrae enlaces por regex del texto pegado y, para
  páginas, hace HTTP + regex en Kotlin (máx. 4 páginas/512 KB), sin cookies,
  JavaScript, login, redirecciones complejas ni el extractor del motor. Solo
  permite marcar enlaces y añadirlos; no hay paquetes, carpeta, cola, categoría
  ni “check links” antes de añadir.
- Batch download soporta un solo `*` con rango numérico o de letras; no tiene
  todas las opciones del modo escritorio (listas, sufijos, archivo de entrada,
  cola/carpeta/categoría).
- Hecho: “Add the page's files” está en `Add link` (usa la lectura de páginas
  limitada de Kotlin); Link grabber sigue extrayendo por regex.

### Colas y programación

- QueuePage cubre renombrar, iniciar/parar, horario inicio/fin, días, start on
  startup, archivos a la vez, reintentos, salir al terminar, miembros, quitar
  miembro y borrar cola.
- Hecho: la página de cola muestra/edita `sync` (“Synchronization queue”) y los
  horarios aceptan `HH:MM:SS` (los segundos se guardan y se muestran).
- Hecho: aviso y botón “Allow” para permisos de alarmas exactas de Android
  cuando una cola tiene horario y el sistema las limita.
- La cola de sincronización es solo el interruptor `sync` (no hay selector de
  carpeta de sincronización en M3E).
- No se probó en dispositivo el disparo de una cola programada con la app
  cerrada (el flujo de alarmas/servicio sí existe en Android).

### Navegador y Android

- `BrowserActivity` abre, navega y su barra vuelve a M3E; la integración de
  “Add to MDM”/capturas del navegador depende de `EXTRA_ADD_URL` y del
  `AddLinkDialog`, que es más limitado que la ventana File Info de egui. No se
  probó exhaustivamente en dispositivo una descarga capturada desde el
  navegador.
- El diálogo de error de arranque/Startup de `MainActivity` no tiene equivalente
  en `M3eActivity` (`firstFrame()` vacío); si el motor falla al arrancar solo
  queda el log.
- No hay monitor de crashes en otro proceso en Android; el crash report de
  Compose lee `files/mdm/crash.log` y lo marca como visto, sin envío automático.
- `MainActivity` (egui) sigue existiendo y se usa en smoke tests; `Restart` ahora
  vuelve a `MainActivity`, pero `M3eActivity` no usa `Restart` (no hay botón
  “Try again” de arranque).
- No se probó en un dispositivo Android 11–16 real; el smoke de Android 16 en
  emulador pasó, incluida la escritura en Download.
- No se probó el rail de tablet/landscape en un tablet real (sí compila y pasa
  las capturas de CI).

### Tests y CI

- Los bridge tests de M3E cubren una parte del puente
  (`add_checksum_tests`, `android::`, `edition::`, incluyendo add con
  nombre/cola, `set_setting` (incluido `proxy_mode`/`proxy_from_browser` con los
  efectos de la página de Proxy), query con URL que no añade,
  delete/undo/finalize, `add_link` con duplicados, `apply_properties`,
  `ui_torrent` con share limits y `queue_update` con sync/segundos). No cubren
  `refresh_address`, torrents avanzados, vídeo, categorías, cuentas, DNS,
  helpers ni i18n/RTL.
- No hay tests instrumentados de UI Compose más allá de las capturas Preview;
  la verificación de dispositivo fue manual.
- El job `Release build (unsigned)` de Android terminó en verde en la run
  50683993572 (`d7599bb`), igual que la run completa de M3E (50681626160).
- `python tools/i18n/complete_check.py` sigue fallando por dos huecos de
  catálogo ajenos al código de M3E: 83 catálogos no tienen la fila
  `('', 'Back to MDM')` (solo `es`, `ar` y `es-mx` la tienen) y 83 idiomas no
  tienen los textos Android `notif_inactive`, `notif_start_all` y
  `open_folder_with` (solo `values`, `values-es`, `values-ar` y
  `values-es-rMX`). Se arregla en `main` con
  `python tools/i18n/translate.py --all` y
  `python tools/i18n/android_strings.py --all`; no se inventan traducciones.

## Lo que no cuenta como diferencia

- RSS, Gallery-dl/helpers de escritorio, estadísticas y opciones de bandeja/
  ventanas de Windows son de escritorio o no forman parte de la UI de teléfono
  de egui; se dejan fuera de la paridad de teléfono.
