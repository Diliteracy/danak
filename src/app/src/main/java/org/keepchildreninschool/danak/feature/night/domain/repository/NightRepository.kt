package org.keepchildreninschool.danak.feature.night.domain.repository

interface NightRepository {
    /**
     * Returns true if current device time is in night hours.
     *
     * @return
     */
    fun isCurrentTimeInNightHours(): Boolean
}