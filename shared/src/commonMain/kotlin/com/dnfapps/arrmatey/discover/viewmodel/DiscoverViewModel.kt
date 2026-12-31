package com.dnfapps.arrmatey.discover.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dnfapps.arrmatey.arr.api.model.ArrMedia
import com.dnfapps.arrmatey.arr.api.model.ArrMovie
import com.dnfapps.arrmatey.arr.api.model.CalendarItem
import com.dnfapps.arrmatey.arr.api.model.hasDownloadedFiles
import com.dnfapps.arrmatey.client.paging.PagedData
import com.dnfapps.arrmatey.client.paging.PagingController
import com.dnfapps.arrmatey.compose.utils.SortOrder
import com.dnfapps.arrmatey.database.InstanceRepository
import com.dnfapps.arrmatey.datastore.DiscoverSectionPreferences
import com.dnfapps.arrmatey.datastore.PlexRecommendationConsent
import com.dnfapps.arrmatey.datastore.PreferencesStore
import com.dnfapps.arrmatey.discover.model.PersonalizedRecommendationRanker
import com.dnfapps.arrmatey.discover.model.PersonalizedRecommendationsState
import com.dnfapps.arrmatey.discover.model.RecommendationCandidate
import com.dnfapps.arrmatey.discover.model.RecommendationFallbackReason
import com.dnfapps.arrmatey.discover.model.RecommendationHistoryItem
import com.dnfapps.arrmatey.discover.model.CLEAN_TITLE_REGEX
import com.dnfapps.arrmatey.discover.model.DiscoverCatalogFiltering
import com.dnfapps.arrmatey.discover.model.DiscoverCatalogOrdering
import com.dnfapps.arrmatey.discover.model.DiscoverCategory
import com.dnfapps.arrmatey.discover.model.DiscoverFilterState
import com.dnfapps.arrmatey.discover.model.DiscoverLibraryIndex
import com.dnfapps.arrmatey.discover.model.DiscoverListScope
import com.dnfapps.arrmatey.discover.model.DiscoverMediaServerIndex
import com.dnfapps.arrmatey.discover.model.DiscoverSortBy
import com.dnfapps.arrmatey.discover.model.SavedDiscoverList
import com.dnfapps.arrmatey.discover.model.SearchResult
import com.dnfapps.arrmatey.discover.model.toCatalogQuery
import com.dnfapps.arrmatey.discover.model.toDiscoverFilterState
import com.dnfapps.arrmatey.discover.model.toSavedDiscoverFilter
import com.dnfapps.arrmatey.discover.usecase.GlobalSearchUseCase
import com.dnfapps.arrmatey.extensions.mergeWithLibrary
import com.dnfapps.arrmatey.instances.model.Instance
import com.dnfapps.arrmatey.instances.model.InstanceType
import com.dnfapps.arrmatey.instances.repository.InstanceManager
import com.dnfapps.arrmatey.instances.repository.SeerrInstanceRepository
import com.dnfapps.arrmatey.mediaserver.model.MediaType
import com.dnfapps.arrmatey.mediaserver.model.MediaServerType
import com.dnfapps.arrmatey.mediaserver.model.UnifiedMediaItem
import com.dnfapps.arrmatey.mediaserver.repository.MediaServerManager
import com.dnfapps.arrmatey.mediaserver.repository.PlexRepository
import com.dnfapps.arrmatey.model.AppLanguageLocalization
import com.dnfapps.arrmatey.seerr.api.model.DiscoverResult
import com.dnfapps.arrmatey.seerr.api.model.Genre
import com.dnfapps.arrmatey.seerr.api.model.RequestType
import com.dnfapps.arrmatey.seerr.usecase.GetDiscoverMoviesUseCase
import com.dnfapps.arrmatey.seerr.usecase.GetDiscoverTvUseCase
import com.dnfapps.arrmatey.seerr.usecase.GetGenresUseCase
import com.dnfapps.arrmatey.seerr.usecase.GetTrendingUseCase
import com.dnfapps.arrmatey.seerr.usecase.GetUpcomingMoviesUseCase
import com.dnfapps.arrmatey.seerr.usecase.GetUpcomingTvUseCase
import com.dnfapps.networking.NetworkResult
import com.dnfapps.networking.asSuccess
import com.dnfapps.networking.onSuccess
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class DiscoverViewModel(
    private val instanceManager: InstanceManager,
    private val instanceRepository: InstanceRepository,
    private val getTrendingUseCase: GetTrendingUseCase,
    private val getDiscoverMoviesUseCase: GetDiscoverMoviesUseCase,
    private val getDiscoverTvUseCase: GetDiscoverTvUseCase,
    private val getUpcomingMoviesUseCase: GetUpcomingMoviesUseCase,
    private val getUpcomingTvUseCase: GetUpcomingTvUseCase,
    private val getGenresUseCase: GetGenresUseCase,
    private val globalSearchUseCase: GlobalSearchUseCase,
    private val preferencesStore: PreferencesStore,
    private val mediaServerManager: MediaServerManager? = null,
) : ViewModel() {
    private val seerrRepository: StateFlow<SeerrInstanceRepository?> =
        instanceManager
            .getSelectedSeerrRepository()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null,
            )

    val instances: StateFlow<List<Instance>> =
        instanceRepository.allInstancesFlow
            .map { all -> all.filter { it.type == InstanceType.Seerr } }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    val selectedInstance: StateFlow<Instance?> =
        seerrRepository
            .map { it?.instance }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null,
            )

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _personalizedRecommendations = MutableStateFlow(PersonalizedRecommendationsState())
    val personalizedRecommendations: StateFlow<PersonalizedRecommendationsState> = _personalizedRecommendations.asStateFlow()

    private data class RecommendationProfileKey(val integrationId: Long, val accountId: Long)

    private var recommendationJob: Job? = null
    private var recommendationRefreshPending = false
    private var cachedRecommendationProfile: RecommendationProfileKey? = null
    private var cachedRecommendationHistory: List<RecommendationHistoryItem> = emptyList()
    private var cachedRecommendationHistoryAt: Long = 0L
    private val cachedImdbRatings = mutableMapOf<Pair<Long, Long>, Pair<Double?, Int?>>()

    private var trendingPagingController: PagingController<DiscoverResult>? = null
    private var moviesPagingController: PagingController<DiscoverResult>? = null
    private var tvPagingController: PagingController<DiscoverResult>? = null
    private var upcomingMoviesPagingController: PagingController<DiscoverResult>? = null
    private var upcomingTvPagingController: PagingController<DiscoverResult>? = null
    private var searchPagingController: PagingController<DiscoverResult>? = null
    private var searchJob: Job? = null

    private val allLibraries: StateFlow<List<ArrMedia>> =
        instanceManager
            .observeAllArrLibraries()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    val allMediaServerItems: StateFlow<List<UnifiedMediaItem>> =
        mediaServerManager?.allMediaServerItems ?: MutableStateFlow(emptyList())

    val discoverSectionPreferences: StateFlow<DiscoverSectionPreferences> =
        preferencesStore.discoverSectionPreferences
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DiscoverSectionPreferences())

    private val currentSeerrAccount: StateFlow<Pair<Long, Long>?> =
        seerrRepository
            .flatMapLatest { repository ->
                if (repository == null) {
                    flowOf(null)
                } else {
                    repository.loggedInUser.map { user ->
                        user?.id?.takeIf { it > 0 }?.let { userId -> repository.instance.id to userId }
                    }
                }
            }.distinctUntilChanged()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val canManageSavedDiscoverLists: StateFlow<Boolean> =
        currentSeerrAccount
            .map { it != null }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val savedDiscoverLists: StateFlow<List<SavedDiscoverList>> =
        currentSeerrAccount
            .flatMapLatest { account ->
                if (account == null) {
                    flowOf(emptyList())
                } else {
                    combine(
                        DiscoverCategory.entries.map { category ->
                            preferencesStore.observeDiscoverLists(
                                DiscoverListScope(account.first, account.second, category),
                            )
                        },
                    ) { lists -> lists.flatMap { it } }.onStart { emit(emptyList()) }
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val categoryFilterStates = DiscoverCategory.entries.associateWith {
        MutableStateFlow(DiscoverFilterState())
    }

    private val _movieGenres = MutableStateFlow<List<Genre>>(emptyList())
    val movieGenres: StateFlow<List<Genre>> = _movieGenres.asStateFlow()

    private val _tvGenres = MutableStateFlow<List<Genre>>(emptyList())
    val tvGenres: StateFlow<List<Genre>> = _tvGenres.asStateFlow()

    fun getGenresForCategory(category: DiscoverCategory): StateFlow<List<Genre>> = when (category) {
        DiscoverCategory.POPULAR_MOVIES, DiscoverCategory.UPCOMING_MOVIES -> movieGenres
        DiscoverCategory.POPULAR_SERIES, DiscoverCategory.UPCOMING_SERIES -> tvGenres
        DiscoverCategory.TRENDING -> combine(movieGenres, tvGenres) { movies, tvs ->
            (movies + tvs).distinctBy { it.id }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )
    }

    fun getFilterStateForCategory(category: DiscoverCategory): StateFlow<DiscoverFilterState> = categoryFilterStates[category]?.asStateFlow() ?: MutableStateFlow(DiscoverFilterState()).asStateFlow()

    fun updateFilterStateForCategory(category: DiscoverCategory, state: DiscoverFilterState) {
        val filterState = categoryFilterStates[category] ?: return
        val previousState = filterState.value
        if (previousState == state) return

        filterState.value = state
        if (
            previousState.selectedGenreId != state.selectedGenreId ||
            previousState.selectedYear != state.selectedYear ||
            previousState.sortBy != state.sortBy ||
            previousState.sortOrder != state.sortOrder ||
            previousState.minimumVoteCount != state.minimumVoteCount ||
            previousState.selectedLanguage != state.selectedLanguage
        ) {
            when (category) {
                DiscoverCategory.POPULAR_MOVIES -> moviesPagingController?.refresh()
                DiscoverCategory.POPULAR_SERIES -> tvPagingController?.refresh()
                else -> Unit
            }
        }
    }

    fun resetFilterStateForCategory(category: DiscoverCategory) {
        updateFilterStateForCategory(category, DiscoverFilterState())
    }

    fun getDiscoverListScope(category: DiscoverCategory): DiscoverListScope? = currentSeerrAccount.value?.let { (instanceId, userId) -> DiscoverListScope(instanceId, userId, category) }

    fun applySavedDiscoverList(list: SavedDiscoverList): Boolean {
        if (getDiscoverListScope(list.scope.source) != list.scope) return false
        updateFilterStateForCategory(list.scope.source, list.filter.toDiscoverFilterState())
        return true
    }

    suspend fun saveDiscoverList(
        name: String,
        source: DiscoverCategory,
        filter: DiscoverFilterState,
        existingList: SavedDiscoverList? = null,
    ): Boolean {
        val listScope = getDiscoverListScope(source) ?: return false
        if (existingList != null && existingList.scope != listScope) return false
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return false

        val savedList = existingList?.copy(
            name = trimmedName,
            filter = filter.toSavedDiscoverFilter(),
        ) ?: SavedDiscoverList(
            id = "discover-${Random.nextLong().toULong().toString(16)}",
            name = trimmedName,
            scope = listScope,
            filter = filter.toSavedDiscoverFilter(),
            position = (savedDiscoverLists.value.filter { it.scope == listScope }.maxOfOrNull { it.position } ?: -1) + 1,
        )
        preferencesStore.saveDiscoverList(savedList)
        return true
    }

    suspend fun deleteDiscoverList(list: SavedDiscoverList): Boolean {
        if (getDiscoverListScope(list.scope.source) != list.scope) return false
        preferencesStore.deleteDiscoverList(list.id, list.scope)
        return true
    }

    suspend fun reorderDiscoverLists(
        source: DiscoverCategory,
        orderedIds: List<String>,
    ): Boolean {
        val listScope = getDiscoverListScope(source) ?: return false
        preferencesStore.reorderDiscoverLists(listScope, orderedIds)
        return true
    }

    private fun enrichItems(
        items: List<DiscoverResult>,
        mediaServerItems: List<UnifiedMediaItem>,
        arrLibraries: List<ArrMedia>,
    ): List<DiscoverResult> {
        val libraryIndex = DiscoverLibraryIndex(arrLibraries)
        val serverIndex = DiscoverMediaServerIndex(mediaServerItems)
        return items.map { item ->
            val expectedMediaType = when (item.mediaType) {
                RequestType.Movie -> MediaType.MOVIE
                RequestType.Tv -> MediaType.SHOW
                RequestType.Person -> MediaType.UNKNOWN
            }
            val year = (item.releaseDate ?: item.firstAirDate)?.take(4)?.toIntOrNull()
            val mediaServerMatch = serverIndex.findMatch(
                tmdbId = item.id,
                tvdbId = item.mediaInfo?.tvdbId,
                title = item.displayTitle,
                year = year,
                mediaType = expectedMediaType,
            )

            val cleanTitle = item.displayTitle.takeIf { it.isNotBlank() }?.replace(CLEAN_TITLE_REGEX, "")?.lowercase()
            val arrMatch = when (item.mediaType) {
                RequestType.Movie -> {
                    libraryIndex.findMovie(
                        tmdbId = item.id,
                        mediaInfoTmdbId = item.mediaInfo?.tmdbId,
                        cleanTitle = cleanTitle,
                    )
                }
                RequestType.Tv -> {
                    libraryIndex.findSeries(
                        tmdbId = item.id,
                        tvdbId = item.mediaInfo?.tvdbId,
                        mediaInfoTmdbId = item.mediaInfo?.tmdbId,
                        mediaInfoTvdbId = item.mediaInfo?.tvdbId,
                        cleanTitle = cleanTitle,
                    )
                }
                RequestType.Person -> null
            }

            item.copy(
                mediaServerItem = mediaServerMatch,
                inArrLibrary = arrMatch != null,
                hasArrFiles = arrMatch?.hasDownloadedFiles == true,
            )
        }
    }

    private fun sortDiscoverItems(
        items: List<DiscoverResult>,
        sortBy: DiscoverSortBy,
        sortOrder: SortOrder,
    ): List<DiscoverResult> = DiscoverCatalogOrdering.sort(items, sortBy, sortOrder)

    private fun enrichAndFilter(
        sourceFlow: StateFlow<PagedData<DiscoverResult>>,
        category: DiscoverCategory,
    ): StateFlow<PagedData<DiscoverResult>> = combine(
        sourceFlow,
        allMediaServerItems,
        allLibraries,
        discoverSectionPreferences,
        getFilterStateForCategory(category),
    ) { pagedData, mediaServerItems, arrLibraries, prefs, categoryFilter ->
        val enrichedItems = enrichItems(pagedData.items, mediaServerItems, arrLibraries)

        val catalogFilteredItems = DiscoverCatalogFiltering.apply(enrichedItems, categoryFilter)
        val filteredItems = catalogFilteredItems.filter { item ->
            val shouldHide = prefs.hideInLibraryContent || categoryFilter.hideInLibrary
            if (shouldHide && item.isAvailableInLibrary) return@filter false
            true
        }
        val orderedItems = sortDiscoverItems(filteredItems, categoryFilter.sortBy, categoryFilter.sortOrder)

        pagedData.copy(items = orderedItems)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PagedData(),
    )

    fun getRawItemsForCategory(category: DiscoverCategory): StateFlow<List<DiscoverResult>> {
        val rawFlow = when (category) {
            DiscoverCategory.TRENDING -> _trendingState
            DiscoverCategory.POPULAR_MOVIES -> _moviesState
            DiscoverCategory.POPULAR_SERIES -> _tvState
            DiscoverCategory.UPCOMING_MOVIES -> _upcomingMoviesState
            DiscoverCategory.UPCOMING_SERIES -> _upcomingTvState
        }
        return combine(
            rawFlow,
            allMediaServerItems,
            allLibraries,
        ) { pagedData, mediaServerItems, arrLibraries ->
            enrichItems(pagedData.items, mediaServerItems, arrLibraries)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )
    }

    private val _trendingState = MutableStateFlow(PagedData<DiscoverResult>())
    val trendingState: StateFlow<PagedData<DiscoverResult>> = enrichAndFilter(_trendingState, DiscoverCategory.TRENDING)

    private val _moviesState = MutableStateFlow(PagedData<DiscoverResult>())
    val moviesState: StateFlow<PagedData<DiscoverResult>> = enrichAndFilter(_moviesState, DiscoverCategory.POPULAR_MOVIES)

    private val _tvState = MutableStateFlow(PagedData<DiscoverResult>())
    val tvState: StateFlow<PagedData<DiscoverResult>> = enrichAndFilter(_tvState, DiscoverCategory.POPULAR_SERIES)

    private val _upcomingMoviesState = MutableStateFlow(PagedData<DiscoverResult>())
    val upcomingMoviesState: StateFlow<PagedData<DiscoverResult>> = enrichAndFilter(_upcomingMoviesState, DiscoverCategory.UPCOMING_MOVIES)

    private val _upcomingTvState = MutableStateFlow(PagedData<DiscoverResult>())
    val upcomingTvState: StateFlow<PagedData<DiscoverResult>> = enrichAndFilter(_upcomingTvState, DiscoverCategory.UPCOMING_SERIES)

    val isInitialLoading: StateFlow<Boolean> =
        combine(
            _trendingState,
            _moviesState,
            _tvState,
            _upcomingMoviesState,
            _upcomingTvState,
            discoverSectionPreferences,
        ) { flows ->
            @Suppress("UNCHECKED_CAST")
            val trending = flows[0] as PagedData<DiscoverResult>

            @Suppress("UNCHECKED_CAST")
            val movies = flows[1] as PagedData<DiscoverResult>

            @Suppress("UNCHECKED_CAST")
            val tv = flows[2] as PagedData<DiscoverResult>

            @Suppress("UNCHECKED_CAST")
            val upcomingMovies = flows[3] as PagedData<DiscoverResult>

            @Suppress("UNCHECKED_CAST")
            val upcomingTv = flows[4] as PagedData<DiscoverResult>
            val prefs = flows[5] as DiscoverSectionPreferences

            val visible = prefs.visibleCategories.toSet()
            val statesMap =
                mapOf(
                    DiscoverCategory.TRENDING to trending,
                    DiscoverCategory.POPULAR_MOVIES to movies,
                    DiscoverCategory.POPULAR_SERIES to tv,
                    DiscoverCategory.UPCOMING_MOVIES to upcomingMovies,
                    DiscoverCategory.UPCOMING_SERIES to upcomingTv,
                )
            visible.any { category ->
                val state = statesMap[category]
                state != null && state.isLoading && state.items.isEmpty()
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false,
        )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchState = MutableStateFlow<List<SearchResult>>(emptyList())

    val searchState: StateFlow<List<SearchResult>> =
        combine(_searchState, allLibraries) { results, libraries ->
            val libraryIndex = DiscoverLibraryIndex(libraries)
            results.map { result ->
                when (result) {
                    is SearchResult.ArrMediaResult -> {
                        val merged = listOf(result.media).mergeWithLibrary(libraries).first()
                        result.copy(media = merged)
                    }

                    is SearchResult.SeerrMediaResult -> {
                        val tmdbId = result.result.id
                        val cleanTitle =
                            result.result.displayTitle
                                .takeIf { it.isNotBlank() }
                                ?.replace(CLEAN_TITLE_REGEX, "")
                                ?.lowercase()
                        val match =
                            if (result.result.mediaType == RequestType.Movie) {
                                libraryIndex.findMovie(tmdbId = tmdbId, cleanTitle = cleanTitle)
                            } else if (result.result.mediaType == RequestType.Tv) {
                                libraryIndex.findSeries(tmdbId = tmdbId, cleanTitle = cleanTitle)
                            } else {
                                null
                            }

                        if (match != null) {
                            val instanceId =
                                (match as? ArrMovie)?.instanceId
                                    ?: (match as? CalendarItem)?.instanceId
                                    ?: instanceManager
                                        .getAllArrRepositories()
                                        .firstOrNull { repo ->
                                            repo.library.value
                                                ?.asSuccess()
                                                ?.data
                                                ?.any { it.id == match.id } == true
                                        }?.instance
                                        ?.id
                            SearchResult.ArrMediaResult(
                                media = match,
                                instanceId = instanceId,
                                originalRank = result.originalRank,
                            )
                        } else {
                            result
                        }
                    }

                    is SearchResult.SeerrPersonResult -> result
                    is SearchResult.MediaServerResult -> result
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    val searchShowBanners: StateFlow<Boolean> =
        preferencesStore.searchShowBanners
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = false,
            )

    init {
        observeRepository()
        observeSearchQuery()
        observeLanguageChanges()
        observeRecommendationIntegration()
    }

    private fun observeRecommendationIntegration() {
        val manager = mediaServerManager ?: return
        viewModelScope.launch {
            manager.activeRepositories
                .map { repositories -> repositories.firstOrNull { it.serverType == MediaServerType.Plex }?.integration }
                .distinctUntilChanged()
                .collect { integration ->
                    recommendationRefreshPending = false
                    recommendationJob?.cancel()
                    clearCachedRecommendationHistory()
                    _personalizedRecommendations.value = fallbackRecommendationState(
                        reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                        canEnableConsent = integration != null,
                    )
                }
        }
    }

    private fun observeLanguageChanges() {
        viewModelScope.launch {
            AppLanguageLocalization.currentSeerrLanguageCodeFlow
                .drop(1)
                .collectLatest {
                    _movieGenres.value = emptyList()
                    _tvGenres.value = emptyList()

                    seerrRepository.value?.let { repo ->
                        getGenresUseCase.getMovieGenres(repo).onSuccess { genres ->
                            _movieGenres.value = genres
                        }
                        getGenresUseCase.getTvGenres(repo).onSuccess { genres ->
                            _tvGenres.value = genres
                        }
                    }

                    trendingPagingController?.refresh()
                    moviesPagingController?.refresh()
                    tvPagingController?.refresh()
                    upcomingMoviesPagingController?.refresh()
                    upcomingTvPagingController?.refresh()

                    _searchQuery.value.takeIf { it.isNotBlank() }?.let(::performSearch)
                }
        }
    }

    private fun observeRepository() {
        viewModelScope.launch {
            seerrRepository.collectLatest { repo ->
                if (repo != null) {
                    this@launch.launch {
                        getGenresUseCase.getMovieGenres(repo).onSuccess { genres ->
                            _movieGenres.value = genres
                        }
                        getGenresUseCase.getTvGenres(repo).onSuccess { genres ->
                            _tvGenres.value = genres
                        }
                    }
                    this@launch.launch {
                        val controller =
                            getTrendingUseCase.createPagingController(repo, viewModelScope)
                        trendingPagingController = controller
                        controller.loadInitialPage()
                        controller.state.collect {
                            _trendingState.value = it
                        }
                    }
                    this@launch.launch {
                        val controller =
                            getDiscoverMoviesUseCase.createPagingController(repo, viewModelScope) {
                                categoryFilterStates.getValue(DiscoverCategory.POPULAR_MOVIES).value.toCatalogQuery()
                            }
                        moviesPagingController = controller
                        controller.loadInitialPage()
                        controller.state.collect {
                            _moviesState.value = it
                        }
                    }
                    this@launch.launch {
                        val controller =
                            getDiscoverTvUseCase.createPagingController(repo, viewModelScope) {
                                categoryFilterStates.getValue(DiscoverCategory.POPULAR_SERIES).value.toCatalogQuery()
                            }
                        tvPagingController = controller
                        controller.loadInitialPage()
                        controller.state.collect {
                            _tvState.value = it
                        }
                    }
                    this@launch.launch {
                        val controller =
                            getUpcomingMoviesUseCase.createPagingController(repo, viewModelScope)
                        upcomingMoviesPagingController = controller
                        controller.loadInitialPage()
                        controller.state.collect {
                            _upcomingMoviesState.value = it
                        }
                    }
                    this@launch.launch {
                        val controller =
                            getUpcomingTvUseCase.createPagingController(repo, viewModelScope)
                        upcomingTvPagingController = controller
                        controller.loadInitialPage()
                        controller.state.collect {
                            _upcomingTvState.value = it
                        }
                    }
                } else {
                    trendingPagingController = null
                    moviesPagingController = null
                    tvPagingController = null
                    upcomingMoviesPagingController = null
                    upcomingTvPagingController = null
                    _trendingState.value = PagedData()
                    _moviesState.value = PagedData()
                    _tvState.value = PagedData()
                    _upcomingMoviesState.value = PagedData()
                    _upcomingTvState.value = PagedData()
                }
            }
        }
    }

    private fun observeSearchQuery() {
        viewModelScope.launch {
            searchQuery
                .debounce(500.milliseconds)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.isNotEmpty()) {
                        performSearch(query)
                    } else {
                        searchJob?.cancel()
                        _searchState.value = emptyList()
                        _isSearching.value = false
                    }
                }
        }
    }

    private fun performSearch(query: String) {
        searchJob?.cancel()
        searchJob =
            viewModelScope.launch {
                _isSearching.value = true
                _searchState.value = emptyList()
                globalSearchUseCase(query).collect { results ->
                    _searchState.value = results
                }
                _isSearching.value = false
            }
    }

    fun updateSearchQuery(query: String) {
        if (_searchQuery.value != query) {
            searchJob?.cancel()
            _isSearching.value = false
            _searchQuery.value = query
            if (query.isEmpty()) {
                _searchState.value = emptyList()
            }
        }
    }

    fun loadNextTrendingPage() {
        trendingPagingController?.loadNextPage()
    }

    fun loadNextMoviesPage() {
        moviesPagingController?.loadNextPage()
    }

    fun loadNextTvPage() {
        tvPagingController?.loadNextPage()
    }

    fun loadNextUpcomingMoviesPage() {
        upcomingMoviesPagingController?.loadNextPage()
    }

    fun loadNextUpcomingTvPage() {
        upcomingTvPagingController?.loadNextPage()
    }

    fun getStateForCategory(category: DiscoverCategory): StateFlow<PagedData<DiscoverResult>> = when (category) {
        DiscoverCategory.TRENDING -> trendingState
        DiscoverCategory.POPULAR_MOVIES -> moviesState
        DiscoverCategory.POPULAR_SERIES -> tvState
        DiscoverCategory.UPCOMING_MOVIES -> upcomingMoviesState
        DiscoverCategory.UPCOMING_SERIES -> upcomingTvState
    }

    fun loadNextPageForCategory(category: DiscoverCategory) {
        when (category) {
            DiscoverCategory.TRENDING -> loadNextTrendingPage()
            DiscoverCategory.POPULAR_MOVIES -> loadNextMoviesPage()
            DiscoverCategory.POPULAR_SERIES -> loadNextTvPage()
            DiscoverCategory.UPCOMING_MOVIES -> loadNextUpcomingMoviesPage()
            DiscoverCategory.UPCOMING_SERIES -> loadNextUpcomingTvPage()
        }
    }

    fun retryCategory(category: DiscoverCategory) {
        when (category) {
            DiscoverCategory.TRENDING -> trendingPagingController?.retry()
            DiscoverCategory.POPULAR_MOVIES -> moviesPagingController?.retry()
            DiscoverCategory.POPULAR_SERIES -> tvPagingController?.retry()
            DiscoverCategory.UPCOMING_MOVIES -> upcomingMoviesPagingController?.retry()
            DiscoverCategory.UPCOMING_SERIES -> upcomingTvPagingController?.retry()
        }
    }

    private fun recommendationCandidates(): List<DiscoverResult> =
        (trendingState.value.items + moviesState.value.items + tvState.value.items)
            .distinctBy { it.mediaType to it.id }

    private fun currentPlexRepository(): PlexRepository? =
        mediaServerManager?.getRepository(MediaServerType.Plex) as? PlexRepository

    fun refreshPersonalizedRecommendations(forceRefresh: Boolean = false) {
        if (recommendationJob?.isActive == true) {
            if (!forceRefresh) {
                if (!recommendationRefreshPending) {
                    recommendationRefreshPending = true
                    recommendationJob?.invokeOnCompletion {
                        if (recommendationRefreshPending) {
                            recommendationRefreshPending = false
                            refreshPersonalizedRecommendations()
                        }
                    }
                }
                return
            }
            recommendationRefreshPending = false
            recommendationJob?.cancel()
        }
        recommendationJob = viewModelScope.launch {
            val repository = currentPlexRepository()
            if (repository == null) {
                clearCachedRecommendationHistory()
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                    canEnableConsent = false,
                )
                return@launch
            }

            _personalizedRecommendations.value = fallbackRecommendationState(
                reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                canEnableConsent = true,
            ).copy(isLoading = true)
            val identityResult = repository.getValidatedAccountIdentity()
            val identity = (identityResult as? NetworkResult.Success)?.data
            val accountId = identity?.accountId
            if (accountId == null) {
                clearCachedRecommendationHistory()
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                    canEnableConsent = true,
                )
                return@launch
            }

            val profileKey = RecommendationProfileKey(repository.integration.id, accountId)
            if (cachedRecommendationProfile != profileKey) {
                clearCachedRecommendationHistory()
                cachedRecommendationProfile = profileKey
            }
            val consent = PlexRecommendationConsent(repository.integration.id, accountId) in
                preferencesStore.plexRecommendationConsents.first()
            if (!consent) {
                clearCachedRecommendationHistory()
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.CONSENT_REQUIRED,
                    profileDisplayName = identity.displayName,
                    profileAccountId = accountId,
                    canEnableConsent = true,
                )
                return@launch
            }

            val seerr = seerrRepository.value
            if (seerr != null) {
                if (_movieGenres.value.isEmpty()) {
                    getGenresUseCase.getMovieGenres(seerr).onSuccess { _movieGenres.value = it }
                }
                if (_tvGenres.value.isEmpty()) {
                    getGenresUseCase.getTvGenres(seerr).onSuccess { _tvGenres.value = it }
                }
            }

            val nowMillis = Clock.System.now().toEpochMilliseconds()
            val history = if (!forceRefresh && cachedRecommendationHistoryAt > 0L && nowMillis - cachedRecommendationHistoryAt < 15 * 60 * 1000L) {
                cachedRecommendationHistory
            } else {
                val loadedHistory = readRecommendationHistory(repository, accountId)
                if (loadedHistory == null) {
                    clearCachedRecommendationHistory()
                    _personalizedRecommendations.value = fallbackRecommendationState(
                        reason = RecommendationFallbackReason.HISTORY_UNAVAILABLE,
                        profileDisplayName = identity.displayName,
                        profileAccountId = accountId,
                        consentEnabled = true,
                        canEnableConsent = true,
                    )
                    return@launch
                }
                cachedRecommendationHistory = loadedHistory
                cachedRecommendationHistoryAt = nowMillis
                loadedHistory
            }

            if (history.size < PersonalizedRecommendationRanker.MIN_HISTORY_ITEMS ||
                history.none { it.genreIds.isNotEmpty() || it.personIds.isNotEmpty() }
            ) {
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.INSUFFICIENT_HISTORY,
                    profileDisplayName = identity.displayName,
                    profileAccountId = accountId,
                    consentEnabled = true,
                    canEnableConsent = true,
                    history = history,
                )
                return@launch
            }

            val candidates = recommendationCandidates()
            val imdbRatings = if (seerr == null) emptyMap() else loadImdbRatings(seerr, candidates)
            val ranked = PersonalizedRecommendationRanker.rank(
                candidates = candidates.map { candidate ->
                    val rating = imdbRatings[candidate.id]
                    RecommendationCandidate(
                        media = candidate,
                        imdbScore = rating?.first,
                        imdbVoteCount = rating?.second,
                    )
                },
                history = history,
                nowEpochSeconds = Clock.System.now().epochSeconds,
            )
            _personalizedRecommendations.value = if (ranked.isEmpty()) {
                fallbackRecommendationState(
                    reason = RecommendationFallbackReason.GENERAL_CATALOG,
                    profileDisplayName = identity.displayName,
                    profileAccountId = accountId,
                    consentEnabled = true,
                    canEnableConsent = true,
                    history = history,
                )
            } else {
                PersonalizedRecommendationsState(
                    items = ranked,
                    isPersonalized = true,
                    profileDisplayName = identity.displayName,
                    profileAccountId = accountId,
                    consentEnabled = true,
                    canEnableConsent = true,
                    fallbackReason = RecommendationFallbackReason.GENERAL_CATALOG,
                )
            }
        }
    }

    fun setPersonalizedRecommendationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            val repository = currentPlexRepository()
            if (!enabled) {
                recommendationRefreshPending = false
                recommendationJob?.cancel()
                val profileName = _personalizedRecommendations.value.profileDisplayName
                val profileAccountId = _personalizedRecommendations.value.profileAccountId
                clearCachedRecommendationHistory()
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.CONSENT_REQUIRED,
                    profileDisplayName = profileName,
                    profileAccountId = profileAccountId,
                    canEnableConsent = repository != null,
                )

                val integrationId = repository?.integration?.id
                if (integrationId != null && integrationId > 0) {
                    val currentAccountId = (repository.getValidatedAccountIdentity() as? NetworkResult.Success)?.data?.accountId
                    preferencesStore.plexRecommendationConsents.first()
                        .filter {
                            it.integrationId == integrationId &&
                                (currentAccountId == null || it.accountId == currentAccountId)
                        }
                        .forEach { consent ->
                            preferencesStore.setPlexRecommendationConsent(
                                integrationId = consent.integrationId,
                                accountId = consent.accountId,
                                enabled = false,
                            )
                        }
                }
                return@launch
            }

            if (repository == null) {
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                    canEnableConsent = false,
                )
                return@launch
            }
            _personalizedRecommendations.value = fallbackRecommendationState(
                reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                canEnableConsent = true,
            ).copy(isLoading = true)
            val identity = (repository.getValidatedAccountIdentity() as? NetworkResult.Success)?.data
            val accountId = identity?.accountId
            if (accountId == null) {
                _personalizedRecommendations.value = fallbackRecommendationState(
                    reason = RecommendationFallbackReason.IDENTITY_UNVERIFIED,
                    canEnableConsent = true,
                )
                return@launch
            }
            preferencesStore.setPlexRecommendationConsent(repository.integration.id, accountId, true)
            refreshPersonalizedRecommendations(forceRefresh = true)
        }
    }

    private suspend fun readRecommendationHistory(
        repository: PlexRepository,
        accountId: Long,
    ): List<RecommendationHistoryItem>? {
        val page = (repository.getPlaybackHistoryPage(accountId = accountId, size = 100) as? NetworkResult.Success)?.data
            ?: return null
        val supportedEvents = page.events
            .filter {
                (it.type == "movie" || it.type == "episode" || it.type == "show") &&
                    !it.metadataRatingKey.isNullOrBlank()
            }
            .distinctBy { it.metadataRatingKey }
            .take(40)
        if (supportedEvents.isEmpty()) return emptyList()

        val semaphore = Semaphore(5)
        val metadataResults = coroutineScope {
            supportedEvents.map { event ->
                async {
                    val ratingKey = event.metadataRatingKey ?: return@async null
                    val metadata = semaphore.withPermit {
                        (repository.getPlaybackMetadata(ratingKey) as? NetworkResult.Success)?.data
                    } ?: return@async null
                    event to metadata
                }
            }.awaitAll()
        }
        if (metadataResults.any { it == null }) return null

        return metadataResults.mapNotNull { result ->
            result ?: return@mapNotNull null
            val (event, metadata) = result
            val mediaType = when (metadata.type ?: event.type) {
                "movie" -> RequestType.Movie
                "episode", "show" -> RequestType.Tv
                else -> return@mapNotNull null
            }
            val tmdbId = metadata.extractTmdbId() ?: event.guid?.let(::parseTmdbGuid)
            val viewedAt = event.viewedAt ?: metadata.lastViewedAt?.toLong()
            if (tmdbId == null || tmdbId <= 0L || viewedAt == null) return@mapNotNull null
            val genreIds = metadata.genres.mapNotNull { genre ->
                genre.tag?.let { genreIdFor(it, mediaType) }
            }.toSet()
            RecommendationHistoryItem(
                mediaType = mediaType,
                tmdbId = tmdbId,
                genreIds = genreIds,
                viewedAtEpochSeconds = viewedAt,
            )
        }.distinctBy { it.mediaType to it.tmdbId }
    }

    private fun parseTmdbGuid(guid: String): Long? = when {
        guid.startsWith("tmdb://") -> guid.removePrefix("tmdb://").substringBefore('?').toLongOrNull()
        guid.contains("themoviedb://") -> guid.substringAfter("themoviedb://").substringBefore('?').toLongOrNull()
        else -> null
    }

    private fun genreIdFor(
        genreName: String,
        mediaType: RequestType,
    ): Int? {
        val normalizedName = genreName.trim().lowercase()
        val genres = if (mediaType == RequestType.Movie) _movieGenres.value else _tvGenres.value
        val currentGenreId = genres.firstOrNull { it.name.trim().equals(normalizedName, ignoreCase = true) }?.id
        if (currentGenreId != null && currentGenreId in 1..Int.MAX_VALUE.toLong()) return currentGenreId.toInt()
        val canonicalIds = if (mediaType == RequestType.Movie) PLEX_MOVIE_GENRE_IDS else PLEX_TV_GENRE_IDS
        return canonicalIds[normalizedName]
    }

    private suspend fun loadImdbRatings(
        repository: SeerrInstanceRepository,
        candidates: List<DiscoverResult>,
    ): Map<Long, Pair<Double?, Int?>> {
        val topMovieCandidates = candidates
            .filter { it.mediaType == RequestType.Movie && !it.isAvailableInLibrary }
            .sortedByDescending { it.popularity }
            .distinctBy { it.id }
            .take(8)
        val semaphore = Semaphore(4)
        val results = coroutineScope {
            topMovieCandidates.map { candidate ->
                async {
                    val key = repository.instance.id to candidate.id
                    val cached = cachedImdbRatings[key]
                    if (cached != null) return@async candidate.id to cached
                    val rating = semaphore.withPermit {
                        when (val response = repository.getMovieRatings(candidate.id)) {
                            is NetworkResult.Success -> response.data.imdb?.let {
                                it.criticsScore.toDouble() to it.criticsScoreCount
                            } ?: (null to null)
                            else -> null to null
                        }
                    }
                    candidate.id to rating
                }
            }.awaitAll()
        }
        results.forEach { (tmdbId, rating) -> cachedImdbRatings[repository.instance.id to tmdbId] = rating }
        return results.toMap()
    }

    private fun clearCachedRecommendationHistory() {
        cachedRecommendationProfile = null
        cachedRecommendationHistory = emptyList()
        cachedRecommendationHistoryAt = 0L
    }

    private fun fallbackRecommendationState(
        reason: RecommendationFallbackReason,
        profileDisplayName: String? = null,
        profileAccountId: Long? = null,
        consentEnabled: Boolean = false,
        canEnableConsent: Boolean,
        history: List<RecommendationHistoryItem> = emptyList(),
    ): PersonalizedRecommendationsState = PersonalizedRecommendationsState(
        items = PersonalizedRecommendationRanker.fallback(recommendationCandidates(), history = history),
        isPersonalized = false,
        profileDisplayName = profileDisplayName,
        profileAccountId = profileAccountId,
        consentEnabled = consentEnabled,
        canEnableConsent = canEnableConsent,
        fallbackReason = reason,
    )

    fun updateDiscoverSectionPreferences(prefs: DiscoverSectionPreferences) {
        preferencesStore.saveDiscoverSectionPreferences(prefs)
    }

    fun resetDiscoverSectionPreferences() {
        preferencesStore.resetDiscoverSectionPreferences()
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            mediaServerManager?.refreshAllMediaServerItems()
            trendingPagingController?.refresh()
            moviesPagingController?.refresh()
            tvPagingController?.refresh()
            upcomingMoviesPagingController?.refresh()
            upcomingTvPagingController?.refresh()
            _isRefreshing.value = false
        }
    }
}

private val PLEX_MOVIE_GENRE_IDS = mapOf(
    "action" to 28,
    "adventure" to 12,
    "animation" to 16,
    "comedy" to 35,
    "crime" to 80,
    "documentary" to 99,
    "drama" to 18,
    "family" to 10751,
    "fantasy" to 14,
    "history" to 36,
    "horror" to 27,
    "music" to 10402,
    "mystery" to 9648,
    "romance" to 10749,
    "science fiction" to 878,
    "sci-fi" to 878,
    "tv movie" to 10770,
    "thriller" to 53,
    "war" to 10752,
    "western" to 37,
)

private val PLEX_TV_GENRE_IDS = mapOf(
    "action" to 10759,
    "action & adventure" to 10759,
    "adventure" to 10759,
    "animation" to 16,
    "comedy" to 35,
    "crime" to 80,
    "documentary" to 99,
    "drama" to 18,
    "family" to 10751,
    "kids" to 10762,
    "mystery" to 9648,
    "news" to 10763,
    "reality" to 10764,
    "sci-fi & fantasy" to 10765,
    "science fiction & fantasy" to 10765,
    "soap" to 10766,
    "talk" to 10767,
    "war & politics" to 10768,
    "western" to 37,
)
