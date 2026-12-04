package dev.tyfino.foundation.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.tyfino.foundation.R
import dev.tyfino.foundation.playback.ContinueWatchingItem
import dev.tyfino.foundation.ui.theme.TyfinoTheme
import dev.tyfino.foundation.xtream.CatalogItem
import dev.tyfino.foundation.xtream.CatalogSection
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale
import java.text.NumberFormat
import android.view.View
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import dev.tyfino.foundation.playback.SeriesContinueWatchingItem
import dev.tyfino.foundation.xtream.SeriesEpisode
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner

@RunWith(AndroidJUnit4::class)
class HomeShowcaseTest {
    @get:Rule val compose = createComposeRule()

    @Test fun automaticRotationPausesResumesAndStopsWithTheLifecycleWithoutOpeningContent() {
        val owner = object : LifecycleOwner {
            val registry = LifecycleRegistry(this)
            override val lifecycle: Lifecycle get() = registry
        }
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.RESUMED }
        var opened: CatalogItem? = null
        val highlights = (0..9).map { HomeHighlight(CatalogSection.Movies, item("$it")) }
        compose.setContent {
            CompositionLocalProvider(LocalLifecycleOwner provides owner) {
                TyfinoTheme {
                    HomeShowcase(highlights, { opened = it }, {}, rotationIntervalMillis = 500L,
                        allowAutomaticRotation = true)
                }
            }
        }
        compose.waitUntil(5_000) {
            compose.onNodeWithTag("home-featured-title").fetchSemanticsNode().config[
                androidx.compose.ui.semantics.SemanticsProperties.Text].first().text != "Title 0"
        }
        compose.onNodeWithTag("home-showcase-pause").performClick()
        fun title() = compose.onNodeWithTag("home-featured-title").fetchSemanticsNode().config[
            androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
        val paused = title()
        Thread.sleep(1_100)
        assertEquals(paused, title())
        compose.runOnIdle { assertNull(opened) }
        compose.onNodeWithTag("home-showcase-pause").performClick()
        compose.waitUntil(5_000) { title() != paused }
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.STARTED }
        val stopped = title()
        Thread.sleep(1_100)
        assertEquals(stopped, title())
        compose.runOnIdle { owner.registry.currentState = Lifecycle.State.RESUMED }
        compose.waitUntil(5_000) { title() != stopped }
        compose.onNodeWithTag("home-showcase-pause").performClick()
        val selectedTitle = title()
        compose.onNodeWithTag("home-featured-action").performClick()
        compose.runOnIdle { assertEquals(selectedTitle, opened!!.name) }
    }

    @Test fun manualShowcaseKeepsNavigationAndOmitsAutomaticRotationControl() {
        val highlights = listOf(
            HomeHighlight(CatalogSection.Movies, item("0")),
            HomeHighlight(CatalogSection.Movies, item("1")),
        )
        var opened: CatalogItem? = null
        compose.setContent {
            TyfinoTheme {
                HomeShowcase(highlights, { opened = it }, {}, rotationIntervalMillis = 500L,
                    allowAutomaticRotation = false)
            }
        }
        compose.onNodeWithTag("home-showcase-pause").assertDoesNotExist()
        Thread.sleep(1_100)
        compose.onNodeWithTag("home-featured-title").assertTextEquals("Title 0")
        compose.onNodeWithTag("home-showcase-next").performClick()
        compose.onNodeWithTag("home-featured-title").assertTextEquals("Title 1")
        compose.onNodeWithTag("home-showcase-previous").performClick()
        compose.onNodeWithTag("home-featured-title").assertTextEquals("Title 0")
        compose.onNodeWithTag("home-featured-action").performClick()
        compose.runOnIdle { assertEquals(highlights.first().item, opened) }
    }

    @Test fun keyboardFocusStopsAutomaticRotationAndManualSelectionKeepsItsExactAction() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.setInTouchMode(false)
        try {
            var input: InputModeManager? = null
            var opened: CatalogItem? = null
            compose.setContent {
                input = LocalInputModeManager.current
                TyfinoTheme { HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies, item("movie")),
                    HomeHighlight(CatalogSection.Series, item("series"))),
                    { opened = it }, { opened = it }, rotationIntervalMillis = 500L,
                    allowAutomaticRotation = true) }
            }
            compose.runOnIdle { assertTrue(input!!.requestInputMode(InputMode.Keyboard)) }
            compose.onNodeWithTag("home-showcase-previous")
                .performSemanticsAction(SemanticsActions.RequestFocus) { it() }.assertIsFocused()
            compose.onNodeWithTag("home-showcase-next").performClick()
            val selectedTitle = compose.onNodeWithTag("home-featured-title").fetchSemanticsNode().config[
                androidx.compose.ui.semantics.SemanticsProperties.Text].first().text
            Thread.sleep(1_100)
            compose.onNodeWithTag("home-featured-title").assertTextEquals(selectedTitle)
            compose.runOnIdle { assertNull(opened) }
            compose.onNodeWithTag("home-featured-action").performClick()
            compose.runOnIdle { assertEquals(selectedTitle, opened!!.name) }
        } finally {
            instrumentation.setInTouchMode(true)
        }
    }

    @Test fun spotlightMovesBetweenMovieAndSeriesWithoutStartingPlayback() {
        var movie = ""
        var series = ""
        compose.setContent {
            TyfinoTheme {
                HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies, item("movie")),
                    HomeHighlight(CatalogSection.Series, item("series"))),
                    onOpenMovie = { movie = it.providerId }, onOpenSeries = { series = it.providerId })
            }
        }
        compose.onNodeWithText("Title movie").assertIsDisplayed()
        compose.onNodeWithTag("home-featured-action").performClick()
        compose.onNodeWithTag("home-showcase-next").assertIsDisplayed().performClick()
        compose.onNodeWithText("Title series").assertIsDisplayed()
        compose.onNodeWithTag("home-featured-action").performClick()
        compose.runOnIdle { assertEquals("movie", movie); assertEquals("series", series) }
        compose.onNodeWithTag("home-showcase-next").assertIsDisplayed().performClick()
        compose.onNodeWithText("Title movie").assertIsDisplayed()
        compose.onNodeWithTag("home-showcase-previous").assertIsDisplayed().performClick()
        compose.onNodeWithText("Title series").assertIsDisplayed()
    }

    @Test fun continueWatchingDisplaysProgressAndUsesTheResumeAction() {
        var resumed = ""
        compose.setContent {
            TyfinoTheme {
                Column {
                    HomeContinueWatching(listOf(ContinueWatchingItem(item("movie"), 42)), emptyList(),
                        onMovie = { resumed = it.providerId }, onSeries = {}, tileWidth = 128.dp)
                }
            }
        }
        compose.onNodeWithTag("home-continue-watching").assertExists()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.onNodeWithTag("home-resume-movie-movie").assertContentDescriptionEquals(
            "Title movie, ${context.getString(R.string.continue_watching_progress, 42)}")
        compose.onNodeWithTag("home-resume-movie-movie").performClick()
        compose.runOnIdle { assertEquals("movie", resumed) }
    }

    @Test fun compactArabicLargeFontKeepsShowcaseControlsReachable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resources = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
            setLocale(Locale("ar"))
        }).resources
        var opened = ""
        compose.setContent {
            CompositionLocalProvider(LocalResources provides resources,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(context.resources.displayMetrics.density, 1.6f)) {
                TyfinoTheme {
                    Column(Modifier.width(280.dp).verticalScroll(rememberScrollState())) {
                        HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies, item("movie")),
                            HomeHighlight(CatalogSection.Series, item("series"))),
                            onOpenMovie = {}, onOpenSeries = { opened = it.providerId })
                    }
                }
            }
        }
        compose.onNodeWithTag("home-featured-rating").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("home-featured-year").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag("home-showcase-next").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("home-featured-action").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("series", opened) }
    }

    @Test fun showcaseDirectionalInputSelectsAndOpensDetails() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.setInTouchMode(false)
        try {
            var host: View? = null
            var input: InputModeManager? = null
            var opened = ""
            compose.setContent {
                host = LocalView.current
                input = LocalInputModeManager.current
                TyfinoTheme {
                    HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies, item("movie")),
                        HomeHighlight(CatalogSection.Series, item("series"))),
                        onOpenMovie = { opened = it.providerId }, onOpenSeries = { opened = it.providerId })
                }
            }
            compose.waitUntil(5_000) { compose.runOnIdle { host?.hasWindowFocus() == true } }
            compose.runOnIdle { assertTrue(input!!.requestInputMode(InputMode.Keyboard)) }
            compose.waitUntil(5_000) { compose.runOnIdle { input?.inputMode == InputMode.Keyboard } }
            compose.onNodeWithTag("home-showcase-previous")
                .performSemanticsAction(SemanticsActions.RequestFocus) { it() }
                .assertIsFocused().performKeyInput { pressKey(Key.DirectionRight) }
            compose.onNodeWithTag("home-showcase-next").assertIsFocused()
                .performKeyInput { pressKey(Key.Enter) }
            compose.onNodeWithText("Title series").assertIsDisplayed()
            compose.runOnIdle { assertEquals("", opened) }
            compose.onNodeWithTag("home-showcase-next")
                .performKeyInput { pressKey(Key.DirectionUp) }
            compose.onNodeWithTag("home-featured-action").assertIsFocused()
                .performKeyInput { pressKey(Key.Enter) }
            compose.runOnIdle { assertEquals("series", opened) }
        } finally {
            instrumentation.setInTouchMode(true)
        }
    }

    @Test fun optionalMetadataFollowsSelectedMovieAndSeries() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val numbers = NumberFormat.getNumberInstance(context.resources.configuration.locales[0]).apply {
            isGroupingUsed = false
            maximumFractionDigits = 1
        }
        compose.setContent { TyfinoTheme {
            HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies, item("movie")),
                HomeHighlight(CatalogSection.Series, item("series").copy(rating = "3.5", releaseYear = "1999"))),
                onOpenMovie = {}, onOpenSeries = {})
        } }
        compose.onNodeWithTag("home-featured-rating").assertTextEquals(
            context.getString(R.string.home_showcase_rating, numbers.format(8), numbers.format(10)))
        compose.onNodeWithTag("home-featured-year").assertTextEquals(
            context.getString(R.string.home_showcase_year, numbers.format(2026)))
        compose.onNodeWithTag("home-showcase-next").performClick()
        compose.onNodeWithTag("home-featured-rating").assertTextEquals(
            context.getString(R.string.home_showcase_rating, numbers.format(3.5), numbers.format(10)))
        compose.onNodeWithTag("home-featured-year").assertTextEquals(
            context.getString(R.string.home_showcase_year, numbers.format(1999)))
    }

    @Test fun invalidOrMissingMetadataIsHiddenWithoutBlockingDetails() {
        var opened = ""
        compose.setContent { TyfinoTheme {
            HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies,
                item("invalid").copy(rating = "NaN", releaseYear = "unknown")),
                HomeHighlight(CatalogSection.Series, item("partial").copy(rating = null))),
                onOpenMovie = { opened = it.providerId }, onOpenSeries = { opened = it.providerId })
        } }
        compose.onNodeWithTag("home-featured-metadata").assertDoesNotExist()
        compose.onNodeWithTag("home-featured-action").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("invalid", opened) }
        compose.onNodeWithTag("home-showcase-next").performClick()
        compose.onNodeWithTag("home-featured-rating").assertDoesNotExist()
        compose.onNodeWithTag("home-featured-year").assertIsDisplayed()
        compose.onNodeWithTag("home-featured-action").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals("partial", opened) }
    }

    @Test fun episodeResumePreservesIdentityGenerationsAndProgressBesideMatchingMovieId() {
        val record = SeriesContinueWatchingItem(
            SeriesEpisode("fixture-account", "fixture-series", "shared", 2, 3, "Episode title",
                "mp4", 0, null, null, null, null), "Series title", 7, 11, 120_000, 300_000)
        var resumed: SeriesContinueWatchingItem? = null
        var movies = 0
        compose.setContent { TyfinoTheme {
            HomeContinueWatching(listOf(ContinueWatchingItem(item("shared"), 42)), listOf(record),
                onMovie = { movies++ }, onSeries = { resumed = it }, tileWidth = 128.dp)
        } }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.onNodeWithTag("home-resume-series-shared").assertContentDescriptionEquals(
            "Series title • Episode title, ${context.getString(R.string.continue_watching_progress, 40)}")
            .performClick()
        compose.runOnIdle { assertSame(record, resumed); assertEquals(0, movies) }
        compose.onNodeWithTag("home-resume-movie-shared").performClick()
        compose.runOnIdle { assertEquals(1, movies); assertSame(record, resumed) }
    }

    @Test fun approvedHeroShowsFullArabicTitleAtLargeFontAndKeepsDetailsAction() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resources = context.createConfigurationContext(Configuration(context.resources.configuration).apply {
            setLocale(Locale("ar"))
        }).resources
        val title = "رحلة إلى المجهول عبر الجبال والبحار بحثا عن الحكاية المفقودة"
        val featured = item("long-title").copy(name = title)
        var opened: CatalogItem? = null
        compose.setContent {
            CompositionLocalProvider(LocalResources provides resources,
                LocalLayoutDirection provides LayoutDirection.Rtl,
                LocalDensity provides Density(context.resources.displayMetrics.density, 2f)) {
                TyfinoTheme {
                    Column(Modifier.width(280.dp).verticalScroll(rememberScrollState())) {
                        HomeShowcase(listOf(HomeHighlight(CatalogSection.Movies, featured)),
                            onOpenMovie = { opened = it }, onOpenSeries = {})
                    }
                }
            }
        }
        compose.onNodeWithTag("home-featured-title").assertTextEquals(title)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action ->
                val results = mutableListOf<TextLayoutResult>()
                assertTrue(action(results))
                assertTrue("Long title must wrap beyond the former two-line limit", results.single().lineCount > 2)
                assertFalse("Full title must not overflow", results.single().hasVisualOverflow)
            }
        compose.runOnIdle { assertEquals(null, opened) }
        compose.onNodeWithTag("home-featured-action").performScrollTo().assertIsDisplayed().performClick()
        compose.runOnIdle { assertSame(featured, opened) }
    }

    private fun item(id: String) = CatalogItem(id, "category", "Title $id", 0,
        null, "8", "2026", "mp4", 1_000)
}
