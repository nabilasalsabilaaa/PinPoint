package com.example.pinpoint.ui

import android.content.Context
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isChecked
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pinpoint.Login
import com.example.pinpoint.R
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginUiEspressoTest {

    @Before
    fun resetPrefs() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("RememberMePrefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun loginScreen_displaysAllRequiredControls() {
        ActivityScenario.launch(Login::class.java).use {
            onView(withId(R.id.tvTitle)).check(matches(withText("Welcome Back!")))
            onView(withId(R.id.etEmailOrPhone)).check(matches(isDisplayed()))
            onView(withId(R.id.etPassword)).check(matches(isDisplayed()))
            onView(withId(R.id.cbRememberMe)).check(matches(isDisplayed()))
            onView(withId(R.id.tvForgotPassword)).check(matches(isDisplayed()))
            onView(withId(R.id.btnWrapperLogin)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test
    fun loginScreen_acceptsEmailOrPhoneInputAndTogglesRememberMe() {
        ActivityScenario.launch(Login::class.java).use {
            onView(withId(R.id.etEmailOrPhone))
                .perform(scrollTo(), replaceText("085214736999"), closeSoftKeyboard())
            onView(withId(R.id.etPassword))
                .perform(scrollTo(), replaceText("rahasia123"), closeSoftKeyboard())

            onView(withId(R.id.cbRememberMe)).perform(scrollTo(), click())
            onView(withId(R.id.cbRememberMe)).check(matches(isChecked()))

            onView(withId(R.id.ivPasswordVisibility)).perform(scrollTo(), click())
            onView(withId(R.id.etEmailOrPhone)).check(matches(withText("085214736999")))
            onView(withId(R.id.etPassword)).check(matches(withText("rahasia123")))
        }
    }

    @Test
    fun clickForgotPassword_opensForgotPasswordAndReturnsToLogin() {
        ActivityScenario.launch(Login::class.java).use {
            onView(withId(R.id.tvForgotPassword)).perform(scrollTo(), click())

            onView(withText("Reset Kata Sandi")).check(matches(isDisplayed()))
            onView(withId(R.id.btnSubmitForgotPassword)).check(matches(isDisplayed()))

            onView(withId(R.id.btnBackToLogin)).perform(click())
            onView(withId(R.id.tvTitle)).check(matches(withText("Welcome Back!")))
        }
    }
}
