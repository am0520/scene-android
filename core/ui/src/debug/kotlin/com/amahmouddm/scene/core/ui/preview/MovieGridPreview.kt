package com.amahmouddm.scene.core.ui.preview

import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.preview.WidePreview
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.sample.sampleMovies
import com.amahmouddm.scene.core.ui.MovieGrid
import com.amahmouddm.scene.core.ui.MovieGridLoading
import com.amahmouddm.scene.core.ui.MovieGridPagination

@CompactPreview
@WidePreview
@Composable
private fun MovieGridPreview() {
    AppTheme {
        Surface {
            MovieGrid(
                movies = sampleMovies,
                gridState = rememberLazyGridState(),
                onMovieClick = {},
                onRetryPage = {},
            )
        }
    }
}

@CompactPreview
@WidePreview
@Composable
private fun MovieGridLoadingPreview() {
    AppTheme {
        Surface {
            MovieGridLoading(description = "Loading movies")
        }
    }
}

@CompactPreview
@Composable
private fun MovieGridPaginationPreview(
    @PreviewParameter(MovieGridPaginationPreviewParameterProvider::class)
    pagination: MovieGridPagination,
) {
    AppTheme {
        Surface {
            MovieGrid(
                movies = sampleMovies.take(2),
                gridState = rememberLazyGridState(),
                onMovieClick = {},
                onRetryPage = {},
                pagination = pagination,
            )
        }
    }
}

internal class MovieGridPaginationPreviewParameterProvider :
    PreviewParameterProvider<MovieGridPagination> {
    override val values = sequenceOf(MovieGridPagination.LOADING, MovieGridPagination.ERROR)
}
