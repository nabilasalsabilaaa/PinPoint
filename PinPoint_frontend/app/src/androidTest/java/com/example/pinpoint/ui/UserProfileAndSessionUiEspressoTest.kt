package com.example.pinpoint.ui

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Espresso.pressBack
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pinpoint.R
import com.example.pinpoint.user.ProfilActivity
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UserProfileAndSessionUiEspressoTest {

    @Before
    fun seedUserSession() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("KEY_IS_LOGGED_IN", true)
            .putLong("KEY_USER_ID", 15L)
            .putLong("KEY_ID_ROLE", 2L)
            .putString("KEY_ROLE", "USER")
            .putString("KEY_NAME", "Salsabila Uji")
            .putString("KEY_EMAIL", "salsa@gmail.com")
            .putString("KEY_PHONE", "085214736999")
            .putString("KEY_TOKEN", "dummy-jwt-token-espresso")
            .commit()
    }

    @After
    fun cleanUpSession() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun profileScreen_displaysLoggedInUserInfoAndNavbar() {
        ActivityScenario.launch(ProfilActivity::class.java).use {
            onView(withId(R.id.tvProfileName)).check(matches(withText("Salsabila Uji")))
            onView(withId(R.id.tvProfileEmail)).check(matches(withText("salsa@gmail.com")))

            onView(withId(R.id.menuBiodata)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.menuKeamanan)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.menuBantuan)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.menuTentang)).perform(scrollTo()).check(matches(isDisplayed()))
            onView(withId(R.id.btnLogoutUser)).perform(scrollTo()).check(matches(isDisplayed()))

            onView(withId(R.id.navUserHome)).check(matches(isDisplayed()))
            onView(withId(R.id.navUserProfile)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun profileScreen_navigatesToSubMenusAndReturns() {
        ActivityScenario.launch(ProfilActivity::class.java).use {
            onView(withId(R.id.menuBantuan)).perform(scrollTo(), click())
            pressBack()
            onView(withId(R.id.tvProfileName)).check(matches(withText("Salsabila Uji")))

            onView(withId(R.id.menuTentang)).perform(scrollTo(), click())
            pressBack()
            onView(withId(R.id.tvProfileName)).check(matches(withText("Salsabila Uji")))
        }
    }
}
