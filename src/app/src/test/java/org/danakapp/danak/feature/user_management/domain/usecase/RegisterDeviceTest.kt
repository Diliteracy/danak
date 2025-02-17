package org.danakapp.danak.feature.user_management.domain.usecase

import com.google.common.truth.Truth.assertThat
import io.mockk.coEvery
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import org.danakapp.danak.util.TestLogger
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegisterDeviceTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var deviceDataRepository: DeviceDataRepository

    lateinit var registerDevice: RegisterDevice

    @Before
    fun setUp() {
        registerDevice = RegisterDevice(TestLogger(), deviceDataRepository)
    }

    @Test
    fun `given register device on server succeeds should save device registered before return device registered`() =
        runTest {
            val deviceId = "someId"

            val result = registerDevice(deviceId, "something")

            verify { deviceDataRepository.setDeviceRegistered(deviceId) }
            assertThat(result).isEqualTo(RegisterDevice.State.DeviceRegistered)
        }

    @Test
    fun `given register device on server fails should return error without save device registered`() =
        runTest {
            val deviceId = "someId"
            coEvery {
                deviceDataRepository.registerDeviceOnServer(
                    any(),
                    any(),
                    any()
                )
            } throws Exception()

            val result = registerDevice(deviceId, "something")

            verify(exactly = 0) { deviceDataRepository.setDeviceRegistered(deviceId) }
            assertThat(result).isInstanceOf(RegisterDevice.State.Error::class.java)
        }
}