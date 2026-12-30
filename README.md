# Scene

[![Full Checks](https://github.com/am0520/scene-android/actions/workflows/full-checks.yml/badge.svg?branch=main&event=push)](https://github.com/am0520/scene-android/actions/workflows/full-checks.yml)

An Android app for discovering movies, built as a practice project with Kotlin and Jetpack Compose.

## Run locally

1. Open the project in Android Studio.
2. Sign in to [TMDB](https://www.themoviedb.org/settings/api) and obtain an API Read Access Token (the bearer token, not the API key).
3. Run the following command from the project root in a terminal with Bash (Git Bash on Windows). Paste your token when prompted and press Enter. The input is hidden.

   ```bash
   bash -c '
     [[ -f secrets.properties.example ]] || { echo "Run from the project root."; exit 1; }
     [[ ! -e secrets.properties && ! -L secrets.properties ]] || {
       echo "secrets.properties already exists. Update it manually."
       exit 1
     }
     read -rsp "Paste your TMDB API Read Access Token: " token || exit 1
     echo
     [[ -n "$token" ]] || { echo "No token entered."; exit 1; }
     umask 077
     set -C
     printf "TMDB_READ_ACCESS_TOKEN=%s\n" "$token" > secrets.properties &&
       echo "Created secrets.properties."
   '
   ```

4. Sync Gradle and run the app.

The command creates `secrets.properties` without overwriting an existing file. If you prefer manual setup, copy `secrets.properties.example` to `secrets.properties` and set `TMDB_READ_ACCESS_TOKEN` to your token.

`secrets.properties` is ignored by Git. For automated builds, the token can also be supplied through the `TMDB_READ_ACCESS_TOKEN` environment variable or Gradle property. Tests use mocked HTTP responses and do not require a token.

## Discover

Browse Trending This Week, Now Playing and Top Rated movies. Each category supports loading, empty and error states, with retry and refresh.

<p>
  <img src="docs/screenshots/discover.jpg" width="250" alt="Discover screen showing Trending This Week and Now Playing">
  <img src="docs/screenshots/discover-scrolled.jpg" width="250" alt="Discover screen scrolled to Now Playing and Top Rated">
</p>

## Planned features

Discover is currently implemented. The following features are planned but not yet available:

- Full category browsing (See all)
- Movie details
- Movie search
- Favourites

## Technology

- Kotlin, coroutines and Flow
- Jetpack Compose, Material 3 and Navigation 3
- Hilt, Ktor and Coil
- Modular Gradle project with convention plugins
- JUnit, Robolectric and Roborazzi for unit, feature and screenshot tests

## Checks

Run the equivalent of Full Checks locally from the project root:

```bash
./gradlew spotlessCheck && \
./gradlew detekt :build-logic:detekt --continue && \
./gradlew check -Proborazzi.test.verify=true && \
./gradlew :app:assembleDebug
```

## Attribution

Movie data and images are provided by [TMDB](https://www.themoviedb.org/).

This product uses the TMDB API but is not endorsed or certified by TMDB.
