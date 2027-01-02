# Handoff: continuar la paridad 1:1 de M3E (Compose) con la UI egui de teléfono

Documento para un agente sin contexto previo. Léelo entero antes de tocar código.
Repositorio: `Spin0382/misterdownloadmanager`, rama de trabajo `m3e/design` (histórico;
estado actual en `m3e/review-final`), remoto `origin` =
`https://github.com/Spin0382/misterdownloadmanager.git`.

> **Estado (2027-01-01):** handoff histórico de diciembre de 2026. La mayor parte de §4 ya
> está hecha y verificada; el estado vigente y lo que queda están en
> [m3e-parity-gaps.md](m3e-parity-gaps.md).

Antes de nada lee también:
- `AGENTS.md` y `CONTRIBUTING.md` del repo (reglas del proyecto).
- `docs/m3e-parity.md` (revisión inicial de paridad).
- `docs/m3e-parity-gaps.md` (diferencias conocidas y pendientes; es la lista
  base de trabajo de este handoff).

## 1. Qué es M3E y qué se ha hecho ya

M3E es la UI en Jetpack Compose (`android/m3e`, actividad
`M3eActivity` en `android/app`) que sustituye a la UI egui de teléfono del
motor Rust de Mister Download Manager. El motor corre sin ventana en un hilo
(`crates/app/src/android.rs::run_ui_engine`) y Kotlin le habla por
`UiEngine.ask(json)` (JNI `nativeAsk` → `ui_ask` → `App::answer_ui`).

Flujos ya implementados y probados en dispositivo real (Redmi 9A,
Android 10, armv7):
- Arranque del APK armv7, Welcome, Home, Downloads, Queues, Settings,
  BrowserActivity, Language, tema/AMOLED persistente, avisos de offline y
  notificaciones desactivadas.
- Añadir URL, descargar, pausar/reanudar, borrar con Undo (modal 6 s),
  finalizar borrado, mover/renombrar, redescargar, añadir/quitar de cola,
  verificar checksum, extraer/test archivo, propiedades, New address, Sign in
  401, categorías, excepciones de conexión, Site rules, certs, logins,
  Transfer, cuentas debrid, Language, i18n parcial y RTL, rail tablet.
- Torrents: hoja General/Files/Peers/Trackers, elegir archivos, prioridades,
  renombrar archivo, share limits, añadir pares/trackers, editar tracker,
  Recheck, Reannounce, compartir/dejar de compartir, copiar magnet.
- Vídeo: diálogo de calidades/subtítulos (botón “Video found” del navegador),
  Link grabber con lectura básica de páginas, batch con patrón `*`, Welcome,
  Help/About, Crash report, extract/test, Undo, avisos.
- Tests del puente en `crates/app/src/app.rs` módulo `add_checksum_tests`:
  add con nombre/cola, `set_setting` aplicado, query con URL que no añade y
  delete/undo/finalize.
- CI:
  - M3E (`m3e.yml`): screenshots, bridge tests y APK armv7 en verde en
    `d7599bb` (run 50681626160).
  - Android (`android.yml`): core tests, Debug APK full/play, smoke Android
    14 y 16, phone screens en/de-ar en verde en `d7599bb` (run 50683993572).
    El job `Release build (unsigned)` seguía `in_progress` la última vez que se
    comprobó (22:?? UTC); **compruébalo antes de dar nada por cerrado**.

## 2. Correcciones críticas que NO debes romper

1. **`crash-handler` en Android**: la versión 0.8.1 interponía
   `pthread_create`; en Android `dlsym(RTLD_NEXT)` devolvía su propio símbolo y
   el primer `thread::spawn` abortaba el proceso (`SIGABRT`). Se vendoreó en
   `android/third-party/crash-handler` y se parcheó `src/unix.rs` con
   `#[cfg(not(target_os = "android"))]` alrededor de `pthread_interpose` /
   reexport. Está enganchado con `[patch.crates-io]` en `Cargo.toml` y el
   `Cargo.lock` apunta al path. **No lo quites**; si actualizas
   `crash-handler`, mantén el fix.
2. **Executors en `M3eActivity`**: hay dos.
   - `executor`: solo para el bucle infinito de polling (`startPolling()`).
   - `commands`: para `command()`, `refreshNow()`, `setSetting()`,
     `saveLook()`, `importLinks()`, `addUrls()` y cualquier `UiEngine.ask`
     disparado por UI.
   No metas comandos en `executor` o se quedan encolados para siempre.
3. **`ids` en JSON**: en Android `JSONObject.put("ids", listOf(...))` serializa
   la lista como el string `"[1]"`, no como array. Todos los `ids` deben ir con
   `JSONArray`; en `M3eActivity` existe el helper `idsJson(ids: List<Int>)`.
   Revisa cualquier `.put("ids", ...)` nuevo; pasa arrays de verdad.
