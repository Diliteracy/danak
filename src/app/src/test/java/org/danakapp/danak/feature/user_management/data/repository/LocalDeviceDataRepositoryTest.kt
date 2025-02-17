package org.danakapp.danak.feature.user_management.data.repository

import com.google.common.truth.Truth.assertThat
import com.squareup.moshi.Moshi
import io.mockk.every
import io.mockk.impl.annotations.RelaxedMockK
import io.mockk.junit4.MockKRule
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.feature.user_management.data.data_source.RegisterDeviceService
import org.danakapp.danak.fixtures.ApiResponseFixtures
import org.danakapp.danak.util.Device
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class LocalDeviceDataRepositoryTest {
    @get:Rule(order = 1)
    val mockkRule = MockKRule(this)

    @RelaxedMockK
    lateinit var deviceExtraDataManager: DeviceExtraDataManager

    private lateinit var mockWebServer: MockWebServer
    private lateinit var registerDeviceService: RegisterDeviceService

    private lateinit var deviceDataRepository: LocalDeviceDataRepository

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()

        registerDeviceService = retrofit.create(RegisterDeviceService::class.java)

        deviceDataRepository = LocalDeviceDataRepository(
            deviceExtraDataManager, registerDeviceService
        )

        mockkObject(Device)
    }

    @Test
    fun `isDeviceRegistered given device identifier is null should return false`() = runTest {
        every { deviceExtraDataManager.deviceIdentifier } returns null

        val result = deviceDataRepository.isDeviceRegistered()

        assertThat(result).isFalse()
    }

    @Test
    fun `isDeviceRegistered given device identifier is not null should return true`() = runTest {
        every { deviceExtraDataManager.deviceIdentifier } returns "something"

        val result = deviceDataRepository.isDeviceRegistered()

        assertThat(result).isTrue()
    }

    @Test
    fun `registerDeviceOnServer given register fails should throw exception`() = runTest {
        val registerDeviceResponse = MockResponse().setResponseCode(400)
        mockWebServer.enqueue(registerDeviceResponse)

        val exception = try {
            deviceDataRepository.registerDeviceOnServer("a", "b", "c")
            null
        } catch (e: HttpException) {
            e
        }

        assertThat(exception).isNotNull()
        assertThat(exception!!.code()).isEqualTo(400)
    }

    @Test
    fun `getDeviceIdFromServer given retrieve info fails should throw exception`() = runTest {
        val retrieveDeviceInfoResponse = MockResponse().setResponseCode(400)
        mockWebServer.enqueue(retrieveDeviceInfoResponse)

        val exception = try {
            deviceDataRepository.getDeviceIdFromServer("something")
            null
        } catch (e: HttpException) {
            e
        }

        assertThat(exception).isNotNull()
        assertThat(exception!!.code()).isEqualTo(400)
    }

    @Test
    fun `getDeviceIdFromServer given retrieve info succeeds and device had id on server should return the id`() =
        runTest {
            val deviceIdentifier = "SomeId"
            val retrieveDeviceInfoResponse = MockResponse()
                .setResponseCode(200)
                .setBody(ApiResponseFixtures.getSuccessfulGetDeviceInfoByAndroidId(deviceIdentifier))
            mockWebServer.enqueue(retrieveDeviceInfoResponse)

            val result = deviceDataRepository.getDeviceIdFromServer("something")

            assertThat(result).isNotNull()
            assertThat(result).isEqualTo(deviceIdentifier)
        }

    @Test
    fun `getDeviceIdFromServer given retrieve info succeeds but device did not have id on server should return null`() =
        runTest {
            val retrieveDeviceInfoResponse = MockResponse()
                .setResponseCode(200)
                .setBody(ApiResponseFixtures.getSuccessfulGetDeviceInfoByAndroidId(null))
            mockWebServer.enqueue(retrieveDeviceInfoResponse)

            val result = deviceDataRepository.getDeviceIdFromServer("something")

            assertThat(result).isNull()
        }

    @Test
    fun `getDeviceModel given Build MANUFACTURER is null should return title cased model`() =
        runTest {
            val model = "mockModel"
            val titleCasedModel = "MockModel"
            every { Device.manufacturer } returns null
            every { Device.model } returns model

            val result = deviceDataRepository.getDeviceModel()

            assertThat(result).isEqualTo(titleCasedModel)
        }

    @Test
    fun `getDeviceModel given Build MODEL is null should return title cased manufacturer`() =
        runTest {
            val manufacturer = "mockManufacturer"
            val titleCasedManufacturer = "MockManufacturer"
            every { Device.manufacturer } returns manufacturer
            every { Device.model } returns null

            val result = deviceDataRepository.getDeviceModel()

            assertThat(result).isEqualTo(titleCasedManufacturer)
        }

    @Test
    fun `getDeviceModel given Build MODEL and Build MANUFACTURER are not null and model starts with manufacturer should return model`() =
        runTest {
            val manufacturer = "mockManufacturer"
            val model = "mockManufacturer mockModel"
            val titleCasedModel = "MockManufacturer mockModel"
            every { Device.manufacturer } returns manufacturer
            every { Device.model } returns model

            val result = deviceDataRepository.getDeviceModel()

            assertThat(result).isEqualTo(titleCasedModel)
        }

    @Test
    fun `getDeviceModel given Build MODEL and Build MANUFACTURER are not null and model does not start with manufacturer should return manufacturer model`() =
        runTest {
            val manufacturer = "mockManufacturer"
            val model = "mockModel"
            val titleCasedManufacturer = "MockManufacturer"
            val titleCasedModel = "MockModel"
            every { Device.manufacturer } returns manufacturer
            every { Device.model } returns model

            val result = deviceDataRepository.getDeviceModel()

            assertThat(result).isEqualTo("$titleCasedManufacturer $titleCasedModel")
        }

    @After
    fun tearDown() {
        mockWebServer.shutdown()

        unmockkObject(Device)
    }
}