package org.danakapp.danak.feature.settings.domain.usecase

import kotlinx.coroutines.CancellationException
import org.apache.commons.lang3.StringUtils
import org.danakapp.danak.BuildConfig
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.settings.domain.repository.UserListRepository
import javax.inject.Inject

/**
 * This class is responsible for validating a progress password.
 * It checks if the progress password meets certain criteria.
 * The logic of the code should not be changed under any circumstance.
 *
 * @param logger The logger used for logging errors.
 * @param userListRepository The repository used for accessing user List.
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
     * @return State object representing the validation result.
     */
    suspend operator fun invoke(password: String, activeListId: Long): State {
        return try {
            val unitsCount = userListRepository.getUnitsCount(activeListId)
            val progress = password.substring(BuildConfig.PROGRESS_PASSWORD.length)
            when {
                progress.isEmpty() ->
                    State.ProgressIsEmpty
                !StringUtils.isNumeric(progress) ->
                    State.ProgressIsNotNumeric
                Integer.parseInt(progress) < 0 ->
                    State.ProgressIsLessThanZero
                Integer.parseInt(progress) > unitsCount ->
                    State.ProgressIsMoreThanListSize
                else -> State.Succeed
            }
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            State.Failed(e)
        }
    }

    sealed class State {
        object Succeed : State()
        object ProgressIsEmpty : State()
        object ProgressIsNotNumeric : State()
        object ProgressIsLessThanZero : State()
        object ProgressIsMoreThanListSize : State()
        data class Failed(val throwable: Throwable) : State()
    }
}