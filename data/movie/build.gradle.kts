plugins {
    alias(libs.plugins.scene.kotlin.jvm)
    alias(libs.plugins.scene.hilt)
    alias(libs.plugins.kotlin.serialization)
    `java-test-fixtures`
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)

    implementation(projects.core.network)
    implementation(libs.kotlinx.serialization.core)

    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.kotlinx.coroutines.test)
}
