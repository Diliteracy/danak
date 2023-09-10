package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import org.danakapp.danak.feature.list_management.domain.model.List
import org.danakapp.danak.feature.list_management.domain.model.toList
import javax.inject.Inject

/**
 * This class represents an operation to retrieve the active study list for a user.
 *
 * It is responsible for retrieving the active study list from the [ListRepository] and handling any exceptions that occur during the process.
 *
 * @param logger The logger used for reporting errors.
 * @param listRepository The repository for managing study lists.
 */
class GetActiveStudyList @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {

    /**
     * Retrieves the active study list for a user.
     *
     * This method retrieves the active study list for the specified user by invoking the [ListRepository.getActiveStudyList] method.
     * If the study list is not found, it returns an error resource with a localized error message.
     * Otherwise, it converts the retrieved study list into a list of objects and returns it as a success resource.
     *
     * @param userId The ID of the user for whom to retrieve the active study list.
     * @return A [Resource] object representing the result of the operation.
     *         If the operation is successful, it contains a list of study objects.
     *         If the operation fails, it contains an error resource with a localized error message.
     * @throws CancellationException if the operation is cancelled.
     * @see ListRepository.getActiveStudyList
     * @see Resource
     */
    suspend operator fun invoke(userId: Long): Resource<List> {
        try {
            val listEntity = listRepository.getActiveStudyList(userId)
                ?: return Resource.Error(StringResource(R.string.error_get_active_study_list))
            val list = listEntity.toList()
            return Resource.Success(list)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_active_study_list))
        }
    }
}