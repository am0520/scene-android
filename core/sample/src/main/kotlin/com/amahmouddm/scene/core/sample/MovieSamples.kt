package com.amahmouddm.scene.core.sample

import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory

val sampleMovies: List<Movie> = listOf(
    "Night Train",
    "Under a Paper Moon",
    "Red Horizon",
    "Northbound",
    "West of Here",
    "Off Season",
    "A Quiet Signal",
    "Faded Light",
    "Last Call",
).mapIndexed { index, title ->
    Movie(
        id = index + 1,
        title = title,
        year = "2026",
    )
}

fun sampleMoviesFor(category: MovieCategory): List<Movie> =
    sampleMovies.drop(category.ordinal) + sampleMovies.take(category.ordinal)