4. **Order en `answer_in` (`crates/app/src/app.rs`)**: las queries UI con `url`
   (p. ej. `ui_video_page`) deben contestarse antes de la rama que hace
   `remote_add`; la condición actual es
   `if ui && cmd.query.is_none() && (cmd.url.is_some() || cmd.torrent_file.is_some())`.
   Si añades queries nuevas que usen `url`, no rompas esto.
5. **`Restart.kt`**: debe relanzar `MainActivity` (es lo que usa el smoke test
   de Android y el relaunch de MainActivity por cambio de configuración).
   `M3eActivity` no usa `Restart`.
6. **No builds locales de Rust** por indicación del usuario (son GBs y el
   `cargo check` local se queda bajando egui). La verificación es por CI.
   `cargo fmt --all --check` sí se permite en local.
7. **Sparse checkout**: están presentes `.github`, `android`, `crates`, `docs`,
   `extension`, `i18n`, `tools` y archivos raíz permitidos (`extension` se añadió
   para los textos del navegador). No crees carpetas nuevas en la raíz (por eso
   el vendoreo está en `android/third-party/`). Si añades archivos fuera de
   sitio, `git add` falla.
8. **Permisos de archivos**: el working tree suele tener modos raros (740/755).
   Antes de `git add` haz `chmod 644 <archivo>` y añade solo tus archivos
   explícitamente (`git add ruta1 ruta2`), nunca `git add -A`.
   No subas `.freepi/` ni `artifacts/`.

## 3. Arquitectura y archivos clave

Rust / motor:
- `crates/app/src/app.rs`: `answer_in` (ramas `query`, acciones directas y
  `ui_action`), `answer_ui`, `apply_ui_settings`, `remote_add`, `act`,
  `remote_add`, `take_off_list`, `apply_properties`, `open_refresh_address`,
  `canvas`/list info. Acciones UI actuales en `ui_action`:
  `move_rename`, `redownload`, `add_to_queue`, `remove_from_queue`,
  `queue_update`, `queue_remove_member`, `torrent_recheck`,
  `torrent_reannounce`, `torrent_share_start`, `torrent_share_stop`,
  `torrent_choose_files`, `torrent_add_trackers`, `torrent_edit_tracker`,
  `torrent_share_limits`, `torrent_add_peers`, `extract`, `test_archive`,
  `set_checksum`, `category_save`, `category_delete`, `set_language`,
  `debrid_signin`, `debrid_signin_reset`, `delete_undoable`, `undo_delete`,
  `finalize_delete`, `torrent_priorities`, `torrent_rename_file`,
  `refresh_address`.
- Queries UI en `answer_in`: `list`, `settings`, `ui_queues`, `ui_torrent`,
  `ui_download`, `ui_categories`, `ui_languages`, `ui_notice`,
  `ui_account_signin`, `ui_account_services`, `ui_video_page`,
  `ui_translations`.
- `crates/app/src/android.rs`: `run_ui_engine`, `ui_ask`, `ui_attached`/
  `ui_detached`, `ui_add_torrent`, `UI_TORRENTS`, `log_panics_once`,
  `set_downloads_dir`.
- `crates/android/src/lib.rs`: JNI `UiEngine_native*`, `context_folders`,
  `use_folders`, `android_main`.
- `crates/app/src/i18n.rs`: `catalog_tsv()` (para `ui_translations`),
  `t()`, `rtl()`, `code()`.
- `crates/app/src/phone*.rs`: UI egui de teléfono, fuente de verdad de
  comportamiento y textos.
- `crates/ui` no existe; los widgets egui están en `crates/app/src/` (`phone*.rs`).

Kotlin / Compose:
- `android/app/src/main/java/com/misterdownloadmanager/android/M3eActivity.kt`:
  actividad Compose, `startPolling`, `command`, `batch`, `addLink`, estado
  `settings`, diálogos (`AddLinkDialog`, `MoveRenameDialog`,
  `DownloadPropertiesSheet`, `SignInDialog`, `VideoDownloadDialog`,
  `ChecksumDialog`, `CrashReportDialog`, `BatchDownloadDialog`,
  `LinkGrabberDialog`, `TorrentSheet`, `TorrentShareDialog`, `AddLinesDialog`,
  Welcome, legacy copy, etc.). Es el archivo más grande; edita con cuidado.
- `android/app/src/main/java/.../M3eActivity.kt` también tiene
  `idsJson()` y `isVideoPage()`/`readPageLinks()`.
