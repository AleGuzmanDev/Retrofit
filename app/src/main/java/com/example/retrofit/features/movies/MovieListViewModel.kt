package com.example.retrofit.features.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.retrofit.domain.model.Movie
import com.example.retrofit.domain.model.Genre
import com.example.retrofit.core.utils.NetworkMonitor
import com.example.retrofit.domain.repository.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MovieListUiState(
    val movies: List<Movie> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val selectedGenreId: Int? = null,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = true,
    val isOnline: Boolean = true
)

@OptIn(FlowPreview::class)
@HiltViewModel
class MovieListViewModel @Inject constructor(
    private val repository: MovieRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    private val _uiState = MutableStateFlow(MovieListUiState())
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private val searchQueryFlow = MutableStateFlow("")

    init {
        observeConnectivity()
        loadGenres()
        loadMovies(reset = true)
        observeSearchQuery()
    }

    private fun observeConnectivity() {
        networkMonitor.isOnline
            .onEach { online ->
                _uiState.update { it.copy(isOnline = online) }
                if (online && _uiState.value.movies.isEmpty()) {
                    loadMovies(reset = true)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun observeSearchQuery() {
        searchQueryFlow
            .drop(1)
            .debounce(400)
            .distinctUntilChanged()
            .onEach { loadMovies(reset = true) }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    fun onGenreSelected(genreId: Int?) {
        if (_uiState.value.selectedGenreId == genreId) return
        _uiState.update { it.copy(selectedGenreId = genreId) }
        loadMovies(reset = true)
    }

    fun loadMovies(reset: Boolean = false) {
        loadJob?.cancel()
        val state = _uiState.value

        val page = if (reset) 1 else state.currentPage
        if (!reset && !state.hasMorePages) return
        if (!reset && state.isLoadingMore) return

        loadJob = viewModelScope.launch {
            _uiState.update {
                if (reset) it.copy(isLoading = true, errorMessage = null, movies = emptyList(), currentPage = 1)
                else it.copy(isLoadingMore = true, errorMessage = null)
            }

            val result = when {
                state.searchQuery.isNotBlank() ->
                    repository.searchMovies(state.searchQuery, page)
                state.selectedGenreId != null ->
                    repository.discoverByGenre(state.selectedGenreId, page)
                else ->
                    repository.getPopularMovies(page)
            }

            result.fold(
                onSuccess = { newMovies ->
                    _uiState.update { current ->
                        val combined = if (reset) newMovies else current.movies + newMovies
                        current.copy(
                            movies = combined,
                            isLoading = false,
                            isLoadingMore = false,
                            currentPage = page + 1,
                            hasMorePages = newMovies.size >= 20
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false,
                            errorMessage = error.message ?: "Unknown error"
                        )
                    }
                }
            )
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (!state.isLoadingMore && !state.isLoading && state.hasMorePages) {
            loadMovies(reset = false)
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            repository.getGenres().onSuccess { genres ->
                _uiState.update { it.copy(genres = genres) }
            }
        }
    }
}
