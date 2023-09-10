package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.list_management.domain.model.toListWithUserProgress
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository

import javax.inject.Inject

/**
 * This class represents an operation to retrieve study lists with progress status for a user.
 *
 * It is responsible for retrieving study lists with progress status from the [ListRepository] and handling any exceptions that occur during the process.
 *
 * @param logger The logger used for reporting errors.
 * @param listRepository The repository for managing study lists.
 */
class GetStudyListsWithProgressStatus @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {

    /**
     * Retrieves study lists with progress status for a user.
     *
     * This method retrieves study lists with progress status for the specified user by invoking the [ListRepository.getStudyListsWithUserProgressStatus] method.
     * It then maps each study list to a result object containing the list with user progress and an isActive flag indicating if it is the active study list for the user.
     *
     * @param userId The ID of the user for whom to retrieve the study lists.
     * @return A [Flow] object representing the result of the operation.
     *         The flow emits [Resource] objects indicating the current state of the operation.
     *         When the operation starts, it emits a loading resource.
     *         If the operation is successful, it emits a success resource containing the retrieved study lists with progress status.
     *         If the operation fails, it emits an error resource with a localized error message.
     * @throws CancellationException if the operation is cancelled.
     * @see ListRepository.getStudyListsWithUserProgressStatus
     * @see Resource
     */
    operator fun invoke(userId: Long) = flow {
        try {
            emit(Resource.Loading())
            val data = listRepository.getStudyListsWithUserProgressStatus(userId).map {
                val result = it.toListWithUserProgress()
                result.copy(
                    isActive = listRepository.getActiveStudyList(userId)?.id == result.id
                )
            }
            emit(Resource.Success(data))
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            emit(Resource.Error(StringResource(R.string.error_get_study_lists_with_Progress_status)))
        }
    }
}