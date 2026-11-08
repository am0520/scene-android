plugins {
    alias(libs.plugins.scene.android.library)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.amahmouddm.scene.core.networktest"
}

dependencies {
    api(platform(libs.ktor.bom))
    api(libs.ktor.client.mock)

    implementation(projects.core.network)
    implementation(libs.hilt.android.testing)
    ksp(libs.hilt.compiler)
}
