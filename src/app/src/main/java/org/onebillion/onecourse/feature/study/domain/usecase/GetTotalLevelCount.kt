package org.onebillion.onecourse.feature.study.domain.usecase

import com.yandex.metrica.YandexMetrica
import org.keepchildreninschool.core.Resource
import org.keepchildreninschool.core.StringResource
import org.onebillion.onecourse.R
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class GetTotalLevelCount @Inject constructor(
    private val studyRepository: StudyRepository
) {
    suspend operator fun invoke(listId: Long): Resource<Int> {
        try {
            return Resource.Success(studyRepository.getTotalLevelCount(listId))
        } catch (e: Exception) {
            YandexMetrica.reportError(e.localizedMessage ?: this.javaClass.simpleName, e.cause)
            return Resource.Error(StringResource(R.string.error_get_session_level_count))
        }
    }
}