package com.misterdownloadmanager.android.m3e.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** The engine's current language catalog, for the Compose screens' texts. */
object MdmStrings {
    var map by mutableStateOf<Map<String, String>>(emptyMap())
    var rtl by mutableStateOf(false)

    fun load(tsv: String, rtlNow: Boolean) {
        val next = HashMap<String, String>()
        for (line in tsv.lineSequence()) {
            if (line.isBlank() || line.startsWith("#")) continue
            val parts = line.split('\t')
            if (parts.size >= 3) {
                val source = parts[1]
                val text = parts.subList(2, parts.size).joinToString("\t")
                if (source.isNotBlank() && text.isNotBlank()) next[source] = text
            }
        }
        map = next
        rtl = rtlNow
    }
}

@Composable
fun tr(source: String): String = MdmStrings.map[source] ?: source
