package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.model.MovieCategory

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
