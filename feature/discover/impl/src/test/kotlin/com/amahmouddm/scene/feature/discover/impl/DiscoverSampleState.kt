package com.amahmouddm.scene.feature.discover.impl

internal val sampleDiscoverState = DiscoverUiState(
    categories = MovieCategory.entries.associateWith { category ->
        CategoryUiState.Content(sampleMoviesFor(category))
    },
)
