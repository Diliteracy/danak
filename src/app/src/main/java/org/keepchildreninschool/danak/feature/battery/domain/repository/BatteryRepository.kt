package org.keepchildreninschool.danak.feature.battery.domain.repository

interface BatteryRepository {
    /**
     * Returns true if battery is low.
     *
     * @param batteryLevel
     * @return
     */
    fun isBatteryLevelVeryLow(batteryLevel: Int): Boolean

    /**
     * Returns true if battery is enough.
     *
     * @param batteryLevel
     * @return
     */
    fun isBatteryLevelEnough(batteryLevel: Int): Boolean
}