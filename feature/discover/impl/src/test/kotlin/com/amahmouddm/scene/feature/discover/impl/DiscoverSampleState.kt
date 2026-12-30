package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.sample.sampleMoviesFor

internal val sampleDiscoverState = DiscoverUiState(
    categories = MovieCategory.entries.associateWith { category ->
        CategoryUiState.Content(sampleMoviesFor(category))
    },
)
