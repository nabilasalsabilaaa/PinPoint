package com.example.pinpoint.ui

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pinpoint.MainActivity
import com.example.pinpoint.R
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OnboardingAndNavigationEspressoTest {

    @Before
    fun clearUserSession() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun landingScreen_displaysLoginAndSignUpButtons() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.btnWrapperLogin)).check(matches(isDisplayed()))
            onView(withId(R.id.btnWrapperSignUp)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun clickLoginFromLanding_navigatesToLoginScreen() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.btnWrapperLogin)).perform(click())

            onView(withId(R.id.tvTitle)).check(matches(withText("Welcome Back!")))
            onView(withId(R.id.etEmailOrPhone)).check(matches(isDisplayed()))
            onView(withId(R.id.etPassword)).check(matches(isDisplayed()))
        }
    }

    @Test
    fun clickSignUpFromLanding_navigatesToRegisterScreen() {
        ActivityScenario.launch(MainActivity::class.java).use {
            onView(withId(R.id.btnWrapperSignUp)).perform(click())

            onView(withId(R.id.tvTitle)).check(matches(withText("Sign Up")))
            onView(withId(R.id.etFullName)).check(matches(isDisplayed()))
        }
    }
}
