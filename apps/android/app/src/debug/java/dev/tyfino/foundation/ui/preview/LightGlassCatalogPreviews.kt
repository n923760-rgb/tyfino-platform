package dev.tyfino.foundation.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.tyfino.foundation.ui.components.ProductHeader
import dev.tyfino.foundation.ui.screen.CatalogBrowsePane
import dev.tyfino.foundation.ui.screen.CatalogSort
import dev.tyfino.foundation.ui.screen.HomeBrowseSections
import dev.tyfino.foundation.ui.screen.HomeHighlight
import dev.tyfino.foundation.ui.screen.HomeShowcase
import dev.tyfino.foundation.ui.theme.TyfinoTheme
import dev.tyfino.foundation.xtream.CatalogCategory
import dev.tyfino.foundation.xtream.CatalogItem
import dev.tyfino.foundation.xtream.CatalogSection
import dev.tyfino.foundation.xtream.CatalogState

/** Debug-only synthetic catalog fixtures for Light Glass visual review; no provider data. */
@Preview(name = "home-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 1200)
@Composable
internal fun HomeArabicPreview() {
    CatalogPreviewFrame {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ProductHeader(title = "TYFINO", eyebrow = "")
            HomeShowcase(
                highlights = listOf(
                    HomeHighlight(CatalogSection.Movies, previewItem("m1", "c1", "فيلم التجربة", "8.1", "2026")),
                    HomeHighlight(CatalogSection.Series, previewItem("s1", "c2", "مسلسل التجربة", "8.6", "2025")),
                ),
                onOpenMovie = {},
                onOpenSeries = {},
                allowAutomaticRotation = false,
            )
            HomeBrowseSections(onOpenCatalog = {})
        }
    }
}

@Preview(name = "movies-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun MoviesArabicPreview() {
    CatalogPreviewFrame {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
            CatalogBrowsePane(
            categories = CatalogState.Content(
                records = listOf(CatalogCategory("mc1", "أفلام مميزة", 0)),
                lastSuccessfulRefreshMillis = 0L,
                isRefreshing = false,
            ),
            selectedCategoryId = "mc1",
            selectedCategoryName = "أفلام مميزة",
            items = CatalogState.Content(
                records = listOf(
                    previewItem("m1", "mc1", "فيلم التجربة", "8.1", "2026"),
                    previewItem("m2", "mc1", "رحلة المدينة", "7.4", "2025"),
                    previewItem("m3", "mc1", "ضوء الفجر", "7.9", "2024"),
                ),
                lastSuccessfulRefreshMillis = 0L,
                isRefreshing = false,
            ),
            section = CatalogSection.Movies,
            onSelect = {},
            onRefreshCategories = {},
            onRefreshItems = {},
            onPlay = {},
            favoriteIds = setOf("m2"),
            onToggleFavorite = {},
            sortOrder = CatalogSort.Newest,
            )
        }
    }
}

@Preview(name = "series-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun SeriesArabicPreview() {
    CatalogPreviewFrame {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
            CatalogBrowsePane(
            categories = CatalogState.Content(
                records = listOf(CatalogCategory("sc1", "مسلسلات مميزة", 0)),
                lastSuccessfulRefreshMillis = 0L,
                isRefreshing = false,
            ),
            selectedCategoryId = "sc1",
            selectedCategoryName = "مسلسلات مميزة",
            items = CatalogState.Content(
                records = listOf(
                    previewItem("s1", "sc1", "مسلسل التجربة", "8.6", "2025"),
                    previewItem("s2", "sc1", "حكاية الشتاء", "7.8", "2024"),
                    previewItem("s3", "sc1", "طريق البحر", "8.2", "2023"),
                ),
                lastSuccessfulRefreshMillis = 0L,
                isRefreshing = false,
            ),
            section = CatalogSection.Series,
            onSelect = {},
            onRefreshCategories = {},
            onRefreshItems = {},
            onPlay = {},
            favoriteIds = setOf("s3"),
            onToggleFavorite = {},
            sortOrder = CatalogSort.Newest,
            )
        }
    }
}

@Preview(name = "live-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 915)
@Composable
internal fun LiveArabicPreview() {
    CatalogPreviewFrame {
        Box(Modifier.fillMaxSize().padding(16.dp)) {
            CatalogBrowsePane(
            categories = CatalogState.Content(
                records = listOf(CatalogCategory("lc1", "قنوات مباشرة", 0)),
                lastSuccessfulRefreshMillis = 0L,
                isRefreshing = false,
            ),
            selectedCategoryId = "lc1",
            selectedCategoryName = "قنوات مباشرة",
            items = CatalogState.Content(
                records = listOf(
                    previewItem("l1", "lc1", "قناة الأخبار", null, null),
                    previewItem("l2", "lc1", "قناة الرياضة", null, null),
                    previewItem("l3", "lc1", "قناة الأفلام", null, null),
                ),
                lastSuccessfulRefreshMillis = 0L,
                isRefreshing = false,
            ),
            section = CatalogSection.Live,
            onSelect = {},
            onRefreshCategories = {},
            onRefreshItems = {},
            onPlay = {},
            favoriteIds = setOf("l2"),
            onToggleFavorite = {},
            sortOrder = CatalogSort.Newest,
            )
        }
    }
}

private fun previewItem(id: String, categoryId: String, name: String, rating: String?, year: String?) =
    CatalogItem(
        providerId = id,
        categoryId = categoryId,
        name = name,
        providerOrder = 0,
        artworkUrl = null,
        rating = rating,
        releaseYear = year,
        containerExtension = null,
    )

@Preview(name = "home-dark-ar", locale = "ar", showBackground = true, widthDp = 412, heightDp = 1200)
@Composable
internal fun HomeDarkArabicPreview() {
    CatalogPreviewFrame(darkTheme = true) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ProductHeader(title = "TYFINO", eyebrow = "")
            HomeShowcase(
                highlights = listOf(
                    HomeHighlight(CatalogSection.Movies, previewItem("m1", "c1", "فيلم التجربة", "8.1", "2026")),
                    HomeHighlight(CatalogSection.Series, previewItem("s1", "c2", "مسلسل التجربة", "8.6", "2025")),
                ),
                onOpenMovie = {},
                onOpenSeries = {},
                allowAutomaticRotation = false,
            )
            HomeBrowseSections(onOpenCatalog = {})
        }
    }
}

@Composable
private fun CatalogPreviewFrame(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    TyfinoTheme(darkTheme = darkTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
            ) {
                content()
            }
        }
    }
}
