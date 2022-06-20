package org.onebillion.onecourse.feature.study.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository
import javax.inject.Inject

class LocalStudyRepository @Inject constructor(
    private val unitExtraDataManager: UnitExtraDataManager
) : StudyRepository {
    override suspend fun isStudyWorkDayComplete(userId: Long, listId: Long): Boolean {
        return unitExtraDataManager.isWorkDayCompleted(userId, listId)
    }
}