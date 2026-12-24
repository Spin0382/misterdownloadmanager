package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The engine's current language catalog, for the Compose screens' texts. */
object MdmStrings {
    var map by mutableStateOf<Map<String, String>>(emptyMap())
    var rtl by mutableStateOf(false)
    var locale: java.util.Locale = java.util.Locale.getDefault()

    fun load(tsv: String, rtlNow: Boolean, lang: String = "") {
        val code = lang.trim()
        locale =
            if (code.isEmpty()) {
                java.util.Locale.getDefault()
            } else {
                runCatching { java.util.Locale.forLanguageTag(code.replace('_', '-')) }
                    .getOrNull()
                    ?.takeIf { it.language.isNotBlank() }
                    ?: java.util.Locale.getDefault()
            }
        val next = HashMap<String, String>()
        for (raw in tsv.lineSequence()) {
            val line = raw.trimEnd('\r')
            if (line.isBlank() || line.startsWith("#")) continue
            val parts = line.split('\t')
            if (parts.size >= 3) {
                val source = parts[1]
                val text = parts.subList(2, parts.size).joinToString("\t")
                if (source.isBlank() || text.isBlank()) continue
                // A plural row holds "singular|plural" for both the source and the text:
                // register each form so tr() finds the right one from the source it is given.
                if (parts[0] == "@plural") {
                    val sources = source.split('|')
                    val texts = text.split('|')
                    if (sources.size == texts.size && sources.size > 1) {
                        for (i in sources.indices) {
                            if (sources[i].isNotBlank() && texts[i].isNotBlank()) {
                                next[sources[i]] = texts[i]
                            }
                        }
                        continue
                    }
                }
                next[source] = text
            }
        }
        map = next
        rtl = rtlNow
    }
}

@Composable
fun tr(source: String): String = MdmStrings.map[source] ?: source
