package com.amahmouddm.scene.feature.discover.impl

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun DiscoverRoute(
    onMovieClick: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    DiscoverRouteContent(
        onMovieClick = onMovieClick,
        modifier = modifier,
    )
}

@Composable
internal fun DiscoverRouteContent(
    onMovieClick: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DiscoverViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DiscoverScreen(
        state = state,
        onAction = { action ->
            when (action) {
                is DiscoverAction.OpenMovie -> onMovieClick(action.id)

                DiscoverAction.About, is DiscoverAction.SeeAll -> Toast.makeText(
                    context,
                    R.string.feature_discover_impl_sample_notice,
                    Toast.LENGTH_SHORT,
                ).show()

                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}
