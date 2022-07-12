package org.onebillion.onecourse.feature.list_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class ChangeActiveStudyList @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_change_active_study_list))
        }
    }
}