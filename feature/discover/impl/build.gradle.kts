plugins {
    alias(libs.plugins.scene.android.feature)
}

android {
    namespace = "com.amahmouddm.scene.feature.discover.impl"
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
}
