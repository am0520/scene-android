package com.amahmouddm.scene.feature.discover.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.core.navigation.Navigator
import com.amahmouddm.scene.feature.category.api.CategoryNavKey
import com.amahmouddm.scene.feature.discover.api.DiscoverNavKey
import javax.inject.Inject

class DiscoverEntryBuilder @Inject constructor() : EntryBuilder {
    override fun build(
        scope: EntryProviderScope<NavKey>,
        navigator: Navigator,
    ) {
        scope.entry<DiscoverNavKey> {
            DiscoverRoute(
                onMovieClick = { /* Placeholder until Movie Details is implemented. */ },
                onCategoryClick = { category ->
                    navigator.navigate(CategoryNavKey(category))
                },
            )
        }
    }
}
