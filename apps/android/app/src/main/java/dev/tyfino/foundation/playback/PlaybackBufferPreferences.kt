package dev.tyfino.foundation.playback

import android.content.Context
import androidx.core.content.edit

/** Device-local non-secret preference; the next player creation applies it. */
internal class PlaybackBufferPreferences(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("playback_preferences", Context.MODE_PRIVATE)

    fun selected(): PlaybackBufferMode =
        PlaybackBufferMode.fromStorage(preferences.getString("buffer_mode", null))

    fun select(mode: PlaybackBufferMode) {
        preferences.edit { putString("buffer_mode", mode.storageValue) }
    }
}
