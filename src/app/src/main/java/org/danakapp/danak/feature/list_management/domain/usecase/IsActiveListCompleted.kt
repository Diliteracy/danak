package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

/**
 * This class represents a function that checks if an active list is completed for a given user.
 *
 * It is used to determine if the active study list for a user is completed or not.
 *
 * @param logger The logger used for reporting errors.
 * @param listRepository The repository for accessing list data.
 */
class IsActiveListCompleted @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {

    /**
     * Checks if the active list is completed for the specified user.
     *
     * This function retrieves the active study list completion status from the [ListRepository] using the provided user ID.
     * If the active list is completed, it sets the active study list for the user to -1.
     *
     * @param userId The ID of the user to check the active list completion status for.
     * @return A [Resource] object representing the result of the operation.
     *         If the active list is completed, returns [Resource.Success] with a value of true.
     *         Otherwise, returns [Resource.Success] with a value of false.
     *         If an error occurs, returns [Resource.Error] with an error message.
     * @throws CancellationException if the operation is cancelled.
     * @see ListRepository
     * @see Resource
     */
    suspend operator fun invoke(userId: Long): Resource<Boolean> {
        return try {
            val isActiveListCompleted = listRepository.isActiveStudyListCompleted(userId)
            if (isActiveListCompleted) {
                listRepository.setActiveStudyList(userId, -1)
            }
            Resource.Success(isActiveListCompleted)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            Resource.Error(StringResource(R.string.error_check_if_active_list_is_completed))
        }
    }
}