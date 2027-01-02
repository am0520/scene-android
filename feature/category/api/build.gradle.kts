plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.amahmouddm.scene.feature.category.api"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    api(projects.core.model)

    implementation(libs.kotlinx.serialization.core)
}
