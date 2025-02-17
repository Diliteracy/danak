package org.danakapp.danak.feature.user_management.data.repository

import org.danakapp.danak.core.cache.DeviceExtraDataManager
import org.danakapp.danak.di.qualifiers.Api
import org.danakapp.danak.feature.user_management.data.data_source.RegisterDeviceService
import org.danakapp.danak.feature.user_management.data.data_source.remote.dto.RegisterDeviceDto
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import org.danakapp.danak.util.Device
import java.util.Locale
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
    override fun isDeviceRegistered(): Boolean {
        return deviceExtraDataManager.deviceIdentifier != null
    }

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

    override fun setDeviceRegistered(deviceId: String) {
        deviceExtraDataManager.deviceIdentifier = deviceId
    }

    override fun getDeviceId(): String? {
        return deviceExtraDataManager.deviceIdentifier
    }

    override suspend fun getDeviceIdFromServer(androidId: String): String? {
        return registerDeviceService.retrieveDeviceInfo(androidId).deviceIdentifier
    }

    override fun getDeviceModel(): String {
        val manufacturer = Device.manufacturer.orEmpty().replaceFirstChar {
            it.titlecase(Locale.getDefault())
        }
        val model = Device.model.orEmpty().replaceFirstChar {
            it.titlecase(Locale.getDefault())
        }

        return when {
            manufacturer.isEmpty() -> model
            model.isEmpty() -> manufacturer
            model.lowercase(Locale.getDefault())
                .startsWith(manufacturer.lowercase(Locale.getDefault())) -> model

            else -> "$manufacturer $model"
        }
    }
}