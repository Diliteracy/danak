package org.danakapp.danak.feature.battery.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.battery.domain.repository.BatteryRepository
import javax.inject.Inject

/**
 * This class is responsible for getting the battery status of the device.
 * It uses the BatteryRepository interface to determine the battery level of the device.
 *
 * @param logger the logger used to report errors.
 * @param batteryRepository the repository used to get the battery level of the device.
 *
 */
class GetBatteryStatus @Inject constructor(
    private val logger: Logger,
    private val batteryRepository: BatteryRepository
) {

    /**
     * This method is used to get the battery status of the device.
     *
     * @param batteryLevelPercentage the current battery level of the device in percentage.
     *
     * @return State object containing the Battery Status of the device.
     */
    operator fun invoke(batteryLevelPercentage: Int): State {
        return try {
            when {
                batteryRepository.isBatteryLevelVeryLow(batteryLevelPercentage) ->
                    State.VeryLow

                batteryRepository.isBatteryLevelEnough(batteryLevelPercentage) ->
                    State.Enough

                else ->
                    State.Low
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object VeryLow : State()
        object Enough : State()
        object Low : State()
        data class Failed(val throwable: Throwable) : State()
    }
}