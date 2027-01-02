package com.amahmouddm.scene.feature.category.impl

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.ui.MovieGrid
import com.amahmouddm.scene.core.ui.MovieGridLoading
import com.amahmouddm.scene.core.ui.MovieGridPagination
import com.amahmouddm.scene.core.ui.MovieListMessage
import com.amahmouddm.scene.core.ui.R as UiR
import com.amahmouddm.scene.core.ui.rememberRefreshSnackbarHostState
import com.amahmouddm.scene.core.ui.titleResource

private const val PAGINATION_THRESHOLD = 6

@Composable
internal fun CategoryScreen(
    category: MovieCategory,
    state: CategoryUiState,
    onAction: (action: CategoryAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = stringResource(category.titleResource())
    val gridState = rememberLazyGridState()
    val snackbarHostState = rememberRefreshSnackbarHostState(
        isRefreshing = state.isRefreshing,
        failureKey = if (state.hasRefreshFailed) Unit else null,
        onRetry = { onAction(CategoryAction.RetryRefresh) },
        onDismiss = { onAction(CategoryAction.DismissRefreshError) },
    )

    CategoryPaginationEffect(
        state = state,
        gridState = gridState,
        onLoadNextPage = { onAction(CategoryAction.LoadNextPage) },
    )

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(title, modifier = Modifier.semantics { heading() }) },
                navigationIcon = {
                    IconButton(onClick = { onAction(CategoryAction.Back) }) {
                        Icon(
                            painter = painterResource(
                                DesignSystemR.drawable.core_designsystem_back,
                            ),
                            contentDescription = stringResource(
                                R.string.feature_category_impl_back,
                            ),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val refreshLabel = stringResource(UiR.string.core_ui_refresh)
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onAction(CategoryAction.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(label = refreshLabel) {
                            onAction(CategoryAction.Refresh)
                            true
                        },
                    )
                },
        ) {
            CategoryScreenContent(
                title = title,
                content = state.content,
                gridState = gridState,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun CategoryScreenContent(
    title: String,
    content: CategoryContent,
    gridState: LazyGridState,
    onAction: (action: CategoryAction) -> Unit,
) {
    when (content) {
        is CategoryContent.Loading -> MovieGridLoading(
            description = stringResource(UiR.string.core_ui_loading, title),
        )

        is CategoryContent.Success -> MovieGrid(
            movies = content.movies,
            gridState = gridState,
            pagination = content.pagination,
            onMovieClick = { onAction(CategoryAction.OpenMovie(it)) },
            onRetryPage = { onAction(CategoryAction.RetryNextPage) },
        )

        is CategoryContent.Empty -> MovieListMessage(
            text = stringResource(R.string.feature_category_impl_empty),
            action = stringResource(UiR.string.core_ui_refresh),
            onClick = { onAction(CategoryAction.Refresh) },
        )

        is CategoryContent.Error -> MovieListMessage(
            text = stringResource(
                if (content.isOffline) {
                    UiR.string.core_ui_offline
                } else {
                    UiR.string.core_ui_error
                },
            ),
            action = stringResource(UiR.string.core_ui_retry),
            onClick = { onAction(CategoryAction.RetryInitialLoad) },
        )
    }
}

@Composable
private fun CategoryPaginationEffect(
    state: CategoryUiState,
    gridState: LazyGridState,
    onLoadNextPage: () -> Unit,
) {
    val content = state.content as? CategoryContent.Success ?: return
    if (
        !content.canLoadMore || state.isRefreshing || content.pagination != MovieGridPagination.IDLE
    ) {
        return
    }

    val currentOnLoadNextPage by rememberUpdatedState(onLoadNextPage)
    val movieCount = content.movies.size

    LaunchedEffect(gridState, movieCount) {
        snapshotFlow {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.maxOfOrNull { it.index }
            lastVisible != null && movieCount - 1 - lastVisible <= PAGINATION_THRESHOLD
        }.collect { nearEnd ->
            if (nearEnd) {
                currentOnLoadNextPage()
            }
        }
    }
}
