package com.amahmouddm.scene.navigation

import androidx.compose.ui.res.stringResource
import com.amahmouddm.scene.R
import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.ui.DetailsNavKey
import com.amahmouddm.scene.ui.FavouritesNavKey
import com.amahmouddm.scene.ui.PlaceholderDetailsScreen
import com.amahmouddm.scene.ui.PlaceholderScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(ActivityComponent::class)
internal object PlaceholderEntryModule {
    @Provides
    @IntoSet
    fun providePlaceholderEntries(): EntryBuilder = { navigator ->
        entry<FavouritesNavKey> {
            val source = stringResource(R.string.favourites)
            PlaceholderScreen(
                title = source,
                onItemClick = { id ->
                    navigator.navigate(DetailsNavKey(id, source))
                },
            )
        }

        entry<DetailsNavKey> { route ->
            PlaceholderDetailsScreen(
                id = route.id,
                source = route.source,
                onBack = navigator::goBack,
            )
        }
    }
}
