package org.danakapp.danak.feature.telemetry.data.repository

import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.feature.telemetry.domain.repository.DeviceDataRepository
import javax.inject.Inject

class LocalDeviceDataRepository @Inject constructor(
    private val deviceExtraDataManager: DeviceExtraDataManager
) : DeviceDataRepository {
    /**
     * Retrieves device identifier if it exists.
     *
     * @return the device identifier if it exists, null otherwise.
     */
    override fun getDeviceIdentifier(): String? {
        return deviceExtraDataManager.deviceIdentifier
    }
}