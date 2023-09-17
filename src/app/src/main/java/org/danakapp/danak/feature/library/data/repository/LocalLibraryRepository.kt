package org.danakapp.danak.feature.library.data.repository

import org.danakapp.danak.core.database.dao.ListDAO
import org.danakapp.danak.core.database.dao.UnitListDAO
import org.danakapp.danak.core.database.entity.UnitEntity
import org.danakapp.danak.feature.library.domain.repository.LibraryRepository
import javax.inject.Inject

/**
 * This class represents a repository for local library data.
 *
 * It implements the [LibraryRepository] interface and provides methods for retrieving library units from the local database.
 *
 * @see LibraryRepository
 */
class LocalLibraryRepository @Inject constructor(
    private val listDAO: ListDAO,
    private val unitListDAO: UnitListDAO
) : LibraryRepository {

    /**
     * Retrieves library units based on the specified level.
     *
     * This method retrieves library units from the local database using the [ListDAO] and [UnitListDAO] classes.
     * The level parameter determines the level of the units to retrieve.
     *
     * @param level The level of the library units to retrieve.
     * @return A list of [UnitEntity] objects representing the retrieved library units.
     *         Returns null if no units are found.
     * @see ListDAO
     * @see UnitListDAO
     * @see UnitEntity
     */
    override suspend fun getLibraryUnits(level: Int): List<UnitEntity?>? {
        val libraryLists = listDAO.getLibraryUnits()
        return unitListDAO.getLibraryUnits(libraryLists!![0]!!.id, level)
    }
}