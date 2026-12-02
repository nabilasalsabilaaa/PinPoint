package com.example.pinpoint.integration

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pinpoint.MainActivity
import com.example.pinpoint.R
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoleRoutingIntegrationEspressoTest {

    @Before
    fun grantPermissions() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val pkg = instrumentation.targetContext.packageName
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                instrumentation.uiAutomation.grantRuntimePermission(pkg, Manifest.permission.ACCESS_FINE_LOCATION)
                instrumentation.uiAutomation.grantRuntimePermission(pkg, Manifest.permission.ACCESS_COARSE_LOCATION)
            } catch (_: Exception) {}
        }
    }

    @After
    fun clearSession() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun mainActivity_withUserSession_routesToUserDashboardAndSwitchesNavbarToProfile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("KEY_IS_LOGGED_IN", true)
            .putLong("KEY_ID_ROLE", 2L)
            .putString("KEY_ROLE", "USER")
            .putString("KEY_NAME", "Salsabila")
            .putString("KEY_EMAIL", "salsa@gmail.com")
            .putString("KEY_TOKEN", "dummy-user-token")
            .commit()

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.navUserHome)).check(matches(isDisplayed()))
            onView(withId(R.id.navUserProfile)).perform(click())
            onView(withId(R.id.tvProfileName)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun mainActivity_withAdminSession_routesToAdminDashboardAndSwitchesNavbarToProfile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("KEY_IS_LOGGED_IN", true)
            .putLong("KEY_ID_ROLE", 1L)
            .putString("KEY_ROLE", "ADMIN")
            .putString("KEY_NAME", "Admin PinPoint")
            .putString("KEY_EMAIL", "admin123@gmail.com")
            .putString("KEY_TOKEN", "dummy-admin-token")
            .commit()

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.navHome)).check(matches(isDisplayed()))
            onView(withId(R.id.navProfile)).perform(click())
            onView(withId(R.id.navProfile)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun mainActivity_withPemerintahSession_routesToPemerintahDashboard() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("KEY_IS_LOGGED_IN", true)
            .putLong("KEY_ID_ROLE", 3L)
            .putString("KEY_ROLE", "PEMERINTAH")
            .putString("KEY_NAME", "Dinas PU")
            .putString("KEY_EMAIL", "zahra@gmail.com")
            .putString("KEY_TOKEN", "dummy-gov-token")
            .commit()

        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.navPemerintahHome)).check(matches(isDisplayed()))
        }
    }
}
