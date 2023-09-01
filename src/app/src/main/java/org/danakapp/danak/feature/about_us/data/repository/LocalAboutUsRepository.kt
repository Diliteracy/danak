package org.danakapp.danak.feature.about_us.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

/**
 * This class implements the AboutUsRepository interface and provides local data storage for the about us feature.
 *
 * <p>
 * This class uses the UnitExtraDataManager to store and retrieve the "shouldShowAboutUs" flag.
 * </p>
 *
 * <p>
 * This class is intended to be used as a dependency injection target, and should be injected wherever the AboutUsRepository is needed.
 * </p>
 *
 * @see AboutUsRepository
 * @see UnitExtraDataManager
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

    /**
     * Sets the value of the "shouldShowAboutUs" flag.
     *
     * @param shouldShow The new value of the "shouldShowAboutUs" flag.
     */
    override fun setShouldShowAboutUs(shouldShow: Boolean) =
        unitExtraDataManager.setShouldShowAboutUs(shouldShow)
}