package org.danakapp.danak.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import org.danakapp.danak.core.database.entity.DiagnosticsActivityEntity
import org.danakapp.danak.core.database.entity.ListEntity
import org.danakapp.danak.core.database.entity.UnitListEntity

@Dao
interface ListDAO {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entity: ListEntity?): Long?

    @Update
    suspend fun update(entity: ListEntity?)

    @Query("SELECT * FROM ListEntity WHERE type = 'LIBRARY'")
    suspend fun getLibraryLists(): List<ListEntity?>?

    @Query("SELECT * FROM ListEntity WHERE type = 'PLAY_ZONE'")
    suspend fun getPlayZoneLists(): List<ListEntity?>?

    @Query("SELECT * FROM ListEntity WHERE type='STUDY'")
    suspend fun getStudyLists(): List<ListEntity?>?

    @Query("SELECT * FROM ListEntity")
    suspend fun getLists(): List<ListEntity>?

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

    @Query("DELETE FROM UserActivityEntity WHERE unitListId IN (:unitListIds)")
    suspend fun removeUserActivitiesByUnitListIds(unitListIds: List<Long>)

    @Query("SELECT * FROM UnitListEntity WHERE listId = :listId")
    suspend fun getUnitListsByListId(listId: Long): List<UnitListEntity>?

    @Query("DELETE FROM UnitListEntity WHERE id IN (:unitListIds)")
    suspend fun removeUnitListsByIds(unitListIds: List<Long>)

    @Query("DELETE FROM ListEntity WHERE id = :id")
    suspend fun removeListById(id: Long)

    @Query("SELECT * FROM DiagnosticsActivityEntity WHERE unitListId IN (:unitListIds)")
    suspend fun getDiagnosticsActivitiesByUnitListIds(unitListIds: List<Long>): List<DiagnosticsActivityEntity>?

    @Query("DELETE FROM DiagnosticsQuestionEntity WHERE activityId IN (:diagnosticsActivityIds)")
    suspend fun removeDiagnosticsQuestionsByDiagnosticsActivityIds(diagnosticsActivityIds: List<Long>)

    @Query("DELETE FROM DiagnosticsActivityEntity WHERE id IN (:diagnosticsActivitiesIds)")
    suspend fun removeDiagnosticsActivitiesByIds(diagnosticsActivitiesIds: List<Long>)

    @Transaction
    suspend fun deleteList(listId: Long) {
        val unitLists = getUnitListsByListId(listId)
        if (unitLists != null) {
            val unitListsIds = unitLists.map { it.id }
            removeUserActivitiesByUnitListIds(unitListsIds)

            val diagnosticsActivities =
                getDiagnosticsActivitiesByUnitListIds(unitListsIds)
            if (diagnosticsActivities != null) {
                val diagnosticsActivitiesIds = diagnosticsActivities.map { it.id }
                removeDiagnosticsQuestionsByDiagnosticsActivityIds(diagnosticsActivitiesIds)
                removeDiagnosticsActivitiesByIds(diagnosticsActivitiesIds)
            }

            removeUnitListsByIds(unitListsIds)
        }
        removeListById(listId)
    }
}