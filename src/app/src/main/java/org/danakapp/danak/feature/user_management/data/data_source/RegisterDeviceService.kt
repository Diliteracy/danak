package org.danakapp.danak.feature.user_management.data.data_source

import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.RegisterDeviceDto
import retrofit2.http.Body
import retrofit2.http.POST

interface RegisterDeviceService {

    /**
     * Registers a device on the server.
     * This method is executed within a coroutine and suspends until a response is received.
     *
     * @param registerDeviceDto The device data to be registered.
     */
    @POST("/api/tablets")
    suspend fun registerDevice(@Body registerDeviceDto: RegisterDeviceDto)
}