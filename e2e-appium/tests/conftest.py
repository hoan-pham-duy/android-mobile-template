"""Appium session fixtures for the devDebug build running on a local emulator or device."""

import os
from pathlib import Path

import pytest
from appium import webdriver
from appium.options.android import UiAutomator2Options
from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support import expected_conditions as ec
from selenium.webdriver.support.ui import WebDriverWait

REPO_ROOT = Path(__file__).resolve().parents[2]
DEFAULT_APK = REPO_ROOT / "app/build/outputs/apk/dev/debug/app-dev-debug.apk"

APP_PACKAGE = os.environ.get("APP_PACKAGE", "com.example.template.dev.debug")
APP_ACTIVITY = "com.example.template.MainActivity"
APPIUM_URL = os.environ.get("APPIUM_URL", "http://127.0.0.1:4723")
WAIT_SECONDS = int(os.environ.get("APPIUM_WAIT_SECONDS", "20"))


def by_tag(tag: str):
    """Compose test tags are exposed as resource-ids (testTagsAsResourceId = true)."""
    return AppiumBy.ANDROID_UIAUTOMATOR, f'new UiSelector().resourceId("{tag}")'


def by_text(text: str):
    return AppiumBy.ANDROID_UIAUTOMATOR, f'new UiSelector().text("{text}")'


class Screen:
    """Small helper around the driver with explicit waits."""

    def __init__(self, driver):
        self.driver = driver
        self.wait = WebDriverWait(driver, WAIT_SECONDS)

    def find(self, locator):
        return self.wait.until(ec.visibility_of_element_located(locator))

    def tap(self, locator):
        self.wait.until(ec.element_to_be_clickable(locator)).click()

    def wait_for_attribute(self, locator, name: str, expected: str):
        """Waits until the element's attribute equals `expected` (state may update asynchronously)."""
        self.wait.until(lambda d: d.find_element(*locator).get_attribute(name) == expected)
        return self.find(locator)

    def is_visible(self, locator) -> bool:
        try:
            self.find(locator)
            return True
        except Exception:  # noqa: BLE001 - any lookup failure means "not visible"
            return False


@pytest.fixture
def driver():
    apk = Path(os.environ.get("APK_PATH", DEFAULT_APK)).resolve()
    if not apk.exists():
        pytest.exit(f"APK not found at {apk}. Run ./gradlew :app:assembleDevDebug first.", returncode=2)

    options = UiAutomator2Options()
    options.app = str(apk)
    options.app_package = APP_PACKAGE
    options.app_activity = APP_ACTIVITY
    options.auto_grant_permissions = True
    options.no_reset = False
    options.full_reset = False
    options.new_command_timeout = 120
    if os.environ.get("ANDROID_SERIAL"):
        options.udid = os.environ["ANDROID_SERIAL"]

    drv = webdriver.Remote(APPIUM_URL, options=options)
    drv.implicitly_wait(0)
    yield drv
    drv.quit()


@pytest.fixture
def screen(driver):
    return Screen(driver)
