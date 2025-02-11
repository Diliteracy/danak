package org.danakapp.danak.feature.user_management.data.repository

import com.google.common.truth.Truth.assertThat
import com.squareup.moshi.Moshi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.dao.UserActivityDAO
import org.danakapp.danak.core.database.dao.UserDAO
import org.danakapp.danak.feature.user_management.data.data_source.RecoveryUserService
import org.danakapp.danak.fixtures.ApiResponseFixtures
import org.danakapp.danak.fixtures.UserFixtures
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class LocalUserRepositoryTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var userDAO: UserDAO

    @RelaxedMockK
    lateinit var userActivityDAO: UserActivityDAO

    @RelaxedMockK
    lateinit var unitListDAO: UnitListDAO

    @RelaxedMockK
    lateinit var listDAO: ListDAO

    @RelaxedMockK
    lateinit var unitExtraDataManager: UnitExtraDataManager

    private lateinit var mockWebServer: MockWebServer
    private lateinit var recoveryUserService: RecoveryUserService

    private lateinit var userRepository: LocalUserRepository

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()

        recoveryUserService = retrofit.create(RecoveryUserService::class.java)

        userRepository = LocalUserRepository(
            recoveryUserService,
            userDAO,
            userActivityDAO,
            unitListDAO,
            listDAO,
            unitExtraDataManager
        )
    }

    @Test
    fun `getActiveUser given current user id is -1 should return null`() = runTest {
        every { unitExtraDataManager.getCurrentUser() } returns -1L

        val result = userRepository.getActiveUser()

        assertThat(result).isNull()
    }

    @Test
    fun `getActiveUser given current user id is not -1 but dao returns null should return null`() =
        runTest {
            val userId = 1L
            every { unitExtraDataManager.getCurrentUser() } returns userId
            coEvery { userDAO.getUser(userId) } returns null

            val result = userRepository.getActiveUser()

            assertThat(result).isNull()
        }

    @Test
    fun `getActiveUser given current user id is not -1 and dao returns a user entity should return that user`() =
        runTest {
            val userId = 123L
            val userEntity = UserFixtures.getDummyUserEntity(userId)
            every { unitExtraDataManager.getCurrentUser() } returns userId
            coEvery { userDAO.getUser(userId) } returns userEntity

            val result = userRepository.getActiveUser()

            assertThat(result).isNotNull()
            assertThat(result!!.id).isEqualTo(userId)
            assertThat(result.firstName).isEqualTo(userEntity.firstName)
            assertThat(result.lastName).isEqualTo(userEntity.lastName)
            assertThat(result.isArchived).isEqualTo(userEntity.isArchived)
            assertThat(result.universalId).isEqualTo(userEntity.universalId)
        }

    @Test
    fun `getNonArchivedUsers given there is no users should return a flow that emits empty list`() =
        runTest {
            every { unitExtraDataManager.getCurrentUserAsFlow() } returns flow { emit(-1L) }
            every { userDAO.getNonArchivedUsers() } returns flow { emit(emptyList()) }

            val result = userRepository.getNonArchivedUsers().first()

            assertThat(result).isEmpty()
        }

    @Test
    fun `getNonArchivedUsers given there are some users and non are current user should return a flow that emits list of users with no one set as active`() =
        runTest {
            val numberOfUsers = 10
            every { unitExtraDataManager.getCurrentUserAsFlow() } returns flow { emit(-1L) }
            every { userDAO.getNonArchivedUsers() } returns flow {
                emit(
                    UserFixtures.getDummyUserEntities(
                        numberOfUsers
                    )
                )
            }

            val result = userRepository.getNonArchivedUsers().first()

            assertThat(result).hasSize(numberOfUsers)
            assertThat(result).containsNoneIn(result.filter { it.isActive })
        }

    @Test
    fun `getNonArchivedUsers given there are some users and one is current user should return a flow that emits list of users with correct one set as active`() =
        runTest {
            val currentUserId = 2L
            val numberOfUsers = 10
            every { unitExtraDataManager.getCurrentUserAsFlow() } returns flow { emit(currentUserId) }
            every { userDAO.getNonArchivedUsers() } returns flow {
                emit(
                    UserFixtures.getDummyUserEntities(
                        numberOfUsers
                    )
                )
            }

            val result = userRepository.getNonArchivedUsers().first()

            assertThat(result).hasSize(numberOfUsers)
            val activeUsers = result.filter { it.isActive }
            assertThat(activeUsers).hasSize(1)
            assertThat(activeUsers.first().user.id).isEqualTo(currentUserId)
        }

    @Test
    fun `getUserByName given dao return null for desired user name should return null`() = runTest {
        val firstName = "dummyF1"
        val lastName = "dummyL1"
        coEvery { userDAO.getUserName(firstName, lastName) } returns null

        val result = userRepository.getUserByName(firstName, lastName)

        assertThat(result).isNull()
    }

    @Test
    fun `getUserByName given dao return an user entity for desired name should return the correct user`() =
        runTest {
            val userEntity = UserFixtures.getDummyUserEntity()
            coEvery {
                userDAO.getUserName(
                    userEntity.firstName,
                    userEntity.lastName
                )
            } returns userEntity

            val result = userRepository.getUserByName(userEntity.firstName, userEntity.lastName)

            assertThat(result).isNotNull()
            assertThat(result!!.id).isEqualTo(userEntity.id)
            assertThat(result.firstName).isEqualTo(userEntity.firstName)
            assertThat(result.lastName).isEqualTo(userEntity.lastName)
            assertThat(result.isArchived).isEqualTo(userEntity.isArchived)
            assertThat(result.universalId).isEqualTo(userEntity.universalId)
        }

    @Test
    fun `getUserById given dao return null for desired user id should return null`() = runTest {
        val userId = 1L
        coEvery { userDAO.getUser(userId) } returns null

        val result = userRepository.getUserById(userId)

        assertThat(result).isNull()
    }

    @Test
    fun `getUserById given dao return an user entity for desired id should return the correct user`() =
        runTest {
            val userEntity = UserFixtures.getDummyUserEntity()
            coEvery { userDAO.getUser(userEntity.id) } returns userEntity

            val result = userRepository.getUserById(userEntity.id)

            assertThat(result).isNotNull()
            assertThat(result!!.id).isEqualTo(userEntity.id)
            assertThat(result.firstName).isEqualTo(userEntity.firstName)
            assertThat(result.lastName).isEqualTo(userEntity.lastName)
            assertThat(result.isArchived).isEqualTo(userEntity.isArchived)
            assertThat(result.universalId).isEqualTo(userEntity.universalId)
        }

    @Test
    fun `getUserByUniversalId given dao return null for desired user universal id should return null`() =
        runTest {
            val userUniversalId = 1L
            coEvery { userDAO.getUserByUniversalId(userUniversalId) } returns null

            val result = userRepository.getUserByUniversalId(userUniversalId)

            assertThat(result).isNull()
        }

    @Test
    fun `getUserByUniversalId given dao return an user entity for desired universal id should return the correct user`() =
        runTest {
            val userEntity = UserFixtures.getDummyUserEntity()
            coEvery { userDAO.getUserByUniversalId(userEntity.universalId) } returns userEntity

            val result = userRepository.getUserByUniversalId(userEntity.universalId)

            assertThat(result).isNotNull()
            assertThat(result!!.id).isEqualTo(userEntity.id)
            assertThat(result.firstName).isEqualTo(userEntity.firstName)
            assertThat(result.lastName).isEqualTo(userEntity.lastName)
            assertThat(result.isArchived).isEqualTo(userEntity.isArchived)
            assertThat(result.universalId).isEqualTo(userEntity.universalId)
        }

    @Test
    fun `isUserExists given dao return null should return false`() = runTest {
        val firstName = "dummyF1"
        val lastName = "dummyL1"
        coEvery { userDAO.isUserExists(firstName, lastName) } returns null

        val result = userRepository.isUserExist(firstName, lastName)

        assertThat(result).isFalse()
    }

    @Test
    fun `isUserExists given dao return false should return false`() = runTest {
        val firstName = "dummyF1"
        val lastName = "dummyL1"
        coEvery { userDAO.isUserExists(firstName, lastName) } returns false

        val result = userRepository.isUserExist(firstName, lastName)

        assertThat(result).isFalse()
    }

    @Test
    fun `isUserExists given dao return true should return true`() = runTest {
        val firstName = "dummyF1"
        val lastName = "dummyL1"
        coEvery { userDAO.isUserExists(firstName, lastName) } returns true

        val result = userRepository.isUserExist(firstName, lastName)

        assertThat(result).isTrue()
    }

    @Test
    fun `updateUser given dao return null for desired id should not call update on dao`() =
        runTest {
            val userId = 1L
            val firstName = "dummyF1"
            val lastName = "dummyL1"
            coEvery { userDAO.getUser(userId) } returns null

            userRepository.updateUser(userId, firstName, lastName)

            coVerify(exactly = 0) { userDAO.updateUser(any()) }
        }

    @Test
    fun `updateUser given dao return an user entity for desired id should call update on dao with desired name`() =
        runTest {
            val userId = 21L
            val firstName = "updatedDummyF1"
            val lastName = "updatedDummyL1"
            val userEntity = UserFixtures.getDummyUserEntity(userId)
            coEvery { userDAO.getUser(userId) } returns userEntity

            userRepository.updateUser(userId, firstName, lastName)

            assertThat(userEntity.firstName).isEqualTo(firstName)
            assertThat(userEntity.lastName).isEqualTo(lastName)
            coVerify { userDAO.updateUser(userEntity) }
        }

    @Test
    fun `createUser given desired user name should call create user on dao and return user id`() =
        runTest {
            val userId = 1L
            val firstName = "dummyF1"
            val lastName = "dummyL1"
            coEvery { userDAO.createUser(any()) } returns userId

            val result = userRepository.createUser(firstName, lastName)

            assertThat(result).isEqualTo(userId)
        }

    @Test
    fun `recoverUserFromServer given authentication fails should throw exception`() = runTest {
        val authenticationResponse = MockResponse().setResponseCode(401)
        mockWebServer.enqueue(authenticationResponse)

        val exception = try {
            userRepository.recoverUserFromServer("something", "something")
            null
        } catch (e: HttpException) {
            e
        }

        assertThat(exception).isNotNull()
        assertThat(exception!!.code()).isEqualTo(401)
    }

    @Test
    fun `recoverUserFromServer given recovery phrase is invalid should throw exception`() =
        runTest {
            val authenticationResponse = MockResponse()
                .setResponseCode(200)
                .setBody(ApiResponseFixtures.getSuccessfulAuthenticateResponseBody())
            mockWebServer.enqueue(authenticationResponse)
            val recoveryResponse = MockResponse().setResponseCode(404)
            mockWebServer.enqueue(recoveryResponse)

            val exception = try {
                userRepository.recoverUserFromServer("something", "something")
                null
            } catch (e: HttpException) {
                e
            }

            assertThat(exception).isNotNull()
            assertThat(exception!!.code()).isEqualTo(404)
        }

    @Test
    fun `recoverUserFromServer given recovery phrase is valid should return user with activity`() =
        runTest {
            val authenticationResponse = MockResponse()
                .setResponseCode(200)
                .setBody(ApiResponseFixtures.getSuccessfulAuthenticateResponseBody())
            mockWebServer.enqueue(authenticationResponse)
            val recoveryResponse = MockResponse()
                .setResponseCode(200)
                .setBody(ApiResponseFixtures.getSuccessfulRecoverUserResponseBody())
            mockWebServer.enqueue(recoveryResponse)

            val result = userRepository.recoverUserFromServer("something", "something")

            assertThat(result).isNotNull()
            assertThat(result.activities).isNotEmpty()
        }

    @Test
    fun `setUserUniversalId given dao return null for desired user id should throw exception`() =
        runTest {
            val userId = 1L
            val userUniversalId = 123L
            coEvery { userDAO.getUser(userId) } returns null

            val exception = try {
                userRepository.setUserUniversalId(userId, userUniversalId)
                null
            } catch (e: NullPointerException) {
                e
            }

            coVerify(exactly = 0) { userDAO.updateUser(any()) }
            assertThat(exception).isNotNull()
        }

    @Test
    fun `setUserUniversalId given dao return an user entity for desired user id should call update on dao with desired universal id`() =
        runTest {
            val userId = 21L
            val userUniversalId = 123L
            val userEntity = UserFixtures.getDummyUserEntity(userId)
            coEvery { userDAO.getUser(userId) } returns userEntity

            userRepository.setUserUniversalId(userId, userUniversalId)

            assertThat(userEntity.universalId).isEqualTo(userUniversalId)
            coVerify { userDAO.updateUser(userEntity) }
        }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }
}