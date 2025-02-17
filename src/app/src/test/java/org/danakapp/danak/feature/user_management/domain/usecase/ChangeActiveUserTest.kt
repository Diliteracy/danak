package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ChangeActiveUserTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userRepository: UserRepository

    lateinit var changeActiveUser: ChangeActiveUser

    @Before
    fun setUp() {
        changeActiveUser = ChangeActiveUser(TestLogger(), userRepository)
    }

    @Test
    fun `given an user id should call change active user in repository with the user id then return succeed`() =
        runTest {
            val userId = 123L

            val result = changeActiveUser(userId)

            verify { userRepository.changeActiveUser(userId) }
            assertThat(result).isEqualTo(ChangeActiveUser.State.Succeed)
        }

    @Test
    fun `given change active user fails should return failed`() = runTest {
        val exception = Exception()
        every { userRepository.changeActiveUser(any()) } throws exception

        val result = changeActiveUser(123L)

        assertThat(result).isEqualTo(ChangeActiveUser.State.Failed(exception))
    }
}