- `android/app/src/main/java/.../UiEngine.kt`: wrapper JNI.
- `android/app/src/main/java/.../Platform.kt`, `Alarms.kt`, `Transfers.kt`,
  `BrowserActivity.kt`, `Restart.kt`, `Notify/Opener/Picker`: integración
  Android (permisos, notificaciones, servicio, intents, selector de carpetas,
  abrir/compartir archivos).
- `android/m3e/src/main/java/.../m3e/ui/`:
  - `MdmShell.kt`: top bar, nav bar flotante, rail landscape, FAB, `MdmNoticeBar`.
  - `MdmDownloadsScreen.kt`: lista, chips, búsqueda, orden, selección múltiple,
    `SelectionBar`, `DeleteDownloadsDialog`, `DownloadRow`, `DownloadPropertiesSheet` está en M3eActivity.
  - `MdmHomeScreen.kt`: Home (tarjeta descarga, contadores, stats).
  - `MdmOtherScreens.kt`: `MdmQueuesScreen`, `QueuePage`.
  - `MdmSettingsScreen.kt`: todas las secciones y diálogos de Settings.
  - `MdmCards.kt`, `MdmStrings.kt` (`MdmStrings.map`, `tr()`), `MdmTheme`.
- `android/app/src/main/java/.../M3eActivity.kt` usa `MdmStrings.load(tsv, rtl)`
  y el layout direction global en `setContent`.

Tests / CI:
- `.github/workflows/m3e.yml`: push a `m3e/**` + manual dispatch. Jobs:
  `M3E screenshots` (compila Kotlin + preview screenshots), `M3E bridge tests`
  (`cargo test -p mdm-app --features android-core --lib -- android:: edition::`
  + `add_checksum_tests`), y en manual `M3E debug APK (armeabi-v7a)` que sube
  el artifact `m3e-debug-apk-armv7`.
- `.github/workflows/android.yml`: core tests, APKs full/play, smoke
  emulador Android 14/16, phone screens, release build. Se lanza manual con
  `gh workflow run android.yml -R Spin0382/misterdownloadmanager --ref m3e/design`.
- `gh` debe llevar SIEMPRE `-R Spin0382/misterdownloadmanager` (el repo
  upstream da 403).
- `android/app/src/main/java/.../M3eActivity.kt` y `android/m3e/**` se compilan
  en el job de screenshots; los cambios Rust en `app.rs`/`android.rs` los
  comprueba `M3E bridge tests`.
- Para descargar APK de un run:
  `gh run download <id> -R Spin0382/misterdownloadmanager -n m3e-debug-apk-armv7 -D /tmp/apk`.
- El APK de debug de cada run tiene firma distinta: instala con
  `adb uninstall com.misterdownloadmanager.android.debug` antes de `adb install`
  (o `adb install -r` con el mismo run). `adb shell pm grant ... WRITE_EXTERNAL_STORAGE`
  ayuda en Android 10. El dispositivo de prueba es armv7; no construyas arm64
  para él.

## 4. Qué hacer (trabajo pendiente, en orden recomendado)

> **Nota (2027-01-01):** la mayoría de estos puntos ya están hechos; lo que sigue abierto está
> en [m3e-parity-gaps.md](m3e-parity-gaps.md). Se conserva la lista como histórico.

La lista detallada está en `docs/m3e-parity-gaps.md`. Prioridad sugerida:

1. **Terminar/verificar CI**: comprobar `Release build (unsigned)` del run
   `50683993572` o relanzar `android.yml`. Si falla por red/NDK, relanzar; si
   falla por código, arreglarlo.
2. **Completar Settings/Downloads básicos**:
   - “Save to” en Settings → Downloads debe ser un picker real de carpeta y
     reflejar el directorio actual (hoy es `InfoRow` fijo).
   - `AddLinkDialog`: añadir carpeta, categoría, checksum y opción “Add the
     page's files”; estudiar el flujo de duplicados (`duplicate_action` 0/1/2/3)
     en `remote_add`/UI.
   - `LoginsPage`: editar entradas existentes, no solo añadir/borrar.
   - Proxy: exponer `proxy_kind` HTTP/SOCKS; DNS: presets/validación de
     proveedor/servidores/DoT/DoH/NextDNS; valorar diálogos de prueba.
3. **Propiedades/progreso completo de descarga**:
   - Ampliar `query: ui_download` y `DownloadPropertiesSheet` con conexiones,
     segmentos, log de eventos, login/referer/User-Agent/headers propios,
     ruta directa/debrid, mover al terminar, etc. (mirar `crates/app/src/phone*.rs`
     y `crates/app/src/properties.rs` como fuente de verdad).
4. **Torrents**:
   - Precargar límites actuales en `TorrentShareDialog` (y permitir limpiarlos
     explícitamente), mapa de piezas, límites por torrent, ban de pares,
     renombrar componentes de carpeta, estado de trackers, elegir archivos antes
     de añadir, selector de `.torrent` en la app, watch folder.
