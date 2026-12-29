plugins {
    alias(libs.plugins.scene.kotlin.jvm)
    alias(libs.plugins.scene.hilt)
}

dependencies {
    api(projects.core.common)
    api(projects.core.model)
}
