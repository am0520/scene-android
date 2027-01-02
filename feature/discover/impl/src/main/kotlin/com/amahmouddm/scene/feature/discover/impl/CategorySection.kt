package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.ui.MovieItem
import com.amahmouddm.scene.core.ui.MovieItemLoading
import com.amahmouddm.scene.core.ui.R as UiR
import com.amahmouddm.scene.core.ui.ShimmerPlaceholder
import com.amahmouddm.scene.core.ui.rememberShimmerProgress
import com.amahmouddm.scene.core.ui.titleResource

@Composable
internal fun CategorySection(
    category: MovieCategory,
    state: CategoryUiState,
    rowState: LazyListState,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(category.titleResource())
    val margin = dimensionResource(DesignSystemR.dimen.core_designsystem_layout_horizontal_margin)
    val actionEdgeAdjustment = dimensionResource(
        R.dimen.feature_discover_impl_category_action_edge_adjustment,
    )
    val rowPadding = PaddingValues(horizontal = margin)
    val headerModifier = Modifier
        .fillMaxWidth()
        .padding(start = margin, end = margin - actionEdgeAdjustment)

    when (state) {
        is CategoryUiState.Loading -> LoadingSection(
            title = title,
            horizontalPadding = margin,
            modifier = modifier,
        )

        is CategoryUiState.Content -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.feature_discover_impl_category_spacing),
            ),
        ) {
            CategoryHeader(
                title = title,
                hasMore = state.hasMore,
                onSeeAll = { onAction(DiscoverAction.SeeAll(category)) },
                modifier = headerModifier,
            )

            MovieRow(
                movies = state.preview,
                rowState = rowState,
                onMovieClick = { onAction(DiscoverAction.OpenMovie(it)) },
                contentPadding = rowPadding,
            )
        }

        is CategoryUiState.Error -> CategoryError(
            title = title,
            onRetry = { onAction(DiscoverAction.Retry(category)) },
            modifier = modifier.then(headerModifier),
        )
    }
}

@Composable
private fun CategoryHeader(
    title: String,
    hasMore: Boolean,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )

        if (hasMore) {
            val description = stringResource(R.string.feature_discover_impl_see_all_category, title)
            TextButton(
                onClick = onSeeAll,
                modifier = Modifier.semantics { contentDescription = description },
            ) {
                Text(stringResource(R.string.feature_discover_impl_see_all))
            }
        }
    }
}

@Composable
private fun MovieRow(
    movies: List<Movie>,
    rowState: LazyListState,
    onMovieClick: (movieId: Int) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val movieWidth = dimensionResource(UiR.dimen.core_ui_movie_width)
    LazyRow(
        state = rowState,
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(UiR.dimen.core_ui_movie_spacing),
        ),
    ) {
        items(
            items = movies,
            key = { it.id },
        ) { movie ->
            MovieItem(
                movie = movie,
                onClick = { onMovieClick(movie.id) },
                modifier = Modifier.width(movieWidth),
            )
        }
    }
}

@Composable
private fun LoadingSection(
    title: String,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(UiR.string.core_ui_loading, title)
    val progress = rememberShimmerProgress()
    val movieWidth = dimensionResource(UiR.dimen.core_ui_movie_width)

    Column(
        modifier = modifier.semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.feature_discover_impl_loading_spacing),
        ),
    ) {
        ShimmerPlaceholder(
            progress = progress,
            modifier = Modifier
                .padding(start = horizontalPadding)
                .width(dimensionResource(R.dimen.feature_discover_impl_loading_heading_width))
                .height(dimensionResource(R.dimen.feature_discover_impl_loading_heading_height)),
        )

        LazyRow(
            userScrollEnabled = false,
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(UiR.dimen.core_ui_movie_spacing),
            ),
        ) {
            items(PREVIEW_SIZE) {
                MovieItemLoading(
                    progress = progress,
                    modifier = Modifier.width(movieWidth),
                )
            }
        }
    }
}

@Composable
private fun CategoryError(
    title: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.feature_discover_impl_category_error, title),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        TextButton(onClick = onRetry) {
            Text(stringResource(UiR.string.core_ui_retry))
        }
    }
}
