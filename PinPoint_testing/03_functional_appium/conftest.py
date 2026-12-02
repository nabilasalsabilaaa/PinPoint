import os
import pytest
import requests
from dotenv import load_dotenv
from appium import webdriver
from appium.options.android import UiAutomator2Options

ROOT_TESTING_DIR = os.path.abspath(os.path.join(os.path.dirname(__file__), ".."))
load_dotenv(os.path.join(ROOT_TESTING_DIR, ".env"))

APPIUM_SERVER_URL = os.getenv("APPIUM_SERVER_URL", "http://127.0.0.1:4723")
BASE_URL = os.getenv("BASE_URL", "http://localhost:8081").rstrip("/")
CLEANUP_TEST_REPORTS = os.getenv("CLEANUP_TEST_REPORTS", "true").strip().lower() != "false"

USER_EMAIL = os.getenv("USER_EMAIL", "salsa@gmail.com")
USER_PASSWORD = os.getenv("USER_PASSWORD", "")
ADMIN_EMAIL = os.getenv("ADMIN_EMAIL", "admin123@gmail.com")
ADMIN_PASSWORD = os.getenv("ADMIN_PASSWORD", "")

DEFAULT_APK = os.path.abspath(
    os.path.join(
        ROOT_TESTING_DIR,
        "..",
        "PinPoint_frontend",
        "app",
        "build",
        "outputs",
        "apk",
        "debug",
        "app-debug.apk",
    )
)@pytest.fixture(scope="function")
def appium_driver():
    options = UiAutomator2Options()
    options.platform_name = "Android"
    options.automation_name = "UiAutomator2"
    options.app_package = "com.example.pinpoint"
    options.app_activity = "com.example.pinpoint.MainActivity"
    options.auto_grant_permissions = True
    options.no_reset = False
    if os.path.exists(DEFAULT_APK):
        options.app = DEFAULT_APK

    driver = webdriver.Remote(APPIUM_SERVER_URL, options=options)
    driver.implicitly_wait(10)
    yield driver
    driver.quit()def cleanup_appium_reports_by_prefix(prefix: str):
    """Menghapus laporan uji [APPIUM] otomatis agar database tetap bersih saat diulang."""
    if not CLEANUP_TEST_REPORTS or not ADMIN_PASSWORD:
        return
    try:
        login = requests.post(
            f"{BASE_URL}/api/auth/login",
            json={"identifier": ADMIN_EMAIL, "password": ADMIN_PASSWORD},
            timeout=10,
        )
        if login.status_code != 200:
            return
        token = login.json().get("token")
        headers = {"Authorization": f"Bearer {token}"}
        reports = requests.get(f"{BASE_URL}/api/admin/reports", headers=headers, timeout=10).json()
        for r in reports:
            title = str(r.get("judul") or r.get("title") or "")
            if title.startswith(prefix) and r.get("id") is not None:
                requests.delete(
                    f"{BASE_URL}/api/admin/reports/{r['id']}", headers=headers, timeout=10
                )
    except Exception:
        pass
