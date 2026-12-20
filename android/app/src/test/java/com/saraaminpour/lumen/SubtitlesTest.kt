package com.saraaminpour.lumen

import com.saraaminpour.lumen.cast.Subtitles
import org.junit.Assert.assertEquals
import org.junit.Test

/** Subtitle files picked on the phone go with the right video. */
class SubtitlesTest {
    @Test fun pairsByName() {
        val videos = listOf("Day 1.mp4", "Day 2.mkv")
        val subs = listOf("Day 2.srt", "Day 1.en.srt", "Day 1.fa.srt", "random.srt")
        assertEquals(mapOf(1 to listOf(0), 0 to listOf(1, 2, 3)), Subtitles.pair(videos, subs))
    }

    @Test fun oneVideoTakesEverything() {
        assertEquals(mapOf(0 to listOf(0, 1)), Subtitles.pair(listOf("1000000136.mp4"), listOf("movie.srt", "x.ass")))
    }

    @Test fun languageFromName() {
        assertEquals("fa", Subtitles.language("Movie.2019.fa.srt"))
        assertEquals("eng", Subtitles.language("Movie.eng.srt"))
        assertEquals("", Subtitles.language("Movie.HDTV.srt"))
        assertEquals("", Subtitles.language("Movie.srt"))
    }
}
