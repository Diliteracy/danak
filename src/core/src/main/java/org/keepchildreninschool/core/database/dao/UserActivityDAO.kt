package org.keepchildreninschool.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import org.keepchildreninschool.core.database.entity.OccurrenceEntity
import org.keepchildreninschool.core.database.entity.UserActivityEntity

@Dao
interface UserActivityDAO {
    @Insert
    suspend fun setUserActivity(userActivity: UserActivityEntity?): Long

    @Query(
        "SELECT step FROM USERACTIVITYENTITY " +
                "JOIN UnitListEntity on USERACTIVITYENTITY.unitListId = UnitListEntity.id " +
                "WHERE userId=:userId AND listId=:listId ORDER BY step DESC LIMIT 1"
    )
    suspend fun getLastUserActivityStepInList(userId: Long, listId: Long): Long

    @Query(
        "SELECT COUNT(*) FROM UserActivityEntity JOIN UnitListEntity " +
                "ON UnitListEntity.id = UserActivityEntity.unitListId " +
                "WHERE userId = :userId AND listId = :listId"
    )
    fun getUserCompletedUnitsCountInList(userId: Long, listId: Long): Long

    @Query("SELECT listId,Count(*) as 'occurrence' FROM USERACTIVITYENTITY  JOIN UnitListEntity on USERACTIVITYENTITY.unitListId = UnitListEntity.id  WHERE userId=:userId GROUP BY listId")
    fun getHowManyOfEachListExistInUserActivity(userId: Long): List<OccurrenceEntity?>?

    @Query(
        "SELECT skipped FROM UserActivityEntity JOIN UnitListEntity " +
                "ON UnitListEntity.id = UserActivityEntity.unitListId " +
                "WHERE userId = :userId AND listId = :listId AND step >= :startStep AND step <= :endStep"
    )
    fun isUnitsSkipped(userId: Long, listId: Long, startStep: Long, endStep: Long): List<Boolean?>?

    @Query(
        """DELETE FROM UserActivityEntity
  WHERE EXISTS ( SELECT *
                   FROM UnitListEntity S
                  WHERE S.id = UserActivityEntity.unitListId
                        AND userId = :userId                        AND listId = :listId)"""
    )
    fun clearUserActivity(userId: Long, listId: Long) //
    //    @Query("SELECT listId,Count(*) as 'occurrence' FROM UnitListEntity WHERE userId=:userId GROUP BY listId")
    //    List<OccurrenceEntity> getHowManyOfEachListExistInUnitList(long userId);
}