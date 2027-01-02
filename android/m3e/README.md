# MDM's Material 3 Expressive phone UI

MDM's phone UI in Jetpack Compose with Material 3 **1.5.0** (Compose BOM `2026.11.01`),
Material 3 Expressive's components and shapes (including the layered shape backdrops), and
Google Sans Flex (fetched and SHA-256-checked by the module's Gradle build, not kept in the
tree as a binary). It runs on MDM 0.6.1's engine and is the app's launcher: the app icon,
shared links, web pages, magnets and `.torrent` files open `M3eActivity`; the egui
`MainActivity` is still built in the same APK for `Restart` and the Android smoke test
(android/README.md).

- `:m3e` is a Compose **library** module (`android/m3e`): MDM's palette as a Material 3 scheme
  (from `crates/app/src/phonekit.rs`'s `LIGHT`/`DARK`, with AMOLED black), Google Sans Flex
  typography, the M3E shape scale, the layered shape backdrop, the navigation shell and the
  Home, Downloads, Queues, Settings and Welcome screens.
- `android/app/.../UiEngine.kt` (`crates/android/src/lib.rs` `UiEngine.native*`,
  `crates/app/src/android.rs::run_ui_engine`) runs the real Rust engine without an egui window,
  ticking it on a thread of its own; `M3eActivity` polls its JSON list answer (the automation
  API's shapes) and sends commands back (`add`, `pause`, `start`, `remove`, queues, settings,
  torrents, video, link grabber, batch, categories, accounts, checksum, extraction).
- The Android integration follows 0.6.1: the persistent notification while the app is open
  (`Transfers.showPersistent`), the browser's bottom bar and download/video handoffs returning
  to M3E, alarms and the `.DownloadLink` alias.
- `android/app/src/screenshotTest/kotlin/` — the `@PreviewTest` screens the dedicated workflow
  renders (light, dark and AMOLED, large font, Spanish, Arabic/RTL and the main settings pages).

## Running it on a phone

Build the debug APK as usual (`assembleFullDebug`); the launcher icon opens M3E. The egui
activity can still be started explicitly:

```sh
adb shell am start -n com.misterdownloadmanager.android.debug/com.misterdownloadmanager.android.MainActivity
```

The engine starts when `M3eActivity` opens and stays alive while downloads or queues need it,
saving the list when it stops.

## Rendering the screens

`.github/workflows/m3e.yml` runs AGP's Compose Preview screenshot test suite on the JVM
(Layoutlib, no emulator): it renders every `@PreviewTest` to a PNG and uploads them as the
`m3e-screens` artifact. A push to a design branch (any `m3e/**` branch) runs it; the branch
saves its own Gradle cache after the first run, so later pushes skip the downloads. The suite
lives in `:app` because a library module's screenshot render classpath lacks the linked R.jar
ComposeView needs. Locally (with Android SDK platform 37.1 and Gradle 9.9.4):

```sh
gradle -p android :app:updateFullDebugScreenshotTestDefaultTestSuite -Pmdm.skipCargo=true -Pmdm.abis=x86_64
# compare against the references:
gradle -p android :app:testFullDebugScreenshotTestDefaultTestSuite -Pmdm.skipCargo=true -Pmdm.abis=x86_64
```

The screenshots land in `android/app/src/screenshotTestDefaultFullDebug/reference/`.
