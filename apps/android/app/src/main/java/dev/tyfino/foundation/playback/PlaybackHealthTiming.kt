package dev.tyfino.foundation.playback

/** Elapsed monotonic time for one player instance; no identifiers or history. */
internal data class PlaybackHealthTimingSnapshot(
    val preparationMillis: Long? = null,
    val rebufferCount: Int? = null,
    val rebufferMillis: Long? = null,
)

/** Constant-size, application-thread-only accounting. A buffering interval counts only
 * after actual playback has begun and while playback intent remains unsuppressed.
 * This includes buffering after a seek; it does not diagnose the cause. */
internal class PlaybackHealthTiming(private val createdAtMillis: Long) {
    private var preparationMillis: Long? = null
    private var hasPlayed = false
    private var bufferingSince: Long? = null
    private var count = 0
    private var completedMillis = 0L

    fun firstReady(nowMillis: Long) {
        if (preparationMillis == null) {
            preparationMillis = (nowMillis - createdAtMillis).coerceAtLeast(0L)
        }
    }

    fun observe(nowMillis: Long, playing: Boolean, buffering: Boolean, playIntent: Boolean) {
        if (playing) hasPlayed = true
        if (hasPlayed && buffering && playIntent) {
            if (bufferingSince == null) {
                bufferingSince = nowMillis
                if (count < Int.MAX_VALUE) count++
            }
        } else {
            bufferingSince?.let {
                completedMillis += (nowMillis - it).coerceAtLeast(0L)
            }
            bufferingSince = null
        }
    }

    fun snapshot(nowMillis: Long): PlaybackHealthTimingSnapshot =
        PlaybackHealthTimingSnapshot(
            preparationMillis = preparationMillis,
            rebufferCount = count.takeIf { hasPlayed },
            rebufferMillis = (completedMillis +
                (bufferingSince?.let { (nowMillis - it).coerceAtLeast(0L) } ?: 0L))
                .takeIf { hasPlayed },
        )
}
