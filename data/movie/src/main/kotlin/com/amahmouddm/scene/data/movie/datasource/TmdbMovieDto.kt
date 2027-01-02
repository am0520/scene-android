package com.amahmouddm.scene.data.movie.datasource

import com.amahmouddm.scene.core.model.Movie
import java.time.LocalDate
import java.time.format.DateTimeParseException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class TmdbMoviesResponse(
    val results: List<TmdbMovieDto>,
    @SerialName("page") val pageNumber: Int? = null,
    @SerialName("total_pages") val totalPages: Int? = null,
)

@Serializable
internal data class TmdbMovieDto(
    val id: Int,
    val title: String? = null,
    @SerialName("original_title") val originalTitle: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
)

private const val POSTER_BASE_URL = "https://image.tmdb.org/t/p/w500"

internal fun TmdbMovieDto.toMovie(): Movie = Movie(
    id = id,
    title = title,
    originalTitle = originalTitle,
    year = releaseDate?.toReleaseYear(),
    posterUrl = posterPath?.trim()?.takeIf { it.isNotBlank() }?.let {
        "$POSTER_BASE_URL/${it.trimStart('/')}"
    },
)

private fun String.toReleaseYear(): String? = try {
    LocalDate.parse(this).year.toString()
} catch (_: DateTimeParseException) {
    null
}
