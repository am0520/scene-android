package com.amahmouddm.scene.feature.discover.impl.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.AndroidUiModes
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.amahmouddm.scene.core.designsystem.theme.AppTheme
import com.amahmouddm.scene.core.model.MovieCategory
import com.amahmouddm.scene.core.sample.sampleMoviesFor
import com.amahmouddm.scene.feature.discover.impl.CategoryContent
import com.amahmouddm.scene.feature.discover.impl.CategoryScreen
import com.amahmouddm.scene.feature.discover.impl.CategoryScreenUiState
import com.amahmouddm.scene.feature.discover.impl.MovieGridPagination

@Preview(
    name = "Category",
    widthDp = 411,
    heightDp = 891,
    uiMode = AndroidUiModes.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Wide category",
    widthDp = 840,
    heightDp = 900,
)
@Composable
private fun CategoryPreview(
    @PreviewParameter(CategoryPreviewParameterProvider::class) state: CategoryScreenUiState,
) {
    AppTheme {
        CategoryScreen(
            category = MovieCategory.TOP_RATED,
            state = state,
            onAction = {},
        )
    }
}

internal class CategoryPreviewParameterProvider : PreviewParameterProvider<CategoryScreenUiState> {
    private val movies = sampleMoviesFor(MovieCategory.TOP_RATED)
    private val states = linkedMapOf(
        "Loading" to CategoryScreenUiState(),
        "Success" to CategoryScreenUiState(content = CategoryContent.Success(movies)),
        "Empty" to CategoryScreenUiState(content = CategoryContent.Empty),
        "Offline" to CategoryScreenUiState(content = CategoryContent.Error(isOffline = true)),
        "Page error" to CategoryScreenUiState(
            content = CategoryContent.Success(
                movies = movies,
                pagination = MovieGridPagination.ERROR,
            ),
        ),
    )

    override val values: Sequence<CategoryScreenUiState> = states.values.asSequence()

    override fun getDisplayName(index: Int): String? = states.keys.elementAtOrNull(index)
}
