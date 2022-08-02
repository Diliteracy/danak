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

class ValidateProgressPassword @Inject constructor(
    private val settingsRepository: SettingsRepository
) {
    suspend operator fun invoke(password: String, activeListId: Long): Resource<Unit?> {
        return try {
            val unitsCount = settingsRepository.getUnitsCount(activeListId)
            val progress = password.substring(8)
            when {
                progress.isEmpty() ->
                    Resource.Error(StringResource(R.string.error_progress_cannot_be_empty))
                !StringUtils.isNumeric(progress) ->
                    Resource.Error(StringResource(R.string.error_progress_must_be_numeric))
                Integer.parseInt(progress) < 0 ->
                    Resource.Error(StringResource(R.string.error_progress_cannot_be_less_than_zero))
                Integer.parseInt(progress) > unitsCount ->
                    Resource.Error(StringResource(R.string.error_progress_cannot_be_more_than_list_size))
                else -> Resource.Success(null)
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_progress_password_is_correct))
        }
    }
}