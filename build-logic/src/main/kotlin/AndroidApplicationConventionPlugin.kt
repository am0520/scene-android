import com.amahmouddm.scene.TARGET_SDK
import com.amahmouddm.scene.configureAndroidUi
import com.amahmouddm.scene.configureKotlinAndroid
import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal abstract class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.android.application")

            extensions.configure<ApplicationExtension> {
                defaultConfig.targetSdk = TARGET_SDK
                configureKotlinAndroid(this)
                configureAndroidUi(this)
            }
        }
    }
}
