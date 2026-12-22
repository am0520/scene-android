package com.amahmouddm.scene

import com.android.build.api.dsl.CommonExtension
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import io.github.takahirom.roborazzi.RoborazziExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

internal fun Project.configureAndroidUi(
    commonExtension: CommonExtension,
) {
    pluginManager.apply("scene.android.compose.ui")
    pluginManager.apply("scene.hilt")
    pluginManager.apply("scene.android.test.robolectric")
    pluginManager.apply("io.github.takahirom.roborazzi")

    commonExtension.apply {
        testOptions.unitTests {
            all {
                it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware"
            }
        }
    }

    extensions.configure<RoborazziExtension> {
        outputDir.set(layout.projectDirectory.dir("src/test/screenshots"))
        @OptIn(ExperimentalRoborazziApi::class)
        separateOutputDirs.set(true)
    }

    dependencies {
        "implementation"(libs.findLibrary("androidx.compose.material3").get())

        "testImplementation"(libs.findLibrary("androidx.espresso").get())
        "testImplementation"(project(":core:screenshot-testing"))
    }
}
