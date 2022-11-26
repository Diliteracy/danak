package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.SettingsRepository
import javax.inject.Inject

class ValidateProgressPassword @Inject constructor(
    private val logger: Logger,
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
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_progress_password_is_correct))
        }
    }
}