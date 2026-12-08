@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.playback

import androidx.media3.exoplayer.ExoPlayer

/** Immutable local-only snapshot. No URI, title, account, raw metadata or exception is retained. */
internal data class PlaybackHealthSnapshot(
    val resolution: Pair<Int, Int>?,
    val nominalFrameRate: Float?,
    val declaredVideoBitrate: Int?,
    val videoCodec: String?,
    val audioCodec: String?,
    val bufferedMillis: Long?,
    val droppedVideoBuffers: Int?,
    val timing: PlaybackHealthTimingSnapshot,
) {
    companion object {
        /** Read once on the player's application thread, only at explicit user request. */
        fun capture(player: ExoPlayer, timing: PlaybackHealthTimingSnapshot = PlaybackHealthTimingSnapshot()): PlaybackHealthSnapshot {
            val video = player.videoFormat
            val audio = player.audioFormat
            val counters = player.videoDecoderCounters
            counters?.ensureUpdated()
            return normalize(
                width = video?.width,
                height = video?.height,
                frameRate = video?.frameRate,
                videoBitrate = video?.averageBitrate,
                videoMime = video?.sampleMimeType,
                audioMime = audio?.sampleMimeType,
                bufferedMillis = player.totalBufferedDuration,
                droppedBuffers = counters?.droppedBufferCount,
                timing = timing,
            )
        }

        fun normalize(
            width: Int? = null,
            height: Int? = null,
            frameRate: Float? = null,
            videoBitrate: Int? = null,
            videoMime: String? = null,
            audioMime: String? = null,
            bufferedMillis: Long? = null,
            droppedBuffers: Int? = null,
            timing: PlaybackHealthTimingSnapshot = PlaybackHealthTimingSnapshot(),
        ): PlaybackHealthSnapshot = PlaybackHealthSnapshot(
            resolution = if (width != null && height != null && width > 0 && height > 0) width to height else null,
            nominalFrameRate = frameRate?.takeIf { it.isFinite() && it > 0f },
            declaredVideoBitrate = videoBitrate?.takeIf { it > 0 },
            videoCodec = when (videoMime) {
                "video/avc" -> "H.264 / AVC"
                "video/hevc" -> "H.265 / HEVC"
                "video/av01" -> "AV1"
                "video/x-vnd.on2.vp9" -> "VP9"
                "video/x-vnd.on2.vp8" -> "VP8"
                "video/mpeg2" -> "MPEG-2"
                "video/mp4v-es" -> "MPEG-4"
                "video/dolby-vision" -> "Dolby Vision"
                else -> null
            },
            audioCodec = when (audioMime) {
                "audio/mp4a-latm" -> "AAC"
                "audio/mpeg" -> "MP3"
                "audio/ac3" -> "AC-3"
                "audio/eac3", "audio/eac3-joc" -> "E-AC-3"
                "audio/opus" -> "Opus"
                "audio/vorbis" -> "Vorbis"
                "audio/flac" -> "FLAC"
                "audio/raw" -> "PCM"
                "audio/vnd.dts", "audio/vnd.dts.hd" -> "DTS"
                else -> null
            },
            bufferedMillis = bufferedMillis?.takeIf { it >= 0 },
            droppedVideoBuffers = droppedBuffers?.takeIf { it >= 0 },
            timing = timing,
        )
    }
}
