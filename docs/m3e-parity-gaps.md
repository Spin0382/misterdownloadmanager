# M3E vs. UI de teléfono egui: paridad y diferencias conocidas

Revisión final de la rama `m3e/design` (commits `d7599bb` y anteriores).
Resumen: los flujos principales de teléfono están implementados y probados en un
Redmi 9A (Android 10, armv7), y los tests de M3E/Android pasan. **No es una
paridad 1:1 exhaustiva**: quedan diferencias funcionales y de acabado, listadas
abajo para que no se pierdan.

## Verificado

- Arranque, Welcome, Home, Downloads, Queues, Settings, Browser y planes de
  descarga en el APK armv7 real; añadir URL, descargar, borrar con Undo,
  finalizar borrado, cambiar ajustes e idioma sin crash.
- CI M3E (`d7599bb`): screenshots, bridge tests y APK armv7 en verde.
- CI Android (`d7599bb`, run 50683993572): core tests, Debug APK full/play,
  smoke Android 14 y 16, phone screens en/de-ar y `Release build (unsigned)` en
  verde. La run completa terminó en `success` (comprobado el 2026-12-20).
- Correcciones importantes de la recta final:
  - parche local de `crash-handler` para no interponer `pthread_create` en
    Android (causaba `SIGABRT` en el primer hilo);
  - `commands` en su propio executor (el polling bloqueaba los comandos);
  - `ids` enviados como `JSONArray`, no como texto;
  - las queries con URL ya no se tratan como altas de descarga;
  - `Restart` sigue relanzando `MainActivity` para no romper esa actividad.

## Diferencias y pendientes

### Textos, idioma y accesibilidad

- Solo se traducen los literales `Text("...")` que coinciden exactamente con
  `i18n/*.tsv`. Muchas etiquetas de Settings, diálogos y estados nuevos siguen
  en inglés aunque el idioma del motor sea español; los textos nuevos de Compose
  no están añadidos a los catálogos.
- El catálogo se carga como mapa `source -> translation`; si una misma fuente
  tiene contextos distintos, gana la última traducción.
- Faltan `contentDescription` traducidos en varios iconos/botones.
- No se ha probado exhaustivamente RTL (árabe) en todas las pantallas, fuentes
  grandes ni accesibilidad; en la barra de selección de Downloads los nodos de
  accesibilidad llegan con bounds 0 en `uiautomator` aunque se ven y pulsan.
- Los textos de navegación usan `tr()`, pero el `stringResource` de Android no
  se usa para el idioma elegido en la app (solo el idioma del sistema).

### Ajustes

- **Save to** en Downloads es un `InfoRow` fijo (`Download/MisterDownloadManager`),
  no un selector de carpeta ni refleja un cambio real de carpeta de destino.
- El proxy no permite elegir `proxy_kind` (HTTP/SOCKS); la contraseña se edita en
  texto plano y sin validación. DNS: `dns_mode` es selector, pero proveedor,
  servidores, DoT/DoH y NextDNS son campos de texto sin validación ni lista de
  presets; no hay diálogos de prueba de proxy/DNS como en egui.
- Logins solo permite añadir/borrar; no editar una entrada existente.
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

- `Add link` solo tiene URL, nombre opcional, Start now/Download later y cola. No
  permite elegir carpeta, categoría, checksum, “Add the page's files” ni opciones
  de vídeo; el diálogo de `show_start_dialog` no sustituye a un formulario
  completo. Un enlace duplicado no pregunta: el motor (`remote_add`) lo trata
  como “añadir otra vez” y lo numera, salvo `duplicate_action` 2/3.
- `Save to` y `one_folder`/categorías no se integran con un picker global de
  carpeta de descargas.
