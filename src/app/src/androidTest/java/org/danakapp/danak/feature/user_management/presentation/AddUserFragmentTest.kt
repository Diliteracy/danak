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
import org.danakapp.danak.feature.user_management.domain.usecase.AddUser
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AddUserFragmentTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @get:Rule(order = 2)
    var hiltRule = HiltAndroidRule(this)

    @BindValue
    @RelaxedMockK
    lateinit var addUser: AddUser

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun givenBothFieldsClearedShouldDisableSaveButton() = runTest {
        addUserRobot {
            launchFragment()
            populateFirstNameFieldWithText("dummyF")
            populateLastNameFieldWithText("dummyL")
            checkSaveButtonIsEnable()
            clearFirstNameField()
            clearLastNameField()
            checkSaveButtonIsDisable()
        }
    }

    @Test
    fun givenBothFieldsPopulatedShouldEnableSaveButton() = runTest {
        addUserRobot {
            launchFragment()
            checkSaveButtonIsDisable()
            populateFirstNameFieldWithText("dummyF")
            populateLastNameFieldWithText("dummyL")
            checkSaveButtonIsEnable()
        }
    }

    @Test
    fun givenAddUserComplainedAboutDuplicateDataAfterClickOnSaveButtonShouldShowDuplicationError() =
        runTest {
            addUserRobot {
                val firstName = "dummyF"
                val lastName = "dummyL"
                coEvery { addUser(firstName, lastName) } returns AddUser.State.UserAlreadyExist

                launchFragment()
                populateFirstNameFieldWithText(firstName)
                populateLastNameFieldWithText(lastName)
                checkSaveButtonIsEnable()
                clickOnSaveButton()
                checkUserDuplicationErrorIsShown()
            }
        }
}