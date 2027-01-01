import com.amahmouddm.scene.TARGET_SDK
import com.amahmouddm.scene.configureKotlinAndroid
import com.amahmouddm.scene.configureKotlinTesting
import com.amahmouddm.scene.libs
import com.android.build.api.dsl.LibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

internal abstract class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.library")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)

                testOptions.targetSdk = TARGET_SDK
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

                // Reserve underscores for module path boundaries.
                resourcePrefix = path.removePrefix(":")
                    .replace(":", "_")
                    .replace("-", "")
                    .lowercase() + "_"
            }

            configureKotlinTesting()

            dependencies {
                "testImplementation"(libs.findLibrary("androidx-test-junit").get())
            }
        }
    }
}
