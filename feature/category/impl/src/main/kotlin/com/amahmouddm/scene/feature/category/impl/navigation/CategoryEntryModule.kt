package com.amahmouddm.scene.feature.category.impl.navigation

import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.feature.category.api.CategoryNavKey
import com.amahmouddm.scene.feature.category.impl.CategoryRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityComponent::class)
internal object CategoryEntryModule {
    @Provides
    @IntoSet
    fun provideCategoryEntry(): EntryBuilder = { navigator ->
        entry<CategoryNavKey> { route ->
            CategoryRoute(
                category = route.category,
                onMovieClick = { /* Placeholder until Movie Details is implemented. */ },
                onBack = navigator::goBack,
            )
        }
    }
}
