package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.background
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

internal val movieWidth = 124.dp
internal const val POSTER_RATIO = 2f / 3f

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

    when (state) {
        CategoryUiState.Loading -> LoadingSection(
            title = title,
            modifier = modifier,
        )

        is CategoryUiState.Error -> CategoryError(
            title = title,
            onRetry = { onAction(DiscoverAction.Retry(category)) },
            modifier = modifier,
        )

        is CategoryUiState.Content -> Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CategoryHeader(
                title = title,
                hasMore = state.hasMore,
                onSeeAll = { onAction(DiscoverAction.SeeAll(category)) },
            )

            LazyRow(
                state = rowState,
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(
                    items = state.preview,
                    key = { it.id },
                ) { movie ->
                    MovieItem(
                        movie = movie,
                        onClick = { onAction(DiscoverAction.OpenMovie(movie.id)) },
                    )
                }
            }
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
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp),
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
private fun LoadingSection(
    title: String,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.feature_discover_impl_loading, title)
    val color = MaterialTheme.colorScheme.surfaceContainerHigh
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = modifier.semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier
                .padding(start = 16.dp)
                .width(164.dp)
                .height(24.dp)
                .background(color = color, shape = shape),
        )

        LazyRow(
            userScrollEnabled = false,
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(PREVIEW_SIZE) {
                Box(
                    modifier = Modifier
                        .width(movieWidth)
                        .aspectRatio(POSTER_RATIO)
                        .background(color = color, shape = shape),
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
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp),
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
