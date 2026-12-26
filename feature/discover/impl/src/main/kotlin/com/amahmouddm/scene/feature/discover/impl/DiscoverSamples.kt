package com.amahmouddm.scene.feature.discover.impl

internal val sampleMovies = listOf(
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
    DiscoverMovie(
        id = index + 1,
        title = title,
        year = "2026",
    )
}

internal val sampleDiscoverState = DiscoverUiState(
    categories = MovieCategory.entries.associateWith { category ->
        val offset = category.ordinal
        CategoryUiState.Content(sampleMovies.drop(offset) + sampleMovies.take(offset))
    },
)
