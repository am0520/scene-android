plugins {
    alias(libs.plugins.scene.android.feature)
}

android {
    namespace = "com.amahmouddm.scene.feature.category.impl"
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)
    api(projects.core.model)

    implementation(projects.core.movieUi)

    debugImplementation(projects.core.designsystem)
    debugImplementation(projects.core.sample)
    testImplementation(projects.core.designsystem)
    testImplementation(projects.core.sample)
}
