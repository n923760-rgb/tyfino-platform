@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.ui.screen

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.ConnectivityManager
import android.net.Network
import android.os.SystemClock
import android.net.NetworkCapabilities
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.TrackSelectionParameters
import androidx.media3.common.Tracks
import androidx.media3.exoplayer.ExoPlayer
import dev.tyfino.foundation.R
import dev.tyfino.foundation.playback.EpisodePlaybackSelection
import dev.tyfino.foundation.playback.EpisodeResumeLoadResult
import dev.tyfino.foundation.playback.EpisodeResumeRepository
import dev.tyfino.foundation.playback.EpisodeHistoryRepository
import dev.tyfino.foundation.playback.CatalogHistoryRepository
import dev.tyfino.foundation.playback.MovieResumeLoadResult
import dev.tyfino.foundation.playback.MovieResumePresentation
import dev.tyfino.foundation.playback.MovieResumeRepository
import dev.tyfino.foundation.playback.PreviousLiveChannelController
import dev.tyfino.foundation.playback.PlaybackHealthSnapshot
import dev.tyfino.foundation.playback.PlaybackHealthTiming
import dev.tyfino.foundation.playback.PlaybackHealthTimingSnapshot
import dev.tyfino.foundation.playback.PlaybackOperationGate
import dev.tyfino.foundation.playback.PlaybackReferenceFailure
import dev.tyfino.foundation.playback.PlaybackReferenceResult
import dev.tyfino.foundation.playback.PlaybackSelection
import dev.tyfino.foundation.playback.PlaybackTrackLabel
import dev.tyfino.foundation.playback.SecretPlaybackReference
import dev.tyfino.foundation.playback.XtreamPlaybackReferenceBuilder
import dev.tyfino.foundation.ui.components.ProductHeader
import dev.tyfino.foundation.ui.components.ProductPanel
import dev.tyfino.foundation.ui.components.FocusVisibleButton
import dev.tyfino.foundation.ui.components.rememberInitialFocusRequester
import dev.tyfino.foundation.ui.components.FocusIconButton
import dev.tyfino.foundation.xtream.CatalogSection
import dev.tyfino.foundation.xtream.LiveEpgDestination
import dev.tyfino.foundation.xtream.LiveEpgFailure
import dev.tyfino.foundation.xtream.LiveEpgRepository
import dev.tyfino.foundation.xtream.LiveEpgState
import dev.tyfino.foundation.xtream.SeriesDetailsRepository
import dev.tyfino.foundation.xtream.XtreamAccountStore
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
internal fun PlaybackScreen(
    selection: PlaybackSelection,
    accountStore: XtreamAccountStore,
    resumeRepository: MovieResumeRepository,
    previousLiveChannelController: PreviousLiveChannelController,
    onPreviousLive: () -> Unit,
    onBack: () -> Unit,
    historyRepository: CatalogHistoryRepository? = null,
    liveEpgRepository: LiveEpgRepository? = null,
) {
    val previousLiveState by previousLiveChannelController.state.collectAsState()
    val previousLiveAvailable = remember(selection, previousLiveState) {
        previousLiveChannelController.beginPrevious(selection) != null
    }
    val gate = remember { PlaybackOperationGate().also(PlaybackOperationGate::activateDestination) }
    var preparationAttempt by remember { mutableIntStateOf(0) }
    var preparation by remember(selection) {
        mutableStateOf<PlaybackPreparation>(PlaybackPreparation.Loading)
    }

    DisposableEffect(gate) {
        onDispose { gate.deactivateDestination() }
    }
    LaunchedEffect(selection, preparationAttempt) {
        preparation = PlaybackPreparation.Loading
        val owner = gate.begin(selection)
        val outcome = withContext(Dispatchers.IO) {
            val account = accountStore.load()
            if (account == null) {
                PlaybackPreparation.Failure(PlaybackReferenceFailure.AccountChanged)
            } else {
                val resumePositionMillis = if (selection.section == CatalogSection.Movies) {
                    when (val resume = resumeRepository.load(selection)) {
                        is MovieResumeLoadResult.Ready -> resume.record?.positionMillis ?: 0L
                        is MovieResumeLoadResult.Failure -> 0L
                    }
                } else {
                    0L
                }
                when (val result = XtreamPlaybackReferenceBuilder.build(account, selection)) {
                    is PlaybackReferenceResult.Ready -> {
                        PlaybackPreparation.Ready(
                            reference = result.reference,
                            cleartextConsent = account.cleartextConsent,
                            resumePositionMillis = resumePositionMillis,
                        )
                    }
                    is PlaybackReferenceResult.Failure -> PlaybackPreparation.Failure(result.reason)
                }
            }
        }
        when (outcome) {
            is PlaybackPreparation.Ready -> {
                val activeAccount = accountStore.load()
                if (!gate.commit(owner, activeAccount) { preparation = outcome }) {
                    gate.commitFailure(owner) {
                        preparation = PlaybackPreparation.Failure(
                            PlaybackReferenceFailure.AccountChanged,
                        )
                    }
                }
            }
            is PlaybackPreparation.Failure -> {
                gate.commitFailure(owner) { preparation = outcome }
            }
            PlaybackPreparation.Loading -> Unit
        }
    }

    when (val state = preparation) {
        PlaybackPreparation.Loading -> PlaybackLoading(onBack)
        is PlaybackPreparation.Failure -> PlaybackFailure(
            message = state.reason.messageResource(),
            onRetry = { preparationAttempt++ },
            onBack = onBack,
        )
        is PlaybackPreparation.Ready -> PlayerSurface(
            selection = selection,
            reference = state.reference,
            cleartextConsent = state.cleartextConsent,
            accountStore = accountStore,
            resumeRepository = resumeRepository,
            previousLiveChannelController = previousLiveChannelController,
            previousLiveAvailable = previousLiveAvailable,
            onPreviousLive = onPreviousLive,
            resumePositionMillis = state.resumePositionMillis,
            onBack = onBack,
            catalogHistoryRepository = historyRepository,
            liveEpgRepository = liveEpgRepository,
        )
    }
}

