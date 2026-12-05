# Android Mobile Template

A production-ready starting point for native Android apps in **Kotlin + Jetpack Compose**, with
structured logging, crash/performance monitoring, a full test pyramid, and GitHub Actions CI/CD
already wired up.

Clone it, run `./scripts/rename-package.sh com.yourco.app "Your App"`, and start building features.

---

## What's inside

| Area | Choice |
|---|---|
| Language / UI | Kotlin 2.1, Jetpack Compose (Material 3), edge-to-edge, splash screen, dynamic color |
| Architecture | Multi-module, MVVM + unidirectional data flow, offline-first repository |
| DI | Hilt (KSP) |
| Networking | Retrofit + OkHttp + kotlinx.serialization, request-ID / user-agent / metrics interceptors |
| Persistence | Room (exported schemas), Preferences DataStore |
| Navigation | Navigation Compose with type-safe `@Serializable` routes |
| Logging | Timber: clickable debug logs; release logs become crash-report breadcrumbs |
| Monitoring | Firebase Crashlytics, Analytics, Performance (optional, behind interfaces), JankStats, system traces, StrictMode, LeakCanary |
| Privacy | User telemetry consent toggle; SDK collection off until consent is applied |
| Testing | JUnit4, Truth, MockK, Turbine, MockWebServer, Robolectric Compose tests, Hilt instrumented tests, Maestro E2E |
| Quality | Detekt, Spotless + ktlint, Android Lint, JaCoCo coverage, CodeQL |
| CI/CD | GitHub Actions: PR checks, emulator tests, signed releases, Play upload, Firebase App Distribution, Dependabot |
| Build | Gradle version catalog, convention plugins (`build-logic`), configuration + build cache, R8 |

## Project structure

```
app/                    Application, MainActivity, nav host, DI for build config
feature/
  posts/                List + detail screens (offline-first sample feature)
  settings/             Theme, dynamic color, telemetry consent, app version
core/
  common/               AppConfig, dispatchers, application scope, result helpers
  model/                Pure-Kotlin domain models (JVM module)
  network/              Retrofit API, DTOs, interceptors
  database/             Room database, entities, DAOs, schemas/
  data/                 Repositories (single source of truth), DataStore, NetworkMonitor
  designsystem/         Theme, colors, typography, shared composables
  monitoring/           Logging trees, CrashReporter / AnalyticsTracker / PerformanceMonitor
  testing/              Test runner, dispatcher rule, fakes, test data
build-logic/convention/ Gradle convention plugins shared by all modules
config/detekt/          Detekt rules
.github/                CI/CD workflows, Dependabot, templates
.maestro/               End-to-end UI flows
docs/                   Architecture, observability, CI/CD guides
```

Dependency rule: `app → feature → core`. Features never depend on each other.
See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## Getting started

**Requirements:** Android Studio (latest stable), JDK 17, Android SDK 35.

```bash
git clone <your-repo> && cd <your-repo>
./scripts/rename-package.sh com.yourco.app "Your App"   # once
./scripts/install-git-hooks.sh                           # optional: format on commit
./gradlew :app:installDevDebug
```

The app runs without any Firebase project or secrets: monitoring falls back to Logcat / no-op
implementations. To enable Firebase, see [docs/OBSERVABILITY.md](docs/OBSERVABILITY.md).

### Build variants

| Flavor | Application ID suffix | Purpose |
|---|---|---|
| `dev` | `.dev` | Day-to-day development |
| `staging` | `.staging` | QA, distributed to testers via Firebase App Distribution |
| `prod` | — | Store release |

Combined with `debug` (adds `.debug`, no minification) and `release` (R8 + resource shrinking).
Each flavor defines its own `BASE_URL` in `app/build.gradle.kts`.

## Common commands

| Task | Command |
|---|---|
| Build & install | `make install` / `./gradlew :app:installDevDebug` |
| Format code | `make format` / `./gradlew spotlessApply` |
| Static analysis | `make lint` |
| Unit tests | `make test` |
| Coverage reports | `make coverage` → `*/build/reports/coverage/` |
| Instrumented tests | `make android-test` (device/emulator required) |
| E2E (Maestro) | `make e2e` |
| E2E (Appium, local emulator) | `make appium` — see [e2e-appium/README.md](e2e-appium/README.md) |
| Everything CI checks (no device) | `make check` |
| Signed release bundle | `make release` |

## Testing strategy

| Layer | Where | Runs on |
|---|---|---|
| Pure logic (repositories, mappers, interceptors, ViewModels) | `src/test` | JVM |
| Compose UI components & screens | `src/test` with Robolectric | JVM |
| Room DAOs | `core/database/src/androidTest` | Device / emulator |
| Full-app navigation with faked data layer (Hilt `@TestInstallIn`) | `app/src/androidTest` | Device / emulator |
| Black-box user flows | `.maestro/` | Device / emulator (nightly CI) |
| Black-box user flows (Appium, pytest) | `e2e-appium/` | Local emulator / device |

Fakes for repositories and analytics live in `core:testing` and are shared across modules.

## CI/CD at a glance

| Workflow | Trigger | What it does |
|---|---|---|
| `ci.yml` | PRs, pushes to `main` | Wrapper validation, Spotless, Detekt, Lint, unit tests + coverage, debug & minified release builds, emulator tests, dependency review, single `CI success` gate |
| `release.yml` | Tag `v*.*.*` / manual | Signed AAB + APK, GitHub Release with notes, Google Play upload (internal track by default) |
| `distribute.yml` | Push to `main` | Staging build to Firebase App Distribution (opt-in) |
| `codeql.yml` | PRs, weekly | Security scanning (public repos / GHAS) |
| `e2e.yml` | Nightly / manual | Maestro flows on an emulator |
| `dependency-submission.yml` | Push to `main` | Dependency graph for Dependabot alerts |

Secrets and setup: [docs/CI_CD.md](docs/CI_CD.md).

**Releasing:** merge to `main`, then `git tag v1.2.0 && git push origin v1.2.0`.

## Customizing

- **Package & name:** `./scripts/rename-package.sh`.
- **Branding:** colors in `core/designsystem/.../theme/Color.kt`, launcher icon in
  `app/src/main/res/drawable/ic_launcher_*.xml`.
- **API:** change `BASE_URL` per flavor in `app/build.gradle.kts`, add endpoints in `core:network`.
- **New feature:** create `feature/<name>` with `plugins { alias(libs.plugins.template.android.feature) }`,
  add it to `settings.gradle.kts`, and register its nav graph in `TemplateNavHost`.
- **Remove the sample:** delete `feature/posts` and the posts code in `core:*` once you have your
  own first feature.

## Dependency versions

All versions live in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). They are pinned to a
known-compatible set; Dependabot opens grouped weekly PRs to bump them. Bump the Kotlin toolchain
(Kotlin + KSP + Compose compiler) together, and check the AGP / Gradle compatibility table when
updating AGP. Google Play requires apps to target a recent API level, so raise `targetSdk` /
`compileSdk` in the catalog as part of AGP upgrades.
