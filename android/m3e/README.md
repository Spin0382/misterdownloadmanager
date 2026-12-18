# MDM's Material 3 Expressive prototype

The phone UI's next look, in Jetpack Compose with Material 3 **1.5.0** (Compose BOM
`2026.11.01`), Material 3 Expressive's components and shapes, and Google Sans Flex (fetched and
SHA-256-checked by the module's Gradle build, not kept in the tree as a binary). It is a
prototype beside the shipped app: `:app` (Rust + egui in a GameActivity) is untouched and still
what an APK ships.

- `src/main/java/.../theme/` — MDM's palette as a Material 3 scheme (from
  `crates/app/src/phonekit.rs`'s `LIGHT`/`DARK`), Google Sans Flex typography and the M3E shape
  scale.
- `src/main/java/.../ui/` — the Home dashboard (`MdmHomeScreen`) and the Downloads list
  (`MdmDownloadsScreen`), both stateless so previews render them.
- `src/screenshotTest/kotlin/` — the `@PreviewTest` screens the dedicated workflow renders.

## Rendering the screens

`.github/workflows/m3e.yml` runs AGP's Compose Preview screenshot test suite on the JVM
(Layoutlib, no emulator): it renders every `@PreviewTest` to a PNG and uploads them as the
`m3e-screens` artifact. Locally (with Android SDK platform 37.1 and Gradle 9.9.4):

```sh
gradle -p android :m3e:updateScreenshotTestDefaultDebugTestSuite
# compare against the committed references:
gradle -p android :m3e:testScreenshotTestDefaultDebugTestSuite
```

The screenshots land in `src/screenshotTestDefaultDebug/reference/`. `gradle -p android
:m3e:assembleDebug` builds an APK (`build/outputs/apk/debug/m3e-debug.apk`) to try them on a
phone.
