@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.ui.screen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.media3.common.TrackSelectionParameters
import dev.tyfino.foundation.R
import dev.tyfino.foundation.ui.components.FocusIconButton
import dev.tyfino.foundation.ui.components.FocusVisibleButton
import dev.tyfino.foundation.ui.components.ProductHeader
import dev.tyfino.foundation.ui.components.rememberInitialFocusRequester

internal enum class PlaybackQualityMode(@StringRes val label: Int, val maxBitrate: Int) {
    Automatic(R.string.playback_automatic, Int.MAX_VALUE),
    DataSaver(R.string.playback_data_saver, 1_500_000);

    // Only change the video bitrate preference; keep audio, subtitles and other constraints.
    fun applyTo(parameters: TrackSelectionParameters): TrackSelectionParameters =
        parameters.buildUpon().setMaxVideoBitrate(maxBitrate).build()
}

@Composable
internal fun PlaybackQualityAction(mode: PlaybackQualityMode, onOpen: () -> Unit) {
    val currentMode = stringResource(mode.label)
    FocusIconButton(
        R.drawable.ic_player_quality,
        stringResource(R.string.playback_quality),
        onOpen,
        Modifier.testTag("playback-quality").semantics { stateDescription = currentMode },
        selected = mode != PlaybackQualityMode.Automatic,
    )
}

@Composable
internal fun PlaybackQualityDialog(mode: PlaybackQualityMode, onSelect: (PlaybackQualityMode) -> Unit,
    onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        val firstFocus = rememberInitialFocusRequester(mode)
        Surface(Modifier.widthIn(max = 520.dp).fillMaxWidth().heightIn(max = 680.dp)
            .testTag("playback-quality-dialog")) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductHeader(stringResource(R.string.playback_quality))
                Text(stringResource(R.string.playback_quality_explanation))
                for (option in PlaybackQualityMode.entries) {
                    FocusVisibleButton(stringResource(option.label), { onSelect(option) },
                        Modifier.fillMaxWidth().testTag("quality-mode-$option")
                            .semantics { selected = option == mode }
                            .then(if (option == mode) Modifier.focusRequester(firstFocus) else Modifier),
                        prominent = option == mode)
                }
                FocusVisibleButton(stringResource(R.string.playback_close), onDismiss,
                    Modifier.fillMaxWidth().testTag("quality-close"), prominent = false)
            }
        }
    }
}
