plugins {
    alias(libs.plugins.scene.kotlin.jvm)
}

dependencies {
    api(libs.kotlinx.coroutines.test)

    implementation(libs.junit)
}
