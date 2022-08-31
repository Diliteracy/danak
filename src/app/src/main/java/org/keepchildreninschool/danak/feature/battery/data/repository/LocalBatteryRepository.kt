package org.keepchildreninschool.danak.feature.battery.data.repository

import org.keepchildreninschool.danak.feature.battery.domain.repository.BatteryRepository
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

class LocalBatteryRepository @Inject constructor() : BatteryRepository {
    override fun isBatteryLevelVeryLow(batteryLevel: Int) =
        batteryLevel <= ConfigManager.getInstance().lowBatteryLevel

    override fun isBatteryLevelEnough(batteryLevel: Int) =
        batteryLevel >= ConfigManager.getInstance().enoughBatteryLevel
}