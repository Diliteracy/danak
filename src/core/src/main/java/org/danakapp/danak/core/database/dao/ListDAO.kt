package org.danakapp.danak.core.database.dao

import androidx.room.*
import org.danakapp.danak.core.database.entity.ListEntity

@Dao
interface ListDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: ListEntity?): Long?

    @Update
    suspend fun update(entity: ListEntity?)

    @Query("SELECT * FROM ListEntity WHERE type = 'LIBRARY'")
    suspend fun getLibraryUnits(): List<ListEntity?>?

    @Query("SELECT * FROM ListEntity WHERE type = 'PLAY_ZONE'")
    suspend fun getPlayZoneLists(): List<ListEntity?>?

    @Query("SELECT * FROM ListEntity WHERE type='STUDY'")
    suspend fun getStudyLists(): List<ListEntity?>?

    @Query("SELECT * FROM ListEntity WHERE id = :id")
    suspend fun getListById(id: Long): ListEntity?

    @Query("SELECT id FROM ListEntity WHERE name = :name")
    suspend fun getListIdByName(name: String?): Long?

    @Query("SELECT persianName FROM ListEntity WHERE type='STUDY' and `order` = :order")
    fun getStudyListPersianNameByOrder(order: Int): String?

    @Query("SELECT id FROM ListEntity WHERE type='STUDY' and `order` = :order")
    fun getStudyListIdByOrder(order: Int): Long

    @get:Query("SELECT `order` FROM ListEntity ORDER BY `order` DESC LIMIT 1")
    val maxListOrder: Int?

    @Query("SELECT persianName FROM ListEntity WHERE type='STUDY' and id = :id")
    fun getStudyListPersianNameById(id: Long): String?

    @Query("SELECT presenterName FROM ListEntity WHERE id = :id")
    suspend fun getListPresenterNameById(id: Long): String?

    @Query("SELECT sessionUnitCount FROM ListEntity WHERE id = :id")
    fun getListSessionUnitCountById(id: Long): Int
}