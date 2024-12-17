package org.danakapp.danak.feature.settings.domain.repository

/**
 * An interface for accessing device data.
 */
interface DeviceDataRepository {
    /**
     * Retrieves device universal identifier if it exists.
     *
     * @return the device universal identifier if it exists, null otherwise.
     */
    fun getDeviceUniversalId(): String?

    /**
     * Retrieves device internal identifier if it exists.
     *
     * @return the device internal identifier if it exists, null otherwise.
     */
    fun getDeviceInternalId(): String?
}