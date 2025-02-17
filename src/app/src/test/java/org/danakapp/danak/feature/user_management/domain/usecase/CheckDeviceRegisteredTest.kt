package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class CheckDeviceRegisteredTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var deviceDataRepository: DeviceDataRepository

    lateinit var checkDeviceRegistered: CheckDeviceRegistered

    @Before
    fun setUp() {
        checkDeviceRegistered = CheckDeviceRegistered(TestLogger(), deviceDataRepository)
    }

    @Test
    fun `given a device id returned from server should save it then return device registered`() =
        runTest {
            val serverUserId = "T123"
            coEvery { deviceDataRepository.getDeviceIdFromServer(any()) } returns serverUserId

            val result = checkDeviceRegistered("something")

            verify { deviceDataRepository.setDeviceRegistered(serverUserId) }
            assertThat(result).isEqualTo(CheckDeviceRegistered.State.DeviceRegistered(serverUserId))
        }

    @Test
    fun `given null returned from server for device id should return device not registered`() =
        runTest {
            coEvery { deviceDataRepository.getDeviceIdFromServer(any()) } returns null

            val result = checkDeviceRegistered("something")

            assertThat(result).isEqualTo(CheckDeviceRegistered.State.DeviceNotRegistered)
        }

    @Test
    fun `given device not found on server should return device not registered`() = runTest {
        coEvery {
            deviceDataRepository.getDeviceIdFromServer(any())
        } throws NetworkCallException(Exception(), "", responseCode = 404)

        val result = checkDeviceRegistered("something")

        assertThat(result).isEqualTo(CheckDeviceRegistered.State.DeviceNotRegistered)
    }
}