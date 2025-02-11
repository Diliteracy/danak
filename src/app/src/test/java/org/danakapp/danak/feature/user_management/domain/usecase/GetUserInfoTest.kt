package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.model.User
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class GetUserInfoTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userRepository: UserRepository

    lateinit var getUserInfo: GetUserInfo

    @Before
    fun `set up`() {
        getUserInfo = GetUserInfo(TestLogger(), userRepository)
    }

    @Test
    fun `given no user with id exists should return user not found`() = runTest {
        val userId = 1L
        coEvery { userRepository.getUserById(userId) } returns null

        val result = getUserInfo(userId)

        assertThat(result).isEqualTo(GetUserInfo.State.UserNotFound)
    }

    @Test
    fun `given an user with id exists should return user info`() = runTest {
        val userId = 1L
        val firstName = "dummyF"
        val lastName = "dummyL"
        val serverId = 123L
        val isArchived = false
        val user = User(userId, firstName, lastName, serverId, isArchived)
        coEvery { userRepository.getUserById(userId) } returns user

        val result = getUserInfo(userId)

        assertThat(result).isEqualTo(GetUserInfo.State.Succeed(user))
    }
}