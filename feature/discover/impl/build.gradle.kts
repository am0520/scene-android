plugins {
    alias(libs.plugins.scene.android.feature)
}

android {
    namespace = "com.amahmouddm.scene.feature.discover.impl"
}

dependencies {
    @Suppress("AvoidDuplicateDependencies")
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)

    implementation(projects.core.designsystem)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
