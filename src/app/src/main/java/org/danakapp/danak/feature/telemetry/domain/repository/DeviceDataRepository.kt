package org.danakapp.danak.feature.telemetry.domain.repository

interface DeviceDataRepository {
    /**
     * Retrieves device identifier if it exists.
     *
     * @return the device identifier if it exists, null otherwise.
     */
    fun getDeviceIdentifier(): String?
}