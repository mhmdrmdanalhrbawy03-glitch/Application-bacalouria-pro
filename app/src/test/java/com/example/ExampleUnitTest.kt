package com.example

import com.example.data.AcademyPresets
import com.example.data.InAppDownloadManager
import com.example.data.VideoSourceType
import com.example.data.VideoUrlHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun formatBytes_formatsKbAndMb() {
        assertEquals("0 KB", InAppDownloadManager.formatBytes(0L))
        assertEquals("512 KB", InAppDownloadManager.formatBytes(512L * 1024L))
        assertEquals("2.5 MB", InAppDownloadManager.formatBytes((2.5 * 1024.0 * 1024.0).toLong()))
    }

    @Test
    fun sanitizeFileName_addsFallbackExtensionWhenMissing() {
        val result = InAppDownloadManager.sanitizeFileName("Calculus Summary", "pdf")
        assertTrue(result.endsWith(".pdf"))
    }

    @Test
    fun generateVoucherCode_matchesFirestoreRuleRegex() {
        val regex = Regex("^[A-Z0-9_\\-]{4,32}$")
        repeat(10) {
            val code = AcademyPresets.generateVoucherCode("MNR")
            assertTrue("Expected valid code format for $code", regex.matches(code))
        }
    }

    @Test
    fun videoUrlHelper_detectsDirectMp4Stream() {
        val resolved = VideoUrlHelper.resolve("https://cdn.example.com/lessons/intro.mp4?token=abc")
        assertEquals(VideoSourceType.DIRECT_STREAM, resolved.type)
    }

    @Test
    fun videoUrlHelper_convertsYouTubeWatchToEmbed() {
        val resolved = VideoUrlHelper.resolve("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
        assertEquals(VideoSourceType.YOUTUBE_EMBED, resolved.type)
        assertTrue(resolved.playableUrl.contains("/embed/dQw4w9WgXcQ"))
    }
}
