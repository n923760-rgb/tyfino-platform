package dev.tyfino.foundation.ui.screen

import android.os.SystemClock
import androidx.media3.common.PlaybackException

private val LIVE_RETRY_DELAYS_MILLIS = longArrayOf(1_000L, 2_000L, 4_000L)
private const val LIVE_STABLE_PLAYBACK_MILLIS = 30_000L

internal fun liveRetryDelayMillis(errorCode: Int, attemptsMade: Int): Long? {
    if (errorCode != PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED &&
        errorCode != PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT &&
        errorCode != PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW
    ) return null
    return LIVE_RETRY_DELAYS_MILLIS.getOrNull(attemptsMade)
}

internal class LiveRetryBudget {
    private var attemptsMade = 0
    private var playingSinceMillis: Long? = null

    fun onPlayingChanged(isPlaying: Boolean, nowMillis: Long = SystemClock.elapsedRealtime()) {
        if (isPlaying) {
            if (playingSinceMillis == null) playingSinceMillis = nowMillis
        } else {
            finishPlayingInterval(nowMillis)
        }
    }

    fun schedule(errorCode: Int, nowMillis: Long = SystemClock.elapsedRealtime()): Long? {
        finishPlayingInterval(nowMillis)
        val delayMillis = liveRetryDelayMillis(errorCode, attemptsMade) ?: return null
        attemptsMade++
        return delayMillis
    }

    private fun finishPlayingInterval(nowMillis: Long) {
        val since = playingSinceMillis ?: return
        playingSinceMillis = null
        if (nowMillis - since >= LIVE_STABLE_PLAYBACK_MILLIS) attemptsMade = 0
    }
}
