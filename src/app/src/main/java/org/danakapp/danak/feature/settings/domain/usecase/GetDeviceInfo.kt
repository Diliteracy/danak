package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.model.DeviceInfo
import org.danakapp.danak.feature.settings.domain.repository.DeviceDataRepository
import javax.inject.Inject

/**
 * This is responsible for retrieving the info about device.
 */
class GetDeviceInfo @Inject constructor(
    private val logger: Logger,
    private val deviceDataRepository: DeviceDataRepository
) {
    /**
     * Retrieves the info about device.
     *
     * @return State object containing result of the operation.
     */
    operator fun invoke(): State {
        return try {
            State.Succeed(
                DeviceInfo(
                    deviceUniversalId = deviceDataRepository.getDeviceUniversalId(),
                    deviceInternalId = deviceDataRepository.getDeviceInternalId()
                )
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        data class Succeed(val deviceInfo: DeviceInfo) : State()
        data class Failed(val throwable: Throwable) : State()
    }
}