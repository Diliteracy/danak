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

class AddUserTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userRepository: UserRepository

    lateinit var addUser: AddUser

    @Before
    fun `set up`() {
        addUser = AddUser(TestLogger(), userRepository)
    }

    @Test
    fun `given an archived user with desired name already exists should rename archived user before add`() =
        runTest {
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

            val result = addUser(desiredFirstName, desiredLastName)

            coVerify { userRepository.updateUser(archivedUserId, any(), any()) }
            coVerify { userRepository.createUser(desiredFirstName, desiredLastName) }
            assertThat(result).isEqualTo(AddUser.State.UserCreated)
        }

    @Test
    fun `given a non archived user with desired name already exists should return user already exists`() =
        runTest {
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

            val result = addUser(desiredFirstName, desiredLastName)

            assertThat(result).isEqualTo(AddUser.State.UserAlreadyExist)
        }

    @Test
    fun `given no user with desired name already exists should add`() = runTest {
        val desiredFirstName = "dummyF"
        val desiredLastName = "dummyL"
        coEvery {
            userRepository.getUserByName(
                desiredFirstName,
                desiredLastName
            )
        } returns null

        val result = addUser(desiredFirstName, desiredLastName)

        coVerify { userRepository.createUser(desiredFirstName, desiredLastName) }
        assertThat(result).isEqualTo(AddUser.State.UserCreated)
    }
}