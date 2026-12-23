package dev.tyfino.foundation.ui.screen

import androidx.media3.common.PlaybackException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LiveRetryPolicyTest {
    @Test
    fun transientLiveErrorsHaveThreeBoundedDelays() {
        for (error in listOf(
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW,
        )) {
            assertEquals(1_000L, liveRetryDelayMillis(error, 0))
            assertEquals(2_000L, liveRetryDelayMillis(error, 1))
            assertEquals(4_000L, liveRetryDelayMillis(error, 2))
            assertNull(liveRetryDelayMillis(error, 3))
            assertNull(liveRetryDelayMillis(error, 100))
        }
    }

    @Test
    fun decoderAndAccessFailuresDoNotRetry() {
        assertNull(liveRetryDelayMillis(PlaybackException.ERROR_CODE_DECODER_INIT_FAILED, 0))
        assertNull(liveRetryDelayMillis(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS, 0))
    }

    @Test
    fun briefRecoveriesDoNotReplenishAttempts() {
        val budget = LiveRetryBudget()
        val error = PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT
        assertEquals(1_000L, budget.schedule(error, 0L))
        budget.onPlayingChanged(true, 1_000L)
        assertEquals(2_000L, budget.schedule(error, 30_999L))
        budget.onPlayingChanged(true, 33_000L)
        budget.onPlayingChanged(false, 55_000L)
        budget.onPlayingChanged(true, 56_000L)
        assertEquals(4_000L, budget.schedule(error, 68_000L))
        assertNull(budget.schedule(error, 72_000L))
    }

    @Test
    fun stablePlaybackReplenishesTheBudgetWithEitherEventOrder() {
        val error = PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED
        for (stopArrivesFirst in listOf(false, true)) {
            val budget = LiveRetryBudget()
            assertEquals(1_000L, budget.schedule(error, 0L))
            assertEquals(2_000L, budget.schedule(error, 1_000L))
            assertEquals(4_000L, budget.schedule(error, 3_000L))
            budget.onPlayingChanged(true, 7_000L)
            if (stopArrivesFirst) budget.onPlayingChanged(false, 37_000L)
            assertEquals(1_000L, budget.schedule(error, 37_000L))
            budget.onPlayingChanged(false, 37_000L)
            assertEquals(2_000L, budget.schedule(error, 38_000L))
        }
    }
}
