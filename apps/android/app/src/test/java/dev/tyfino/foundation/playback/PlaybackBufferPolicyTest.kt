package dev.tyfino.foundation.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackBufferPolicyTest {
    @Test
    fun automaticExactlyPreservesExistingLiveVodAndLowRamBehavior() {
        val bounded = PlaybackBufferPolicy(15_000, 30_000, 1_500, 3_000, 16 * 1024 * 1024)
        assertEquals(bounded, PlaybackBufferPolicy.resolve(PlaybackBufferMode.Automatic, true, false))
        assertEquals(bounded, PlaybackBufferPolicy.resolve(PlaybackBufferMode.Automatic, false, true))
        assertEquals(
            PlaybackBufferPolicy(30_000, 60_000, 2_000, 4_000),
            PlaybackBufferPolicy.resolve(PlaybackBufferMode.Automatic, false, false),
        )
    }

    @Test
    fun fastAndStableChangeOnlyStartupAndRecoveryThresholds() {
        for (live in listOf(false, true)) for (lowRam in listOf(false, true)) {
            val automatic = PlaybackBufferPolicy.resolve(PlaybackBufferMode.Automatic, live, lowRam)
            val fast = PlaybackBufferPolicy.resolve(PlaybackBufferMode.FastStart, live, lowRam)
            val stable = PlaybackBufferPolicy.resolve(PlaybackBufferMode.Stable, live, lowRam)
            assertTrue(fast.startMs < automatic.startMs)
            assertEquals(automatic, fast.copy(startMs = automatic.startMs))
            assertTrue(stable.startMs > automatic.startMs)
            assertTrue(stable.rebufferMs > automatic.rebufferMs)
            assertEquals(automatic, stable.copy(startMs = automatic.startMs, rebufferMs = automatic.rebufferMs))
        }
    }

    @Test
    fun lowMemoryHasSmallerTargetsForAnyContentAndDevice() {
        for (live in listOf(false, true)) for (lowRam in listOf(false, true)) {
            val policy = PlaybackBufferPolicy.resolve(PlaybackBufferMode.LowMemory, live, lowRam)
            val baseline = PlaybackBufferPolicy.resolve(PlaybackBufferMode.Automatic, live, lowRam)
            assertTrue(policy.minMs < baseline.minMs)
            assertTrue(policy.maxMs < baseline.maxMs)
            assertEquals(8 * 1024 * 1024, policy.targetBytes)
            assertEquals(false, policy.prioritizeTimeOverSize)
        }
    }

    @Test
    fun allModeCombinationsHaveValidMedia3ThresholdOrdering() {
        for (mode in PlaybackBufferMode.entries) for (live in listOf(false, true)) for (lowRam in listOf(false, true)) {
            val policy = PlaybackBufferPolicy.resolve(mode, live, lowRam)
            assertTrue(policy.startMs > 0 && policy.startMs <= policy.minMs)
            assertTrue(policy.rebufferMs > 0 && policy.rebufferMs <= policy.minMs)
            assertTrue(policy.minMs <= policy.maxMs)
            assertTrue(policy.targetBytes == null || policy.targetBytes > 0)
        }
    }

    @Test
    fun storageValuesRoundTripAndUnknownsFallBackToAutomatic() {
        for (mode in PlaybackBufferMode.entries) assertEquals(mode, PlaybackBufferMode.fromStorage(mode.storageValue))
        assertEquals(PlaybackBufferMode.Automatic, PlaybackBufferMode.fromStorage(null))
        assertEquals(PlaybackBufferMode.Automatic, PlaybackBufferMode.fromStorage("future-mode"))
    }
}
