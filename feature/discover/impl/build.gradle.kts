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

    implementation(projects.core.common)
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.data.movie)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    debugImplementation(projects.core.sample)
    testImplementation(projects.core.sample)
}
