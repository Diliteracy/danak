package org.danakapp.danak.feature.battery.domain.repository

interface BatteryRepository {
    /**
     * Returns true if battery is low.
     *
     * @param batteryLevel
     * @return true if battery is low other wise it return false
     */
    fun isBatteryLevelVeryLow(batteryLevel: Int): Boolean

    /**
     * Returns true if battery is enough.
     *
     * @param batteryLevel
     * @return true if battery is enough otherwise false
     */
    fun isBatteryLevelEnough(batteryLevel: Int): Boolean
}