plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.scene.android.compose.ui)
    alias(libs.plugins.scene.android.test.robolectric)
}

android {
    namespace = "com.amahmouddm.scene.core.ui"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.material3)
    api(projects.core.model)

    implementation(projects.core.designsystem)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    debugImplementation(projects.core.sample)
    testImplementation(projects.core.sample)
}
