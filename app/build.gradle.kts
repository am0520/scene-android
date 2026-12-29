import java.util.Properties

plugins {
    alias(libs.plugins.scene.android.application)
    alias(libs.plugins.kotlin.serialization)
}

val tmdbReadAccessToken = providers.environmentVariable("TMDB_READ_ACCESS_TOKEN")
    .orElse(providers.gradleProperty("TMDB_READ_ACCESS_TOKEN"))
    .orElse(
        providers.fileContents(layout.settingsDirectory.file("secrets.properties")).asText
            .orElse("")
            .map { content ->
                Properties().apply { load(content.reader()) }
                    .getProperty("TMDB_READ_ACCESS_TOKEN", "")
            },
    )
val tmdbTokenLiteral = tmdbReadAccessToken.map { token ->
    val escaped = token.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
    "\"$escaped\""
}

android {
    namespace = "com.amahmouddm.scene"

    buildFeatures.buildConfig = true

    defaultConfig {
        applicationId = "com.amahmouddm.scene"
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "TMDB_READ_ACCESS_TOKEN", tmdbTokenLiteral.get())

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
    implementation(projects.core.common)
    implementation(projects.core.designsystem)
    implementation(projects.core.navigation)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.compose.material3.adaptiveNavigationSuite)

    implementation(projects.feature.discover.api)
    implementation(projects.feature.discover.impl)

    testImplementation(libs.androidx.window.testing)
    testImplementation(libs.hilt.android.testing)
    testImplementation(projects.core.network)
    testImplementation(projects.core.sample)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.kotlinx.serialization.json)
    add("kspTest", libs.hilt.compiler)

    // features api . placeholders

    api(libs.androidx.navigation3.runtime)

    implementation(libs.kotlinx.serialization.core)

    // features impl . placeholders

    // implementation(projects.core.navigation)
}
