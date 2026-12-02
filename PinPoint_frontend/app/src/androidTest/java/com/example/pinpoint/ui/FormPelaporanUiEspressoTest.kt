package com.example.pinpoint.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pinpoint.R
import com.example.pinpoint.user.FormPelaporanActivity
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FormPelaporanUiEspressoTest {

    @Before
    fun setUp() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val pkg = instrumentation.targetContext.packageName
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                instrumentation.uiAutomation.grantRuntimePermission(pkg, Manifest.permission.ACCESS_FINE_LOCATION)
                instrumentation.uiAutomation.grantRuntimePermission(pkg, Manifest.permission.ACCESS_COARSE_LOCATION)
                instrumentation.uiAutomation.grantRuntimePermission(pkg, Manifest.permission.CAMERA)
            } catch (_: Exception) {}
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("KEY_IS_LOGGED_IN", true)
            .putString("KEY_ROLE", "USER")
            .putLong("KEY_ID_ROLE", 2L)
            .putString("KEY_TOKEN", "dummy-jwt-token-espresso")
            .commit()
        context.getSharedPreferences("FormPelaporanDraft", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @After
    fun tearDown() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("FormPelaporanDraft", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("UserSession", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun formPelaporan_inputsTitleUrgencyDescriptionAndUpdatesCharCounter() {
        ActivityScenario.launch(FormPelaporanActivity::class.java).use {
            onView(withId(R.id.etReportTitle))
                .perform(scrollTo(), replaceText("Lampu Jalan Padam"), closeSoftKeyboard())

            onView(withId(R.id.btnUrgencyMedium)).perform(scrollTo(), click())

            val sampleDesc = "Tiang lampu jalan umum padam total sejak kemarin malam."
            onView(withId(R.id.etDescription))
                .perform(scrollTo(), replaceText(sampleDesc), closeSoftKeyboard())

            onView(withId(R.id.tvCharCounter))
                .perform(scrollTo())
                .check(matches(withText("${sampleDesc.length}/300 Karakter")))
            onView(withId(R.id.btnSubmitReport)).perform(scrollTo()).check(matches(isDisplayed()))
        }
    }

    @Test
    fun formPelaporan_restoresSavedOfflineLocalDraft_NFR12() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("FormPelaporanDraft", Context.MODE_PRIVATE)
            .edit()
            .putString("DRAFT_TITLE", "Draf Offline Drainase Tersumbat")
            .putString("DRAFT_DESC", "Saluran air meluap ketika hujan deras.")
            .putString("DRAFT_ADDRESS", "Jl. Perintis Kemerdekaan, Makassar")
            .putString("DRAFT_LAT", "-5.13420")
            .putString("DRAFT_LNG", "119.48890")
            .commit()

        ActivityScenario.launch(FormPelaporanActivity::class.java).use {
            onView(withId(R.id.etReportTitle))
                .perform(scrollTo())
                .check(matches(withText("Draf Offline Drainase Tersumbat")))
            onView(withId(R.id.etDescription))
                .perform(scrollTo())
                .check(matches(withText("Saluran air meluap ketika hujan deras.")))
        }
    }
}
