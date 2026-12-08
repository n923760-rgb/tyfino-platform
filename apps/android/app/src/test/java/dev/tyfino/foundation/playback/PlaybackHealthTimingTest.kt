package dev.tyfino.foundation.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackHealthTimingTest {
    @Test
    fun initialLoadingAndPausedPreparationAreNotRebuffering() {
        val timing = PlaybackHealthTiming(100)
        timing.observe(110, playing = false, buffering = true, playIntent = true)
        assertEquals(PlaybackHealthTimingSnapshot(), timing.snapshot(140))
        timing.firstReady(160)
        timing.observe(160, playing = false, buffering = false, playIntent = false)
        timing.firstReady(200)
        assertEquals(PlaybackHealthTimingSnapshot(preparationMillis = 60), timing.snapshot(220))
        timing.observe(240, playing = true, buffering = false, playIntent = true)
        assertEquals(PlaybackHealthTimingSnapshot(60, 0, 0), timing.snapshot(250))
    }

    @Test
    fun ongoingIntervalsAreSampledWithoutDoubleCountingAndPauseExcludesTime() {
        val timing = PlaybackHealthTiming(0)
        timing.firstReady(10)
        timing.observe(10, true, false, true)
        timing.observe(20, false, true, true)
        timing.observe(25, false, true, true)
        assertEquals(PlaybackHealthTimingSnapshot(10, 1, 15), timing.snapshot(35))
        timing.observe(40, false, true, false)
        timing.observe(60, false, true, false)
        assertEquals(PlaybackHealthTimingSnapshot(10, 1, 20), timing.snapshot(70))
        timing.observe(80, false, true, true)
        timing.observe(100, true, false, true)
        assertEquals(PlaybackHealthTimingSnapshot(10, 2, 40), timing.snapshot(200))
    }

    @Test
    fun idleOrEndedStopsAccountingAndNewPlayerHasNoPreviousMetrics() {
        val timing = PlaybackHealthTiming(0)
        timing.firstReady(5)
        timing.observe(5, true, false, true)
        timing.observe(15, false, true, true)
        timing.observe(35, false, false, true)
        assertEquals(PlaybackHealthTimingSnapshot(5, 1, 20), timing.snapshot(100))
        assertEquals(PlaybackHealthTimingSnapshot(), PlaybackHealthTiming(100).snapshot(101))
    }
}
