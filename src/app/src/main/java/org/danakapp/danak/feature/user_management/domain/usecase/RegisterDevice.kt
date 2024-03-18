package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import org.danakapp.danak.util.getDeviceName
import javax.inject.Inject

/**
 * This class represents an operation to register device.
 */
class RegisterDevice @Inject constructor(
    private val logger: Logger,
    private val deviceDataRepository: DeviceDataRepository
) {

    /**
     * This method is used to register device.
     *
     * @param deviceId The device id to be registered.
     * @param deviceAndroidId The device android id.
     * @return A State object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    suspend operator fun invoke(deviceId: String, deviceAndroidId: String): State {
        return try {
            deviceDataRepository.registerDeviceOnServer(
                deviceId = deviceId,
                deviceAndroidId = deviceAndroidId,
                deviceModel = getDeviceName()
            )
            deviceDataRepository.setDeviceRegistered(deviceId)
            State.DeviceRegistered
        } catch (e: NetworkCallException) {
            logger.putEnvironmentValue("Request", e.requestDetails)
            e.responseCode?.let { logger.putEnvironmentValue("Response Code", it.toString()) }
            e.responseMessage?.let { logger.putEnvironmentValue("Response Message", it) }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e.localizedMessage)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e.localizedMessage)
        }
    }

    sealed class State {
        object DeviceRegistered : State()
        data class Error(val errorMessage: String?) : State()
    }
}