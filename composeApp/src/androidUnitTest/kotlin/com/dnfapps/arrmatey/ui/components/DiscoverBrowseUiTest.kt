package com.dnfapps.arrmatey.ui.components

import android.app.Application
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.dnfapps.arrmatey.client.paging.PagedData
import com.dnfapps.arrmatey.discover.model.DiscoverBrowseSection
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import com.dnfapps.arrmatey.discover.model.DiscoverFilterState
import com.dnfapps.arrmatey.discover.model.DiscoverListScope
import com.dnfapps.arrmatey.discover.model.DiscoverSortBy
import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.Genre
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.shared.*
import com.dnfapps.arrmatey.shared.MR
import com.dnfapps.arrmatey.ui.screens.DiscoverLoadNotice
import com.dnfapps.arrmatey.ui.sheets.DiscoverCategoryFilterSheet
import com.dnfapps.arrmatey.ui.sheets.DiscoverSavedListEditorDialog
import kotlinx.coroutines.flow.MutableStateFlow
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
        composeRule.onNodeWithTag("discover-section-tab-movies").assertIsDisplayed()
        composeRule.onNodeWithTag("discover-section-tab-series").performClick().assertIsSelected()
        composeRule.onNodeWithTag("discover-section-tab-lists").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(DiscoverBrowseSection.SERIES, selected.value) }
    }

    @Test
    fun listsCatalogShowsSourceAndOpensTheSelectedCategory() {
        var openedCategory: DiscoverCategory? = null

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverListCatalog(
                        categories = listOf(DiscoverCategory.TRENDING, DiscoverCategory.UPCOMING_SERIES),
                        onListClick = { openedCategory = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        composeRule.onNodeWithTag("discover-list-trending").assertIsDisplayed()
        composeRule.onNodeWithTag("discover-list-upcoming_series").performClick()
        composeRule.onNodeWithTag("discover-source-label").assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(DiscoverCategory.UPCOMING_SERIES, openedCategory) }
    }

    @Test
    fun emptyListsCatalogKeepsItsSourceVisible() {
        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverListCatalog(
                        categories = emptyList(),
                        onListClick = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        composeRule.onNodeWithTag("discover-list-catalog-empty").assertIsDisplayed()
        composeRule.onNodeWithTag("discover-source-label").assertIsDisplayed()
    }

    @Test
    fun personalListsExposeCreateApplyEditDeleteAndReorderActions() {
        val firstList = SavedDiscoverList(
            id = "first",
            name = "Películas de acción",
            scope = DiscoverListScope(instanceId = 1, userId = 7, source = DiscoverCategory.POPULAR_MOVIES),
            position = 0,
        )
        val secondList = firstList.copy(id = "second", name = "Acción de 2022", position = 1)
        var createCount = 0
        var openedList: SavedDiscoverList? = null
        var editedList: SavedDiscoverList? = null
        var deletedList: SavedDiscoverList? = null
        var reorderedIds: List<String>? = null

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverListCatalog(
                        categories = emptyList(),
                        onListClick = {},
                        savedLists = listOf(firstList, secondList),
                        canManagePersonalLists = true,
                        onSavedListClick = { openedList = it },
                        onCreatePersonalList = { createCount++ },
                        onEditPersonalList = { editedList = it },
                        onDeletePersonalList = { deletedList = it },
                        onReorderPersonalLists = { _, ids -> reorderedIds = ids },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }

        composeRule.onNodeWithTag("discover-create-personal-list").performClick()
        composeRule.onNodeWithTag("discover-saved-list-first").performScrollTo().performTouchInput { click() }
        composeRule.onNodeWithTag("discover-saved-list-edit-first").performScrollTo().performClick()
        composeRule.onNodeWithTag("discover-saved-list-up-second").performScrollTo().performClick()
        composeRule.onNodeWithTag("discover-saved-list-delete-first").performScrollTo().performClick()
        composeRule.onNodeWithTag("discover-confirm-delete-list-first").performClick()

        composeRule.runOnIdle {
            assertEquals(1, createCount)
            assertEquals(firstList, openedList)
            assertEquals(firstList, editedList)
            assertEquals(firstList, deletedList)
            assertEquals(listOf("second", "first"), reorderedIds)
        }
    }

    @Test
    fun savedListEditorCreatesNamedListWithSelectedSourceAndFilter() {
        var savedName: String? = null
        var savedSource: DiscoverCategory? = null
        var savedFilter: DiscoverFilterState? = null
        var savedExistingList: SavedDiscoverList? = null
        composeRule.mainClock.autoAdvance = false

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverSavedListEditorDialog(
                        existingList = null,
                        getGenresForCategory = { MutableStateFlow(emptyList<Genre>()) },
                        onDismissRequest = {},
                        onSave = { name, source, filter, existing ->
                            savedName = name
                            savedSource = source
                            savedFilter = filter
                            savedExistingList = existing
                        },
                    )
                }
            }
        }

        composeRule.onNodeWithTag("discover-saved-list-name").performTextInput("Acción 2022")
        composeRule.onNodeWithTag("discover-saved-list-source").performClick()
        composeRule.onNodeWithTag("discover-saved-list-source-popular_series").performClick()
        composeRule.onNodeWithTag("discover-saved-list-save").performClick()

        composeRule.runOnIdle {
            assertEquals("Acción 2022", savedName)
            assertEquals(DiscoverCategory.POPULAR_SERIES, savedSource)
            assertEquals(DiscoverFilterState(), savedFilter)
            assertEquals(null, savedExistingList)
        }
    }

    @Test
    fun providerFailureShowsErrorAndAllowsRetry() {
        var retryCount = 0

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverLoadNotice(
                        isOffline = false,
                        onRetry = { retryCount++ },
                    )
                }
            }
        }

        composeRule.onNodeWithText("No se ha podido cargar esta lista.").assertIsDisplayed()
        composeRule.onNodeWithText("Reintentar").performClick()
        composeRule.runOnIdle { assertEquals(1, retryCount) }
    }

    @Test
    fun categoryFilterSheetAppliesYearGenreAndRatingOptions() {
        val filterState = mutableStateOf(DiscoverFilterState())

        composeRule.setContent {
            CompositionLocalProvider(LocalInspectionMode provides true) {
                MaterialTheme {
                    DiscoverCategoryFilterSheet(
                        filterState = filterState.value,
                        genres = listOf(Genre(id = 28, name = "Acción")),
                        onFilterStateChanged = { filterState.value = it },
                        onResetFilterState = { filterState.value = DiscoverFilterState() },
                        onDismissRequest = {},
                    )
                }
            }
        }

        composeRule.onNodeWithTag("discover-filter-sort-rating").performClick()
        composeRule.onNodeWithTag("discover-filter-year").performTextInput("2026")
        composeRule.onNodeWithTag("discover-filter-genre-28").performScrollTo().performClick()
        composeRule.onNodeWithTag("discover-filter-minimum-votes-500").performScrollTo().performClick()

        composeRule.runOnIdle {
            assertEquals(DiscoverSortBy.RATING, filterState.value.sortBy)
            assertEquals(2026, filterState.value.selectedYear)
            assertEquals(28, filterState.value.selectedGenreId)
            assertEquals(500, filterState.value.minimumVoteCount)
        }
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
        composeRule
            .onNodeWithContentDescription("En la biblioteca", useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule.onNodeWithTag("discover-item-Movie-42").performClick()
        composeRule.runOnIdle { assertEquals(item, openedItem) }
    }
}