@Composable
internal fun EpisodePlaybackScreen(
    selection: EpisodePlaybackSelection,
    accountStore: XtreamAccountStore,
    seriesRepository: SeriesDetailsRepository,
    resumeRepository: MovieResumeRepository,
    episodeResumeRepository: EpisodeResumeRepository,
    episodeHistoryRepository: EpisodeHistoryRepository,
    previousLiveChannelController: PreviousLiveChannelController,
    onBack: () -> Unit,
) {
    val gate = remember(selection.operationId) {
        PlaybackOperationGate().also(PlaybackOperationGate::activateDestination)
    }
    val playerIdentity = remember(selection) {
        PlaybackSelection(
            accountId = selection.accountId,
            accountGeneration = selection.accountGeneration,
            section = CatalogSection.Series,
            providerItemId = selection.providerEpisodeId,
            containerExtension = selection.containerExtension,
        )
    }
    var preparationAttempt by remember { mutableIntStateOf(0) }
    var preparation by remember(selection) {
        mutableStateOf<PlaybackPreparation>(PlaybackPreparation.Loading)
    }

    DisposableEffect(gate) { onDispose { gate.deactivateDestination() } }
    LaunchedEffect(selection, preparationAttempt) {
        preparation = PlaybackPreparation.Loading
        val owner = gate.begin(playerIdentity)
        val scoped = selection.atDestination(owner.destinationEpoch)
        val resumePosition = when (val loaded = episodeResumeRepository.load(scoped)) {
            is EpisodeResumeLoadResult.Ready -> loaded.record?.positionMillis ?: 0L
            EpisodeResumeLoadResult.Failure -> 0L
        }
        val committed = seriesRepository.commitIfEpisodeCurrent(
            accountId = scoped.accountId,
            accountGeneration = scoped.accountGeneration,
            seriesId = scoped.providerSeriesId,
            seriesGeneration = scoped.seriesGeneration,
            episodeId = scoped.providerEpisodeId,
            extension = scoped.containerExtension,
        ) {
            val account = accountStore.load()
            val result = if (account == null) {
                PlaybackReferenceResult.Failure(PlaybackReferenceFailure.AccountChanged)
            } else {
                XtreamPlaybackReferenceBuilder.buildEpisode(account, scoped)
            }
            when (result) {
                is PlaybackReferenceResult.Ready -> {
                    if (!gate.commit(owner, accountStore.load()) {
                        preparation = PlaybackPreparation.Ready(
                            reference = result.reference,
                            cleartextConsent = account!!.cleartextConsent,
                            resumePositionMillis = resumePosition,
                            episodeSelection = scoped,
                        )
                    }) {
                        gate.commitFailure(owner) {
                            preparation = PlaybackPreparation.Failure(PlaybackReferenceFailure.AccountChanged)
                        }
                    }
                }
                is PlaybackReferenceResult.Failure -> gate.commitFailure(owner) {
                    preparation = PlaybackPreparation.Failure(result.reason)
                }
            }
        }
        if (!committed) gate.commitFailure(owner) {
            preparation = PlaybackPreparation.Failure(PlaybackReferenceFailure.InvalidMetadata)
        }
    }

    when (val state = preparation) {
        PlaybackPreparation.Loading -> PlaybackLoading(onBack)
        is PlaybackPreparation.Failure -> PlaybackFailure(
            message = state.reason.messageResource(),
            onRetry = { preparationAttempt++ },
            onBack = onBack,
        )
        is PlaybackPreparation.Ready -> PlayerSurface(
            selection = playerIdentity,
            reference = state.reference,
            cleartextConsent = state.cleartextConsent,
            accountStore = accountStore,
            resumeRepository = resumeRepository,
            previousLiveChannelController = previousLiveChannelController,
            previousLiveAvailable = false,
            onPreviousLive = {},
            resumePositionMillis = state.resumePositionMillis,
            onBack = onBack,
            episodeSelection = state.episodeSelection,
            episodeResumeRepository = episodeResumeRepository,
            episodeHistoryRepository = episodeHistoryRepository,
        )
    }
}

