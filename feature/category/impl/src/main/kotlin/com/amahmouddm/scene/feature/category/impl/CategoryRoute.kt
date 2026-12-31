package com.amahmouddm.scene.feature.category.impl

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.amahmouddm.scene.core.model.MovieCategory

@Composable
fun CategoryRoute(
    category: MovieCategory,
    onMovieClick: (movieId: Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CategoryScreen(
        category = category,
        // Placeholder until the UI state step supplies real category content.
        state = CategoryUiState(),
        onAction = { action ->
            when (action) {
                CategoryAction.Back -> onBack()
                is CategoryAction.OpenMovie -> onMovieClick(action.id)
                else -> Unit
            }
        },
        modifier = modifier,
    )
}
