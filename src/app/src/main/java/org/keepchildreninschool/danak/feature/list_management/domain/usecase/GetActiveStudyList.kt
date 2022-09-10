package org.keepchildreninschool.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.list_management.domain.model.List
import org.keepchildreninschool.danak.feature.list_management.domain.model.toList
import org.keepchildreninschool.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class GetActiveStudyList @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {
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