@Composable
private fun PlayerSurface(
    selection: PlaybackSelection,
    reference: SecretPlaybackReference,
    cleartextConsent: Boolean,
    accountStore: XtreamAccountStore,
    resumeRepository: MovieResumeRepository,
    previousLiveChannelController: PreviousLiveChannelController,
    previousLiveAvailable: Boolean,
    onPreviousLive: () -> Unit,
    resumePositionMillis: Long,
    onBack: () -> Unit,
    episodeSelection: EpisodePlaybackSelection? = null,
    episodeResumeRepository: EpisodeResumeRepository? = null,
    episodeHistoryRepository: EpisodeHistoryRepository? = null,
    catalogHistoryRepository: CatalogHistoryRepository? = null,
    liveEpgRepository: LiveEpgRepository? = null,
) {
    val context = LocalContext.current.applicationContext
    val activity = LocalContext.current.findActivity()
    val originalOrientation = remember(activity) { activity?.requestedOrientation }
    var landscapeRequested by remember(activity) { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    val displayLocale = LocalConfiguration.current.locales[0]
    val unknownAudio = stringResource(R.string.playback_unknown_audio)
    val unknownSubtitle = stringResource(R.string.playback_unknown_subtitle)
    val scope = rememberCoroutineScope()
    var retryAttempt by remember { mutableIntStateOf(0) }
    var player by remember { mutableStateOf<ExoPlayer?>(null) }
    // In-memory only, scoped to this exact prepared media and account.
    var sessionTrackParameters by remember(reference, selection, episodeSelection) {
        mutableStateOf<TrackSelectionParameters?>(null)
    }
    var progressPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var playbackFailureMessage by remember { mutableStateOf<Int?>(null) }
    var audioTracks by remember { mutableStateOf(emptyList<EmbeddedTrackOption>()) }
    var subtitleTracks by remember { mutableStateOf(emptyList<EmbeddedTrackOption>()) }
    var audioAutomatic by remember { mutableStateOf(true) }
    var subtitleAutomatic by remember { mutableStateOf(true) }
    var subtitlesDisabled by remember { mutableStateOf(false) }
    var activeMenu by remember { mutableStateOf<TrackMenu?>(null) }
    var healthReport by remember(reference) { mutableStateOf<PlaybackHealthReport?>(null) }
    var healthTiming by remember(reference) { mutableStateOf<PlaybackHealthTiming?>(null) }
    var aspectMode by rememberPlaybackAspectMode(selection)
    val controllerHandle = remember { PlaybackControllerHandle() }
    var qualityMode by remember(selection) { mutableStateOf(PlaybackQualityMode.Automatic) }
    var epgVisible by remember(selection) { mutableStateOf(false) }
    var epgState by remember(selection) { mutableStateOf<LiveEpgState>(LiveEpgState.Loading) }
    var epgDestination by remember(selection) { mutableStateOf<LiveEpgDestination?>(null) }
    var startPositionMillis by remember(reference) { mutableStateOf(resumePositionMillis) }
    var returnedFromBackground by remember(reference) { mutableStateOf(false) }
    var exitRequested by remember(reference) { mutableStateOf(false) }

    fun refreshHealth() {
        val current = player ?: return
        if (exitRequested || !lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return
        val account = accountStore.load()
        if (account?.accountId != selection.accountId || account.generation != selection.accountGeneration) return
        healthReport = PlaybackHealthReport(
            snapshot = PlaybackHealthSnapshot.capture(
                current, healthTiming?.snapshot(SystemClock.elapsedRealtime()) ?: PlaybackHealthTimingSnapshot(),
            ),
            network = PlaybackHealthNetwork.capture(context),
            failureMessage = current.playerError?.errorCode?.let(::terminalPlaybackErrorMessage),
        )
        activeMenu = TrackMenu.Health
    }

    fun restoreOrientation() {
        if (landscapeRequested) {
            originalOrientation?.let { activity?.requestedOrientation = it }
            landscapeRequested = false
        }
    }

    DisposableEffect(activity) {
        val window = activity?.window
        val insets = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        val previousLightStatusBars = insets?.isAppearanceLightStatusBars
        val previousLightNavigationBars = insets?.isAppearanceLightNavigationBars
        // Playback remains a black cinema surface; temporarily use light system-bar icons.
        insets?.isAppearanceLightStatusBars = false
        insets?.isAppearanceLightNavigationBars = false
        onDispose {
            previousLightStatusBars?.let { insets.isAppearanceLightStatusBars = it }
            previousLightNavigationBars?.let { insets.isAppearanceLightNavigationBars = it }
            if (landscapeRequested) originalOrientation?.let { activity?.requestedOrientation = it }
        }
    }

    fun snapshot(current: ExoPlayer?): PlaybackProgressSnapshot? {
        if ((selection.section != CatalogSection.Movies && episodeSelection == null) ||
            current == null || progressPlayer !== current
        ) {
            return null
        }
        val duration = current.duration.takeIf { it != C.TIME_UNSET && it > 0L }
        val position = if (duration == null) {
            current.currentPosition.coerceAtLeast(0L)
        } else {
            current.currentPosition.coerceIn(0L, duration)
        }
        return PlaybackProgressSnapshot(position, duration)
    }

    fun persistImmediately(progress: PlaybackProgressSnapshot?) {
        progress ?: return
        scope.launch {
            if (episodeSelection != null && episodeResumeRepository != null) {
                episodeResumeRepository.saveImmediately(episodeSelection, progress.positionMillis, progress.durationMillis)
            } else {
                resumeRepository.saveImmediately(selection, progress.positionMillis, progress.durationMillis)
            }
        }
    }

    fun requestExit() {
        if (exitRequested) return
        exitRequested = true
        val current = player
        val progress = snapshot(current)
        current?.playWhenReady = false
        scope.launch {
            if (progress != null) {
                if (episodeSelection != null && episodeResumeRepository != null) {
                    episodeResumeRepository.saveImmediately(episodeSelection, progress.positionMillis, progress.durationMillis)
                } else {
                    resumeRepository.saveImmediately(selection, progress.positionMillis, progress.durationMillis)
                }
            }
            onBack()
        }
    }

    fun refreshTracks(current: ExoPlayer, tracks: Tracks = current.currentTracks) {
        val parameters = current.trackSelectionParameters
        audioTracks = tracks.supportedOptions(
            trackType = C.TRACK_TYPE_AUDIO,
            fallback = unknownAudio,
            displayLocale = displayLocale,
            parameters = parameters,
        )
        subtitleTracks = tracks.supportedOptions(
            trackType = C.TRACK_TYPE_TEXT,
            fallback = unknownSubtitle,
            displayLocale = displayLocale,
            parameters = parameters,
        )
        audioAutomatic = C.TRACK_TYPE_AUDIO !in parameters.disabledTrackTypes && audioTracks.none { it.selected }
        subtitlesDisabled = C.TRACK_TYPE_TEXT in parameters.disabledTrackTypes
        subtitleAutomatic = !subtitlesDisabled && subtitleTracks.none { it.selected }
    }

    fun select(trackType: Int, option: EmbeddedTrackOption?) {
        val current = player ?: return
        val builder = current.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(trackType, false)
            .clearOverridesOfType(trackType)
        option?.let {
            builder.addOverride(
                TrackSelectionOverride(it.group.mediaTrackGroup, listOf(it.trackIndex)),
            )
        }
        current.trackSelectionParameters = builder.build()
        sessionTrackParameters = current.trackSelectionParameters
        refreshTracks(current)
        activeMenu = null
    }

    fun disableSubtitles() {
        val current = player ?: return
        current.trackSelectionParameters = current.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
        sessionTrackParameters = current.trackSelectionParameters
        refreshTracks(current)
        activeMenu = null
    }

    LaunchedEffect(player, selection, resumeRepository, episodeSelection, episodeResumeRepository) {
        while (true) {
            delay(10_000L)
            val current = player
            if (current?.isPlaying == true) {
                snapshot(current)?.let { progress ->
                    if (episodeSelection != null && episodeResumeRepository != null) {
                        episodeResumeRepository.checkpoint(episodeSelection, progress.positionMillis, progress.durationMillis)
                    } else {
                        resumeRepository.checkpoint(selection, progress.positionMillis, progress.durationMillis)
                    }
                }
            }
        }
    }

    DisposableEffect(
        lifecycleOwner,
        reference,
        cleartextConsent,
        retryAttempt,
        catalogHistoryRepository,
        episodeHistoryRepository,
    ) {
        var releasing = false
        var recordedStart = false
        val liveRetryBudget = if (selection.section == CatalogSection.Live) LiveRetryBudget() else null
        var retryJob: Job? = null
        var recoverableLiveError = false
        fun cancelPendingRetry() {
            retryJob?.cancel()
            retryJob = null
            recoverableLiveError = false
        }
        fun ownsPlayer(current: ExoPlayer): Boolean =
            player === current && !releasing && !exitRequested &&
                lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)

        fun releasePlayer() {
            liveRetryBudget?.onPlayingChanged(false)
            cancelPendingRetry()
            val current = player
            val progress = snapshot(current)
            progress?.let { startPositionMillis = it.positionMillis }
            releasing = true
            player = null
            progressPlayer = null
            activeMenu = null
            healthReport = null
            healthTiming = null
            audioTracks = emptyList()
            subtitleTracks = emptyList()
            current?.clearMediaItems()
            current?.release()
            persistImmediately(progress)
        }
        fun startPlayer() {
            if (player != null || exitRequested) return
            releasing = false
            playbackFailureMessage = null
            recoverableLiveError = false
            val timing = PlaybackHealthTiming(SystemClock.elapsedRealtime())
            healthTiming = timing
            player = createPlayer(
                healthTiming = timing,
                context = context,
                reference = reference,
                cleartextConsent = cleartextConsent,
                section = selection.section,
                initialPositionMillis = startPositionMillis,
                initialTrackParameters = sessionTrackParameters,
                qualityMode = qualityMode,
                autoPlay = !returnedFromBackground,
                onReady = ready@{ current, position, autoPlay ->
                    if (player !== current || releasing || exitRequested) return@ready
                    val account = accountStore.load()
                    if (
                        account?.accountId == selection.accountId &&
                        account.generation == selection.accountGeneration
                    ) {
                        if (selection.section != CatalogSection.Live) {
                            val duration = current.duration.takeIf { it != C.TIME_UNSET && it > 0L }
                            current.seekTo(MovieResumePresentation.resumePosition(position, duration))
                            progressPlayer = current
                        }
                        current.playWhenReady = autoPlay
                    } else {
                        playbackFailureMessage = R.string.playback_error_account
                    }
                },
                onPause = { current ->
                    if (!releasing && !exitRequested) persistImmediately(snapshot(current))
                },
                onPlayingChanged = playing@{ current, isPlaying ->
                    if (player !== current || releasing || exitRequested) return@playing
                    liveRetryBudget?.onPlayingChanged(isPlaying)
                    if (!isPlaying || recordedStart) return@playing
                    if (selection.section == CatalogSection.Live) {
                        val account = accountStore.load()
                        if (account?.accountId != selection.accountId ||
                            account.generation != selection.accountGeneration
                        ) return@playing
                        previousLiveChannelController.recordSuccessfullyStarted(selection)
                    }
                    recordedStart = true
                    if (episodeSelection != null && episodeHistoryRepository != null) {
                        scope.launch { episodeHistoryRepository.recordStarted(episodeSelection) }
                    } else if (catalogHistoryRepository != null && selection.section != CatalogSection.Series) {
                        scope.launch { catalogHistoryRepository.recordStarted(selection) }
                    }
                },
                onFailure = failure@{ current, error ->
                    if (!ownsPlayer(current)) return@failure
                    cancelPendingRetry()
                    val retryDelay = liveRetryBudget?.schedule(error.errorCode)
                    if (retryDelay == null) {
                        recoverableLiveError = false
                        playbackFailureMessage = terminalPlaybackErrorMessage(error.errorCode)
                    } else {
                        recoverableLiveError = true
                        retryJob = scope.launch {
                            delay(retryDelay)
                            if (!ownsPlayer(current) || !recoverableLiveError) return@launch
                            val account = accountStore.load()
                            if (account?.accountId != selection.accountId ||
                                account.generation != selection.accountGeneration
                            ) {
                                recoverableLiveError = false
                                playbackFailureMessage = R.string.playback_error_account
                                return@launch
                            }
                            recoverableLiveError = false
                            current.seekToDefaultPosition()
                            current.prepare()
                        }
                    }
                },
                onTracksChanged = tracksChanged@{ current, tracks ->
                    if (player !== current || releasing || exitRequested) return@tracksChanged
                    val account = accountStore.load()
                    if (account?.accountId != selection.accountId ||
                        account.generation != selection.accountGeneration
                    ) return@tracksChanged
                    refreshTracks(current, tracks)
                },
            )
            player?.let { refreshTracks(it) }
        }

        // A validated default network can advance an already scheduled retry.
        val connectivity = if (selection.section == CatalogSection.Live) {
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        } else null
        val networkCallback = if (connectivity != null) object : ConnectivityManager.NetworkCallback() {
            private var validatedNetwork: Network? = null

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val validated = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                scope.launch {
                    if (!validated) {
                        if (validatedNetwork == network) validatedNetwork = null
                        return@launch
                    }
                    if (validatedNetwork == network || connectivity.activeNetwork != network ||
                        connectivity.getNetworkCapabilities(network)
                            ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) != true
                    ) return@launch
                    validatedNetwork = network

                    val current = player ?: return@launch
                    if (!recoverableLiveError || retryJob?.isActive != true || !ownsPlayer(current)) return@launch
                    val account = accountStore.load()
                    if (account?.accountId != selection.accountId ||
                        account.generation != selection.accountGeneration
                    ) {
                        cancelPendingRetry()
                        playbackFailureMessage = R.string.playback_error_account
                        return@launch
                    }
                    cancelPendingRetry()
                    current.seekToDefaultPosition()
                    current.prepare()
                }
            }

            override fun onLost(network: Network) {
                scope.launch {
                    if (validatedNetwork == network) validatedNetwork = null
                }
            }
        } else null
        var networkCallbackRegistered = false
        if (connectivity != null && networkCallback != null) {
            try {
                connectivity.registerDefaultNetworkCallback(networkCallback)
                networkCallbackRegistered = true
            } catch (_: SecurityException) {
                // The timed retries and manual retry remain available.
            }
        }

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> startPlayer()
                Lifecycle.Event.ON_STOP -> {
                    returnedFromBackground = true
                    releasePlayer()
                }
                Lifecycle.Event.ON_DESTROY -> releasePlayer()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            startPlayer()
        }
        onDispose {
            if (networkCallbackRegistered && networkCallback != null) {
                connectivity?.unregisterNetworkCallback(networkCallback)
            }
            lifecycleOwner.lifecycle.removeObserver(observer)
            releasePlayer()
        }
    }

    LaunchedEffect(epgVisible, selection, liveEpgRepository) {
        val repository = liveEpgRepository ?: return@LaunchedEffect
        if (!epgVisible || selection.section != CatalogSection.Live) return@LaunchedEffect
        epgState = LiveEpgState.Loading
        val destination = repository.open(selection.providerItemId)
        if (destination == null) {
            epgState = LiveEpgState.Error(LiveEpgFailure.LocalStorage)
            return@LaunchedEffect
        }
        try {
            if (destination.accountId != selection.accountId ||
                destination.accountGeneration != selection.accountGeneration || exitRequested
            ) {
                epgState = LiveEpgState.Error(LiveEpgFailure.AuthenticationRejected)
                return@LaunchedEffect
            }
            epgDestination = destination
            repository.guide(destination) { epgState = it }
            awaitCancellation()
        } finally {
            withContext(NonCancellable) { repository.close(destination) }
            if (epgDestination == destination) epgDestination = null
        }
    }

    BackHandler {
        if (epgVisible) {
            epgVisible = false
        } else if (activeMenu != null) {
            activeMenu = null
        } else if (landscapeRequested) {
            restoreOrientation()
        } else if (!exitRequested && playbackFailureMessage == null && controllerHandle.revealIfHidden(player)) {
            // Keep watching; a subsequent Back with visible controls exits.
        } else {
            requestExit()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ComposeColor.Black)
            .testTag("playback-screen"),
    ) {
        PlaybackVideoView(player, aspectMode, Modifier.fillMaxSize(), controllerHandle)
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(WindowInsets.safeDrawing.asPaddingValues())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FocusIconButton(
                icon = R.drawable.ic_player_back,
                description = stringResource(R.string.playback_back),
                onClick = ::requestExit,
            )
            if (activity != null) {
                FocusIconButton(
                    icon = if (landscapeRequested) R.drawable.ic_player_collapse else R.drawable.ic_player_expand,
                    description = stringResource(
                        if (landscapeRequested) R.string.playback_restore_orientation else R.string.playback_landscape,
                    ),
                    onClick = {
                        if (landscapeRequested) restoreOrientation()
                        else {
                            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            landscapeRequested = true
                        }
                    },
                    modifier = Modifier.testTag("playback-landscape"),
                )
            }
        }
        if (player != null && playbackFailureMessage == null) {
            FlowRow(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .widthIn(max = 400.dp)
                    .fillMaxWidth()
                    .padding(WindowInsets.safeDrawing.asPaddingValues())
                    .padding(top = 68.dp, end = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (previousLiveAvailable) {
                    FocusIconButton(
                        icon = R.drawable.ic_player_previous,
                        description = stringResource(R.string.playback_previous_live),
                        onClick = onPreviousLive,
                        modifier = Modifier.testTag("playback-previous-live"),
                    )
                }
                if (selection.section == CatalogSection.Live && liveEpgRepository != null) {
                    FocusIconButton(
                        icon = R.drawable.ic_player_guide,
                        description = stringResource(R.string.epg_title),
                        onClick = { activeMenu = null; epgVisible = true },
                        modifier = Modifier.testTag("playback-epg"),
                    )
                }
                PlaybackTrackAction(
                    icon = R.drawable.ic_player_audio,
                    description = R.string.playback_audio,
                    automaticSelected = audioAutomatic,
                    offSelected = false,
                    selectedLabel = audioTracks.firstOrNull { it.selected }?.label,
                    onOpen = { activeMenu = TrackMenu.Audio },
                    modifier = Modifier.testTag("playback-audio"),
                )
                PlaybackTrackAction(
                    icon = R.drawable.ic_player_subtitles,
                    description = R.string.playback_subtitles,
                    automaticSelected = subtitleAutomatic,
                    offSelected = subtitlesDisabled,
                    selectedLabel = subtitleTracks.firstOrNull { it.selected }?.label,
                    onOpen = { activeMenu = TrackMenu.Subtitles },
                    modifier = Modifier.testTag("playback-subtitles"),
                )
                PlaybackAspectAction(aspectMode) { activeMenu = TrackMenu.Picture }
                FocusIconButton(
                    icon = R.drawable.ic_player_health,
                    description = stringResource(R.string.playback_health_title),
                    onClick = ::refreshHealth,
                    modifier = Modifier.testTag("playback-health"),
                )
                PlaybackQualityAction(qualityMode) { activeMenu = TrackMenu.Quality }
            }
        }
        if (player == null && playbackFailureMessage == null) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        playbackFailureMessage?.let { message ->
            PlaybackFailure(
                message = message,
                onRetry = {
                    returnedFromBackground = false
                    retryAttempt++
                },
                onBack = ::requestExit,
                modifier = Modifier.align(Alignment.Center),
                onHealth = if (player != null && message != R.string.playback_error_account) {
                    ::refreshHealth
                } else null,
            )
        }
    }

    if (epgVisible && selection.section == CatalogSection.Live && liveEpgRepository != null) {
        LiveEpgDialog(
            state = epgState,
            onRefresh = {
                val destination = epgDestination
                if (destination != null) scope.launch {
                    liveEpgRepository.guide(destination, forceRefresh = true) { epgState = it }
                }
            },
            onDismiss = { epgVisible = false },
        )
    }

    when (activeMenu) {
        TrackMenu.Health -> healthReport?.let { report ->
            PlaybackHealthDialog(report, ::refreshHealth) {
                activeMenu = null
                healthReport = null
            }
        }
        TrackMenu.Quality -> PlaybackQualityDialog(
            mode = qualityMode,
            onSelect = { mode ->
                val current = player
                val account = accountStore.load()
                if (current != null && !exitRequested &&
                    account?.accountId == selection.accountId &&
                    account.generation == selection.accountGeneration
                ) {
                    current.trackSelectionParameters = mode.applyTo(current.trackSelectionParameters)
                    qualityMode = mode
                }
                activeMenu = null
            },
            onDismiss = { activeMenu = null },
        )
        TrackMenu.Picture -> PlaybackAspectDialog(aspectMode,
            onSelect = { aspectMode = it; activeMenu = null },
            onDismiss = { activeMenu = null })
        TrackMenu.Audio -> TrackPickerDialog(
            title = stringResource(R.string.playback_audio),
            options = audioTracks,
            automaticSelected = audioAutomatic,
            includeOff = false,
            offSelected = false,
            noTracksMessage = stringResource(R.string.playback_no_audio),
            onAutomatic = { select(C.TRACK_TYPE_AUDIO, null) },
            onOff = {},
            onTrack = { select(C.TRACK_TYPE_AUDIO, it) },
            onDismiss = { activeMenu = null },
        )
        TrackMenu.Subtitles -> TrackPickerDialog(
            title = stringResource(R.string.playback_subtitles),
            options = subtitleTracks,
            automaticSelected = subtitleAutomatic,
            includeOff = true,
            offSelected = subtitlesDisabled,
            noTracksMessage = stringResource(R.string.playback_no_subtitles),
            onAutomatic = { select(C.TRACK_TYPE_TEXT, null) },
            onOff = ::disableSubtitles,
            onTrack = { select(C.TRACK_TYPE_TEXT, it) },
            onDismiss = { activeMenu = null },
        )
        null -> Unit
    }
}

