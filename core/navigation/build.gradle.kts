plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.scene.android.compose.runtime)
}

android {
    namespace = "com.amahmouddm.scene.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)

    implementation(libs.androidx.compose.runtimeSaveable)
}
