package org.danakapp.danak.feature.user_management.presentation

import android.os.Bundle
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
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.util.launchFragmentInHiltContainer

class EditUserRobot {
    fun launchFragment(userId: Long): TestNavHostController {
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())
        val args = Bundle().apply { putLong("userId", userId) }
        launchFragmentInHiltContainer<EditUserFragment>(
            navHostController = navController,
            fragmentArgs = args
        )
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            navController.setCurrentDestination(
                destId = R.id.editUserFragment,
                args = args
            )
        }

        return navController
    }

    fun getDummyUser(id: Long = 1L) = User(
        id,
        "dummyF1",
        "dummyL1",
        null,
        false
    )

    fun populateFirstNameFieldWithText(text: String) {
        onView(withId(R.id.et_first_name))
            .perform(typeText("$text\n"))
    }

    fun populateLastNameFieldWithText(text: String) {
        onView(withId(R.id.et_last_name))
            .perform(typeText("$text\n"))
    }

    fun clearFirstNameField() {
        onView(withId(R.id.et_first_name))
            .perform(clearText())
    }

    fun clearLastNameField() {
        onView(withId(R.id.et_last_name))
            .perform(clearText())
    }

    fun checkSaveButtonIsEnable() {
        onView(withId(R.id.form_save))
            .check(matches(isEnabled()))
    }

    fun checkSaveButtonIsDisable() {
        onView(withId(R.id.form_save))
            .check(matches(isNotEnabled()))
    }

    fun clickOnSaveButton() {
        onView(withId(R.id.form_save))
            .perform(closeSoftKeyboard(), click())
    }

    fun checkUserDuplicationErrorIsShown() {
        onView(withId(R.id.form_error))
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.error_user_already_exist)))
    }

    fun checkSaveFailedErrorIsShown() {
        onView(withId(R.id.form_error))
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.error_save_user)))
    }
}

inline fun editUserRobot(body: EditUserRobot.() -> Unit) {
    EditUserRobot().apply { this.body() }
}