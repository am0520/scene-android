package com.amahmouddm.scene.feature.discover.impl

internal sealed interface CategoryAction {
    data object Back : CategoryAction
    data object Refresh : CategoryAction
    data object Retry : CategoryAction
    data object RetryRefresh : CategoryAction
    data object DismissRefreshError : CategoryAction
    data object RetryPage : CategoryAction
    data class OpenMovie(val id: Int) : CategoryAction
}
