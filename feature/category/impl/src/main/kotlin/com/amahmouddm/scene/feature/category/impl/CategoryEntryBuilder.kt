package com.amahmouddm.scene.feature.category.impl

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.core.navigation.Navigator
import com.amahmouddm.scene.feature.category.api.CategoryNavKey
import javax.inject.Inject

class CategoryEntryBuilder @Inject constructor() : EntryBuilder {
    override fun build(
        scope: EntryProviderScope<NavKey>,
        navigator: Navigator,
    ) {
        scope.entry<CategoryNavKey> { route ->
            CategoryRoute(
                category = route.category,
                onMovieClick = { /* Placeholder until Movie Details is implemented. */ },
                onBack = navigator::goBack,
            )
        }
    }
}
