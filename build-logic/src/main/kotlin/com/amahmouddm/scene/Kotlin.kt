package com.amahmouddm.scene

import com.android.build.api.dsl.CommonExtension
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmCompilerOptions
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal fun Project.configureKotlinAndroid(
    commonExtension: CommonExtension,
) {
    commonExtension.apply {
        compileSdk {
            version = release(COMPILE_SDK) {
                minorApiLevel = COMPILE_SDK_MINOR
            }
        }

        defaultConfig.apply {
            minSdk = MIN_SDK
        }

        compileOptions.apply {
            sourceCompatibility = JavaVersion.VERSION_11
            targetCompatibility = JavaVersion.VERSION_11
        }
    }

    extensions.configure<KotlinAndroidProjectExtension> {
        compilerOptions {
            configureKotlinCompiler()
        }
    }

    configureDetekt()
}

internal fun Project.configureKotlinJvm() {
    extensions.configure<JavaPluginExtension> {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    extensions.configure<KotlinJvmProjectExtension> {
        compilerOptions {
            configureKotlinCompiler()
        }
    }

    configureDetekt()
}

private fun Project.configureDetekt() {
    pluginManager.apply("dev.detekt")

    val configFile = isolated.rootProject.projectDirectory.file("config/detekt/detekt.yml")
    extensions.configure<DetektExtension> {
        config.setFrom(configFile)
        buildUponDefaultConfig.set(true)
    }
}

private fun KotlinJvmCompilerOptions.configureKotlinCompiler() {
    jvmTarget.set(JvmTarget.JVM_11)
}
