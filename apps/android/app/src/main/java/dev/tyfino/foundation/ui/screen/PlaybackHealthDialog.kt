package dev.tyfino.foundation.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import dev.tyfino.foundation.R
import dev.tyfino.foundation.ui.components.FocusVisibleButton
import dev.tyfino.foundation.ui.components.ProductHeader
import dev.tyfino.foundation.ui.components.rememberInitialFocusRequester

@Composable
internal fun PlaybackHealthDialog(
    report: PlaybackHealthReport,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    val snapshot = report.snapshot
    Dialog(onDismissRequest = onDismiss) {
        val firstFocus = rememberInitialFocusRequester()
        Surface(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().heightIn(max = 680.dp)
                .testTag("playback-health-dialog"),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ProductHeader(stringResource(R.string.playback_health_title),
                    eyebrow = stringResource(R.string.playback_health_eyebrow))
                Text(stringResource(R.string.playback_health_note), style = MaterialTheme.typography.bodyMedium)
                FocusVisibleButton(
                    stringResource(R.string.playback_health_refresh), onRefresh,
                    Modifier.fillMaxWidth().focusRequester(firstFocus).testTag("playback-health-refresh"),
                )
                HealthValue(R.string.playback_health_network, stringResource(report.network.label))
                Text(
                    stringResource(R.string.playback_health_guidance),
                    style = MaterialTheme.typography.titleMedium,
                )
                report.recommendations().forEach { recommendation ->
                    Text(
                        stringResource(recommendation),
                        modifier = Modifier.testTag("playback-health-advice-$recommendation"),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                HealthValue(R.string.playback_health_prepare, snapshot.timing.preparationMillis?.let {
                    stringResource(R.string.playback_health_ms_value, it)
                })
                HealthValue(R.string.playback_health_rebuffer_count, snapshot.timing.rebufferCount?.let {
                    stringResource(R.string.playback_health_count_value, it)
                })
                HealthValue(R.string.playback_health_rebuffer_duration, snapshot.timing.rebufferMillis?.let {
                    stringResource(R.string.playback_health_ms_value, it)
                })
                HealthValue(R.string.playback_health_resolution, snapshot.resolution?.let {
                    stringResource(R.string.playback_health_resolution_value, it.first, it.second)
                })
                HealthValue(R.string.playback_health_fps, snapshot.nominalFrameRate?.let {
                    stringResource(R.string.playback_health_fps_value, it)
                })
                HealthValue(R.string.playback_health_bitrate, snapshot.declaredVideoBitrate?.let {
                    stringResource(R.string.playback_health_bitrate_value, it)
                })
                HealthValue(R.string.playback_health_video_codec, snapshot.videoCodec)
                HealthValue(R.string.playback_health_audio_codec, snapshot.audioCodec)
                HealthValue(R.string.playback_health_buffer, snapshot.bufferedMillis?.let {
                    stringResource(R.string.playback_health_ms_value, it)
                })
                HealthValue(R.string.playback_health_dropped, snapshot.droppedVideoBuffers?.let {
                    stringResource(R.string.playback_health_count_value, it)
                })
                FocusVisibleButton(
                    stringResource(R.string.playback_close), onDismiss,
                    Modifier.fillMaxWidth().testTag("playback-health-close"), prominent = false,
                )
            }
        }
    }
}

@Composable
private fun HealthValue(label: Int, value: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value ?: stringResource(R.string.playback_health_unknown), style = MaterialTheme.typography.bodyLarge)
    }
}
