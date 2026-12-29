package com.amahmouddm.scene.feature.discover.impl.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.data.movie.Movie
import com.amahmouddm.scene.data.movie.MovieCategory
import com.amahmouddm.scene.data.movie.sampleMovies
import com.amahmouddm.scene.data.movie.sampleMoviesFor
import com.amahmouddm.scene.feature.discover.impl.CategoryUiState
import com.amahmouddm.scene.feature.discover.impl.DiscoverScreen
import com.amahmouddm.scene.feature.discover.impl.DiscoverUiState
import com.amahmouddm.scene.feature.discover.impl.toDiscoverMovie

@Preview(
    name = "Discover",
    widthDp = 411,
    heightDp = 891,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Composable
private fun DiscoverPreview(
    @PreviewParameter(DiscoverPreviewParameterProvider::class) state: DiscoverUiState,
) {
    AppTheme {
        DiscoverScreen(
            state = state,
            onAction = {},
        )
    }
}

internal class DiscoverPreviewParameterProvider : PreviewParameterProvider<DiscoverUiState> {
    private val states = linkedMapOf(
        "Success" to DiscoverUiState(
            categories = MovieCategory.entries.associateWith { category ->
                CategoryUiState.Content(sampleMoviesFor(category).map(Movie::toDiscoverMovie))
            },
        ),
        "Partial results" to DiscoverUiState(
            categories = mapOf(
                MovieCategory.TRENDING_THIS_WEEK to CategoryUiState.Content(
                    sampleMovies.map(Movie::toDiscoverMovie),
                ),
                MovieCategory.NOW_PLAYING to CategoryUiState.Error(),
                MovieCategory.TOP_RATED to CategoryUiState.Loading,
            ),
        ),
        "Empty" to DiscoverUiState(
            categories = MovieCategory.entries.associateWith {
                CategoryUiState.Content(emptyList())
            },
        ),
        "Offline" to DiscoverUiState(
            categories = MovieCategory.entries.associateWith {
                CategoryUiState.Error(isOffline = true)
            },
        ),
    )

    override val values: Sequence<DiscoverUiState> = states.values.asSequence()

    override fun getDisplayName(index: Int): String? = states.keys.elementAtOrNull(index)
}
