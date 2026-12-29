package com.amahmouddm.scene.feature.discover.impl

internal data class DiscoverUiState(
    val categories: Map<MovieCategory, CategoryUiState> = emptyMap(),
    val isRefreshing: Boolean = false,
    val failedRefreshCategories: Set<MovieCategory> = emptySet(),
) {
    operator fun get(category: MovieCategory): CategoryUiState =
        categories[category] ?: CategoryUiState.Loading
}

internal enum class MovieCategory {
    TRENDING_THIS_WEEK,
    NOW_PLAYING,
    TOP_RATED,
}

internal sealed interface CategoryUiState {
    data object Loading : CategoryUiState

    data class Error(
        val isOffline: Boolean = false,
    ) : CategoryUiState

    class Content(
        movies: List<DiscoverMovie>,
    ) : CategoryUiState {
        val preview = movies.take(PREVIEW_SIZE)
        val hasMore = movies.size > PREVIEW_SIZE
    }
}

internal const val PREVIEW_SIZE = 8

internal data class DiscoverMovie(
    val id: Int,
    val title: String? = null,
    val originalTitle: String? = null,
    val year: String? = null,
    val posterUrl: String? = null,
)

internal sealed interface DiscoverAction {
    data object About : DiscoverAction
    data object Refresh : DiscoverAction
    data object RetryAll : DiscoverAction
    data object RetryRefresh : DiscoverAction
    data object DismissRefreshError : DiscoverAction
    data class Retry(val category: MovieCategory) : DiscoverAction
    data class SeeAll(val category: MovieCategory) : DiscoverAction
    data class OpenMovie(val id: Int) : DiscoverAction
}
