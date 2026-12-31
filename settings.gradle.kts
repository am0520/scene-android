pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    @Suppress("UnstableApiUsage")
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    @Suppress("UnstableApiUsage")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "scene"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")

include(":feature:discover:api")
include(":feature:discover:impl")
include(":feature:category:api")
include(":feature:category:impl")

include(":data:movie")

include(":core:testing:coroutines")
include(":core:testing:android")
include(":core:testing:screenshot")
include(":core:common")
include(":core:model")
include(":core:sample")
include(":core:network")
include(":core:designsystem")
include(":core:navigation")
include(":core:movie-ui")
