@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.ui.screen

import android.app.ActivityManager
import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import dev.tyfino.foundation.playback.BoundedRedirectDataSource
import dev.tyfino.foundation.playback.PlaybackBufferMode
import dev.tyfino.foundation.playback.PlaybackBufferPolicy
import dev.tyfino.foundation.playback.PlaybackBufferPreferences
import dev.tyfino.foundation.xtream.CatalogSection
import dev.tyfino.foundation.xtream.ProviderUserAgent

/** Creates the single foreground player without changing TYFINO's playback transport policy. */
internal object PlayerFactory {
    fun create(
        context: Context,
        cleartextConsent: Boolean,
        section: CatalogSection,
        bufferMode: PlaybackBufferMode = PlaybackBufferPreferences(context).selected(),
    ): ExoPlayer {
        val mediaSourceFactory = DefaultMediaSourceFactory(context)
            .setDataSourceFactory(BoundedRedirectDataSource.Factory(cleartextConsent, ProviderUserAgent(context).header()))
        val lowMemory = (context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager)?.isLowRamDevice == true
        val policy = PlaybackBufferPolicy.resolve(bufferMode, section == CatalogSection.Live, lowMemory)
        val loadControl = DefaultLoadControl.Builder().apply {
            setBufferDurationsMs(policy.minMs, policy.maxMs, policy.startMs, policy.rebufferMs)
            policy.targetBytes?.let { setTargetBufferBytes(it) }
            policy.prioritizeTimeOverSize?.let { setPrioritizeTimeOverSizeThresholds(it) }
        }.build()
        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setRenderersFactory(DefaultRenderersFactory(context).setEnableDecoderFallback(true))
            .setLoadControl(loadControl)
            .build()
            .apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                        .build(),
                    true,
                )
                setHandleAudioBecomingNoisy(true)
            }
    }
}
