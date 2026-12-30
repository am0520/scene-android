package com.amahmouddm.scene.core.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandler
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger

/** A configurable HTTP engine for tests, independent of dependency injection. */
class TestNetworkEngine : HttpClientEngineFactory<MockEngineConfig> {
    private val responses = ConcurrentHashMap<String, ConcurrentLinkedQueue<MockRequestHandler>>()
    private val defaults = ConcurrentHashMap<String, MockRequestHandler>()
    private val requests = ConcurrentHashMap<String, AtomicInteger>()

    /** Enqueues a one-time response for the requested path. */
    fun enqueue(path: String, handler: MockRequestHandler) {
        responses.computeIfAbsent(path) { ConcurrentLinkedQueue() }.add(handler)
    }

    /** Sets a reusable response for when no queued response remains for the path. */
    fun respondTo(path: String, handler: MockRequestHandler) {
        defaults[path] = handler
    }

    fun requestCount(path: String): Int = requests[path]?.get() ?: 0

    override fun create(block: MockEngineConfig.() -> Unit): HttpClientEngine =
        MockEngine(
            MockEngineConfig().apply {
                block()
                addHandler { request ->
                    val path = request.url.encodedPath
                    requests.computeIfAbsent(path) { AtomicInteger() }.incrementAndGet()
                    val handler = responses[path]?.poll() ?: defaults[path]
                        ?: error("No response configured for $path")
                    handler(request)
                }
            },
        )
}
