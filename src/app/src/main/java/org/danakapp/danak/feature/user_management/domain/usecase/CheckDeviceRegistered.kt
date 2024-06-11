package org.danakapp.danak.feature.user_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.core.logger.NetworkCallException
import org.danakapp.danak.feature.user_management.domain.repository.DeviceDataRepository
import retrofit2.HttpException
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
    suspend operator fun invoke(androidId: String): State {
        return try {
            val deviceId = deviceDataRepository.getDeviceIdFromServer(androidId)
            if (deviceId != null) {
                // save device id saved on server on device
                deviceDataRepository.setDeviceRegistered(deviceId)

                State.DeviceRegistered(deviceId)
            } else {
                State.DeviceNotRegistered
            }
        } catch (e: HttpException) {
            if (e.code() == 404) {
                // device not found on server
                State.DeviceNotRegistered
            } else {
                logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
                State.Error(e.localizedMessage)
            }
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
        data class DeviceRegistered(val deviceId: String) : State()
        object DeviceNotRegistered : State()
        data class Error(val errorMessage: String?) : State()
    }
}