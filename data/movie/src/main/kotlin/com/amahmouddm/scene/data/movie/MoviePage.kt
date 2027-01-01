package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.model.Movie

data class MoviePage(
    val movies: List<Movie>,
    val hasNextPage: Boolean = false,
)
