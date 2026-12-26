plugins {
    alias(libs.plugins.scene.android.application)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.amahmouddm.scene"

    defaultConfig {
        applicationId = "com.amahmouddm.scene"
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(projects.core.designsystem)
    implementation(projects.core.navigation)
    implementation(projects.feature.discover.api)
    implementation(projects.feature.discover.impl)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.compose.material3.adaptiveNavigationSuite)

    implementation(libs.kotlinx.serialization.core)

    testImplementation(libs.androidx.window.testing)
}
