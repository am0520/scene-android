plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.scene.android.compose.ui)
    alias(libs.plugins.scene.android.test.robolectric)
}

android {
    namespace = "com.amahmouddm.scene.core.movieui"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.foundation)
    api(projects.core.model)

    implementation(projects.core.designsystem)
    implementation(libs.androidx.compose.material3)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(projects.core.sample)
}
