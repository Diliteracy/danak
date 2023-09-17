package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

/**
 * This class is responsible for validating a progress password.
 * It checks if the progress password meets certain criteria.
 * The logic of the code should not be changed under any circumstance.
 *
 * @param logger The logger used for logging errors.
 * @param settingsRepository The repository used for accessing settings.
 */
class ValidateProgressPassword @Inject constructor(
    private val logger: Logger,
    private val userListRepository: UserListRepository
) {

    /**
     * Validates the progress password.
     *
     * @param password The progress password to be validated.
     * @param activeListId The ID of the active list.
     * @return A [Resource] object representing the validation result.
     */
    suspend operator fun invoke(password: String, activeListId: Long): Resource<Unit?> {
        return try {
            val unitsCount = userListRepository.getUnitsCount(activeListId)
            val progress = password.substring(BuildConfig.PROGRESS_PASSWORD.length)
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