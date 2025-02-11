package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class UpdateUserTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userRepository: UserRepository

    lateinit var updateUser: UpdateUser

    @Before
    fun `set up`() {
        updateUser = UpdateUser(TestLogger(), userRepository)
    }

    @Test
    fun `given an archived user with desired name already exists should rename archived user before update`() =
        runTest {
            val toBeUpdatedUserId = 1L
            val desiredFirstName = "dummyF"
            val desiredLastName = "dummyL"
            val archivedUserId = 2L
            coEvery {
                userRepository.getUserByName(
                    desiredFirstName,
                    desiredLastName
                )
            } returns User(
                archivedUserId,
                desiredFirstName,
                desiredLastName,
                null,
                true
            )

            val result = updateUser(toBeUpdatedUserId, desiredFirstName, desiredLastName)

            coVerify { userRepository.updateUser(archivedUserId, any(), any()) }
            coVerify {
                userRepository.updateUser(
                    toBeUpdatedUserId,
                    desiredFirstName,
                    desiredLastName
                )
            }
            assertThat(result).isEqualTo(UpdateUser.State.UserUpdated)
        }

    @Test
    fun `given a non archived user with desired name already exists should return user already exists`() =
        runTest {
            val toBeUpdatedUserId = 1L
            val desiredFirstName = "dummyF"
            val desiredLastName = "dummyL"
            val alreadyExistsUserId = 2L
            coEvery {
                userRepository.getUserByName(
                    desiredFirstName,
                    desiredLastName
                )
            } returns User(
                alreadyExistsUserId,
                desiredFirstName,
                desiredLastName,
                null,
                false
            )

            val result = updateUser(toBeUpdatedUserId, desiredFirstName, desiredLastName)

            assertThat(result).isEqualTo(UpdateUser.State.UserAlreadyExist)
        }

    @Test
    fun `given no user with desired name already exists should update`() = runTest {
        val toBeUpdatedUserId = 1L
        val desiredFirstName = "dummyF"
        val desiredLastName = "dummyL"
        coEvery {
            userRepository.getUserByName(
                desiredFirstName,
                desiredLastName
            )
        } returns null

        val result = updateUser(toBeUpdatedUserId, desiredFirstName, desiredLastName)

        coVerify {
            userRepository.updateUser(
                toBeUpdatedUserId,
                desiredFirstName,
                desiredLastName
            )
        }
        assertThat(result).isEqualTo(UpdateUser.State.UserUpdated)
    }
}