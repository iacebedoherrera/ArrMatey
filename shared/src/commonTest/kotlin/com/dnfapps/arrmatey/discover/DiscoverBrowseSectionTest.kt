package com.dnfapps.arrmatey.discover

import com.dnfapps.arrmatey.discover.model.DiscoverBrowseSection
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import kotlin.test.Test
import kotlin.test.assertEquals

class DiscoverBrowseSectionTest {
    @Test
    fun forYouPreservesAllVisibleCategoriesInPreferenceOrder() {
        val visible = listOf(DiscoverCategory.UPCOMING_SERIES, DiscoverCategory.TRENDING)

        assertEquals(visible, DiscoverBrowseSection.FOR_YOU.categories(visible))
    }

    @Test
    fun moviesContainsOnlyVisibleMovieCategories() {
        assertEquals(
            listOf(DiscoverCategory.UPCOMING_MOVIES, DiscoverCategory.POPULAR_MOVIES),
            DiscoverBrowseSection.MOVIES.categories(
                listOf(
                    DiscoverCategory.UPCOMING_MOVIES,
                    DiscoverCategory.UPCOMING_SERIES,
                    DiscoverCategory.POPULAR_MOVIES,
                ),
            ),
        )
    }

    @Test
    fun seriesContainsOnlyVisibleSeriesCategories() {
        assertEquals(
            listOf(DiscoverCategory.UPCOMING_SERIES, DiscoverCategory.POPULAR_SERIES),
            DiscoverBrowseSection.SERIES.categories(
                listOf(
                    DiscoverCategory.UPCOMING_SERIES,
                    DiscoverCategory.POPULAR_MOVIES,
                    DiscoverCategory.POPULAR_SERIES,
                ),
            ),
        )
    }

    @Test
    fun listsExposeVisibleCatalogCategoriesInPreferenceOrder() {
        val visible = listOf(DiscoverCategory.UPCOMING_SERIES, DiscoverCategory.TRENDING)

        assertEquals(visible, DiscoverBrowseSection.LISTS.categories(visible))
    }
}
