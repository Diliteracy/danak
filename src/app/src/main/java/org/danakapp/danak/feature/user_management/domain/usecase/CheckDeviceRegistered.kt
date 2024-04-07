package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import javax.inject.Inject

/**
 * This class represents an operation to check if device is already registered or not.
 */
class CheckDeviceRegistered @Inject constructor(
    private val logger: Logger,
    private val deviceDataRepository: DeviceDataRepository
) {

    /**
     * This method is used to check if device is already registered or not.
     *
     * @return A State object representing the result of the operation.
     *
     * @throws CancellationException if the operation is cancelled.
     * @throws Exception if an error occurs during the operation.
     */
    operator fun invoke(): State {
        return try {
            val deviceId = deviceDataRepository.getDeviceId()
            if (deviceDataRepository.isDeviceRegistered() && deviceId != null) {
                State.DeviceRegistered(deviceId)
            } else {
                State.DeviceNotRegistered
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Error(e.localizedMessage)
        }
    }

    sealed class State {
        data class DeviceRegistered(val deviceId: String) : State()
        object DeviceNotRegistered : State()
        data class Error(val errorMessage: String?) : State()
    }
}