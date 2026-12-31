plugins {
    alias(libs.plugins.scene.android.library)
}

android {
    namespace = "com.amahmouddm.scene.core.testing.screenshot"
}

dependencies {
    implementation(libs.roborazzi)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui.test)
}
