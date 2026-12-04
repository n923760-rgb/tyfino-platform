@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.playback

import androidx.media3.common.PlaybackException
import androidx.media3.datasource.DataSourceException
import java.io.EOFException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class PlaybackTransportFailureTest {
    @Test
    fun recognisedSocketErrorsAreClassifiedWithoutOriginDetails() {
        val detail = "private-provider.example.invalid"
        val cases = listOf(
            SocketTimeoutException(detail) to PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
            UnknownHostException(detail) to PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
            ConnectException(detail) to PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        )
        cases.forEach { (failure, expected) ->
            val error = playbackTransportFailure(failure) as DataSourceException
            assertEquals(expected, error.reason)
            assertFalse(error.message.orEmpty().contains(detail))
            assertNull(error.cause)
        }
    }

    @Test
    fun incompleteRangesKeepTheirExistingErrorSemantics() {
        val error = EOFException("Playback response ended before requested range")
        assertSame(error, playbackTransportFailure(error))
    }
}
