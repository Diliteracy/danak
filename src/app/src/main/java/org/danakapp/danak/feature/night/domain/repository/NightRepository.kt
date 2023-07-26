package org.danakapp.danak.feature.night.domain.repository

interface NightRepository {
    /**
     * Returns true if current device time is in night hours.
     *
     * @return true if current time is in night , false otherwise
     */
    fun isCurrentTimeInNightHours(): Boolean
}