# Architecture

## Layers and modules

```
            ┌──────────────────────────────┐
            │             app              │  Application, MainActivity, NavHost, AppConfig
            └──────────────┬───────────────┘
                           │
          ┌────────────────┴────────────────┐
          ▼                                 ▼
  ┌───────────────┐                 ┌───────────────┐
  │ feature:posts │                 │feature:settings│   UI + ViewModels (no feature→feature deps)
  └───────┬───────┘                 └───────┬───────┘
          └────────────────┬────────────────┘
                           ▼
   core:designsystem   core:data   core:monitoring   core:common   core:model
                           │
              ┌────────────┴────────────┐
              ▼                         ▼
        core:network              core:database
```

- **`core:model`** is a pure Kotlin module: domain types shared by every layer.
- **`core:network`** and **`core:database`** expose their own types (`NetworkPost`, `PostEntity`).
  Only `core:data` sees both and maps them to `core:model` types.
- **`core:data`** owns repositories. Features depend on repository *interfaces*.
- **`core:monitoring`** defines `CrashReporter`, `AnalyticsTracker` and `PerformanceMonitor`
  interfaces so no feature imports Firebase directly.
- **`core:common`** holds `AppConfig` (build-time values supplied by `app` from `BuildConfig`),
  coroutine dispatcher qualifiers and the application scope.

## Data flow

Offline-first with the database as the single source of truth:

```
UI ──observe──▶ ViewModel ──observe──▶ Repository.observePosts() ──▶ Room Flow
UI ──event───▶ ViewModel ──refresh()──▶ Repository ──▶ API ──▶ upsert into Room ──▶ Flow emits
```

- ViewModels expose a single `StateFlow<UiState>` built with `combine(...).stateIn(WhileSubscribed(5s))`.
- Refresh failures with cached data surface as a transient snackbar; failures with no data show a
  full-screen error with retry.
- `suspendRunCatching` is used instead of `runCatching` so coroutine cancellation is never swallowed.

## Navigation

Type-safe Navigation Compose. Each feature exposes:

- `@Serializable` destination(s), e.g. `PostsDestination`, `PostDetailDestination(postId)`
- `NavGraphBuilder.<feature>Section(...)` to register its screens
- `NavController.navigateTo<Feature>(...)` helpers

The app composes them in `TemplateNavHost`. Top-level destinations (bottom bar) are listed in
`TopLevelDestination`.

## Dependency injection

Hilt modules live next to what they provide (`NetworkModule`, `DatabaseModule`, `DataModule`,
`MonitoringModule`, …). `AppModule` in `app` provides `AppConfig`. Instrumented tests swap the data
layer with `TestDataModule` via `@TestInstallIn`.

## Build logic

Convention plugins in `build-logic/convention` keep module build files tiny:

| Plugin ID | Applies |
|---|---|
| `template.android.application` | AGP app, Kotlin, SDK levels, Java 17, lint, Detekt, Spotless, coverage |
| `template.android.application.compose` | Compose compiler + BOM |
| `template.android.library` | AGP library + the same shared config, Timber, unit-test bundle |
| `template.android.library.compose` | Compose for libraries |
| `template.android.feature` | library + compose + Hilt + serialization + core deps + test deps |
| `template.android.hilt` | KSP + Hilt (Android or JVM) |
| `template.android.room` | Room + KSP + schema export |
| `template.jvm.library` | Kotlin/JVM module with the shared quality config |

## Adding a feature

1. `mkdir -p feature/foo/src/main/kotlin/com/example/template/feature/foo`
2. `feature/foo/build.gradle.kts`:
   ```kotlin
   plugins { alias(libs.plugins.template.android.feature) }
   android { namespace = "com.example.template.feature.foo" }
   ```
3. `include(":feature:foo")` in `settings.gradle.kts`, `implementation(projects.feature.foo)` in `app`.
4. Add a `FooDestination`, `NavGraphBuilder.fooScreen()`, a `FooViewModel` with a `UiState`, and
   register the graph in `TemplateNavHost`.
5. Add ViewModel tests (`src/test`) using fakes from `core:testing`.

## Database migrations

Room schemas are exported to `core/database/schemas/` (commit them). When changing an entity,
bump the version in `TemplateDatabase` and add an `AutoMigration` or a manual `Migration`, then
add a migration test with `MigrationTestHelper` (`room-testing` is already on the androidTest classpath).
