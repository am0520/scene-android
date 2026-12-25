package com.amahmouddm.scene.core.common

import kotlin.test.Test
import kotlin.test.assertEquals

class ServerConfigTest {

    @Test
    fun `adds a trailing slash when the base URL lacks one`() {
        // Act
        val config = ServerConfig.create(
            baseUrl = "https://example.com",
            accessToken = "token",
        )

        // Assert
        assertEquals(
            expected = "https://example.com/",
            actual = config.baseUrl,
        )
    }

    @Test
    fun `keeps an existing trailing slash on the base URL`() {
        // Act
        val config = ServerConfig.create(
            baseUrl = "https://example.com/",
            accessToken = "token",
        )

        // Assert
        assertEquals(
            expected = "https://example.com/",
            actual = config.baseUrl,
        )
    }
}