5. **Vídeo/helpers**:
   - Mostrar `notice` de `VideoLookupAnswer`; playlist/episodios si aplica.
   - UI de estado/instalación/actualización de helpers (yt-dlp, gallery-dl,
     ffmpeg, 7-Zip); comprobar por qué el APK armv7 de prueba no lleva yt-dlp y
     si el flujo de vídeo debe instalar/descargar yt-dlp.
   - Gallery-dl.
6. **Link grabber/batch**:
   - Link grabber con paquetes/carpeta/cola/categoría/check links; usar el
     extractor del motor (`mdm_engine::page_links` / `crates/app/src/pagefiles.rs`)
     en vez de regex Kotlin si es posible; límites actuales (4 páginas/512 KB).
   - Batch con más opciones (cola/carpeta/categoría/listas/archivo) si se quiere
     paridad completa.
7. **Colas**:
   - Exponer `sync`/carpeta de sincronización, editar segundos del horario,
     aviso de permiso de alarmas exactas; probar cola programada con la app
     cerrada.
8. **i18n/RTL/acabado**:
   - Añadir textos nuevos a `i18n/*.tsv` o reutilizar claves existentes; pasar
     más etiquetas/diálogos por `tr()`; `contentDescription` traducidos; revisar
     contexto duplicado del mapa `source -> translation`; probar árabe/RTL,
     fuentes grandes y accesibilidad (la `SelectionBar` da bounds 0 en
     uiautomator).
   - Quitar o marcar como no aplicables las opciones de escritorio de General.
9. **Navegador/Android**:
   - Probar en dispositivo/BrowserActivity “Add to MDM”, capturas de descarga,
     “Video found → More qualities”, `.torrent` compartido y cola programada.
   - Pantalla de error de arranque de M3eActivity (`firstFrame()` vacío);
     valorar `Startup`/reintento.
10. **Tests**:
    - Ampliar `add_checksum_tests` o crear módulo para `refresh_address`,
      torrents, vídeo, categorías, cuentas, DNS/proxy, colas y i18n/RTL.
    - No hay tests instrumentados Compose; si se puede, añadir algunos o al
      menos previews con estados nuevos.

### Criterio de “hecho”

- Cambio compilando en CI (screenshots + bridge tests si toca Rust) y en
  `android.yml` cuando toque Android.
- Probado en el Redmi 9A armv7 si es UI/Android: instalar APK armv7, recorrer
  el flujo, mirar logcat (`adb logcat -d | grep -E " mdm |Rust panic|Fatal signal"`),
  y comprobar que no hay crash ni warning raro.
- No dejar textos nuevos sin decidir si van al catálogo i18n.
- Actualizar `docs/m3e-parity.md` y `docs/m3e-parity-gaps.md` con lo hecho y lo
  que quede.
- Commits pequeños con `chmod 644` y push a `m3e/design`; no commitear
  `.freepi/` ni `artifacts/`.

## 5. Comandos útiles

```bash
# Ver estado de runs
gh run list -R Spin0382/misterdownloadmanager --limit 5 --json databaseId,name,status,conclusion,headSha

# Lanzar build M3E (screenshots + bridge + APK armv7 en manual)
gh workflow run m3e.yml -R Spin0382/misterdownloadmanager --ref m3e/design

# Lanzar CI Android completa
gh workflow run android.yml -R Spin0382/misterdownloadmanager --ref m3e/design

# Logs de un job fallido (sin ANSI)
JOB=$(gh run view <run> -R Spin0382/misterdownloadmanager --json jobs --jq '.jobs[]|select(.name=="M3E screenshots")|.databaseId')
gh api --allow-escape-sequences repos/Spin0382/misterdownloadmanager/actions/jobs/$JOB/logs > /tmp/log.txt
python3 - <<'PY'
import re
s=open('/tmp/log.txt',errors='replace').read()
print(re.sub(r'\x1b\[[0-9;]*[A-Za-z]','',s)[-8000:])
PY

# Instalar APK armv7 en el Redmi
adb uninstall com.misterdownloadmanager.android.debug
adb install /tmp/apk/app-full-debug.apk
adb shell pm grant com.misterdownloadmanager.android.debug android.permission.WRITE_EXTERNAL_STORAGE
adb shell am start -n com.misterdownloadmanager.android.debug/com.misterdownloadmanager.android.M3eActivity
```

Dispositivo de prueba: `DAWSAICMVKAQGQS8` (Redmi 9A/M2006C3LG, Android 10,
armv7). Puede desconectarse; si no aparece en `adb devices`, pedir que lo
reconecten o trabajar con CI hasta que vuelva. `adb shell svc power stayon true`
ayuda mientras esté conectado y cargando.
