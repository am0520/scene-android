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
            DiscoverAction.Refresh -> loadCategories(MovieCategory.entries, refreshing = true)
            DiscoverAction.RetryAll -> loadCategories(MovieCategory.entries)
            is DiscoverAction.Retry -> loadCategories(listOf(action.category))

            DiscoverAction.RetryRefresh -> loadCategories(
                mutableUiState.value.failedRefreshCategories,
                refreshing = true,
            )

            DiscoverAction.DismissRefreshError -> mutableUiState.update {
                it.copy(failedRefreshCategories = emptySet())
            }

            DiscoverAction.About, is DiscoverAction.SeeAll, is DiscoverAction.OpenMovie -> Unit
        }
    }

    private fun observeFirstPages() {
        MovieCategory.entries.forEach { category ->
            viewModelScope.launch {
                repository.observeFirstPage(category).filterNotNull().collect { page ->
                    mutableUiState.update { state ->
                        state.withPage(category, page)
                    }
                }
            }
        }
    }

    private fun loadCategories(
        categories: Collection<MovieCategory>,
        refreshing: Boolean = false,
    ) {
        if (categories.isEmpty() || mutableUiState.value.isRefreshing) return

        if (refreshing) {
            mutableUiState.update {
                it.copy(isRefreshing = true, failedRefreshCategories = emptySet())
            }
        }

        val jobs = categories.map { category -> loadCategory(category, refreshing) }

        if (refreshing) {
            viewModelScope.launch {
                jobs.joinAll()
                mutableUiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private fun loadCategory(category: MovieCategory, refreshing: Boolean): Job {
        categoryJobs[category]?.cancel()

        if (!refreshing) {
            mutableUiState.update {
                it.copy(
                    categories = it.categories + (category to CategoryUiState.Loading),
                    failedRefreshCategories = it.failedRefreshCategories - category,
                )
            }
        }

        return viewModelScope.launch {
            val outcome = repository.getMoviePage(category = category, isRefresh = refreshing)
            currentCoroutineContext().ensureActive()

            mutableUiState.update { state ->
                when (outcome) {
                    is Outcome.Success -> state.withPage(
                        category = category,
                        page = repository.observeFirstPage(category).value ?: outcome.data,
                    )

                    is Outcome.Failure -> state.onLoadFailure(category, outcome.error, refreshing)
                }
            }
        }.also { categoryJobs[category] = it }
    }

    private fun DiscoverUiState.withPage(
        category: MovieCategory,
        page: MoviePage,
    ): DiscoverUiState = copy(
        categories = categories + (category to CategoryUiState.Content(page.movies)),
    )

    private fun DiscoverUiState.onLoadFailure(
        category: MovieCategory,
        error: MovieLoadError,
        refreshing: Boolean,
    ): DiscoverUiState {
        val updatedCategories = if (refreshing && this[category] is CategoryUiState.Content) {
            categories
        } else {
            categories + (category to CategoryUiState.Error(error == MovieLoadError.OFFLINE))
        }

        return copy(
            categories = updatedCategories,
            failedRefreshCategories = if (refreshing) {
                failedRefreshCategories + category
            } else {
                failedRefreshCategories
            },
        )
    }
}
