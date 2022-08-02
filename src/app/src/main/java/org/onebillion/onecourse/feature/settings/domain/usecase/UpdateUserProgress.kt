package org.onebillion.onecourse.feature.settings.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.night.domain.repository.NightRepository
import org.onebillion.onecourse.feature.play_zone.domain.model.*
import org.onebillion.onecourse.feature.play_zone.domain.repository.PlayZoneRepository
import org.onebillion.onecourse.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class UpdateUserProgress @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(progress: Int, userId: Long, activeListId: Long): Resource<Unit?> {
        return try {
            settingsRepository.clearUserProgress(userId, activeListId)
            if (progress != 0) {
                settingsRepository.setUserProgress(userId, activeListId, progress)
            }
            Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_update_user_progress))
        }
    }
}