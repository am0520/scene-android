package com.amahmouddm.scene.feature.category.impl

internal sealed interface CategoryAction {
    data object Back : CategoryAction
    data class OpenMovie(val id: Int) : CategoryAction
    data object Refresh : CategoryAction
    data object RetryInitialLoad : CategoryAction
    data object LoadNextPage : CategoryAction
    data object RetryNextPage : CategoryAction
    data object RetryRefresh : CategoryAction
    data object DismissRefreshError : CategoryAction
}
