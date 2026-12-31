package com.amahmouddm.scene.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteItem
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffoldValue
import androidx.compose.material3.adaptive.navigationsuite.rememberNavigationSuiteScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.amahmouddm.scene.R
import com.amahmouddm.scene.core.designsystem.R as DesignSystemR
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.navigation.Navigator
import com.amahmouddm.scene.core.navigation.rememberNavigationState
import com.amahmouddm.scene.core.navigation.toDecoratedEntries
import com.amahmouddm.scene.feature.category.api.CategoryNavKey
import com.amahmouddm.scene.feature.category.impl.CategoryRoute
import com.amahmouddm.scene.feature.discover.api.DiscoverNavKey
import com.amahmouddm.scene.feature.discover.api.R as DiscoverR
import com.amahmouddm.scene.feature.discover.impl.DiscoverRoute
import kotlinx.serialization.Serializable

@Composable
internal fun SApp(
    modifier: Modifier = Modifier,
) {
    AppTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = modifier
                .fillMaxSize(),
        ) {
            val navigationState = rememberNavigationState(
                startRoute = DiscoverNavKey,
                topLevelRoutes = topLevelDestinations
                    .map { it.route }
                    .toSet(),
            )

            val navigator = remember(navigationState) {
                Navigator(navigationState)
            }

            val entryProvider = remember(navigator) {
                entryProvider {
                    entry<DiscoverNavKey> {
                        val source = stringResource(DiscoverR.string.feature_discover_api_title)
                        DiscoverRoute(
                            onMovieClick = { id ->
                                navigator.navigate(DetailsNavKey(id, source))
                            },
                            onCategoryClick = { category ->
                                navigator.navigate(CategoryNavKey(category))
                            },
                        )
                    }

                    entry<CategoryNavKey> { route ->
                        val source = stringResource(R.string.category)
                        CategoryRoute(
                            category = route.category,
                            onMovieClick = { id ->
                                navigator.navigate(DetailsNavKey(id, source))
                            },
                            onBack = navigator::goBack,
                        )
                    }

                    entry<FavouritesNavKey> {
                        val source = stringResource(R.string.favourites)
                        PlaceholderScreen(
                            title = source,
                            onItemClick = { id ->
                                navigator.navigate(DetailsNavKey(id, source))
                            },
                        )
                    }

                    entry<DetailsNavKey> { route ->
                        PlaceholderDetailsScreen(
                            id = route.id,
                            source = route.source,
                            onBack = navigator::goBack,
                        )
                    }
                }
            }

            SAppScaffold(
                selectedRoute = navigationState.topLevelRoute,
                showNavigation = navigationState.currentRoute == navigationState.topLevelRoute,
                onNavigate = navigator::navigate,
            ) {
                NavDisplay(
                    entries = navigationState.toDecoratedEntries(entryProvider),
                    onBack = navigator::goBack,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@Composable
internal fun SAppScaffold(
    selectedRoute: NavKey,
    showNavigation: Boolean,
    onNavigate: (route: NavKey) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val scaffoldState = rememberNavigationSuiteScaffoldState(
        initialValue = if (showNavigation) {
            NavigationSuiteScaffoldValue.Visible
        } else {
            NavigationSuiteScaffoldValue.Hidden
        },
    )

    LaunchedEffect(showNavigation) {
        if (showNavigation) {
            scaffoldState.show()
        } else {
            scaffoldState.hide()
        }
    }

    NavigationSuiteScaffold(
        state = scaffoldState,
        navigationItems = {
            topLevelDestinations.forEach { destination ->
                NavigationSuiteItem(
                    selected = selectedRoute == destination.route,
                    onClick = {
                        onNavigate(destination.route)
                    },
                    icon = {
                        Icon(
                            painter = painterResource(destination.icon),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                    },
                    label = {
                        Text(stringResource(destination.label))
                    },
                )
            }
        },
        modifier = modifier.fillMaxSize(),
        content = content,
    )
}

private data class TopLevelDestination(
    val route: NavKey,
    @StringRes
    val label: Int,
    @DrawableRes
    val icon: Int,
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = DiscoverNavKey,
        label = DiscoverR.string.feature_discover_api_title,
        icon = DesignSystemR.drawable.core_designsystem_explore,
    ),
    TopLevelDestination(
        route = FavouritesNavKey,
        label = R.string.favourites,
        icon = R.drawable.ic_launcher_foreground,
    ),
)

@Serializable
internal data object FavouritesNavKey : NavKey

@Serializable
internal data class DetailsNavKey(
    val id: Int,
    val source: String,
) : NavKey

@Composable
internal fun PlaceholderScreen(
    title: String,
    onItemClick: (itemId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .wrapContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = title,
            fontSize = 40.sp,
        )

        Button(onClick = { onItemClick(1) }) {
            Text("Open item 1")
        }

        Button(onClick = { onItemClick(2) }) {
            Text("Open item 2")
        }
    }
}

@Composable
private fun PlaceholderDetailsScreen(
    id: Int,
    source: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .wrapContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Details $id",
            fontSize = 40.sp,
        )

        Text("Opened from $source")

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Test state retention") },
        )

        Button(onClick = onBack) {
            Text("Go back")
        }
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderScreenPreview() {
    AppTheme {
        PlaceholderScreen(
            title = stringResource(R.string.favourites),
            onItemClick = {},
        )
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderDetailsScreenPreview() {
    AppTheme {
        PlaceholderDetailsScreen(
            id = 1,
            source = stringResource(DiscoverR.string.feature_discover_api_title),
            onBack = {},
        )
    }
}
