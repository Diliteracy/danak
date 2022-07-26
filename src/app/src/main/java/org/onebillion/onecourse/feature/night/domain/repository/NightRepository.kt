package org.onebillion.onecourse.feature.night.domain.repository

interface NightRepository {
    /**
     * Returns true if current device time is in night hours.
     *
     * @return
     */
    fun isCurrentTimeInNightHours(): Boolean
}