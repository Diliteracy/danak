package org.keepchildreninschool.danak.feature.library.data.repository

import org.keepchildreninschool.danak.core.database.dao.ListDAO
import org.keepchildreninschool.danak.core.database.dao.UnitListDAO
import org.keepchildreninschool.danak.core.database.entity.UnitEntity
import org.keepchildreninschool.danak.feature.library.domain.repository.LibraryRepository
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