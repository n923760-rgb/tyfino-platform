@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.playback

import androidx.media3.common.PlaybackException
import androidx.media3.datasource.DataSourceException
import java.io.IOException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

internal fun playbackTransportFailure(error: IOException): IOException = when (error) {
    is SocketTimeoutException -> DataSourceException(
        "Playback connection timed out",
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
    )
    is UnknownHostException, is SocketException -> DataSourceException(
        "Playback connection failed",
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
    )
    else -> error
}
