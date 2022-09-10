package org.keepchildreninschool.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class RemoveUserProgressInList @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Unit?> {
        try {
            listRepository.removeUserProgress(userId, listId)
            return Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_remove_user_progress))
        }
    }
}