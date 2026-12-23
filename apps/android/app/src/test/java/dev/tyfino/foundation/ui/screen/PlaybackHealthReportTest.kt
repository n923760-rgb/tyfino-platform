package dev.tyfino.foundation.ui.screen

import dev.tyfino.foundation.R
import dev.tyfino.foundation.playback.PlaybackHealthSnapshot
import dev.tyfino.foundation.playback.PlaybackHealthTimingSnapshot
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackHealthReportTest {
    @Test
    fun unavailableMeasurementsNeverImplyHealthyPlayback() {
        val report = PlaybackHealthReport(PlaybackHealthSnapshot.normalize(), PlaybackHealthNetwork.Unknown)
        assertEquals(listOf(R.string.playback_health_advice_no_signal), report.recommendations())
    }

    @Test
    fun unvalidatedNetworkProvidesConditionalConnectionGuidance() {
        for (network in listOf(PlaybackHealthNetwork.NoDefaultNetwork, PlaybackHealthNetwork.NotValidated)) {
            val report = PlaybackHealthReport(PlaybackHealthSnapshot.normalize(), network)
            assertEquals(listOf(R.string.playback_health_advice_connection), report.recommendations())
        }
    }

    @Test
    fun knownCurrentErrorTakesPrecedenceOverHistoricalCounters() {
        val snapshot = PlaybackHealthSnapshot.normalize(
            droppedBuffers = 8, timing = PlaybackHealthTimingSnapshot(20, 2, 500),
        )
        val report = PlaybackHealthReport(snapshot, PlaybackHealthNetwork.Validated, R.string.playback_error_provider)
        assertEquals(listOf(R.string.playback_error_provider), report.recommendations())
    }

    @Test
    fun observedBufferingAndDroppedBuffersOfferConditionalChecksNotFaultAttribution() {
        val snapshot = PlaybackHealthSnapshot.normalize(
            droppedBuffers = 1, timing = PlaybackHealthTimingSnapshot(20, 1, 500),
        )
        val report = PlaybackHealthReport(snapshot, PlaybackHealthNetwork.Validated)
        assertEquals(
            listOf(R.string.playback_health_advice_buffering, R.string.playback_health_advice_decoder),
            report.recommendations(),
        )
        val zero = PlaybackHealthSnapshot.normalize(droppedBuffers = 0, timing = PlaybackHealthTimingSnapshot(20, 0, 0))
        assertEquals(
            listOf(R.string.playback_health_advice_no_signal),
            PlaybackHealthReport(zero, PlaybackHealthNetwork.Validated).recommendations(),
        )
    }
}
