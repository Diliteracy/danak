package org.danakapp.danak.feature.settings.data.repository

import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.feature.settings.domain.repository.DeviceDataRepository
import javax.inject.Inject

class LocalDeviceDataRepository @Inject constructor(
    private val deviceExtraDataManager: DeviceExtraDataManager
) : DeviceDataRepository {
    override fun getDeviceUniversalId(): String? {
        return deviceExtraDataManager.deviceUniversalId.let {
            if (it == -1L) {
                null
            } else {
                it.toString()
            }
        }
    }

    override fun getDeviceInternalId(): String? {
        return deviceExtraDataManager.deviceIdentifier
    }
}