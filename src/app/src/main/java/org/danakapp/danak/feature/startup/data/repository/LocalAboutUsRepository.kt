package org.danakapp.danak.feature.startup.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.startup.domain.repository.AboutUsRepository
import javax.inject.Inject

/**
 * This class implements the AboutUsRepository interface and provides local data storage for the about us feature.
 */
class LocalAboutUsRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : AboutUsRepository {

    /**
     * Gets the current value of the "shouldShowAboutUs" flag.
     *
     * @return true if the "shouldShowAboutUs" flag is set, false otherwise.
     */
    override fun getShouldShowAboutUs() = unitExtraDataManager.shouldShowAboutUs()
}