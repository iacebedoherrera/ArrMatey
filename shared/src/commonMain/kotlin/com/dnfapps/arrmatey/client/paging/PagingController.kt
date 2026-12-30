package com.dnfapps.arrmatey.client.paging

import com.dnfapps.networking.ErrorType
import com.dnfapps.networking.NetworkException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PagingController<T : Any>(
    private val scope: CoroutineScope,
    private val keySelector: ((T) -> Any)? = null,
    private val sourceFactory: () -> PagingSource<T>,
) {
    private val _state = MutableStateFlow(PagedData<T>())
    val state: StateFlow<PagedData<T>> = _state.asStateFlow()

    private var pagingSource: PagingSource<T>? = null
    private var initialLoadJob: Job? = null
    private var loadMoreJob: Job? = null
    private var requestGeneration = 0L

    fun loadInitialPage() {
        if (_state.value.isLoading) return
        startInitialPage()
    }

    private fun startInitialPage() {
        initialLoadJob?.cancel()
        loadMoreJob?.cancel()
        val generation = ++requestGeneration
        val source = sourceFactory()
        pagingSource = source
        initialLoadJob = scope.launch {
            _state.update {
                it.copy(isLoading = true, isLoadingMore = false, error = null, isOffline = false, failedPage = null)
            }

            when (val result = source.load(1)) {
                is LoadResult.Page -> {
                    if (generation != requestGeneration) return@launch
                    val data = result.data
                    val items = if (keySelector != null) data.distinctBy(keySelector) else data
                    _state.update {
                        PagedData(
                            items = items,
                            totalItemCount = result.totalItemCount,
                            currentPage = result.currentPage,
                            hasMore = result.hasNextPage,
                            isLoading = false,
                            error = null,
                            isOffline = false,
                            failedPage = null,
                        )
                    }
                }
                is LoadResult.Error -> {
                    if (generation != requestGeneration) return@launch
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            error = formatError(result.throwable),
                            isOffline = result.throwable.isOfflineError(),
                            failedPage = 1,
                        )
                    }
                }
            }
        }
    }

    fun loadNextPage() {
        val currentState = _state.value

        if (currentState.items.isEmpty() && currentState.error != null) {
            refresh()
            return
        }

        if (!currentState.canLoadMore) return
        if (loadMoreJob?.isActive == true) return

        val source = pagingSource ?: return
        val generation = requestGeneration

        loadMoreJob = scope.launch {
            _state.update { it.copy(isLoadingMore = true, error = null, isOffline = false, failedPage = null) }

            val nextPage = currentState.currentPage + 1

            when (val result = source.load(nextPage)) {
                is LoadResult.Page -> {
                    if (generation != requestGeneration) return@launch
                    val data = result.data
                    _state.update {
                        val newItems = it.items + data
                        val items = if (keySelector != null) newItems.distinctBy(keySelector) else newItems
                        it.copy(
                            items = items,
                            currentPage = result.currentPage,
                            hasMore = result.hasNextPage,
                            isLoadingMore = false,
                            error = null,
                            isOffline = false,
                            failedPage = null,
                        )
                    }
                }
                is LoadResult.Error -> {
                    if (generation != requestGeneration) return@launch
                    _state.update {
                        it.copy(
                            isLoadingMore = false,
                            error = formatError(result.throwable, isLoadingMore = true),
                            isOffline = result.throwable.isOfflineError(),
                            failedPage = nextPage,
                        )
                    }
                }
            }
        }
    }

    fun refresh() {
        startInitialPage()
    }

    fun retry() {
        val currentState = _state.value
        if (currentState.items.isEmpty() || currentState.failedPage == 1) {
            refresh()
        } else if (currentState.error != null && currentState.failedPage != null) {
            loadNextPage()
        } else if (currentState.hasMore) {
            loadNextPage()
        } else {
            refresh()
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null, isOffline = false, failedPage = null) }
    }

    fun invalidate() {
        scope.launch {
            pagingSource?.invalidate()
        }
    }

    private fun formatError(
        throwable: Throwable,
        isLoadingMore: Boolean = false,
    ): String {
        val prefix = if (isLoadingMore) "Failed to load more" else ""

        return when (val error = throwable as? NetworkException) {
            is NetworkException -> {
                val message =
                    when (error.errorType) {
                        ErrorType.Network -> "Network error - check your connection"
                        ErrorType.Http -> "Server error - try again later"
                        ErrorType.Timeout -> "Request timed out"
                        else -> error.message ?: "Unknown error"
                    }
                if (prefix.isNotEmpty()) "$prefix - $message" else message
            }
            else -> {
                val message = throwable.message ?: "Unknown error"
                if (prefix.isNotEmpty()) "$prefix - $message" else message
            }
        }
    }

    private fun Throwable.isOfflineError(): Boolean = (this as? NetworkException)?.errorType == ErrorType.Network
}
