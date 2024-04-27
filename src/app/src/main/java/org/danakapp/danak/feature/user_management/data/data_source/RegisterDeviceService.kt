package org.danakapp.danak.feature.user_management.data.data_source

import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.DeviceInfoDto
import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.RegisterDeviceDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface RegisterDeviceService {

    /**
     * Registers a device on the server.
     * This method is executed within a coroutine and suspends until a response is received.
     *
     * @param registerDeviceDto The device data to be registered.
     */
    @POST("/api/tablets")
    suspend fun registerDevice(@Body registerDeviceDto: RegisterDeviceDto)

    /**
     * Retrieves device info from server.
     *
     * @param androidId which device's info to be retrieved.
     */
    @GET("/api/tablet-by-android-id")
    suspend fun retrieveDeviceInfo(@Query("androidId") androidId: String): DeviceInfoDto
}