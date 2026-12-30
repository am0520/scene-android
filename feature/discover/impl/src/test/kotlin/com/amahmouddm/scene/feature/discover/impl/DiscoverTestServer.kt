package com.amahmouddm.scene.feature.discover.impl

import com.amahmouddm.scene.core.model.MovieCategory
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockEngineConfig
import io.ktor.client.engine.mock.MockRequestHandler
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger

internal class DiscoverTestServer : HttpClientEngineFactory<MockEngineConfig> {
    private val responses =
        ConcurrentHashMap<MovieCategory, ConcurrentLinkedQueue<MockRequestHandler>>()
    private val requests = ConcurrentHashMap<MovieCategory, AtomicInteger>()

    fun enqueue(category: MovieCategory, handler: MockRequestHandler) {
        responses.computeIfAbsent(category) { ConcurrentLinkedQueue() }.add(handler)
    }

    fun requestCount(category: MovieCategory): Int = requests[category]?.get() ?: 0

    override fun create(block: MockEngineConfig.() -> Unit): HttpClientEngine =
        MockEngine(
            MockEngineConfig().apply {
                block()
                addHandler { request ->
                    val category = when (request.url.encodedPath) {
                        "/3/trending/movie/week" -> MovieCategory.TRENDING_THIS_WEEK
                        "/3/movie/now_playing" -> MovieCategory.NOW_PLAYING
                        "/3/movie/top_rated" -> MovieCategory.TOP_RATED
                        else -> error("Unexpected request: ${request.url.encodedPath}")
                    }
                    requests.computeIfAbsent(category) { AtomicInteger() }.incrementAndGet()
                    val handler = responses[category]?.poll()
                        ?: error("No response queued for $category")
                    handler(request)
                }
            },
        )
}
