package org.danakapp.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import org.danakapp.danak.core.database.entity.RemedialUnitEntity

@Dao
interface RemedialUnitDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRemedialUnits(remedialUnits: List<RemedialUnitEntity>)
}