package dev.tyfino.foundation.ui.screen

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.annotation.StringRes
import dev.tyfino.foundation.R
import dev.tyfino.foundation.playback.PlaybackHealthSnapshot

internal enum class PlaybackHealthNetwork(@StringRes val label: Int) {
    Unknown(R.string.playback_health_unknown),
    NoDefaultNetwork(R.string.playback_health_network_none),
    NotValidated(R.string.playback_health_network_unvalidated),
    Validated(R.string.playback_health_network_validated);

    companion object {
        /** Sample Android's default network only. No probe, address or provider contact. */
        fun capture(context: Context): PlaybackHealthNetwork = try {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            if (manager == null) Unknown else {
                val network = manager.activeNetwork
                if (network == null) NoDefaultNetwork else {
                    val capabilities = manager.getNetworkCapabilities(network)
                    when {
                        capabilities == null || manager.activeNetwork != network -> Unknown
                        capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) -> Validated
                        else -> NotValidated
                    }
                }
            }
        } catch (_: SecurityException) {
            Unknown
        }
    }
}

/** Only bounded, localized resource IDs and current player measurements. */
internal data class PlaybackHealthReport(
    val snapshot: PlaybackHealthSnapshot,
    val network: PlaybackHealthNetwork,
    @StringRes val failureMessage: Int? = null,
) {
    fun recommendations(): List<Int> = buildList {
        if (failureMessage != null) add(failureMessage)
        if (network == PlaybackHealthNetwork.NoDefaultNetwork || network == PlaybackHealthNetwork.NotValidated) {
            add(R.string.playback_health_advice_connection)
        }
        // A known current error provides more actionable guidance than historical counters.
        if (failureMessage == null) {
            if ((snapshot.timing.rebufferCount ?: 0) > 0) add(R.string.playback_health_advice_buffering)
            if ((snapshot.droppedVideoBuffers ?: 0) > 0) add(R.string.playback_health_advice_decoder)
        }
        if (isEmpty()) add(R.string.playback_health_advice_no_signal)
    }
}
