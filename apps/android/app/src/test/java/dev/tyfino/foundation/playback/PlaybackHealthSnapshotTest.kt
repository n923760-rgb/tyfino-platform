package dev.tyfino.foundation.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlaybackHealthSnapshotTest {
    @Test
    fun knownValuesAndZeroCountersAreRetained() {
        val snapshot = PlaybackHealthSnapshot.normalize(
            width = 1920, height = 1080, frameRate = 29.97f, videoBitrate = 4_000_000,
            videoMime = "video/avc", audioMime = "audio/mp4a-latm", bufferedMillis = 0, droppedBuffers = 0,
        )
        assertEquals(1920 to 1080, snapshot.resolution)
        assertEquals(29.97f, requireNotNull(snapshot.nominalFrameRate), 0f)
        assertEquals(4_000_000, snapshot.declaredVideoBitrate)
        assertEquals("H.264 / AVC", snapshot.videoCodec)
        assertEquals("AAC", snapshot.audioCodec)
        assertEquals(0L, snapshot.bufferedMillis)
        assertEquals(0, snapshot.droppedVideoBuffers)
    }

    @Test
    fun unavailableValuesAndUntrustedCodecMetadataAreNeverPublished() {
        val snapshot = PlaybackHealthSnapshot.normalize(
            width = 1920, height = -1, frameRate = Float.NaN, videoBitrate = -1,
            videoMime = "video/unknown; secret=fixture", audioMime = "unexpected-provider-value",
            bufferedMillis = -1, droppedBuffers = -1,
        )
        assertEquals(PlaybackHealthSnapshot.normalize(), snapshot)
        assertNull(PlaybackHealthSnapshot.normalize(frameRate = Float.POSITIVE_INFINITY).nominalFrameRate)
    }
}
