package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import com.amahmouddm.scene.core.designsystem.theme.AppTheme

@Preview(
    name = "Discover",
    widthDp = 400,
    heightDp = 840,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Composable
private fun DiscoverPreview() {
    val categories = MovieCategory.entries.associateWith { category ->
        val movies = previewMovies.drop(category.ordinal) + previewMovies.take(category.ordinal)
        CategoryUiState.Content(movies)
    }
    PreviewContent(DiscoverUiState(categories))
}

@Preview(
    name = "Discover partial results",
    widthDp = 400,
    heightDp = 840,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Composable
private fun PartialResultsPreview() {
    PreviewContent(
        DiscoverUiState(
            categories = mapOf(
                MovieCategory.TRENDING_THIS_WEEK to CategoryUiState.Content(previewMovies),
                MovieCategory.NOW_PLAYING to CategoryUiState.Error(),
                MovieCategory.TOP_RATED to CategoryUiState.Loading,
            ),
        ),
    )
}

@Preview(
    name = "Discover empty",
    widthDp = 400,
    heightDp = 840,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Composable
private fun EmptyPreview() {
    PreviewContent(
        DiscoverUiState(
            categories = MovieCategory.entries.associateWith {
                CategoryUiState.Content(emptyList())
            },
        ),
    )
}

@Preview(
    name = "Discover offline",
    widthDp = 400,
    heightDp = 840,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Composable
private fun OfflinePreview() {
    PreviewContent(
        DiscoverUiState(
            categories = MovieCategory.entries.associateWith {
                CategoryUiState.Error(isOffline = true)
            },
        ),
    )
}

@Composable
private fun PreviewContent(state: DiscoverUiState) {
    AppTheme {
        DiscoverScreen(
            state = state,
            onAction = {},
        )
    }
}

private val previewMovies = listOf(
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
