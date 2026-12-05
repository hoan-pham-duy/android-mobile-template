# Appium E2E tests

Black-box smoke tests that drive the real `devDebug` APK on a local emulator or device
through [Appium](https://appium.io) + UiAutomator2, written in Python/pytest.

Compose test tags are exposed as Android resource-ids (`testTagsAsResourceId = true` in
`TemplateApp`), so tests locate elements by the same tags the Compose and Maestro tests use,
e.g. `posts:list`, `posts:item:1`, `nav:SETTINGS`.

## Run

```bash
./scripts/appium-e2e.sh        # or: make appium
```

The script:

1. Uses the running emulator/device, or boots your first AVD (`AVD=<name>` to choose).
2. Builds `app/build/outputs/apk/dev/debug/app-dev-debug.apk`.
3. Installs Appium 2+ and the UiAutomator2 driver globally via npm if missing.
4. Starts Appium on port 4723 (log: `build/appium/appium.log`).
5. Creates `e2e-appium/.venv`, installs dependencies, and runs pytest
   (JUnit report: `build/appium/junit.xml`).

Useful variables: `SKIP_BUILD=1`, `APK_PATH=/path/to/app.apk`, `ANDROID_SERIAL=emulator-5554`,
`APPIUM_PORT=4723`. Extra arguments go to pytest, e.g. `./scripts/appium-e2e.sh -k settings`.

Requirements: Android Studio (SDK + emulator), JDK 17+, Node.js 20+, Python 3.10+.
The app loads posts from jsonplaceholder.typicode.com, so the emulator needs internet access.

## Inspecting elements

Install [Appium Inspector](https://github.com/appium/appium-inspector) and use these capabilities:

```json
{
  "platformName": "Android",
  "appium:automationName": "UiAutomator2",
  "appium:appPackage": "com.example.template.dev.debug",
  "appium:appActivity": "com.example.template.MainActivity"
}
```
