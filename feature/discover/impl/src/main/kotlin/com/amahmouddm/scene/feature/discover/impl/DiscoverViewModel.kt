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
                categories = mutableUiState.value.failedRefreshCategories,
                isRefresh = true,
            )

            is DiscoverAction.DismissRefreshError -> mutableUiState.update {
                it.copy(failedRefreshCategories = emptySet())
            }

            is DiscoverAction.About, is DiscoverAction.SeeAll, is DiscoverAction.OpenMovie -> Unit
        }
    }

    private fun observeFirstPages() {
        MovieCategory.entries.forEach { category ->
            viewModelScope.launch {
                repository.observeFirstPage(category).filterNotNull().collect { page ->
                    mutableUiState.update { state ->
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
        if (categories.isEmpty() || mutableUiState.value.isRefreshing) return

        if (isRefresh) {
            mutableUiState.update {
                it.copy(isRefreshing = true, failedRefreshCategories = emptySet())
            }
        }

        val jobs = categories.map { category -> loadCategory(category, isRefresh) }

        if (isRefresh) {
            viewModelScope.launch {
                jobs.joinAll()
                mutableUiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private fun loadCategory(category: MovieCategory, isRefresh: Boolean): Job {
        categoryJobs[category]?.cancel()

        if (!isRefresh) {
            mutableUiState.update {
                it.copy(
                    categories = it.categories + (category to CategoryUiState.Loading),
                    failedRefreshCategories = it.failedRefreshCategories - category,
                )
            }
        }

        return viewModelScope.launch {
            val outcome = repository.getMoviePage(category = category, isRefresh = isRefresh)
            currentCoroutineContext().ensureActive()

            mutableUiState.update { state ->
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
        }.also { categoryJobs[category] = it }
    }

    private fun DiscoverUiState.copyWithCategoryContent(
        category: MovieCategory,
        page: MoviePage,
    ): DiscoverUiState = copy(
        categories = categories + (category to CategoryUiState.Content(page.movies)),
    )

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
}
