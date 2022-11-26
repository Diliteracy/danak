package org.danakapp.danak.feature.library.data.repository

import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.library.domain.repository.LibraryRepository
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