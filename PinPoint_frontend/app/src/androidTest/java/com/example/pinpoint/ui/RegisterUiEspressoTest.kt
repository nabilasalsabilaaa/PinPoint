package com.example.pinpoint.ui

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasErrorText
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.pinpoint.R
import com.example.pinpoint.Register
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterUiEspressoTest {

    @Test
    fun registerScreen_showsPasswordMatchIconAndValidatesEmailAndPhoneFormat() {
        ActivityScenario.launch(Register::class.java).use {
            onView(withId(R.id.etFullName))
                .perform(scrollTo(), replaceText("Budi Santoso"), closeSoftKeyboard())
            onView(withId(R.id.etEmail))
                .perform(scrollTo(), replaceText("format_email_salah"), closeSoftKeyboard())
            onView(withId(R.id.etPhone))
                .perform(scrollTo(), replaceText("123"), closeSoftKeyboard())
            onView(withId(R.id.etPassword))
                .perform(scrollTo(), replaceText("sandi123"), closeSoftKeyboard())
            onView(withId(R.id.etConfirmPassword))
                .perform(scrollTo(), replaceText("sandi123"), closeSoftKeyboard())

            onView(withId(R.id.ivPasswordMatchIcon)).check(matches(isDisplayed()))

            onView(withId(R.id.cbTerms)).perform(scrollTo(), click())
            onView(withId(R.id.btnWrapperSignUp)).perform(scrollTo(), click())
            onView(withId(R.id.etEmail)).check(matches(hasErrorText("Format email tidak valid")))

            onView(withId(R.id.etEmail))
                .perform(scrollTo(), replaceText("budi.santoso@gmail.com"), closeSoftKeyboard())
            onView(withId(R.id.btnWrapperSignUp)).perform(scrollTo(), click())
            onView(withId(R.id.etPhone)).check(matches(hasErrorText("Format nomor ponsel tidak valid")))
        }
    }
}
