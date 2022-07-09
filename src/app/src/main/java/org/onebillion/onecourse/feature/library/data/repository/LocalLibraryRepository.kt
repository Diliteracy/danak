package org.onebillion.onecourse.feature.library.data.repository

import org.keepchildreninschool.core.database.dao.ListDAO
import org.keepchildreninschool.core.database.dao.UnitListDAO
import org.keepchildreninschool.core.database.entity.UnitEntity
import org.onebillion.onecourse.feature.library.domain.repository.LibraryRepository
import javax.inject.Inject

class LocalLibraryRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO
) : LibraryRepository {
    override suspend fun getLibraryUnits(level: Int): List<UnitEntity?>? {
        val libraryLists = listDAO.getLibraryUnits()
        return unitListDAO.getLibraryUnits(libraryLists!![0]!!.id, level)
    }
}