package org.danakapp.danak.feature.about_us.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

/**
 * This class implements the AboutUsRepository interface and provides local data storage for the about us feature.
 */
class LocalAboutUsRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : AboutUsRepository {
    /**
     * Sets the value of the "shouldShowAboutUs" flag.
     *
     * @param shouldShow The new value of the "shouldShowAboutUs" flag.
     */
    override fun setShouldShowAboutUs(shouldShow: Boolean) =
        unitExtraDataManager.setShouldShowAboutUs(shouldShow)
}