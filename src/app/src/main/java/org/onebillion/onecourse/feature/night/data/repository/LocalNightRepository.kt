package org.onebillion.onecourse.feature.night.data.repository

import org.keepchildreninschool.core.date.DayHelper
import org.onebillion.onecourse.feature.night.domain.repository.NightRepository
import org.onebillion.utils.ConfigManager
import javax.inject.Inject

class LocalNightRepository @Inject constructor() : NightRepository {
    override fun isCurrentTimeInNightHours(): Boolean {
        val nightModeStartHour = ConfigManager.getInstance().nightModeStartHour
        val nightModeEndHour = ConfigManager.getInstance().nightModeEndHour
        return DayHelper.isCurrentTimeBetweenDisallowHours(
            nightModeStartHour, nightModeEndHour
        )
    }
}