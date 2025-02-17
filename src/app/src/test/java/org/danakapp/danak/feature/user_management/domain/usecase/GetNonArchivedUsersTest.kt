package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.repository.UserRepository
import org.danakapp.danak.fixtures.UserFixtures
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class GetNonArchivedUsersTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userRepository: UserRepository

    lateinit var getNonArchivedUsers: GetNonArchivedUsers

    @Before
    fun setUp() {
        getNonArchivedUsers = GetNonArchivedUsers(TestLogger(), userRepository)
    }

    @Test
    fun `given operation is successful should return loading first`() = runTest {
        val result = getNonArchivedUsers().first()

        assertThat(result).isEqualTo(GetNonArchivedUsers.State.Loading)
    }

    @Test
    fun `given operation fails should return loading before failed`() = runTest {
        val exception = Exception()
        coEvery { userRepository.getNonArchivedUsers() } throws exception

        val result = getNonArchivedUsers().toList()

        assertThat(result[0]).isEqualTo(GetNonArchivedUsers.State.Loading)
        assertThat(result[1]).isEqualTo(GetNonArchivedUsers.State.Failed(exception))
    }

    @Test
    fun `given there is no users should send succeed with empty list after loading`() = runTest {
        coEvery { userRepository.getNonArchivedUsers() } returns flow { emit(emptyList()) }

        val result = getNonArchivedUsers().toList()

        assertThat(result[0]).isEqualTo(GetNonArchivedUsers.State.Loading)
        assertThat(result[1]).isEqualTo(GetNonArchivedUsers.State.Succeed(emptyList()))
    }

    @Test
    fun `given there is some users should send succeed with those users after loading`() = runTest {
        val users = UserFixtures.getDummyUserWithActiveness(2)
        coEvery { userRepository.getNonArchivedUsers() } returns flow { emit(users) }

        val result = getNonArchivedUsers().toList()

        assertThat(result[0]).isEqualTo(GetNonArchivedUsers.State.Loading)
        assertThat(result[1]).isEqualTo(GetNonArchivedUsers.State.Succeed(users))
    }
}