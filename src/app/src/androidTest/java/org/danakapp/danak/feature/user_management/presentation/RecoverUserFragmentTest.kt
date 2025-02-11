package org.danakapp.danak.feature.user_management.presentation

import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.usecase.RecoverUser
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalCoroutinesApi::class)
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class RecoverUserFragmentTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @get:Rule(order = 2)
    var hiltRule = HiltAndroidRule(this)

    @BindValue
    @RelaxedMockK
    lateinit var recoverUser: RecoverUser

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun givenRecoveryPhraseFieldClearedShouldDisableRecoverButton() = runTest {
        recoverUserRobot {
            launchFragment()
            populateRecoveryPhraseFieldWithText("something")
            checkRecoverButtonIsEnable()
            clearRecoveryPhraseField()
            checkRecoverButtonIsDisable()
        }
    }

    @Test
    fun givenRecoveryPhraseFieldPopulatedShouldEnableRecoverButton() = runTest {
        recoverUserRobot {
            launchFragment()
            checkRecoverButtonIsDisable()
            populateRecoveryPhraseFieldWithText("something")
            checkRecoverButtonIsEnable()
        }
    }

    @Test
    fun givenRecoveryIsInProcessShouldShowLoadingOnRecoverButton() = runTest {
        recoverUserRobot {
            every { recoverUser(any(), any()) } returns flow { emit(RecoverUser.State.Loading) }

            launchFragment()
            populateRecoveryPhraseFieldWithText("something")
            clickOnRecoverButton()
            checkRecoverButtonIsDisable()
            checkRecoverButtonHasLoadingText()
        }
    }

    @Test
    fun givenRecoverUserComplainedAboutInvalidRecoveryPhraseAfterClickOnRecoverButtonShouldShowInvalidRecoveryPhraseError() =
        runTest {
            recoverUserRobot {
                every {
                    recoverUser(
                        any(),
                        any()
                    )
                } returns flow { emit(RecoverUser.State.InvalidRecoveryPhrase) }

                launchFragment()
                populateRecoveryPhraseFieldWithText("something")
                clickOnRecoverButton()
                checkInvalidRecoveryPhraseErrorIsShown()
            }
        }

    @Test
    fun givenRecoveringUserFailedAfterClickOnRecoverButtonShouldShowRecoveryFailedError() =
        runTest {
            recoverUserRobot {
                every {
                    recoverUser(
                        any(),
                        any()
                    )
                } returns flow { emit(RecoverUser.State.Failed(Exception())) }

                launchFragment()
                populateRecoveryPhraseFieldWithText("something")
                clickOnRecoverButton()
                checkRecoveryFailedErrorIsShown()
            }
        }
}