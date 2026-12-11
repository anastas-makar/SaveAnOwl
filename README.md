

### Runtime service endpoints

Configure these in the host application's `local.properties`; library AARs contain no environment URLs:

```properties
KEY_SERVICE_BASE_URL=https://keys.progr.pro/saveanowl/
AUTH_API_BASE_URL=https://auth.progr.pro/
OWL_GAME_API_BASE_URL=https://owl-game.example/
TODOS_API_BASE_URL=https://todos.example/
```

All endpoint values must use HTTPS and end with `/`. These values are read by the app's composition root and passed to AuthVk, OwlGame, Todos, and their workers.

### GitHub Packages credentials

The project reads `gpr.user` and `gpr.token` from Gradle properties first, then falls back to `GITHUB_USERNAME` and `GITHUB_TOKEN` environment variables. For local builds, keep a GitHub personal access token outside the repository in `%USERPROFILE%\.gradle\gradle.properties`:

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.token=YOUR_GITHUB_PERSONAL_ACCESS_TOKEN
```

The token needs `read:packages` and access to the private package repositories. The settings file includes the GitHub Packages repositories for Flow and AuthApi, as well as the other app libraries, and restricts each repository to its own artifact. Restart Android Studio after changing these credentials so Gradle picks them up.
