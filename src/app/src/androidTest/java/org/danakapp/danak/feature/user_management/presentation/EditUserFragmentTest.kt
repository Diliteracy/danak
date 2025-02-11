package org.danakapp.danak.feature.user_management.presentation

import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.usecase.GetUserInfo
import org.danakapp.danak.feature.user_management.domain.usecase.UpdateUser
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class EditUserFragmentTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @get:Rule(order = 2)
    var hiltRule = HiltAndroidRule(this)

    @BindValue
    @RelaxedMockK
    lateinit var updateUser: UpdateUser

    @BindValue
    @RelaxedMockK
    lateinit var getUserInfo: GetUserInfo

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun givenBothFieldsClearedShouldDisableSaveButton() = runTest {
        editUserRobot {
            val userId = 1L
            coEvery { getUserInfo(userId) } returns GetUserInfo.State.Succeed(getDummyUser(userId))

            launchFragment(userId)
            checkSaveButtonIsEnable()
            clearFirstNameField()
            clearLastNameField()
            checkSaveButtonIsDisable()
        }
    }

    @Test
    fun givenBothFieldsRepopulatedShouldEnableSaveButton() = runTest {
        editUserRobot {
            val userId = 1L
            coEvery { getUserInfo(userId) } returns GetUserInfo.State.Succeed(getDummyUser(userId))

            launchFragment(userId)
            clearFirstNameField()
            clearLastNameField()
            checkSaveButtonIsDisable()
            populateFirstNameFieldWithText("dummyF")
            populateLastNameFieldWithText("dummyL")
            checkSaveButtonIsEnable()
        }
    }

    @Test
    fun givenUpdateUserComplainedAboutDuplicateDataAfterClickOnSaveButtonShouldShowDuplicationError() =
        runTest {
            editUserRobot {
                val userId = 1L
                val user = getDummyUser(userId)
                coEvery { getUserInfo(userId) } returns GetUserInfo.State.Succeed(user)
                coEvery {
                    updateUser(
                        userId,
                        user.firstName,
                        user.lastName
                    )
                } returns UpdateUser.State.UserAlreadyExist

                launchFragment(userId)
                checkSaveButtonIsEnable()
                clickOnSaveButton()
                checkUserDuplicationErrorIsShown()
            }
        }

    @Test
    fun givenUpdateUserFailedAfterClickOnSaveButtonShouldShowSaveError() = runTest {
        editUserRobot {
            val userId = 1L
            val user = getDummyUser(userId)
            coEvery { getUserInfo(userId) } returns GetUserInfo.State.Succeed(user)
            coEvery {
                updateUser(
                    userId,
                    user.firstName,
                    user.lastName
                )
            } returns UpdateUser.State.Failed(Exception())

            launchFragment(userId)
            checkSaveButtonIsEnable()
            clickOnSaveButton()
            checkSaveFailedErrorIsShown()
        }
    }
}