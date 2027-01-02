package com.amahmouddm.scene.feature.category.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.core.ui.MovieGridPagination
import com.amahmouddm.scene.data.movie.MoviePage
import com.amahmouddm.scene.data.movie.MovieRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val FIRST_PAGE_NUMBER = 1
private const val LAST_ALLOWED_PAGE_NUMBER = 500

@HiltViewModel(assistedFactory = CategoryViewModel.Factory::class)
internal class CategoryViewModel @AssistedInject constructor(
    @Assisted private val category: MovieCategory,
    private val repository: MovieRepository,
) : ViewModel() {
    private val mutableUiState = MutableStateFlow(CategoryUiState())
    val uiState = mutableUiState.asStateFlow()

    private var loadJob: Job? = null
    private var nextPageNumber: Int? = null

    init {
        loadFirstPage()
    }

    fun onAction(action: CategoryAction) {
        when (action) {
            is CategoryAction.Refresh -> loadFirstPage(isRefresh = true)
            is CategoryAction.RetryInitialLoad -> {
                if (mutableUiState.value.content is CategoryContent.Error) {
                    loadFirstPage()
                }
            }

            is CategoryAction.LoadNextPage -> loadNextPage()
            is CategoryAction.RetryNextPage -> loadNextPage(isRetry = true)
            is CategoryAction.RetryRefresh -> {
                if (mutableUiState.value.hasRefreshFailed) {
                    loadFirstPage(isRefresh = true)
                }
            }

            is CategoryAction.DismissRefreshError -> updateUiState {
                it.copy(hasRefreshFailed = false)
            }

            is CategoryAction.Back, is CategoryAction.OpenMovie -> Unit
        }
    }

    private fun loadFirstPage(isRefresh: Boolean = false) {
        val state = mutableUiState.value

        // A running refresh load is not overridden by a new load.
        if (state.isRefreshing) return

        // A running non-refresh load is overridden by a new first-page load.
        loadJob?.cancel()

        if (isRefresh) {
            prepareRefresh()
        } else {
            prepareInitialLoad()
        }

        loadJob = launchFirstPageLoad(isRefresh)
    }

    private fun prepareRefresh() {
        updateUiState { state ->
            val content = state.content
            // Reset canceled pagination status and keep existing content.
            val retainedContent = if (
                content is CategoryContent.Success &&
                content.pagination == MovieGridPagination.LOADING
            ) {
                content.copy(pagination = MovieGridPagination.IDLE)
            } else {
                content
            }

            state.copy(
                content = retainedContent,
                isRefreshing = true,
                hasRefreshFailed = false,
            )
        }
    }

    private fun prepareInitialLoad() {
        // Start a fresh initial load.
        nextPageNumber = null
        setUiState(CategoryUiState())
    }

    private fun launchFirstPageLoad(isRefresh: Boolean): Job = viewModelScope.launch {
        val outcome = repository.getMoviePage(
            category = category,
            pageNumber = FIRST_PAGE_NUMBER,
            isRefresh = isRefresh,
        )
        currentCoroutineContext().ensureActive()

        when (outcome) {
            is Outcome.Success -> applyFirstPage(outcome.data)
            is Outcome.Failure -> applyFirstPageFailure(outcome.error, isRefresh)
        }
    }

    private fun applyFirstPage(page: MoviePage) {
        val movies = page.movies.distinctBy(Movie::id)
        nextPageNumber = nextPageNumberAfter(FIRST_PAGE_NUMBER, page, movies)

        setUiState(
            CategoryUiState(
                content = if (movies.isEmpty()) {
                    CategoryContent.Empty
                } else {
                    CategoryContent.Success(
                        movies = movies,
                        canLoadMore = nextPageNumber != null,
                    )
                },
            ),
        )
    }

    private fun applyFirstPageFailure(error: MovieLoadError, isRefresh: Boolean) {
        val state = mutableUiState.value
        if (isRefresh && state.content is CategoryContent.Success) {
            updateUiState {
                it.copy(
                    isRefreshing = false,
                    hasRefreshFailed = true,
                )
            }
        } else {
            nextPageNumber = null
            setUiState(
                CategoryUiState(
                    content = CategoryContent.Error(isOffline = error == MovieLoadError.OFFLINE),
                ),
            )
        }
    }

    private fun loadNextPage(isRetry: Boolean = false) {
        val state = mutableUiState.value
        val content = state.content as? CategoryContent.Success ?: return
        val pageNumber = nextPageNumber ?: return
        val expected = if (isRetry) MovieGridPagination.ERROR else MovieGridPagination.IDLE
        if (state.isRefreshing || content.pagination != expected) return

        updateUiState {
            it.copy(content = content.copy(pagination = MovieGridPagination.LOADING))
        }

        loadJob = viewModelScope.launch {
            val outcome = repository.getMoviePage(category = category, pageNumber = pageNumber)
            currentCoroutineContext().ensureActive()

            when (outcome) {
                is Outcome.Success -> appendPage(pageNumber, outcome.data)
                is Outcome.Failure -> updateUiState {
                    it.copy(content = content.copy(pagination = MovieGridPagination.ERROR))
                }
            }
        }
    }

    private fun appendPage(pageNumber: Int, page: MoviePage) {
        val content = mutableUiState.value.content as? CategoryContent.Success ?: return
        val seen = content.movies.mapTo(mutableSetOf(), Movie::id)
        val newMovies = page.movies.filter { seen.add(it.id) }
        nextPageNumber = nextPageNumberAfter(pageNumber, page, newMovies)

        updateUiState {
            it.copy(
                content = content.copy(
                    movies = content.movies + newMovies,
                    pagination = MovieGridPagination.IDLE,
                    canLoadMore = nextPageNumber != null,
                ),
            )
        }
    }

    private fun nextPageNumberAfter(
        pageNumber: Int,
        page: MoviePage,
        newMovies: List<Movie>,
    ): Int? = if (
        category != MovieCategory.TRENDING_THIS_WEEK &&
        pageNumber < LAST_ALLOWED_PAGE_NUMBER &&
        page.hasNextPage &&
        newMovies.isNotEmpty()
    ) {
        pageNumber + 1
    } else {
        null
    }

    private fun setUiState(newState: CategoryUiState) {
        mutableUiState.value = newState
    }

    private fun updateUiState(transform: (CategoryUiState) -> CategoryUiState) {
        mutableUiState.update(transform)
    }

    @AssistedFactory
    interface Factory {
        fun create(category: MovieCategory): CategoryViewModel
    }
}
