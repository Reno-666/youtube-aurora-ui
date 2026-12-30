package com.reno666.youtubeaurora

import com.reno666.youtubeaurora.data.remote.YouTubeUrlUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuroraCoreTest {

    @Test
    fun extractVideoId_handlesAllYouTubeUrlFormats() {
        assertEquals("jfKfPfyJRdk", YouTubeUrlUtils.extractVideoId("https://www.youtube.com/watch?v=jfKfPfyJRdk"))
        assertEquals("jfKfPfyJRdk", YouTubeUrlUtils.extractVideoId("https://youtu.be/jfKfPfyJRdk?si=abc"))
        assertEquals("O2ATHtx7-sY", YouTubeUrlUtils.extractVideoId("https://www.youtube.com/shorts/O2ATHtx7-sY"))
        assertEquals("x8VYWazR5mE", YouTubeUrlUtils.extractVideoId("https://www.youtube.com/live/x8VYWazR5mE?feature=share"))
        assertEquals("MmB9b5njVbA", YouTubeUrlUtils.extractVideoId("MmB9b5njVbA"))
        assertNull(YouTubeUrlUtils.extractVideoId("minecraft sinh ton 1.21"))
    }

    @Test
    fun isDirectMediaStreamUrl_detectsHttpsStreamsOnly() {
        assertTrue(YouTubeUrlUtils.isDirectMediaStreamUrl("https://storage.googleapis.com/demo/video.mp4"))
        assertTrue(YouTubeUrlUtils.isDirectMediaStreamUrl("https://cdn.example.com/live/master.m3u8"))
        assertTrue(YouTubeUrlUtils.isDirectMediaStreamUrl("https://cdn.example.com/vod/manifest.mpd"))
        assertFalse(YouTubeUrlUtils.isDirectMediaStreamUrl("http://insecure.example.com/video.mp4"))
        assertFalse(YouTubeUrlUtils.isDirectMediaStreamUrl("https://www.youtube.com/watch?v=jfKfPfyJRdk"))
    }

    @Test
    fun parseIso8601Duration_formatsCleanly() {
        val (text1, sec1) = YouTubeUrlUtils.parseIso8601Duration("PT24M12S")
        assertEquals("24:12", text1)
        assertEquals(1452L, sec1)

        val (text2, sec2) = YouTubeUrlUtils.parseIso8601Duration("PT1H02M05S")
        assertEquals("1:02:05", text2)
        assertEquals(3725L, sec2)
    }

    @Test
    fun parseDurationTextToSeconds_parsesMmSsAndHhMmSs() {
        assertEquals(31L, YouTubeUrlUtils.parseDurationTextToSeconds("0:31"))
        assertEquals(1452L, YouTubeUrlUtils.parseDurationTextToSeconds("24:12"))
        assertEquals(3665L, YouTubeUrlUtils.parseDurationTextToSeconds("1:01:05"))
    }
}
