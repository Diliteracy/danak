package org.onebillion.onecourse.feature.study.data.repository

import org.keepchildreninschool.core.cache.UnitExtraDataManager
import org.onebillion.onecourse.feature.study.domain.repository.StudyRepository

class LocalStudyRepository(
    private val unitExtraDataManager: UnitExtraDataManager
) : StudyRepository {
    override suspend fun isStudyWorkDayComplete(userId: Long, listId: Long): Boolean {
        return unitExtraDataManager.isWorkDayCompleted(userId, listId)
    }
}