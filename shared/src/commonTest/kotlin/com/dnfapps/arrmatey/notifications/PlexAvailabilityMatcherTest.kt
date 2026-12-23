package com.dnfapps.arrmatey.notifications

import com.dnfapps.arrmatey.mediaserver.model.MediaServerType
import com.dnfapps.arrmatey.mediaserver.model.MediaType
import com.dnfapps.arrmatey.mediaserver.model.UnifiedMediaItem
import com.dnfapps.networking.NetworkResult
import kotlin.test.Test
import kotlin.test.assertEquals

class PlexAvailabilityMatcherTest {
    @Test
    fun `confirms one exact title type and year match`() {
        assertEquals(
            true,
            PlexAvailabilityMatcher.verifySearchResult(
                source = "radarr",
                mediaTitle = "Dune",
                mediaYear = 2024,
                result = NetworkResult.Success(listOf(item("Dune", MediaType.MOVIE, 2024))),
            ),
        )
    }

    @Test
    fun `rejects title type and year mismatches`() {
        assertEquals(
            false,
            PlexAvailabilityMatcher.verifySearchResult(
                source = "radarr",
                mediaTitle = "Dune",
                mediaYear = 2024,
                result = NetworkResult.Success(listOf(item("Dune", MediaType.MOVIE, 1984))),
            ),
        )
        assertEquals(
            false,
            PlexAvailabilityMatcher.verifySearchResult(
                source = "radarr",
                mediaTitle = "Dune",
                mediaYear = null,
                result = NetworkResult.Success(listOf(item("Dune", MediaType.SHOW, null))),
            ),
        )
    }

    @Test
    fun `does not claim availability for ambiguous or failed checks`() {
        val duplicateResults = NetworkResult.Success(
            listOf(
                item("Dune", MediaType.MOVIE, 2024, "1"),
                item("Dune", MediaType.MOVIE, 2024, "2"),
            ),
        )

        assertEquals(null, PlexAvailabilityMatcher.verifySearchResult("radarr", "Dune", 2024, duplicateResults))
        assertEquals(
            null,
            PlexAvailabilityMatcher.verifySearchResult(
                "radarr",
                "Dune",
                2024,
                NetworkResult.Error(message = "offline"),
            ),
        )
        assertEquals(
            null,
            PlexAvailabilityMatcher.verifySearchResult("radarr", null, 2024, NetworkResult.Success(emptyList())),
        )
    }

    private fun item(
        title: String,
        type: MediaType,
        year: Int?,
        id: String = "1",
    ) = UnifiedMediaItem(
        id = id,
        title = title,
        type = type,
        year = year,
        serverType = MediaServerType.Plex,
    )
}
