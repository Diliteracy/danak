package org.danakapp.danak.feature.user_management.presentation

import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.model.UserWithActiveness
import org.danakapp.danak.feature.user_management.domain.usecase.ChangeActiveUser
import org.danakapp.danak.feature.user_management.domain.usecase.GetNonArchivedUsers
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class UserManagementFragmentTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @get:Rule(order = 2)
    var hiltRule = HiltAndroidRule(this)

    @BindValue
    @RelaxedMockK
    lateinit var getNonArchivedUsers: GetNonArchivedUsers

    @BindValue
    @RelaxedMockK
    lateinit var changeActiveUser: ChangeActiveUser

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun givenUserSelectedAfterAnotherUserArchivedShouldActivateCorrectUser() = runTest {
        userManagement {
            var users = createDummyUsers(3)
            val usersFlow =
                MutableStateFlow<GetNonArchivedUsers.State>(GetNonArchivedUsers.State.Succeed(users))
            every { getNonArchivedUsers() } answers { usersFlow }
            every { changeActiveUser(any()) } answers { call ->
                users = users.map {
                    if (it.user.id == call.invocation.args[0]) {
                        it.copy(isActive = true)
                    } else {
                        it
                    }
                }.toMutableList()
                usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
                ChangeActiveUser.State.Succeed
            }

            launchFragment()
            users = users.drop(1).toMutableList() // to simulate archiving a user
            usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
            launchFragment() // to apply changes in user list
            checkUserListSize(2)
            selectUserAtPosition(0)
            checkUserIsActiveAtPosition(0)
        }
    }

    @Test
    fun givenEditButtonOfUserClickedAfterAnotherUserArchivedShouldOpenEditScreenForCorrectUser() =
        runTest {
            userManagement {
                var users = createDummyUsers(3)
                val usersFlow =
                    MutableStateFlow<GetNonArchivedUsers.State>(
                        GetNonArchivedUsers.State.Succeed(
                            users
                        )
                    )
                every { getNonArchivedUsers() } answers { usersFlow }
                every { changeActiveUser(any()) } answers { call ->
                    users = users.map {
                        if (it.user.id == call.invocation.args[0]) {
                            it.copy(isActive = true)
                        } else {
                            it
                        }
                    }.toMutableList()
                    usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
                    ChangeActiveUser.State.Succeed
                }

                launchFragment()
                users = users.drop(1).toMutableList() // to simulate archiving a user
                usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
                val navController = launchFragment() // to apply changes in user list
                checkUserListSize(2)
                clickOnEditUserButtonAtPosition(0)
                checkNavigatedToEditUserScreen(navController)
                checkCorrectUserIdSuppliedToEditUserScreen(navController, users[0].user.id)
            }
        }

    @Test
    fun givenActiveUserArchivedShouldHideFinishButton() = runTest {
        userManagement {
            var users = createDummyUsers(3)
            val usersFlow =
                MutableStateFlow<GetNonArchivedUsers.State>(GetNonArchivedUsers.State.Succeed(users))
            every { getNonArchivedUsers() } answers { usersFlow }
            every { changeActiveUser(any()) } answers { call ->
                users = users.map {
                    if (it.user.id == call.invocation.args[0]) {
                        it.copy(isActive = true)
                    } else {
                        it
                    }
                }.toMutableList()
                usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
                ChangeActiveUser.State.Succeed
            }

            launchFragment()
            selectUserAtPosition(0)
            checkUserIsActiveAtPosition(0)
            checkFinishButtonIsVisible()
            users = users.drop(1).toMutableList() // to simulate archiving a user
            usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
            launchFragment() // to apply changes in user list
            checkFinishButtonIsInvisible()
        }
    }

    @Test
    fun givenUserActivatedWhenNoUserWasActiveShouldShowFinishButton() = runTest {
        userManagement {
            var users = createDummyUsers(3)
            val usersFlow =
                MutableStateFlow<GetNonArchivedUsers.State>(GetNonArchivedUsers.State.Succeed(users))
            every { getNonArchivedUsers() } answers { usersFlow }
            every { changeActiveUser(any()) } answers { call ->
                users = users.map {
                    if (it.user.id == call.invocation.args[0]) {
                        it.copy(isActive = true)
                    } else {
                        it
                    }
                }.toMutableList()
                usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
                ChangeActiveUser.State.Succeed
            }

            launchFragment()
            checkFinishButtonIsInvisible()
            selectUserAtPosition(0)
            checkUserIsActiveAtPosition(0)
            checkFinishButtonIsVisible()
        }
    }

    @Test
    fun givenOneUserAddedToEmptyAndHiddenListShouldShowUserList() = runTest {
        userManagement {
            var users = emptyList<UserWithActiveness>()
            val usersFlow =
                MutableStateFlow<GetNonArchivedUsers.State>(GetNonArchivedUsers.State.Succeed(users))
            every { getNonArchivedUsers() } answers { usersFlow }

            launchFragment()
            checkUserListSize(0)
            checkUserListIsInvisible()
            users = createDummyUsers(1)
            usersFlow.value = GetNonArchivedUsers.State.Succeed(users)
            checkUserListIsVisible()
            checkUserListSize(1)
        }
    }
}
