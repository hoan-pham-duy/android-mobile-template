#!/usr/bin/env bash
# Runs the Appium smoke tests (e2e-appium/) against a local Android emulator or device.
#
#   ./scripts/appium-e2e.sh              # build devDebug, start Appium, run tests
#   SKIP_BUILD=1 ./scripts/appium-e2e.sh # reuse an existing APK
#   APK_PATH=~/Downloads/app-dev-debug.apk SKIP_BUILD=1 ./scripts/appium-e2e.sh
#   AVD=Pixel_8_API_35 ./scripts/appium-e2e.sh   # boot this emulator if none is running
#
# Requirements: Android SDK (Android Studio), JDK 17+, Node.js 20+, Python 3.10+.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

log() { printf '\033[36m==>\033[0m %s\n' "$*"; }
die() { printf '\033[31merror:\033[0m %s\n' "$*" >&2; exit 1; }

# --- Android SDK / JDK --------------------------------------------------------
export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Library/Android/sdk}}"
[[ -d "$ANDROID_HOME" ]] || die "Android SDK not found. Set ANDROID_HOME (Android Studio > Settings > Android SDK)."
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"

if [[ -z "${JAVA_HOME:-}" ]]; then
  for jbr in "/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
             "/Applications/Android Studio Preview.app/Contents/jbr/Contents/Home"; do
    [[ -d "$jbr" ]] && export JAVA_HOME="$jbr" && break
  done
fi

command -v adb >/dev/null || die "adb not found in $ANDROID_HOME/platform-tools."

# --- Emulator -----------------------------------------------------------------
if ! adb devices | awk 'NR>1 && $2=="device"' | grep -q .; then
  AVD="${AVD:-$(emulator -list-avds | head -1)}"
  [[ -n "$AVD" ]] || die "No running device and no AVD found. Create one in Android Studio > Device Manager."
  log "Booting emulator '$AVD'..."
  nohup emulator -avd "$AVD" -no-snapshot-save -no-boot-anim >/tmp/appium-e2e-emulator.log 2>&1 &
  adb wait-for-device
  until [[ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do sleep 2; done
fi
log "Using device: $(adb devices | awk 'NR>1 && $2=="device" {print $1; exit}')"

# --- APK ----------------------------------------------------------------------
export APK_PATH="${APK_PATH:-$ROOT/app/build/outputs/apk/dev/debug/app-dev-debug.apk}"
if [[ "${SKIP_BUILD:-0}" != "1" ]]; then
  log "Building devDebug APK..."
  ./gradlew :app:assembleDevDebug --quiet
fi
[[ -f "$APK_PATH" ]] || die "APK not found at $APK_PATH"
log "APK: $APK_PATH"

# --- Appium server --------------------------------------------------------------
command -v node >/dev/null || die "Node.js not found (brew install node)."
if ! command -v appium >/dev/null; then
  log "Installing Appium (npm i -g appium)..."
  npm install -g appium
fi
if ! appium driver list --installed 2>&1 | grep -q uiautomator2; then
  log "Installing UiAutomator2 driver..."
  appium driver install uiautomator2
fi

APPIUM_PORT="${APPIUM_PORT:-4723}"
export APPIUM_URL="http://127.0.0.1:$APPIUM_PORT"
mkdir -p build/appium
STARTED_APPIUM=0
if ! curl -sf "$APPIUM_URL/status" >/dev/null; then
  log "Starting Appium on port $APPIUM_PORT (log: build/appium/appium.log)..."
  appium --port "$APPIUM_PORT" --log build/appium/appium.log --log-no-colors &
  APPIUM_PID=$!
  STARTED_APPIUM=1
  for _ in $(seq 1 60); do curl -sf "$APPIUM_URL/status" >/dev/null && break; sleep 1; done
  curl -sf "$APPIUM_URL/status" >/dev/null || die "Appium did not start; see build/appium/appium.log"
fi
cleanup() { [[ "$STARTED_APPIUM" == "1" ]] && kill "$APPIUM_PID" 2>/dev/null || true; }
trap cleanup EXIT

# --- Python test runner ---------------------------------------------------------------
VENV="$ROOT/e2e-appium/.venv"
if [[ ! -d "$VENV" ]]; then
  log "Creating Python virtualenv..."
  python3 -m venv "$VENV"
fi
"$VENV/bin/pip" install --quiet --upgrade pip
"$VENV/bin/pip" install --quiet -r e2e-appium/requirements.txt

log "Running Appium tests..."
cd e2e-appium
"$VENV/bin/pytest" --junitxml="$ROOT/build/appium/junit.xml" "$@"
