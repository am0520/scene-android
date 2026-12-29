plugins {
    alias(libs.plugins.scene.kotlin.jvm)
    alias(libs.plugins.scene.hilt)
    alias(libs.plugins.kotlin.serialization)
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)

    implementation(projects.core.network)
    implementation(libs.kotlinx.serialization.core)

    testImplementation(libs.ktor.client.mock)
}
