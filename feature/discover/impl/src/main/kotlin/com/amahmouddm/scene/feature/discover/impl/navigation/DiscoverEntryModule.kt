package com.amahmouddm.scene.feature.discover.impl.navigation

import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.feature.category.api.CategoryNavKey
import com.amahmouddm.scene.feature.discover.api.DiscoverNavKey
import com.amahmouddm.scene.feature.discover.impl.DiscoverRoute
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityComponent::class)
internal object DiscoverEntryModule {
    @Provides
    @IntoSet
    fun provideDiscoverEntry(): EntryBuilder = { navigator ->
        entry<DiscoverNavKey> {
            DiscoverRoute(
                onMovieClick = { /* Placeholder until Movie Details is implemented. */ },
                onCategoryClick = { category ->
                    navigator.navigate(CategoryNavKey(category))
                },
            )
        }
    }
}
