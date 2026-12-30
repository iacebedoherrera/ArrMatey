package com.dnfapps.arrmatey.client.paging

import com.dnfapps.networking.ErrorType
import com.dnfapps.networking.NetworkException
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PagingControllerTest {
    @Test
    fun refreshFailureKeepsSessionCacheAndRetryRepeatsInitialPage() = runTest {
        var fail = false
        val requestedPages = mutableListOf<Int>()
        val controller =
            PagingController<Int>(scope = this) {
                TestPagingSource { page ->
                    requestedPages += page
                    if (fail) {
                        LoadResult.Error(NetworkException(message = "offline", errorType = ErrorType.Network))
                    } else {
                        LoadResult.Page(data = listOf(10, 20), totalItemCount = 2, currentPage = page, hasNextPage = false)
                    }
                }
            }

        controller.loadInitialPage()
        runCurrent()
        assertEquals(listOf(10, 20), controller.state.value.items)

        fail = true
        controller.refresh()
        runCurrent()

        assertEquals(listOf(10, 20), controller.state.value.items)
        assertTrue(controller.state.value.isOffline)
        assertFalse(controller.state.value.loadMoreFailed)
        assertEquals(1, controller.state.value.failedPage)

        fail = false
        controller.retry()
        runCurrent()

        assertEquals(listOf(1, 1, 1), requestedPages)
        assertEquals(listOf(10, 20), controller.state.value.items)
        assertNull(controller.state.value.error)
        assertFalse(controller.state.value.isOffline)
    }

    @Test
    fun emptyResponseAndInitialOfflineErrorHaveDifferentStates() = runTest {
        val emptyController =
            PagingController<Int>(scope = this) {
                TestPagingSource { page ->
                    LoadResult.Page(data = emptyList(), totalItemCount = 0, currentPage = page, hasNextPage = false)
                }
            }
        emptyController.loadInitialPage()
        runCurrent()

        assertTrue(emptyController.state.value.isEmpty)
        assertNull(emptyController.state.value.error)

        val offlineController =
            PagingController<Int>(scope = this) {
                TestPagingSource {
                    LoadResult.Error(NetworkException(message = "offline", errorType = ErrorType.Network))
                }
            }
        offlineController.loadInitialPage()
        runCurrent()

        assertFalse(offlineController.state.value.isEmpty)
        assertTrue(offlineController.state.value.isOffline)
        assertTrue(offlineController.state.value.error != null)
    }

    @Test
    fun failedNextPageKeepsCachedRowsAndCanBeRetried() = runTest {
        var failNextPage = true
        val requestedPages = mutableListOf<Int>()
        val controller =
            PagingController<Int>(scope = this) {
                TestPagingSource { page ->
                    requestedPages += page
                    if (page == 2 && failNextPage) {
                        LoadResult.Error(NetworkException(message = "offline", errorType = ErrorType.Network))
                    } else {
                        LoadResult.Page(data = listOf(page), totalItemCount = 2, currentPage = page, hasNextPage = page < 2)
                    }
                }
            }
        controller.loadInitialPage()
        runCurrent()

        controller.loadNextPage()
        runCurrent()
        assertEquals(listOf(1), controller.state.value.items)
        assertTrue(controller.state.value.isOffline)
        assertTrue(controller.state.value.loadMoreFailed)

        failNextPage = false
        controller.retry()
        runCurrent()

        assertEquals(listOf(1, 2, 2), requestedPages)
        assertEquals(listOf(1, 2), controller.state.value.items)
        assertNull(controller.state.value.error)
    }

    private class TestPagingSource<T : Any>(
        private val pageLoader: suspend (Int) -> LoadResult<T>,
    ) : PagingSource<T>() {
        override suspend fun load(page: Int): LoadResult<T> = pageLoader(page)
    }
}
