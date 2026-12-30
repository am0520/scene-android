plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.scene.android.compose.runtime)
    alias(libs.plugins.scene.android.test.robolectric)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.amahmouddm.scene.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    @Suppress("AvoidDuplicateDependencies")
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)

    implementation(libs.androidx.compose.runtimeSaveable)
    implementation(libs.androidx.lifecycle.viewmodelNavigation3)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    @Suppress("AvoidDuplicateDependencies")
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test)
}
