package org.danakapp.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.core.logger.Logger
import org.danakapp.danak.R
import org.danakapp.danak.core.Resource
import org.danakapp.danak.core.StringResource
import org.danakapp.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class ChangeActiveStudyList @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {
    suspend operator fun invoke(userId: Long, listId: Long): Resource<Unit?> {
        try {
            listRepository.setActiveStudyList(userId, listId)
            return Resource.Success(null)
        } catch (e: Exception) {
            if (e is CancellationException) {
                throw e
            }
            logger.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_change_active_study_list))
        }
    }
}