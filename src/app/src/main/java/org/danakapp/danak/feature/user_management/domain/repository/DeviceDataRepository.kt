package org.danakapp.danak.feature.user_management.domain.repository

/**
 * An interface for accessing device data.
 */
interface DeviceDataRepository {
    /**
     * Returns whether the device is registered.
     */
    fun isDeviceRegistered(): Boolean

    /**
     * Registers the device on the server.
     *
     * @param deviceId The device ID.
     * @param deviceAndroidId The device Android ID.
     * @param deviceModel The device model.
     */
    suspend fun registerDeviceOnServer(
        deviceId: String,
        deviceAndroidId: String,
        deviceModel: String
    )

    /**
     * Sets the device as registered.
     *
     * @param deviceId The device ID.
     */
    fun setDeviceRegistered(deviceId: String)

    /**
     * Retrieves device id if it is set.
     *
     * @return device id if it is set, otherwise null.
     */
    fun getDeviceId(): String?

    /**
     * Retrieves device id from server.
     *
     * @param androidId the android id that device id will retrieved for.
     * @return device id saved on server or null nothing saved for given android id.
     */
    suspend fun getDeviceIdFromServer(androidId: String): String?

    /**
     * Retrieves device model.
     *
     * @return the device model.
     */
    fun getDeviceModel(): String
}