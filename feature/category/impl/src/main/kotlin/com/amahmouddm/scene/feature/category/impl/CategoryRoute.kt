package com.amahmouddm.scene.feature.category.impl

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amahmouddm.scene.core.model.MovieCategory

@Composable
fun CategoryRoute(
    category: MovieCategory,
    onMovieClick: (movieId: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CategoryRouteContent(
        category = category,
        onMovieClick = onMovieClick,
        onBack = onBack,
        modifier = modifier,
        viewModel = hiltViewModel<CategoryViewModel, CategoryViewModel.Factory>(
            creationCallback = { factory -> factory.create(category) },
        ),
    )
}

@Composable
internal fun CategoryRouteContent(
    category: MovieCategory,
    onMovieClick: (movieId: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CategoryScreen(
        category = category,
        state = state,
        onAction = { action ->
            when (action) {
                CategoryAction.Back -> onBack()
                is CategoryAction.OpenMovie -> onMovieClick(action.id)
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}
