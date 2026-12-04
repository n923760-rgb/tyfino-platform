package dev.tyfino.foundation.ui.screen

import androidx.annotation.StringRes
import androidx.media3.common.PlaybackException
import dev.tyfino.foundation.R

/** Map only Media3's numeric code. Exception text may include provider data. */
@StringRes
internal fun terminalPlaybackErrorMessage(errorCode: Int): Int = when (errorCode) {
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED -> R.string.playback_error_network
    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> R.string.playback_error_timeout
    PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> R.string.playback_error_provider
    PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
    PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
    -> R.string.playback_error_format
    PlaybackException.ERROR_CODE_DECODING_RESOURCES_RECLAIMED -> R.string.playback_error_decoder_busy
    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
    -> R.string.playback_error_decoder
    else -> R.string.playback_error_failed
}
