package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.core.model.Movie

private const val LOADING_POSTER_COUNT = 18

internal enum class MovieGridPagination {
    IDLE,
    LOADING,
    ERROR,
}

@Composable
internal fun MovieGrid(
    movies: List<Movie>,
    gridState: LazyGridState,
    onMovieClick: (movieId: Int) -> Unit,
    onRetryPage: () -> Unit,
    modifier: Modifier = Modifier,
    pagination: MovieGridPagination = MovieGridPagination.IDLE,
) {
    val spacing = dimensionResource(R.dimen.feature_discover_impl_movie_spacing)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(
            minSize = dimensionResource(R.dimen.feature_discover_impl_movie_width),
        ),
        state = gridState,
        modifier = modifier.fillMaxSize(),
        contentPadding = movieGridPadding(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items(
            items = movies,
            key = { it.id },
        ) { movie ->
            MovieItem(
                movie = movie,
                onClick = { onMovieClick(movie.id) },
            )
        }
        if (pagination != MovieGridPagination.IDLE) {
            item(
                key = "pagination",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                MovieGridFooter(
                    pagination = pagination,
                    onRetryPage = onRetryPage,
                )
            }
        }
    }
}

@Composable
internal fun MovieGridLoading(
    description: String,
    modifier: Modifier = Modifier,
) {
    val spacing = dimensionResource(R.dimen.feature_discover_impl_movie_spacing)
    LazyVerticalGrid(
        columns = GridCells.Adaptive(
            minSize = dimensionResource(R.dimen.feature_discover_impl_movie_width),
        ),
        userScrollEnabled = false,
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = description },
        contentPadding = movieGridPadding(),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalArrangement = Arrangement.spacedBy(spacing),
    ) {
        items(LOADING_POSTER_COUNT) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(POSTER_RATIO)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.medium,
                    ),
            )
        }
    }
}

@Composable
private fun MovieGridFooter(
    pagination: MovieGridPagination,
    onRetryPage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                vertical = dimensionResource(
                    R.dimen.feature_discover_impl_sections_vertical_padding,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (pagination) {
            MovieGridPagination.LOADING -> {
                val description = stringResource(R.string.feature_discover_impl_loading_more)
                CircularProgressIndicator(
                    modifier = Modifier.semantics { contentDescription = description },
                )
            }

            MovieGridPagination.ERROR -> {
                val description = stringResource(R.string.feature_discover_impl_retry_page)
                TextButton(
                    onClick = onRetryPage,
                    modifier = Modifier.semantics { contentDescription = description },
                ) {
                    Text(stringResource(R.string.feature_discover_impl_retry))
                }
            }

            MovieGridPagination.IDLE -> Unit
        }
    }
}

@Composable
private fun movieGridPadding(): PaddingValues = PaddingValues(
    horizontal = dimensionResource(DesignSystemR.dimen.core_designsystem_layout_horizontal_margin),
    vertical = dimensionResource(R.dimen.feature_discover_impl_sections_vertical_padding),
)
