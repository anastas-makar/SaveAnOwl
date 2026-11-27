# Diagnostics

The app provides `TracerDiagnostics`, an adapter from the reusable `Diagnostics`
API to this app's Tracer project. `AuthVk` receives it through
`VkAuthViewModelFactory` and the app's `Auth` instance; no Tracer dependency is
added to reusable business modules.

The app provides the Tracer adapter to AuthVk, OwlGame, and Todos. OwlGame
receives the shared `Diagnostics` instance through `OwlGameModule`; Todos
receives it through `TodosComponent.Builder`. Sync breadcrumbs are emitted by
`SyncRepository`, while the foreground sync handler and background worker report
handled server and unexpected failures. Card-load failures are also reported as
non-fatals. Expected network failures, authorization failures, coroutine
cancellation, and the `APP_UPDATE_REQUIRED` response are breadcrumbs only.

AuthVk and OwlGame exclude coroutine cancellation from non-fatal reporting.
Unexpected handled errors and selected server failures are sent as non-fatals.

Tracer reports deliberately omit exception messages and causes because they can
contain server or user data. The original stack trace is retained. Breadcrumbs
contain operation stages, safe HTTP statuses, and exception class names only.
Never add tokens, VK IDs, device IDs, session values, encryption keys, request or
response bodies, note contents, or game data to diagnostic events.

## Build and publish order

`pro.progr:diagnostics:0.1.0-alpha` must already be available in GitHub Packages.
Then build and publish AuthVk as `pro.progr:auth-vk:1.1.2-alpha`, OwlGame as
`pro.progr:owlgame:0.0.3-alpha`, and Todos as `pro.progr:todos:0.0.3-alpha`.
After the modules are published, sync and build SaveAnOwl, which resolves those
versions.

## Manual smoke check

1. Run the debug app and complete a successful VK sign-in. This exercises the
   AuthVk breadcrumbs and should leave no error report.
2. Run a successful foreground Todos sync and a successful background Todos
   sync. Check that both produce breadcrumbs without non-fatal reports.
3. In a test-only run, simulate a handled unexpected failure and call
   `diagnostics.reportNonFatal(...)`. Check that the event appears in Tracer and
   that its Logs tab contains earlier breadcrumbs.
4. Confirm that no diagnostic text contains a VK token, user/device identifier,
   session value, personal key, or request/response body.

Do not leave a forced failure path enabled in a release build.
