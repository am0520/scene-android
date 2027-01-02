package com.amahmouddm.scene.feature.discover.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.model.MovieLoadError
import com.amahmouddm.scene.data.movie.MoviePage
import com.amahmouddm.scene.data.movie.MovieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

@HiltViewModel
internal class DiscoverViewModel @Inject constructor(private val repository: MovieRepository) :
    ViewModel() {
    private val mutableUiState = MutableStateFlow(DiscoverUiState())
    val uiState = mutableUiState.asStateFlow()

    private val categoryJobs = mutableMapOf<MovieCategory, Job>()

    init {
        observeFirstPages()
        loadCategories(MovieCategory.entries)
    }

    fun onAction(action: DiscoverAction) {
        when (action) {
            is DiscoverAction.Refresh -> loadCategories(
                categories = MovieCategory.entries,
                isRefresh = true,
            )
            is DiscoverAction.RetryAll -> loadCategories(MovieCategory.entries)
            is DiscoverAction.Retry -> loadCategories(listOf(action.category))

            is DiscoverAction.RetryRefresh -> loadCategories(
                categories = uiState.value.failedRefreshCategories,
                isRefresh = true,
            )

            is DiscoverAction.DismissRefreshError -> updateUiState {
                it.copy(failedRefreshCategories = emptySet())
            }

            is DiscoverAction.About, is DiscoverAction.SeeAll, is DiscoverAction.OpenMovie -> Unit
        }
    }

    private fun observeFirstPages() {
        MovieCategory.entries.forEach { category ->
            viewModelScope.launch {
                repository.observeFirstPage(category).filterNotNull().collect { page ->
                    updateUiState { state ->
                        state.copyWithCategoryContent(category, page)
                    }
                }
            }
        }
    }

    private fun loadCategories(
        categories: Collection<MovieCategory>,
        isRefresh: Boolean = false,
    ) {
        if (categories.isEmpty()) return

        // Exclusive: Keep only the running refresh load.
        if (uiState.value.isRefreshing) return

        if (isRefresh) prepareRefresh()

        // Concurrent: Load different categories independently.
        val jobs = categories.map { category ->
            loadCategory(category = category, isRefresh = isRefresh)
        }

        if (isRefresh) finishRefreshWhenLoadsComplete(jobs)
    }

    private fun prepareRefresh() {
        updateUiState {
            it.copy(isRefreshing = true, failedRefreshCategories = emptySet())
        }
    }

    private fun finishRefreshWhenLoadsComplete(jobs: List<Job>) {
        viewModelScope.launch {
            jobs.joinAll()
            updateUiState { it.copy(isRefreshing = false) }
        }
    }

    private fun loadCategory(category: MovieCategory, isRefresh: Boolean): Job {
        // Replace: Replace the running load for the same category.
        categoryJobs[category]?.cancel()

        if (!isRefresh) prepareInitialLoad(category)

        val job = launchCategoryLoad(category = category, isRefresh = isRefresh)
        categoryJobs[category] = job
        return job
    }

    private fun prepareInitialLoad(category: MovieCategory) {
        updateUiState {
            it.copy(
                categories = it.categories + (category to CategoryUiState.Loading),
                failedRefreshCategories = it.failedRefreshCategories - category,
            )
        }
    }

    private fun launchCategoryLoad(
        category: MovieCategory,
        isRefresh: Boolean,
    ): Job = viewModelScope.launch {
        val outcome = repository.getMoviePage(category = category, isRefresh = isRefresh)
        currentCoroutineContext().ensureActive()

        updateUiState { state ->
            when (outcome) {
                is Outcome.Success -> state.copyWithCategoryContent(
                    category = category,
                    page = repository.observeFirstPage(category).value ?: outcome.data,
                )

                is Outcome.Failure -> state.copyAfterLoadFailure(
                    category = category,
                    error = outcome.error,
                    isRefresh = isRefresh,
                )
            }
        }
    }

    private fun DiscoverUiState.copyWithCategoryContent(
        category: MovieCategory,
        page: MoviePage,
    ): DiscoverUiState {
        val content = CategoryUiState.Content(
            movies = page.movies,
            hasNextPage = page.hasNextPage,
        )
        return copy(categories = categories + (category to content))
    }

    private fun DiscoverUiState.copyAfterLoadFailure(
        category: MovieCategory,
        error: MovieLoadError,
        isRefresh: Boolean,
    ): DiscoverUiState {
        val updatedCategories = if (isRefresh && this[category] is CategoryUiState.Content) {
            // Keep existing content visible when refresh fails.
            categories
        } else {
            categories + (category to CategoryUiState.Error(error == MovieLoadError.OFFLINE))
        }

        return copy(
            categories = updatedCategories,
            failedRefreshCategories = if (isRefresh) {
                failedRefreshCategories + category
            } else {
                failedRefreshCategories
            },
        )
    }

    private fun updateUiState(transform: (DiscoverUiState) -> DiscoverUiState) {
        mutableUiState.update(transform)
    }
}
