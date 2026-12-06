package com.amahmouddm.scene.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.navigation.Navigator
import com.amahmouddm.scene.core.navigation.rememberNavigationState
import kotlinx.serialization.Serializable

@Composable
internal fun SApp(
    modifier: Modifier = Modifier,
) {
    AppTheme {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = modifier
                .fillMaxSize()
        ) {
            val navigationState = rememberNavigationState(
                startRoute = HomeNavKey,
                topLevelRoutes = setOf(
                    HomeNavKey,
                    FavouritesNavKey
                )
            )

            val navigator = remember(navigationState) {
                Navigator(navigationState)
            }

            val entryProvider = remember(navigator) {
                entryProvider<NavKey> {
                    entry<HomeNavKey> {
                        PlaceholderScreen(
                            title = "Home",
                            onItemClick = { id ->
                                navigator.navigate(DetailsNavKey(id, "Home"))
                            }
                        )
                    }

                    entry<FavouritesNavKey> {
                        PlaceholderScreen(
                            title = "Favourites",
                            onItemClick = { id ->
                                navigator.navigate(DetailsNavKey(id, "Favourites"))
                            }
                        )
                    }

                    entry<DetailsNavKey> { route ->
                        PlaceholderDetailsScreen(
                            id = route.id,
                            source = route.source,
                            onBack = navigator::goBack
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeContentPadding()
            ) {
                Row {
                    Button(onClick = { navigator.navigate(HomeNavKey) }) {
                        Text("Home")
                    }

                    Button(onClick = { navigator.navigate(FavouritesNavKey) }) {
                        Text("Favourites")
                    }
                }

                NavDisplay(
                    entries = navigationState.toDecoratedEntries(entryProvider),
                    onBack = navigator::goBack,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Serializable
private data object HomeNavKey : NavKey

@Serializable
private data object FavouritesNavKey : NavKey

@Serializable
private data class DetailsNavKey(
    val id: Int,
    val source: String,
) : NavKey

@Composable
private fun PlaceholderScreen(
    title: String,
    onItemClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .wrapContentSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 40.sp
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
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Details $id",
            fontSize = 40.sp
        )

        Text("Opened from $source")

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Test state retention") }
        )

        Button(onClick = onBack) {
            Text("Go back")
        }
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun SAppPreview() {
    AppTheme {
        SApp()
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderScreenPreview() {
    AppTheme {
        PlaceholderScreen(
            title = "Home",
            onItemClick = {}
        )
    }
}

@Preview(uiMode = AndroidUiModes.UI_MODE_NIGHT_YES)
@Composable
private fun PlaceholderDetailsScreenPreview() {
    AppTheme {
        PlaceholderDetailsScreen(
            id = 1,
            source = "Home",
            onBack = {}
        )
    }
}
