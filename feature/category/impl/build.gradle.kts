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
    api(projects.core.navigation)

    implementation(projects.core.common)
    implementation(projects.core.designsystem)
    implementation(projects.core.ui)
    implementation(projects.feature.category.api)
    implementation(projects.data.movie)
    implementation(libs.kotlinx.coroutines.core)

    debugImplementation(projects.core.sample)
    testImplementation(projects.core.sample)
    testImplementation(projects.core.testing.coroutines)
}
