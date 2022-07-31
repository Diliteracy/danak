package org.onebillion.onecourse.feature.battery.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.battery.domain.model.BatteryStatus
import org.onebillion.onecourse.feature.battery.domain.repository.BatteryRepository
import javax.annotation.meta.When
import javax.inject.Inject

class GetBatteryStatus @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_battery_level))
        }
    }
}