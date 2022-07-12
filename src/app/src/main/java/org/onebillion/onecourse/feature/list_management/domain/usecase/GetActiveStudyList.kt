package org.onebillion.onecourse.feature.list_management.domain.usecase

import com.yandex.metrica.YandexMetrica
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.list_management.domain.model.List
import org.onebillion.onecourse.feature.list_management.domain.model.toList
import org.onebillion.onecourse.feature.list_management.domain.repository.ListRepository
import javax.inject.Inject

class GetActiveStudyList @Inject constructor(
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
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e)
            return Resource.Error(StringResource(R.string.error_get_active_study_list))
        }
    }
}