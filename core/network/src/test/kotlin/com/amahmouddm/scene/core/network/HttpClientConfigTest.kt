package com.amahmouddm.scene.core.network

import com.amahmouddm.scene.core.common.ServerConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpTimeoutCapability
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class HttpClientConfigTest {

    @Test
    fun `requests use the configured client timeouts`() = runTest {
        // Arrange
        val engine = MockEngine { request ->
            // Assert
            val timeout = requireNotNull(
                request.getCapabilityOrNull(HttpTimeoutCapability),
            )

            assertEquals(10_000L, timeout.connectTimeoutMillis)
            assertEquals(15_000L, timeout.socketTimeoutMillis)
            assertEquals(15_000L, timeout.requestTimeoutMillis)

            respond(
                content = "{}",
                status = HttpStatusCode.OK,
            )
        }

        val client = HttpClient(engine) {
            configureNetworkClient(
                serverConfig = ServerConfig.create(
                    baseUrl = "",
                    accessToken = "",
                ),
            )
        }

        // Act
        client.get("https://example.com")
    }
}
