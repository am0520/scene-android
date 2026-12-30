# Scene

An Android app for discovering movies.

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
