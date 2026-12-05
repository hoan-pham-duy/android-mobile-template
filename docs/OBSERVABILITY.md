# Logging & Monitoring

## Logging (Timber)

Always log through `Timber`, never `android.util.Log`.

| Build | Tree | Behavior |
|---|---|---|
| debug | `TemplateDebugTree` | Everything to Logcat, tagged `(File.kt:42)#method` (clickable in Android Studio) |
| release | `CrashReportingTree` | Nothing to Logcat. `INFO`+ become Crashlytics breadcrumbs; `ERROR` with a throwable becomes a non-fatal report |

R8 additionally strips `Log.v` / `Log.d` calls from release builds.

Guidelines:

- `Timber.d` for developer detail, `Timber.i` for meaningful state changes (sync done, navigation),
  `Timber.w` for recoverable problems, `Timber.e(throwable, ...)` for errors you want reported.
- Never log tokens, passwords, emails or other personal data. `HttpLoggingInterceptor` redacts
  `Authorization` and `Cookie` and is set to `NONE` in release.

Built-in log streams (filter Logcat by tag): `Http` (one line per request with status, duration,
size and `X-Request-ID`), `OkHttp` (debug bodies), `Analytics`, `Perf`, `Jank`.

## Monitoring abstractions

Feature code depends only on interfaces from `core:monitoring`:

```kotlin
crashReporter.recordException(e, "Checkout failed")
analyticsTracker.logEvent(AnalyticsEvent(AnalyticsEvent.Types.SELECT_CONTENT, mapOf(...)))
performanceMonitor.trace("posts_refresh") { trace -> trace.incrementMetric("count", n); ... }
```

`MonitoringModule` picks the implementation at startup:

| Interface | Firebase configured | Not configured (local, CI, forks) |
|---|---|---|
| `CrashReporter` | Crashlytics | no-op |
| `AnalyticsTracker` | Firebase Analytics | Logcat (`Analytics` tag) |
| `PerformanceMonitor` | Firebase Performance + system trace | system trace + Logcat timing (`Perf` tag) |

Every custom trace is also emitted as an async system-trace section, so it shows up in Android
Studio's profiler and Perfetto.

Also wired in:

- **Screen views**: logged automatically on every navigation (`TemplateApp`).
- **Network**: request ID, user agent with app version/flavor, per-call metrics; Firebase
  Performance auto-instruments OkHttp when enabled.
- **JankStats**: janky frames logged under the `Jank` tag (`JankTracker`).
- **StrictMode** (debug): disk/network on main thread, leaked closeables/registrations/activities.
- **LeakCanary** (debug): automatic memory-leak detection.

## Enabling Firebase

1. Create a Firebase project and register Android apps for each application ID you use, e.g.
   `com.example.template` (prod release), `com.example.template.staging`,
   `com.example.template.dev.debug`.
2. Download `google-services.json` to `app/` (one file containing all clients) or per flavor to
   `app/src/<flavor>/google-services.json`.
3. Build. The Gradle script detects the file, applies the Google Services, Crashlytics and
   Performance plugins, and sets `BuildConfig.FIREBASE_ENABLED = true`.

`google-services.json` is git-ignored. In CI, provide it base64-encoded as the
`GOOGLE_SERVICES_JSON_BASE64` secret (see [CI_CD.md](CI_CD.md)).

Release builds upload R8 mapping files to Crashlytics automatically, so stack traces are readable.

## Privacy & consent

All three Firebase SDKs are disabled in the manifest. On startup `TemplateApplication` reads the
user's **Share usage and crash data** setting and applies it through `TelemetryController`, and keeps
applying it when the user changes it in Settings. The default is opt-in (`telemetryEnabled = true`
in `UserPreferences`); change the default to `false` if your jurisdiction or policy requires
explicit opt-in.

Note that a crash in the first few milliseconds of startup, before the preference is read, is not
reported. That is the cost of honoring consent.
