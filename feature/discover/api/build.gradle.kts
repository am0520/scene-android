plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.amahmouddm.scene.feature.discover.api"
}

dependencies {
    api(libs.androidx.navigation3.runtime)

    implementation(libs.kotlinx.serialization.core)
}
