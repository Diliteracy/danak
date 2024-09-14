package org.danakapp.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.danakapp.danak.core.database.entity.UnitEntity

@Dao
interface UnitDAO {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUnits(units: List<UnitEntity?>?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUnit(unit: UnitEntity?)

    @Query("SELECT COUNT(id) FROM UnitEntity")
    fun countUnits(): Long

    @Query("DELETE FROM UnitEntity")
    suspend fun deleteAllUnits()

    @Query("SELECT * FROM UnitEntity WHERE id = :id")
    suspend fun getUnit(id: String?): UnitEntity?

    @Query("SELECT * FROM UnitEntity")
    suspend fun getAllUnits(): List<UnitEntity>?
}