@Composable
internal fun TrackPickerDialog(
    title: String,
    options: List<EmbeddedTrackOption>,
    automaticSelected: Boolean,
    includeOff: Boolean,
    offSelected: Boolean,
    noTracksMessage: String,
    onAutomatic: () -> Unit,
    onOff: () -> Unit,
    onTrack: (EmbeddedTrackOption) -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        val firstFocus = rememberInitialFocusRequester()
        TrackPickerContent(title, options, automaticSelected, includeOff, offSelected,
            noTracksMessage, firstFocus, onAutomatic, onOff, onTrack, onDismiss)
    }
}

@Composable
internal fun TrackPickerContent(
    title: String,
    options: List<EmbeddedTrackOption>,
    automaticSelected: Boolean,
    includeOff: Boolean,
    offSelected: Boolean,
    noTracksMessage: String,
    firstFocus: FocusRequester,
    onAutomatic: () -> Unit,
    onOff: () -> Unit,
    onTrack: (EmbeddedTrackOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val selectedSuffix = stringResource(R.string.playback_selected)
    val trackOffset = if (includeOff) 2 else 1
    val selectedTrack = options.indexOfFirst { it.selected }
    val initialFocusIndex = when {
        automaticSelected -> 0
        includeOff && offSelected -> 1
        selectedTrack >= 0 -> trackOffset + selectedTrack
        else -> 0
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialFocusIndex)
    Surface(
        modifier = Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .heightIn(max = 680.dp)
            .testTag("track-picker"),
        shape = MaterialTheme.shapes.large,
        tonalElevation = 8.dp,
    ) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState())
                .testTag("track-picker-scroll").padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProductHeader(title = title, eyebrow = stringResource(R.string.product_player_options))
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                state = listState,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item {
                    FocusVisibleButton(
                        label = selectionLabel(
                            stringResource(R.string.playback_automatic),
                            automaticSelected,
                            selectedSuffix,
                        ),
                        onClick = onAutomatic,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { selected = automaticSelected }
                            .then(if (initialFocusIndex == 0) Modifier.focusRequester(firstFocus) else Modifier)
                            .testTag("track-picker-automatic"),
                    )
                }
                if (includeOff) {
                    item {
                        FocusVisibleButton(
                            label = selectionLabel(
                                stringResource(R.string.playback_off),
                                offSelected,
                                selectedSuffix,
                            ),
                            onClick = onOff,
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { selected = offSelected }
                                .then(if (initialFocusIndex == 1) Modifier.focusRequester(firstFocus) else Modifier)
                                .testTag("track-picker-off"),
                        )
                    }
                }
                itemsIndexed(options) { index, option ->
                    FocusVisibleButton(
                        label = selectionLabel(option.label, option.selected, selectedSuffix),
                        onClick = { onTrack(option) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { selected = option.selected }
                            .then(if (initialFocusIndex == trackOffset + index) Modifier.focusRequester(firstFocus) else Modifier)
                            .testTag("track-picker-option-$index"),
                    )
                }
                if (options.isEmpty()) {
                    item {
                        Text(
                            text = noTracksMessage,
                            modifier = Modifier.padding(vertical = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
            FocusVisibleButton(
                label = stringResource(R.string.playback_close),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().testTag("track-picker-close"),
            )
        }
    }
}

private fun createPlayer(
    healthTiming: PlaybackHealthTiming,
    context: android.content.Context,
    reference: SecretPlaybackReference,
    cleartextConsent: Boolean,
    section: CatalogSection,
    initialPositionMillis: Long,
    initialTrackParameters: TrackSelectionParameters?,
    qualityMode: PlaybackQualityMode,
    autoPlay: Boolean,
    onReady: (ExoPlayer, Long, Boolean) -> Unit,
    onPause: (ExoPlayer) -> Unit,
    onPlayingChanged: (ExoPlayer, Boolean) -> Unit,
    onFailure: (ExoPlayer, PlaybackException) -> Unit,
    onTracksChanged: (ExoPlayer, Tracks) -> Unit,
): ExoPlayer {
    return PlayerFactory.create(context, cleartextConsent, section)
        .apply {
            addListener(
                object : Player.Listener {
                    private var readyDispatched = false

                    override fun onEvents(player: Player, events: Player.Events) {
                        healthTiming.observe(
                            nowMillis = SystemClock.elapsedRealtime(),
                            playing = player.isPlaying,
                            buffering = player.playbackState == Player.STATE_BUFFERING,
                            playIntent = player.playWhenReady &&
                                player.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE,
                        )
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        onFailure(this@apply, error)
                    }

                    override fun onTracksChanged(tracks: Tracks) {
                        onTracksChanged(this@apply, tracks)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY && !readyDispatched) {
                            healthTiming.firstReady(SystemClock.elapsedRealtime())
                            readyDispatched = true
                            onReady(this@apply, initialPositionMillis, autoPlay)
                        }
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        if (readyDispatched) onPlayingChanged(this@apply, isPlaying)
                    }

                    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                        if (!playWhenReady && readyDispatched) onPause(this@apply)
                    }
                },
            )
            initialTrackParameters?.let { trackSelectionParameters = it }
            trackSelectionParameters = qualityMode.applyTo(trackSelectionParameters)
            setMediaItem(MediaItem.fromUri(reference.uri.toASCIIString()))
            playWhenReady = false
            prepare()
        }
}

private fun Tracks.supportedOptions(
    trackType: Int,
    fallback: String,
    displayLocale: Locale,
    parameters: TrackSelectionParameters,
): List<EmbeddedTrackOption> = groups
    .asSequence()
    .filter { it.type == trackType }
    .flatMap { group ->
        (0 until group.length).asSequence()
            .filter(group::isTrackSupported)
            .map { index ->
                val format = group.getTrackFormat(index)
                val explicitlySelected = parameters.overrides[group.mediaTrackGroup]
                    ?.trackIndices
                    ?.contains(index) == true
                EmbeddedTrackOption(
                    group = group,
                    trackIndex = index,
                    label = PlaybackTrackLabel.resolve(
                        language = format.language,
                        mediaLabel = format.label,
                        fallback = fallback,
                        displayLocale = displayLocale,
                    ),
                    selected = explicitlySelected,
                )
            }
    }
    .toList()

private fun selectionLabel(label: String, selected: Boolean, selectedSuffix: String): String =
    if (selected) "$label — $selectedSuffix" else label

internal data class EmbeddedTrackOption(
    val group: Tracks.Group,
    val trackIndex: Int,
    val label: String,
    val selected: Boolean,
)

private data class PlaybackProgressSnapshot(
    val positionMillis: Long,
    val durationMillis: Long?,
)

private enum class TrackMenu {
    Audio,
    Subtitles,
    Picture,
    Health,
    Quality,
}

@Composable
private fun PlaybackLoading(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ComposeColor.Black),
    ) {
        CircularProgressIndicator(Modifier.align(Alignment.Center))
        Text(
            text = stringResource(R.string.playback_loading),
            color = ComposeColor.White,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 88.dp),
        )
        FocusVisibleButton(
            label = stringResource(R.string.playback_back),
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(WindowInsets.safeDrawing.asPaddingValues())
                .padding(12.dp),
        )
    }
}

