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
    @Volatile private var started = false

    @Synchronized
    private fun ensureLoaded() {
        if (!loaded) {
            System.loadLibrary("mdm")
            loaded = true
        }
    }

    @Synchronized
    fun start(context: Context): Boolean {
        ensureLoaded()
        if (started) return true
        started = nativeStart(context, Platform) != 0
        return started
    }

    @Synchronized
    fun stop() {
        if (!loaded || !started) return
        started = false
        runCatching { nativeStop() }
    }

    /** The engine runs in this process (with the screen or detached). */
    val running: Boolean get() = loaded && started

    /** The screen is open over the engine (again): it is no longer running detached. */
    fun attached() {
        if (!running) return
        runCatching { nativeAttached() }
    }

    /** The screen is destroyed while downloads run: the engine keeps ticking without it. */
    fun detached() {
        if (!running) return
        runCatching { nativeDetached() }
    }

    /** The screen goes to the background: a pending Undo goes for good and the list is saved. */
    fun leaving() {
        if (!running) return
        runCatching { nativeLeaving() }
    }

    /** A queue a due notice tapped starts on the next engine tick. */
    fun startQueue(name: String) {
        if (!running) return
        runCatching { nativeStartQueue(name) }
    }

    /** A shared `.torrent` copied into the cache is added at once. */
    fun addTorrent(path: String) {
        if (!running) return
        runCatching { nativeAddTorrent(path) }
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

    private external fun nativeDetached()

    private external fun nativeAttached()

    private external fun nativeLeaving()

    private external fun nativeStartQueue(name: String)

    private external fun nativeAddTorrent(path: String)

    private external fun nativeAsk(json: String): String
}
