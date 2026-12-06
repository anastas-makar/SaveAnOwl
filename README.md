

### Runtime service endpoints

Configure these in the host application's `local.properties`; library AARs contain no environment URLs:

```properties
KEY_SERVICE_BASE_URL=https://keys.progr.pro/saveanowl/
AUTH_API_BASE_URL=https://auth.progr.pro/
OWL_GAME_API_BASE_URL=https://owl-game.example/
TODOS_API_BASE_URL=https://todos.example/
```

All endpoint values must use HTTPS and end with `/`. These values are read by the app's composition root and passed to AuthVk, OwlGame, Todos, and their workers.
