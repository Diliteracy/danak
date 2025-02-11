package org.danakapp.danak.feature.user_management.presentation

import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.clearText
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.typeText
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isEnabled
import androidx.test.espresso.matcher.ViewMatchers.isNotEnabled
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.platform.app.InstrumentationRegistry
import org.danakapp.danak.R
import org.danakapp.danak.util.launchFragmentInHiltContainer

class RecoverUserRobot {
    fun launchFragment(): TestNavHostController {
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())
        launchFragmentInHiltContainer<RecoverUserFragment>(navHostController = navController)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            navController.setCurrentDestination(R.id.recoverUserFragment)
        }

        return navController
    }

    fun populateRecoveryPhraseFieldWithText(text: String) {
        onView(withId(R.id.et_recovery_phrase))
            .perform(typeText("$text\n"))
    }

    fun clearRecoveryPhraseField() {
        onView(withId(R.id.et_recovery_phrase))
            .perform(clearText())
    }

    fun checkRecoverButtonIsEnable() {
        onView(withId(R.id.form_recover))
            .check(matches(isEnabled()))
    }

    fun checkRecoverButtonIsDisable() {
        onView(withId(R.id.form_recover))
            .check(matches(isNotEnabled()))
    }

    fun clickOnRecoverButton() {
        onView(withId(R.id.form_recover))
            .perform(closeSoftKeyboard(), click())
    }

    fun checkRecoverButtonHasLoadingText() {
        onView(withId(R.id.form_recover))
            .check(matches(withText(R.string.recovering)))
    }

    fun checkRecoverButtonHasRecoverText() {
        onView(withId(R.id.form_recover))
            .check(matches(withText(R.string.recover)))
    }

    fun checkInvalidRecoveryPhraseErrorIsShown() {
        onView(withId(R.id.form_error))
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.error_recovery_phrase_invalid)))
    }

    fun checkRecoveryFailedErrorIsShown() {
        onView(withId(R.id.form_error))
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.error_recovering_user)))
    }
}

inline fun recoverUserRobot(body: RecoverUserRobot.() -> Unit) {
    RecoverUserRobot().apply { this.body() }
}