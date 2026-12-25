import com.amahmouddm.scene.libs
import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.invoke

internal abstract class AndroidTestRobolectricConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.withPlugin("com.android.application") {
                configureRobolectric(
                    extensions.getByType<ApplicationExtension>(),
                )
            }

            pluginManager.withPlugin("com.android.library") {
                configureRobolectric(
                    extensions.getByType<LibraryExtension>(),
                )
            }
        }
    }
}

private fun Project.configureRobolectric(
    commonExtension: CommonExtension,
) {
    commonExtension.apply {
        testOptions.unitTests {
            isIncludeAndroidResources = true

            all {
                it.jvmArgs(
                    "--add-opens=java.base/java.lang=ALL-UNNAMED",
                    "--add-opens=java.base/java.util=ALL-UNNAMED",
                    "--add-opens=java.base/java.io=ALL-UNNAMED",
                    "--add-opens=java.base/java.net=ALL-UNNAMED",
                    "--add-opens=java.base/java.security=ALL-UNNAMED",
                    "--add-opens=java.base/java.text=ALL-UNNAMED",
                    "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
                    "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
                    "--add-opens=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
                )
            }
        }

        sourceSets {
            named("test") {
                resources.directories += rootDir.resolve("config/robolectric").path
            }
        }
    }

    dependencies {
        "testImplementation"(libs.findLibrary("robolectric").get())
    }
}
