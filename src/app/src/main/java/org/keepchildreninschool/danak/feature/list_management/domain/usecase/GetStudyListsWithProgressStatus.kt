package org.keepchildreninschool.danak.feature.list_management.domain.usecase

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.danak.R
import org.keepchildreninschool.danak.core.Resource
import org.keepchildreninschool.danak.core.StringResource
import org.keepchildreninschool.danak.core.logger.Logger
import org.keepchildreninschool.danak.feature.list_management.domain.model.toListWithUserProgress
import org.keepchildreninschool.danak.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class GetStudyListsWithProgressStatus @Inject constructor(
    private val logger: Logger,
    private val listRepository: ListRepository
) {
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