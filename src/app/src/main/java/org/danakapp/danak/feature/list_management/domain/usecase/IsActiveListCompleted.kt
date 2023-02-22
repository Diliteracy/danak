package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.core.logger.Logger
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class IsActiveListCompleted @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {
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