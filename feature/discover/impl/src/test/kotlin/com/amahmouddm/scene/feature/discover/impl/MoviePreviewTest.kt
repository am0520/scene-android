package com.amahmouddm.scene.feature.discover.impl

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MoviePreviewTest {
    @Test
    fun `the preview takes eight distinct movies in source order`() {
        // Arrange
        val ids = listOf(9, 1, 4, 1, 6, 2, 7, 5, 3, 8)

        // Act
        val content = CategoryUiState.Content(ids.map { DiscoverMovie(id = it) })

        // Assert
        assertEquals(listOf(9, 1, 4, 6, 2, 7, 5, 3), content.preview.map { it.id })
    }

    @Test
    fun `a duplicate ninth movie keeps See all hidden`() {
        // Arrange
        val movies = (1..8).map { DiscoverMovie(id = it) }

        // Act
        val content = CategoryUiState.Content(movies + movies.first())

        // Assert
        assertFalse(content.hasMore)
    }
}
