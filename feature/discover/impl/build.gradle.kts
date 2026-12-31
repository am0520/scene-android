import java.util.Properties

plugins {
    alias(libs.plugins.scene.android.feature)
}

val tmdbBaseUrl = "https://api.themoviedb.org/3/"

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
    namespace = "com.amahmouddm.scene.feature.discover.impl"

    buildFeatures.buildConfig = true

    defaultConfig {
        buildConfigField("String", "TMDB_BASE_URL", "\"$tmdbBaseUrl\"")
        buildConfigField("String", "TMDB_READ_ACCESS_TOKEN", tmdbTokenLiteral.get())
    }
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.runtime)
    api(libs.androidx.compose.ui)

    implementation(projects.core.common)
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.data.movie)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.androidx.compose.animation.core)
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    debugImplementation(projects.core.sample)
    testImplementation(projects.core.sample)
    testImplementation(testFixtures(projects.core.network))
    testImplementation(projects.core.testing.coroutines)
    testImplementation(testFixtures(projects.data.movie))
    testImplementation(libs.hilt.android.testing)
    add("kspTest", libs.hilt.compiler)
}
