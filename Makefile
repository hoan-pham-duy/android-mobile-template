# Convenience wrappers around Gradle. Run `make help` for the list.
GRADLE := ./gradlew

.PHONY: help build install format lint test coverage android-test e2e appium check release clean hooks

help: ## Show this help
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  \033[36m%-14s\033[0m %s\n", $$1, $$2}'

build: ## Assemble the devDebug APK
	$(GRADLE) :app:assembleDevDebug

install: ## Install devDebug on the connected device
	$(GRADLE) :app:installDevDebug

format: ## Auto-format Kotlin, Gradle and XML files
	$(GRADLE) spotlessApply

lint: ## Spotless check, Detekt and Android Lint
	$(GRADLE) spotlessCheck detekt :app:lintDevDebug

test: ## JVM unit + Robolectric tests
	$(GRADLE) testDebugUnitTest testDevDebugUnitTest :core:model:test

coverage: ## Unit tests with JaCoCo HTML/XML reports (build/reports/coverage)
	$(GRADLE) createDebugUnitTestCoverageReport createDevDebugUnitTestCoverageReport

android-test: ## Instrumented tests on a connected device/emulator
	$(GRADLE) :app:connectedDevDebugAndroidTest :core:database:connectedDebugAndroidTest

e2e: build ## Maestro flows (requires maestro CLI and a running device)
	adb install -r app/build/outputs/apk/dev/debug/app-dev-debug.apk
	maestro test .maestro/

appium: ## Appium smoke tests on a local emulator (see e2e-appium/README.md)
	./scripts/appium-e2e.sh

check: lint test ## Everything CI runs except device tests

release: ## Signed prod AAB (needs keystore.properties or SIGNING_* env vars)
	$(GRADLE) :app:bundleProdRelease

clean: ## Remove build outputs
	$(GRADLE) clean

hooks: ## Install git pre-commit / pre-push hooks
	./scripts/install-git-hooks.sh
