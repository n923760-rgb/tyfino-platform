package dev.tyfino.foundation.playback

/** Stable local preference IDs. Unknown values always use the existing default policy. */
internal enum class PlaybackBufferMode(val storageValue: String) {
    Automatic("automatic"),
    FastStart("fast_start"),
    Stable("stable"),
    LowMemory("low_memory");

    companion object {
        fun fromStorage(value: String?): PlaybackBufferMode =
            entries.firstOrNull { it.storageValue == value } ?: Automatic
    }
}

internal data class PlaybackBufferPolicy(
    val minMs: Int,
    val maxMs: Int,
    val startMs: Int,
    val rebufferMs: Int,
    val targetBytes: Int? = null,
    val prioritizeTimeOverSize: Boolean? = null,
) {
    companion object {
        private const val MIB = 1024 * 1024

        fun resolve(mode: PlaybackBufferMode, live: Boolean, lowRam: Boolean): PlaybackBufferPolicy {
            val bounded = live || lowRam
            // Automatic retains precisely the pre-Flow buffer settings and Media3 defaults.
            val automatic = if (bounded) {
                PlaybackBufferPolicy(15_000, 30_000, 1_500, 3_000, 16 * MIB)
            } else {
                PlaybackBufferPolicy(30_000, 60_000, 2_000, 4_000)
            }
            return when (mode) {
                PlaybackBufferMode.Automatic -> automatic
                PlaybackBufferMode.FastStart -> automatic.copy(startMs = 1_000)
                PlaybackBufferMode.Stable -> automatic.copy(
                    startMs = if (bounded) 2_500 else 3_500,
                    rebufferMs = if (bounded) 4_500 else 6_000,
                )
                PlaybackBufferMode.LowMemory -> PlaybackBufferPolicy(
                    minMs = 8_000,
                    maxMs = 16_000,
                    startMs = 1_500,
                    rebufferMs = 3_000,
                    targetBytes = 8 * MIB,
                    prioritizeTimeOverSize = false,
                )
            }
        }
    }
}
