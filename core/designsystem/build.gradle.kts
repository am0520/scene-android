plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.scene.android.compose.runtime)
}

android {
    namespace = "com.amahmouddm.scene.core.designsystem"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)

    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.text.googleFonts)

    debugImplementation(libs.androidx.compose.ui.tooling.preview)
}
