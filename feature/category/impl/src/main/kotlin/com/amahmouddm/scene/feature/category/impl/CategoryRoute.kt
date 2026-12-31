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
    // Temporary UI-only state until the category ViewModel supplies real data.
    CategoryScreen(
        category = category,
        state = CategoryScreenUiState(),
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
