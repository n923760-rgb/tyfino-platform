@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package dev.tyfino.foundation.ui.screen

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onNodeWithText
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.tyfino.foundation.R
import dev.tyfino.foundation.playback.MovieResumeRecord
import dev.tyfino.foundation.playback.MovieResumeRepository
import dev.tyfino.foundation.playback.MovieResumeStore
import dev.tyfino.foundation.playback.PlaybackFixtureServer
import dev.tyfino.foundation.playback.PlaybackSelection
import dev.tyfino.foundation.playback.PreviousLiveChannelController
import dev.tyfino.foundation.xtream.CatalogSection
import dev.tyfino.foundation.xtream.ProviderEndpoint
import dev.tyfino.foundation.xtream.SavedXtreamAccount
import dev.tyfino.foundation.xtream.XtreamAccountStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PlaybackLifecycleReleaseTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun repeatedPlaybackDestinationExitsCloseEachMediaConnection() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val server = PlaybackFixtureServer(instrumentation.context.assets).also { it.start() }
        val account = SavedXtreamAccount(
            accountId = "fixture-account",
            generation = 1L,
            endpoint = ProviderEndpoint(
                baseUrl = server.baseUrl(),
                isCleartext = true,
            ),
            username = "fixture",
            password = "fixture",
            cleartextConsent = true,
        )
        val accountStore = FixedAccountStore(account)
        val resumeRepository = MovieResumeRepository(accountStore, EmptyResumeStore)
        val previousLiveChannelController = PreviousLiveChannelController()
        val selection = PlaybackSelection(
            accountId = account.accountId,
            accountGeneration = account.generation,
            section = CatalogSection.Live,
            providerItemId = "42",
            containerExtension = "m3u8",
        )
        val visible = mutableStateOf(false)

        try {
            compose.setContent {
                MaterialTheme {
                    if (visible.value) {
                        PlaybackScreen(
                            selection = selection,
                            accountStore = accountStore,
                            resumeRepository = resumeRepository,
                            previousLiveChannelController = previousLiveChannelController,
                            onPreviousLive = {},
                            onBack = {},
                        )
                    }
                }
            }

            // Re-entering must create a new active connection after each previous
            // destination has released its player and closed the old connection.
            repeat(3) {
                compose.runOnIdle { visible.value = true }
                compose.waitUntil(timeoutMillis = 10_000L) {
                    server.activeSlowStreamCount() > 0
                }

                compose.runOnIdle { visible.value = false }
                compose.waitForIdle()
                compose.waitUntil(timeoutMillis = 5_000L) {
                    server.activeSlowStreamCount() == 0
                }
                assertEquals(0, server.activeSlowStreamCount())
            }
        } finally {
            server.close()
        }
    }

    @Test
    fun terminalProviderErrorOffersHealthGuidanceWithoutStartingAnotherPlayer() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        PlaybackFixtureServer(instrumentation.context.assets).use { server ->
            server.start()
            val account = SavedXtreamAccount(
                accountId = "fixture-account",
                generation = 1L,
                endpoint = ProviderEndpoint(baseUrl = server.baseUrl(), isCleartext = true),
                username = "fixture",
                password = "fixture",
                cleartextConsent = true,
            )
            val accountStore = FixedAccountStore(account)
            val resumeRepository = MovieResumeRepository(accountStore, EmptyResumeStore)
            // The synthetic server returns HTTP 404 for this absent movie.
            val selection = PlaybackSelection(account.accountId, account.generation, CatalogSection.Movies, "99999", "mp4")
            val owner = object : LifecycleOwner {
                val registry = LifecycleRegistry(this)
                override val lifecycle: Lifecycle get() = registry
            }
            compose.runOnIdle { owner.registry.currentState = Lifecycle.State.STARTED }
            compose.setContent {
                CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                    MaterialTheme {
                        PlaybackScreen(selection, accountStore, resumeRepository, PreviousLiveChannelController(), {}, {})
                    }
                }
            }
            try {
                compose.waitUntil(20_000) {
                    compose.onAllNodesWithTag("playback-failure-health").fetchSemanticsNodes().isNotEmpty()
                }
                lateinit var failedPlayer: Player
                onView(isAssignableFrom(PlayerView::class.java)).check { view, error ->
                    if (error != null) throw error
                    failedPlayer = checkNotNull((view as PlayerView).player)
                }
                compose.onNodeWithTag("playback-failure-health").performScrollTo().performClick()
                compose.onNodeWithTag("playback-health-dialog").assertExists()
                compose.onNodeWithTag("playback-health-advice-${R.string.playback_error_provider}").assertExists()
                compose.onNodeWithTag("playback-health-close").performScrollTo().performClick()
                onView(isAssignableFrom(PlayerView::class.java)).check { view, error ->
                    if (error != null) throw error
                    assertEquals(failedPlayer, (view as PlayerView).player)
                }
            } finally {
                compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
            }
        }
    }

    @Test
    fun healthPanelReadsCurrentVideoAndClosesWhenPlayerIsReleased() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        PlaybackFixtureServer(instrumentation.context.assets).use { server ->
            server.start()
            val account = SavedXtreamAccount(
                accountId = "fixture-account",
                generation = 1L,
                endpoint = ProviderEndpoint(baseUrl = server.baseUrl(), isCleartext = true),
                username = "fixture",
                password = "fixture",
                cleartextConsent = true,
            )
            val accountStore = FixedAccountStore(account)
            val resumeRepository = MovieResumeRepository(accountStore, EmptyResumeStore)
            val selection = PlaybackSelection(account.accountId, account.generation, CatalogSection.Live, "43", "m3u8")
            val channels = PreviousLiveChannelController()
            val owner = object : LifecycleOwner {
                val registry = LifecycleRegistry(this)
                override val lifecycle: Lifecycle get() = registry
            }
            compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
            compose.setContent {
                CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                    MaterialTheme {
                        PlaybackScreen(selection, accountStore, resumeRepository, channels, {}, {})
                    }
                }
            }
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("playback-screen").fetchSemanticsNodes().isNotEmpty()
            }
            compose.runOnIdle {
                owner.registry.currentState = Lifecycle.State.STARTED
                owner.registry.currentState = Lifecycle.State.CREATED
                owner.registry.currentState = Lifecycle.State.STARTED
            }
            lateinit var player: Player
            onView(isAssignableFrom(PlayerView::class.java)).check { view, error ->
                if (error != null) throw error
                player = checkNotNull((view as PlayerView).player)
            }
            compose.waitUntil(15_000) {
                var ready = false
                instrumentation.runOnMainSync { ready = player.playbackState == Player.STATE_READY }
                ready
            }
            compose.onNodeWithTag("playback-health").performClick()
            compose.onNodeWithTag("playback-health-dialog").assertExists()
            compose.onNodeWithText(instrumentation.targetContext.getString(R.string.playback_health_network)).assertExists()
            compose.onNodeWithText(instrumentation.targetContext.getString(R.string.playback_health_guidance)).assertExists()
            compose.onNodeWithText("H.264 / AVC").assertExists()
            val expected = instrumentation.targetContext.getString(R.string.playback_health_resolution_value, 96, 54)
            compose.onNodeWithText(expected).assertExists()
            compose.onNodeWithTag("playback-health-refresh").performClick()
            compose.onNodeWithText("H.264 / AVC").assertExists()
            compose.runOnIdle {
                assertFalse(player.playWhenReady)
                owner.registry.currentState = Lifecycle.State.CREATED
            }
            compose.waitUntil(5_000) {
                compose.onAllNodesWithTag("playback-health-dialog").fetchSemanticsNodes().isEmpty()
            }
        }
    }

    @Test
    fun pausedLivePlayerDoesNotReplacePreviousChannelUntilPlaying() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        PlaybackFixtureServer(instrumentation.context.assets).use { server ->
            server.start()
            val account = SavedXtreamAccount(
                accountId = "fixture-account",
                generation = 1L,
                endpoint = ProviderEndpoint(baseUrl = server.baseUrl(), isCleartext = true),
                username = "fixture",
                password = "fixture",
                cleartextConsent = true,
            )
            val accountStore = FixedAccountStore(account)
            val resumeRepository = MovieResumeRepository(accountStore, EmptyResumeStore)
            val selection = PlaybackSelection(
                accountId = account.accountId,
                accountGeneration = account.generation,
                section = CatalogSection.Live,
                providerItemId = "43",
                containerExtension = "m3u8",
            )
            val channels = PreviousLiveChannelController()
            channels.recordSuccessfullyStarted(selection.copy(providerItemId = "41"))
            channels.recordSuccessfullyStarted(selection.copy(providerItemId = "42"))
            val previousPair = channels.state.value
            val owner = object : LifecycleOwner {
                val registry = LifecycleRegistry(this)
                override val lifecycle: Lifecycle get() = registry
            }
            compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
            compose.setContent {
                CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                    MaterialTheme {
                        PlaybackScreen(selection, accountStore, resumeRepository, channels, {}, {})
                    }
                }
            }
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("playback-screen").fetchSemanticsNodes().isNotEmpty()
            }
            compose.runOnIdle {
                // Stop before the first player's asynchronous READY notification can run.
                owner.registry.currentState = Lifecycle.State.STARTED
                owner.registry.currentState = Lifecycle.State.CREATED
                owner.registry.currentState = Lifecycle.State.STARTED
            }
            lateinit var player: Player
            onView(isAssignableFrom(PlayerView::class.java)).check { view, error ->
                if (error != null) throw error
                player = checkNotNull((view as PlayerView).player)
            }
            compose.waitUntil(15_000) {
                var ready = false
                instrumentation.runOnMainSync { ready = player.playbackState == Player.STATE_READY }
                ready
            }
            compose.runOnIdle {
                assertFalse(player.playWhenReady)
                assertFalse(player.isPlaying)
                assertEquals(previousPair, channels.state.value)
                player.play()
            }
            compose.waitUntil(10_000) {
                channels.state.value.currentProviderItemId == selection.providerItemId
            }
            assertEquals("42", channels.beginPrevious(selection)?.targetProviderItemId)
            compose.onNodeWithTag("playback-previous-live").assertExists()
            compose.runOnIdle { owner.registry.currentState = Lifecycle.State.CREATED }
        }
    }
}

private class FixedAccountStore(
    private val account: SavedXtreamAccount,
) : XtreamAccountStore {
    override fun load(): SavedXtreamAccount = account
    override fun save(account: SavedXtreamAccount) = Unit
    override fun clear() = Unit
}

private object EmptyResumeStore : MovieResumeStore {
    override fun load(accountId: String, providerItemId: String): MovieResumeRecord? = null
    override fun list(accountId: String, limit: Int): List<MovieResumeRecord> = emptyList()
    override fun upsert(record: MovieResumeRecord) = Unit
    override fun delete(accountId: String, providerItemId: String) = Unit
    override fun clearAccount(accountId: String) = Unit
}
