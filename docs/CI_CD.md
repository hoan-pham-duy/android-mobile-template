# CI/CD

All workflows live in `.github/workflows/`. A composite action (`.github/actions/setup`) installs
JDK 17 and configures Gradle caching (read-only on PRs).

## Pull requests and `main` — `ci.yml`

| Job | Command(s) |
|---|---|
| Validate Gradle wrapper | `gradle/actions/wrapper-validation` |
| Static analysis | `spotlessCheck detekt`, `:app:lintDevDebug` |
| Unit tests + coverage | `testDebugUnitTest testDevDebugUnitTest :core:model:test` + JaCoCo reports; JUnit results annotated on the PR; optional Codecov upload |
| Build | `:app:assembleDevDebug :app:assembleProdRelease` (R8 on), APK sizes in the job summary |
| Instrumented tests | Emulator (API 34, cached AVD snapshot): `:app:connectedDevDebugAndroidTest :core:database:connectedDebugAndroidTest` |
| Dependency review | Blocks PRs adding dependencies with high-severity advisories (public repos) |
| **CI success** | Aggregates all jobs. Make this the single required check in branch protection |

Reports from every job are uploaded as artifacts.

## Releases — `release.yml`

Triggered by pushing a tag `vMAJOR.MINOR.PATCH` (or manually, choosing a Play track).

1. `versionName` comes from the tag, `versionCode` = workflow run number + `VERSION_CODE_OFFSET`.
2. Decodes the keystore and `google-services.json` from secrets.
3. Runs unit tests, builds the signed `prodRelease` AAB and APK.
4. Publishes a GitHub Release with auto-generated notes and the binaries.
5. Uploads the AAB and R8 mapping to Google Play if `PLAY_SERVICE_ACCOUNT_JSON` is set.

Tagged builds **fail** if no signing key is configured rather than shipping a debug-signed build.
The job runs in the `production` environment: add required reviewers there to gate releases.

```bash
git checkout main && git pull
git tag v1.2.0
git push origin v1.2.0
```

## Staging distribution — `distribute.yml`

On every push to `main`, builds `stagingRelease` and sends it to Firebase App Distribution.
Off by default: set the repository variable `FIREBASE_DISTRIBUTION_ENABLED=true` to turn it on.

## Other workflows

- `codeql.yml`: Kotlin/Java security analysis on PRs and weekly.
- `e2e.yml`: nightly Maestro flows from `.maestro/` on an emulator.
- `dependency-submission.yml`: uploads the resolved dependency graph so Dependabot alerts cover
  transitive dependencies.
- `dependabot.yml`: weekly grouped PRs for Gradle dependencies and GitHub Actions.

## Secrets and variables

Settings → Secrets and variables → Actions. Scope release secrets to the `production` / `staging`
environments where possible.

| Name | Type | Used by | How to create |
|---|---|---|---|
| `SIGNING_KEYSTORE_BASE64` | secret | release, distribute | `base64 -i release.jks \| pbcopy` (macOS) or `base64 -w0 release.jks` (Linux) |
| `SIGNING_STORE_PASSWORD` | secret | release, distribute | Keystore password |
| `SIGNING_KEY_ALIAS` | secret | release, distribute | Key alias |
| `SIGNING_KEY_PASSWORD` | secret | release, distribute | Key password |
| `GOOGLE_SERVICES_JSON_BASE64` | secret | release, distribute | `base64 -w0 app/google-services.json` |
| `PLAY_SERVICE_ACCOUNT_JSON` | secret | release | JSON key of a Google Cloud service account with *Release manager* access in Play Console |
| `FIREBASE_APP_ID_STAGING` | secret | distribute | Firebase console → Project settings → your staging app's App ID |
| `FIREBASE_SERVICE_ACCOUNT_JSON` | secret | distribute | Service account with the *Firebase App Distribution Admin* role |
| `CODECOV_TOKEN` | secret | ci | Optional, from codecov.io |
| `FIREBASE_DISTRIBUTION_ENABLED` | variable | distribute | `true` to enable |
| `FIREBASE_TESTER_GROUPS` | variable | distribute | Comma-separated tester group aliases (default `internal-testers`) |
| `VERSION_CODE_OFFSET` | variable | release | Optional, to keep `versionCode` increasing after migrating CI |

### Creating an upload keystore

```bash
keytool -genkeypair -v -keystore release.jks -alias release \
  -keyalg RSA -keysize 4096 -validity 10000
```

Use Play App Signing: this key is your *upload* key, Google holds the app signing key. Keep the
keystore and passwords in a password manager; never commit them. For local release builds copy
`keystore.properties.example` to `keystore.properties`.

### First Play Store upload

The Play API can't create an app. Create the app in Play Console and upload the first AAB
manually (from the GitHub Release artifacts); after that, tags upload automatically.

## Branch protection (recommended)

- Require a pull request before merging, with at least one approval.
- Require the **CI success** status check.
- Require linear history; dismiss stale approvals on new commits.
