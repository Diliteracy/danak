package org.danakapp.danak.feature.library.domain.repository

import org.danakapp.danak.core.database.entity.UnitEntity

interface LibraryRepository {
    /**
     * Returns library units of given level.
     *
     * @param level
     * @return A list of UnitEntity objects representing the library units, or null if no units are found.
     */
    suspend fun getLibraryUnits(level: Int): List<UnitEntity?>?
}