plugins {
    alias(libs.plugins.scene.kotlin.jvm)
    alias(libs.plugins.scene.hilt)
}

dependencies {
    api(platform(libs.ktor.bom))
    api(libs.ktor.client.core)
    api(projects.core.common)

    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.contentNegotiation)
    implementation(libs.ktor.serialization.kotlinxJson)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.ktor.client.mock)
}
