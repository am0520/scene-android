import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `kotlin-dsl`
    alias(libs.plugins.detekt)
}

group = "com.amahmouddm.scene.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

detekt {
    config.setFrom("../config/detekt/detekt.yml")
    buildUponDefaultConfig.set(true)
}

dependencies {
    compileOnly(libs.ksp.plugin)
    compileOnly(libs.android.gradleApi)
    compileOnly(libs.kotlin.compose.plugin)
    compileOnly(libs.roborazzi.plugin)
    compileOnly(libs.detekt.plugin)
}

tasks {
    validatePlugins {
        enableStricterValidation = true
        failOnWarning = true
    }
}

gradlePlugin {
    plugins {
        register("hilt") {
            id = libs.plugins.scene.hilt.get().pluginId
            implementationClass = "HiltConventionPlugin"
        }
        register("androidApplication") {
            id = libs.plugins.scene.android.application.get().pluginId
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = libs.plugins.scene.android.library.get().pluginId
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("kotlinJvm") {
            id = libs.plugins.scene.kotlin.jvm.get().pluginId
            implementationClass = "KotlinJvmConventionPlugin"
        }
        register("androidComposeRuntime") {
            id = libs.plugins.scene.android.compose.runtime.get().pluginId
            implementationClass = "AndroidComposeRuntimeConventionPlugin"
        }
        register("androidComposeUi") {
            id = libs.plugins.scene.android.compose.ui.get().pluginId
            implementationClass = "AndroidComposeUiConventionPlugin"
        }
        register("androidFeature") {
            id = libs.plugins.scene.android.feature.get().pluginId
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidTestRobolectric") {
            id = libs.plugins.scene.android.test.robolectric.get().pluginId
            implementationClass = "AndroidTestRobolectricConventionPlugin"
        }
    }
}