@Composable
private fun PlaybackFailure(
    @StringRes message: Int,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onHealth: (() -> Unit)? = null,
) {
    BackHandler(onBack = onBack)
    ProductPanel(
        modifier = modifier.padding(16.dp).widthIn(max = 520.dp).verticalScroll(rememberScrollState()),
    ) {
        ProductHeader(
            title = stringResource(R.string.product_player_recovery),
            eyebrow = "",
        )
        Text(
            text = stringResource(message),
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyLarge,
        )
        FocusVisibleButton(
            label = stringResource(R.string.playback_retry),
            onClick = onRetry,
        )
        if (onHealth != null) {
            FocusVisibleButton(
                label = stringResource(R.string.playback_health_title),
                onClick = onHealth,
                modifier = Modifier.testTag("playback-failure-health"),
            )
        }
        FocusVisibleButton(
            label = stringResource(R.string.playback_back),
            onClick = onBack,
        )
    }
}

@StringRes
private fun PlaybackReferenceFailure.messageResource(): Int = when (this) {
    PlaybackReferenceFailure.AccountChanged -> R.string.playback_error_account
    PlaybackReferenceFailure.InvalidMetadata -> R.string.playback_error_metadata
    PlaybackReferenceFailure.CleartextNotApproved -> R.string.playback_error_cleartext
}

private sealed interface PlaybackPreparation {
    data object Loading : PlaybackPreparation

    class Ready(
        val reference: SecretPlaybackReference,
        val cleartextConsent: Boolean,
        val resumePositionMillis: Long,
        val episodeSelection: EpisodePlaybackSelection? = null,
    ) : PlaybackPreparation

    data class Failure(val reason: PlaybackReferenceFailure) : PlaybackPreparation
}
