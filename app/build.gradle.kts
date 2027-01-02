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
    implementation(libs.androidx.activity.compose)
    implementation(projects.core.designsystem)
    implementation(projects.core.navigation)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.compose.material3.adaptiveNavigationSuite)

    implementation(projects.feature.discover.api)
    implementation(projects.feature.discover.impl)
    implementation(projects.feature.category.api)
    implementation(projects.feature.category.impl)

    testImplementation(libs.androidx.window.testing)
    testImplementation(libs.hilt.android.testing)
    testImplementation(testFixtures(projects.core.network))
    testImplementation(projects.core.sample)
    testImplementation(testFixtures(projects.data.movie))
    testImplementation(libs.kotlinx.serialization.json)
    add("kspTest", libs.hilt.compiler)

    // features api . placeholders

    api(libs.androidx.navigation3.runtime)

    implementation(libs.kotlinx.serialization.core)

    // features impl . placeholders

    // implementation(projects.core.navigation)
}
