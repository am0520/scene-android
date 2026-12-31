package com.amahmouddm.scene.ui

import androidx.compose.ui.res.stringResource
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.amahmouddm.scene.R
import com.amahmouddm.scene.core.navigation.EntryBuilder
import com.amahmouddm.scene.core.navigation.Navigator
import javax.inject.Inject

internal class PlaceholderEntryBuilder @Inject constructor() : EntryBuilder {
    override fun build(
        scope: EntryProviderScope<NavKey>,
        navigator: Navigator,
    ) {
        scope.entry<FavouritesNavKey> {
            val source = stringResource(R.string.favourites)
            PlaceholderScreen(
                title = source,
                onItemClick = { id ->
                    navigator.navigate(DetailsNavKey(id, source))
                },
            )
        }

        scope.entry<DetailsNavKey> { route ->
            PlaceholderDetailsScreen(
                id = route.id,
                source = route.source,
                onBack = navigator::goBack,
            )
        }
    }
}
