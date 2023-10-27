package org.danakapp.danak.feature.battery.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.battery.domain.model.BatteryStatus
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
     * @return a Resource object containing the BatteryStatus of the device.
     *         Resource.Success(BatteryStatus.VERY_LOW) if the battery level is very low.
     *         Resource.Success(BatteryStatus.ENOUGH) if the battery level is enough.
     *         Resource.Success(BatteryStatus.LOW) if the battery level is low.
     *         Resource.Error(StringResource(R.string.error_check_battery_level)) if an error occurred while getting the battery level.
     *
     * @throws CancellationException if the coroutine is cancelled.
     */
    operator fun invoke(batteryLevelPercentage: Int, isCharging: Boolean): Resource<BatteryStatus> {
        return try {
            Resource.Success(
                when {
                    batteryRepository.isBatteryCharging(batteryLevelPercentage,isCharging) ->
                        BatteryStatus.CHARGING

                    batteryRepository.isBatteryLevelVeryLow(batteryLevelPercentage) ->
                        BatteryStatus.VERY_LOW

                    batteryRepository.isBatteryLevelEnough(batteryLevelPercentage) ->
                        BatteryStatus.ENOUGH

                    else ->
                        BatteryStatus.LOW
                }
            )
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_battery_level))
        }
    }
}