package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.time.DayHelper
import org.danakapp.danak.feature.startup.domain.repository.NightRepository
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

/**
 * This class represents a repository for local night data.
 *
 * It implements the [NightRepository] interface and provides a method for checking if the current time is within the night hours.
 *
 * @see NightRepository
 */
class LocalNightRepository @Inject constructor() : NightRepository {

    /**
     * Checks if the current time is within the night hours.
     *
     * This method retrieves the start and end hours of the night mode from the [ConfigManager] class.
     * It then calls the [DayHelper.isCurrentTimeBetweenDisallowHours] method to determine if the current time falls within the night hours.
     *
     * @return true if the current time is within the night hours, false otherwise.
     * @see ConfigManager
     * @see DayHelper.isCurrentTimeBetweenDisallowHours
     */
    override fun isCurrentTimeInNightHours(): Boolean {
        val nightModeStartHour = ConfigManager.getInstance().nightModeStartHour
        val nightModeEndHour = ConfigManager.getInstance().nightModeEndHour
        return DayHelper.isCurrentTimeBetweenDisallowHours(
            nightModeStartHour, nightModeEndHour
        )
    }
}