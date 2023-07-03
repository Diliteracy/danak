package org.danakapp.danak.feature.battery.data.repository

import org.danakapp.danak.feature.battery.domain.repository.BatteryRepository
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

/**
 * This class is responsible for managing the battery level of the device locally.
 * It implements the BatteryRepository interface.
 *
 * @author [Your Name]
 * @version 1.0
 */
class LocalBatteryRepository @Inject constructor() : BatteryRepository {

    /**
     * Determines if the device's battery level is very low.
     *
     * @param batteryLevel the current battery level of the device.
     * @return true if the battery level is very low, false otherwise.
     */
    override fun isBatteryLevelVeryLow(batteryLevel: Int) =
        batteryLevel <= ConfigManager.getInstance().lowBatteryLevel

    /**
     * Determines if the device's battery level is enough.
     *
     * @param batteryLevel the current battery level of the device.
     * @return true if the battery level is enough, false otherwise.
     */
    override fun isBatteryLevelEnough(batteryLevel: Int) =
        batteryLevel >= ConfigManager.getInstance().enoughBatteryLevel
}