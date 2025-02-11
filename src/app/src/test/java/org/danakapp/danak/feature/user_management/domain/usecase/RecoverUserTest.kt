package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import io.mockk.verify
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import org.danakapp.danak.fixtures.UserFixtures
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RecoverUserTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userRepository: UserRepository

    lateinit var recoverUser: RecoverUser

    @Before
    fun `set up`() {
        recoverUser = RecoverUser(TestLogger(), userRepository)
    }

    @Test
    fun `given called should immediately emit loading state`() = runTest {
        val result = recoverUser("something", "something").first()

        assertThat(result).isEqualTo(RecoverUser.State.Loading)
    }

    @Test
    fun `given recovered user already exists in database should update user name and activity`() =
        runTest {
            val userUniversalId = 123L
            val serverUserWithActivity =
                UserFixtures.getDummyUserWithActivity(userUniversalId = userUniversalId)
            val localDatabaseUserId = 22L
            val localDatabaseUser =
                UserFixtures.getDummyUser(id = localDatabaseUserId, universalId = userUniversalId)
            coEvery {
                userRepository.recoverUserFromServer(any(), any())
            } returns serverUserWithActivity
            coEvery {
                userRepository.getUserByUniversalId(userUniversalId)
            } returns localDatabaseUser

            val result = recoverUser("something", "something").toList()

            coVerify {
                userRepository.updateUser(
                    localDatabaseUserId,
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            }
            coVerify {
                userRepository.updateUserActivity(
                    localDatabaseUserId,
                    serverUserWithActivity.activities
                )
            }
            verify { userRepository.changeActiveUser(localDatabaseUserId) }
            assertThat(result[0]).isEqualTo(RecoverUser.State.Loading)
            assertThat(result[1]).isEqualTo(
                RecoverUser.State.UserUpdated(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            )
        }

    @Test
    fun `given another user with same name already exists in database should rename database user then create new user with recovered user name`() =
        runTest {
            val userUniversalId = 123L
            val firstName = "dummyF"
            val lastName = "dummyL"
            val serverUserWithActivity = UserFixtures.getDummyUserWithActivity(
                userFirstName = firstName,
                userLastName = lastName,
                userUniversalId = userUniversalId
            )
            val existingLocalDatabaseUserId = 22L
            val existingLocalDatabaseUser =
                UserFixtures.getDummyUser(
                    id = existingLocalDatabaseUserId,
                    firstName = firstName,
                    lastName = lastName
                )
            val newLocalDatabaseUserId = 55L
            coEvery {
                userRepository.recoverUserFromServer(any(), any())
            } returns serverUserWithActivity
            coEvery {
                userRepository.getUserByUniversalId(userUniversalId)
            } returns null
            coEvery {
                userRepository.getUserByName(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            } returns existingLocalDatabaseUser
            coEvery {
                userRepository.createUser(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            } returns newLocalDatabaseUserId

            val result = recoverUser("something", "something").toList()

            coVerify { userRepository.updateUser(existingLocalDatabaseUserId, any(), any()) }
            coVerify {
                userRepository.createUser(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            }
            coVerify { userRepository.setUserUniversalId(newLocalDatabaseUserId, userUniversalId) }
            coVerify {
                userRepository.updateUserActivity(
                    newLocalDatabaseUserId,
                    serverUserWithActivity.activities
                )
            }
            verify { userRepository.changeActiveUser(newLocalDatabaseUserId) }
            assertThat(result[0]).isEqualTo(RecoverUser.State.Loading)
            assertThat(result[1]).isEqualTo(
                RecoverUser.State.UserReplaced(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            )
        }

    @Test
    fun `given no similar user exists on database should create a new user with recovered name and activity`() =
        runTest {
            val userUniversalId = 123L
            val firstName = "dummyF"
            val lastName = "dummyL"
            val serverUserWithActivity = UserFixtures.getDummyUserWithActivity(
                userFirstName = firstName,
                userLastName = lastName,
                userUniversalId = userUniversalId
            )
            val newLocalDatabaseUserId = 55L
            coEvery {
                userRepository.recoverUserFromServer(any(), any())
            } returns serverUserWithActivity
            coEvery {
                userRepository.getUserByUniversalId(userUniversalId)
            } returns null
            coEvery {
                userRepository.getUserByName(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            } returns null
            coEvery {
                userRepository.createUser(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            } returns newLocalDatabaseUserId

            val result = recoverUser("something", "something").toList()

            coVerify {
                userRepository.createUser(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            }
            coVerify { userRepository.setUserUniversalId(newLocalDatabaseUserId, userUniversalId) }
            coVerify {
                userRepository.updateUserActivity(
                    newLocalDatabaseUserId,
                    serverUserWithActivity.activities
                )
            }
            verify { userRepository.changeActiveUser(newLocalDatabaseUserId) }
            assertThat(result[0]).isEqualTo(RecoverUser.State.Loading)
            assertThat(result[1]).isEqualTo(
                RecoverUser.State.UserRecovered(
                    serverUserWithActivity.user.firstName,
                    serverUserWithActivity.user.lastName
                )
            )
        }

    @Test
    fun `given recovery phrase is invalid should emit invalid recovery phrase`() = runTest {
        coEvery {
            userRepository.recoverUserFromServer(any(), any())
        } throws NetworkCallException(Exception(), "", responseCode = 404)

        val result = recoverUser("something", "something").toList()

        assertThat(result[0]).isEqualTo(RecoverUser.State.Loading)
        assertThat(result[1]).isEqualTo(RecoverUser.State.InvalidRecoveryPhrase)
    }
}