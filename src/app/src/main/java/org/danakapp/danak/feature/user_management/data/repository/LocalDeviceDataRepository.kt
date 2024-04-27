package org.danakapp.danak.feature.user_management.data.repository

import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.user_management.data.data_source.RegisterDeviceService
import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.RegisterDeviceDto
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import javax.inject.Inject

/**
 * A local implementation of the `DeviceDataRepository` interface.
 *
 * This class uses the `DeviceExtraDataManager` to read and write device data from the local device.
 */
class LocalDeviceDataRepository @Inject constructor(
    private val deviceExtraDataManager: DeviceExtraDataManager,
    @Api private val registerDeviceService: RegisterDeviceService
) : DeviceDataRepository {
    /**
     * Returns whether the device is registered.
     *
     * @see DeviceDataRepository.isDeviceRegistered
     */
    override fun isDeviceRegistered(): Boolean {
        return deviceExtraDataManager.deviceIdentifier != null
    }

    /**
     * Registers the device on the server.
     *
     * @see DeviceDataRepository.registerDeviceOnServer
     */
    override suspend fun registerDeviceOnServer(
        deviceId: String,
        deviceAndroidId: String,
        deviceModel: String
    ) {
        registerDeviceService.registerDevice(
            RegisterDeviceDto(
                androidId = deviceAndroidId,
                deviceId = deviceId,
                deviceModel = deviceModel
            )
        )
    }

    /**
     * Sets the device as registered.
     *
     * @see DeviceDataRepository.setDeviceRegistered
     */
    override fun setDeviceRegistered(deviceId: String) {
        deviceExtraDataManager.deviceIdentifier = deviceId
    }

    /**
     * Retrieves device id if it is set.
     *
     * @return device id if it is set, otherwise null.
     */
    override fun getDeviceId(): String? {
        return deviceExtraDataManager.deviceIdentifier
    }

    /**
     * Retrieves device id from server.
     *
     * @param androidId the android id that device id will retrieved for.
     * @return device id saved on server or null nothing saved for given android id.
     */
    override suspend fun getDeviceIdFromServer(androidId: String): String? {
        return registerDeviceService.retrieveDeviceInfo(androidId).deviceIdentifier
    }
}