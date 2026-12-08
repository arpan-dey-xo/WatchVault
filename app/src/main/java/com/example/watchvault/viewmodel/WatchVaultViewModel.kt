package com.example.watchvault.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.watchvault.data.local.WatchlistStorage
import com.example.watchvault.data.model.AnimeDto
import com.example.watchvault.data.model.LibraryFilter
import com.example.watchvault.data.model.WatchStatus
import com.example.watchvault.data.model.WatchlistItem
import com.example.watchvault.data.model.WatchlistOperations
import com.example.watchvault.data.model.WatchlistStats
import com.example.watchvault.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class HomeUiState(
    val popularAnime: List<AnimeDto> = emptyList(),
    val airingAnime: List<AnimeDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class ExploreUiState(
    val query: String = "",
    val results: List<AnimeDto> = emptyList(),
    val isLoading: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)

data class DetailsUiState(
    val animeId: Int? = null,
    val anime: AnimeDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)


class WatchVaultViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = RetrofitClient.apiService
    private val storage = WatchlistStorage(application) { message, throwable ->
        Log.e(TAG, message, throwable)
    }

    private val _homeState = MutableStateFlow(HomeUiState(isLoading = true))
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _exploreState = MutableStateFlow(ExploreUiState())
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    private val _detailsState = MutableStateFlow(DetailsUiState())
    val detailsState: StateFlow<DetailsUiState> = _detailsState.asStateFlow()

    private val _watchlist = MutableStateFlow<List<WatchlistItem>>(emptyList())
    val watchlist: StateFlow<List<WatchlistItem>> = _watchlist.asStateFlow()

    private val _selectedFilter = MutableStateFlow(LibraryFilter.ALL)
    val selectedFilter: StateFlow<LibraryFilter> = _selectedFilter.asStateFlow()

    val filteredWatchlist: StateFlow<List<WatchlistItem>> =
        combine(_watchlist, _selectedFilter) { items, filter ->
            WatchlistOperations.filterWatchlist(items, filter)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats: StateFlow<WatchlistStats> =
        _watchlist.map { items ->
            WatchlistOperations.calculateStats(items)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), WatchlistStats())

    init {
        loadSavedWatchlist()
        loadHomeAnime()
    }

    private fun loadSavedWatchlist() {
        viewModelScope.launch {
            val savedItems = withContext(Dispatchers.IO) {
                storage.loadWatchlist()
            }
            _watchlist.value = savedItems
            Log.d(TAG, "Loaded ${savedItems.size} anime from local JSON watchlist")
        }
    }

    fun loadHomeAnime() {
        viewModelScope.launch {
            _homeState.value = _homeState.value.copy(isLoading = true, errorMessage = null)
            try {
                val popularDeferred = async {
                    apiService.getTopAnime(filter = "bypopularity", sfw = "true", limit = 20)
                }
                val airingDeferred = async {
                    runCatching { apiService.getCurrentSeasonAnime(limit = 15) }
                }

                val popularResponse = popularDeferred.await()
                val airingResult = airingDeferred.await()
                val airingList = airingResult.getOrNull()?.data.orEmpty()

                _homeState.value = HomeUiState(
                    popularAnime = popularResponse.data,
                    airingAnime = airingList,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load home anime", e)
                _homeState.value = _homeState.value.copy(
                    isLoading = false,
                    errorMessage = formatErrorMessage(e)
                )
            }
        }
    }

    fun updateSearchQuery(newQuery: String) {
        _exploreState.value = _exploreState.value.copy(query = newQuery)
    }

    fun searchAnime(customQuery: String? = null) {
        val searchText = (customQuery ?: _exploreState.value.query).trim()
        if (searchText.isBlank()) {
            _exploreState.value = _exploreState.value.copy(
                query = "",
                results = emptyList(),
                isLoading = false,
                hasSearched = false,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            _exploreState.value = _exploreState.value.copy(
                query = searchText,
                isLoading = true,
                hasSearched = true,
                errorMessage = null
            )
            try {
                val response = apiService.searchAnime(query = searchText, sfw = "true", limit = 25)
                _exploreState.value = _exploreState.value.copy(
                    results = response.data,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                Log.e(TAG, "Anime search failed for query='$searchText'", e)
                _exploreState.value = _exploreState.value.copy(
                    results = emptyList(),
                    isLoading = false,
                    errorMessage = formatErrorMessage(e)
                )
            }
        }
    }

    fun clearSearch() {
        _exploreState.value = ExploreUiState()
    }

    fun loadAnimeDetails(animeId: Int) {
        val currentDetails = _detailsState.value
        if (currentDetails.animeId == animeId && currentDetails.anime != null && !currentDetails.isLoading) {
            return
        }

        val cachedAnime = (_homeState.value.popularAnime +
            _homeState.value.airingAnime +
            _exploreState.value.results).find { it.malId == animeId }

        viewModelScope.launch {
            _detailsState.value = DetailsUiState(
                animeId = animeId,
                anime = cachedAnime,
                isLoading = true,
                errorMessage = null
            )
            try {
                val response = apiService.getAnimeDetails(animeId)
                _detailsState.value = DetailsUiState(
                    animeId = animeId,
                    anime = response.data,
                    isLoading = false,
                    errorMessage = null
                )
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load details for animeId=$animeId", e)
                _detailsState.value = DetailsUiState(
                    animeId = animeId,
                    anime = cachedAnime,
                    isLoading = false,
                    errorMessage = if (cachedAnime == null) formatErrorMessage(e) else null
                )
            }
        }
    }

    fun addOrUpdateInWatchlist(anime: AnimeDto, status: WatchStatus) {
        val updatedList = WatchlistOperations.addOrUpdateAnime(
            currentList = _watchlist.value,
            anime = anime,
            status = status
        )
        commitWatchlistChange(updatedList)
    }

    fun updateWatchlistStatus(malId: Int, newStatus: WatchStatus) {
        val updatedList = WatchlistOperations.updateStatus(
            currentList = _watchlist.value,
            malId = malId,
            newStatus = newStatus
        )
        commitWatchlistChange(updatedList)
    }

    fun updateEpisodesWatched(malId: Int, newEpisodes: Int) {
        val updatedList = WatchlistOperations.updateEpisodesWatched(
            currentList = _watchlist.value,
            malId = malId,
            newEpisodes = newEpisodes
        )
        commitWatchlistChange(updatedList)
    }

    fun removeFromWatchlist(malId: Int) {
        val updatedList = WatchlistOperations.removeAnime(
            currentList = _watchlist.value,
            malId = malId
        )
        commitWatchlistChange(updatedList)
    }

    fun setLibraryFilter(filter: LibraryFilter) {
        _selectedFilter.value = filter
    }

    private fun commitWatchlistChange(updatedList: List<WatchlistItem>) {
        _watchlist.value = updatedList
        viewModelScope.launch(Dispatchers.IO) {
            storage.saveWatchlist(updatedList)
        }
    }

    private fun formatErrorMessage(error: Throwable): String {
        return when (error) {
            is UnknownHostException,
            is ConnectException,
            is SocketTimeoutException,
            is IOException ->
                "Unable to connect. Please check your internet connection and try again."
            is HttpException ->
                "Server returned an error (HTTP ${error.code()}). Please try again."
            else ->
                "Something went wrong while fetching anime data. Please try again."
        }
    }

    companion object {
        private const val TAG = "WatchVaultViewModel"
    }
}
