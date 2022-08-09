package org.onebillion.onecourse.feature.explore.data.repository

import org.keepchildreninschool.core.database.dao.UnitListDAO
import org.onebillion.onecourse.feature.explore.domain.repository.ExploreRepository
import javax.inject.Inject

class LocalExploreRepository @Inject constructor(
    private val unitListDAO: UnitListDAO
) : ExploreRepository {
    override suspend fun getUnitsCount(listId: Long) =
        unitListDAO.getUnitCountByListId(listId).toInt()

    override suspend fun getUnits(
        listId: Long,
        pageNumber: Int,
        unitCount: Int
    ) = unitListDAO.getStudyUnits(listId, (pageNumber - 1) * unitCount + 1, unitCount)
}