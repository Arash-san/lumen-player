package com.saraaminpour.lumen.cast

import android.content.Context
import android.net.Uri
import com.saraaminpour.lumen.data.Library
import java.util.Locale

/** Subtitle files picked on the phone: telling them apart from videos, and matching them to a video. */
object Subtitles {
    private val EXT = setOf("srt", "ass", "ssa", "vtt", "sub", "smi", "sami", "ttml", "dfxp", "sup", "idx", "txt")
    private val MIME_HINTS = listOf("subrip", "x-ssa", "x-ass", "vtt", "ttml", "sami", "x-microdvd", "pgs")
    private val LANG3 = setOf(
        "eng", "per", "fas", "ara", "spa", "fre", "fra", "ger", "deu", "ita", "jpn", "kor", "chi", "zho", "rus",
        "tur", "por", "hin", "urd", "dut", "nld", "swe", "pol", "ukr", "heb", "kur", "pus", "aze",
    )
    private val LANG2 = Locale.getISOLanguages().toSet()

    /** Mime type for serving a subtitle file; players look at the content anyway. */
    fun mime(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "srt" -> "application/x-subrip"
        "ass", "ssa" -> "text/x-ssa"
        "vtt" -> "text/vtt"
        "sup" -> "application/octet-stream"
        else -> "text/plain"
    }

    fun isSubtitle(ctx: Context, uri: Uri): Boolean {
        val name = Library.displayName(ctx, uri) ?: uri.lastPathSegment ?: ""
        if (name.substringAfterLast('.', "").lowercase() in EXT) return true
        val type = runCatching { ctx.contentResolver.getType(uri) }.getOrNull()?.lowercase() ?: return false
        return MIME_HINTS.any { type.contains(it) }
    }

    /** "Movie.2019.fa.srt" -> "fa"; empty when the name does not say. */
    fun language(name: String): String {
        val parts = name.lowercase().split('.', '_', '-', ' ')
        if (parts.size < 3) return ""
        val tag = parts[parts.size - 2]
        return if ((tag.length == 2 && tag in LANG2) || (tag.length == 3 && tag in LANG3)) tag else ""
    }

    /** What to call a subtitle on the TV: its file name without the extension. */
    fun title(name: String): String = name.substringBeforeLast('.').ifEmpty { "Subtitles" }

    /**
     * Which video each subtitle file belongs to, by file name ("Trip.mp4" takes "Trip.srt" and "Trip.en.srt").
     * A subtitle that matches no name goes with the first video: with one video, that is always right.
     * Returns, per video index, the subtitles for it.
     */
    fun pair(videoNames: List<String>, subNames: List<String>): Map<Int, List<Int>> {
        if (videoNames.isEmpty()) return emptyMap()
        val bases = videoNames.map { it.substringBeforeLast('.').lowercase() }
        val out = mutableMapOf<Int, MutableList<Int>>()
        subNames.forEachIndexed { si, sn ->
            val sb = sn.substringBeforeLast('.').lowercase()
            val vi = bases.indices.filter { bases[it].isNotEmpty() && (sb == bases[it] || sb.startsWith(bases[it] + ".") || sb.startsWith(bases[it] + "_")) }
                .maxByOrNull { bases[it].length } ?: 0
            out.getOrPut(vi) { mutableListOf() } += si
        }
        return out
    }
}
