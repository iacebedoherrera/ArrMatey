package com.dnfapps.arrmatey.discover.model

import com.dnfapps.arrmatey.shared.MR
import dev.icerock.moko.resources.StringResource

enum class DiscoverBrowseSection(
    val title: StringResource,
) {
    FOR_YOU(MR.strings.discover_for_you),
    MOVIES(MR.strings.movies),
    SERIES(MR.strings.series),
    LISTS(MR.strings.discover_lists);

    fun categories(visibleCategories: List<DiscoverCategory>): List<DiscoverCategory> =
        when (this) {
            FOR_YOU -> visibleCategories
            MOVIES ->
                visibleCategories.filter {
                    it == DiscoverCategory.POPULAR_MOVIES || it == DiscoverCategory.UPCOMING_MOVIES
                }
            SERIES ->
                visibleCategories.filter {
                    it == DiscoverCategory.POPULAR_SERIES || it == DiscoverCategory.UPCOMING_SERIES
                }
            LISTS -> emptyList()
        }
}
