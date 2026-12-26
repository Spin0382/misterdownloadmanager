package com.misterdownloadmanager.android.m3e.ui

import com.misterdownloadmanager.android.m3e.R
import java.util.Locale

/** Sizes, speeds and times in the interface's language, as the engine's own texts write them. */
internal object MdmFormat {
    private val locale: Locale
        get() = MdmStrings.locale

    fun bytes(bytes: Long): String {
        val l = locale
        if (bytes < 1024) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(l, "%.1f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(l, "%.1f MB", mb)
        return String.format(l, "%.1f GB", mb / 1024.0)
    }

    fun rate(bytesPerSecond: Long): String =
        if (bytesPerSecond <= 0) "0 B/s" else "${bytes(bytesPerSecond)}/s"

    /** A compact time left: "31 s", "2 min 14 s", "1 h 5 min". */
    fun left(seconds: Long): String =
        when {
            seconds >= 3600 -> "${seconds / 3600} h ${(seconds % 3600) / 60} min"
            seconds >= 60 -> "${seconds / 60} min ${seconds % 60} s"
            else -> "$seconds s"
        }
}

/** The file-type glyph for a download: archive, disc, APK, document, media, code... */
fun mdmFileTypeIcon(item: MdmDownload): Int {
    val name = item.name.substringBefore('?').substringBefore('#')
    val ext = name.substringAfterLast('.', "").lowercase()
    return when {
        item.kind == "torrent" || ext == "torrent" -> R.drawable.glyph_file_torrent
        ext in setOf("zip", "rar", "7z", "tar", "gz", "bz2", "xz", "tgz", "tbz2", "zst", "lz4") ->
            R.drawable.glyph_file_archive
        ext in setOf("iso", "img", "dmg", "vhd", "vmdk", "bin", "cue") -> R.drawable.glyph_file_disc
        ext in setOf("apk", "xapk", "apks", "aab", "apkm") -> R.drawable.glyph_file_apk
        ext in setOf("exe", "msi", "bat", "cmd", "com", "scr", "appimage", "deb", "rpm", "pkg") ->
            R.drawable.glyph_file_app
        ext == "pdf" -> R.drawable.glyph_file_pdf
        ext in setOf("doc", "docx", "odt", "rtf", "txt", "md", "tex", "log") -> R.drawable.glyph_file_doc
        ext in setOf("xls", "xlsx", "ods", "csv", "tsv") -> R.drawable.glyph_file_sheet
        ext in setOf("ppt", "pptx", "odp", "key") -> R.drawable.glyph_file_slide
        ext in setOf("mp3", "wav", "flac", "ogg", "oga", "m4a", "aac", "opus", "wma", "aiff", "mid", "midi") ->
            R.drawable.glyph_file_music
        ext in setOf("jpg", "jpeg", "png", "gif", "webp", "bmp", "svg", "heic", "heif", "avif", "tif", "tiff", "ico", "psd") ->
            R.drawable.glyph_file_image
        ext in setOf("mp4", "mkv", "avi", "mov", "webm", "flv", "wmv", "m4v", "ts", "3gp", "mpg", "mpeg", "ogv", "m2ts") ||
            item.kind == "video" -> R.drawable.glyph_video
        ext in setOf("js", "mjs", "cjs", "ts", "tsx", "jsx", "kt", "kts", "java", "py", "rs", "c", "h", "cpp", "hpp", "cc", "cs", "go", "rb", "php", "html", "htm", "css", "scss", "json", "xml", "yaml", "yml", "toml", "sql", "sh", "bash", "zsh", "ps1", "lua", "swift", "dart", "vue", "svelte") ->
            R.drawable.glyph_file_code
        ext in setOf("ttf", "otf", "woff", "woff2", "eot") -> R.drawable.glyph_file_font
        ext in setOf("epub", "mobi", "azw", "azw3", "fb2", "djvu", "cbr", "cbz") -> R.drawable.glyph_file_book
        else -> R.drawable.glyph_file
    }
}
