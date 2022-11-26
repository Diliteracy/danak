package org.danakapp.danak.feature.battery.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.battery.domain.model.BatteryStatus
import org.danakapp.danak.feature.battery.domain.repository.BatteryRepository
import javax.inject.Inject

class GetBatteryStatus @Inject constructor(
    private val logger: Logger,
    private val batteryRepository: BatteryRepository
) {
    operator fun invoke(batteryLevelPercentage: Int): Resource<BatteryStatus> {
        return try {
            Resource.Success(
                when {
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