- La hoja de propiedades muestra nombre, estado, detalle, tipo, categoría,
  tamaño, descargado, progreso, velocidad, ruta, URL, fecha añadida, existe,
  checksum/login y botones Pause/Resume, Move/Rename, Verify checksum, New
  address. Falta lo que sí tiene la ventana egui de propiedades/progreso:
  conexiones/segmentos, pestaña de progreso detallado, log de eventos, editar
  login/referer/User-Agent/headers propios, ruta directa/debrid, mover al
  terminar, etc. `query: ui_download` no devuelve esos campos.
- No hay ventana/página de progreso completo con conexiones/segmentos; solo la
  tarjeta y el diálogo de propiedades.
- No hay acciones rápidas “Delete completed”/“Delete missing” en el menú de
  Downloads (sí selección + borrar).
- El borrado con Undo usa un `AlertDialog` modal que se cierra a los 6 s, no un
  snackbar no bloqueante; el resultado funcional (Undo/finalizar) sí está
  probado.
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
- Faltan: mapa de piezas, límites de subida/bajada por torrent, ratio/seeders
  actuales visibles, banear pares, renombrar componentes de carpeta distintos
  del último segmento, estado/niveles de trackers, y el diálogo de share limits
  no precarga los límites actuales (guardar vacío los resetea).
- Al añadir un `.torrent`/magnet no hay diálogo previo para elegir archivos,
  prioridades o carpeta; se añade directamente (los archivos se eligen después).
- No hay selector de archivo `.torrent` dentro de la app (solo compartir/abrir
  `.torrent`); no hay carpeta vigilada/ajustes de watch folder con UI propia.
- `Add torrent` por archivo compartido funciona por `ui_add_torrent`; no se probó
  con un `.torrent` real en el dispositivo.

### Vídeo, helpers y Galerías

- El diálogo de vídeo maneja `video_lookup`/`video_poll`, elecciones de calidad
  (incluye audios como opciones si el motor las da), subtítulos y `video_pick`.
  No muestra el campo `notice` del lookup (p. ej. avisos de runtime JS/yt-dlp) ni
  ofrece selección de episodios/playlist.
- **yt-dlp no estaba presente** en el APK armv7 de prueba
  (`helpers: yt-dlp missing, ffmpeg found`), así que las descargas de vídeo que
  lo requieren no se pudieron probar en el dispositivo.
- No hay UI de estado/instalación/actualización de helpers (yt-dlp, gallery-dl,
  ffmpeg, 7-Zip) ni ajustes de Gallery-dl; la descarga de galerías no está
  expuesta en M3E.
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
- La opción “Add files of a page” existe en Ajustes pero no está en el diálogo
  Add link; la lectura de páginas solo está en Link grabber.

### Colas y programación

- QueuePage cubre renombrar, iniciar/parar, horario inicio/fin, días, start on
  startup, archivos a la vez, reintentos, salir al terminar, miembros, quitar
  miembro y borrar cola.
- El campo `sync` de la cola (cola de espejo/sincronización) está en el modelo
  Kotlin pero **no se muestra ni se edita** en la página de cola; no hay selector
  de carpeta de sincronización.
- Los segundos del horario se fijan a 0; no se editan. No hay aviso/UI para
  permisos de alarmas exactas de Android (`SCHEDULE_EXACT_ALARM`) si el sistema
  los limita.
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
  nombre/cola, `set_setting`, query con URL que no añade y
  delete/undo/finalize). No cubren `refresh_address`, torrents, vídeo,
  categorías, cuentas, DNS/proxy, colas programadas ni i18n/RTL.
- No hay tests instrumentados de UI Compose más allá de las capturas Preview;
  la verificación de dispositivo fue manual.
- El job `Release build (unsigned)` de Android terminó en verde en la run
  50683993572 (`d7599bb`), igual que la run completa de M3E (50681626160).

## Lo que no cuenta como diferencia

- RSS, Gallery-dl/helpers de escritorio, estadísticas y opciones de bandeja/
  ventanas de Windows son de escritorio o no forman parte de la UI de teléfono
  de egui; se dejan fuera de la paridad de teléfono.
