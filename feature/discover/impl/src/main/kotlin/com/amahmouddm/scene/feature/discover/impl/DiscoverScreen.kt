package com.amahmouddm.scene.feature.discover.impl

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR

@Composable
internal fun DiscoverScreen(
    state: DiscoverUiState,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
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
private fun DiscoverContent(
    state: DiscoverUiState,
    onAction: (action: DiscoverAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    // Keep each row's position while its category is loading or off-screen.
    val rowStates = MovieCategory.entries.associateWith { rememberLazyListState() }
    val visible = MovieCategory.entries.filterNot {
        val section = state[it]
        section is CategoryUiState.Content && section.preview.isEmpty()
    }

    when {
        visible.isEmpty() -> DiscoverMessage(
            text = stringResource(R.string.feature_discover_impl_empty),
            action = stringResource(R.string.feature_discover_impl_refresh),
            onClick = { onAction(DiscoverAction.Refresh) },
            modifier = modifier,
        )

        MovieCategory.entries.all { state[it] is CategoryUiState.Error } -> {
            val offline = state.categories.values.any {
                it is CategoryUiState.Error && it.isOffline
            }
            DiscoverMessage(
                text = stringResource(
                    if (offline) {
                        R.string.feature_discover_impl_offline
                    } else {
                        R.string.feature_discover_impl_error
                    },
                ),
                action = stringResource(R.string.feature_discover_impl_retry),
                onClick = { onAction(DiscoverAction.RetryAll) },
                modifier = modifier,
            )
        }

        else -> LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            items(
                items = visible,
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
}

@Composable
private fun DiscoverMessage(
    text: String,
    action: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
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
}
