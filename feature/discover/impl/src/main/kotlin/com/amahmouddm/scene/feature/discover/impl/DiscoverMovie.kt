package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.data.movie.Movie

internal data class DiscoverMovie(
    val id: Int,
    val title: String? = null,
    val originalTitle: String? = null,
    val year: String? = null,
    val posterUrl: String? = null,
)

internal fun Movie.toDiscoverMovie(): DiscoverMovie = DiscoverMovie(
    id = id,
    title = title,
    originalTitle = originalTitle,
    year = year,
    posterUrl = posterUrl,
)
