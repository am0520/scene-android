package com.amahmouddm.scene.feature.category.impl.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.amahmouddm.scene.core.designsystem.preview.CompactPreview
import com.amahmouddm.scene.core.designsystem.preview.WidePreview
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.sample.sampleMoviesFor
import com.amahmouddm.scene.core.ui.MovieGridPagination
import com.amahmouddm.scene.feature.category.impl.CategoryContent
import com.amahmouddm.scene.feature.category.impl.CategoryScreen
import com.amahmouddm.scene.feature.category.impl.CategoryUiState

@CompactPreview
@WidePreview
@Composable
private fun CategoryPreview(
    @PreviewParameter(CategoryPreviewParameterProvider::class) state: CategoryUiState,
) {
    AppTheme {
        CategoryScreen(
            category = MovieCategory.TOP_RATED,
            state = state,
            onAction = {},
        )
    }
}

internal class CategoryPreviewParameterProvider : PreviewParameterProvider<CategoryUiState> {
    private val movies = sampleMoviesFor(MovieCategory.TOP_RATED)
    private val states = linkedMapOf(
        "Loading" to CategoryUiState(),
        "Success" to CategoryUiState(content = CategoryContent.Success(movies)),
        "Empty" to CategoryUiState(content = CategoryContent.Empty),
        "Error" to CategoryUiState(content = CategoryContent.Error()),
        "Offline" to CategoryUiState(content = CategoryContent.Error(isOffline = true)),
        "Pagination loading" to CategoryUiState(
            content = CategoryContent.Success(
                movies = movies,
                pagination = MovieGridPagination.LOADING,
            ),
        ),
        "Pagination error" to CategoryUiState(
            content = CategoryContent.Success(
                movies = movies,
                pagination = MovieGridPagination.ERROR,
            ),
        ),
    )

    override val values: Sequence<CategoryUiState> = states.values.asSequence()

    override fun getDisplayName(index: Int): String? = states.keys.elementAtOrNull(index)
}
