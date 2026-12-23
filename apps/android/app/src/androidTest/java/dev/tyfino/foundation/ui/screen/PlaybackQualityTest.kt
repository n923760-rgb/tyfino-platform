@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.ui.screen

import androidx.media3.common.C
import androidx.media3.common.TrackSelectionParameters
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaybackQualityTest {
    @Test fun bitratePreferenceDoesNotChangeAudioOrSubtitlePolicyAndCanBeReset() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val original = TrackSelectionParameters.Builder(context)
            .setPreferredAudioLanguage("ar")
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        val saver = PlaybackQualityMode.DataSaver.applyTo(original)
        assertEquals(1_500_000, saver.maxVideoBitrate)
        assertEquals(original.preferredAudioLanguages, saver.preferredAudioLanguages)
        assertEquals(original.disabledTrackTypes, saver.disabledTrackTypes)
        assertEquals(original, PlaybackQualityMode.Automatic.applyTo(saver))
    }
}
