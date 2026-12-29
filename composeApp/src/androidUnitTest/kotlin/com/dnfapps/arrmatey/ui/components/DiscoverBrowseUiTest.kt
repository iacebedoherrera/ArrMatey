package com.dnfapps.arrmatey.ui.components

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dnfapps.arrmatey.client.paging.PagedData
import com.dnfapps.arrmatey.discover.model.DiscoverBrowseSection
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.screens.DiscoverListsUnavailable
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "es-rES-w420dp-h900dp")
class DiscoverBrowseUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sectionTabsExposeAllDestinationsAndChangeSelection() {
        val selected = mutableStateOf(DiscoverBrowseSection.FOR_YOU)

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverBrowseSectionTabs(
                        selectedSection = selected.value,
                        onSectionSelected = { selected.value = it },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("discover-section-tab-for_you").assertIsSelected()
        composeRule.onNodeWithTag("discover-section-tab-movies").assertExists()
        composeRule.onNodeWithTag("discover-section-tab-series").performClick().assertIsSelected()
        composeRule.onNodeWithTag("discover-section-tab-lists").assertExists()
        composeRule.runOnIdle { assertEquals(DiscoverBrowseSection.SERIES, selected.value) }
    }

    @Test
    fun unavailableListsKeepTheirSourceVisible() {
        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverListsUnavailable(modifier = Modifier.fillMaxSize())
                }
            }
        }

        composeRule.onNodeWithText("El catálogo de listas no está disponible.").assertIsDisplayed()
        composeRule.onNodeWithTag("discover-source-label").assertIsDisplayed()
    }

    @Test
    fun resultCardShowsAvailabilityAndOpensTheSelectedMedia() {
        val item =
            DiscoverResult(
                id = 42,
                mediaType = RequestType.Movie,
                title = "Película de prueba",
                inArrLibrary = true,
                hasArrFiles = true,
            )
        var openedItem: DiscoverResult? = null

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverSection(
                        title = MR.strings.popular_movies,
                        data = PagedData(items = listOf(item), totalItemCount = 1, currentPage = 1),
                        onItemClick = { openedItem = it },
                        onLoadMore = {},
                        sourceLabel = "Fuente: TMDB mediante Seerr",
                    )
                }
            }
        }

        composeRule.onNodeWithText("Fuente: TMDB mediante Seerr").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("En la biblioteca", useUnmergedTree = true).assertExists()
        composeRule.onNodeWithTag("discover-item-Movie-42").performClick()
        composeRule.runOnIdle { assertEquals(item, openedItem) }
    }
}
