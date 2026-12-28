plugins {
    alias(libs.plugins.scene.android.feature)
}

android {
    namespace = "com.amahmouddm.scene.feature.discover.impl"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)

    implementation(projects.core.designsystem)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
