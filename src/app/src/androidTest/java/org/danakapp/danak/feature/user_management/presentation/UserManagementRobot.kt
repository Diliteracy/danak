package org.danakapp.danak.feature.user_management.presentation

import androidx.navigation.testing.TestNavHostController
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.contrib.RecyclerViewActions
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.platform.app.InstrumentationRegistry
import org.danakapp.danak.R
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.presentation.adapter.UserListAdapter.UserListViewHolder
import org.danakapp.danak.util.launchFragmentInHiltContainer
import org.danakapp.danak.util.onRecyclerViewItem
import org.danakapp.danak.util.withRecyclerViewItems
import org.hamcrest.Matchers.not
import org.junit.Assert.assertEquals

class UserManagementRobot {
    fun launchFragment(): TestNavHostController {
        val navController = TestNavHostController(ApplicationProvider.getApplicationContext())
        launchFragmentInHiltContainer<UserManagementFragment>(navHostController = navController)
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            navController.setCurrentDestination(R.id.userManagementFragment)
        }

        return navController
    }

    fun createDummyUsers(count: Int): MutableList<UserWithActiveness> {
        val users = mutableListOf<UserWithActiveness>()
        for (i in 1..count) {
            users.add(
                UserWithActiveness(
                    User(
                        i.toLong(),
                        "dummyF${i}",
                        "dummyL${i}",
                        null,
                        false
                    ),
                    false
                )
            )
        }
        return users
    }

    fun checkNavigatedToEditUserScreen(navController: TestNavHostController) {
        assertEquals(navController.currentDestination!!.id, R.id.editUserFragment)
    }

    fun checkCorrectUserIdSuppliedToEditUserScreen(
        navController: TestNavHostController,
        expectedUserId: Long
    ) {
        assertEquals(
            navController.currentBackStackEntry!!.arguments!!.getLong("userId"),
            expectedUserId
        )
    }

    fun selectUserAtPosition(position: Int) {
        onView(withId(R.id.user_list))
            .perform(RecyclerViewActions.scrollToPosition<UserListViewHolder>(position))
        onRecyclerViewItem(R.id.user_list, position, R.id.name)
            .perform(click())
    }

    fun checkUserIsActiveAtPosition(position: Int) {
        onView(withId(R.id.user_list))
            .perform(RecyclerViewActions.scrollToPosition<UserListViewHolder>(position))
        onRecyclerViewItem(R.id.user_list, position, R.id.status)
            .check(matches(isDisplayed()))
    }

    fun checkUserListSize(expectedSize: Int) {
        onView(withId(R.id.user_list))
            .check(matches(withRecyclerViewItems(expectedSize)))
    }

    fun clickOnEditUserButtonAtPosition(position: Int) {
        onView(withId(R.id.user_list))
            .perform(RecyclerViewActions.scrollToPosition<UserListViewHolder>(position))
        onRecyclerViewItem(R.id.user_list, position, R.id.edit_user)
            .perform(click())
    }

    fun checkFinishButtonIsVisible() {
        onView(withId(R.id.finish_button))
            .check(matches(isDisplayed()))
    }

    fun checkFinishButtonIsInvisible() {
        onView(withId(R.id.finish_button))
            .check(matches(not(isDisplayed())))
    }

    fun checkUserListIsVisible() {
        onView(withId(R.id.user_list))
            .check(matches(isDisplayed()))
    }

    fun checkUserListIsInvisible() {
        onView(withId(R.id.user_list))
            .check(matches(not(isDisplayed())))
    }
}

inline fun userManagement(body: UserManagementRobot.() -> Unit) {
    UserManagementRobot().apply { this.body() }
}
