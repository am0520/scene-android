# Scene

An Android app for discovering movies.

## Run locally

1. Open the project in Android Studio.
2. Sign in to [TMDB](https://www.themoviedb.org/settings/api) and obtain an API Read Access Token (the bearer token, not the API key).
3. Copy `secrets.properties.example` to `secrets.properties` in the project root.
4. Set `TMDB_READ_ACCESS_TOKEN` in `secrets.properties` to your token.
5. Sync Gradle and run the app.

`secrets.properties` is ignored by Git. For automated builds, the token can also be supplied through the `TMDB_READ_ACCESS_TOKEN` environment variable or Gradle property. Tests use mocked HTTP responses and do not require a token.
