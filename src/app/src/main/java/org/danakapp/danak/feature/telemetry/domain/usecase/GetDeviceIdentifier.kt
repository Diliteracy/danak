package org.danakapp.danak.feature.telemetry.domain.usecase

import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.telemetry.domain.repository.DeviceDataRepository
import javax.inject.Inject

/**
 * The GetDeviceIdentifier class is responsible for retrieving device identifier if it's set.
 */
class GetDeviceIdentifier @Inject constructor(
    private val logger: Logger,
    private val deviceDataRepository: DeviceDataRepository
) {

    /**
     * This function is invoked to get device identifier.
     *
     * @return State of the operation.
     */
    operator fun invoke(): State {
        return try {
            State.Succeed(deviceDataRepository.getDeviceIdentifier())
        } catch (e: Exception) {
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val deviceIdentifier: String?) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}