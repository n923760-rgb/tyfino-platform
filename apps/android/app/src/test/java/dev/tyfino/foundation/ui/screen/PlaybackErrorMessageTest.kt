package dev.tyfino.foundation.ui.screen

import androidx.media3.common.PlaybackException
import dev.tyfino.foundation.R
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackErrorMessageTest {
    @Test
    fun knownTerminalErrorsUseSpecificMessages() {
        val cases = mapOf(
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED to R.string.playback_error_network,
            PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT to R.string.playback_error_timeout,
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS to R.string.playback_error_provider,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED to R.string.playback_error_format,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED to R.string.playback_error_format,
            PlaybackException.ERROR_CODE_DECODING_RESOURCES_RECLAIMED to R.string.playback_error_decoder_busy,
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED to R.string.playback_error_decoder,
            PlaybackException.ERROR_CODE_DECODING_FAILED to R.string.playback_error_decoder,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES to R.string.playback_error_decoder,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED to R.string.playback_error_decoder,
        )
        cases.forEach { (code, expected) ->
            assertEquals("Media3 error code $code", expected, terminalPlaybackErrorMessage(code))
        }
    }

    @Test
    fun unknownAndUnclassifiedErrorsUseTheGenericMessage() {
        assertEquals(R.string.playback_error_failed, terminalPlaybackErrorMessage(Int.MAX_VALUE))
        assertEquals(
            R.string.playback_error_failed,
            terminalPlaybackErrorMessage(PlaybackException.ERROR_CODE_IO_UNSPECIFIED),
        )
    }
}
