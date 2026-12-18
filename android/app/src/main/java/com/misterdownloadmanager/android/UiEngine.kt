package com.misterdownloadmanager.android

import android.content.Context

/**
 * The Rust engine behind the Compose UI (crates/android/src/lib.rs `UiEngine.native*`, running
 * `mdm_app::android::run_ui_engine`): started once per process from [M3eActivity], with MDM's
 * platform [Platform] as its host. [ask] sends one JSON command (the automation API's shapes,
 * local) and returns its one-line JSON answer; [stop] saves and ends it.
 */
object UiEngine {
    @Volatile private var loaded = false

    @Synchronized
    private fun ensureLoaded() {
        if (!loaded) {
            System.loadLibrary("mdm")
            loaded = true
        }
    }

    fun start(context: Context): Boolean {
        ensureLoaded()
        return nativeStart(context, Platform) != 0
    }

    fun stop() {
        if (!loaded) return
        runCatching { nativeStop() }
    }

    fun ask(json: String): String =
        try {
            if (!loaded) """{"error":"the engine isn't running","code":"engine-off"}"""
            else nativeAsk(json)
        } catch (t: Throwable) {
            """{"error":"the engine didn't answer: ${t.message}","code":"engine-error"}"""
        }

    private external fun nativeStart(context: Context, platform: Any): Int

    private external fun nativeStop()

    private external fun nativeAsk(json: String): String
}
