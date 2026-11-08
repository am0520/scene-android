plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.scene.android.compose)
}

android {
    namespace = "com.amahmouddm.scene.core.designsystem"
}

dependencies {
    api(libs.androidx.compose.material3)

    implementation(libs.androidx.compose.ui.text.googleFonts)
}
