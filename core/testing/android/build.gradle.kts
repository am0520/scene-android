plugins {
    alias(libs.plugins.scene.kotlin.jvm)
}

dependencies {
    compileOnly(libs.robolectric.annotations)
    compileOnly(libs.robolectric.pluginapi)
}
