package org.onebillion.onecourse.feature.about_us.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.onebillion.onecourse.feature.about_us.domain.repository.AboutUsRepository
import javax.inject.Inject

class LocalAboutUsRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : AboutUsRepository {
    override fun getShouldShowAboutUs() = unitExtraDataManager.shouldShowAboutUs()

    override fun setShouldShowAboutUs(shouldShow: Boolean) =
        unitExtraDataManager.setShouldShowAboutUs(shouldShow)
}