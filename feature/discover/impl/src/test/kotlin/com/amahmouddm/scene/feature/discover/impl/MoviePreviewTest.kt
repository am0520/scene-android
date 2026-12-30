package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.model.Movie
import org.junit.Assert.assertEquals
import org.junit.Test

class MoviePreviewTest {
    @Test
    fun `the preview takes eight movies in source order`() {
        // Arrange
        val ids = listOf(9, 1, 4, 6, 2, 7, 5, 3, 8)

        // Act
        val content = CategoryUiState.Content(ids.map { Movie(id = it) })

        // Assert
        assertEquals(listOf(9, 1, 4, 6, 2, 7, 5, 3), content.preview.map { it.id })
    }
}
