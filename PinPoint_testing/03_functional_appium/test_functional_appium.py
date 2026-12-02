import time
from appium.webdriver.common.appiumby import AppiumBy
from conftest import USER_EMAIL, USER_PASSWORD, cleanup_appium_reports_by_prefix

PKG = "com.example.pinpoint:id"def test_functional_user_login_flow(appium_driver):
    """Skenario Fungsional 1: User berhasil Login dari layar awal menuju Dashboard Warga."""
    btn_open_login = appium_driver.find_element(AppiumBy.ID, f"{PKG}/btnWrapperLogin")
    btn_open_login.click()

    et_email = appium_driver.find_element(AppiumBy.ID, f"{PKG}/etEmailOrPhone")
    et_email.clear()
    et_email.send_keys(USER_EMAIL)

    et_pass = appium_driver.find_element(AppiumBy.ID, f"{PKG}/etPassword")
    et_pass.clear()
    et_pass.send_keys(USER_PASSWORD)

    if appium_driver.is_keyboard_shown():
        appium_driver.hide_keyboard()

    btn_submit_login = appium_driver.find_element(AppiumBy.ID, f"{PKG}/btnWrapperLogin")
    btn_submit_login.click()

    nav_report = appium_driver.find_element(AppiumBy.ID, f"{PKG}/navUserReportCenter")
    assert nav_report.is_displayed()def test_functional_user_create_report_flow(appium_driver):
    """Skenario Fungsional 2: User Login -> Buka Form Lapor -> Isi & Kirim Laporan Baru."""
    prefix = f"[APPIUM] Uji Fungsional {int(time.time())}"
    try:
        appium_driver.find_element(AppiumBy.ID, f"{PKG}/btnWrapperLogin").click()
        appium_driver.find_element(AppiumBy.ID, f"{PKG}/etEmailOrPhone").send_keys(USER_EMAIL)
        appium_driver.find_element(AppiumBy.ID, f"{PKG}/etPassword").send_keys(USER_PASSWORD)
        if appium_driver.is_keyboard_shown():
            appium_driver.hide_keyboard()
        appium_driver.find_element(AppiumBy.ID, f"{PKG}/btnWrapperLogin").click()

        appium_driver.find_element(AppiumBy.ID, f"{PKG}/navUserReportCenter").click()

        et_title = appium_driver.find_element(
            AppiumBy.ANDROID_UIAUTOMATOR,
            'new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView('
            'new UiSelector().resourceId("com.example.pinpoint:id/etReportTitle"))',
        )
        et_title.send_keys(prefix)

        et_desc = appium_driver.find_element(
            AppiumBy.ANDROID_UIAUTOMATOR,
            'new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView('
            'new UiSelector().resourceId("com.example.pinpoint:id/etDescription"))',
        )
        et_desc.send_keys("Pengujian fungsional otomatis menggunakan Appium Python.")
        if appium_driver.is_keyboard_shown():
            appium_driver.hide_keyboard()

        btn_submit = appium_driver.find_element(
            AppiumBy.ANDROID_UIAUTOMATOR,
            'new UiScrollable(new UiSelector().scrollable(true)).scrollIntoView('
            'new UiSelector().resourceId("com.example.pinpoint:id/btnSubmitReport"))',
        )
        btn_submit.click()
        time.sleep(3)

        nav_home = appium_driver.find_element(AppiumBy.ID, f"{PKG}/navUserHome")
        assert nav_home.is_displayed()
    finally:
        cleanup_appium_reports_by_prefix(prefix)
