package com.amahmouddm.scene.feature.discover.impl.di

import com.amahmouddm.scene.core.common.ServerConfig
import com.amahmouddm.scene.core.network.TestNetworkEngine
import com.amahmouddm.scene.core.network.di.NetworkEngineFactoryModule
import com.amahmouddm.scene.core.network.testServerConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import javax.inject.Singleton

@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [NetworkEngineFactoryModule::class, ServerConfigModule::class],
)
internal object DiscoverTestNetworkModule {
    @Provides
    @Singleton
    fun provideTestNetworkEngine(): TestNetworkEngine = TestNetworkEngine()

    @Provides
    fun provideNetworkEngineFactory(
        engine: TestNetworkEngine,
    ): HttpClientEngineFactory<HttpClientEngineConfig> = engine

    @Provides
    fun provideServerConfig(): ServerConfig = testServerConfig
}
