package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.core.model.Movie
import com.amahmouddm.scene.core.model.MovieCategory

internal const val POSTER_RATIO = 2f / 3f
private const val SHIMMER_DURATION_MILLIS = 1500
private const val SHIMMER_HIGHLIGHT_ALPHA = 0.08f

@Composable
internal fun CategorySection(
    category: MovieCategory,
    state: CategoryUiState,
    rowState: LazyListState,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(
        when (category) {
            MovieCategory.TRENDING_THIS_WEEK -> R.string.feature_discover_impl_trending
            MovieCategory.NOW_PLAYING -> R.string.feature_discover_impl_now_playing
            MovieCategory.TOP_RATED -> R.string.feature_discover_impl_top_rated
        },
    )
    val margin = dimensionResource(DesignSystemR.dimen.core_designsystem_layout_horizontal_margin)
    val actionEdgeAdjustment = dimensionResource(
        R.dimen.feature_discover_impl_category_action_edge_adjustment,
    )
    val rowPadding = PaddingValues(horizontal = margin)
    val headerModifier = Modifier
        .fillMaxWidth()
        .padding(start = margin, end = margin - actionEdgeAdjustment)

    when (state) {
        CategoryUiState.Loading -> LoadingSection(
            title = title,
            horizontalPadding = margin,
            modifier = modifier,
        )

        is CategoryUiState.Error -> CategoryError(
            title = title,
            onRetry = { onAction(DiscoverAction.Retry(category)) },
            modifier = modifier.then(headerModifier),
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
    val movieWidth = dimensionResource(R.dimen.feature_discover_impl_movie_width)
    LazyRow(
        state = rowState,
        modifier = modifier,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.feature_discover_impl_movie_spacing),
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
    val description = stringResource(R.string.feature_discover_impl_loading, title)
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    val highlight = MaterialTheme.colorScheme.onSurface.copy(alpha = SHIMMER_HIGHLIGHT_ALPHA)
    val shape = MaterialTheme.shapes.medium
    val transition = rememberInfiniteTransition(label = "category shimmer")
    val progress = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = SHIMMER_DURATION_MILLIS, easing = LinearEasing),
        ),
        label = "shimmer progress",
    )
    val movieWidth = dimensionResource(R.dimen.feature_discover_impl_movie_width)

    Column(
        modifier = modifier.semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.feature_discover_impl_loading_spacing),
        ),
    ) {
        Box(
            modifier = Modifier
                .padding(start = horizontalPadding)
                .width(dimensionResource(R.dimen.feature_discover_impl_loading_heading_width))
                .height(dimensionResource(R.dimen.feature_discover_impl_loading_heading_height))
                .shimmer(color, highlight, shape, progress),
        )

        LazyRow(
            userScrollEnabled = false,
            contentPadding = PaddingValues(horizontal = horizontalPadding),
            horizontalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.feature_discover_impl_movie_spacing),
            ),
        ) {
            items(PREVIEW_SIZE) {
                Box(
                    modifier = Modifier
                        .width(movieWidth)
                        .aspectRatio(POSTER_RATIO)
                        .shimmer(color, highlight, shape, progress),
                )
            }
        }
    }
}

private fun Modifier.shimmer(
    color: Color,
    highlight: Color,
    shape: Shape,
    progress: State<Float>,
): Modifier = clip(shape).drawBehind {
    drawRect(color)

    // At both ends of the animation, the highlight is entirely outside the placeholder.
    val start = size.width * (progress.value * 2f - 1f)
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, highlight, Color.Transparent),
            start = Offset(start, 0f),
            end = Offset(start + size.width, 0f),
        ),
    )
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
            Text(stringResource(R.string.feature_discover_impl_retry))
        }
    }
}
