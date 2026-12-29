package com.amahmouddm.scene.data.movie

import com.amahmouddm.scene.core.common.result.Outcome
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import javax.inject.Inject

internal interface MovieDataSource {
    suspend fun getMovies(category: MovieCategory): Outcome<List<Movie>, MovieLoadError>
}

internal class SampleMovieDataSource @Inject constructor() : MovieDataSource {
    override suspend fun getMovies(
        category: MovieCategory,
    ): Outcome<List<Movie>, MovieLoadError> =
        Outcome.Success(sampleMoviesFor(category))
}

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
