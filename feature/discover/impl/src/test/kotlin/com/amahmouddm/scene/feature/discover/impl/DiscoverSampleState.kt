package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.data.movie.Movie
import com.amahmouddm.scene.data.movie.MovieCategory
import com.amahmouddm.scene.data.movie.sampleMoviesFor

internal val sampleDiscoverState = DiscoverUiState(
    categories = MovieCategory.entries.associateWith { category ->
        CategoryUiState.Content(sampleMoviesFor(category).map(Movie::toDiscoverMovie))
    },
)
