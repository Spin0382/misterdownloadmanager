# MDM's Material 3 Expressive prototype

The phone UI's next look, in Jetpack Compose with Material 3 **1.5.0** (Compose BOM
`2026.11.01`), Material 3 Expressive's components and shapes, and Google Sans Flex (fetched and
SHA-256-checked by the module's Gradle build, not kept in the tree as a binary). It is a
prototype beside the shipped app: `:app` still launches the Rust + egui `MainActivity`; the
prototype is a second activity in the same APK, `M3eActivity`.

- `:m3e` is a Compose **library** module (`android/m3e`): MDM's palette as a Material 3 scheme
  (from `crates/app/src/phonekit.rs`'s `LIGHT`/`DARK`), Google Sans Flex typography, the M3E
  shape scale, the navigation shell and the stateless Home, Downloads, Queues and placeholder
  screens.
- `android/app/.../UiEngine.kt` (`crates/android/src/lib.rs` `UiEngine.native*`,
  `crates/app/src/android.rs::run_ui_engine`) runs the real Rust engine without an egui window,
  ticking it on a thread of its own; `M3eActivity` polls its JSON list answer (the automation
  API's shapes) and sends commands back (`add`, `pause`, `start`, `remove`, queues).
- `android/app/src/screenshotTest/kotlin/` — the `@PreviewTest` screens the dedicated workflow
  renders.

## Running it on a phone

Build the debug APK as usual (`assembleFullDebug`) and start the prototype explicitly:

```sh
adb shell am start -n com.misterdownloadmanager.android.debug/com.misterdownloadmanager.android.M3eActivity
```

The engine starts when `M3eActivity` opens and stops (saving the list) when the activity is
destroyed. The app's launcher is still `MainActivity` (egui).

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
