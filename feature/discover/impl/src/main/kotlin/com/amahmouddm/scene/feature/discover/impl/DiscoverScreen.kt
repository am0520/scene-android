package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.data.movie.MovieCategory

@Composable
internal fun DiscoverScreen(
    state: DiscoverUiState,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = rememberRefreshSnackbarHostState(state, onAction)

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            val appName = stringResource(DesignSystemR.string.core_designsystem_app_name)
            TopAppBar(
                title = { Text(appName) },
                actions = {
                    IconButton(onClick = { onAction(DiscoverAction.About) }) {
                        Icon(
                            painter = painterResource(R.drawable.feature_discover_impl_info),
                            contentDescription = stringResource(
                                R.string.feature_discover_impl_about,
                                appName,
                            ),
                        )
                    }
                },
            )
        },
    ) { padding ->
        val refresh = stringResource(R.string.feature_discover_impl_refresh)
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { onAction(DiscoverAction.Refresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .semantics {
                    customActions = listOf(
                        CustomAccessibilityAction(label = refresh) {
                            onAction(DiscoverAction.Refresh)
                            true
                        },
                    )
                },
        ) {
            DiscoverContent(
                state = state,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun rememberRefreshSnackbarHostState(
    state: DiscoverUiState,
    onAction: (action: DiscoverAction) -> Unit,
): SnackbarHostState {
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnAction by rememberUpdatedState(onAction)
    val refreshError = stringResource(R.string.feature_discover_impl_refresh_error)
    val retry = stringResource(R.string.feature_discover_impl_retry)

    LaunchedEffect(state.isRefreshing, state.failedRefreshCategories, refreshError, retry) {
        if (!state.isRefreshing && state.failedRefreshCategories.isNotEmpty()) {
            val result = snackbarHostState.showSnackbar(
                message = refreshError,
                actionLabel = retry,
                duration = SnackbarDuration.Long,
            )
            currentOnAction(
                if (result == SnackbarResult.ActionPerformed) {
                    DiscoverAction.RetryRefresh
                } else {
                    DiscoverAction.DismissRefreshError
                },
            )
        }
    }

    return snackbarHostState
}

@Composable
private fun DiscoverContent(
    state: DiscoverUiState,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // Retain per-category scroll state across row composition changes.
    val rowStates = MovieCategory.entries.associateWith { rememberLazyListState() }
    val visibleCategories = MovieCategory.entries.filterNot {
        val section = state[it]
        section is CategoryUiState.Content && section.preview.isEmpty()
    }

    when {
        visibleCategories.isEmpty() -> DiscoverEmpty(
            onRefresh = { onAction(DiscoverAction.Refresh) },
            modifier = modifier,
        )

        MovieCategory.entries.all { state[it] is CategoryUiState.Error } -> DiscoverError(
            isOffline = state.categories.values.any {
                it is CategoryUiState.Error && it.isOffline
            },
            onRetry = { onAction(DiscoverAction.RetryAll) },
            modifier = modifier,
        )

        else -> DiscoverSections(
            categories = visibleCategories,
            state = state,
            listState = listState,
            rowStates = rowStates,
            onAction = onAction,
            modifier = modifier,
        )
    }
}

@Composable
private fun DiscoverEmpty(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DiscoverMessage(
        text = stringResource(R.string.feature_discover_impl_empty),
        action = stringResource(R.string.feature_discover_impl_refresh),
        onClick = onRefresh,
        modifier = modifier,
    )
}

@Composable
private fun DiscoverError(
    isOffline: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DiscoverMessage(
        text = stringResource(
            if (isOffline) {
                R.string.feature_discover_impl_offline
            } else {
                R.string.feature_discover_impl_error
            },
        ),
        action = stringResource(R.string.feature_discover_impl_retry),
        onClick = onRetry,
        modifier = modifier,
    )
}

@Composable
private fun DiscoverSections(
    categories: List<MovieCategory>,
    state: DiscoverUiState,
    listState: LazyListState,
    rowStates: Map<MovieCategory, LazyListState>,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            vertical = dimensionResource(R.dimen.feature_discover_impl_sections_vertical_padding),
        ),
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.feature_discover_impl_section_spacing),
        ),
    ) {
        items(
            items = categories,
            key = { it.name },
        ) { category ->
            CategorySection(
                category = category,
                state = state[category],
                rowState = rowStates.getValue(category),
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun DiscoverMessage(
    text: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val horizontalPadding = dimensionResource(
        DesignSystemR.dimen.core_designsystem_layout_horizontal_margin,
    ) + dimensionResource(R.dimen.feature_discover_impl_message_extra_horizontal_padding)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = horizontalPadding,
                vertical = dimensionResource(
                    R.dimen.feature_discover_impl_message_vertical_padding,
                ),
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensionResource(R.dimen.feature_discover_impl_message_spacing),
            Alignment.CenterVertically,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )

        Button(onClick = onClick) {
            Text(action)
        }
    }
}
