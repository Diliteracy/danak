package org.keepchildreninschool.danak.feature.about_us.data.repository

import org.keepchildreninschool.danak.core.cache.UnitExtraDataManager
import org.keepchildreninschool.danak.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

class LocalAboutUsRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : AboutUsRepository {
    override fun getShouldShowAboutUs() = unitExtraDataManager.shouldShowAboutUs()

    override fun setShouldShowAboutUs(shouldShow: Boolean) =
        unitExtraDataManager.setShouldShowAboutUs(shouldShow)
}