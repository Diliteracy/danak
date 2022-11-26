package org.danakapp.danak.feature.about_us.data.repository

import org.danakapp.danak.core.cache.UnitExtraDataManager
import org.danakapp.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

class LocalAboutUsRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : AboutUsRepository {
    override fun getShouldShowAboutUs() = unitExtraDataManager.shouldShowAboutUs()

    override fun setShouldShowAboutUs(shouldShow: Boolean) =
        unitExtraDataManager.setShouldShowAboutUs(shouldShow)
}